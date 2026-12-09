package com.nurrels.game.audio

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/**
 * Crisp hardware haptic engine using Android's native Vibrator / VibratorManager
 * so every wheel tick, dice clack, and special roll feels tactile and unmistakable.
 */
class HapticEngine(context: Context) {
    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val mgr = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        mgr?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    /** Snappy mechanical tick fired every time a category passes the wheel pointer. */
    fun wheelTick(intensity: Float = 1.0f) {
        val amp = (130 + 95 * intensity).toInt().coerceIn(80, 240)
        oneShot(14L, amp)
    }

    /** Crisp woody clack fired on every single dice tumble step. */
    fun diceClack(stepProgress: Float = 0.5f) {
        val dur = (16L + (stepProgress * 10L).toLong()).coerceIn(14L, 28L)
        val amp = (170 + (stepProgress * 70f).toInt()).coerceIn(140, 255)
        oneShot(dur, amp)
    }

    /** Satisfying lock-in thump when wheel or normal dice lands. */
    fun landThump() {
        waveform(longArrayOf(0, 32, 35, 48), intArrayOf(0, 210, 0, 255))
    }

    /** Shimmering angelic pulse when landing on a lucky 1! */
    fun goldenOne() {
        waveform(longArrayOf(0, 22, 45, 22, 45, 55), intArrayOf(0, 140, 0, 190, 0, 255))
    }

    /** Heavy booming triple-rumble when landing on a cursed flaming 6! */
    fun devilSix() {
        waveform(longArrayOf(0, 75, 40, 95, 45, 140), intArrayOf(0, 240, 0, 255, 0, 255))
    }

    /** Short tactile confirmation tap. */
    fun tap() {
        oneShot(18L, 175)
    }

    /** Faint countdown pulse for the last 5 seconds. */
    fun countdownPulse(urgent: Boolean) {
        oneShot(if (urgent) 24L else 12L, if (urgent) 190 else 110)
    }

    /**
     * Continuous gentle cassette-motor haptic buzz while holding the record button,
     * giving tactile confidence that recording is live.
     */
    fun startRecordingBuzz() {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        try {
            // Repeats from index 0: 32ms soft hum, 68ms pause
            v.vibrate(
                VibrationEffect.createWaveform(
                    longArrayOf(0, 32, 68),
                    intArrayOf(0, 74, 0),
                    0
                )
            )
        } catch (_: Throwable) {
        }
    }

    fun stopRecordingBuzz() {
        try {
            vibrator?.cancel()
        } catch (_: Throwable) {
        }
    }

    private fun oneShot(durationMs: Long, amplitude: Int) {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        try {
            v.vibrate(VibrationEffect.createOneShot(durationMs, amplitude.coerceIn(1, 255)))
        } catch (_: Throwable) {
        }
    }

    private fun waveform(timings: LongArray, amplitudes: IntArray) {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        try {
            v.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
        } catch (_: Throwable) {
        }
    }
}
