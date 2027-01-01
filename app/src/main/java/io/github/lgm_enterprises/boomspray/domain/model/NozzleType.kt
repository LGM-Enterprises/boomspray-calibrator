package io.github.lgm_enterprises.boomspray.domain.model

/**
 * Nozzle types and their operating pressures, from GRDC's Nozzle Selection Back Pocket Guide (2025).
 * The range depends on the type and is the same for every size. [lowestBar] to [highestBar] is the widest range
 * given for the type. From [bestFromBar] to [sureToBar] suits every nozzle of the type.
 * The name is stored in saved jobs, so don't rename an entry.
 */
enum class NozzleType(
    val label: String,
    val examples: String,
    val lowestBar: Double,
    val bestFromBar: Double,
    val sureToBar: Double,
    val highestBar: Double,
) {
    FLAT_FAN("Extended range flat fan", "TeeJet XR, Hardi F", 1.0, 1.5, 4.0, 5.0),
    PRE_ORIFICE("Pre-orifice (low drift)", "TeeJet TT and DG, Hardi LD", 1.0, 2.0, 4.0, 6.0),
    LOW_PRESSURE_AI("Low-pressure air induction", "TeeJet AIXR, Lechler IDK, Hardi Minidrift, AirMix", 2.0, 3.0, 5.0, 6.0),
    HIGH_PRESSURE_AI("High-pressure air induction", "TeeJet AI, Lechler ID, Hardi Injet", 3.0, 5.0, 8.0, 8.0),
    TURBO_INDUCTION("Turbo induction", "TeeJet TTI", 1.5, 4.0, 7.0, 7.0),
    TWIN_JET("Twin jet", "TeeJet TTJ60 and AITTJ60, Hardi Minidrift Duo", 2.0, 2.0, 6.0, 6.0),
    ;

    companion object {
        fun fromName(name: String?): NozzleType? = entries.firstOrNull { it.name == name }
    }
}

/** How a pressure suits a nozzle type. HIGH_FOR_SOME: only some nozzles of the type go this high. */
enum class PressureFit { TOO_LOW, BELOW_BEST, RECOMMENDED, HIGH_FOR_SOME, TOO_HIGH }
