package io.github.lgm_enterprises.boomspray.ui.voice

import io.github.lgm_enterprises.boomspray.ui.formatInput

/** What the app says during the nozzle test. Spoken nozzle numbers start at 1. */
object NozzlePrompts {
    /** Seconds between the first prompt and the start beep, to get the jug in place. */
    const val LEAD_SECONDS = 5

    /** Seconds left when the closing beeps start, one each second. */
    const val BEEP_FROM_SECONDS = 3

    const val SORRY = "Sorry, say that again."

    fun measuring(nozzle: Int, total: Int): String = "Measuring nozzle $nozzle of $total."

    /** Reads a spoken number back, because it may have been misheard. [next] is numbered from 0. */
    fun saved(ml: Double, next: Int?): String =
        if (next == null) "${formatInput(ml)}. All nozzles entered."
        else "${formatInput(ml)}. Say next for nozzle ${next + 1}."

    fun didYouSay(ml: Double): String = "Did you say ${formatInput(ml)}? Say yes, or say the number again."
}
