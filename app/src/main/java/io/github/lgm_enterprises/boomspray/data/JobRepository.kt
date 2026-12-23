package io.github.lgm_enterprises.boomspray.data

import io.github.lgm_enterprises.boomspray.domain.model.Job
import io.github.lgm_enterprises.boomspray.domain.model.JobSummary
import kotlinx.coroutines.flow.Flow

/** Storage for saved calibration jobs. */
interface JobRepository {
    /** All jobs, most recently changed first. */
    fun observeJobs(): Flow<List<JobSummary>>

    suspend fun load(id: Long): Job?

    /** The most recently changed job, or null if none exist. */
    suspend fun latest(): Job?

    /** Inserts (id 0) or updates the job. Returns its id. */
    suspend fun save(job: Job): Long

    suspend fun delete(id: Long)
}
