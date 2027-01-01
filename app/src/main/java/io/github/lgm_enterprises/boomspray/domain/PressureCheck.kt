package io.github.lgm_enterprises.boomspray.domain

import io.github.lgm_enterprises.boomspray.domain.model.PressureFit
import io.github.lgm_enterprises.boomspray.domain.model.PressureRange

/** Compares a pressure with GRDC's range for the nozzle. */
object PressureCheck {
    /** Allows for rounding, so 29 psi counts as 2 bar. */
    private const val ROUNDING_BAR = 0.02

    fun fit(range: PressureRange, bar: Double): PressureFit = when {
        bar < range.lowest - ROUNDING_BAR -> PressureFit.TOO_LOW
        bar < range.bestFrom - ROUNDING_BAR -> PressureFit.BELOW_BEST
        bar <= range.sureTo + ROUNDING_BAR -> PressureFit.RECOMMENDED
        bar <= range.highest + ROUNDING_BAR -> PressureFit.HIGH_FOR_SOME
        else -> PressureFit.TOO_HIGH
    }
}
