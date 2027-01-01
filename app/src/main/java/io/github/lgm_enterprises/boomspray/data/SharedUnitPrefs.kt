package io.github.lgm_enterprises.boomspray.data

import android.content.Context
import androidx.core.content.edit
import io.github.lgm_enterprises.boomspray.domain.model.PressureUnit

/** [UnitPrefs] stored in the app's private SharedPreferences file. Bar until changed. */
class SharedUnitPrefs(context: Context) : UnitPrefs {
    private val prefs = context.getSharedPreferences("units", Context.MODE_PRIVATE)

    override var pressure: PressureUnit
        get() = PressureUnit.fromLabel(prefs.getString(KEY_PRESSURE, null))
        set(value) = prefs.edit { putString(KEY_PRESSURE, value.label) }

    private companion object {
        const val KEY_PRESSURE = "pressure"
    }
}
