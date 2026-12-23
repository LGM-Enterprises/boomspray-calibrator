package io.github.lgm_enterprises.boomspray.domain.model

/** How a nozzle's output compares with the average (limits are +/-10%). */
enum class NozzleStatus { BLANK, LOW, OK, HIGH }

data class NozzleResult(
    val number: Int,
    val reading: Double?,
    /** Reading divided by the average, e.g. 1.02 = 102%. */
    val ratio: Double?,
    val status: NozzleStatus,
)

data class NozzleSummary(
    val tested: Int,
    val totalMlMin: Double?,
    val averageMlMin: Double?,
    val upperLimit: Double?,
    val lowerLimit: Double?,
    val nozzles: List<NozzleResult>,
)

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
)
