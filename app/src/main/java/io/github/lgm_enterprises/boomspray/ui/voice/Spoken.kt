package io.github.lgm_enterprises.boomspray.ui.voice

/** What the user said, as far as the app needs to know. */
sealed interface Spoken {
    data class Reading(val ml: Double) : Spoken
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

/** Largest jug reading believed, in ml. */
private const val MAX_ML = 20_000.0

/** Commands win over numbers, so "next nozzle 2" isn't taken as a reading. */
fun understand(text: String): Spoken? {
    val words = text.lowercase().split(Regex("[^a-z]+")).toSet()
    COMMANDS.firstOrNull { (_, names) -> names.any { it in words } }?.let { return it.first }
    spokenMl(text)?.takeIf { it <= MAX_ML }?.let { return Spoken.Reading(it) }
    return if (YES.any { it in words }) Spoken.Yes else null
}

/** How far a reading can be from the rated flow before the app asks whether it heard right. */
private val BELIEVABLE = 0.5..1.5

fun isBelievable(ml: Double, expectedMl: Double?): Boolean = expectedMl == null || ml / expectedMl in BELIEVABLE

/** The best of the phone's guesses at one sentence: a believable reading if there is one, or else its first guess. */
fun bestGuess(guesses: List<String>, expectedMl: Double?, accept: (Spoken) -> Boolean): Spoken? {
    val understood = guesses.mapNotNull(::understand).filter(accept)
    val first = understood.firstOrNull()
    if (first !is Spoken.Reading) return first
    return understood.firstOrNull { it is Spoken.Reading && isBelievable(it.ml, expectedMl) } ?: first
}
