package io.github.lgm_enterprises.boomspray.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import io.github.lgm_enterprises.boomspray.domain.model.JobSummary
import kotlinx.coroutines.flow.Flow

@Dao
interface JobDao {
    @Query("SELECT id, name, updatedAt FROM jobs ORDER BY updatedAt DESC")
    fun observeSummaries(): Flow<List<JobSummary>>

    @Query("SELECT * FROM jobs WHERE id = :id")
    suspend fun get(id: Long): JobEntity?

    @Query("SELECT * FROM jobs ORDER BY updatedAt DESC LIMIT 1")
    suspend fun latest(): JobEntity?

    @Insert
    suspend fun insert(job: JobEntity): Long

    @Update
    suspend fun update(job: JobEntity)

    @Query("DELETE FROM jobs WHERE id = :id")
    suspend fun delete(id: Long)
}
