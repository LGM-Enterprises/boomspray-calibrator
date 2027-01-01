package io.github.lgm_enterprises.boomspray.ui

import io.github.lgm_enterprises.boomspray.domain.model.CalcResult
import io.github.lgm_enterprises.boomspray.domain.model.DropletResult
import io.github.lgm_enterprises.boomspray.domain.model.DropletSpec
import io.github.lgm_enterprises.boomspray.domain.model.DropletStatus
import io.github.lgm_enterprises.boomspray.domain.model.NozzleResult
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSpec
import io.github.lgm_enterprises.boomspray.domain.model.NozzleStatus
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSummary
import io.github.lgm_enterprises.boomspray.domain.model.TankPlan
import io.github.lgm_enterprises.boomspray.ui.progress.Step
import io.github.lgm_enterprises.boomspray.ui.progress.StepMark
import io.github.lgm_enterprises.boomspray.ui.progress.StepProgress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StepProgressTest {

    private val fullSetup = SetupField.entries.associateWith { "5" }

    private fun form(readings: List<String>, setup: Map<SetupField, String> = emptyMap()) = JobForm(
        id = 1, name = "Test", nozzleCount = readings.size, readings = readings,
        setup = setup, additives = emptyList(),
    )

    private fun result(statuses: List<NozzleStatus>, plan: TankPlan? = null, rated: Double? = 1.0) = CalcResult(
        nozzles = NozzleSummary(
            tested = statuses.size, totalMlMin = 1.0, spec = NozzleSpec(), ratedMlMin = rated, upperLimit = 1.05, lowerLimit = 0.95,
            nozzles = statuses.mapIndexed { i, s -> NozzleResult(i + 1, 1.0, 1.0, s) },
        ),
        plan = plan,
        additives = emptyList(),
    )

    private fun plan(totalWater: Double) = TankPlan(
        sprayRateLHa = 100.0, fullTanks = 1, totalWaterL = totalWater, totalHerbicideL = 1.0,
        herbicidePerTankL = 1.0, waterPerTankL = 1.0, finalWaterL = 0.0, finalHerbicideL = 0.0,
    )

    @Test
    fun firstBlankReading_findsFirstEmptyOrInvalid() {
        assertEquals(1, form(listOf("500", "", "510")).firstBlankReading())
        assertEquals(0, form(listOf("abc", "500")).firstBlankReading())
        assertNull(form(listOf("500", "0")).firstBlankReading())
    }

    @Test
    fun firstBlankReading_countsNozzlesWithNoStoredReading() {
        val f = form(listOf("500")).copy(nozzleCount = 3)
        assertEquals(1, f.firstBlankReading())
    }

    @Test
    fun onlyNozzlesShown_untilAllReadingsEntered() {
        val steps = StepProgress.visibleSteps(form(listOf("500", ""), fullSetup), null)
        assertEquals(listOf(Step.NOZZLES), steps.map { it.step })
        assertEquals(StepMark.NONE, steps[0].mark)
    }

    @Test
    fun setupShown_whenNozzlesComplete() {
        val steps = StepProgress.visibleSteps(form(listOf("500", "510")), result(List(2) { NozzleStatus.OK }))
        assertEquals(listOf(Step.NOZZLES, Step.SETUP), steps.map { it.step })
        assertEquals(StepMark.DONE, steps[0].mark)
        assertEquals(StepMark.NONE, steps[1].mark)
    }

    @Test
    fun nozzlesNotTicked_untilCheckedAgainstRatedFlow() {
        val r = result(List(2) { NozzleStatus.BLANK }, rated = null)
        val steps = StepProgress.visibleSteps(form(listOf("500", "510")), r)
        assertEquals(listOf(Step.NOZZLES, Step.SETUP), steps.map { it.step })
        assertEquals(StepMark.NONE, steps[0].mark)
    }

    @Test
    fun resultsShown_whenSetupComplete() {
        val r = result(listOf(NozzleStatus.OK, NozzleStatus.OK), plan(100.0))
        val steps = StepProgress.visibleSteps(form(listOf("500", "510"), fullSetup), r)
        assertEquals(listOf(Step.NOZZLES, Step.SETUP, Step.RESULTS), steps.map { it.step })
        assertEquals(listOf(StepMark.DONE, StepMark.DONE, StepMark.DONE), steps.map { it.mark })
    }

    @Test
    fun nozzleOutsideLimits_warnsOnNozzlesAndResults() {
        val r = result(listOf(NozzleStatus.OK, NozzleStatus.LOW), plan(100.0))
        val steps = StepProgress.visibleSteps(form(listOf("500", "400"), fullSetup), r)
        assertEquals(listOf(StepMark.WARNING, StepMark.DONE, StepMark.WARNING), steps.map { it.mark })
    }

    @Test
    fun rateConflict_warnsOnResultsOnly() {
        val r = result(listOf(NozzleStatus.OK, NozzleStatus.OK), plan(-5.0))
        val steps = StepProgress.visibleSteps(form(listOf("500", "510"), fullSetup), r)
        assertEquals(listOf(StepMark.DONE, StepMark.DONE, StepMark.WARNING), steps.map { it.mark })
    }

    @Test
    fun setupAndResultsWarn_whenDropletsAreTooFine() {
        val droplets = DropletResult(DropletSpec(enabled = true), DropletStatus.TOO_FINE)
        val r = result(List(2) { NozzleStatus.OK }, plan(100.0)).copy(droplets = droplets)
        val steps = StepProgress.visibleSteps(form(listOf("500", "510"), fullSetup), r)
        assertEquals(StepMark.WARNING, steps[1].mark)
        assertEquals(StepMark.WARNING, steps[2].mark)
    }

    @Test
    fun missingSetupFields_listsBlankAndInvalid() {
        val setup = fullSetup + (SetupField.TANK to "") + (SetupField.AREA to "0")
        val missing = StepProgress.missingSetupFields(form(listOf("500"), setup))
        assertEquals(listOf(SetupField.TANK, SetupField.AREA), missing)
    }
}
