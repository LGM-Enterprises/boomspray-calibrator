package io.github.lgm_enterprises.boomspray.ui.tutorial

import io.github.lgm_enterprises.boomspray.data.JobRepository
import io.github.lgm_enterprises.boomspray.data.TutorialPrefs
import io.github.lgm_enterprises.boomspray.domain.model.Job
import io.github.lgm_enterprises.boomspray.ui.blankJob

/**
 * Creates and removes the tutorial's temporary example job.
 * Its id is saved, so a job left behind by a tour that was closed halfway is removed next launch.
 * Callers run these one at a time with the app's other saves (they share its save lock).
 */
class DemoJobs(private val repo: JobRepository, private val prefs: TutorialPrefs) {

    val active: Boolean get() = prefs.demoJobId != null

    fun isDemo(jobId: Long?): Boolean = jobId != null && jobId == prefs.demoJobId

    /** Deletes an example job left from an unfinished tour. */
    suspend fun clearLeftover() {
        prefs.demoJobId?.let { repo.delete(it) }
        prefs.demoJobId = null
        prefs.returnJobId = null
    }

    /** Saves a new example job and remembers [openJobId] to return to. */
    suspend fun begin(openJobId: Long?): Job {
        val job = blankJob(NAME)
        val id = repo.save(job)
        prefs.demoJobId = id
        prefs.returnJobId = openJobId
        return job.copy(id = id)
    }

    /** Deletes the example job. Returns the id of the job that was open before the tour. */
    suspend fun end(): Long? {
        prefs.demoJobId?.let { repo.delete(it) }
        val back = prefs.returnJobId
        prefs.demoJobId = null
        prefs.returnJobId = null
        return back
    }

    companion object {
        const val NAME = "Example job"
    }
}
