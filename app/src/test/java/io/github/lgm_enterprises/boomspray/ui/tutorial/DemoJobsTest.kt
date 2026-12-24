package io.github.lgm_enterprises.boomspray.ui.tutorial

import io.github.lgm_enterprises.boomspray.data.JobRepository
import io.github.lgm_enterprises.boomspray.data.TutorialPrefs
import io.github.lgm_enterprises.boomspray.domain.model.Job
import io.github.lgm_enterprises.boomspray.domain.model.JobSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DemoJobsTest {

    private class MemoryRepo : JobRepository {
        val jobs = mutableMapOf<Long, Job>()
        private var nextId = 1L

        override fun observeJobs(): Flow<List<JobSummary>> = flowOf(emptyList())
        override suspend fun load(id: Long): Job? = jobs[id]
        override suspend fun latest(): Job? = jobs.values.lastOrNull()
        override suspend fun save(job: Job): Long {
            val id = if (job.id == 0L) nextId++ else job.id
            jobs[id] = job.copy(id = id)
            return id
        }
        override suspend fun delete(id: Long) { jobs.remove(id) }
    }

    private class MemoryPrefs : TutorialPrefs {
        override var seen = false
        override var demoJobId: Long? = null
        override var returnJobId: Long? = null
    }

    private val repo = MemoryRepo()
    private val prefs = MemoryPrefs()
    private val demo = DemoJobs(repo, prefs)

    @Test
    fun beginSavesExampleJobAndRemembersWhereToReturn() = runBlocking {
        val job = demo.begin(openJobId = 7)
        assertEquals(DemoJobs.NAME, repo.jobs[job.id]?.name)
        assertTrue(demo.isDemo(job.id))
        assertEquals(7L, prefs.returnJobId)
    }

    @Test
    fun endDeletesExampleJobAndReturnsPreviousJob() = runBlocking {
        val job = demo.begin(openJobId = 7)
        assertEquals(7L, demo.end())
        assertFalse(repo.jobs.containsKey(job.id))
        assertFalse(demo.active)
    }

    @Test
    fun leftoverFromUnfinishedTourIsRemoved() = runBlocking {
        val job = demo.begin(openJobId = null)
        DemoJobs(repo, prefs).clearLeftover()
        assertFalse(repo.jobs.containsKey(job.id))
        assertNull(prefs.demoJobId)
    }
}
