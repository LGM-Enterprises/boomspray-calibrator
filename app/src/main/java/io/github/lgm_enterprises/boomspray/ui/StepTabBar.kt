package io.github.lgm_enterprises.boomspray.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import io.github.lgm_enterprises.boomspray.ui.common.isLargeText
import io.github.lgm_enterprises.boomspray.ui.progress.Step
import io.github.lgm_enterprises.boomspray.ui.progress.StepMark
import io.github.lgm_enterprises.boomspray.ui.progress.StepState
import io.github.lgm_enterprises.boomspray.ui.progress.stepTitle
import kotlin.math.roundToInt

private val TAB_HEIGHT = 52.dp
private val UNDERLINE_HEIGHT = 4.dp

/**
 * Step names with a fixed slot each (Nozzles left, Setup centre, Results right).
 * Tapping a name reports it to [onSelect], locked steps included. Swiping the pages also changes step.
 * [position] is the pager position (page plus swipe fraction); the underline follows it live.
 */
@Composable
fun StepTabBar(
    steps: List<StepState>,
    position: () -> Float,
    onSelect: (Step) -> Unit,
    modifier: Modifier = Modifier,
) {
    val selected = position().roundToInt()
    Column(modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().selectableGroup()) {
            steps.forEach { state ->
                StepLabel(state, state.step.ordinal == selected, { onSelect(state.step) }, Modifier.weight(1f))
            }
        }
        Underline(position)
        HorizontalDivider()
    }
}

@Composable
private fun StepLabel(state: StepState, selected: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val scheme = MaterialTheme.colorScheme
    val tab = modifier
        .selectable(selected, role = Role.Tab, onClick = onClick)
        .semantics { spoken(state.mark)?.let { stateDescription = it } }
        .heightIn(min = TAB_HEIGHT)
    val name = @Composable {
        Text(
            stepTitle(state.step),
            color = if (selected) scheme.primary else scheme.onSurfaceVariant,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
        )
    }
    if (isLargeText()) {
        Column(tab, Arrangement.Center, Alignment.CenterHorizontally) {
            name()
            StepIndicator(state.mark)
        }
    } else {
        Row(tab, Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally), Alignment.CenterVertically) {
            StepIndicator(state.mark)
            name()
        }
    }
}

private fun spoken(mark: StepMark): String? = when (mark) {
    StepMark.DONE -> "Complete"
    StepMark.WARNING -> "Needs attention"
    StepMark.LOCKED -> "Locked"
    StepMark.NONE -> null
}

/** Bar under the current step; reads [position] at layout time so swiping doesn't recompose. */
@Composable
private fun Underline(position: () -> Float) {
    val color = MaterialTheme.colorScheme.primary
    BoxWithConstraints(Modifier.fillMaxWidth().height(UNDERLINE_HEIGHT)) {
        val slot = constraints.maxWidth / Step.entries.size
        Box(
            Modifier
                .offset { IntOffset((slot * position()).roundToInt(), 0) }
                .width(maxWidth / Step.entries.size)
                .height(UNDERLINE_HEIGHT)
                .background(color),
        )
    }
}

/** Read aloud as the tab's state, so the icons themselves need no description. */
@Composable
private fun StepIndicator(mark: StepMark) {
    val scheme = MaterialTheme.colorScheme
    val size = Modifier.size(20.dp)
    when (mark) {
        StepMark.DONE -> Icon(Icons.Filled.Check, null, size, tint = scheme.primary)
        StepMark.WARNING -> Icon(Icons.Filled.Warning, null, size, tint = scheme.error)
        StepMark.LOCKED -> Icon(Icons.Filled.Lock, null, size, tint = scheme.onSurfaceVariant)
        StepMark.NONE -> Unit
    }
}
