package com.example.roy.presentation.auth.components

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import com.example.roy.domain.auth.MobilePhoneNumber

/** Only the country code is fixed; the first mobile digit remains editable. */
internal fun normalizePhoneInput(input: TextFieldValue, previous: TextFieldValue): TextFieldValue? {
    if (input.text == previous.text) return input
    val offsets = IntArray(input.text.length + 1)
    val compact = buildString {
        input.text.forEachIndexed { index, character ->
            offsets[index] = length
            when {
                character in '0'..'9' || character == '+' -> append(character)
                character.isWhitespace() || character in "()-" -> Unit
                else -> return null
            }
        }
        offsets[input.text.length] = length
    }
    val replacingAll = previous.text.isEmpty() || previous.selection.length == previous.text.length
    val prefixLength = when {
        replacingAll && compact.startsWith(MobilePhoneNumber.Prefix) -> MobilePhoneNumber.Prefix.length
        replacingAll && compact.length == MobilePhoneNumber.SuffixLength + 1 && compact.startsWith("7") -> 1
        else -> 0
    }
    val suffix = compact.drop(prefixLength)
    if (suffix.length > MobilePhoneNumber.SuffixLength || suffix.any { it !in '0'..'9' }) return null

    fun mapped(range: TextRange): TextRange = TextRange(
        (offsets[range.start] - prefixLength).coerceAtLeast(0),
        (offsets[range.end] - prefixLength).coerceAtLeast(0),
    )
    return TextFieldValue(suffix, mapped(input.selection), input.composition?.let(::mapped))
}
