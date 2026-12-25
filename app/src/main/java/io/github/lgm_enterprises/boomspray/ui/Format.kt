package io.github.lgm_enterprises.boomspray.ui

import java.util.Locale
import kotlin.math.abs

/** Number formatting for display. */
object Format {
    private const val ML_PER_L = 1000

    fun num(value: Double?, decimals: Int): String =
        value?.let { String.format(Locale.getDefault(), "%,.${decimals}f", it) } ?: "-"

    /** Herbicide amount with its unit. Under 1 L it is in ml, so small doses aren't rounded away. */
    fun herbicide(litres: Double?): String = when {
        litres == null -> "-"
        abs(litres) < 1 -> num(litres * ML_PER_L, 0) + " ml"
        else -> num(litres, 2) + " L"
    }

    fun percent(ratio: Double?): String =
        ratio?.let { String.format(Locale.getDefault(), "%.0f%%", it * 100) } ?: ""
}
