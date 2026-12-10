package com.nurrels.game.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

class SoundEffects {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val sampleRate = 22050

    fun playWheelTick(pitchMultiplier: Float = 1.0f) {
        val pcm = buildSweep(24, 900f * pitchMultiplier, 460f * pitchMultiplier, 15f, 0.42f)
        emit(pcm)
    }

    /** Faint subtle clock tick for the final 5 seconds of the 30s guess timer. */
    fun playCountdownTick(urgent: Boolean = false) {
        val start = if (urgent) 1280f else 1040f
        val end = if (urgent) 780f else 620f
        val pcm = buildSweep(22, start, end, 22f, if (urgent) 0.24f else 0.16f)
        emit(pcm)
    }

    fun playDiceClack() {
        val base = 320f + Random.nextFloat() * 260f
        val count = (sampleRate * 36) / 1000
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toFloat() / count
            phase += 2.0 * PI * base / sampleRate
            val env = exp(-14.0 * t)
            val mix = sin(phase) * 0.55 + (Random.nextDouble() * 2.0 - 1.0) * 0.45
            out[i] = (mix * env * 14000.0).toInt().coerceIn(-32767, 32767).toShort()
        }
        emit(out)
    }

    /** Golden angelic chord for rolling a lucky 1! */
    fun playHeavenlyChime() {
        val parts = listOf(
            buildSweep(160, 523.25f, 523.25f, 4.5f, 0.36f), // C5
            buildSweep(160, 659.25f, 659.25f, 4.5f, 0.36f), // E5
            buildSweep(180, 783.99f, 783.99f, 4.2f, 0.38f), // G5
            buildSweep(220, 987.77f, 987.77f, 3.8f, 0.38f), // B5
            buildSweep(440, 1174.66f, 1174.66f, 3.2f, 0.44f) // D6 shimmer
        )
        emit(joinWithOverlap(parts, 90))
    }

    /** Sinister fiery tritone rumble for rolling a cursed 6! */
    fun playDevilRumble() {
        val parts = listOf(
            buildSweep(180, 220f, 155.56f, 3.5f, 0.48f), // A3 -> Eb3 tritone
            buildSweep(420, 146.83f, 82.41f, 2.8f, 0.54f) // Low fiery drop
        )
        emit(joinWithOverlap(parts, 35))
    }

    fun playLandChime() {
        val parts = listOf(
            buildSweep(105, 523.25f, 523.25f, 7f, 0.45f),
            buildSweep(105, 659.25f, 659.25f, 7f, 0.45f),
            buildSweep(210, 783.99f, 783.99f, 5f, 0.50f)
        )
        emit(joinWithOverlap(parts, 42))
    }

    fun playSuccessFanfare() {
        val parts = listOf(
            buildSweep(95, 523.25f, 523.25f, 6f, 0.44f),
            buildSweep(95, 659.25f, 659.25f, 6f, 0.44f),
            buildSweep(105, 783.99f, 783.99f, 5f, 0.44f),
            buildSweep(320, 1046.5f, 1046.5f, 3.8f, 0.54f)
        )
        emit(joinWithOverlap(parts, 28))
    }

    fun playFailBuzzer() {
        val parts = listOf(
            buildSweep(170, 310f, 285f, 4f, 0.40f),
            buildSweep(320, 230f, 172f, 3.5f, 0.44f)
        )
        emit(joinWithOverlap(parts, 18))
    }

    fun playPop() {
        emit(buildSweep(44, 420f, 760f, 10f, 0.38f))
    }

    /** Crisp mechanical cassette-deck button click on UI taps. */
    fun playTapeClick() {
        val count = (sampleRate * 22) / 1000
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toFloat() / count
            phase += 2.0 * PI * (1350.0 - 650.0 * t) / sampleRate
            val env = exp(-28.0 * t)
            val snap = sin(phase) * 0.65 + (Random.nextDouble() * 2.0 - 1.0) * 0.35
            out[i] = (snap * env * 13500.0).toInt().coerceIn(-32767, 32767).toShort()
        }
        emit(out)
    }

    /** Fast-forward / rewind cassette motor whirr when flipping or reversing audio. */
    fun playTapeWhirr() {
        val count = (sampleRate * 190) / 1000
        val out = ShortArray(count)
        var motorPhase = 0.0
        var flutterPhase = 0.0
        for (i in 0 until count) {
            val t = i.toFloat() / count
            val freq = 340.0 + 480.0 * sin(PI * t)
            motorPhase += 2.0 * PI * freq / sampleRate
            flutterPhase += 2.0 * PI * 42.0 / sampleRate
            val env = sin(PI * t) * (0.75 + 0.25 * sin(flutterPhase))
            val hiss = (Random.nextDouble() * 2.0 - 1.0) * 0.22
            val tone = sin(motorPhase) * 0.55 + sin(motorPhase * 2.03) * 0.23 + hiss
            out[i] = (tone * env * 9500.0).toInt().coerceIn(-32767, 32767).toShort()
        }
        emit(out)
    }

    /** Chunky mechanical cassette-eject clunk between rounds. */
    fun playTapeEject() {
        val thud = buildSweep(55, 195f, 82f, 18f, 0.45f)
        val latch = buildSweep(34, 860f, 520f, 22f, 0.36f)
        emit(joinWithOverlap(listOf(thud, latch), 12))
    }

    private fun buildSweep(
        durationMs: Int,
        startHz: Float,
        endHz: Float,
        decayRate: Float,
        gain: Float
    ): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toFloat() / count
            val freq = startHz + (endHz - startHz) * t
            phase += 2.0 * PI * freq / sampleRate
            val env = exp(-decayRate * t) * if (i < 40) i / 40f else 1f
            val v = (sin(phase) + 0.25 * sin(2.0 * phase)) * env * gain * 26000.0
            out[i] = v.toInt().coerceIn(-32767, 32767).toShort()
        }
        return out
    }

    private fun joinWithOverlap(clips: List<ShortArray>, overlapMs: Int): ShortArray {
        val overlap = (sampleRate * overlapMs) / 1000
        val total = clips.sumOf { it.size } - overlap * (clips.size - 1).coerceAtLeast(0)
        val out = ShortArray(total.coerceAtLeast(1))
        var cursor = 0
        for (clip in clips) {
            for (i in clip.indices) {
                val idx = cursor + i
                if (idx in out.indices) {
                    out[idx] = (out[idx].toInt() + clip[i].toInt())
                        .coerceIn(-32767, 32767)
                        .toShort()
                }
            }
            cursor += (clip.size - overlap).coerceAtLeast(1)
        }
        return out
    }

    private fun emit(samples: ShortArray) {
        if (samples.isEmpty()) return
        scope.launch {
            try {
                val byteLen = samples.size * 2
                val minBytes = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(byteLen)

                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBytes)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(samples, 0, samples.size)
                track.play()
                delay((samples.size * 1000L) / sampleRate + 60L)
                track.stop()
                track.release()
            } catch (_: Throwable) {
            }
        }
    }
}
