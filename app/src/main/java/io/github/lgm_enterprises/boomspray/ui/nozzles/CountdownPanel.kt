package io.github.lgm_enterprises.boomspray.ui.nozzles

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import io.github.lgm_enterprises.boomspray.ui.common.readableWidth
import io.github.lgm_enterprises.boomspray.ui.theme.CountdownGreen
import io.github.lgm_enterprises.boomspray.ui.theme.CountdownTrack

/** Full-tab countdown, to read at arm's length while holding the jug. */
@Composable
fun CountdownPanel(timer: TimerState, nozzleCount: Int, onStop: () -> Unit, modifier: Modifier = Modifier) {
    Surface(modifier.fillMaxSize(), color = CountdownGreen, contentColor = Color.White) {
        BoxWithConstraints {
            val clockHeight = min(maxWidth * 0.38f, maxHeight * 0.3f)
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = maxHeight)
                    .readableWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    "Nozzle ${timer.nozzle + 1} of $nozzleCount",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                Countdown(timer, clockHeight)
                StopButton(onStop)
            }
        }
    }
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
            "For the best accuracy, weigh the jug instead of reading its scale. 1 gram of water is 1 ml. " +
                "Take off the weight of the empty jug.",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun StopButton(onStop: () -> Unit) {
    OutlinedButton(
        onClick = onStop,
        modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
        border = BorderStroke(2.dp, Color.White),
    ) {
        Text("Stop", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    }
}

private fun clock(seconds: Int): String = "%d:%02d".format(seconds / 60, seconds % 60)
