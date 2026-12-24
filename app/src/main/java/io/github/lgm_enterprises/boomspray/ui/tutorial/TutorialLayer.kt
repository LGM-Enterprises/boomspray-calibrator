package io.github.lgm_enterprises.boomspray.ui.tutorial

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch

/**
 * Runs tutorial step [index]: plays its demo when it appears, and on Next first completes the
 * demo instantly (so the screen is always in the same state) before moving on.
 * Back or Skip ends the tutorial.
 */
@Composable
fun TutorialLayer(
    index: Int,
    host: TutorialHost,
    targets: TutorialTargets,
    onNext: () -> Unit,
    onEnd: () -> Unit,
) {
    val steps = TutorialScript.steps
    val step = steps[index]
    val scope = rememberCoroutineScope()
    val demo = remember { mutableStateOf<Job?>(null) }
    val busy = remember(index) { mutableStateOf(false) }
    LaunchedEffect(index) {
        demo.value = launch { step.act(host, true) }
    }
    val skip = {
        demo.value?.cancel()
        onEnd()
    }
    BackHandler(onBack = skip)
    TutorialOverlay(
        step = step,
        content = BubbleContent(step.text, index + 1, steps.size),
        target = targets[step.target],
        onNext = {
            if (!busy.value) {
                busy.value = true
                scope.launch {
                    demo.value?.cancelAndJoin()
                    step.act(host, false)
                    onNext()
                }
            }
        },
        onSkip = skip,
    )
}
