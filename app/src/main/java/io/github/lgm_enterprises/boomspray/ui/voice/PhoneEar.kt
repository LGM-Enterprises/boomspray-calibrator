package io.github.lgm_enterprises.boomspray.ui.voice

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withTimeoutOrNull

/** True if the phone can recognise speech without sending it anywhere. */
fun canListenOffline(context: Context): Boolean =
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && SpeechRecognizer.isOnDeviceRecognitionAvailable(context)

/** An ear for as long as its caller is on screen, or null when voice input is off or the phone can't do it. */
@Composable
fun rememberEar(on: Boolean): Ear? {
    val context = LocalContext.current
    if (!on || Build.VERSION.SDK_INT < Build.VERSION_CODES.S || !canListenOffline(context)) return null
    val ear = remember(context) { PhoneEar(context.applicationContext) }
    DisposableEffect(ear) { onDispose { ear.close() } }
    return ear
}

/** Android's on-device speech recognition. Use it on the main thread only. */
@RequiresApi(Build.VERSION_CODES.S)
private class PhoneEar(context: Context) : Ear {
    private val recogniser = SpeechRecognizer.createOnDeviceSpeechRecognizer(context)

    private val request = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        .putExtra(RecognizerIntent.EXTRA_LANGUAGE, language())
        .putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, MAX_GUESSES)

    override suspend fun listen(): Heard {
        val answer = CompletableDeferred<Heard>()
        return try {
            recogniser.setRecognitionListener(AnswerListener(answer))
            recogniser.startListening(request)
            withTimeoutOrNull(GIVE_UP_MS) { answer.await() } ?: Heard.Glitch
        } catch (_: SecurityException) {
            Heard.Failed(EarProblem.NO_PERMISSION)
        } finally {
            // Also runs when the user stops the round, so the microphone is never left on.
            runCatching { recogniser.cancel() }
        }.also { if (it == Heard.Failed(EarProblem.NO_ENGLISH)) downloadEnglish() }
    }

    fun close() {
        runCatching { recogniser.destroy() }
    }

    private fun downloadEnglish() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        runCatching { recogniser.triggerModelDownload(request) }
    }

    private companion object {
        const val MAX_GUESSES = 5
        const val GIVE_UP_MS = 20_000L

        /** Speech recognition needs a country, and the app is written for Australia. */
        fun language(): String = englishLocale().takeIf { it.country.isNotEmpty() }?.toLanguageTag() ?: "en-AU"
    }
}

/** Passes on the result of listening once. */
@RequiresApi(Build.VERSION_CODES.S)
private class AnswerListener(private val answer: CompletableDeferred<Heard>) : RecognitionListener {

    override fun onResults(results: Bundle?) {
        val guesses = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION).orEmpty()
        answer.complete(if (guesses.all { it.isBlank() }) Heard.Nothing else Heard.Words(guesses))
    }

    override fun onError(error: Int) {
        val heard = when (error) {
            SpeechRecognizer.ERROR_NO_MATCH, SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> Heard.Nothing
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> Heard.Failed(EarProblem.NO_PERMISSION)
            SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED, SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE ->
                Heard.Failed(EarProblem.NO_ENGLISH)
            else -> Heard.Glitch
        }
        answer.complete(heard)
    }

    override fun onReadyForSpeech(params: Bundle?) = Unit
    override fun onBeginningOfSpeech() = Unit
    override fun onRmsChanged(rmsdB: Float) = Unit
    override fun onBufferReceived(buffer: ByteArray?) = Unit
    override fun onEndOfSpeech() = Unit
    override fun onPartialResults(partialResults: Bundle?) = Unit
    override fun onEvent(eventType: Int, params: Bundle?) = Unit
}
