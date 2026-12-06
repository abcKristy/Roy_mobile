package com.example.roy.presentation.auth.components

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue

/** Maps cursor, selection and IME composition through filtering and prefix insertion. */
internal fun normalizePhoneInput(
    input: TextFieldValue,
    previous: TextFieldValue = TextFieldValue(),
): TextFieldValue {
    val raw = input.text
    val first = raw.indexOfFirst { it == '+' || it in '0'..'9' }
    if (first < 0) return TextFieldValue("")
    val hasPlus = raw[first] == '+'
    val prefix = if (hasPlus) "" else if (raw[first] == '7') "+" else "+7"
    // Reject the whole overlong edit: inserting in the middle must not remove the existing tail.
    val digitCount = raw.count { it in '0'..'9' } + if (prefix == "+7") 1 else 0
    if (digitCount > 11) return previous
    val output = StringBuilder(prefix)
    val offsets = IntArray(raw.length + 1)
    raw.forEachIndexed { index, character ->
        offsets[index] = output.length
        if (index == first && hasPlus) output.append('+')
        else if (character in '0'..'9') {
            output.append(character)
        }
    }
    offsets[raw.length] = output.length
    fun mapped(range: TextRange) = TextRange(offsets[range.start], offsets[range.end])
    return TextFieldValue(output.toString(), mapped(input.selection), input.composition?.let(::mapped))
}
