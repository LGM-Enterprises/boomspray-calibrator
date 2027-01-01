package io.github.lgm_enterprises.boomspray.ui

import io.github.lgm_enterprises.boomspray.domain.NozzleChart
import io.github.lgm_enterprises.boomspray.domain.model.NozzleLimit
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSize
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSpec

/** Nozzle size, pressure and limit as entered. Pressure stays as text so partly typed numbers survive. */
data class NozzleSpecForm(
    val size: NozzleSize? = null,
    val pressure: String = "",
    val limit: NozzleLimit = NozzleLimit.DEFAULT,
) {
    private val pressureBar: Double? get() = parseNumber(pressure)?.takeIf(NozzleChart::isUsablePressure)

    val pressureInvalid: Boolean get() = pressure.isNotBlank() && pressureBar == null

    fun toSpec(): NozzleSpec = NozzleSpec(size, pressureBar, limit)

    companion object {
        fun from(spec: NozzleSpec): NozzleSpecForm =
            NozzleSpecForm(spec.size, formatInput(spec.pressureBar), spec.limit)
    }
}
