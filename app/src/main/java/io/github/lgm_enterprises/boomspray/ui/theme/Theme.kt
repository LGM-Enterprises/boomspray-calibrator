package io.github.lgm_enterprises.boomspray.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf

/** For the appearance settings in Options. */
val LocalAppearance = staticCompositionLocalOf<AppearanceState> { error("Use inside BoomsprayTheme") }

/** Whether the app is dark now, which can differ from the phone. */
val LocalDark = staticCompositionLocalOf { false }

/** The mode and colours chosen in Options. All are readable in sunlight. */
@Composable
fun BoomsprayTheme(state: AppearanceState, content: @Composable () -> Unit) {
    val dark = state.current.isDark()
    val palette = state.current.colour.palette
    CompositionLocalProvider(LocalAppearance provides state, LocalDark provides dark) {
        MaterialTheme(colorScheme = remember(palette, dark) { palette.scheme(dark) }, content = content)
    }
}
