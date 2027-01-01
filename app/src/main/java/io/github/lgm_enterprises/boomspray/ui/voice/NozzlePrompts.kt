package io.github.lgm_enterprises.boomspray.ui.voice

import io.github.lgm_enterprises.boomspray.domain.model.NozzleResult
import io.github.lgm_enterprises.boomspray.domain.model.NozzleStatus
import io.github.lgm_enterprises.boomspray.ui.formatInput
import io.github.lgm_enterprises.boomspray.ui.nozzles.nozzleVerdict

/** What the app says during the nozzle test. Nozzle numbers start at 1. */
object NozzlePrompts {
    /** Seconds between the first prompt and the start beep, to get the jug in place. */
    const val LEAD_SECONDS = 5

    private const val WARN_AT_SECONDS = 10

    fun measuring(nozzle: Int, total: Int): String = "Measuring nozzle $nozzle of $total."

    /** Said at some points of the countdown, or null for a second with nothing to say. */
    fun countdown(secondsLeft: Int): String? =
        if (secondsLeft == WARN_AT_SECONDS) "$secondsLeft seconds left." else null

    fun timeUp(nozzle: Int): String = "Time's up. Enter nozzle $nozzle."

    /** Reads a typed number back, so a mistake is heard, or null when there is no number. */
    fun reading(result: NozzleResult, allEntered: Boolean): String? {
        val number = result.reading?.let(::formatInput) ?: return null
        val verdict = when (result.status) {
            NozzleStatus.BLANK -> null
            NozzleStatus.OK -> "within limit"
            NozzleStatus.LOW, NozzleStatus.HIGH -> nozzleVerdict(result)?.replace("%", " percent")
        }
        val sentence = listOfNotNull(number, verdict).joinToString() + "."
        return if (allEntered) "$sentence All nozzles entered." else sentence
    }
}
