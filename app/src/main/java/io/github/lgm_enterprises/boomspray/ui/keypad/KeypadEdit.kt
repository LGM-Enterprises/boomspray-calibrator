package io.github.lgm_enterprises.boomspray.ui.keypad

/** A number pad key that changes the text in the box being typed into. */
sealed interface EditKey {
    data class Digit(val digit: Char) : EditKey
    data object Decimal : EditKey
    data object Backspace : EditKey
    data object Clear : EditKey
}

/** Longest number the pad will type, so a slip of the finger can't make a huge value. */
const val MAX_INPUT_LENGTH = 9

/** Returns [text] after pressing [key]. Presses that would make a badly formed number are ignored. */
fun applyKey(text: String, key: EditKey, allowDecimal: Boolean): String = when (key) {
    is EditKey.Digit -> when {
        text.length >= MAX_INPUT_LENGTH -> text
        text == "0" -> key.digit.toString()
        else -> text + key.digit
    }
    EditKey.Decimal -> when {
        !allowDecimal || '.' in text || text.length >= MAX_INPUT_LENGTH -> text
        text.isEmpty() -> "0."
        else -> "$text."
    }
    EditKey.Backspace -> text.dropLast(1)
    EditKey.Clear -> ""
}
