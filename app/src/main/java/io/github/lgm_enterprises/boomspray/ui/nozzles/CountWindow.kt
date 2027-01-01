package io.github.lgm_enterprises.boomspray.ui.nozzles

import io.github.lgm_enterprises.boomspray.domain.model.Job

/** The nozzle counts on show in a row of buttons, starting at [first]. Always [SIZE] numbers the app can use. */
data class CountWindow(val first: Int) {
    val numbers: IntRange get() = first until first + SIZE

    val canGoDown: Boolean get() = first > Job.MIN_NOZZLES
    val canGoUp: Boolean get() = first < LAST_FIRST

    fun down(): CountWindow = startingAt(first - SIZE)

    fun up(): CountWindow = startingAt(first + SIZE)

    companion object {
        const val SIZE = 3
        private const val LAST_FIRST = Job.MAX_NOZZLES - SIZE + 1

        /** With [count] in the middle, unless it is the lowest or highest allowed. */
        fun around(count: Int): CountWindow = startingAt(count - SIZE / 2)

        private fun startingAt(first: Int) = CountWindow(first.coerceIn(Job.MIN_NOZZLES, LAST_FIRST))
    }
}
