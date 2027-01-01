package io.github.lgm_enterprises.boomspray.domain

import io.github.lgm_enterprises.boomspray.domain.model.NozzleType
import io.github.lgm_enterprises.boomspray.domain.model.PressureFit

/** Compares a pressure with GRDC's range for the nozzle type. */
object PressureCheck {
    /** Allows for rounding, so 29 psi counts as 2 bar. */
    private const val ROUNDING_BAR = 0.02

    fun fit(type: NozzleType, bar: Double): PressureFit = when {
        bar < type.lowestBar - ROUNDING_BAR -> PressureFit.TOO_LOW
        bar < type.bestFromBar - ROUNDING_BAR -> PressureFit.BELOW_BEST
        bar <= type.sureToBar + ROUNDING_BAR -> PressureFit.RECOMMENDED
        bar <= type.highestBar + ROUNDING_BAR -> PressureFit.HIGH_FOR_SOME
        else -> PressureFit.TOO_HIGH
    }
}
