package io.github.lgm_enterprises.boomspray.ui.nozzles

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import io.github.lgm_enterprises.boomspray.ui.common.BottomBar
import io.github.lgm_enterprises.boomspray.ui.common.MainButton
import io.github.lgm_enterprises.boomspray.ui.tutorial.TutorialTarget
import io.github.lgm_enterprises.boomspray.ui.tutorial.tutorialTarget

/**
 * The tab's main button: time a nozzle, or go on to Setup once all are entered.
 * [typing] is the nozzle being typed in and [next] the first without a reading, both from 0.
 */
@Composable
fun NozzleBar(typing: Int?, next: Int?, actions: NozzleActions) {
    val focus = LocalFocusManager.current
    // Leaving the box first closes the keyboard: the next minute is spent holding the jug.
    val time = { nozzle: Int ->
        focus.clearFocus()
        actions.onStartTimer(nozzle)
    }
    BottomBar(Modifier.tutorialTarget(TutorialTarget.TIMER)) {
        if (next != null) {
            val nozzle = typing ?: next
            MainButton("Time nozzle ${nozzle + 1} (1 min)", { time(nozzle) }, Modifier.fillMaxWidth())
        } else {
            typing?.let {
                TextButton(onClick = { time(it) }, modifier = Modifier.fillMaxWidth()) {
                    Text("Time nozzle ${it + 1} again")
                }
            }
            MainButton("Continue to Setup", actions.onContinue, Modifier.fillMaxWidth())
        }
    }
}
