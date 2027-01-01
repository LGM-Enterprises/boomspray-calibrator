package io.github.lgm_enterprises.boomspray.domain.model

/** Sprayer and paddock values. All must be above 0 before tanks can be planned. */
data class Setup(
    val tankL: Double? = null,
    val widthM: Double? = null,
    val chemRateLHa: Double? = null,
    val areaHa: Double? = null,
    val speedKph: Double? = null,
)

/** A tank additive such as a marker dye or wetting agent, dosed per 100 L of spray mix. */
data class Additive(
    val name: String,
    val mlPer100L: Double? = null,
)

/** One saved calibration job. [readings] are ml collected per nozzle in one minute. */
data class Job(
    val id: Long = 0,
    val name: String,
    val nozzleCount: Int = DEFAULT_NOZZLES,
    val readings: List<Double?> = emptyList(),
    val setup: Setup = Setup(),
    val additives: List<Additive> = emptyList(),
    val nozzleSpec: NozzleSpec = NozzleSpec(),
    val boom: BoomSpec = BoomSpec(),
    val droplets: DropletSpec = DropletSpec(),
) {
    /** Readings for the nozzles currently in use (blank where none entered). */
    fun activeReadings(): List<Double?> = List(nozzleCount) { readings.getOrNull(it) }

    companion object {
        const val DEFAULT_NOZZLES = 24
        const val MIN_NOZZLES = 1
        const val MAX_NOZZLES = 100
    }
}

/** Light-weight row for the saved jobs list. */
data class JobSummary(
    val id: Long,
    val name: String,
    val updatedAt: Long,
)
