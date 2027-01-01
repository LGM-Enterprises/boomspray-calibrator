package io.github.lgm_enterprises.boomspray.ui

import io.github.lgm_enterprises.boomspray.domain.model.Additive
import io.github.lgm_enterprises.boomspray.domain.model.Job
import io.github.lgm_enterprises.boomspray.domain.model.Measure
import io.github.lgm_enterprises.boomspray.domain.model.Setup
import io.github.lgm_enterprises.boomspray.domain.model.UnitSystem
import org.junit.Assert.assertEquals
import org.junit.Test

class JobUnitsTest {

    private val job = Job(
        name = "Test",
        nozzleCount = 2,
        readings = listOf(790.0, 812.25),
        setup = Setup(tankL = 3000.0, widthM = 12.0, chemRateLHa = 1.5, areaHa = 50.0, speedKph = 10.0),
        additives = listOf(Additive("Dye", 100.0), Additive("Wetter", 0.00012)),
    )

    @Test
    fun usUnitsMatchTheirDefinitions() {
        val perUs = mapOf(
            Measure.TANK to 3.78541, Measure.WIDTH to 0.3048, Measure.SPEED to 1.60934, Measure.CHEM_RATE to 0.0730778,
            Measure.SPRAY_RATE to 9.35396, Measure.FLOW to 3.78541, Measure.READING to 29.5735,
            Measure.DOSE to 7.8125, Measure.HEIGHT to 2.54,
        )
        assertEquals(Measure.entries.toSet(), perUs.keys)
        perUs.forEach { (measure, metric) ->
            assertEquals("$measure", metric, measure.toMetric(1.0, UnitSystem.US), metric * 1e-5)
            assertEquals(5.0, measure.fromMetric(5.0, UnitSystem.METRIC), 0.0)
        }
    }

    @Test
    fun boxesShowUsNumbers() {
        val us = JobForm.from(job).inSystem(UnitSystem.US)
        assertEquals(listOf("26.7", "27.5"), us.readings)
        assertEquals("792.5", us.setupText(SetupField.TANK))
        assertEquals("39.37", us.setupText(SetupField.WIDTH))
        assertEquals("20.53", us.setupText(SetupField.CHEM_RATE))
        assertEquals("6.2", us.setupText(SetupField.SPEED))
        assertEquals("12.8", us.additives[0].ml)
    }

    @Test
    fun switchingBackAndForthNeverChangesTheJob() {
        var form = JobForm.from(job)
        val before = form.toJob()
        assertEquals(job, before)
        repeat(5) {
            form = form.inSystem(UnitSystem.US)
            assertEquals(before, form.toJob())
            form = form.inSystem(UnitSystem.METRIC)
            assertEquals(before, form.toJob())
        }
        assertEquals(listOf("790", "812.25"), form.readings)
    }

    @Test
    fun aNumberTypedInUsUnitsReopensAsTyped() {
        val typed = JobForm.from(Job(name = "New", readings = listOf(null)), system = UnitSystem.US)
            .withReading(0, "26.75").withSetup(SetupField.TANK, "800").withSetup(SetupField.WIDTH, "60.5")
        val saved = typed.toJob()
        assertEquals(791.0919, saved.readings[0]!!, 1e-4)
        assertEquals(3028.3294, saved.setup.tankL!!, 1e-4)
        val reopened = JobForm.from(saved, system = UnitSystem.US)
        assertEquals("26.75", reopened.reading(0))
        assertEquals("800", reopened.setupText(SetupField.TANK))
        assertEquals("60.5", reopened.setupText(SetupField.WIDTH))
    }

    @Test
    fun anUnusableNumberIsLeftAsTyped() {
        val form = JobForm.from(job).withReading(0, ".").withSetup(SetupField.TANK, "0").inSystem(UnitSystem.US)
        assertEquals(".", form.reading(0))
        assertEquals("0", form.setupText(SetupField.TANK))
    }

    @Test
    fun removingAnAdditiveKeepsTheOthersExact() {
        val three = job.copy(additives = listOf(Additive("Dye", 50.0), Additive("Wetter", 100.0), Additive("Oil", 330.0)))
        val form = JobForm.from(three).inSystem(UnitSystem.US).withoutAdditive(0)
        assertEquals(three.additives.drop(1), form.toJob().additives)
    }

    @Test
    fun editingOneBoxKeepsTheOthersExact() {
        val form = JobForm.from(job).inSystem(UnitSystem.US).withReading(0, "27")
        assertEquals(798.4853, form.toJob().readings[0]!!, 1e-4)
        assertEquals(812.25, form.toJob().readings[1]!!, 0.0)
        assertEquals(job.setup, form.toJob().setup)
    }
}
