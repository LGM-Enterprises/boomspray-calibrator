package io.github.lgm_enterprises.boomspray.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import io.github.lgm_enterprises.boomspray.domain.model.ThemeColour
import io.github.lgm_enterprises.boomspray.domain.model.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SchemesTest {

    /** WCAG contrast, where 4.5 is the least for normal text. */
    private fun contrast(a: Color, b: Color): Float {
        val (dark, light) = listOf(a.luminance(), b.luminance()).sorted()
        return (light + 0.05f) / (dark + 0.05f)
    }

    @Test
    fun textIsReadableInEverySchemeAndMode() {
        for (colour in ThemeColour.entries) for (dark in listOf(false, true)) {
            val s = colour.palette.scheme(dark)
            val pairs = mapOf(
                "button" to (s.onPrimary to s.primary),
                "link on card" to (s.primary to if (dark) s.surfaceContainer else s.surfaceContainerLowest),
                "link in dialog" to (s.primary to s.surfaceContainerHigh),
                "chosen option" to (s.onSecondaryContainer to s.secondaryContainer),
                "chosen count" to (s.onPrimaryContainer to s.primaryContainer),
                "text" to (s.onSurface to s.surface),
                "note in dialog" to (s.onSurfaceVariant to s.surfaceContainerHigh),
                "error" to (s.error to s.surfaceContainerHigh),
                "countdown" to (Color.White to colour.palette.deep),
            )
            pairs.forEach { (name, c) -> assertTrue("$colour dark=$dark $name", contrast(c.first, c.second) >= 4.5f) }
        }
    }

    @Test
    fun unknownSavedChoicesFallBackToTheDefaults() {
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromName(null))
        assertEquals(ThemeColour.PADDOCK_GREEN, ThemeColour.fromName("TARTAN"))
        assertEquals(ThemeColour.SADDLE, ThemeColour.fromName("SADDLE"))
    }
}
