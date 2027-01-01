package io.github.lgm_enterprises.boomspray.data

/** How the app speaks prompts during the nozzle test. */
interface VoicePrefs {
    var on: Boolean

    /** The saved choice of voice, or null until one is chosen. */
    var voiceName: String?

    /** Whether readings are taken by voice. Only used while [on] is true. */
    var inputOn: Boolean
}
