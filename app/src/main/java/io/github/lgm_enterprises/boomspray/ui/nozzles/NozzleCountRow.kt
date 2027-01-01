package io.github.lgm_enterprises.boomspray.ui.nozzles

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import io.github.lgm_enterprises.boomspray.R
import io.github.lgm_enterprises.boomspray.domain.model.Job
import io.github.lgm_enterprises.boomspray.ui.common.NumberField
import io.github.lgm_enterprises.boomspray.ui.tutorial.TutorialTarget
import io.github.lgm_enterprises.boomspray.ui.tutorial.tutorialTarget

/**
 * Number of nozzles, typed or changed with - and +. A number the app can't use shows an error and is not applied.
 * The text is not saved across screens: a restored copy could differ from the job's real [count].
 */
@Composable
fun NozzleCountRow(count: Int, onCountChange: (Int) -> Unit) {
    var text by remember(count) { mutableStateOf(count.toString()) }
    Row(
        modifier = Modifier.tutorialTarget(TutorialTarget.NOZZLE_COUNT),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        NumberField(
            value = text,
            onValueChange = { new ->
                text = new
                usableNozzleCount(new)?.let(onCountChange)
            },
            label = "Nozzle count",
            modifier = Modifier.weight(1f),
            error = if (usableNozzleCount(text) == null) COUNT_ERROR else null,
            allowDecimal = false,
        )
        FilledTonalIconButton(onClick = { onCountChange(count - 1) }) {
            Icon(painterResource(R.drawable.ic_remove), "Remove a nozzle")
        }
        FilledTonalIconButton(onClick = { onCountChange(count + 1) }) { Icon(Icons.Filled.Add, "Add a nozzle") }
    }
}

private const val COUNT_ERROR = "Enter ${Job.MIN_NOZZLES} to ${Job.MAX_NOZZLES}"

/** The typed nozzle count, or null if it is blank or outside what the app allows. */
fun usableNozzleCount(text: String): Int? = text.toIntOrNull()?.takeIf { it in Job.MIN_NOZZLES..Job.MAX_NOZZLES }
