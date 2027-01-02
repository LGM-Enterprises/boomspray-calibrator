package io.github.lgm_enterprises.boomspray.domain.model

/**
 * Nozzle types and their operating pressures, from GRDC's Nozzle Selection Back Pocket Guide (2025).
 * The range depends on the type and is the same for every size.
 * The name is stored in saved jobs, so don't rename an entry.
 */
enum class NozzleType(val label: String, val range: PressureRange) {
    FLAT_FAN("Extended range flat fan", PressureRange(1.0, 1.5, 4.0, 5.0)),
    PRE_ORIFICE("Pre-orifice (low drift)", PressureRange(1.0, 2.0, 4.0, 6.0)),
    LOW_PRESSURE_AI("Low-pressure air induction", PressureRange(2.0, 3.0, 5.0, 6.0)),
    HIGH_PRESSURE_AI("High-pressure air induction", PressureRange(3.0, 5.0, 8.0, 8.0)),
    TURBO_INDUCTION("Turbo induction", PressureRange(1.5, 4.0, 7.0, 7.0)),
    TWIN_JET("Twin jet", PressureRange(2.0, 2.0, 6.0, 6.0)),
    ;

    companion object {
        fun fromName(name: String?): NozzleType? = entries.firstOrNull { it.name == name }
    }
}
