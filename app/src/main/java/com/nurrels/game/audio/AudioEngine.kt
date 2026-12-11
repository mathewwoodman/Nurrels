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
import org.json.JSONObject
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
    private var primaryEnglishVoices: List<Voice> = emptyList()
    private var localFallbackVoices: List<Voice> = emptyList()
    private var lastVoiceName: String? = null

    private val bundledVoices: Map<String, Pair<String, String>> by lazy {
        runCatching {
            val rawJson = appContext.assets.open("voices_meta.json")
                .bufferedReader()
                .use { it.readText() }
            val obj = JSONObject(rawJson)
            val map = HashMap<String, Pair<String, String>>(obj.length())
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val arr = obj.optJSONArray(k) ?: continue
                val fid = arr.optString(0)
                val label = arr.optString(1, "British Voice")
                if (fid.isNotBlank()) {
                    map[k] = fid to label
                }
            }
            map
        }.getOrDefault(emptyMap())
    }

    private val preferredLocales = listOf(
        Locale.UK,
        Locale.US,
        Locale("en", "AU"),
        Locale("en", "IN"),
        Locale("en", "IE"),
        Locale("en", "ZA"),
        Locale.CANADA
    )

    private fun isPreferredDialect(voice: Voice): Boolean {
        val loc = voice.locale ?: return false
        if (!loc.language.equals("en", ignoreCase = true)) return false
        val country = loc.country.uppercase()
        return country.isEmpty() || country in setOf("GB", "US", "AU", "IE", "CA", "ZA", "IN")
    }

    private fun voiceScore(voice: Voice): Int {
        var score = voice.quality // QUALITY_VERY_HIGH=500, QUALITY_HIGH=400, NORMAL=300, LOW=200
        val lower = voice.name.lowercase()
        // Boost Google's modern neural/wavenet/network voices over older concatenative voices
        if (lower.contains("network") || lower.contains("neural") || lower.contains("wavenet")) {
            score += 60
        }
        if (lower.contains("-local") && voice.quality >= Voice.QUALITY_HIGH) {
            score += 35
        }
        // Slight boost for crisp UK/US/AU party accents
        val country = voice.locale?.country?.uppercase().orEmpty()
        if (country == "GB" || country == "US" || country == "AU") {
            score += 20
        }
        // Penalize robotic / legacy low-latency voices
        if (lower.contains("legacy") || lower.contains("espeak") || voice.quality <= Voice.QUALITY_LOW) {
            score -= 150
        }
        return score
    }

    init {
        tts = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val engine = tts
                if (engine != null) {
                    val allEnglish = try {
                        engine.voices?.filter { v ->
                            isPreferredDialect(v) &&
                                !v.features.orEmpty().contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)
                        }.orEmpty()
                    } catch (_: Throwable) {
                        emptyList()
                    }

                    val rankedAll = allEnglish.sortedByDescending { voiceScore(it) }
                    val localOnly = rankedAll.filter { !it.isNetworkConnectionRequired }

                    // Prefer top-tier natural neural voices (HIGH / VERY_HIGH) when available
                    val highQualityPool = rankedAll.filter { it.quality >= Voice.QUALITY_HIGH }
                    primaryEnglishVoices = when {
                        highQualityPool.isNotEmpty() -> highQualityPool.take(16)
                        localOnly.isNotEmpty() -> localOnly.take(12)
                        else -> rankedAll.take(12)
                    }

                    val highQualityLocal = localOnly.filter { it.quality >= Voice.QUALITY_HIGH }
                    localFallbackVoices = when {
                        highQualityLocal.isNotEmpty() -> highQualityLocal.take(12)
                        localOnly.isNotEmpty() -> localOnly.take(12)
                        else -> primaryEnglishVoices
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
     * Picks a high-quality natural English voice (preferring neural voices across dialects),
     * or falls back to the highest-quality local offline voice if [localOnly] is true.
     */
    private fun pickVoice(engine: TextToSpeech, localOnly: Boolean): Pair<String, Boolean> {
        val pool = if (localOnly) localFallbackVoices else primaryEnglishVoices
        val candidates = pool.filterNot { it.name == lastVoiceName }
            .ifEmpty { pool }

        if (candidates.isNotEmpty()) {
            val chosen = candidates[Random.nextInt(candidates.size)]
            lastVoiceName = chosen.name
            try {
                engine.voice = chosen
            } catch (_: Throwable) {
                engine.setLanguage(chosen.locale ?: Locale.UK)
            }
            // Keep neural voices close to natural pitch/cadence so they sound crisp & lifelike
            val pitch = if (candidates.size <= 3) {
                listOf(0.92f, 1.0f, 1.08f).random()
            } else {
                0.96f + Random.nextFloat() * 0.08f
            }
            engine.setPitch(pitch)
            engine.setSpeechRate(0.94f + Random.nextFloat() * 0.06f)
            return formatVoiceLabel(chosen.locale, chosen.name, pitch) to chosen.isNetworkConnectionRequired
        }

        val availableLocales = preferredLocales.filter { loc ->
            val avail = engine.isLanguageAvailable(loc)
            avail >= TextToSpeech.LANG_AVAILABLE
        }.ifEmpty { listOf(Locale.UK, Locale.US) }

        val locale = availableLocales.random()
        engine.setLanguage(locale)
        val pitch = listOf(0.92f, 1.0f, 1.08f).random()
        engine.setPitch(pitch)
        engine.setSpeechRate(0.95f)
        return formatVoiceLabel(locale, "", pitch) to false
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
            pitch < 0.94f -> "Deep"
            pitch > 1.05f -> "Bright"
            else -> "Voice"
        }
        return "$region $tone"
    }

    private suspend fun runSynthesizeToFile(
        engine: TextToSpeech,
        phrase: String,
        rawFile: File
    ): Result<Unit> {
        rawFile.delete()
        val utteranceId = "slur_${UUID.randomUUID()}"
        return suspendCancellableCoroutine { cont ->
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
    }

    suspend fun synthesizePhrase(phrase: String, outputDir: File): Result<SynthesizedAudio> {
        // 1. Check bundled offline UK Chirp 3: HD MP3 voice library first (zero runtime API calls)
        val bundledEntry = bundledVoices[phrase.trim().lowercase()]
        if (bundledEntry != null) {
            val bundledResult = withContext(Dispatchers.IO) {
                runCatching {
                    outputDir.mkdirs()
                    val (fid, label) = bundledEntry
                    val tempMp3 = File(outputDir, "chirp_temp.mp3")
                    val forwardFile = File(outputDir, "tts_forward.wav")
                    val reverseFile = File(outputDir, "tts_reverse.wav")
                    appContext.assets.open("voices/$fid.mp3").use { input ->
                        tempMp3.outputStream().use { output -> input.copyTo(output) }
                    }
                    val wav = WavProcessor.decodeMp3ToWav(
                        mp3File = tempMp3,
                        trimmedForwardOut = forwardFile,
                        reversedOut = reverseFile,
                        normalize = true
                    )
                    tempMp3.delete()
                    val forwardBars = WavProcessor.computeWaveformBars(wav.samples, 34)
                    val reverseBars = forwardBars.reversed()
                    SynthesizedAudio(
                        forwardFile = forwardFile,
                        reverseFile = reverseFile,
                        forwardWaveform = forwardBars,
                        reverseWaveform = reverseBars,
                        durationMs = wav.durationMs,
                        voiceLabel = label
                    )
                }
            }
            if (bundledResult.isSuccess) {
                return bundledResult
            }
        }

        // 2. Manual text entries (Free Play -> Type) or fallback use on-device Android TTS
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

                var (voiceLabel, usedNetwork) = pickVoice(engine, localOnly = false)
                var synthResult = runSynthesizeToFile(engine, phrase, rawFile)

                // If an online neural voice failed (e.g. offline/weak signal) or wrote an empty file,
                // seamlessly fall back to the highest-quality local offline voice!
                if (usedNetwork && (synthResult.isFailure || !rawFile.exists() || rawFile.length() < 128L)) {
                    val fallback = pickVoice(engine, localOnly = true)
                    voiceLabel = fallback.first
                    synthResult = runSynthesizeToFile(engine, phrase, rawFile)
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
                // Require at least ~0.35s of audio to guard against accidental slips
                if (rawBytes.size < (sampleRate * 2 * 35) / 100) {
                    return@withContext Result.failure(
                        IllegalStateException("Too short — tap to start, speak, then tap Stop!")
                    )
                }

                val sampleCount = rawBytes.size / 2
                val bb = ByteBuffer.wrap(rawBytes).order(ByteOrder.LITTLE_ENDIAN)
                val rawSamples = ShortArray(sampleCount) { bb.getShort() }

                var rawPeak = 0
                for (s in rawSamples) {
                    val a = kotlin.math.abs(s.toInt())
                    if (a > rawPeak) rawPeak = a
                }
                if (rawPeak < 280) {
                    return@withContext Result.failure(
                        IllegalStateException("Didn't catch your voice — speak a bit louder!")
                    )
                }

                val trimmed = WavProcessor.trimSilence(rawSamples, sampleRate, channels = 1)
                val normalized = WavProcessor.normalizePeak(trimmed)
                val reversed = WavProcessor.reverseSamples(normalized, channels = 1)

                outputDir.mkdirs()
                val rawFile = File(outputDir, rawFileName)
                val flippedFile = File(outputDir, flippedFileName)

                WavProcessor.writeWav(rawFile, normalized, sampleRate, channels = 1)
                WavProcessor.writeWav(flippedFile, reversed, sampleRate, channels = 1)

                val rawBars = WavProcessor.computeWaveformBars(normalized, 34)
                val flippedBars = WavProcessor.computeWaveformBars(reversed, 34)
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
        val clampedSpeed = speed.coerceIn(0.5f, 1.5f)
        try {
            val mp = MediaPlayer()
            mp.setDataSource(file.absolutePath)
            mp.prepare()
            if (clampedSpeed != 1.0f) {
                try {
                    mp.playbackParams = PlaybackParams().setSpeed(clampedSpeed)
                } catch (_: Throwable) {
                }
            }
            val totalMs = mp.duration.coerceAtLeast(1)
            val expectedDurationMs = (totalMs.toFloat() / clampedSpeed).toLong().coerceAtLeast(150L)

            mp.setOnCompletionListener {
                if (mediaPlayer === mp) {
                    stop()
                    onComplete?.invoke()
                }
            }
            mp.setOnErrorListener { _, _, _ ->
                if (mediaPlayer === mp) {
                    stop()
                }
                true
            }

            mediaPlayer = mp
            _playingTag.value = tag
            _progress.value = 0f
            mp.start()

            val startedAtMs = System.currentTimeMillis()
            progressJob = scope.launch {
                while (isActive && mediaPlayer === mp) {
                    val elapsedMs = System.currentTimeMillis() - startedAtMs
                    val (pos, stillPlaying) = try {
                        mp.currentPosition to mp.isPlaying
                    } catch (_: Throwable) {
                        break
                    }
                    val mpProgress = (pos.toFloat() / totalMs.toFloat()).coerceIn(0f, 1f)
                    val wallProgress = (elapsedMs.toFloat() / expectedDurationMs.toFloat()).coerceIn(0f, 1f)
                    _progress.value = maxOf(mpProgress, wallProgress)

                    // Guard against Android MediaPlayer failing to fire OnCompletionListener on short WAV clips
                    val finishedNaturally = (!stillPlaying && elapsedMs > (expectedDurationMs * 0.85f).toLong().coerceAtLeast(180L)) ||
                        (pos >= totalMs - 15 && elapsedMs > 140L) ||
                        (elapsedMs >= expectedDurationMs + 220L)
                    if (finishedNaturally) {
                        if (mediaPlayer === mp) {
                            stop()
                            onComplete?.invoke()
                        }
                        break
                    }
                    delay(16)
                }
            }
        } catch (_: Throwable) {
            stop()
        }
    }

    fun stop() {
        progressJob?.cancel()
        progressJob = null
        val mp = mediaPlayer
        mediaPlayer = null
        if (mp != null) {
            try {
                mp.setOnCompletionListener(null)
                mp.setOnErrorListener(null)
            } catch (_: Throwable) {
            }
            try {
                if (mp.isPlaying) mp.stop()
            } catch (_: Throwable) {
            }
            try {
                mp.release()
            } catch (_: Throwable) {
            }
        }
        _playingTag.value = null
        _progress.value = 0f
    }
}
