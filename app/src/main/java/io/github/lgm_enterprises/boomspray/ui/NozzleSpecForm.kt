package io.github.lgm_enterprises.boomspray.ui

import io.github.lgm_enterprises.boomspray.domain.NozzleChart
import io.github.lgm_enterprises.boomspray.domain.model.NozzleLimit
import io.github.lgm_enterprises.boomspray.domain.model.NozzleModel
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSize
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSpec
import io.github.lgm_enterprises.boomspray.domain.model.NozzleType
import io.github.lgm_enterprises.boomspray.domain.model.PressureUnit

/** Nozzle size, pressure and limit as entered. Pressure stays as text so partly typed numbers survive. */
data class NozzleSpecForm(
    val size: NozzleSize? = null,
    /** In [unit]. Change it with [withPressure]. */
    val pressure: String = "",
    val limit: NozzleLimit = NozzleLimit.DEFAULT,
    val unit: PressureUnit = PressureUnit.BAR,
    /** The unrounded pressure behind a converted number, so changing units never alters it. Null once typed. */
    private val exactBar: Double? = null,
    val type: NozzleType? = null,
    val model: NozzleModel? = null,
) {
    private val pressureBar: Double?
        get() = (exactBar ?: parseNumber(pressure)?.let(unit::toBar))?.takeIf(NozzleChart::isUsablePressure)

    val pressureInvalid: Boolean get() = pressure.isNotBlank() && pressureBar == null

    fun withPressure(text: String): NozzleSpecForm = copy(pressure = text, exactBar = null)

    /** The same pressure in another unit. A number that isn't usable is left as typed, since its unit may be wrong. */
    fun inUnit(new: PressureUnit): NozzleSpecForm = when {
        new == unit -> this
        pressureBar == null -> copy(unit = new)
        else -> from(toSpec(), new)
    }

    fun toSpec(): NozzleSpec = NozzleSpec(size, pressureBar, limit, type, model)

    companion object {
        fun from(spec: NozzleSpec, unit: PressureUnit = PressureUnit.BAR): NozzleSpecForm =
            NozzleSpecForm(
                size = spec.size,
                pressure = pressureNumber(spec.pressureBar, unit),
                limit = spec.limit,
                unit = unit,
                exactBar = spec.pressureBar,
                type = spec.type,
                model = spec.model,
            )
    }
}
