package io.github.lgm_enterprises.boomspray.ui.nozzles

import io.github.lgm_enterprises.boomspray.domain.PressureCheck
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSpec
import io.github.lgm_enterprises.boomspray.domain.model.NozzleType
import io.github.lgm_enterprises.boomspray.domain.model.PressureFit
import io.github.lgm_enterprises.boomspray.domain.model.PressureUnit
import io.github.lgm_enterprises.boomspray.ui.pressureNumber
import io.github.lgm_enterprises.boomspray.ui.pressureText

/** The line under the pressure. [warning] marks a pressure outside the type's range. */
data class PressureTip(val text: String, val warning: Boolean = false)

/** Whether the pressure is recommended for the nozzle type, or what to fill in to find out. */
fun pressureTip(spec: NozzleSpec, unit: PressureUnit): PressureTip {
    val type = spec.type ?: return PressureTip("Choose the nozzle type to see its recommended pressure.")
    val best = range(type.bestFromBar, type.sureToBar, unit)
    val bar = spec.pressureBar ?: return PressureTip("Recommended for this type: $best (GRDC).")
    val shown = pressureText(bar, unit)
    val widest = range(type.lowestBar, type.highestBar, unit)
    return when (PressureCheck.fit(type, bar)) {
        PressureFit.RECOMMENDED -> PressureTip("$shown is recommended for this type. GRDC: $best.")
        PressureFit.BELOW_BEST ->
            PressureTip("$shown is usable, but this type works best from ${pressureText(type.bestFromBar, unit)} (GRDC).")
        PressureFit.HIGH_FOR_SOME ->
            PressureTip("$shown is too high for some nozzles of this type. Check the maker's chart.", warning = true)
        PressureFit.TOO_LOW -> PressureTip("$shown is too low for this type. GRDC's range is $widest.", warning = true)
        PressureFit.TOO_HIGH -> PressureTip("$shown is too high for this type. GRDC's range is $widest.", warning = true)
    }
}

private fun range(fromBar: Double, toBar: Double, unit: PressureUnit): String =
    "${pressureNumber(fromBar, unit)} to ${pressureText(toBar, unit)}"
