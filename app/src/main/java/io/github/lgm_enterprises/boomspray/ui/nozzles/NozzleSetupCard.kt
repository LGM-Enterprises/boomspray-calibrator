package io.github.lgm_enterprises.boomspray.ui.nozzles

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSize
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSummary
import io.github.lgm_enterprises.boomspray.ui.JobForm
import io.github.lgm_enterprises.boomspray.ui.common.MainButton
import io.github.lgm_enterprises.boomspray.ui.common.TitledCard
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
    TitledCard("Your nozzles") {
        SetupFold(
            open = state.setupOpen,
            details = { NozzleSetupFields(form, actions) { setOpen(false) } },
            summary = { NozzleSetupLine(form, summary) { setOpen(true) } },
        )
    }
}

/** The whole summary opens the nozzle details when tapped. */
@Composable
private fun NozzleSetupLine(form: JobForm, summary: NozzleSummary, onOpen: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClickLabel = "change your nozzles", role = Role.Button, onClick = onOpen)
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        SetupTitle(nozzleSetupTitle(form.nozzleCount, summary.spec, form.nozzleSpec.unit), summary.spec.size)
        nozzleRatedText(summary, form.system)?.let { SetupDetail(it) }
        SetupDetail(nozzleRangeText(summary, form.system))
    }
}

@Composable
private fun SetupDetail(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
    )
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
    Text(text, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, inlineContent = dot)
}

@Composable
private fun NozzleSetupFields(form: JobForm, actions: NozzleActions, onDone: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        NozzleCountRow(form.nozzleCount, actions.onCountChange)
        NozzleSpecFields(form.nozzleSpec, actions, Modifier.tutorialTarget(TutorialTarget.NOZZLE_SPEC))
        MainButton("Done", onDone, Modifier.fillMaxWidth())
    }
}
