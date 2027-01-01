package io.github.lgm_enterprises.boomspray.domain.model

/** How a nozzle's output compares with its rated flow. BLANK means there is no verdict yet. */
enum class NozzleStatus { BLANK, LOW, OK, HIGH }

data class NozzleResult(
    val number: Int,
    val reading: Double?,
    /** Reading divided by the rated flow, e.g. 1.02 = 102%. */
    val ratio: Double?,
    val status: NozzleStatus,
)

data class NozzleSummary(
    val tested: Int,
    val totalMlMin: Double?,
    val spec: NozzleSpec,
    /** Flow a nozzle of the chosen size should give, or null until size and pressure are entered. */
    val ratedMlMin: Double?,
    val upperLimit: Double?,
    val lowerLimit: Double?,
    val nozzles: List<NozzleResult>,
) {
    /** How many tested nozzles are too low or too high. */
    val outsideCount: Int get() = outside.size

    /** Tested nozzles that are too low or too high, in order. */
    val outside: List<NozzleResult>
        get() = nozzles.filter { it.status == NozzleStatus.LOW || it.status == NozzleStatus.HIGH }
}

/** Tank plan for the whole paddock. Spray volumes include the herbicide. */
data class TankPlan(
    val sprayRateLHa: Double,
    val fullTanks: Int,
    val totalWaterL: Double,
    val totalHerbicideL: Double,
    val herbicidePerTankL: Double,
    val waterPerTankL: Double,
    val finalWaterL: Double,
    val finalHerbicideL: Double,
) {
    val finalTankL: Double get() = finalWaterL + finalHerbicideL

    /** True when the chemical rate is higher than the spray rate (impossible mix). */
    val ratesConflict: Boolean get() = totalWaterL < 0
}

data class AdditiveAmounts(
    val name: String,
    val perFullTankMl: Double?,
    val finalTankMl: Double?,
)

data class CalcResult(
    val nozzles: NozzleSummary,
    val plan: TankPlan?,
    val additives: List<AdditiveAmounts>,
    /** Null until the spray width and fan angle are entered. */
    val boomHeight: BoomHeightResult? = null,
    /** Null unless the droplet check is turned on. */
    val droplets: DropletResult? = null,
    /** Known as soon as there are readings, a width and a speed, before the rest of the plan. */
    val sprayRateLHa: Double? = null,
) {
    /** Additives with a dose. One with no name is called "Additive 2" (its place in the list), never left out. */
    val dosedAdditives: List<AdditiveAmounts>
        get() = additives
            .mapIndexed { i, a -> if (a.name.isBlank()) a.copy(name = "Additive ${i + 1}") else a }
            .filter { it.perFullTankMl != null }
}
