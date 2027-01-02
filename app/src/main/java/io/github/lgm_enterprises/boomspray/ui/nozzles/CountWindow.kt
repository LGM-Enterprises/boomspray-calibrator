package io.github.lgm_enterprises.boomspray.ui.nozzles

import io.github.lgm_enterprises.boomspray.domain.model.Job

/**
 * The nozzle counts on show in a row of buttons. The last one is a multiple of [SIZE], such as 19, 20, 21,
 * except for the final set, which ends at the highest count allowed.
 */
data class CountWindow(private val set: Int) {
    val numbers: IntRange
        get() {
            val last = ((set + 1) * SIZE).coerceAtMost(Job.MAX_NOZZLES)
            return last - SIZE + 1..last
        }

    val canGoDown: Boolean get() = set > 0
    val canGoUp: Boolean get() = set < LAST_SET

    fun down(): CountWindow = CountWindow((set - 1).coerceAtLeast(0))

    fun up(): CountWindow = CountWindow((set + 1).coerceAtMost(LAST_SET))

    companion object {
        const val SIZE = 3
        private const val LAST_SET = (Job.MAX_NOZZLES - 1) / SIZE

        /** The set that holds [count]. */
        fun holding(count: Int): CountWindow = CountWindow((count - 1) / SIZE)
    }
}
