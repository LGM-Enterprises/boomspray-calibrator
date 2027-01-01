package io.github.lgm_enterprises.boomspray.ui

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
    fun waterIsRoundedToTheLitreExceptInSmallTanks() {
        assertEquals("2,953 L", Format.water(2952.99))
        assertEquals("14.7 L", Format.water(14.72))
        assertEquals("-", Format.water(null))
    }

    @Test
    fun missingHerbicideIsADash() = assertEquals("-", Format.herbicide(null))
}
