package io.github.lgm_enterprises.boomspray.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.lgm_enterprises.boomspray.domain.model.CalcResult
import io.github.lgm_enterprises.boomspray.ui.about.AboutDialog
import io.github.lgm_enterprises.boomspray.ui.jobs.JobActions
import io.github.lgm_enterprises.boomspray.ui.jobs.JobsSheet
import io.github.lgm_enterprises.boomspray.ui.keypad.KeypadController
import io.github.lgm_enterprises.boomspray.ui.keypad.KeypadDock
import io.github.lgm_enterprises.boomspray.ui.keypad.LocalKeypad
import io.github.lgm_enterprises.boomspray.ui.nozzles.NozzleActions
import io.github.lgm_enterprises.boomspray.ui.nozzles.NozzlesTab
import io.github.lgm_enterprises.boomspray.ui.nozzles.TimerState
import io.github.lgm_enterprises.boomspray.ui.nozzles.rememberTimerState
import io.github.lgm_enterprises.boomspray.ui.progress.Step
import io.github.lgm_enterprises.boomspray.ui.progress.StepProgress
import io.github.lgm_enterprises.boomspray.ui.results.ResultsTab
import io.github.lgm_enterprises.boomspray.ui.setup.AdditiveActions
import io.github.lgm_enterprises.boomspray.ui.setup.SetupTab
import io.github.lgm_enterprises.boomspray.ui.tutorial.LocalTutorialTargets
import io.github.lgm_enterprises.boomspray.ui.tutorial.ScreenTutorialHost
import io.github.lgm_enterprises.boomspray.ui.tutorial.TutorialLayer
import io.github.lgm_enterprises.boomspray.ui.tutorial.TutorialScript
import io.github.lgm_enterprises.boomspray.ui.tutorial.TutorialTarget
import io.github.lgm_enterprises.boomspray.ui.tutorial.TutorialTargets
import io.github.lgm_enterprises.boomspray.ui.tutorial.tutorialTarget

/** Main screen with the tutorial drawn on top while it runs. */
@Composable
fun CalibratorScreen(vm: CalibratorViewModel) {
    val form by vm.form.collectAsStateWithLifecycle()
    val result by vm.result.collectAsStateWithLifecycle()
    val tutorialStep by vm.tutorialStep.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableStateOf(Step.NOZZLES) }
    var focusNext by rememberSaveable { mutableStateOf(false) }
    // During the tutorial the cursor stays put, so the keyboard doesn't cover the bubbles.
    val timer = rememberTimerState { if (vm.tutorialStep.value == null) focusNext = true }
    val targets = remember { TutorialTargets() }
    val keypad = remember { KeypadController() }
    val focus = LocalFocusManager.current
    // Close the number pad when the tutorial starts, so it doesn't cover the bubbles.
    LaunchedEffect(tutorialStep != null) { if (tutorialStep != null) focus.clearFocus() }

    val current = form ?: return Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
    ResetTimerOnJobChange(timer, current.id)
    val host = remember(vm, timer) { ScreenTutorialHost(vm, timer) { tab = it } }
    val swipeEnabled = tutorialStep?.let { TutorialScript.steps[it].allowSwipe } ?: true
    val nozzleActions = NozzleActions(vm::setNozzleCount, vm::setNozzleSpec, vm::setReading) { focusNext = false }
    val screen = ScreenState(current, result, tab, swipeEnabled)

    CompositionLocalProvider(LocalTutorialTargets provides targets, LocalKeypad provides keypad) {
        Box(Modifier.fillMaxSize()) {
            MainScaffold(vm, screen, { tab = it }, TimerBinding(timer, focusNext, nozzleActions))
            tutorialStep?.let { TutorialLayer(it, host, targets, vm::nextTutorialStep, vm::endTutorial) }
        }
    }
}

/** What the main scaffold shows: the open job, its results, the chosen tab and whether swiping works. */
private data class ScreenState(val form: JobForm, val result: CalcResult?, val tab: Step, val swipeEnabled: Boolean)

/** Top bar, step names, swipeable pages, and the saved jobs sheet and About dialog. */
@Composable
private fun MainScaffold(vm: CalibratorViewModel, screen: ScreenState, onTab: (Step) -> Unit, timer: TimerBinding) {
    var showJobs by rememberSaveable { mutableStateOf(false) }
    var showAbout by rememberSaveable { mutableStateOf(false) }
    val steps = StepProgress.visibleSteps(screen.form, screen.result)
    val visible = steps.map { it.step }
    // If the open tab has just been hidden, fall back to the last tab still shown.
    val shown = screen.tab.takeIf { it in visible } ?: visible.last()
    LaunchedEffect(shown) { onTab(shown) }
    val pager = rememberStepPagerState(visible, shown, onTab)

    Scaffold(
        topBar = { ScreenTopBar(screen, onJobs = { showJobs = true }, onAbout = { showAbout = true }) },
    ) { inner ->
        Column(Modifier.padding(inner).consumeWindowInsets(inner).imePadding()) {
            val position = { pager.currentPage + pager.currentPageOffsetFraction }
            StepTabBar(steps, position, Modifier.tutorialTarget(TutorialTarget.TABS))
            StepPager(pager, visible, screen.swipeEnabled, Modifier.weight(1f).tutorialTarget(TutorialTarget.PAGE)) {
                TabContent(it, screen.form, screen.result, vm, timer)
            }
            KeypadDock()
        }
    }
    if (showJobs) {
        val actions = JobActions(vm::openJob, vm::newJob, vm::renameJob, vm::deleteJob)
        JobsSheet(vm.jobs.collectAsStateWithLifecycle().value, screen.form.id, actions) { showJobs = false }
    }
    if (showAbout) AboutDialog(onShowTutorial = vm::startTutorial) { showAbout = false }
}

@Composable
private fun ScreenTopBar(screen: ScreenState, onJobs: () -> Unit, onAbout: () -> Unit) {
    val context = LocalContext.current
    val canShare = screen.result?.nozzles?.totalMlMin != null
    val onShare = { shareResults(context, screen.form.name, screen.result) }
    TopBar(screen.form.name, canShare, TopBarActions(onJobs, onShare, onAbout))
}

/** Resets the timer when a different job is opened (not on rotation, when the id is unchanged). */
@Composable
private fun ResetTimerOnJobChange(timer: TimerState, jobId: Long) {
    var timerJobId by rememberSaveable { mutableLongStateOf(jobId) }
    LaunchedEffect(jobId) {
        if (timerJobId != jobId) {
            timerJobId = jobId
            timer.stop()
        }
    }
}

/** What the Nozzles tab needs from the screen: the shared timer and the "jump to next nozzle" request. */
private data class TimerBinding(val timer: TimerState, val focusNext: Boolean, val actions: NozzleActions)

@Composable
private fun TabContent(step: Step, form: JobForm, result: CalcResult?, vm: CalibratorViewModel, timer: TimerBinding) {
    when (step) {
        Step.NOZZLES -> NozzlesTab(form, result?.nozzles, timer.timer, timer.focusNext, timer.actions)
        Step.SETUP -> SetupTab(
            form = form,
            onFieldChange = vm::setSetup,
            additives = AdditiveActions(vm::addAdditive, vm::setAdditiveName, vm::setAdditiveMl, vm::removeAdditive),
        )
        Step.RESULTS -> ResultsTab(result)
    }
}
