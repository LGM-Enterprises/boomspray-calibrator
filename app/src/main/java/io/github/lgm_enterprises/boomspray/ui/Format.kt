package io.github.lgm_enterprises.boomspray.ui

import java.util.Locale

/** Number formatting for display. */
object Format {
    fun num(value: Double?, decimals: Int): String =
        value?.let { String.format(Locale.getDefault(), "%,.${decimals}f", it) } ?: "-"

    fun percent(ratio: Double?): String =
        ratio?.let { String.format(Locale.getDefault(), "%.0f%%", it * 100) } ?: ""
}
