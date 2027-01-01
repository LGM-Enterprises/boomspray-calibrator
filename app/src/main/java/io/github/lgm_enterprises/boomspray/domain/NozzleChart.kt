package io.github.lgm_enterprises.boomspray.domain

import io.github.lgm_enterprises.boomspray.domain.model.NozzleSize
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSpec
import kotlin.math.sqrt

/** Rated nozzle flow by size and pressure. Flow changes with the square root of pressure. */
object NozzleChart {
    /** Pressure the sizes are rated at. */
    const val RATED_BAR = 3.0

    /** Highest pressure accepted. Above this the number was almost certainly in PSI or kPa. */
    const val MAX_BAR = 20.0

    /** Pressures shown as the chart's columns. */
    val PRESSURES_BAR: List<Int> = (1..5).toList()

    private const val ML_PER_L = 1000

    fun flowLMin(size: NozzleSize, pressureBar: Double): Double = size.ratedLMin * sqrt(pressureBar / RATED_BAR)

    /** Rated flow in ml/min, or null until both the size and a usable pressure are known. */
    fun ratedMlMin(spec: NozzleSpec): Double? {
        val size = spec.size ?: return null
        val pressure = spec.pressureBar?.takeIf(::isUsablePressure) ?: return null
        return flowLMin(size, pressure) * ML_PER_L
    }

    fun isUsablePressure(bar: Double): Boolean = bar > 0 && bar <= MAX_BAR
}
