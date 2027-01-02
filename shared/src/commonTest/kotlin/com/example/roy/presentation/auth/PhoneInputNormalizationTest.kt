package com.example.roy.presentation.auth

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import com.example.roy.domain.auth.MobilePhoneNumber
import com.example.roy.presentation.auth.components.normalizePhoneInput
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PhoneInputNormalizationTest {
    @Test
    fun fullNumberPasteLeavesOnlyEditableDigits() {
        for (text in listOf("9990000000", "79990000000", "+79990000000", "+7 (999) 000-00-00")) {
            assertEquals(
                TextFieldValue("9990000000", TextRange(10)),
                normalizePhoneInput(TextFieldValue(text, TextRange(text.length)), TextFieldValue()),
            )
        }
    }

    @Test
    fun invalidPasteNeverReplacesThePreviousNumber() {
        val previous = TextFieldValue("991234567", TextRange(0, 9))
        for (text in listOf("+1 202 555 01 31", "12345678901", "12a34", "12０34")) {
            assertNull(normalizePhoneInput(TextFieldValue(text, TextRange(text.length)), previous), text)
        }
    }

    @Test
    fun firstDigitIsEditableAndOnlyNineCanStartAValidNumber() {
        val empty = TextFieldValue()
        val nine = TextFieldValue("9", TextRange(1))
        val one = TextFieldValue("1", TextRange(1))
        assertEquals(nine, normalizePhoneInput(nine, empty))
        assertEquals(one, normalizePhoneInput(one, empty))
        assertEquals(empty, normalizePhoneInput(empty, nine))
        val wrongFullNumber = "+7 199 123 45 67"
        val pasted = normalizePhoneInput(TextFieldValue(wrongFullNumber, TextRange(wrongFullNumber.length)), empty)
        assertEquals("1991234567", pasted?.text)
        assertFalse(MobilePhoneNumber.isValid("+71991234567"))
        assertFalse(MobilePhoneNumber.isValid("+79"))
        assertTrue(MobilePhoneNumber.isValid("+79991234567"))
    }

    @Test
    fun middleEditsKeepTheTailAndFollowSelection() {
        val previous = TextFieldValue("99000000", TextRange(2))
        val inserted = TextFieldValue("99 1 000000", TextRange(5), TextRange(2, 4))
        val normalized = TextFieldValue("991000000", TextRange(3), TextRange(2, 3))
        assertEquals(normalized, normalizePhoneInput(inserted, previous))
        assertNull(normalizePhoneInput(TextFieldValue("99111000000", TextRange(5)), normalized))
        assertEquals(previous, normalizePhoneInput(previous, normalized))
        assertEquals(TextFieldValue(), normalizePhoneInput(TextFieldValue(), normalized))
    }
}
