package io.github.lgm_enterprises.boomspray.domain

import io.github.lgm_enterprises.boomspray.domain.model.CalcResult
import io.github.lgm_enterprises.boomspray.domain.model.Job

/** Turns a job's inputs into results. Pure: no I/O, no Android code. */
interface Calculator {
    fun calculate(job: Job): CalcResult
}
