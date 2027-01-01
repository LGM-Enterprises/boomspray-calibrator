package io.github.lgm_enterprises.boomspray.ui.voice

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
}
