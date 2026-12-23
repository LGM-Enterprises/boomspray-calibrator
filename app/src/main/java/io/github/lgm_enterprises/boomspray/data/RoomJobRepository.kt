package io.github.lgm_enterprises.boomspray.data

import io.github.lgm_enterprises.boomspray.data.db.JobDao
import io.github.lgm_enterprises.boomspray.domain.model.Job
import io.github.lgm_enterprises.boomspray.domain.model.JobSummary
import kotlinx.coroutines.flow.Flow

class RoomJobRepository(
    private val dao: JobDao,
    private val clock: () -> Long = System::currentTimeMillis,
) : JobRepository {

    override fun observeJobs(): Flow<List<JobSummary>> = dao.observeSummaries()

    override suspend fun load(id: Long): Job? = dao.get(id)?.let(JobMapper::toJob)

    override suspend fun latest(): Job? = dao.latest()?.let(JobMapper::toJob)

    override suspend fun save(job: Job): Long {
        val entity = JobMapper.toEntity(job, clock())
        if (job.id == 0L) return dao.insert(entity)
        dao.update(entity)
        return job.id
    }

    override suspend fun delete(id: Long) = dao.delete(id)
}
