package io.github.lgm_enterprises.boomspray.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import io.github.lgm_enterprises.boomspray.domain.model.NozzleStatus

/** Full-screen countdown: the scheme's deep colour in light and dark mode, for the best contrast outdoors. */
@Composable
fun countdownColor(): Color = LocalAppearance.current.current.colour.palette.deep

/** The part of the countdown's bar still to go, over [countdownColor]. */
val CountdownTrack = Color.White.copy(alpha = 0.3f)

/** Cards stand out from the page by being white, or a step lighter in dark mode. */
@Composable
fun cardColor(): Color {
    val scheme = MaterialTheme.colorScheme
    return if (LocalDark.current) scheme.surfaceContainer else scheme.surfaceContainerLowest
}

/** Background and text colours for a nozzle's status. */
@Composable
fun statusColors(status: NozzleStatus): Pair<Color, Color> {
    val dark = LocalDark.current
    return when (status) {
        NozzleStatus.OK -> if (dark) Color(0xFF1B5E20) to Color.White else Color(0xFFC8E6C9) to Color.Black
        NozzleStatus.HIGH -> if (dark) Color(0xFF7A5A00) to Color.White else Color(0xFFFFE082) to Color.Black
        NozzleStatus.LOW -> if (dark) Color(0xFF8C1D18) to Color.White else Color(0xFFFFCDD2) to Color.Black
        NozzleStatus.BLANK ->
            MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }
}
