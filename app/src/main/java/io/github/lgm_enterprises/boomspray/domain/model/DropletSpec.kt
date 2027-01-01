package io.github.lgm_enterprises.boomspray.domain.model

/** Spray quality categories used by ASABE S572.3 and ISO 25358, from smallest to largest droplets. */
enum class DropletSize(val symbol: String, val label: String) {
    EXTREMELY_FINE("XF", "Extremely fine"),
    VERY_FINE("VF", "Very fine"),
    FINE("F", "Fine"),
    MEDIUM("M", "Medium"),
    COARSE("C", "Coarse"),
    VERY_COARSE("VC", "Very coarse"),
    EXTREMELY_COARSE("XC", "Extremely coarse"),
    ULTRA_COARSE("UC", "Ultra coarse"),
    ;

    companion object {
        fun fromSymbol(symbol: String?): DropletSize? = entries.firstOrNull { it.symbol == symbol }
    }
}

/**
 * Optional droplet size check. Both categories are looked up by the user, because nozzles of the same
 * size and pressure give different droplets depending on the model.
 */
data class DropletSpec(
    val enabled: Boolean = false,
    /** From the nozzle maker's chart. */
    val nozzle: DropletSize? = null,
    /** Smallest category the product label allows. */
    val labelMinimum: DropletSize? = null,
    /** Nozzle size, pressure and type when [nozzle] was chosen. The category only holds for those. */
    val chosenSize: NozzleSize? = null,
    val chosenPressureBar: Double? = null,
    val chosenType: NozzleType? = null,
) {
    fun withNozzle(size: DropletSize, spec: NozzleSpec): DropletSpec =
        copy(nozzle = size, chosenSize = spec.size, chosenPressureBar = spec.pressureBar, chosenType = spec.type)

    /** Notes the first nozzle [type] picked after the droplet size, so that a later change of type is noticed. */
    fun withFirstType(type: NozzleType?): DropletSpec =
        if (nozzle != null && chosenType == null) copy(chosenType = type) else this
}

/** INCOMPLETE: a category is missing. RECHECK: the nozzle size, pressure or type has changed since it was chosen. */
enum class DropletStatus { INCOMPLETE, RECHECK, TOO_FINE, MEETS_LABEL }

data class DropletResult(val spec: DropletSpec, val status: DropletStatus)
