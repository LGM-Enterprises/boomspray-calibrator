package io.github.lgm_enterprises.boomspray.ui.tutorial

import androidx.compose.runtime.snapshotFlow
import io.github.lgm_enterprises.boomspray.domain.model.BoomSpec
import io.github.lgm_enterprises.boomspray.ui.CalibratorViewModel
import io.github.lgm_enterprises.boomspray.ui.NozzleSpecForm
import io.github.lgm_enterprises.boomspray.ui.SetupField
import io.github.lgm_enterprises.boomspray.ui.nozzles.TimerState
import io.github.lgm_enterprises.boomspray.ui.progress.Step
import io.github.lgm_enterprises.boomspray.ui.progress.StepProgress
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull

/** Connects the tutorial to the real screen: the view model, the timer and the selected tab. */
class ScreenTutorialHost(
    private val vm: CalibratorViewModel,
    private val timer: TimerState,
    private val selectStep: (Step) -> Unit,
) : TutorialHost {

    override suspend fun beginDemo() = vm.beginDemo()

    override fun setNozzleCount(count: Int) = vm.setNozzleCount(count)

    override fun setNozzleSpec(spec: NozzleSpecForm) = vm.setNozzleSpec(spec)

    override fun showNozzleTests() = vm.openNozzleSetup(false)

    override fun setReading(index: Int, text: String) = vm.setReading(index, text)

    override fun setSetup(field: SetupField, text: String) =
        if (field == SetupField.AREA) vm.setPaddockHa(text) else vm.setSetup(field, text)

    override fun setBoom(boom: BoomSpec) = vm.setBoom(boom)

    override fun setAdditiveMl(index: Int, text: String) = vm.setAdditiveMl(index, text)

    override suspend fun showStep(step: Step) {
        // Results are worked out just after the form changes; wait until the step is unlocked.
        withTimeoutOrNull(SHOW_TIMEOUT_MS) {
            snapshotFlow {
                vm.form?.let { form -> StepProgress.visibleSteps(form, vm.result).any { it.step == step } } ?: false
            }.first { it }
        }
        selectStep(step)
    }

    override suspend fun runTimer(animate: Boolean) {
        if (!animate) return timer.stop()
        timer.startFast()
        snapshotFlow { timer.running }.first { !it }
    }

    private companion object {
        const val SHOW_TIMEOUT_MS = 2000L
    }
}
