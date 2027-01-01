package io.github.lgm_enterprises.boomspray.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

/** Follows the phone's light/dark setting. Always the app's own greens, chosen to be readable in sunlight. */
@Composable
fun BoomsprayTheme(
    dark: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(colorScheme = if (dark) DarkColors else LightColors, content = content)
}
