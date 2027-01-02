package io.github.lgm_enterprises.boomspray.ui.share

import io.github.lgm_enterprises.boomspray.domain.SprayCalculator
import io.github.lgm_enterprises.boomspray.domain.model.Additive
import io.github.lgm_enterprises.boomspray.domain.model.BoomSpec
import io.github.lgm_enterprises.boomspray.domain.model.DropletSize
import io.github.lgm_enterprises.boomspray.domain.model.DropletSpec
import io.github.lgm_enterprises.boomspray.domain.model.FanAngle
import io.github.lgm_enterprises.boomspray.domain.model.Job
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSize
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSpec
import io.github.lgm_enterprises.boomspray.domain.model.Setup
import io.github.lgm_enterprises.boomspray.domain.model.UnitSystem
import org.junit.Assert.assertTrue
import org.junit.Test

class ShareFormatterTest {

    /** 2 nozzles x 500 ml, 1 m, 6 km/h = 100 L/ha. A 100 L tank covers 1 ha. */
    @Test
    fun smallHerbicideAmountsAreSharedInMl() {
        val job = Job(
            name = "Small",
            nozzleCount = 2,
            readings = listOf(500.0, 500.0),
            setup = Setup(tankL = 100.0, widthM = 1.0, chemRateLHa = 0.025, areaHa = 1.4, speedKph = 6.0),
        )
        val text = ShareFormatter.format(job.name, SprayCalculator().calculate(job))
        assertTrue(text, "Total herbicide: 35 ml" in text)
        assertTrue(text, "L, herbicide 25 ml" in text)
        assertTrue(text, "L, herbicide 10 ml" in text)
    }

    private val checked = Job(
        name = "Checked",
        nozzleCount = 2,
        readings = listOf(800.0, 700.0),
        nozzleSpec = NozzleSpec(NozzleSize.SIZE_02, pressureBar = 3.0),
    )

    @Test
    fun nozzleCheckIsSharedAgainstRatedFlow() {
        val text = ShareFormatter.format(checked.name, SprayCalculator().calculate(checked))
        assertTrue(text, "Rated flow: 0.79 L/min (size 02 at 3 bar)" in text)
        assertTrue(text, "Limits: 0.75 to 0.83 L/min" in text)
        assertTrue(text, "Outside +/-5% of rated flow: Nozzle 2 (89%)" in text)
    }

    @Test
    fun missingPressureIsSharedAsNotChecked() {
        val job = checked.copy(nozzleSpec = NozzleSpec(NozzleSize.SIZE_02))
        val text = ShareFormatter.format(job.name, SprayCalculator().calculate(job))
        assertTrue(text, "Not checked against rated flow" in text)
        assertTrue(text, "Outside" !in text)
    }

    private val mixed = Job(
        name = "Mixed",
        nozzleCount = 2,
        readings = listOf(500.0, 500.0),
        setup = Setup(tankL = 100.0, widthM = 1.0, chemRateLHa = 1.0, areaHa = 1.4, speedKph = 6.0),
        additives = listOf(Additive("Dye"), Additive("", mlPer100L = 50.0)),
    )

    @Test
    fun additiveWithNoNameIsStillShared() {
        val text = ShareFormatter.format(mixed.name, SprayCalculator().calculate(mixed))
        assertTrue(text, "Additive 2 50 ml" in text)
        assertTrue(text, "Dye" !in text)
    }

    @Test
    fun boomHeightAndDropletCheckAreShared() {
        val spec = NozzleSpec(NozzleSize.SIZE_02, pressureBar = 3.0)
        val droplets = DropletSpec(enabled = true, labelMinimum = DropletSize.VERY_COARSE).withNozzle(DropletSize.COARSE, spec)
        val job = mixed.copy(nozzleSpec = spec, boom = BoomSpec(FanAngle.DEG_110, pwm = true), droplets = droplets)
        val text = ShareFormatter.format(job.name, SprayCalculator().calculate(job))
        assertTrue(text, "calculated minimum 35 cm" in text)
        assertTrue(text, "GRDC minimum for PWM: 70 cm" in text)
        assertTrue(text, "Droplet size: Coarse. Label minimum: Very coarse." in text)
        assertTrue(text, "Too fine for the product label" in text)
    }

    @Test
    fun everyUnitIsUsInAUsSummary() {
        val job = mixed.copy(nozzleSpec = NozzleSpec(NozzleSize.SIZE_02, pressureBar = 3.0), boom = BoomSpec(FanAngle.DEG_110))
        val text = ShareFormatter.format(job.name, SprayCalculator().calculate(job), ShareUnits(UnitSystem.US))
        assertTrue(text, "Rated flow: 0.209 gal/min (size 02 at 43.5 psi)" in text)
        assertTrue(text, "Spray rate: 10.7 gal/ac" in text)
        assertTrue(text, "calculated minimum 13.8 in" in text)
        assertTrue(text, "Additive 2 1.7 fl oz" in text)
        listOf(" L", " ml", "L/", " cm").forEach { assertTrue("$it in $text", "$it " !in text.replace("\n", " ")) }
    }

    @Test
    fun boomLinesAreLeftOutWhenNotUsed() {
        val text = ShareFormatter.format(mixed.name, SprayCalculator().calculate(mixed))
        assertTrue(text, "Boom height" !in text && "Droplet" !in text)
    }

    @Test
    fun impossibleMixIsNotShared() {
        val job = mixed.copy(setup = mixed.setup.copy(chemRateLHa = 500.0))
        val text = ShareFormatter.format(job.name, SprayCalculator().calculate(job))
        assertTrue(text, "no mix is possible" in text)
        assertTrue(text, "Water" !in text && "Total" !in text)
    }
}
