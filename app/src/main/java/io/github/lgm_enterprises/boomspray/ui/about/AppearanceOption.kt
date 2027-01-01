package io.github.lgm_enterprises.boomspray.ui.about

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.lgm_enterprises.boomspray.domain.model.ThemeColour
import io.github.lgm_enterprises.boomspray.domain.model.ThemeMode
import io.github.lgm_enterprises.boomspray.ui.theme.LocalAppearance
import io.github.lgm_enterprises.boomspray.ui.theme.palette

/** Light, dark or the phone's own setting, and the colour scheme. */
@Composable
fun AppearanceOption() {
    val state = LocalAppearance.current
    val chosen = state.current
    Text("Mode", style = MaterialTheme.typography.bodyMedium)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ThemeMode.entries.forEach { mode ->
            FilterChip(
                selected = mode == chosen.mode,
                onClick = { state.choose(chosen.copy(mode = mode)) },
                label = { Text(mode.label) },
            )
        }
    }
    Text("Colour", style = MaterialTheme.typography.bodyMedium)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ThemeColour.entries.forEach { colour ->
            FilterChip(
                selected = colour == chosen.colour,
                onClick = { state.choose(chosen.copy(colour = colour)) },
                label = { Text(colour.label) },
                leadingIcon = { Swatch(colour) },
            )
        }
    }
}

@Composable
private fun Swatch(colour: ThemeColour) {
    Box(
        Modifier
            .size(18.dp)
            .background(colour.palette.deep, CircleShape)
            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
    )
}
