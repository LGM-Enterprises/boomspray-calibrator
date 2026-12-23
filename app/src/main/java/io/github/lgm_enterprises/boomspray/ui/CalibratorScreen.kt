package io.github.lgm_enterprises.boomspray.ui

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.lgm_enterprises.boomspray.R
import io.github.lgm_enterprises.boomspray.domain.model.CalcResult
import io.github.lgm_enterprises.boomspray.ui.about.AboutDialog
import io.github.lgm_enterprises.boomspray.ui.jobs.JobActions
import io.github.lgm_enterprises.boomspray.ui.jobs.JobsSheet
import io.github.lgm_enterprises.boomspray.ui.nozzles.NozzleActions
import io.github.lgm_enterprises.boomspray.ui.nozzles.NozzlesTab
import io.github.lgm_enterprises.boomspray.ui.nozzles.TimerState
import io.github.lgm_enterprises.boomspray.ui.nozzles.rememberTimerState
import io.github.lgm_enterprises.boomspray.ui.progress.Step
import io.github.lgm_enterprises.boomspray.ui.progress.StepProgress
import io.github.lgm_enterprises.boomspray.ui.results.ResultsTab
import io.github.lgm_enterprises.boomspray.ui.setup.AdditiveActions
import io.github.lgm_enterprises.boomspray.ui.setup.SetupTab
import io.github.lgm_enterprises.boomspray.ui.share.ShareFormatter

/** Main screen: top bar, step tabs (shown as each step is completed) and the saved jobs sheet. */
@Composable
fun CalibratorScreen(vm: CalibratorViewModel) {
    val form by vm.form.collectAsStateWithLifecycle()
    val result by vm.result.collectAsStateWithLifecycle()
    val jobs by vm.jobs.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableStateOf(Step.NOZZLES) }
    var showJobs by rememberSaveable { mutableStateOf(false) }
    var showAbout by rememberSaveable { mutableStateOf(false) }
    var focusNext by rememberSaveable { mutableStateOf(false) }
    val timer = rememberTimerState { focusNext = true }
    val context = LocalContext.current

    val current = form ?: return Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
    val steps = StepProgress.visibleSteps(current, result)
    // If the open tab has just been hidden, fall back to the last tab still shown.
    val shown = steps.firstOrNull { it.step == tab }?.step ?: steps.last().step
    LaunchedEffect(shown) { tab = shown }
    ResetTimerOnJobChange(timer, current.id)

    Scaffold(
        topBar = {
            val canShare = result?.nozzles?.averageMlMin != null
            val actions = TopBarActions({ showJobs = true }, { shareResults(context, current.name, result) }) {
                showAbout = true
            }
            TopBar(current.name, canShare, actions)
        },
    ) { inner ->
        Column(Modifier.padding(inner).consumeWindowInsets(inner).imePadding()) {
            StepTabBar(steps, shown) { tab = it }
            val nozzleActions = NozzleActions(vm::setNozzleCount, vm::setReading) { focusNext = false }
            TabContent(shown, current, result, vm, TimerBinding(timer, focusNext, nozzleActions))
        }
    }
    if (showJobs) {
        val actions = JobActions(vm::openJob, vm::newJob, vm::renameJob, vm::deleteJob)
        JobsSheet(jobs, current.id, actions) { showJobs = false }
    }
    if (showAbout) AboutDialog { showAbout = false }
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

private data class TopBarActions(val onJobs: () -> Unit, val onShare: () -> Unit, val onAbout: () -> Unit)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopBar(title: String, canShare: Boolean, actions: TopBarActions) {
    TopAppBar(
        title = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        navigationIcon = {
            IconButton(onClick = actions.onJobs) { Icon(painterResource(R.drawable.ic_folder), "Saved jobs") }
        },
        actions = {
            IconButton(onClick = actions.onShare, enabled = canShare) { Icon(Icons.Filled.Share, "Share results") }
            IconButton(onClick = actions.onAbout) { Icon(Icons.Outlined.Info, "About") }
        },
    )
}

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

private fun shareResults(context: Context, name: String, result: CalcResult?) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Boomspray calibration: $name")
        putExtra(Intent.EXTRA_TEXT, ShareFormatter.format(name, result))
    }
    context.startActivity(Intent.createChooser(send, "Share results"))
}
