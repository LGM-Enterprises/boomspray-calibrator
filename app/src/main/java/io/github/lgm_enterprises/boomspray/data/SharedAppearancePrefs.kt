package io.github.lgm_enterprises.boomspray.data

import android.content.Context
import androidx.core.content.edit
import io.github.lgm_enterprises.boomspray.domain.model.Appearance
import io.github.lgm_enterprises.boomspray.domain.model.ThemeColour
import io.github.lgm_enterprises.boomspray.domain.model.ThemeMode

/** [AppearancePrefs] stored in the app's private SharedPreferences file. */
class SharedAppearancePrefs(context: Context) : AppearancePrefs {
    private val prefs = context.getSharedPreferences("appearance", Context.MODE_PRIVATE)

    override var appearance: Appearance
        get() = Appearance(
            ThemeMode.fromName(prefs.getString(KEY_MODE, null)),
            ThemeColour.fromName(prefs.getString(KEY_COLOUR, null)),
        )
        set(value) = prefs.edit {
            putString(KEY_MODE, value.mode.name)
            putString(KEY_COLOUR, value.colour.name)
        }

    private companion object {
        const val KEY_MODE = "mode"
        const val KEY_COLOUR = "colour"
    }
}
