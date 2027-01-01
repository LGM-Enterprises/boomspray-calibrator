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
    /** Average of the nozzles tested so far. */
    val averageMlMin: Double? get() = totalMlMin?.div(tested)

    /** How many tested nozzles are too low or too high. */
    val outsideCount: Int get() = outside.size

    /** Tested nozzles that are too low or too high, in order. */
    val outside: List<NozzleResult>
        get() = nozzles.filter { it.status == NozzleStatus.LOW || it.status == NozzleStatus.HIGH }

    /** The same, with no verdict on the nozzle at [index] (from 0), such as one still being typed. */
    fun withoutVerdictOn(index: Int?): NozzleSummary =
        copy(nozzles = nozzles.mapIndexed { i, nozzle -> if (i == index) nozzle.copy(status = NozzleStatus.BLANK) else nozzle })
}

/** Tank plan for the whole paddock. Its water includes the additives: see [CalcResult] for the water to pour in. */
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

private const val ML_PER_L = 1000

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

    /** Water for one full tank. Additives take up room too, so everything together comes to the tank's capacity. */
    val fullTankWaterL: Double? get() = plan?.let { it.waterPerTankL - litresOf { a -> a.perFullTankMl } }

    /** Water for the part tank, after its herbicide and additives. */
    val finalTankWaterL: Double? get() = plan?.let { it.finalWaterL - litresOf { a -> a.finalTankMl } }

    val totalWaterL: Double?
        get() = plan?.let { p ->
            p.totalWaterL - p.fullTanks * litresOf { it.perFullTankMl } - litresOf { it.finalTankMl }
        }

    /** True when the herbicide and additives leave no room for water. */
    val mixImpossible: Boolean get() = plan?.ratesConflict == true || (totalWaterL ?: 0.0) < 0

    private fun litresOf(amountMl: (AdditiveAmounts) -> Double?): Double =
        additives.sumOf { amountMl(it) ?: 0.0 } / ML_PER_L
}
