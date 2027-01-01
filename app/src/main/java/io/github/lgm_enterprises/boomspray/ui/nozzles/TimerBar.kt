package io.github.lgm_enterprises.boomspray.ui.nozzles

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import io.github.lgm_enterprises.boomspray.ui.common.readableWidth

private val BUTTON_HEIGHT = 56.dp

/**
 * Collection timer pinned under the nozzle list. [nextNozzle] is 1-based, or null when all are entered.
 * [warning] is shown here because the full check is at the end of a long list.
 */
@Composable
fun TimerBar(timer: TimerState, nextNozzle: Int?, warning: String?, modifier: Modifier = Modifier) {
    Surface(modifier.fillMaxWidth(), tonalElevation = 3.dp) {
        Row(
            modifier = Modifier.readableWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(Modifier.weight(1f)) {
                // Larger while counting, to read at arm's length while holding the jug.
                val type = MaterialTheme.typography
                Text(clock(timer.remaining), style = if (timer.running) type.displayLarge else type.headlineMedium)
                Text(
                    caption(timer.running, nextNozzle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (warning != null && !timer.running) {
                    Text(warning, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                }
            }
            TimerButton(timer)
        }
    }
}

@Composable
private fun TimerButton(timer: TimerState) {
    val size = Modifier.heightIn(min = BUTTON_HEIGHT)
    val focus = LocalFocusManager.current
    // Starting the timer closes the keyboard: the next minute is spent holding the jug.
    val start = {
        focus.clearFocus()
        timer.start()
    }
    when {
        timer.running -> OutlinedButton(onClick = timer::stop, modifier = size) { Text("Stop") }
        timer.remaining == 0 -> Button(onClick = start, modifier = size) { Text("Restart") }
        else -> Button(onClick = start, modifier = size) { Text("Start 1 min") }
    }
}

private fun caption(running: Boolean, nextNozzle: Int?): String = when {
    nextNozzle == null -> "All nozzles entered"
    running -> "Timing nozzle $nextNozzle"
    else -> "Next: nozzle $nextNozzle"
}

private fun clock(seconds: Int): String = "%d:%02d".format(seconds / 60, seconds % 60)
