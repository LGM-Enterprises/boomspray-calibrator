package io.github.lgm_enterprises.boomspray.domain.model

/**
 * Operating pressures for a nozzle type or model, in bar. [lowest] to [highest] is the widest range given.
 * From [bestFrom] to [sureTo] is recommended for every nozzle it covers.
 */
data class PressureRange(val lowest: Double, val bestFrom: Double, val sureTo: Double, val highest: Double)

/** How a pressure suits a nozzle. HIGH_FOR_SOME: only some nozzles of its type go this high. */
enum class PressureFit { TOO_LOW, BELOW_BEST, RECOMMENDED, HIGH_FOR_SOME, TOO_HIGH }
