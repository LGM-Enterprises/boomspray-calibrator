package io.github.lgm_enterprises.boomspray.ui.voice

/** Listens for one sentence at a time. */
interface Ear {
    suspend fun listen(): Heard
}

/** What came of listening once. */
sealed interface Heard {
    /** The phone's guesses at what was said, best first. */
    data class Words(val guesses: List<String>) : Heard

    data object Nothing : Heard

    /** Listening failed, but may work if tried again. */
    data object Glitch : Heard

    data class Failed(val problem: EarProblem) : Heard
}

/** Why voice input can't go on, as told to the user. */
enum class EarProblem(val message: String) {
    NO_PERMISSION("Voice input needs the microphone. Allow it in the phone's settings, or type the reading."),
    NO_ENGLISH(
        "The phone doesn't have offline English speech yet. It may be downloading it now. " +
            "Type this reading, and try voice again later.",
    ),
    BROKEN("The phone's speech recognition isn't working. Type the reading instead."),
}
