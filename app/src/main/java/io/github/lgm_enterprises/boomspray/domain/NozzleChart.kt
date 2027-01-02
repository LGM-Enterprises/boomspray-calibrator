package io.github.lgm_enterprises.boomspray.domain

import io.github.lgm_enterprises.boomspray.domain.model.NozzleSize
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSpec
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * Rated nozzle flow by size and pressure, as in GRDC's Standard Nozzle Selection Guide (Oct 2024).
 * Its figures are the US rating each size is named after, and flow changes with the square root of pressure.
 */
object NozzleChart {
    /** Pressure the US ratings are given at: 40 psi. */
    private const val RATED_BAR = 2.757903

    private const val L_PER_US_GALLON = 3.785411784

    /** Highest pressure accepted. Above this the number was almost certainly in another unit. */
    const val MAX_BAR = 20.0

    /** Pressures in GRDC's guide, shown as the chart's columns. */
    val PRESSURES_BAR: List<Double> = listOf(1.5, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0)

    /** Closer than this is the same column, so 29 psi counts as 2 bar. */
    private const val SAME_COLUMN_BAR = 0.02

    private const val ML_PER_L = 1000

    fun flowLMin(size: NozzleSize, pressureBar: Double): Double =
        size.usGallonsPerMin * L_PER_US_GALLON * sqrt(pressureBar / RATED_BAR)

    /** Rated flow in ml/min, or null until both the size and a usable pressure are known. */
    fun ratedMlMin(spec: NozzleSpec): Double? {
        val size = spec.size ?: return null
        val pressure = spec.pressureBar?.takeIf(::isUsablePressure) ?: return null
        return flowLMin(size, pressure) * ML_PER_L
    }

    fun isUsablePressure(bar: Double): Boolean = bar > 0 && bar <= MAX_BAR

    /** The chart's columns, with one added for the job's own pressure if the guide doesn't have it. */
    fun columnsFor(pressureBar: Double?): List<Double> =
        if (pressureBar == null || PRESSURES_BAR.any { isSameColumn(it, pressureBar) }) PRESSURES_BAR
        else (PRESSURES_BAR + pressureBar).sorted()

    fun isSameColumn(columnBar: Double, pressureBar: Double): Boolean = abs(columnBar - pressureBar) <= SAME_COLUMN_BAR
}
