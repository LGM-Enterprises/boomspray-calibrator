package io.github.lgm_enterprises.boomspray.ui.nozzles

import io.github.lgm_enterprises.boomspray.domain.PressureCheck
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSpec
import io.github.lgm_enterprises.boomspray.domain.model.PressureFit
import io.github.lgm_enterprises.boomspray.domain.model.PressureUnit
import io.github.lgm_enterprises.boomspray.ui.pressureNumber
import io.github.lgm_enterprises.boomspray.ui.pressureText

/** The line under the pressure. [warning] marks a pressure outside the recommended range. */
data class PressureTip(val text: String, val warning: Boolean = false)

/** Whether the pressure suits the nozzle, with GRDC's recommendation below, or what to fill in to find out. */
fun pressureTip(spec: NozzleSpec, unit: PressureUnit): PressureTip {
    val range = spec.pressureRange ?: return PressureTip("Choose the nozzle type to see its recommended pressure.")
    val advice = "GRDC recommends: ${pressureNumber(range.bestFrom, unit)} to ${pressureText(range.sureTo, unit)}"
    val bar = spec.pressureBar ?: return PressureTip(advice)
    val fit = PressureCheck.fit(range, bar)
    val verdict = when (fit) {
        PressureFit.ACCEPTABLE -> "acceptable"
        PressureFit.TOO_LOW -> "too low"
        PressureFit.TOO_HIGH -> "too high"
    }
    val text = "${pressureText(bar, unit)} is $verdict for this nozzle.\n$advice"
    return PressureTip(text, warning = fit != PressureFit.ACCEPTABLE)
}
