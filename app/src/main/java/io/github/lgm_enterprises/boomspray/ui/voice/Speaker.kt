package io.github.lgm_enterprises.boomspray.ui.voice

import android.content.Context
import android.media.AudioAttributes
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

/** Says sentences aloud, one after another. */
interface Speaker {
    /** Waits [afterMs] first, for a beep to finish. */
    fun say(text: String, afterMs: Long = 0)

    fun stop()
}

/** Used when spoken prompts are off. */
private object Silent : Speaker {
    override fun say(text: String, afterMs: Long) = Unit
    override fun stop() = Unit
}

/** A speaker for as long as its caller is on screen. Does nothing when [on] is false. */
@Composable
fun rememberSpeaker(on: Boolean): Speaker {
    val context = LocalContext.current
    val phone = remember(on, context) { if (on) PhoneSpeaker(context.applicationContext) else null }
    DisposableEffect(phone) { onDispose { phone?.close() } }
    return phone ?: Silent
}

/** Uses the phone's own text-to-speech. Stays silent if the phone has none. */
private class PhoneSpeaker(context: Context) : Speaker {
    private var ready = false

    /** Sentences asked for before the phone's speech service has started. */
    private val waiting = mutableListOf<Pair<String, Long>>()

    private val speech = TextToSpeech(context) { status -> if (status == TextToSpeech.SUCCESS) onReady() }

    override fun say(text: String, afterMs: Long) {
        if (!ready) {
            waiting += text to afterMs
            return
        }
        if (afterMs > 0) speech.playSilentUtterance(afterMs, TextToSpeech.QUEUE_ADD, null)
        speech.speak(text, TextToSpeech.QUEUE_ADD, null, text)
    }

    override fun stop() {
        waiting.clear()
        if (ready) speech.stop()
    }

    fun close() {
        waiting.clear()
        ready = false
        speech.shutdown()
    }

    private fun onReady() {
        // The prompts are in English, whatever language the phone is set to.
        val locale = Locale.getDefault().takeIf { it.language == Locale.ENGLISH.language } ?: Locale.ENGLISH
        speech.setLanguage(locale)
        // Same volume control as the beep.
        speech.setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build(),
        )
        ready = true
        waiting.forEach { (text, afterMs) -> say(text, afterMs) }
        waiting.clear()
    }
}
