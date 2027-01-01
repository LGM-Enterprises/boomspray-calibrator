package io.github.lgm_enterprises.boomspray.ui

import java.util.Locale
import kotlin.math.abs

/** A number ready for display, kept apart from its unit so the two can be lined up. */
data class Amount(val value: String, val unit: String) {
    override fun toString(): String = if (unit.isEmpty()) value else "$value $unit"
}

/** Number formatting for display. */
object Format {
    private const val ML_PER_L = 1000

    /** From this many litres of water, a tenth of a litre is too small to measure. */
    private const val WHOLE_LITRES_FROM = 100

    fun num(value: Double?, decimals: Int): String =
        value?.let { String.format(Locale.getDefault(), "%,.${decimals}f", it) } ?: "-"

    /** Herbicide amount with its unit. Under 1 L it is in ml, so small doses aren't rounded away. */
    fun herbicideAmount(litres: Double?): Amount = when {
        litres == null -> Amount("-", "")
        abs(litres) < 1 -> Amount(num(litres * ML_PER_L, 0), "ml")
        else -> Amount(num(litres, 2), "L")
    }

    fun herbicide(litres: Double?): String = herbicideAmount(litres).toString()

    /** Water to the nearest litre, or to a tenth for small tanks such as a knapsack. */
    fun waterAmount(litres: Double?): Amount = when {
        litres == null -> Amount("-", "")
        abs(litres) < WHOLE_LITRES_FROM -> Amount(num(litres, 1), "L")
        else -> Amount(num(litres, 0), "L")
    }

    fun water(litres: Double?): String = waterAmount(litres).toString()

    /** A flow kept in ml/min, shown in L/min. */
    fun litresPerMin(mlMin: Double?, decimals: Int): String = num(mlMin?.div(ML_PER_L), decimals)

    fun percent(ratio: Double?): String =
        ratio?.let { String.format(Locale.getDefault(), "%.0f%%", it * 100) } ?: ""
}
