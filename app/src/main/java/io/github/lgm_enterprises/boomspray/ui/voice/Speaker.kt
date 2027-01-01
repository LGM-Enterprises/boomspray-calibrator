package io.github.lgm_enterprises.boomspray.ui.voice

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/** Says sentences aloud, one after another. */
interface Speaker {
    fun say(text: String)

    /** Returns once [text] has been said, so the app doesn't listen to itself. */
    suspend fun sayAndWait(text: String)

    fun stop()
}

/** Used when spoken prompts are off. */
private object Silent : Speaker {
    override fun say(text: String) = Unit
    override suspend fun sayAndWait(text: String) = Unit
    override fun stop() = Unit
}

/** A speaker for as long as its caller is on screen. Does nothing when [on] is false. */
@Composable
fun rememberSpeaker(on: Boolean, voiceName: String?): Speaker =
    if (on) rememberPhoneSpeaker(voiceName) else Silent

/** The phone's own speech, for as long as its caller is on screen. */
@Composable
fun rememberPhoneSpeaker(voiceName: String?): PhoneSpeaker {
    val context = LocalContext.current
    val phone = remember(context) { PhoneSpeaker(context.applicationContext) }
    LaunchedEffect(phone, voiceName) { phone.choose(voiceName) }
    DisposableEffect(phone) { onDispose { phone.close() } }
    return phone
}
