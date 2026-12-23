package io.github.lgm_enterprises.boomspray.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.lgm_enterprises.boomspray.ui.progress.Step
import io.github.lgm_enterprises.boomspray.ui.progress.StepMark
import io.github.lgm_enterprises.boomspray.ui.progress.StepState
import io.github.lgm_enterprises.boomspray.ui.theme.DoneGreen

private val TAB_HEIGHT = 64.dp

private fun title(step: Step): String = when (step) {
    Step.NOZZLES -> "Nozzles"
    Step.SETUP -> "Setup"
    Step.RESULTS -> "Results"
}

/**
 * Tab row with a fixed slot per step, so each name stays in its final place
 * (Nozzles left, Setup centre, Results right). Hidden steps leave their slot empty.
 */
@Composable
fun StepTabBar(steps: List<StepState>, selected: Step, onSelect: (Step) -> Unit) {
    PrimaryTabRow(selectedTabIndex = selected.ordinal) {
        Step.entries.forEach { step ->
            val state = steps.firstOrNull { it.step == step }
            if (state == null) {
                Box(Modifier.fillMaxWidth().heightIn(min = TAB_HEIGHT))
            } else {
                StepTab(state, step == selected) { onSelect(step) }
            }
        }
    }
}

@Composable
private fun StepTab(state: StepState, selected: Boolean, onClick: () -> Unit) {
    Tab(
        selected = selected,
        onClick = onClick,
        modifier = Modifier.heightIn(min = TAB_HEIGHT),
        selectedContentColor = MaterialTheme.colorScheme.primary,
        unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
    ) {
        Text(title(state.step), style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(4.dp))
        StepIndicator(state.mark)
    }
}

/** Fixed-size slot so every tab name sits at the same height, with or without an indicator. */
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
