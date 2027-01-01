package io.github.lgm_enterprises.boomspray.ui

import io.github.lgm_enterprises.boomspray.domain.model.Additive
import io.github.lgm_enterprises.boomspray.domain.model.AreaUnit
import io.github.lgm_enterprises.boomspray.domain.model.BoomSpec
import io.github.lgm_enterprises.boomspray.domain.model.DropletSpec
import io.github.lgm_enterprises.boomspray.domain.model.Job
import io.github.lgm_enterprises.boomspray.domain.model.PressureUnit
import io.github.lgm_enterprises.boomspray.domain.model.Setup

enum class SetupField { TANK, WIDTH, CHEM_RATE, AREA, SPEED }

data class AdditiveForm(val name: String, val ml: String)

/** What the user has typed, kept as text so partly typed numbers survive. */
data class JobForm(
    val id: Long,
    val name: String,
    val nozzleCount: Int,
    val readings: List<String>,
    val setup: Map<SetupField, String>,
    val additives: List<AdditiveForm>,
    val nozzleSpec: NozzleSpecForm = NozzleSpecForm(),
    val boom: BoomSpec = BoomSpec(),
    val droplets: DropletSpec = DropletSpec(),
    val area: PaddockArea = PaddockArea(),
) {
    fun reading(index: Int): String = readings.getOrElse(index) { "" }

    fun setupText(field: SetupField): String = setup[field].orEmpty()

    /** Index of the first nozzle in use with no valid reading, or null when all are filled. */
    fun firstBlankReading(): Int? =
        (0 until nozzleCount).firstOrNull { parseNonNegative(reading(it)) == null }

    /** How many of the nozzles in use have a valid reading. */
    fun enteredReadings(): Int = (0 until nozzleCount).count { parseNonNegative(reading(it)) != null }

    /** True once the nozzle details are complete and at least one nozzle has been tested. */
    val nozzleTestsStarted: Boolean
        get() = enteredReadings() > 0 && nozzleSpec.toSpec().let { it.size != null && it.pressureBar != null }

    /**
     * A nozzle box can be typed in when it is the first, already has text,
     * or the box before it has text. Clearing a box only locks later boxes that are empty.
     */
    fun isReadingUnlocked(index: Int): Boolean =
        index == 0 || reading(index).isNotBlank() || reading(index - 1).isNotBlank()

    fun toJob(): Job = Job(
        id = id,
        name = name,
        nozzleCount = nozzleCount,
        readings = readings.map(::parseNonNegative),
        setup = Setup(
            tankL = parsePositive(setupText(SetupField.TANK)),
            widthM = parsePositive(setupText(SetupField.WIDTH)),
            chemRateLHa = parsePositive(setupText(SetupField.CHEM_RATE)),
            areaHa = area.hectares(setupText(SetupField.AREA)),
            speedKph = parsePositive(setupText(SetupField.SPEED)),
        ),
        additives = additives.map { Additive(it.name.trim(), parseNonNegative(it.ml)) },
        nozzleSpec = nozzleSpec.toSpec(),
        boom = boom,
        droplets = droplets,
    )

    fun withSetup(field: SetupField, text: String): JobForm =
        copy(setup = setup + (field to text), area = if (field == SetupField.AREA) PaddockArea(area.unit) else area)

    fun withReading(index: Int, text: String): JobForm {
        val list = readings.toMutableList()
        while (list.size <= index) list.add("")
        list[index] = text
        return copy(readings = list)
    }

    companion object {
        fun from(
            job: Job,
            unit: PressureUnit = PressureUnit.BAR,
            areaUnit: AreaUnit = AreaUnit.HECTARES,
        ): JobForm {
            val s = job.setup
            return JobForm(
                id = job.id,
                name = job.name,
                nozzleCount = job.nozzleCount,
                readings = job.readings.map(::formatInput),
                setup = mapOf(
                    SetupField.TANK to formatInput(s.tankL),
                    SetupField.WIDTH to formatInput(s.widthM),
                    SetupField.CHEM_RATE to formatInput(s.chemRateLHa),
                    SetupField.AREA to areaNumber(s.areaHa, areaUnit),
                    SetupField.SPEED to formatInput(s.speedKph),
                ),
                additives = job.additives.map { AdditiveForm(it.name, formatInput(it.mlPer100L)) },
                nozzleSpec = NozzleSpecForm.from(job.nozzleSpec, unit),
                boom = job.boom,
                droplets = job.droplets,
                area = PaddockArea(areaUnit, s.areaHa),
            )
        }
    }
}

/** A blank job with the two additives from the spreadsheet. */
fun blankJob(name: String): Job = Job(
    name = name,
    additives = listOf(Additive("EnviroDye"), Additive("Spreadwet")),
)
