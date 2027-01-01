package io.github.lgm_enterprises.boomspray.domain

import io.github.lgm_enterprises.boomspray.domain.model.Additive
import io.github.lgm_enterprises.boomspray.domain.model.AdditiveAmounts
import io.github.lgm_enterprises.boomspray.domain.model.CalcResult
import io.github.lgm_enterprises.boomspray.domain.model.Job
import io.github.lgm_enterprises.boomspray.domain.model.Setup
import io.github.lgm_enterprises.boomspray.domain.model.TankPlan
import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.floor

/** Tank mix formulas match "Boomspray calibration v1.2.xlsx". The nozzle check does not: see [NozzleCheck]. */
class SprayCalculator : Calculator {

    override fun calculate(job: Job): CalcResult {
        val summary = NozzleCheck.summarize(job.activeReadings(), job.nozzleSpec)
        val plan = summary.totalMlMin?.let { planTanks(it, job.setup) }
        val additives = job.additives.map { additiveAmounts(it, job.setup.tankL, plan) }
        return CalcResult(
            nozzles = summary,
            plan = plan,
            additives = additives,
            boomHeight = BoomHeight.calculate(job.setup.widthM, job.nozzleCount, job.boom),
            droplets = DropletCheck.check(job.droplets, job.nozzleSpec),
            sprayRateLHa = summary.totalMlMin?.let { sprayRate(it, job.setup) },
        )
    }

    private fun sprayRate(totalMlMin: Double, setup: Setup): Double? {
        val width = setup.widthM.positiveOrNull() ?: return null
        val speed = setup.speedKph.positiveOrNull() ?: return null
        // L/min x 600 / (width m x speed km/h) = L/ha
        return (totalMlMin / 1000) * 600 / (width * speed)
    }

    private fun planTanks(totalMlMin: Double, setup: Setup): TankPlan? {
        val tank = setup.tankL.positiveOrNull() ?: return null
        val rate = sprayRate(totalMlMin, setup) ?: return null
        val chemRate = setup.chemRateLHa.positiveOrNull() ?: return null
        val area = setup.areaHa.positiveOrNull() ?: return null

        val mix = area * rate
        val herbicide = chemRate * area
        val perTank = (chemRate * tank) / rate
        val fullTanks = floor(excelRound(mix / tank, 6)).toInt()
        val finalHerbicide = excelRound(herbicide - perTank * fullTanks, 3)
        val finalWater = excelRound((mix - fullTanks * tank) - finalHerbicide, 3)
        return TankPlan(
            sprayRateLHa = rate,
            fullTanks = fullTanks,
            totalWaterL = mix - herbicide,
            totalHerbicideL = herbicide,
            herbicidePerTankL = perTank,
            waterPerTankL = tank - perTank,
            finalWaterL = finalWater,
            finalHerbicideL = finalHerbicide,
        )
    }

    private fun additiveAmounts(additive: Additive, tankL: Double?, plan: TankPlan?): AdditiveAmounts {
        val dose = additive.mlPer100L
        val perFull = if (dose != null && tankL != null) dose * tankL / 100 else null
        val final = if (dose != null && plan != null) dose * plan.finalTankL / 100 else null
        return AdditiveAmounts(additive.name, perFull, final)
    }

    private fun Double?.positiveOrNull(): Double? = this?.takeIf { it > 0 }

    companion object {
        /** Same as Excel ROUND: halves round away from zero. */
        fun excelRound(value: Double, digits: Int): Double =
            BigDecimal(value.toString()).setScale(digits, RoundingMode.HALF_UP).toDouble()
    }
}
