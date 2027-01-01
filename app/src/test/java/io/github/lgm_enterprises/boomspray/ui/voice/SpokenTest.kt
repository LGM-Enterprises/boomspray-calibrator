package io.github.lgm_enterprises.boomspray.ui.voice

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SpokenTest {

    @Test
    fun numbersAreUnderstoodHoweverTheyAreWritten() {
        val said = mapOf(
            "790" to 790.0, "790 ml" to 790.0, "790 millilitres" to 790.0, "1,050" to 1050.0, "10:50" to 1050.0,
            "790.5" to 790.5, "1.05 litres" to 1050.0, "0.79 l" to 790.0, "7 90" to 790.0, "7 9 0" to 790.0,
            "seven ninety" to 790.0, "seven hundred and ninety" to 790.0, "seven hundred ninety five" to 795.0,
            "twenty-five" to 25.0, "ten fifty" to 1050.0, "ten oh five" to 1005.0, "eight oh five" to 805.0,
            "one thousand and fifty" to 1050.0, "one thousand two hundred and five" to 1205.0,
            "twelve hundred" to 1200.0, "a thousand" to 1000.0, "twelve thirty five" to 1235.0,
            "one point zero five litres" to 1050.0, "seven eighty nine point five" to 789.5, "1 point 2 litres" to 1200.0,
        )
        said.forEach { (text, ml) -> assertEquals(text, ml, spokenNumber(text) ?: -1.0, 1e-6) }
    }

    @Test
    fun anythingUnclearIsNotANumber() {
        listOf("", "nozzle", "790 800", "point five", "seven point").forEach { assertNull(it, spokenNumber(it)) }
    }

    @Test
    fun commandsWinOverNumbers() {
        assertEquals(Spoken.Next, understand("Next nozzle 2"))
        assertEquals(Spoken.Again, understand("again please"))
        assertEquals(Spoken.Stop, understand("Stop."))
        assertEquals(Spoken.Yes, understand("yes"))
        assertEquals(Spoken.Reading(790.0), understand("yes 790"))
        assertNull(understand("99999"))
        assertNull(understand("nice day"))
    }

    @Test
    fun aBelievableGuessBeatsAnOddOne() {
        assertEquals(Spoken.Reading(790.0), bestGuess(listOf("79", "790"), 800.0) { true })
        assertEquals(Spoken.Reading(79.0), bestGuess(listOf("79", "790"), null) { true })
        assertEquals(Spoken.Reading(79.0), bestGuess(listOf("79", "78"), 800.0) { true })
        assertEquals(Spoken.Next, bestGuess(listOf("text", "next"), 800.0) { true })
    }

    @Test
    fun litresAreConvertedToTheUnitOnScreen() {
        assertEquals(Spoken.Reading(35.5), understand("1.05 litres", perLitre = 33.814))
        assertEquals(Spoken.Reading(26.7), understand("26.7 fluid ounces", perLitre = 33.814))
    }
}
