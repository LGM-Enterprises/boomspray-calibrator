package io.github.lgm_enterprises.boomspray.domain

import io.github.lgm_enterprises.boomspray.domain.model.Additive
import io.github.lgm_enterprises.boomspray.domain.model.CalcResult
import io.github.lgm_enterprises.boomspray.domain.model.Job
import io.github.lgm_enterprises.boomspray.domain.model.Setup
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Test
import kotlin.math.abs
import kotlin.math.max

/**
 * Runs the 26 test cases that were calculated by Excel in
 * "Boomspray calibration v1.2.xlsx" and checks the app gives the same answers.
 */
class SprayCalculatorTest {

    private val calculator = SprayCalculator()

    @Test
    fun matchesExcelV12ForAllCases() {
        val cases = loadCases()
        assertEquals(26, cases.size)
        val failures = cases.flatMap { checkCase(it.jsonObject) }
        if (failures.isNotEmpty()) fail(failures.joinToString("\n"))
    }

    /** Worked example from section 3.5.1 of the WA Declared Plant Control Handbook (2002). */
    @Test
    fun matchesPublishedSprayRateExample() {
        val job = Job(
            name = "WA handbook",
            nozzleCount = 30,
            readings = List(30) { 425.0 },
            setup = Setup(tankL = 1000.0, widthM = 15.0, chemRateLHa = 2.0, areaHa = 50.0, speedKph = 10.0),
        )
        assertEquals(51.0, calculator.calculate(job).plan!!.sprayRateLHa, 1e-9)
    }

    /** The spreadsheet leaves additives out of the tank's volume, so its water is a little too much. */
    @Test
    fun waterHerbicideAndAdditivesFillTheTankExactly() {
        val job = Job(
            name = "test",
            nozzleCount = 6,
            readings = listOf(810.0, 700.0, 802.0, 788.0, 815.0, 795.0),
            setup = Setup(tankL = 3000.0, widthM = 3.0, chemRateLHa = 1.5, areaHa = 50.0, speedKph = 10.0),
            additives = listOf(Additive("EnviroDye", 100.0), Additive("Spreadwet", 50.0)),
        )
        val result = calculator.calculate(job)
        val plan = result.plan!!
        val added = result.additives.sumOf { it.perFullTankMl!! } / 1000
        assertEquals(4.5, added, 1e-9)
        assertEquals(3000.0, result.fullTankWaterL!! + plan.herbicidePerTankL + added, 1e-9)
        val finalAdded = result.additives.sumOf { it.finalTankMl!! } / 1000
        assertEquals(plan.finalTankL, result.finalTankWaterL!! + plan.finalHerbicideL + finalAdded, 1e-9)
        val water = plan.fullTanks * result.fullTankWaterL!! + result.finalTankWaterL!!
        assertEquals(result.totalWaterL!!, water, 0.002)
    }

    @Test
    fun excelRoundRoundsHalvesAwayFromZero() {
        assertEquals(889.063, SprayCalculator.excelRound(889.0625, 3), 0.0)
        assertEquals(-2.5, SprayCalculator.excelRound(-2.45, 1), 0.0)
    }

    private fun loadCases(): JsonArray {
        val stream = javaClass.classLoader!!.getResourceAsStream("v12_excel_cases.json")
        val text = stream.bufferedReader().use { it.readText() }
        return Json.parseToJsonElement(text).jsonArray
    }

    private fun checkCase(case: JsonObject): List<String> {
        val name = case["name"]!!.jsonPrimitive.content
        val result = calculator.calculate(toJob(case))
        val expected = case["expected"]!!.jsonObject
        val actual = actualCells(result)
        return actual.filter { (cell, value) -> !close(value, num(expected[cell])) }
            .map { (cell, value) -> "[$name] $cell: app=$value excel=${num(expected[cell])}" }
    }

    private fun toJob(case: JsonObject): Job {
        val readings = case["readings"]!!.jsonArray.map { num(it) }
        val s = case["setup"]!!.jsonArray.map { num(it) }
        val adds = case["additives"]!!.jsonArray.map { num(it) }
        return Job(
            name = "test",
            nozzleCount = readings.size,
            readings = readings,
            setup = Setup(s[0], s[1], s[2], s[3], s[4]),
            additives = listOf(Additive("EnviroDye", adds[0]), Additive("Spreadwet", adds[1])),
        )
    }

    /**
     * Maps app results to the spreadsheet cells they replace. B9 to B11 (average and limits)
     * and the ratios are left out on purpose: the app checks nozzles against their rated flow, the
     * spreadsheet against the average. NozzleCheckTest covers that check.
     */
    private fun actualCells(r: CalcResult): Map<String, Double?> {
        val n = r.nozzles
        val p = r.plan
        return mapOf(
            "B8" to n.tested.takeIf { it > 0 }?.toDouble(),
            "B12" to n.totalMlMin,
            "B18" to p?.sprayRateLHa, "B19" to p?.fullTanks?.toDouble(),
            "B20" to p?.totalWaterL, "B21" to p?.totalHerbicideL,
            "B22" to p?.herbicidePerTankL,
            "E19" to p?.finalWaterL, "E20" to p?.finalHerbicideL, "E22" to p?.waterPerTankL,
            "I9" to r.additives[0].perFullTankMl, "I10" to r.additives[1].perFullTankMl,
            "I19" to r.additives[0].finalTankMl, "I20" to r.additives[1].finalTankMl,
        )
    }

    private fun num(e: JsonElement?): Double? =
        if (e == null || e is JsonNull) null else e.jsonPrimitive.doubleOrNull

    private fun close(a: Double?, b: Double?): Boolean {
        if (a == null || b == null) return a == null && b == null
        return abs(a - b) <= 1e-9 * max(1.0, max(abs(a), abs(b)))
    }
}
