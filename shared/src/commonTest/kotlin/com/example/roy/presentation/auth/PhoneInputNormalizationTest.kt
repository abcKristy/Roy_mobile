package com.example.roy.presentation.auth

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import com.example.roy.presentation.auth.components.normalizePhoneInput
import kotlin.test.Test
import kotlin.test.assertEquals

class PhoneInputNormalizationTest {
    private fun edit(text: String, selection: TextRange = TextRange(text.length)) =
        normalizePhoneInput(TextFieldValue(text, selection))

    @Test
    fun emptyAndIntermediatePrefixesRemainEditable() {
        for (text in listOf("", "+", "+7")) assertEquals(text, edit(text).text)
        assertEquals("", edit(" ()-").text)
    }

    @Test
    fun domesticAndInternationalPastesProduceSamePhoneAndCursor() {
        for (text in listOf("9000000000", "79000000000", "+79000000000", "+7 (900) 000-00-00")) {
            assertEquals(TextFieldValue("+79000000000", TextRange(12)), edit(text))
        }
        assertEquals(TextFieldValue("+79", TextRange(3)), edit("9"))
        assertEquals(TextFieldValue("+7", TextRange(2)), edit("7"))
    }

    @Test
    fun selectionAndCompositionFollowInsertedPrefixAndRemovedFormatting() {
        assertEquals(TextRange(3, 5), edit("9000", TextRange(1, 3)).selection)
        assertEquals(TextRange(5, 3), edit("9000", TextRange(3, 1)).selection)
        val composed = normalizePhoneInput(TextFieldValue("9 00", TextRange(4), TextRange(2, 4)))
        assertEquals("+7900", composed.text)
        assertEquals(TextRange(3, 5), composed.composition)
    }

    @Test
    fun deletionReplacementAndMiddleEditsKeepRequestedCursor() {
        assertEquals(TextFieldValue("+7900000000", TextRange(5)), edit("+7900000000", TextRange(5)))
        assertEquals(TextRange(4), edit("+79100000000", TextRange(4)).selection)
        assertEquals(TextFieldValue("+7911", TextRange(5)), edit("911"))
        assertEquals(TextFieldValue("+", TextRange(1)), edit("+"))
        assertEquals(TextFieldValue(""), edit(""))
    }

    @Test
    fun overlongMiddleInsertionAndPastePreservePreviousTextAndSelection() {
        val previous = TextFieldValue("+79012345678", TextRange(2))
        val inserted = TextFieldValue("+799012345678", TextRange(3))
        assertEquals(previous, normalizePhoneInput(inserted, previous))
        val selected = previous.copy(selection = TextRange(2, 5))
        assertEquals(selected, normalizePhoneInput(TextFieldValue("+7900123456789"), selected))
        assertEquals(TextFieldValue("+79112345678", TextRange(4)),
            normalizePhoneInput(TextFieldValue("+79112345678", TextRange(4)), selected))
    }

    @Test
    fun pasteCannotExceedElevenDigitsOrLeaveCursorOutsideText() {
        val result = edit("9000000000123456789")
        assertEquals("", result.text)
        assertEquals(TextRange.Zero, result.selection)
        assertEquals("+7900", edit("+7a9+0０0").text)
    }
}
