package io.github.lgm_enterprises.boomspray.data

import io.github.lgm_enterprises.boomspray.data.db.JobEntity
import io.github.lgm_enterprises.boomspray.domain.model.Additive
import io.github.lgm_enterprises.boomspray.domain.model.Job
import io.github.lgm_enterprises.boomspray.domain.model.NozzleLimit
import io.github.lgm_enterprises.boomspray.domain.model.NozzleModel
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSize
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSpec
import io.github.lgm_enterprises.boomspray.domain.model.NozzleType
import io.github.lgm_enterprises.boomspray.domain.model.Setup
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Converts between domain jobs and database rows. Inputs are stored as JSON. */
object JobMapper {
    private val json = Json { ignoreUnknownKeys = true }

    fun toEntity(job: Job, now: Long): JobEntity {
        val dto = JobDto(
            nozzleCount = job.nozzleCount,
            readings = job.readings,
            setup = SetupDto(
                job.setup.tankL, job.setup.widthM, job.setup.chemRateLHa,
                job.setup.areaHa, job.setup.speedKph,
            ),
            additives = job.additives.map { AdditiveDto(it.name, it.mlPer100L) },
            nozzleSpec = job.nozzleSpec.let { NozzleSpecDto.from(it) },
            boom = BoomSpecDto(job.boom.fanAngle?.degrees, job.boom.pwm),
            droplets = DropletSpecDto.from(job.droplets),
        )
        return JobEntity(job.id, job.name, now, json.encodeToString(JobDto.serializer(), dto))
    }

    fun toJob(entity: JobEntity): Job {
        val dto = json.decodeFromString(JobDto.serializer(), entity.data)
        val s = dto.setup
        return Job(
            id = entity.id,
            name = entity.name,
            nozzleCount = dto.nozzleCount,
            readings = dto.readings,
            setup = Setup(s.tankL, s.widthM, s.chemRateLHa, s.areaHa, s.speedKph),
            additives = dto.additives.map { Additive(it.name, it.mlPer100L) },
            nozzleSpec = dto.nozzleSpec.toSpec(),
            boom = dto.boom.toSpec(),
            droplets = dto.droplets.toSpec(),
        )
    }
}

@Serializable
private data class JobDto(
    val nozzleCount: Int,
    val readings: List<Double?> = emptyList(),
    val setup: SetupDto = SetupDto(),
    val additives: List<AdditiveDto> = emptyList(),
    val nozzleSpec: NozzleSpecDto = NozzleSpecDto(),
    val boom: BoomSpecDto = BoomSpecDto(),
    val droplets: DropletSpecDto = DropletSpecDto(),
)

@Serializable
private data class SetupDto(
    val tankL: Double? = null,
    val widthM: Double? = null,
    val chemRateLHa: Double? = null,
    val areaHa: Double? = null,
    val speedKph: Double? = null,
)

@Serializable
private data class AdditiveDto(val name: String, val mlPer100L: Double? = null)

/** Missing from jobs saved before the rated flow check, so every field needs a default. */
@Serializable
private data class NozzleSpecDto(
    val sizeCode: String? = null,
    val pressureBar: Double? = null,
    val limitPercent: Int = NozzleLimit.DEFAULT.percent,
    val type: String? = null,
    val model: String? = null,
) {
    fun toSpec() = NozzleSpec(
        size = NozzleSize.fromCode(sizeCode),
        pressureBar = pressureBar,
        limit = NozzleLimit.fromPercent(limitPercent),
        type = NozzleType.fromName(type),
        model = NozzleModel.fromName(model),
    )

    companion object {
        fun from(spec: NozzleSpec) = NozzleSpecDto(
            sizeCode = spec.size?.code,
            pressureBar = spec.pressureBar,
            limitPercent = spec.limit.percent,
            type = spec.type?.name,
            model = spec.model?.name,
        )
    }
}
