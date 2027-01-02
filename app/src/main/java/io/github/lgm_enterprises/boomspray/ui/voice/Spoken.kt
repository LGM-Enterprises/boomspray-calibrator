package io.github.lgm_enterprises.boomspray.ui.voice

/** What the user said, as far as the app needs to know. */
sealed interface Spoken {
    /** In whichever unit readings are typed in. */
    data class Reading(val amount: Double) : Spoken
    data object Next : Spoken
    data object Again : Spoken
    data object Yes : Spoken
    data object Stop : Spoken
}

private val COMMANDS: List<Pair<Spoken, Set<String>>> = listOf(
    Spoken.Stop to setOf("stop", "cancel"),
    Spoken.Again to setOf("again", "repeat", "redo"),
    Spoken.Next to setOf("next", "continue", "ready"),
)
private val YES = setOf("yes", "yeah", "yep", "correct")

/** Largest reading believed. */
private const val MAX_AMOUNT = 20_000.0

/** Readings in a litre, when they are typed in ml. */
private const val ML_PER_LITRE = 1000.0

/** Commands win over numbers, so "next nozzle 2" isn't taken as a reading. */
fun understand(text: String, perLitre: Double = ML_PER_LITRE): Spoken? {
    val words = text.lowercase().split(Regex("[^a-z]+")).toSet()
    COMMANDS.firstOrNull { (_, names) -> names.any { it in words } }?.let { return it.first }
    spokenNumber(text, perLitre)?.takeIf { it <= MAX_AMOUNT }?.let { return Spoken.Reading(it) }
    return if (YES.any { it in words }) Spoken.Yes else null
}

/** How far a reading can be from the rated flow before the app asks whether it heard right. */
private val BELIEVABLE = 0.5..1.5

fun isBelievable(amount: Double, expected: Double?): Boolean = expected == null || amount / expected in BELIEVABLE

/** The best of the phone's guesses at one sentence: a believable reading if there is one, or else its first guess. */
fun bestGuess(
    guesses: List<String>,
    expected: Double?,
    perLitre: Double = ML_PER_LITRE,
    accept: (Spoken) -> Boolean,
): Spoken? {
    val understood = guesses.mapNotNull { understand(it, perLitre) }.filter(accept)
    val first = understood.firstOrNull()
    if (first !is Spoken.Reading) return first
    return understood.firstOrNull { it is Spoken.Reading && isBelievable(it.amount, expected) } ?: first
}
