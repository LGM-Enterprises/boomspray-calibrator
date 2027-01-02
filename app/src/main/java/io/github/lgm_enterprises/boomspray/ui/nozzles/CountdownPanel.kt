package io.github.lgm_enterprises.boomspray.ui.nozzles

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import io.github.lgm_enterprises.boomspray.domain.model.UnitSystem
import io.github.lgm_enterprises.boomspray.ui.common.LocalUnitSystem
import io.github.lgm_enterprises.boomspray.ui.theme.CountdownTrack

/** Full-tab countdown, to read at arm's length while holding the jug. */
@Composable
fun CountdownPanel(timer: TimerState, nozzleCount: Int, onStop: () -> Unit) {
    TestPanel("Nozzle ${timer.nozzle + 1} of $nozzleCount", PanelButton("Stop", onStop)) { Countdown(timer, it) }
}

@Composable
private fun Countdown(timer: TimerState, clockHeight: Dp) {
    val waiting = timer.lead > 0
    // Sized to the screen, not the phone's text size, because it is already as large as fits.
    val clockSize = with(LocalDensity.current) { clockHeight.toSp() }
    Column(
        modifier = Modifier.padding(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            if (waiting) timer.lead.toString() else clock(timer.remaining),
            fontSize = clockSize,
            lineHeight = clockSize,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
        )
        LinearProgressIndicator(
            progress = { 1f - timer.remaining.toFloat() / TimerState.SECONDS },
            modifier = Modifier.fillMaxWidth().heightIn(min = 12.dp),
            color = Color.White,
            trackColor = CountdownTrack,
        )
        Text(
            if (waiting) "Get ready. Put the jug under the nozzle at the beep."
            else "Keep the jug under the nozzle. The phone beeps and vibrates when time is up.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
        Text(
            "For the best accuracy, weigh the jug instead of reading its scale. " +
                "${waterWeight(LocalUnitSystem.current)} Take off the weight of the empty jug.",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
    }
}

private fun waterWeight(system: UnitSystem): String =
    if (system == UnitSystem.US) "Divide the water's weight in ounces by 1.043 to get fl oz." else "1 gram of water is 1 ml."

private fun clock(seconds: Int): String = "%d:%02d".format(seconds / 60, seconds % 60)
