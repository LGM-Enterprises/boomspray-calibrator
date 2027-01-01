package io.github.lgm_enterprises.boomspray.domain.model

/**
 * Operating pressures for a nozzle type or model, in bar. [lowest] to [highest] is the widest range given.
 * From [bestFrom] to [sureTo] is recommended for every nozzle it covers.
 */
data class PressureRange(val lowest: Double, val bestFrom: Double, val sureTo: Double, val highest: Double)

/**
 * How a pressure suits a nozzle. Below the recommended pressures is still acceptable if the nozzle can work there.
 * Above them is too high, because only some nozzles of the type go further.
 */
enum class PressureFit { TOO_LOW, ACCEPTABLE, TOO_HIGH }
