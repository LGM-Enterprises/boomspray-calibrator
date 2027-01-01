package io.github.lgm_enterprises.boomspray.data

/** How the app speaks prompts during the nozzle test. */
interface VoicePrefs {
    var on: Boolean

    /** The phone's own name for the chosen voice, or null for its usual one. */
    var voiceName: String?

    /** Whether readings are taken by voice. Only used while [on] is true. */
    var inputOn: Boolean
}
