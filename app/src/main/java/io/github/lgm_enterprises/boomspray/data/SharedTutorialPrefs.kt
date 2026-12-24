package io.github.lgm_enterprises.boomspray.data

import android.content.Context
import androidx.core.content.edit

/** [TutorialPrefs] stored in the app's private SharedPreferences file. */
class SharedTutorialPrefs(context: Context) : TutorialPrefs {
    private val prefs = context.getSharedPreferences("tutorial", Context.MODE_PRIVATE)

    override var seen: Boolean
        get() = prefs.getBoolean(KEY_SEEN, false)
        set(value) = prefs.edit { putBoolean(KEY_SEEN, value) }

    override var demoJobId: Long?
        get() = getId(KEY_DEMO)
        set(value) = putId(KEY_DEMO, value)

    override var returnJobId: Long?
        get() = getId(KEY_RETURN)
        set(value) = putId(KEY_RETURN, value)

    private fun getId(key: String): Long? = if (prefs.contains(key)) prefs.getLong(key, 0) else null

    private fun putId(key: String, value: Long?) = prefs.edit {
        if (value == null) remove(key) else putLong(key, value)
    }

    private companion object {
        const val KEY_SEEN = "seen"
        const val KEY_DEMO = "demo_job_id"
        const val KEY_RETURN = "return_job_id"
    }
}
