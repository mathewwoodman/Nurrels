package com.nurrels.game.audio

import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import java.io.BufferedOutputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

data class WavData(
    val sampleRate: Int,
    val channels: Int,
    val bitsPerSample: Int,
    val samples: ShortArray
) {
    val durationMs: Long
        get() = if (sampleRate <= 0 || channels <= 0) 0L
        else (samples.size.toLong() * 1000L) / (sampleRate.toLong() * channels.toLong())
}

/**
 * Pure-Kotlin PCM WAV reader, writer, reverser, silence trimmer, and waveform analyzer.
 * Properly parses RIFF chunks (rather than assuming a fixed 44-byte header) so it handles
 * WAV output from any Android TextToSpeech engine cleanly.
 */
object WavProcessor {

    fun readWav(file: File): WavData {
        val bytes = file.readBytes()
        require(bytes.size >= 44) { "WAV file too small: ${bytes.size} bytes" }
        val buf = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)

        val riff = readFourCC(bytes, 0)
        val wave = readFourCC(bytes, 8)
        require(riff == "RIFF" && wave == "WAVE") { "Not a valid RIFF/WAVE file ($riff/$wave)" }

        var sampleRate = 22050
        var channels = 1
        var bitsPerSample = 16
        var dataOffset = -1
        var dataSize = 0

        var offset = 12
        while (offset + 8 <= bytes.size) {
            val chunkId = readFourCC(bytes, offset)
            val chunkSize = buf.getInt(offset + 4)
            val chunkStart = offset + 8

            if (chunkId == "fmt " && chunkStart + 16 <= bytes.size) {
                channels = buf.getShort(chunkStart + 2).toInt() and 0xFFFF
                sampleRate = buf.getInt(chunkStart + 4)
                bitsPerSample = buf.getShort(chunkStart + 14).toInt() and 0xFFFF
            } else if (chunkId == "data") {
                dataOffset = chunkStart
                dataSize = min(chunkSize, bytes.size - chunkStart)
                break
            }

            // Chunks are 2-byte aligned in RIFF format
            val next = chunkStart + chunkSize + (chunkSize and 1)
            if (next <= offset) break
            offset = next
        }

        require(dataOffset >= 0 && dataSize >= 2) { "No PCM data chunk found in WAV" }

        val samples = when (bitsPerSample) {
            16 -> {
                val sampleCount = dataSize / 2
                ShortArray(sampleCount) { i ->
                    buf.getShort(dataOffset + i * 2)
                }
            }
            8 -> {
                ShortArray(dataSize) { i ->
                    val unsigned = bytes[dataOffset + i].toInt() and 0xFF
                    ((unsigned - 128) shl 8).toShort()
                }
            }
            else -> throw IllegalArgumentException("Unsupported WAV bit depth: $bitsPerSample")
        }

        return WavData(
            sampleRate = sampleRate,
            channels = max(1, channels),
            bitsPerSample = 16,
            samples = samples
        )
    }

    fun writeWav(
        file: File,
        samples: ShortArray,
        sampleRate: Int,
        channels: Int = 1
    ) {
        file.parentFile?.mkdirs()
        val dataSize = samples.size * 2
        val byteRate = sampleRate * channels * 2
        val blockAlign = (channels * 2).toShort()

        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray(Charsets.US_ASCII))
            putInt(36 + dataSize)
            put("WAVE".toByteArray(Charsets.US_ASCII))
            put("fmt ".toByteArray(Charsets.US_ASCII))
            putInt(16) // PCM fmt chunk size
            putShort(1) // AudioFormat = PCM
            putShort(channels.toShort())
            putInt(sampleRate)
            putInt(byteRate)
            putShort(blockAlign)
            putShort(16) // BitsPerSample
            put("data".toByteArray(Charsets.US_ASCII))
            putInt(dataSize)
        }.array()

        val pcmBytes = ByteArray(dataSize)
        val pcmBuf = ByteBuffer.wrap(pcmBytes).order(ByteOrder.LITTLE_ENDIAN)
        for (s in samples) {
            pcmBuf.putShort(s)
        }

        BufferedOutputStream(FileOutputStream(file)).use { out ->
            out.write(header)
            out.write(pcmBytes)
        }
    }

    /**
     * Reverses audio samples frame-by-frame (preserving L/R channel order if stereo).
     */
    fun reverseSamples(samples: ShortArray, channels: Int = 1): ShortArray {
        val ch = max(1, channels)
        val frameCount = samples.size / ch
        val out = ShortArray(frameCount * ch)
        for (frame in 0 until frameCount) {
            val srcFrame = frameCount - 1 - frame
            for (c in 0 until ch) {
                out[frame * ch + c] = samples[srcFrame * ch + c]
            }
        }
        return out
    }

    /**
     * Trims leading & trailing quiet dead air while retaining a small natural padding margin
     * and applying a short fade-in/fade-out to prevent audio clicks.
     */
    fun trimSilence(
        samples: ShortArray,
        sampleRate: Int,
        channels: Int = 1,
        thresholdRatio: Float = 0.04f,
        paddingMs: Int = 90
    ): ShortArray {
        if (samples.isEmpty()) return samples
        val ch = max(1, channels)
        val frameCount = samples.size / ch
        if (frameCount == 0) return samples

        var peak = 0
        for (s in samples) {
            val a = abs(s.toInt())
            if (a > peak) peak = a
        }
        if (peak < 250) return samples // Too quiet overall, keep as-is

        val threshold = max(300, (peak * thresholdRatio).toInt())
        var firstVoiceFrame = 0
        while (firstVoiceFrame < frameCount) {
            var framePeak = 0
            for (c in 0 until ch) {
                framePeak = max(framePeak, abs(samples[firstVoiceFrame * ch + c].toInt()))
            }
            if (framePeak >= threshold) break
            firstVoiceFrame++
        }

        var lastVoiceFrame = frameCount - 1
        while (lastVoiceFrame > firstVoiceFrame) {
            var framePeak = 0
            for (c in 0 until ch) {
                framePeak = max(framePeak, abs(samples[lastVoiceFrame * ch + c].toInt()))
            }
            if (framePeak >= threshold) break
            lastVoiceFrame--
        }

        val padFrames = (sampleRate * paddingMs) / 1000
        val startFrame = max(0, firstVoiceFrame - padFrames)
        val endFrame = min(frameCount - 1, lastVoiceFrame + padFrames)
        if (endFrame <= startFrame) return samples

        val trimmed = samples.copyOfRange(startFrame * ch, (endFrame + 1) * ch)

        // Apply gentle 12ms fade-in / fade-out to avoid pops
        val fadeFrames = min((sampleRate * 12) / 1000, (trimmed.size / ch) / 4)
        val trimmedFrames = trimmed.size / ch
        for (f in 0 until fadeFrames) {
            val gain = f.toFloat() / fadeFrames.toFloat()
            for (c in 0 until ch) {
                val startIdx = f * ch + c
                val endIdx = (trimmedFrames - 1 - f) * ch + c
                trimmed[startIdx] = (trimmed[startIdx] * gain).toInt().toShort()
                trimmed[endIdx] = (trimmed[endIdx] * gain).toInt().toShort()
            }
        }
        return trimmed
    }

    /**
     * Normalizes recording volume gently so playback is loud and clear in a party room.
     */
    fun normalizePeak(samples: ShortArray, targetPeak: Float = 0.88f): ShortArray {
        if (samples.isEmpty()) return samples
        var peak = 0
        for (s in samples) {
            val a = abs(s.toInt())
            if (a > peak) peak = a
        }
        if (peak < 200) return samples
        val gain = min(4.5f, (32767f * targetPeak) / peak.toFloat())
        if (gain <= 1.05f) return samples
        return ShortArray(samples.size) { i ->
            (samples[i] * gain).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }

    fun processAndReverseWav(
        inputFile: File,
        trimmedForwardOut: File,
        reversedOut: File,
        normalize: Boolean = true
    ): WavData {
        val raw = readWav(inputFile)
        var cleaned = trimSilence(raw.samples, raw.sampleRate, raw.channels)
        if (normalize) {
            cleaned = normalizePeak(cleaned)
        }
        writeWav(trimmedForwardOut, cleaned, raw.sampleRate, raw.channels)
        val reversed = reverseSamples(cleaned, raw.channels)
        writeWav(reversedOut, reversed, raw.sampleRate, raw.channels)
        return raw.copy(samples = cleaned)
    }

    /**
     * Computes normalized waveform bar heights (0.08f..1.0f) for UI visualization.
     */
    fun computeWaveformBars(samples: ShortArray, barCount: Int = 36): List<Float> {
        if (samples.isEmpty() || barCount <= 0) return List(max(1, barCount)) { 0.15f }
        val chunkSize = max(1, samples.size / barCount)
        val rawLevels = FloatArray(barCount)
        var maxLevel = 0.001f

        for (i in 0 until barCount) {
            val start = i * chunkSize
            val end = min(samples.size, start + chunkSize)
            if (start >= end) {
                rawLevels[i] = 0f
                continue
            }
            var sumSq = 0.0
            for (j in start until end) {
                val n = samples[j].toDouble() / 32768.0
                sumSq += n * n
            }
            val rms = sqrt(sumSq / (end - start)).toFloat()
            rawLevels[i] = rms
            if (rms > maxLevel) maxLevel = rms
        }

        return rawLevels.map { level ->
            val norm = (level / maxLevel).coerceIn(0f, 1f)
            val shaped = kotlin.math.sqrt(norm) * 0.25f + (norm * norm) * 0.75f
            (shaped.coerceIn(0f, 1f) * 0.90f + 0.08f)
        }
    }

    /**
     * Mixes multiple WAV files simultaneously (for Karaoke Choir playback & sharing).
     * Resamples to a common mono rate if needed, normalizes with soft-limiting so voices stay crisp.
     */
    fun mixWavFiles(
        files: List<File>,
        outputFile: File,
        targetSampleRate: Int = 22050
    ): File? {
        val loaded = files.mapNotNull { f ->
            if (!f.exists()) null else runCatching { readWav(f) }.getOrNull()
        }
        if (loaded.isEmpty()) return null
        val monoTracks = loaded.map { toMonoAtRate(it, targetSampleRate) }
        val maxLen = monoTracks.maxOfOrNull { it.size } ?: 0
        if (maxLen == 0) return null

        val count = monoTracks.size
        val scale = 1.0f / sqrt(count.toFloat())
        val mixed = FloatArray(maxLen)
        var peak = 0.001f

        for (i in 0 until maxLen) {
            var sum = 0f
            for (track in monoTracks) {
                if (i < track.size) sum += track[i]
            }
            val v = sum * scale
            mixed[i] = v
            val a = abs(v)
            if (a > peak) peak = a
        }

        val normGain = min(1.8f, 0.92f / peak)
        val out = ShortArray(maxLen) { i ->
            val v = kotlin.math.tanh((mixed[i] * normGain).toDouble()).toFloat()
            (v * 32767f).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        writeWav(outputFile, out, targetSampleRate, channels = 1)
        return outputFile
    }

    /**
     * Concatenates WAV files sequentially with a short pause between clips (for Tape Rot Evolution).
     */
    fun concatWavFiles(
        files: List<File>,
        outputFile: File,
        gapMs: Int = 380,
        targetSampleRate: Int = 22050
    ): File? {
        val loaded = files.mapNotNull { f ->
            if (!f.exists()) null else runCatching { readWav(f) }.getOrNull()
        }
        if (loaded.isEmpty()) return null
        val monoTracks = loaded.map { toMonoAtRate(it, targetSampleRate) }
        val gapSamples = (targetSampleRate * gapMs) / 1000
        val totalLen = monoTracks.sumOf { it.size } + gapSamples * max(0, monoTracks.size - 1)
        if (totalLen <= 0) return null

        val out = ShortArray(totalLen)
        var cursor = 0
        monoTracks.forEachIndexed { idx, track ->
            for (s in track) {
                out[cursor++] = (s * 32767f).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            if (idx < monoTracks.lastIndex) {
                cursor += gapSamples
            }
        }
        writeWav(outputFile, out, targetSampleRate, channels = 1)
        return outputFile
    }

    private fun toMonoAtRate(wav: WavData, targetRate: Int): FloatArray {
        val ch = max(1, wav.channels)
        val frames = wav.samples.size / ch
        if (frames == 0) return FloatArray(0)
        val mono = FloatArray(frames) { f ->
            var s = 0f
            for (c in 0 until ch) {
                s += wav.samples[f * ch + c].toFloat() / 32768f
            }
            s / ch.toFloat()
        }
        if (wav.sampleRate == targetRate || wav.sampleRate <= 0) return mono
        val ratio = wav.sampleRate.toDouble() / targetRate.toDouble()
        val outLen = max(1, (frames / ratio).toInt())
        return FloatArray(outLen) { i ->
            val srcPos = i * ratio
            val idx = srcPos.toInt().coerceIn(0, frames - 1)
            val nextIdx = min(frames - 1, idx + 1)
            val frac = (srcPos - idx).toFloat()
            mono[idx] * (1f - frac) + mono[nextIdx] * frac
        }
    }

    /**
     * Decodes a bundled offline MP3 asset into 16-bit mono PCM WAV files (trimmed/normalized forward + reversed).
     */
    fun decodeMp3ToWav(
        mp3File: File,
        trimmedForwardOut: File,
        reversedOut: File,
        normalize: Boolean = true
    ): WavData {
        val extractor = MediaExtractor()
        var codec: MediaCodec? = null
        val pcmStream = ByteArrayOutputStream()
        var sampleRate = 24000
        var channels = 1

        try {
            extractor.setDataSource(mp3File.absolutePath)
            var trackIndex = -1
            var mime = "audio/mpeg"
            for (i in 0 until extractor.trackCount) {
                val fmt = extractor.getTrackFormat(i)
                val m = fmt.getString(MediaFormat.KEY_MIME) ?: continue
                if (m.startsWith("audio/")) {
                    trackIndex = i
                    mime = m
                    if (fmt.containsKey(MediaFormat.KEY_SAMPLE_RATE)) {
                        sampleRate = fmt.getInteger(MediaFormat.KEY_SAMPLE_RATE)
                    }
                    if (fmt.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) {
                        channels = fmt.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
                    }
                    break
                }
            }
            require(trackIndex >= 0) { "No audio track in ${mp3File.name}" }
            extractor.selectTrack(trackIndex)
            val inputFormat = extractor.getTrackFormat(trackIndex)

            codec = MediaCodec.createDecoderByType(mime).also {
                it.configure(inputFormat, null, null, 0)
                it.start()
            }

            val info = MediaCodec.BufferInfo()
            var inputDone = false
            var outputDone = false
            while (!outputDone) {
                if (!inputDone) {
                    val inIdx = codec.dequeueInputBuffer(10_000L)
                    if (inIdx >= 0) {
                        val inBuf = codec.getInputBuffer(inIdx)
                        if (inBuf != null) {
                            val sampleSize = extractor.readSampleData(inBuf, 0)
                            if (sampleSize < 0) {
                                codec.queueInputBuffer(
                                    inIdx, 0, 0, 0L,
                                    MediaCodec.BUFFER_FLAG_END_OF_STREAM
                                )
                                inputDone = true
                            } else {
                                codec.queueInputBuffer(inIdx, 0, sampleSize, extractor.sampleTime, 0)
                                extractor.advance()
                            }
                        }
                    }
                }

                val outIdx = codec.dequeueOutputBuffer(info, 10_000L)
                when {
                    outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        val outFmt = codec.outputFormat
                        if (outFmt.containsKey(MediaFormat.KEY_SAMPLE_RATE)) {
                            sampleRate = outFmt.getInteger(MediaFormat.KEY_SAMPLE_RATE)
                        }
                        if (outFmt.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) {
                            channels = outFmt.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
                        }
                    }
                    outIdx >= 0 -> {
                        val outBuf = codec.getOutputBuffer(outIdx)
                        if (outBuf != null && info.size > 0) {
                            val chunk = ByteArray(info.size)
                            outBuf.position(info.offset)
                            outBuf.limit(info.offset + info.size)
                            outBuf.get(chunk)
                            pcmStream.write(chunk)
                        }
                        codec.releaseOutputBuffer(outIdx, false)
                        if ((info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                            outputDone = true
                        }
                    }
                }
            }
        } finally {
            runCatching { codec?.stop() }
            runCatching { codec?.release() }
            runCatching { extractor.release() }
        }

        val pcmBytes = pcmStream.toByteArray()
        require(pcmBytes.size >= 4) { "Decoded PCM empty for ${mp3File.name}" }
        val totalShorts = pcmBytes.size / 2
        val rawShorts = ShortArray(totalShorts)
        ByteBuffer.wrap(pcmBytes).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().get(rawShorts)

        val ch = max(1, channels)
        val monoSamples = if (ch == 1) {
            rawShorts
        } else {
            val frames = rawShorts.size / ch
            ShortArray(frames) { f ->
                var acc = 0
                for (c in 0 until ch) {
                    acc += rawShorts[f * ch + c].toInt()
                }
                (acc / ch).toShort()
            }
        }

        var cleaned = trimSilence(monoSamples, sampleRate, 1)
        if (normalize) {
            cleaned = normalizePeak(cleaned)
        }
        writeWav(trimmedForwardOut, cleaned, sampleRate, 1)
        val reversed = reverseSamples(cleaned, 1)
        writeWav(reversedOut, reversed, sampleRate, 1)
        return WavData(sampleRate = sampleRate, channels = 1, bitsPerSample = 16, samples = cleaned)
    }

    private fun readFourCC(bytes: ByteArray, offset: Int): String =
        String(bytes, offset, 4, Charsets.US_ASCII)
}
