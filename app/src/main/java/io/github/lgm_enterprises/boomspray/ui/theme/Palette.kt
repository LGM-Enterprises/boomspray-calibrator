package io.github.lgm_enterprises.boomspray.ui.theme

import androidx.compose.ui.graphics.Color
import io.github.lgm_enterprises.boomspray.domain.model.ThemeColour

/**
 * What a colour scheme changes. Everything else is the same in all of them, so red always means a problem.
 * The values are from the web app in github.com/LGM-Enterprises/Sultana-working-title- (web/src/styles.css).
 * [deep] is for buttons in light mode and the countdown, and [light] for buttons in dark mode.
 * [pale] and [dim] are behind chosen options in light and dark mode.
 */
data class Palette(val deep: Color, val pale: Color, val light: Color, val dim: Color)

val ThemeColour.palette: Palette
    get() = when (this) {
        ThemeColour.PADDOCK_GREEN ->
            Palette(Color(0xFF1B4D2B), Color(0xFFC9D96B), Color(0xFF8FC79F), Color(0xFF2A3D2F))
        ThemeColour.CREEK_BLUE ->
            Palette(Color(0xFF1D3F6E), Color(0xFFB5D0EF), Color(0xFF9CC2F0), Color(0xFF26354A))
        ThemeColour.EUCALYPTUS ->
            Palette(Color(0xFF1F5450), Color(0xFFA8D8CC), Color(0xFF8FD0C3), Color(0xFF253F3C))
        ThemeColour.SADDLE ->
            Palette(Color(0xFF5A3A22), Color(0xFFE3C590), Color(0xFFE0B98A), Color(0xFF45372B))
        ThemeColour.JACARANDA ->
            Palette(Color(0xFF4A2D6B), Color(0xFFCFBBE8), Color(0xFFC4A8EA), Color(0xFF382D47))
        ThemeColour.GRAPHITE ->
            Palette(Color(0xFF2B2F33), Color(0xFFCFD4D9), Color(0xFFC4CAD0), Color(0xFF33373B))
    }
