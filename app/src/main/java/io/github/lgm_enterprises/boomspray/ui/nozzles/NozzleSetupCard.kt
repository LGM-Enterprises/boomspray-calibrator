package io.github.lgm_enterprises.boomspray.ui.nozzles

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSummary
import io.github.lgm_enterprises.boomspray.ui.JobForm
import io.github.lgm_enterprises.boomspray.ui.common.CheckboxRow
import io.github.lgm_enterprises.boomspray.ui.common.MainButton
import io.github.lgm_enterprises.boomspray.ui.common.PlainCard
import io.github.lgm_enterprises.boomspray.ui.common.SectionTitle
import io.github.lgm_enterprises.boomspray.ui.tutorial.TutorialTarget
import io.github.lgm_enterprises.boomspray.ui.tutorial.tutorialTarget

/** Nozzle count, size, pressure, limit and spoken prompts. Done folds them to one line and shows the nozzle tests. */
@Composable
fun NozzleSetupCard(form: JobForm, summary: NozzleSummary, state: NozzleTabState, actions: NozzleActions) {
    val focus = LocalFocusManager.current
    // Leaving the box first closes the keyboard, because the box is about to go.
    val setOpen = { open: Boolean ->
        focus.clearFocus()
        actions.onSetupOpen(open)
    }
    PlainCard {
        if (state.setupOpen) NozzleSetupFields(form, state.voiceOn, actions) { setOpen(false) }
        else NozzleSetupLine(form, summary) { setOpen(true) }
    }
}

@Composable
private fun NozzleSetupLine(form: JobForm, summary: NozzleSummary, onOpen: () -> Unit) {
    Row(
        modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(nozzleSetupTitle(form.nozzleCount, summary.spec, form.nozzleSpec.unit), fontWeight = FontWeight.Bold)
            Text(
                nozzleRangeText(summary),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        TextButton(onClick = onOpen) { Text("Change", fontWeight = FontWeight.Bold) }
    }
}

@Composable
private fun NozzleSetupFields(form: JobForm, voiceOn: Boolean, actions: NozzleActions, onDone: () -> Unit) {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionTitle("Your nozzles")
        NozzleCountRow(form.nozzleCount, actions.onCountChange)
        NozzleSpecFields(form.nozzleSpec, actions, Modifier.tutorialTarget(TutorialTarget.NOZZLE_SPEC))
        CheckboxRow("Spoken prompts", voiceOn, actions.onVoiceChange)
        MainButton("Done", onDone, Modifier.fillMaxWidth())
    }
}
