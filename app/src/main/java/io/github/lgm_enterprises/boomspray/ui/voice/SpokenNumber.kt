package io.github.lgm_enterprises.boomspray.ui.voice

import kotlin.math.roundToLong

private const val HUNDRED = 100.0
private const val THOUSAND = 1000.0

/** Litres are rounded to this fraction of the unit on screen. */
private const val TENTHS = 10.0

private val WORDS: Map<String, Double> = (
    "zero one two three four five six seven eight nine ten eleven twelve thirteen fourteen fifteen sixteen " +
        "seventeen eighteen nineteen"
    ).split(" ").withIndex().associate { (value, word) -> word to value.toDouble() } +
    "twenty thirty forty fifty sixty seventy eighty ninety".split(" ").withIndex()
        .associate { (i, word) -> word to (i + 2) * 10.0 } +
    mapOf("oh" to 0.0, "o" to 0.0)

private val LITRES = Regex("""\b(l|litres?|liters?)\b""")
private val TOKEN = Regex("""\d+(\.\d+)?|[a-z]+""")

/**
 * The number in something said aloud, or null if there is no clear number.
 * Understands "1050", "1,050 ml", "10:50", "ten fifty", "one thousand and fifty", "eight oh five" and "1.05 litres".
 * [perLitre] is how many of the units on screen are in a litre.
 */
fun spokenNumber(text: String, perLitre: Double = THOUSAND): Double? {
    val plain = text.lowercase()
        .replace(Regex("""(?<=\d)[,:](?=\d{2})"""), "")
        .replace('-', ' ')
    val (whole, fraction) = plain.split(Regex("""\bpoint\b"""), limit = 2).let { it[0] to it.getOrNull(1) }
    val value = numberIn(whole) ?: return null
    val digits = fraction?.let { digitsIn(it) ?: return null }
    val number = if (digits == null) value else "${value.toLong()}.$digits".toDouble()
    val inLitres = LITRES.containsMatchIn(plain) && "milli" !in plain
    return if (inLitres) (number * perLitre * TENTHS).roundToLong() / TENTHS else number
}

/** "zero five" or "05" after "point" is "05". */
private fun digitsIn(text: String): String? = TOKEN.findAll(text)
    .mapNotNull { match -> match.value.takeIf { it[0].isDigit() } ?: WORDS[match.value]?.toInt()?.toString() }
    .joinToString("").ifEmpty { null }

private fun numberIn(text: String): Double? {
    val groups = mutableListOf<Double>()
    var current: Double? = null
    TOKEN.findAll(text).forEach { match ->
        val now = current
        when (match.value) {
            "hundred" -> current = timesHundred(now)
            "thousand" -> current = (now ?: 1.0) * THOUSAND
            else -> {
                val value = match.value.toDoubleOrNull() ?: WORDS[match.value] ?: return@forEach
                if (now != null && !joins(now, value)) groups += now
                current = if (now != null && joins(now, value)) now + value else value
            }
        }
    }
    current?.let { groups += it }
    return fromGroups(groups)
}

/** In "one thousand two hundred" only the two is multiplied. */
private fun timesHundred(now: Double?): Double {
    val value = now ?: 1.0
    val low = value % THOUSAND
    return if (value >= THOUSAND && low > 0) value - low + low * HUNDRED else value * HUNDRED
}

/** Whether [next] belongs to the same number: "twenty" "five", or "seven hundred" "ninety" "five". */
private fun joins(now: Double, next: Double): Boolean = when {
    now >= THOUSAND && now % THOUSAND == 0.0 -> next < THOUSAND
    now >= HUNDRED && now % HUNDRED == 0.0 -> next < HUNDRED
    now % HUNDRED >= 20 && now % 10 == 0.0 -> next in 1.0..9.0
    else -> false
}

/** Numbers said in parts: "ten" "fifty" is 1050, "ten" "oh" "five" is 1005, and "seven" "nine" "zero" is 790. */
private fun fromGroups(groups: List<Double>): Double? = when {
    groups.size == 1 -> groups[0]
    groups.size > 1 && groups.all { it < 10 } -> groups.joinToString("") { it.toInt().toString() }.toDouble()
    groups.size == 2 && groups[0] < HUNDRED && groups[1] in 10.0..99.0 -> groups[0] * HUNDRED + groups[1]
    groups.size == 3 && groups[0] < HUNDRED && groups[1] == 0.0 && groups[2] < 10 -> groups[0] * HUNDRED + groups[2]
    else -> null
}
