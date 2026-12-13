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
        for (text in listOf("9990000000", "79990000000", "+79990000000", "+7 (999) 000-00-00")) {
            assertEquals(TextFieldValue("+79990000000", TextRange(12)), edit(text))
        }
        assertEquals(TextFieldValue("+79", TextRange(3)), edit("9"))
        assertEquals(TextFieldValue("+7", TextRange(2)), edit("7"))
    }

    @Test
    fun actualWhitespaceInPastedPhoneNeverReachesCanonicalValue() {
        for (text in listOf(
            "  +7 999 000 00 00  ",
            "\t+7 (999)\t000\n00\r\n00\t",
            "+7\u00A0999\u00A0000\u00A000\u00A000",
            " (999) 000 00 00 ",
        )) {
            assertEquals(TextFieldValue("+79990000000", TextRange(12)), edit(text))
        }
    }

    @Test
    fun selectionAndCompositionFollowInsertedPrefixAndRemovedFormatting() {
        assertEquals(TextRange(3, 5), edit("9000", TextRange(1, 3)).selection)
        assertEquals(TextRange(5, 3), edit("9000", TextRange(3, 1)).selection)
        val composed = normalizePhoneInput(TextFieldValue("9 00", TextRange(4), TextRange(2, 4)))
        assertEquals("+7900", composed.text)
        assertEquals(TextRange(3, 5), composed.composition)
        val formatted = normalizePhoneInput(TextFieldValue("+7 (999) 000", TextRange(7, 4), TextRange(4, 7)))
        assertEquals("+7999000", formatted.text)
        assertEquals(TextRange(5, 2), formatted.selection)
        assertEquals(TextRange(2, 5), formatted.composition)
    }

    @Test
    fun middleInsertionDeletionAndSelectionReplacementPreserveTheTail() {
        val previous = TextFieldValue("+7990000000", TextRange(4))
        val inserted = TextFieldValue("+79990000000", TextRange(5), TextRange(3, 5))
        assertEquals(inserted, normalizePhoneInput(inserted, previous))
        val deleted = TextFieldValue("+7990000000", TextRange(4))
        assertEquals(deleted, normalizePhoneInput(deleted, inserted))
        val selected = inserted.copy(selection = TextRange(2, 5), composition = null)
        val replacement = TextFieldValue("+79120000000", TextRange(5))
        assertEquals(replacement, normalizePhoneInput(replacement, selected))
        assertEquals(TextFieldValue("+", TextRange(1)), edit("+"))
        assertEquals(TextFieldValue(""), edit(""))
    }

    @Test
    fun selectionOnlyEditsPreserveForwardAndReversedRangesAndComposition() {
        val previous = TextFieldValue("+79990000000", TextRange(12))
        for (selection in listOf(TextRange(2, 8), TextRange(8, 2), TextRange(5))) {
            val selected = previous.copy(selection = selection, composition = TextRange(2, 5))
            assertEquals(selected, normalizePhoneInput(selected, previous))
        }
    }

    @Test
    fun overlongMiddleInsertionAndPastePreservePreviousTextSelectionAndComposition() {
        val previous = TextFieldValue("+79012345678", TextRange(5, 2), TextRange(2, 5))
        val inserted = TextFieldValue("+799012345678", TextRange(3), TextRange(2, 3))
        assertEquals(previous, normalizePhoneInput(inserted, previous))
        assertEquals(previous, normalizePhoneInput(TextFieldValue("+7 (900) 123 45 67 89"), previous))
        assertEquals(previous, normalizePhoneInput(TextFieldValue("99900000001"), previous))
        assertEquals(TextFieldValue("+79112345678", TextRange(4)),
            normalizePhoneInput(TextFieldValue("+79112345678", TextRange(4)), previous))
    }

    @Test
    fun pasteCannotExceedElevenDigitsOrLeaveCursorOutsideText() {
        val result = edit("9000000000123456789")
        assertEquals("", result.text)
        assertEquals(TextRange.Zero, result.selection)
        assertEquals("+7900", edit("+7a9+0０0").text)
    }
}
