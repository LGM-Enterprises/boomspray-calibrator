package io.github.lgm_enterprises.boomspray.ui

import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.abs

/** Longest number a box accepts, so a slip of the finger can't make a huge value. */
const val MAX_INPUT_LENGTH = 9

/**
 * Keeps the digits and the first decimal point or comma, up to [MAX_INPUT_LENGTH] characters.
 * Phone number keyboards also offer keys such as minus and space, which no box here can use.
 */
fun cleanNumber(text: String, allowDecimal: Boolean): String {
    val separator = if (allowDecimal) text.indexOfFirst { it == '.' || it == ',' } else -1
    return text.filterIndexed { i, c -> c in '0'..'9' || i == separator }.take(MAX_INPUT_LENGTH)
}

fun parseNumber(text: String): Double? = text.trim().replace(',', '.').toDoubleOrNull()

fun parseNonNegative(text: String): Double? = parseNumber(text)?.takeIf { it >= 0 }

fun parsePositive(text: String): Double? = parseNumber(text)?.takeIf { it > 0 }

/** Shows 500.0 as "500" and 12.5 as "12.5" in input boxes. */
fun formatInput(value: Double?): String = when {
    value == null -> ""
    value % 1.0 == 0.0 && abs(value) < 1e15 -> value.toLong().toString()
    else -> value.toString()
}

/** A converted number for an input box, rounded to at most [decimals] places with no trailing zeros. */
fun roundedInput(value: Double, decimals: Int): String =
    formatInput(BigDecimal(value).setScale(decimals, RoundingMode.HALF_UP).toDouble())
