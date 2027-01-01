package io.github.lgm_enterprises.boomspray.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

private val PAPER = Color(0xFFF7F5EE)
private val INK = Color(0xFF111111)
private val NIGHT = Color(0xFF121412)
private val NIGHT_INK = Color(0xFFECEEE8)

/** Dark text on the light buttons of dark mode. */
private val ON_LIGHT = Color(0xFF10140F)

/** How far a chosen option is from dim towards light in dark mode. Dim alone is too close to a dialog's colour. */
private const val CHOSEN_LIFT = 0.2f

fun Palette.scheme(dark: Boolean): ColorScheme = if (dark) darkScheme(this) else lightScheme(this)

/** Dark text and strong colours on paper, for use in sunlight. */
private fun lightScheme(p: Palette): ColorScheme = lightColorScheme(
    primary = p.deep,
    onPrimary = Color.White,
    primaryContainer = p.pale,
    onPrimaryContainer = p.deep,
    inversePrimary = p.light,
    secondary = p.deep,
    onSecondary = Color.White,
    secondaryContainer = p.pale,
    onSecondaryContainer = p.deep,
    tertiary = p.deep,
    onTertiary = Color.White,
    tertiaryContainer = p.pale,
    onTertiaryContainer = p.deep,
    error = Color(0xFFB3261E),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = PAPER,
    onBackground = INK,
    surface = PAPER,
    onSurface = INK,
    surfaceVariant = Color(0xFFE3E1D9),
    onSurfaceVariant = Color(0xFF4A4A46),
    surfaceTint = p.deep,
    inverseSurface = Color(0xFF2E2F2C),
    inverseOnSurface = Color(0xFFF2F1EA),
    outline = Color(0xFF74746D),
    outlineVariant = Color(0xFFC9C7BE),
    surfaceBright = PAPER,
    surfaceDim = Color(0xFFD9D7CF),
    surfaceContainer = Color(0xFFEEECE4),
    surfaceContainerHigh = Color(0xFFE9E7DF),
    surfaceContainerHighest = Color(0xFFE3E1D9),
    surfaceContainerLow = Color(0xFFF3F1EA),
    surfaceContainerLowest = Color.White,
)

private fun darkScheme(p: Palette): ColorScheme {
    val chosen = lerp(p.dim, p.light, CHOSEN_LIFT)
    return darkColorScheme(
        primary = p.light,
        onPrimary = ON_LIGHT,
        primaryContainer = chosen,
        onPrimaryContainer = NIGHT_INK,
        inversePrimary = p.deep,
        secondary = p.light,
        onSecondary = ON_LIGHT,
        secondaryContainer = chosen,
        onSecondaryContainer = NIGHT_INK,
        tertiary = p.light,
        onTertiary = ON_LIGHT,
        tertiaryContainer = chosen,
        onTertiaryContainer = NIGHT_INK,
        error = Color(0xFFFF9A92),
        onError = Color(0xFF690005),
        errorContainer = Color(0xFF5C1A17),
        onErrorContainer = Color(0xFFFFDAD6),
        background = NIGHT,
        onBackground = NIGHT_INK,
        surface = NIGHT,
        onSurface = NIGHT_INK,
        surfaceVariant = Color(0xFF3A3F3A),
        onSurfaceVariant = Color(0xFFBDC2BA),
        surfaceTint = p.light,
        inverseSurface = NIGHT_INK,
        inverseOnSurface = Color(0xFF2E312E),
        outline = Color(0xFF8B918A),
        outlineVariant = Color(0xFF454B45),
        surfaceBright = Color(0xFF373B37),
        surfaceDim = NIGHT,
        surfaceContainer = Color(0xFF1D201D),
        surfaceContainerHigh = Color(0xFF272B27),
        surfaceContainerHighest = Color(0xFF323632),
        surfaceContainerLow = Color(0xFF191C19),
        surfaceContainerLowest = Color(0xFF0D0F0D),
    )
}
