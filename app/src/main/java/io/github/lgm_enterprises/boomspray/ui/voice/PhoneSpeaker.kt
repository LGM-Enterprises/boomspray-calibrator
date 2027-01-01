package io.github.lgm_enterprises.boomspray.ui.voice

import android.content.Context
import android.media.AudioAttributes
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Locale

/** Uses the phone's own text-to-speech. Stays silent if the phone has none. */
class PhoneSpeaker(context: Context) : Speaker {
    private var ready = false
    private var voiceName: String? = null

    /** Sentences asked for before the phone's speech service has started. */
    private val waiting = mutableListOf<Pair<String, Long>>()

    /** The phone's English voices that work offline. Empty until the speech service has started. */
    var voices by mutableStateOf<List<VoiceOption>>(emptyList())
        private set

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

    /** Uses the voice with this name from now on, or the phone's usual one if it is null or no longer there. */
    fun choose(name: String?) {
        voiceName = name
        if (ready) applyVoice()
    }

    fun close() {
        waiting.clear()
        ready = false
        speech.shutdown()
    }

    private fun onReady() {
        voices = offlineVoices().map { VoiceOption(it.name, it.locale.country, VoiceCatalogue.genderOf(it.name)) }
        applyVoice()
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

    private fun applyVoice() {
        // The prompts are in English, whatever language the phone is set to.
        speech.setLanguage(englishLocale())
        val wanted = voiceName ?: return
        offlineVoices().firstOrNull { it.name == wanted }?.let { speech.voice = it }
    }

    /** Some speech services fail when asked for their voices, which should only cost the choice of voice. */
    private fun offlineVoices(): List<Voice> = runCatching { speech.voices?.toList() }.getOrNull().orEmpty().filter {
        it.locale.language == Locale.ENGLISH.language &&
            !it.isNetworkConnectionRequired &&
            TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED !in it.features.orEmpty()
    }
}

/** The phone's own kind of English, or plain English if it is set to another language. */
fun englishLocale(): Locale =
    Locale.getDefault().takeIf { it.language == Locale.ENGLISH.language } ?: Locale.ENGLISH
