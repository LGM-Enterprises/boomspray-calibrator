package io.github.lgm_enterprises.boomspray.ui.voice

import android.content.Context
import android.media.AudioAttributes
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Locale
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withTimeoutOrNull

/** Longest wait for a sentence, which takes a few seconds. */
private const val LONGEST_MS = 12_000L

/** Uses the phone's own text-to-speech. Stays silent if the phone has none. */
class PhoneSpeaker(context: Context) : Speaker {
    private var ready = false
    private var voiceName: String? = null

    /** Sentences asked for before the phone's speech service has started. */
    private val waiting = mutableListOf<String>()

    /** Sentences that [sayAndWait] is waiting for, by utterance id. Finished ones are reported on another thread. */
    private val unfinished = ConcurrentHashMap<String, CompletableDeferred<Unit>>()

    /** The phone's English voices that work offline. Empty until the speech service has started. */
    var voices by mutableStateOf<List<VoiceOption>>(emptyList())
        private set

    private val speech = TextToSpeech(context) { status -> if (status == TextToSpeech.SUCCESS) onReady() }

    override fun say(text: String) {
        if (ready) speak(text, id = text) else waiting += text
    }

    override suspend fun sayAndWait(text: String) {
        if (!ready) return
        val id = UUID.randomUUID().toString()
        val done = CompletableDeferred<Unit>()
        unfinished[id] = done
        try {
            speak(text, id)
            // Some speech services never report back.
            withTimeoutOrNull(LONGEST_MS) { done.await() }
        } finally {
            unfinished.remove(id)
        }
    }

    private fun speak(text: String, id: String) {
        val result = speech.speak(text, TextToSpeech.QUEUE_ADD, null, id)
        if (result == TextToSpeech.ERROR) unfinished[id]?.complete(Unit)
    }

    override fun stop() {
        waiting.clear()
        if (ready) speech.stop()
    }

    /** Uses the voice that [VoiceCatalogue.pick] finds for this saved name from now on. */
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
        speech.setOnUtteranceProgressListener(FinishedListener { id -> unfinished[id]?.complete(Unit) })
        ready = true
        waiting.forEach(::say)
        waiting.clear()
    }

    private fun applyVoice() {
        // The prompts are in English, whatever language the phone is set to.
        speech.setLanguage(englishLocale())
        val wanted = VoiceCatalogue.pick(voices, voiceName) ?: return
        offlineVoices().firstOrNull { it.name == wanted }?.let { speech.voice = it }
    }

    /** Some speech services fail when asked for their voices, which should only cost the choice of voice. */
    private fun offlineVoices(): List<Voice> = runCatching { speech.voices?.toList() }.getOrNull().orEmpty().filter {
        it.locale.language == Locale.ENGLISH.language &&
            !it.isNetworkConnectionRequired &&
            TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED !in it.features.orEmpty()
    }
}

/** Calls [onFinished] with the utterance id, however the sentence ended. */
private class FinishedListener(private val onFinished: (String) -> Unit) : UtteranceProgressListener() {
    override fun onStart(utteranceId: String) = Unit
    override fun onDone(utteranceId: String) = onFinished(utteranceId)
    override fun onStop(utteranceId: String, interrupted: Boolean) = onFinished(utteranceId)
    override fun onError(utteranceId: String, errorCode: Int) = onFinished(utteranceId)

    @Deprecated("Replaced by the version with an error code, but still abstract")
    override fun onError(utteranceId: String) = onFinished(utteranceId)
}

/** The phone's own kind of English, or plain English if it is set to another language. */
fun englishLocale(): Locale =
    Locale.getDefault().takeIf { it.language == Locale.ENGLISH.language } ?: Locale.ENGLISH
