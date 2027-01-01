package io.github.lgm_enterprises.boomspray.ui.tutorial

import io.github.lgm_enterprises.boomspray.domain.model.BoomSpec
import io.github.lgm_enterprises.boomspray.ui.NozzleSpecForm
import io.github.lgm_enterprises.boomspray.ui.SetupField
import io.github.lgm_enterprises.boomspray.ui.progress.Step
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class TutorialScriptTest {

    /** Records what the tutorial does instead of changing a real screen. */
    private class FakeHost : TutorialHost {
        var demoStarts = 0
        var count = 0
        var spec: NozzleSpecForm? = null
        var detailsOpen: Boolean? = null
        val readings = mutableMapOf<Int, String>()
        val setup = mutableMapOf<SetupField, String>()
        var boomSpec: BoomSpec? = null
        val additives = mutableMapOf<Int, String>()
        val shown = mutableListOf<Step>()
        var timerRuns = 0

        override suspend fun beginDemo() { demoStarts++ }
        override fun setNozzleCount(count: Int) { this.count = count }
        override fun setNozzleSpec(spec: NozzleSpecForm) { this.spec = spec }
        override fun openNozzleDetails(open: Boolean) { detailsOpen = open }
        override fun setReading(index: Int, text: String) { readings[index] = text }
        override fun setSetup(field: SetupField, text: String) { setup[field] = text }
        override fun setBoom(boom: BoomSpec) { boomSpec = boom }
        override fun setAdditiveMl(index: Int, text: String) { additives[index] = text }
        override suspend fun showStep(step: Step) { shown += step }
        override suspend fun runTimer(animate: Boolean) { timerRuns++ }
    }

    private val steps = TutorialScript.steps

    @Test
    fun everyStepButTheFirstAndLastHasATarget() {
        assertEquals(11, steps.size)
        val without = steps.filter { it.target == TutorialTarget.NONE }
        assertEquals(listOf(steps.first(), steps.last()), without)
    }

    @Test
    fun onlyTheSwipeStepLetsTouchesThrough() {
        val swipe = steps.filter { it.allowSwipe }
        assertEquals(1, swipe.size)
        assertEquals(TutorialTarget.PAGE, swipe.single().target)
    }

    @Test
    fun goingBackShowsTheNozzleDetailsAgain() = runBlocking {
        val host = FakeHost()
        steps[3].run(host, animate = false)
        assertEquals(false, host.detailsOpen)
        steps[2].showScene(host)
        assertEquals(true, host.detailsOpen)
        assertEquals(listOf(Step.NOZZLES, Step.NOZZLES), host.shown)
    }

    @Test
    fun runningEveryStepInstantlyFillsTheWholeExampleJob() = runBlocking {
        val host = FakeHost()
        steps.forEach { it.run(host, false) }
        assertEquals(1, host.demoStarts)
        assertEquals(TutorialScript.DEMO_NOZZLES, host.count)
        assertEquals(TutorialScript.SPEC, host.spec)
        assertEquals(false, host.detailsOpen)
        assertEquals(TutorialScript.READINGS, (0 until TutorialScript.DEMO_NOZZLES).map { host.readings[it] })
        assertEquals(TutorialScript.SETUP.toMap(), host.setup)
        assertEquals(TutorialScript.BOOM, host.boomSpec)
        assertEquals(mapOf(0 to "100", 1 to "50"), host.additives)
        assertEquals(1, host.timerRuns)
        assertEquals(listOf(Step.NOZZLES, Step.SETUP, Step.RESULTS), host.shown.distinct())
    }
}
