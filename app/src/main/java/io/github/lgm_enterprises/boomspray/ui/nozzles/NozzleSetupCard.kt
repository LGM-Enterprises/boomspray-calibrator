package io.github.lgm_enterprises.boomspray.ui.nozzles

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSize
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSummary
import io.github.lgm_enterprises.boomspray.ui.JobForm
import io.github.lgm_enterprises.boomspray.ui.common.MainButton
import io.github.lgm_enterprises.boomspray.ui.common.PlainCard
import io.github.lgm_enterprises.boomspray.ui.common.SectionTitle
import io.github.lgm_enterprises.boomspray.ui.tutorial.TutorialTarget
import io.github.lgm_enterprises.boomspray.ui.tutorial.tutorialTarget

/** Nozzle count, size, pressure and limit. Done folds them to one line and shows the nozzle tests. */
@Composable
fun NozzleSetupCard(form: JobForm, summary: NozzleSummary, state: NozzleTabState, actions: NozzleActions) {
    val focus = LocalFocusManager.current
    // Leaving the box first closes the keyboard, because the box is about to go.
    val setOpen = { open: Boolean ->
        focus.clearFocus()
        actions.onSetupOpen(open)
    }
    PlainCard {
        if (state.setupOpen) NozzleSetupFields(form, actions) { setOpen(false) }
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
            SetupTitle(nozzleSetupTitle(form.nozzleCount, summary.spec, form.nozzleSpec.unit), summary.spec.size)
            Text(
                nozzleRangeText(summary, form.system),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        TextButton(onClick = onOpen) { Text("Change", fontWeight = FontWeight.Bold) }
    }
}

/** The title with the size's colour dot drawn in the line. Screen readers hear the colour's name instead. */
@Composable
private fun SetupTitle(title: String, size: NozzleSize?) {
    val text = buildAnnotatedString {
        append(title.substringBefore(DOT_MARK))
        if (size != null) {
            appendInlineContent(DOT_MARK, size.colour)
            append(title.substringAfter(DOT_MARK))
        }
    }
    val space = Placeholder(16.sp, 16.sp, PlaceholderVerticalAlign.TextCenter)
    val dot = size?.let { mapOf(DOT_MARK to InlineTextContent(space) { _ -> SizeDot(it) }) }.orEmpty()
    Text(text, fontWeight = FontWeight.Bold, inlineContent = dot)
}

@Composable
private fun NozzleSetupFields(form: JobForm, actions: NozzleActions, onDone: () -> Unit) {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionTitle("Your nozzles")
        NozzleCountRow(form.nozzleCount, actions.onCountChange)
        NozzleSpecFields(form.nozzleSpec, actions, Modifier.tutorialTarget(TutorialTarget.NOZZLE_SPEC))
        MainButton("Done", onDone, Modifier.fillMaxWidth())
    }
}
