package com.nurrels.game.audio

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.media.PlaybackParams
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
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
import kotlin.random.Random

data class SynthesizedAudio(
    val forwardFile: File,
    val reverseFile: File,
    val forwardWaveform: List<Float>,
    val reverseWaveform: List<Float>,
    val durationMs: Long,
    val voiceLabel: String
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
    private var englishVoices: List<Voice> = emptyList()
    private var lastVoiceName: String? = null

    private val preferredLocales = listOf(
        Locale.UK,
        Locale.US,
        Locale("en", "AU"),
        Locale("en", "IN"),
        Locale("en", "IE"),
        Locale("en", "ZA"),
        Locale.CANADA
    )

    init {
        tts = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val engine = tts
                if (engine != null) {
                    // Discover all offline/local English voices across dialects & genders
                    val allVoices = try {
                        engine.voices?.filter { v ->
                            v.locale?.language.equals("en", ignoreCase = true) &&
                                !v.isNetworkConnectionRequired
                        }.orEmpty()
                    } catch (_: Throwable) {
                        emptyList()
                    }

                    // Fall back to any English voice if local filter empty
                    englishVoices = if (allVoices.isNotEmpty()) {
                        allVoices
                    } else {
                        try {
                            engine.voices?.filter { v ->
                                v.locale?.language.equals("en", ignoreCase = true)
                            }.orEmpty()
                        } catch (_: Throwable) {
                            emptyList()
                        }
                    }

                    val ukResult = engine.setLanguage(Locale.UK)
                    if (ukResult == TextToSpeech.LANG_MISSING_DATA ||
                        ukResult == TextToSpeech.LANG_NOT_SUPPORTED
                    ) {
                        engine.setLanguage(Locale.US)
                    }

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

    /**
     * Randomizes voice across male/female and regional English dialects each round!
     */
    private fun pickRandomVoice(engine: TextToSpeech): String {
        val candidates = englishVoices.filterNot { it.name == lastVoiceName }
            .ifEmpty { englishVoices }

        if (candidates.isNotEmpty()) {
            val chosen = candidates[Random.nextInt(candidates.size)]
            lastVoiceName = chosen.name
            try {
                engine.voice = chosen
            } catch (_: Throwable) {
                engine.setLanguage(chosen.locale ?: Locale.UK)
            }
            // Add slight natural personality pitch/rate diversity when pool is small
            val pitch = if (candidates.size <= 3) {
                listOf(0.84f, 1.0f, 1.16f).random()
            } else {
                0.94f + Random.nextFloat() * 0.12f
            }
            engine.setPitch(pitch)
            engine.setSpeechRate(0.92f + Random.nextFloat() * 0.08f)
            return formatVoiceLabel(chosen.locale, chosen.name, pitch)
        }

        // Fallback: cycle available English locales + vary pitch for male/female feel
        val availableLocales = preferredLocales.filter { loc ->
            val avail = engine.isLanguageAvailable(loc)
            avail >= TextToSpeech.LANG_AVAILABLE
        }.ifEmpty { listOf(Locale.UK, Locale.US) }

        val locale = availableLocales.random()
        engine.setLanguage(locale)
        val pitch = listOf(0.82f, 0.96f, 1.14f).random()
        engine.setPitch(pitch)
        engine.setSpeechRate(0.94f)
        return formatVoiceLabel(locale, "", pitch)
    }

    private fun formatVoiceLabel(locale: Locale?, voiceName: String, pitch: Float): String {
        val region = when (locale?.country?.uppercase()) {
            "GB" -> "British"
            "US" -> "American"
            "AU" -> "Australian"
            "IN" -> "Indian"
            "IE" -> "Irish"
            "ZA" -> "South African"
            "CA" -> "Canadian"
            "NG" -> "Nigerian"
            "SC" -> "Scottish"
            else -> "English"
        }
        val lower = voiceName.lowercase()
        val tone = when {
            lower.contains("male") && !lower.contains("female") -> "Male"
            lower.contains("female") -> "Female"
            lower.contains("-gbb-") || lower.contains("-gbd-") ||
                lower.contains("-iom-") || lower.contains("-tpd-") ||
                lower.contains("-aue-") || lower.contains("-iob-") -> "Male"
            lower.contains("-gba-") || lower.contains("-gbc-") ||
                lower.contains("-gbg-") || lower.contains("-tpf-") ||
                lower.contains("-aua-") || lower.contains("-iog-") -> "Female"
            pitch < 0.90f -> "Deep"
            pitch > 1.08f -> "Bright"
            else -> "Voice"
        }
        return "$region $tone"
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

                val voiceLabel = pickRandomVoice(engine)

                val utteranceId = "slur_${UUID.randomUUID()}"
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
                val forwardBars = WavProcessor.computeWaveformBars(wav.samples, 34)
                val reverseBars = forwardBars.reversed()
                rawFile.delete()

                Result.success(
                    SynthesizedAudio(
                        forwardFile = forwardFile,
                        reverseFile = reverseFile,
                        forwardWaveform = forwardBars,
                        reverseWaveform = reverseBars,
                        durationMs = wav.durationMs,
                        voiceLabel = voiceLabel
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

        return withContext(Dispatchers.IO) {
            try {
                val rawBytes = synchronized(pcmStream) { pcmStream.toByteArray() }
                // Require at least ~0.35s of audio to guard against accidental tap slips
                if (rawBytes.size < (sampleRate * 2 * 35) / 100) {
                    return@withContext Result.failure(
                        IllegalStateException("Hold the button while you speak!")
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

                val rawBars = WavProcessor.computeWaveformBars(normalized, 34)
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
