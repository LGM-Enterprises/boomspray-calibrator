package io.github.lgm_enterprises.boomspray.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import io.github.lgm_enterprises.boomspray.domain.model.NozzleStatus

/** Full-screen countdown: the same dark green in light and dark mode, for the best contrast outdoors. */
val CountdownGreen = Color(0xFF245024)
val CountdownTrack = Color(0xFF5C805B)

/** Cards stand out from the page by being white, or a step lighter in dark mode. */
@Composable
fun cardColor(): Color {
    val scheme = MaterialTheme.colorScheme
    return if (isSystemInDarkTheme()) scheme.surfaceContainer else scheme.surfaceContainerLowest
}

/** Link blue, for text that can be tapped but doesn't look like a button. The theme's dark green looks like plain text. */
@Composable
fun tapColor(): Color = if (isSystemInDarkTheme()) Color(0xFFA8C7FA) else Color(0xFF0B57D0)

/** Background and text colours for a nozzle's status. */
@Composable
fun statusColors(status: NozzleStatus): Pair<Color, Color> {
    val dark = isSystemInDarkTheme()
    return when (status) {
        NozzleStatus.OK -> if (dark) Color(0xFF1B5E20) to Color.White else Color(0xFFC8E6C9) to Color.Black
        NozzleStatus.HIGH -> if (dark) Color(0xFF7A5A00) to Color.White else Color(0xFFFFE082) to Color.Black
        NozzleStatus.LOW -> if (dark) Color(0xFF8C1D18) to Color.White else Color(0xFFFFCDD2) to Color.Black
        NozzleStatus.BLANK ->
            MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }
}
