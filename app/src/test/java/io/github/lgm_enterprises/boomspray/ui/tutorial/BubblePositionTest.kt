package io.github.lgm_enterprises.boomspray.ui.tutorial

import androidx.compose.ui.geometry.Rect
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BubblePositionTest {

    private val space = BubbleSpace(screenHeight = 2000, margin = 40, barRoom = 300, bottomInset = 60)
    private val bubble = Rect(40f, 1200f, 1040f, 1640f)

    @Test
    fun bottomEdgeStaysPutWhateverTheHeight() {
        listOf(200, 440, 900).forEach { assertEquals(1640, bubbleTop(it, space) + it) }
        assertEquals(40, bubbleTop(1900, space))
    }

    @Test
    fun arrowGoesUpOrDownToTheNearestEdgeOfTheTarget() {
        val above = Rect(0f, 300f, 1000f, 400f)
        assertEquals(PointerArrow(500f, 1200f, 400f), pointerArrow(above, bubble, 60f))
        val below = Rect(0f, 1720f, 1080f, 1940f)
        assertEquals(PointerArrow(540f, 1640f, 1720f), pointerArrow(below, bubble, 60f))
    }

    @Test
    fun arrowEndsInsideATargetThatTheBubblePartlyCovers() {
        val tall = Rect(0f, 300f, 1000f, 1500f)
        assertEquals(PointerArrow(500f, 1200f, 1140f), pointerArrow(tall, bubble, 60f))
    }

    @Test
    fun arrowStaysOnTheBubbleAndNeedsATarget() {
        assertEquals(980f, pointerArrow(Rect(1000f, 100f, 1080f, 200f), bubble, 60f)?.x)
        assertNull(pointerArrow(null, bubble, 60f))
        assertNull(pointerArrow(Rect.Zero, bubble, 60f))
    }
}
