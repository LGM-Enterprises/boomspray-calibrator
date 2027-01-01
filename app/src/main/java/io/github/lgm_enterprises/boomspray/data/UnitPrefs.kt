package io.github.lgm_enterprises.boomspray.data

import io.github.lgm_enterprises.boomspray.domain.model.AreaUnit
import io.github.lgm_enterprises.boomspray.domain.model.PressureUnit

/** Units the user last chose, used for every job. */
interface UnitPrefs {
    var pressure: PressureUnit
    var area: AreaUnit
}
