package io.github.lgm_enterprises.boomspray.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.lgm_enterprises.boomspray.domain.model.CalcResult
import io.github.lgm_enterprises.boomspray.ui.nozzles.NozzleActions
import io.github.lgm_enterprises.boomspray.ui.nozzles.NozzleTabState
import io.github.lgm_enterprises.boomspray.ui.nozzles.NozzleTest
import io.github.lgm_enterprises.boomspray.ui.nozzles.NozzlesTab
import io.github.lgm_enterprises.boomspray.ui.progress.Step
import io.github.lgm_enterprises.boomspray.ui.results.ResultsTab
import io.github.lgm_enterprises.boomspray.ui.setup.AdditiveActions
import io.github.lgm_enterprises.boomspray.ui.setup.SetupActions
import io.github.lgm_enterprises.boomspray.ui.setup.SetupTab

/** What the pages need from the screen: the view model, the nozzle test, and a way to open another step. */
class StepPageState(val vm: CalibratorViewModel, val test: NozzleTest, val onOpen: (Step) -> Unit)

/** The page for one step. */
@Composable
fun TabContent(step: Step, form: JobForm, result: CalcResult, state: StepPageState) {
    val vm = state.vm
    val tutorialStep by vm.tutorialStep.collectAsStateWithLifecycle()
    when (step) {
        Step.NOZZLES -> NozzlesTab(
            form = form,
            summary = result.nozzles,
            timer = state.test.timer,
            state = NozzleTabState(state.test.focusOn, vm.nozzleSetupOpen, state.test.listening, touring = tutorialStep != null),
            actions = nozzleActions(state),
        )
        Step.SETUP -> SetupTab(
            form = form,
            result = result,
            actions = SetupActions(vm::setSetup, vm::nextAreaUnit, vm::setBoom, vm::setDroplets) { state.onOpen(Step.RESULTS) },
            additives = AdditiveActions(vm::addAdditive, vm::setAdditiveName, vm::setAdditiveMl, vm::removeAdditive),
        )
        Step.RESULTS -> ResultsTab(result, state.onOpen)
    }
}

private fun nozzleActions(state: StepPageState) = NozzleActions(
    onCountChange = state.vm::setNozzleCount,
    onSpecChange = state.vm::setNozzleSpec,
    onSetupOpen = state.vm::openNozzleSetup,
    onPressureUnit = state.vm::nextPressureUnit,
    onReadingChange = state.vm::setReading,
    onStartTimer = state.test::start,
    onStopTimer = state.test::stop,
    onStopListening = state.test::typeInstead,
    onContinue = { state.onOpen(Step.SETUP) },
    onFocusHandled = state.test::focusHandled,
)
