package io.github.lgm_enterprises.boomspray.ui

import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.lgm_enterprises.boomspray.domain.model.CalcResult
import io.github.lgm_enterprises.boomspray.ui.about.AboutDialog
import io.github.lgm_enterprises.boomspray.ui.about.AppOptions
import io.github.lgm_enterprises.boomspray.ui.about.VoiceSettings
import io.github.lgm_enterprises.boomspray.ui.common.LocalUnitSystem
import io.github.lgm_enterprises.boomspray.ui.jobs.JobActions
import io.github.lgm_enterprises.boomspray.ui.jobs.JobsSheet
import io.github.lgm_enterprises.boomspray.ui.nozzles.NozzleTest
import io.github.lgm_enterprises.boomspray.ui.nozzles.rememberNozzleTest
import io.github.lgm_enterprises.boomspray.ui.progress.Step
import io.github.lgm_enterprises.boomspray.ui.progress.StepProgress
import io.github.lgm_enterprises.boomspray.ui.progress.lockedText
import io.github.lgm_enterprises.boomspray.ui.share.ShareUnits
import io.github.lgm_enterprises.boomspray.ui.tutorial.LocalTutorialTargets
import io.github.lgm_enterprises.boomspray.ui.tutorial.ScreenTutorialHost
import io.github.lgm_enterprises.boomspray.ui.tutorial.TutorialLayer
import io.github.lgm_enterprises.boomspray.ui.tutorial.TutorialMoves
import io.github.lgm_enterprises.boomspray.ui.tutorial.TutorialScript
import io.github.lgm_enterprises.boomspray.ui.tutorial.TutorialTarget
import io.github.lgm_enterprises.boomspray.ui.tutorial.TutorialTargets
import io.github.lgm_enterprises.boomspray.ui.tutorial.tutorialTarget

/** Main screen with the tutorial drawn on top while it runs. */
@Composable
fun CalibratorScreen(vm: CalibratorViewModel) {
    val tutorialStep by vm.tutorialStep.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableStateOf(Step.NOZZLES) }
    val test = rememberNozzleTest(vm)
    val targets = remember { TutorialTargets() }
    val focus = LocalFocusManager.current
    // Close the keyboard when the tutorial starts, so it doesn't cover the bubbles.
    LaunchedEffect(tutorialStep != null) {
        if (tutorialStep != null) {
            focus.clearFocus()
            test.stopListening()
        }
    }

    val current = vm.form ?: return Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
    ResetTimerOnJobChange(test, current.id)
    // Only listen while the Nozzles tab shows that the app is listening.
    LaunchedEffect(tab, test.listening != null) { if (tab != Step.NOZZLES) test.typeInstead() }
    val host = remember(vm, test.timer) { ScreenTutorialHost(vm, test.timer) { tab = it } }
    val moves = remember(vm) { TutorialMoves(vm::nextTutorialStep, vm::previousTutorialStep, vm::endTutorial) }
    val swipeEnabled = tutorialStep?.let { TutorialScript.steps[it].allowSwipe } ?: true
    val screen = ScreenState(current, vm.result ?: return, tab, swipeEnabled)

    CompositionLocalProvider(LocalTutorialTargets provides targets, LocalUnitSystem provides current.system) {
        Box(Modifier.fillMaxSize()) {
            MainScaffold(vm, screen, { tab = it }, test)
            tutorialStep?.let { TutorialLayer(it, host, targets, moves) }
        }
    }
}

/** What the main scaffold shows: the open job, its results, the chosen tab and whether swiping works. */
private data class ScreenState(val form: JobForm, val result: CalcResult, val tab: Step, val swipeEnabled: Boolean)

/** Top bar, step names, swipeable pages, and the saved jobs sheet and About dialog. */
@Composable
private fun MainScaffold(vm: CalibratorViewModel, screen: ScreenState, onTab: (Step) -> Unit, test: NozzleTest) {
    var showJobs by rememberSaveable { mutableStateOf(false) }
    var showAbout by rememberSaveable { mutableStateOf(false) }
    // These boxes cover the page, so the app must not go on listening behind them.
    val covered = showJobs || showAbout
    LaunchedEffect(covered, test.listening != null) { if (covered) test.typeInstead() }
    val focus = LocalFocusManager.current
    Scaffold(
        // Tapping anywhere else leaves the box being typed in, so its reading is checked.
        modifier = Modifier.pointerInput(focus) { detectTapGestures { focus.clearFocus() } },
        topBar = { ScreenTopBar(screen, onJobs = { showJobs = true }, onAbout = { showAbout = true }) },
    ) { inner ->
        val page = Modifier.padding(inner).consumeWindowInsets(inner).imePadding()
        StepArea(vm, screen, onTab, test, page)
    }
    if (showJobs) {
        val actions = JobActions(vm::openJob, vm::newJob, vm::renameJob, vm::deleteJob)
        JobsSheet(vm.jobs.collectAsStateWithLifecycle().value, screen.form.id, actions) { showJobs = false }
    }
    if (showAbout) {
        val options = AppOptions(voiceSettings(vm), vm::chooseUnits)
        AboutDialog(options, onShowTutorial = vm::startTutorial) { showAbout = false }
    }
}

/** Step names with the swipeable pages under them. */
@Composable
private fun StepArea(
    vm: CalibratorViewModel,
    screen: ScreenState,
    onTab: (Step) -> Unit,
    test: NozzleTest,
    modifier: Modifier,
) {
    val visible = StepProgress.visibleSteps(screen.form, screen.result).map { it.step }
    // If the open tab has just been hidden, fall back to the last tab still shown.
    val shown = screen.tab.takeIf { it in visible } ?: visible.last()
    LaunchedEffect(shown) { onTab(shown) }
    val pager = rememberStepPagerState(visible, shown, onTab)
    val focus = LocalFocusManager.current
    // The locked step last tapped, to say why it is locked.
    var asked by remember { mutableStateOf<Step?>(null) }
    val open = { step: Step ->
        focus.clearFocus()
        asked = step.takeIf { it !in visible }
        if (step in visible) onTab(step)
    }
    val steps = StepProgress.allSteps(screen.form, screen.result)
    val position = { pager.currentPage + pager.currentPageOffsetFraction }

    Column(modifier) {
        StepTabBar(steps, position, open, Modifier.tutorialTarget(TutorialTarget.TABS))
        LockedNote(asked?.let { lockedText(it, screen.form) }) { asked = null }
        StepPager(pager, visible, screen.swipeEnabled, Modifier.weight(1f).tutorialTarget(TutorialTarget.PAGE)) {
            TabContent(it, screen.form, screen.result, StepPageState(vm, test, open))
        }
    }
}

@Composable
private fun ScreenTopBar(screen: ScreenState, onJobs: () -> Unit, onAbout: () -> Unit) {
    val context = LocalContext.current
    val canShare = screen.result.nozzles.totalMlMin != null
    val units = ShareUnits(screen.form.system, screen.form.nozzleSpec.unit)
    val onShare = { shareResults(context, screen.form.name, screen.result, units) }
    TopBar(screen.form.name, canShare, TopBarActions(onJobs, onShare, onAbout))
}

private fun voiceSettings(vm: CalibratorViewModel) = VoiceSettings(
    on = vm.voiceOn,
    voiceName = vm.voiceName,
    onChange = vm::changeVoice,
    onChoose = vm::chooseVoice,
    inputOn = vm.voiceInputOn,
    onInputChange = vm::changeVoiceInput,
)

/** Resets the timer when a different job is opened (not on rotation, when the id is unchanged). */
@Composable
private fun ResetTimerOnJobChange(test: NozzleTest, jobId: Long) {
    var timerJobId by rememberSaveable { mutableLongStateOf(jobId) }
    LaunchedEffect(jobId) {
        if (timerJobId != jobId) {
            timerJobId = jobId
            test.stop()
        }
    }
}
