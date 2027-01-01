package io.github.lgm_enterprises.boomspray.data

import android.content.Context
import androidx.core.content.edit

/** [VoicePrefs] stored in the app's private SharedPreferences file. On until turned off. */
class SharedVoicePrefs(context: Context) : VoicePrefs {
    private val prefs = context.getSharedPreferences("voice", Context.MODE_PRIVATE)

    override var on: Boolean
        get() = prefs.getBoolean(KEY_ON, true)
        set(value) = prefs.edit { putBoolean(KEY_ON, value) }

    override var voiceName: String?
        get() = prefs.getString(KEY_VOICE, null)
        set(value) = prefs.edit { putString(KEY_VOICE, value) }

    private companion object {
        const val KEY_ON = "spoken_prompts"
        const val KEY_VOICE = "voice_name"
    }
}
