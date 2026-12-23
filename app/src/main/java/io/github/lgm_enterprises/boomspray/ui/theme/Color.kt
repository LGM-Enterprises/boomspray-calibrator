package io.github.lgm_enterprises.boomspray.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import io.github.lgm_enterprises.boomspray.domain.model.NozzleStatus

val LightColors = lightColorScheme(
    primary = Color(0xFF2E7D32),
    secondary = Color(0xFF558B2F),
)

val DarkColors = darkColorScheme(
    primary = Color(0xFF81C784),
    secondary = Color(0xFFAED581),
)

/** Fill behind the white tick on a completed step tab. */
val DoneGreen = Color(0xFF2E7D32)

/** Background and text colours for a nozzle's +/-10% status. */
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
