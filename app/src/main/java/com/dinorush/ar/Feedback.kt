package com.dinorush.ar

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/** Sound effects and haptics: roar, footstep thumps and the reveal rumble. */
class Feedback(context: Context) {

    private val pool = SoundPool.Builder()
        .setMaxStreams(6)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    private val roarId = pool.load(context, R.raw.roar, 1)
    private val stepId = pool.load(context, R.raw.step, 1)

    private val vibrator: Vibrator? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }

    var hapticsEnabled = true

    fun roar(volume: Float = 1f) {
        pool.play(roarId, volume, volume, 2, 0, 1f)
        vibrate(longArrayOf(0, 120, 60, 420), intArrayOf(0, 180, 0, 255))
    }

    /** Pitch drops slightly for bigger dinosaurs so they sound heavier. */
    fun step(volume: Float, pitch: Float) {
        pool.play(stepId, volume, volume, 1, 0, pitch.coerceIn(0.5f, 2f))
        if (volume > 0.15f) vibrate(longArrayOf(0, 40), intArrayOf(0, (volume * 255).toInt().coerceIn(40, 255)))
    }

    fun rumble() {
        vibrate(
            longArrayOf(0, 90, 70, 110, 60, 160, 50, 260),
            intArrayOf(0, 90, 0, 140, 0, 200, 0, 255)
        )
    }

    private fun vibrate(timings: LongArray, amplitudes: IntArray) {
        if (!hapticsEnabled) return
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        val amps = if (v.hasAmplitudeControl()) amplitudes else IntArray(amplitudes.size) { if (it % 2 == 1) 255 else 0 }
        v.vibrate(VibrationEffect.createWaveform(timings, amps, -1))
    }

    fun release() = pool.release()
}
