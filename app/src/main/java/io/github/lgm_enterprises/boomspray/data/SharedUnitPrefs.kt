package io.github.lgm_enterprises.boomspray.data

import android.content.Context
import androidx.core.content.edit
import io.github.lgm_enterprises.boomspray.domain.model.AreaUnit
import io.github.lgm_enterprises.boomspray.domain.model.PressureUnit
import io.github.lgm_enterprises.boomspray.domain.model.UnitSystem

/** [UnitPrefs] stored in the app's private SharedPreferences file. Metric, bar and hectares until changed. */
class SharedUnitPrefs(context: Context) : UnitPrefs {
    private val prefs = context.getSharedPreferences("units", Context.MODE_PRIVATE)

    override var pressure: PressureUnit
        get() = PressureUnit.fromLabel(prefs.getString(KEY_PRESSURE, null))
        set(value) = prefs.edit { putString(KEY_PRESSURE, value.label) }

    override var area: AreaUnit
        get() = AreaUnit.fromLabel(prefs.getString(KEY_AREA, null))
        set(value) = prefs.edit { putString(KEY_AREA, value.label) }

    override var system: UnitSystem
        get() = UnitSystem.fromLabel(prefs.getString(KEY_SYSTEM, null))
        set(value) = prefs.edit { putString(KEY_SYSTEM, value.label) }

    private companion object {
        const val KEY_PRESSURE = "pressure"
        const val KEY_AREA = "area"
        const val KEY_SYSTEM = "system"
    }
}
