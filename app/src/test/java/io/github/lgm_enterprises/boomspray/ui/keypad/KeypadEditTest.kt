package io.github.lgm_enterprises.boomspray.ui.keypad

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class KeypadEditTest {
    private fun type(start: String, vararg keys: EditKey, allowDecimal: Boolean = true): String =
        keys.fold(start) { text, key -> applyKey(text, key, allowDecimal) }

    @Test
    fun digitsAppendAndLeadingZeroIsReplaced() {
        assertEquals("805", type("", EditKey.Digit('8'), EditKey.Digit('0'), EditKey.Digit('5')))
        assertEquals("7", type("0", EditKey.Digit('7')))
    }

    @Test
    fun decimalPointOnlyOnceAndStartsWithZero() {
        assertEquals("0.5", type("", EditKey.Decimal, EditKey.Digit('5'), EditKey.Decimal))
        assertEquals("12.", type("12", EditKey.Decimal))
    }

    @Test
    fun decimalPointIgnoredForWholeNumbers() {
        assertEquals("6", type("6", EditKey.Decimal, allowDecimal = false))
    }

    @Test
    fun backspaceAndClear() {
        assertEquals("80", type("805", EditKey.Backspace))
        assertEquals("", type("", EditKey.Backspace))
        assertEquals("", type("805", EditKey.Clear))
    }

    @Test
    fun lengthIsCapped() {
        val full = "1".repeat(MAX_INPUT_LENGTH)
        assertEquals(full, type(full, EditKey.Digit('2'), EditKey.Decimal))
    }

    @Test
    fun controllerEditsLatestTextAndClosesOnlyItsOwnBox() {
        var text = "8"
        val keypad = KeypadController()
        val box = Any()
        keypad.open(KeypadTarget(box, true, { text }, { text = it }))
        keypad.press(EditKey.Digit('0'))
        keypad.press(EditKey.Digit('5'))
        assertEquals("805", text)
        keypad.close(Any())
        assertEquals(box, keypad.target?.id)
        keypad.close(box)
        assertFalse(keypad.isOpen)
    }
}
