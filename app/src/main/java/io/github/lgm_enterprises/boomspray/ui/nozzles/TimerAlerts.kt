package io.github.lgm_enterprises.boomspray.ui.nozzles

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/** Sounds and vibration for the collection timer. */
object TimerAlerts {
    private const val BEEP_MS = 1500
    private const val START_BEEP_MS = 400

    fun finished(context: Context) {
        beep(BEEP_MS)
        vibrate(context)
    }

    /** Short beep: put the jug under the nozzle now. */
    fun started() = beep(START_BEEP_MS)

    private fun beep(durationMs: Int) {
        val tone = runCatching { ToneGenerator(AudioManager.STREAM_ALARM, ToneGenerator.MAX_VOLUME) }
            .getOrNull() ?: return
        tone.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, durationMs)
        Handler(Looper.getMainLooper()).postDelayed({ tone.release() }, durationMs + 200L)
    }

    private fun vibrate(context: Context) {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Vibrator::class.java)
        }
        vibrator?.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 400, 200, 400, 200, 400), -1))
    }
}
