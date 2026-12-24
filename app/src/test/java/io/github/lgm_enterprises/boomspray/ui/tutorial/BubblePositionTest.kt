package io.github.lgm_enterprises.boomspray.ui.tutorial

import androidx.compose.ui.geometry.Rect
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BubblePositionTest {

    private val space = BubbleSpace(screenHeight = 2000, margin = 40, gap = 10, bottomInset = 60)
    private val target = Rect(0f, 300f, 1000f, 400f)

    @Test
    fun belowTargetStartsUnderIt() {
        assertEquals(410, bubbleTop(BubblePlacement.BELOW_TARGET, target, 300, space))
    }

    @Test
    fun aboveTargetEndsOverIt() {
        assertEquals(300 - 10 - 200, bubbleTop(BubblePlacement.ABOVE_TARGET, target, 200, space))
    }

    @Test
    fun bottomClearsTheNavigationBar() {
        assertEquals(2000 - 60 - 40 - 300, bubbleTop(BubblePlacement.BOTTOM, null, 300, space))
    }

    @Test
    fun missingTargetFallsBackToCentreAndStaysOnScreen() {
        assertEquals(850, bubbleTop(BubblePlacement.BELOW_TARGET, null, 300, space))
        val high = Rect(0f, 0f, 1000f, 20f)
        assertTrue(bubbleTop(BubblePlacement.ABOVE_TARGET, high, 300, space) >= space.margin)
    }

    @Test
    fun tailPointsAtTargetCentre() {
        val tail = bubbleTail(BubblePlacement.BELOW_TARGET, target, bubbleLeft = 40)
        assertEquals(true, tail?.up)
        assertEquals(460f, tail?.x)
        assertNull(bubbleTail(BubblePlacement.CENTER, target, 40))
    }
}
