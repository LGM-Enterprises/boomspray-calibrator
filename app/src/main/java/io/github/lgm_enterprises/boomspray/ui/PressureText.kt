package io.github.lgm_enterprises.boomspray.ui

import io.github.lgm_enterprises.boomspray.domain.model.PressureUnit

/** Decimals shown: enough that a typed pressure looks the same when the job is opened again. */
private val PressureUnit.decimals: Int get() = if (this == PressureUnit.BAR) 3 else 1

/** A stored pressure as a number in [unit], with no trailing zeros. */
fun pressureNumber(bar: Double?, unit: PressureUnit): String {
    return roundedInput(unit.fromBar(bar ?: return ""), unit.decimals)
}

/** "3 bar", "300 kPa" or "43.5 psi". */
fun pressureText(bar: Double, unit: PressureUnit): String = "${pressureNumber(bar, unit)} ${unit.label}"
