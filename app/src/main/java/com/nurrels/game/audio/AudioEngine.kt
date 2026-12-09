package com.nurrels.game.audio

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.media.PlaybackParams
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.Locale
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import kotlin.coroutines.resume
import kotlin.math.sqrt

data class SynthesizedAudio(
    val forwardFile: File,
    val reverseFile: File,
    val forwardWaveform: List<Float>,
    val reverseWaveform: List<Float>,
    val durationMs: Long
)

data class RecordedAudio(
    val rawFile: File,
    val flippedFile: File,
    val rawWaveform: List<Float>,
    val flippedWaveform: List<Float>,
    val durationMs: Long
)

class TtsManager(context: Context) {
    private val appContext = context.applicationContext
    private val initDeferred = CompletableDeferred<Boolean>()
    private val pendingUtterances = ConcurrentHashMap<String, (Result<Unit>) -> Unit>()
    private var tts: TextToSpeech? = null

    init {
        tts = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val engine = tts
                if (engine != null) {
                    val ukResult = engine.setLanguage(Locale.UK)
                    if (ukResult == TextToSpeech.LANG_MISSING_DATA ||
                        ukResult == TextToSpeech.LANG_NOT_SUPPORTED
                    ) {
                        engine.setLanguage(Locale.US)
                    }
                    engine.setSpeechRate(0.95f)
                    engine.setPitch(1.0f)
                    engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {}
                        override fun onDone(utteranceId: String?) {
                            utteranceId?.let { id ->
                                pendingUtterances.remove(id)?.invoke(Result.success(Unit))
                            }
                        }

                        @Deprecated("Deprecated in Android API")
                        override fun onError(utteranceId: String?) {
                            utteranceId?.let { id ->
                                pendingUtterances.remove(id)
                                    ?.invoke(Result.failure(IllegalStateException("TTS synthesis failed")))
                            }
                        }

                        override fun onError(utteranceId: String?, errorCode: Int) {
                            utteranceId?.let { id ->
                                pendingUtterances.remove(id)
                                    ?.invoke(Result.failure(IllegalStateException("TTS error $errorCode")))
                            }
                        }
                    })
                }
                initDeferred.complete(true)
            } else {
                initDeferred.complete(false)
            }
        }
    }

    suspend fun synthesizePhrase(phrase: String, outputDir: File): Result<SynthesizedAudio> {
        val ready = initDeferred.await()
        val engine = tts
        if (!ready || engine == null) {
            return Result.failure(IllegalStateException("Text-to-Speech engine unavailable on this device"))
        }

        return withContext(Dispatchers.IO) {
            try {
                outputDir.mkdirs()
                val rawFile = File(outputDir, "tts_raw.wav")
                val forwardFile = File(outputDir, "tts_forward.wav")
                val reverseFile = File(outputDir, "tts_reverse.wav")
                rawFile.delete()

                val utteranceId = "nurrels_${UUID.randomUUID()}"
                val synthResult = suspendCancellableCoroutine<Result<Unit>> { cont ->
                    pendingUtterances[utteranceId] = { res ->
                        if (cont.isActive) cont.resume(res)
                    }
                    val params = Bundle()
                    val code = engine.synthesizeToFile(phrase, params, rawFile, utteranceId)
                    if (code != TextToSpeech.SUCCESS) {
                        pendingUtterances.remove(utteranceId)
                        if (cont.isActive) {
                            cont.resume(Result.failure(IllegalStateException("TTS queue error ($code)")))
                        }
                    }
                    cont.invokeOnCancellation { pendingUtterances.remove(utteranceId) }
                }

                if (synthResult.isFailure) {
                    return@withContext Result.failure(
                        synthResult.exceptionOrNull() ?: IllegalStateException("TTS failed")
                    )
                }

                val wav = WavProcessor.processAndReverseWav(
                    inputFile = rawFile,
                    trimmedForwardOut = forwardFile,
                    reversedOut = reverseFile,
                    normalize = true
                )
                val forwardBars = WavProcessor.computeWaveformBars(wav.samples, 36)
                val reverseBars = forwardBars.reversed()
                rawFile.delete()

                Result.success(
                    SynthesizedAudio(
                        forwardFile = forwardFile,
                        reverseFile = reverseFile,
                        forwardWaveform = forwardBars,
                        reverseWaveform = reverseBars,
                        durationMs = wav.durationMs
                    )
                )
            } catch (t: Throwable) {
                Result.failure(t)
            }
        }
    }

    fun release() {
        pendingUtterances.clear()
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}

class VoiceRecorder {
    private val sampleRate = 44100
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var recordJob: Job? = null
    private var audioRecord: AudioRecord? = null
    private val pcmStream = ByteArrayOutputStream()

    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private val _liveAmplitude = MutableStateFlow(0f)
    val liveAmplitude: StateFlow<Float> = _liveAmplitude.asStateFlow()

    private val _elapsedMs = MutableStateFlow(0L)
    val elapsedMs: StateFlow<Long> = _elapsedMs.asStateFlow()

    private val _liveBars = MutableStateFlow<List<Float>>(emptyList())
    val liveBars: StateFlow<List<Float>> = _liveBars.asStateFlow()

    @SuppressLint("MissingPermission")
    fun startRecording(): Boolean {
        if (_isRecording.value) return true

        val minBuf = AudioRecord.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        if (minBuf == AudioRecord.ERROR || minBuf == AudioRecord.ERROR_BAD_VALUE) {
            return false
        }

        val bufferSize = (minBuf * 2).coerceAtLeast(4096)
        val recorder = AudioRecord(
            MediaRecorder.AudioSource.MIC,
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
            bufferSize
        )
        if (recorder.state != AudioRecord.STATE_INITIALIZED) {
            recorder.release()
            return false
        }

        pcmStream.reset()
        _liveBars.value = emptyList()
        _elapsedMs.value = 0L
        _liveAmplitude.value = 0f

        audioRecord = recorder
        recorder.startRecording()
        _isRecording.value = true
        val startedAt = System.currentTimeMillis()

        recordJob = scope.launch {
            val readShorts = ShortArray(bufferSize / 2)
            val byteScratch = ByteArray(readShorts.size * 2)
            while (isActive && _isRecording.value) {
                val readCount = recorder.read(readShorts, 0, readShorts.size)
                if (readCount > 0) {
                    var sumSq = 0.0
                    val bb = ByteBuffer.wrap(byteScratch).order(ByteOrder.LITTLE_ENDIAN)
                    for (i in 0 until readCount) {
                        val s = readShorts[i]
                        bb.putShort(s)
                        val n = s.toDouble() / 32768.0
                        sumSq += n * n
                    }
                    synchronized(pcmStream) {
                        pcmStream.write(byteScratch, 0, readCount * 2)
                    }
                    val rms = sqrt(sumSq / readCount).toFloat()
                    val boosted = (rms * 4.5f).coerceIn(0.06f, 1.0f)
                    _liveAmplitude.value = boosted
                    _elapsedMs.value = System.currentTimeMillis() - startedAt
                    _liveBars.value = (_liveBars.value + boosted).takeLast(44)
                }
            }
        }
        return true
    }

    suspend fun stopAndProcess(
        outputDir: File,
        rawFileName: String = "player_raw.wav",
        flippedFileName: String = "player_flipped.wav"
    ): Result<RecordedAudio> {
        _isRecording.value = false
        recordJob?.cancel()
        recordJob?.join()
        recordJob = null

        try {
            audioRecord?.stop()
        } catch (_: Throwable) {
        }
        audioRecord?.release()
        audioRecord = null
        _liveAmplitude.value = 0f

        return withContext(Dispatchers.IO) {
            try {
                val rawBytes = synchronized(pcmStream) { pcmStream.toByteArray() }
                if (rawBytes.size < sampleRate / 4) {
                    return@withContext Result.failure(
                        IllegalStateException("Recording was too short — hold or speak a bit longer!")
                    )
                }

                val sampleCount = rawBytes.size / 2
                val bb = ByteBuffer.wrap(rawBytes).order(ByteOrder.LITTLE_ENDIAN)
                val rawSamples = ShortArray(sampleCount) { bb.getShort() }

                val trimmed = WavProcessor.trimSilence(rawSamples, sampleRate, channels = 1)
                val normalized = WavProcessor.normalizePeak(trimmed)
                val reversed = WavProcessor.reverseSamples(normalized, channels = 1)

                outputDir.mkdirs()
                val rawFile = File(outputDir, rawFileName)
                val flippedFile = File(outputDir, flippedFileName)

                WavProcessor.writeWav(rawFile, normalized, sampleRate, channels = 1)
                WavProcessor.writeWav(flippedFile, reversed, sampleRate, channels = 1)

                val rawBars = WavProcessor.computeWaveformBars(normalized, 36)
                val flippedBars = rawBars.reversed()
                val durationMs = (normalized.size.toLong() * 1000L) / sampleRate.toLong()

                Result.success(
                    RecordedAudio(
                        rawFile = rawFile,
                        flippedFile = flippedFile,
                        rawWaveform = rawBars,
                        flippedWaveform = flippedBars,
                        durationMs = durationMs
                    )
                )
            } catch (t: Throwable) {
                Result.failure(t)
            }
        }
    }

    fun cancelRecording() {
        _isRecording.value = false
        recordJob?.cancel()
        recordJob = null
        try {
            audioRecord?.stop()
        } catch (_: Throwable) {
        }
        audioRecord?.release()
        audioRecord = null
        _liveAmplitude.value = 0f
    }
}

class AudioPlayer {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null

    private val _playingTag = MutableStateFlow<String?>(null)
    val playingTag: StateFlow<String?> = _playingTag.asStateFlow()

    private val _progress = MutableStateFlow(0f)
    val progress: StateFlow<Float> = _progress.asStateFlow()

    fun play(file: File, tag: String, speed: Float = 1.0f, onComplete: (() -> Unit)? = null) {
        stop()
        if (!file.exists()) return
        try {
            val mp = MediaPlayer().apply {
                setDataSource(file.absolutePath)
                prepare()
                if (speed != 1.0f) {
                    try {
                        playbackParams = PlaybackParams().setSpeed(speed.coerceIn(0.5f, 1.5f))
                    } catch (_: Throwable) {
                    }
                }
                setOnCompletionListener {
                    stop()
                    onComplete?.invoke()
                }
                start()
            }
            mediaPlayer = mp
            _playingTag.value = tag
            _progress.value = 0f

            progressJob = scope.launch {
                val total = mp.duration.coerceAtLeast(1)
                while (isActive && mediaPlayer != null) {
                    val pos = try {
                        mp.currentPosition
                    } catch (_: Throwable) {
                        break
                    }
                    _progress.value = (pos.toFloat() / total.toFloat()).coerceIn(0f, 1f)
                    delay(28)
                }
            }
        } catch (_: Throwable) {
            stop()
        }
    }

    fun stop() {
        progressJob?.cancel()
        progressJob = null
        try {
            mediaPlayer?.stop()
        } catch (_: Throwable) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Throwable) {
        }
        mediaPlayer = null
        _playingTag.value = null
        _progress.value = 0f
    }
}

class SpeechGuessEngine(context: Context) {
    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private var recognizer: SpeechRecognizer? = null

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _partialText = MutableStateFlow("")
    val partialText: StateFlow<String> = _partialText.asStateFlow()

    private val _rmsLevel = MutableStateFlow(0f)
    val rmsLevel: StateFlow<Float> = _rmsLevel.asStateFlow()

    fun isAvailable(): Boolean = SpeechRecognizer.isRecognitionAvailable(appContext)

    fun startListening(
        onResults: (List<String>) -> Unit,
        onError: (String) -> Unit
    ) {
        mainHandler.post {
            stopListeningInternal()
            if (!SpeechRecognizer.isRecognitionAvailable(appContext)) {
                onError("Voice recognition service not available — use Type Guess or Judge buttons below.")
                return@post
            }

            try {
                val sr = SpeechRecognizer.createSpeechRecognizer(appContext)
                recognizer = sr
                _partialText.value = ""
                _rmsLevel.value = 0f
                _isListening.value = true

                sr.setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {
                        _isListening.value = true
                    }

                    override fun onBeginningOfSpeech() {}

                    override fun onRmsChanged(rmsdB: Float) {
                        _rmsLevel.value = ((rmsdB + 2f) / 12f).coerceIn(0.05f, 1f)
                    }

                    override fun onBufferReceived(buffer: ByteArray?) {}

                    override fun onEndOfSpeech() {
                        _isListening.value = false
                        _rmsLevel.value = 0f
                    }

                    override fun onError(error: Int) {
                        _isListening.value = false
                        _rmsLevel.value = 0f
                        val msg = when (error) {
                            SpeechRecognizer.ERROR_NO_MATCH -> "Didn't catch that — try speaking louder!"
                            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech heard — tap again and shout your guess!"
                            SpeechRecognizer.ERROR_NETWORK,
                            SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Offline — use Type Guess or Host Judge below."
                            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission required."
                            else -> "Couldn't hear clearly — try again or type your guess."
                        }
                        onError(msg)
                    }

                    override fun onResults(results: Bundle?) {
                        _isListening.value = false
                        _rmsLevel.value = 0f
                        val matches = results
                            ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            ?.toList()
                            .orEmpty()
                        if (matches.isEmpty()) {
                            onError("Didn't catch that — try again!")
                        } else {
                            _partialText.value = matches.first()
                            onResults(matches)
                        }
                    }

                    override fun onPartialResults(partialResults: Bundle?) {
                        val partial = partialResults
                            ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            ?.firstOrNull()
                        if (!partial.isNullOrBlank()) {
                            _partialText.value = partial
                        }
                    }

                    override fun onEvent(eventType: Int, params: Bundle?) {}
                })

                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(
                        RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                        RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                    )
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault().toLanguageTag())
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                    putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
                }
                sr.startListening(intent)
            } catch (t: Throwable) {
                _isListening.value = false
                onError(t.message ?: "Voice recognition unavailable.")
            }
        }
    }

    fun stopListening() {
        mainHandler.post { stopListeningInternal() }
    }

    private fun stopListeningInternal() {
        _isListening.value = false
        _rmsLevel.value = 0f
        try {
            recognizer?.cancel()
            recognizer?.destroy()
        } catch (_: Throwable) {
        }
        recognizer = null
    }
}
