package io.github.lgm_enterprises.boomspray.ui.nozzles

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSummary
import io.github.lgm_enterprises.boomspray.ui.JobForm
import io.github.lgm_enterprises.boomspray.ui.common.CheckboxRow
import io.github.lgm_enterprises.boomspray.ui.common.PlainCard
import io.github.lgm_enterprises.boomspray.ui.common.SectionTitle
import io.github.lgm_enterprises.boomspray.ui.tutorial.TutorialTarget
import io.github.lgm_enterprises.boomspray.ui.tutorial.tutorialTarget

/**
 * Nozzle count, size, pressure, limit and spoken prompts, folded to one line once they are filled in.
 * It stays open for a new job, and folds away when a reading is started.
 * Filling it in never folds it, because that would close the keyboard partway through a number.
 */
@Composable
fun NozzleSetupCard(
    form: JobForm,
    summary: NozzleSummary,
    voiceOn: Boolean,
    startedReading: Boolean,
    actions: NozzleActions,
) {
    val complete = summary.ratedMlMin != null
    val hasReadings = form.enteredReadings() > 0
    var open by rememberSaveable(form.id) { mutableStateOf(!complete || !hasReadings) }
    var hadReadings by rememberSaveable(form.id) { mutableStateOf(hasReadings) }
    LaunchedEffect(startedReading) { if (startedReading && complete) open = false }
    // The tutorial fills in readings without the cursor.
    LaunchedEffect(form.id, hasReadings) {
        if (hasReadings && !hadReadings && complete) open = false
        hadReadings = hasReadings
    }
    PlainCard {
        if (open) NozzleSetupFields(form, voiceOn, actions) { open = false }
        else NozzleSetupLine(form, summary) { open = true }
    }
}

@Composable
private fun NozzleSetupLine(form: JobForm, summary: NozzleSummary, onOpen: () -> Unit) {
    Row(
        modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(nozzleSetupTitle(form.nozzleCount, summary.spec), fontWeight = FontWeight.Bold)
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
        NozzleSpecFields(form.nozzleSpec, actions.onSpecChange, Modifier.tutorialTarget(TutorialTarget.NOZZLE_SPEC))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) { CheckboxRow("Spoken prompts", voiceOn, actions.onVoiceChange) }
            TextButton(onClick = onDone) { Text("Done", fontWeight = FontWeight.Bold) }
        }
    }
}
