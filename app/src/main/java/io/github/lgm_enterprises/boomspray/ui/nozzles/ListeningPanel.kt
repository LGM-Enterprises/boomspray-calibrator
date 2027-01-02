package io.github.lgm_enterprises.boomspray.ui.nozzles

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.lgm_enterprises.boomspray.domain.model.Measure
import io.github.lgm_enterprises.boomspray.domain.model.UnitSystem
import io.github.lgm_enterprises.boomspray.ui.common.LocalUnitSystem
import io.github.lgm_enterprises.boomspray.ui.formatInput
import io.github.lgm_enterprises.boomspray.ui.voice.RoundQuestion
import io.github.lgm_enterprises.boomspray.ui.voice.RoundView

/** Covers the tab while the app listens for a reading, with what it heard and what can be said. */
@Composable
fun ListeningPanel(view: RoundView, nozzleCount: Int, onStop: () -> Unit) {
    val system = LocalUnitSystem.current
    val button = PanelButton(if (view.question == RoundQuestion.NEXT) "Stop" else "Type it instead", onStop)
    TestPanel("Nozzle ${view.nozzle + 1} of $nozzleCount", button) {
        Column(
            modifier = Modifier.padding(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                view.heard?.let { "${formatInput(it)} ${Measure.READING.unit(system).label}" } ?: "Listening",
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Text(whatToSay(view, system), style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        }
    }
}

/** The words the app understands at this point. */
fun whatToSay(view: RoundView, system: UnitSystem): String = when (view.question) {
    RoundQuestion.READING -> {
        val example = if (system == UnitSystem.US) "fluid ounces, such as \"26.7\"" else "ml, such as \"790\""
        "Say the reading in $example. Say \"again\" to time this nozzle again."
    }
    RoundQuestion.CONFIRM -> "That is a long way from the rated flow. Say \"yes\" if it's right, or say the number again."
    RoundQuestion.NEXT ->
        if (view.next == null) "All nozzles entered."
        else "Put the jug under nozzle ${view.next + 1}, then say \"next\".\n\n" +
            "Say a number to correct this reading, or \"again\" to time this nozzle again."
}
