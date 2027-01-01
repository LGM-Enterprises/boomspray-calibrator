package io.github.lgm_enterprises.boomspray.ui.tutorial

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch

/** Ways to leave a tutorial step. */
data class TutorialMoves(val onNext: () -> Unit, val onBack: () -> Unit, val onEnd: () -> Unit)

/**
 * Runs tutorial step [index]. Its demo plays the first time the step appears. Next and Back first complete
 * the demo instantly, so the screen is always in the same state. The phone's own Back, or Skip, ends the tutorial.
 */
@Composable
fun TutorialLayer(index: Int, host: TutorialHost, targets: TutorialTargets, moves: TutorialMoves) {
    val steps = TutorialScript.steps
    val step = steps[index]
    val scope = rememberCoroutineScope()
    val demo = remember { mutableStateOf<Job?>(null) }
    val furthest = remember { mutableIntStateOf(-1) }
    val busy = remember(index) { mutableStateOf(false) }
    LaunchedEffect(index) {
        val seen = index <= furthest.intValue
        furthest.intValue = maxOf(index, furthest.intValue)
        demo.value = launch { if (seen) step.showScene(host) else step.run(host, animate = true) }
    }
    val leave = { move: () -> Unit ->
        if (!busy.value) {
            busy.value = true
            scope.launch {
                demo.value?.cancelAndJoin()
                step.run(host, animate = false)
                move()
            }
        }
    }
    val skip = {
        demo.value?.cancel()
        moves.onEnd()
    }
    BackHandler(onBack = skip)
    TutorialOverlay(
        step = step,
        content = BubbleContent(step.text, index + 1, steps.size),
        target = targets[step.target],
        buttons = TutorialMoves({ leave(moves.onNext) }, { leave(moves.onBack) }, skip),
    )
}
