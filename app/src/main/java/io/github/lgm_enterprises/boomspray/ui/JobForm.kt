package io.github.lgm_enterprises.boomspray.ui

import io.github.lgm_enterprises.boomspray.domain.model.Additive
import io.github.lgm_enterprises.boomspray.domain.model.AreaUnit
import io.github.lgm_enterprises.boomspray.domain.model.BoomSpec
import io.github.lgm_enterprises.boomspray.domain.model.DropletSpec
import io.github.lgm_enterprises.boomspray.domain.model.Job
import io.github.lgm_enterprises.boomspray.domain.model.Measure
import io.github.lgm_enterprises.boomspray.domain.model.PressureUnit
import io.github.lgm_enterprises.boomspray.domain.model.Setup
import io.github.lgm_enterprises.boomspray.domain.model.UnitSystem

/** [measure] gives the box its units, except for the paddock, which has [PaddockArea]. */
enum class SetupField(val measure: Measure?) {
    TANK(Measure.TANK),
    WIDTH(Measure.WIDTH),
    CHEM_RATE(Measure.CHEM_RATE),
    AREA(null),
    SPEED(Measure.SPEED),
    ;

    /** This field's metric value in a saved job. */
    fun valueIn(setup: Setup): Double? = when (this) {
        TANK -> setup.tankL
        WIDTH -> setup.widthM
        CHEM_RATE -> setup.chemRateLHa
        AREA -> setup.areaHa
        SPEED -> setup.speedKph
    }
}

/** [ml] is the dose in the form's own units. */
data class AdditiveForm(val name: String, val ml: String)

/**
 * What the user has typed, kept as text so partly typed numbers survive. Numbers are in the units of [system].
 * [base] is the job the boxes were filled from, with its unrounded numbers.
 */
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
    val system: UnitSystem = UnitSystem.METRIC,
    val base: Job? = null,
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
        readings = readings.mapIndexed { i, text -> Measure.READING.metricValue(text, base?.readings?.getOrNull(i), system) },
        setup = Setup(
            tankL = metricSetup(SetupField.TANK),
            widthM = metricSetup(SetupField.WIDTH),
            chemRateLHa = metricSetup(SetupField.CHEM_RATE),
            areaHa = area.hectares(setupText(SetupField.AREA)),
            speedKph = metricSetup(SetupField.SPEED),
        ),
        additives = additives.mapIndexed { i, a ->
            Additive(a.name.trim(), Measure.DOSE.metricValue(a.ml, base?.additives?.getOrNull(i)?.mlPer100L, system))
        },
        nozzleSpec = nozzleSpec.toSpec(),
        boom = boom,
        droplets = droplets,
    )

    private fun metricSetup(field: SetupField): Double? =
        field.measure?.metricValue(setupText(field), base?.setup?.let(field::valueIn), system)?.takeIf { it > 0 }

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
            system: UnitSystem = UnitSystem.METRIC,
        ): JobForm {
            val s = job.setup
            return JobForm(
                id = job.id,
                name = job.name,
                nozzleCount = job.nozzleCount,
                readings = job.readings.map { Measure.READING.boxNumber(it, system) },
                setup = SetupField.entries.associateWith {
                    it.measure?.boxNumber(it.valueIn(s), system) ?: areaNumber(s.areaHa, areaUnit)
                },
                additives = job.additives.map { AdditiveForm(it.name, Measure.DOSE.boxNumber(it.mlPer100L, system)) },
                nozzleSpec = NozzleSpecForm.from(job.nozzleSpec, unit),
                boom = job.boom,
                droplets = job.droplets,
                area = PaddockArea(areaUnit, s.areaHa),
                system = system,
                base = job,
            )
        }
    }
}

/** A blank job with the two additives from the spreadsheet. */
fun blankJob(name: String): Job = Job(
    name = name,
    additives = listOf(Additive("EnviroDye"), Additive("Spreadwet")),
)
