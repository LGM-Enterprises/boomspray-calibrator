package io.github.lgm_enterprises.boomspray.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.github.lgm_enterprises.boomspray.data.AppearancePrefs
import io.github.lgm_enterprises.boomspray.domain.model.Appearance
import io.github.lgm_enterprises.boomspray.domain.model.ThemeMode

/** The chosen mode and colours. A change shows straight away and is saved. */
@Stable
class AppearanceState(private val prefs: AppearancePrefs) {
    var current by mutableStateOf(prefs.appearance)
        private set

    fun choose(appearance: Appearance) {
        current = appearance
        prefs.appearance = appearance
    }
}

@Composable
fun Appearance.isDark(): Boolean = when (mode) {
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
}
