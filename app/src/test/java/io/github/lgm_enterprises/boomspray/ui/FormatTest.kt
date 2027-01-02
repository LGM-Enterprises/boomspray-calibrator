package io.github.lgm_enterprises.boomspray.ui

import io.github.lgm_enterprises.boomspray.domain.model.UnitSystem
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.util.Locale

class FormatTest {

    private val originalLocale = Locale.getDefault()

    @Before
    fun useEnglishNumbers() = Locale.setDefault(Locale.ENGLISH)

    @After
    fun restoreLocale() = Locale.setDefault(originalLocale)

    @Test
    fun herbicideUnderOneLitreIsShownInMl() {
        assertEquals("25 ml", Format.herbicide(0.025))
        assertEquals("125 ml", Format.herbicide(0.125))
        assertEquals("999 ml", Format.herbicide(0.999))
        assertEquals("0 ml", Format.herbicide(0.0))
    }

    @Test
    fun herbicideFromOneLitreIsShownInLitres() {
        assertEquals("1.00 L", Format.herbicide(1.0))
        assertEquals("26.64 L", Format.herbicide(26.64224))
        assertEquals("1,234.50 L", Format.herbicide(1234.5))
    }

    @Test
    fun additivesSwitchToLitresOrGallonsFromOne() {
        val metric = listOf(85.0, 999.4, 1000.0, 1250.0, 1598.0).map { Format.additiveAmount(it, UnitSystem.METRIC).toString() }
        assertEquals(listOf("85 ml", "999 ml", "1 L", "1.25 L", "1.6 L"), metric)
        assertEquals("54.0 fl oz", Format.additiveAmount(1598.0, UnitSystem.US).toString())
        assertEquals("1.19 gal", Format.additiveAmount(4500.0, UnitSystem.US).toString())
    }

    @Test
    fun countsAreWordsUpToTwelve() {
        assertEquals(listOf("one", "three", "twelve", "13"), listOf(1, 3, 12, 13).map(Format::countWord))
    }

    @Test
    fun readingFlowIsInTheUnitsOfAReading() {
        assertEquals("800 ml/min", Format.readingFlow(800.2, UnitSystem.METRIC).toString())
        assertEquals("27.1 fl oz/min", Format.readingFlow(800.2, UnitSystem.US).toString())
    }

    @Test
    fun waterIsRoundedToATenthAndShownWithTwoDecimals() {
        assertEquals("2,953.00 L", Format.water(2952.99))
        assertEquals("396.90 L", Format.water(396.87))
        assertEquals("3,000 L", Format.tankVolume(3000.0, UnitSystem.METRIC))
        assertEquals("14.70 L", Format.water(14.72))
        assertEquals("-", Format.water(null))
    }

    @Test
    fun missingHerbicideIsADash() = assertEquals("-", Format.herbicide(null))

    @Test
    fun usAmountsUseGallonsAndFluidOunces() {
        assertEquals("12.8 fl oz", Format.herbicide(0.3785411784, UnitSystem.US))
        assertEquals("7.04 gal", Format.herbicide(26.64224, UnitSystem.US))
        assertEquals("780.10 gal", Format.water(2952.99, UnitSystem.US))
        assertEquals("3.90 gal", Format.water(14.72, UnitSystem.US))
        assertEquals("0.209 gal/min", Format.nozzleFlow(789.6, UnitSystem.US).toString())
        assertEquals("18.8 L/min", Format.boomFlow(18_760.0, UnitSystem.METRIC).toString())
    }
}
