package io.github.lgm_enterprises.boomspray.ui.nozzles

import io.github.lgm_enterprises.boomspray.domain.PressureCheck
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSpec
import io.github.lgm_enterprises.boomspray.domain.model.PressureFit
import io.github.lgm_enterprises.boomspray.domain.model.PressureUnit
import io.github.lgm_enterprises.boomspray.ui.pressureNumber
import io.github.lgm_enterprises.boomspray.ui.pressureText

/** The line under the pressure. [warning] marks a pressure outside the recommended range. */
data class PressureTip(val text: String, val warning: Boolean = false)

/** Whether the pressure is recommended for the nozzle, or what to fill in to find out. */
fun pressureTip(spec: NozzleSpec, unit: PressureUnit): PressureTip {
    val range = spec.pressureRange ?: return PressureTip("Choose the nozzle type to see its recommended pressure.")
    val best = range(range.bestFrom, range.sureTo, unit)
    val bar = spec.pressureBar ?: return PressureTip("Recommended for this nozzle: $best (GRDC).")
    val shown = pressureText(bar, unit)
    val widest = range(range.lowest, range.highest, unit)
    return when (PressureCheck.fit(range, bar)) {
        PressureFit.RECOMMENDED -> PressureTip("$shown is recommended for this nozzle. GRDC: $best.")
        PressureFit.BELOW_BEST -> PressureTip("$shown is usable, but lower than recommended for this nozzle. GRDC: $best.")
        PressureFit.HIGH_FOR_SOME -> PressureTip("$shown may be too high for this nozzle. GRDC: $best.", warning = true)
        PressureFit.TOO_LOW -> PressureTip("$shown is too low for this nozzle. GRDC: $widest.", warning = true)
        PressureFit.TOO_HIGH -> PressureTip("$shown is too high for this nozzle. GRDC: $widest.", warning = true)
    }
}

private fun range(fromBar: Double, toBar: Double, unit: PressureUnit): String =
    "${pressureNumber(fromBar, unit)} to ${pressureText(toBar, unit)}"
