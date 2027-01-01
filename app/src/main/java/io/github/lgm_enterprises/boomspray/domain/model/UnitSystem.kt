package io.github.lgm_enterprises.boomspray.domain.model

/** Units for everything the app shows. Jobs are always stored and worked out in metric. */
enum class UnitSystem(val label: String, val pressure: PressureUnit, val area: AreaUnit) {
    METRIC("Metric", PressureUnit.BAR, AreaUnit.HECTARES),
    US("US", PressureUnit.PSI, AreaUnit.ACRES),
    ;

    companion object {
        fun fromLabel(label: String?): UnitSystem = entries.firstOrNull { it.label == label } ?: METRIC
    }
}
