package io.github.lgm_enterprises.boomspray.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import io.github.lgm_enterprises.boomspray.ui.progress.Step
import io.github.lgm_enterprises.boomspray.ui.progress.StepMark
import io.github.lgm_enterprises.boomspray.ui.progress.StepState
import io.github.lgm_enterprises.boomspray.ui.theme.DoneGreen
import kotlin.math.roundToInt

private val TAB_HEIGHT = 64.dp
private val UNDERLINE_WIDTH = 32.dp

private fun title(step: Step): String = when (step) {
    Step.NOZZLES -> "Nozzles"
    Step.SETUP -> "Setup"
    Step.RESULTS -> "Results"
}

/**
 * Step names with a fixed slot each (Nozzles left, Setup centre, Results right).
 * Tapping a name opens its step, as does swiping the pages.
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
            Step.entries.forEach { step ->
                val state = steps.firstOrNull { it.step == step }
                StepLabel(state, step.ordinal == selected, onSelect, Modifier.weight(1f))
            }
        }
        Underline(position)
        HorizontalDivider()
    }
}

@Composable
private fun StepLabel(state: StepState?, selected: Boolean, onSelect: (Step) -> Unit, modifier: Modifier) {
    val tap = state?.let { Modifier.selectable(selected, role = Role.Tab) { onSelect(it.step) } } ?: Modifier
    Column(
        modifier = modifier.then(tap).heightIn(min = TAB_HEIGHT),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        if (state == null) return@Column
        val colors = MaterialTheme.colorScheme
        Text(
            title(state.step),
            style = MaterialTheme.typography.titleSmall,
            color = if (selected) colors.primary else colors.onSurfaceVariant,
        )
        Spacer(Modifier.height(4.dp))
        StepIndicator(state.mark)
    }
}

/** Short bar under the current step; reads [position] at layout time so swiping doesn't recompose. */
@Composable
private fun Underline(position: () -> Float) {
    val color = MaterialTheme.colorScheme.primary
    BoxWithConstraints(Modifier.fillMaxWidth().height(3.dp)) {
        val slot = constraints.maxWidth / Step.entries.size
        val bar = UNDERLINE_WIDTH
        Box(
            Modifier
                .offset { IntOffset((slot * position() + (slot - bar.roundToPx()) / 2f).roundToInt(), 0) }
                .width(bar)
                .height(3.dp)
                .background(color, RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp)),
        )
    }
}

/** Fixed-size slot so every step name sits at the same height, with or without an indicator. */
@Composable
private fun StepIndicator(mark: StepMark) {
    Box(Modifier.size(18.dp), contentAlignment = Alignment.Center) {
        when (mark) {
            StepMark.DONE -> DoneTick()
            StepMark.WARNING -> Icon(
                Icons.Filled.Warning,
                contentDescription = "Needs attention",
                modifier = Modifier.size(18.dp),
                tint = MaterialTheme.colorScheme.error,
            )
            StepMark.NONE -> Unit
        }
    }
}

/** White tick on a green circle. */
@Composable
private fun DoneTick() {
    Box(
        modifier = Modifier
            .size(18.dp)
            .background(DoneGreen, CircleShape)
            .semantics { contentDescription = "Complete" },
        contentAlignment = Alignment.Center,
    ) {
        Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.White)
    }
}
