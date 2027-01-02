package io.github.lgm_enterprises.boomspray.data

import io.github.lgm_enterprises.boomspray.domain.model.AreaUnit
import io.github.lgm_enterprises.boomspray.domain.model.PressureUnit
import io.github.lgm_enterprises.boomspray.domain.model.UnitSystem

/** Units the user last chose, used for every job. */
interface UnitPrefs {
    var pressure: PressureUnit
    var area: AreaUnit

    /** For everything else. Choosing it also sets the pressure and area units. */
    var system: UnitSystem
}
