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
    private const val BEEP_MS = 200
    private const val BEEP_GAP_MS = 150
    private const val START_BEEP_MS = 400

    /** How long the closing beeps and buzz last, so listening can start after them. */
    const val FINISH_MS = 1_600L

    /** Two beeps and a buzz: time is up. */
    fun finished(context: Context) {
        beep(BEEP_MS)
        Handler(Looper.getMainLooper()).postDelayed({ beep(BEEP_MS) }, (BEEP_MS + BEEP_GAP_MS).toLong())
        vibrate(context)
    }

    /** One beep for each of the last seconds. */
    fun tick() = beep(BEEP_MS)

    /** Longer beep: put the jug under the nozzle now. */
    fun started() = beep(START_BEEP_MS)

    /** A steady tone, so each call is heard as one beep. */
    private fun beep(durationMs: Int) {
        val tone = runCatching { ToneGenerator(AudioManager.STREAM_ALARM, ToneGenerator.MAX_VOLUME) }
            .getOrNull() ?: return
        tone.startTone(ToneGenerator.TONE_DTMF_D, durationMs)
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
