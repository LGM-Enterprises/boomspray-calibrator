package io.github.lgm_enterprises.boomspray.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

/** A saved job. The inputs are stored as JSON in [data] (see JobMapper). */
@Entity(tableName = "jobs")
data class JobEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val updatedAt: Long,
    val data: String,
)
