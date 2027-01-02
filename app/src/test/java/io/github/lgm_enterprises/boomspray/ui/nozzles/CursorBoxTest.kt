package io.github.lgm_enterprises.boomspray.ui.nozzles

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CursorBoxTest {

    @Test
    fun movingToTheNextBoxWorksInEitherOrder() {
        assertEquals(1, cursorBox(cursorBox(0, 0, gained = false), 1, gained = true))
        assertEquals(1, cursorBox(cursorBox(0, 1, gained = true), 0, gained = false))
    }

    @Test
    fun leavingTheOnlyBoxClearsIt() = assertNull(cursorBox(0, 0, gained = false))
}
