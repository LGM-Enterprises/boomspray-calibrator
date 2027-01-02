package io.github.lgm_enterprises.boomspray.domain.model

/** Units a paddock can be typed and shown in. Jobs always store hectares. */
enum class AreaUnit(val label: String, private val hectares: Double) {
    HECTARES("ha", 1.0),
    ACRES("ac", 0.40468564224),
    ;

    fun fromHa(ha: Double): Double = ha / hectares

    fun toHa(value: Double): Double = value * hectares

    fun other(): AreaUnit = if (this == HECTARES) ACRES else HECTARES

    companion object {
        fun fromLabel(label: String?): AreaUnit = entries.firstOrNull { it.label == label } ?: HECTARES
    }
}
