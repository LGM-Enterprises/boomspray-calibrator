package io.github.lgm_enterprises.boomspray

import org.junit.Assert.assertEquals
import org.junit.Test

class OpeningScreenTest {
    @Test
    fun waitsForTheRestOfTheAnimation() {
        assertEquals(400L, animationMillisLeft(startedAt = 1_000, duration = 600, now = 1_200))
    }

    @Test
    fun doesNotWaitOnceTheAnimationIsOver() {
        assertEquals(0L, animationMillisLeft(startedAt = 1_000, duration = 600, now = 5_000))
    }

    @Test
    fun doesNotWaitWhenThereIsNoAnimation() {
        assertEquals(0L, animationMillisLeft(startedAt = 0, duration = 0, now = 5_000))
    }

    @Test
    fun neverWaitsLongerThanTheAnimation() {
        assertEquals(600L, animationMillisLeft(startedAt = 9_000, duration = 600, now = 1_000))
    }
}
