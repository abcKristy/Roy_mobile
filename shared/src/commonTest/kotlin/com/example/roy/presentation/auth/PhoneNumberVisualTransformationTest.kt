package com.example.roy.presentation.auth

import androidx.compose.ui.text.AnnotatedString
import com.example.roy.presentation.auth.components.PhoneNumberVisualTransformation
import com.example.roy.presentation.auth.components.PhoneSuffixVisualTransformation
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PhoneNumberVisualTransformationTest {
    @Test
    fun formatsEveryPartialNumberWithoutTrailingSeparatorsOrChangingTheInput() {
        val number = "+79990000000"
        val displays = listOf(
            "", "+", "+7", "+7 9", "+7 99", "+7 999", "+7 999 0",
            "+7 999 00", "+7 999 000", "+7 999 000 0", "+7 999 000 00",
            "+7 999 000 00 0", "+7 999 000 00 00",
        )
        for ((length, expected) in displays.withIndex()) {
            val original = AnnotatedString(number.take(length))
            val result = PhoneNumberVisualTransformation.filter(original)
            assertEquals(expected, result.text.text, "Partial length $length")
            assertEquals(number.take(length), original.text)
        }
    }

    @Test
    fun showsOnlyTheCountryCodeUntilTheUserTypesTheFirstDigit() {
        val empty = PhoneSuffixVisualTransformation.filter(AnnotatedString(""))
        assertEquals("+7", empty.text.text)
        assertEquals(2, empty.offsetMapping.originalToTransformed(0))
        val entered = PhoneSuffixVisualTransformation.filter(AnnotatedString("9"))
        assertEquals("+7 9", entered.text.text)
        assertEquals(4, entered.offsetMapping.originalToTransformed(1))
        assertEquals(0, entered.offsetMapping.transformedToOriginal(3))
    }

    @Test
    fun keepsEveryCursorPositionValidWhileTypingOrEditing() {
        val number = "+79990000000"
        for (length in 0..number.length) {
            val result = PhoneNumberVisualTransformation.filter(AnnotatedString(number.take(length)))
            val mapping = result.offsetMapping
            var previous = -1
            for (offset in 0..length) {
                val displayed = mapping.originalToTransformed(offset)
                assertTrue(displayed in 0..result.text.length)
                assertTrue(displayed >= previous)
                assertEquals(offset, mapping.transformedToOriginal(displayed))
                previous = displayed
            }
            previous = -1
            for (offset in 0..result.text.length) {
                val original = mapping.transformedToOriginal(offset)
                assertTrue(original in 0..length)
                assertTrue(original >= previous)
                previous = original
            }
            for (offset in result.text.indices.filter { result.text[it] == ' ' }) {
                val beforeSpace = mapping.transformedToOriginal(offset)
                val afterSpace = mapping.transformedToOriginal(offset + 1)
                assertEquals(beforeSpace, afterSpace, "Space must not select a raw character")
            }
        }
    }

    @Test
    fun selectionAcrossDisplayGroupsMapsToOnlyCanonicalDigits() {
        val mapping = PhoneNumberVisualTransformation.filter(AnnotatedString("+79990000000")).offsetMapping
        // The two caret positions on each side of a separator represent the same raw boundary.
        for ((raw, displayed) in listOf(2 to 2, 5 to 6, 8 to 10, 10 to 13)) {
            assertEquals(raw, mapping.transformedToOriginal(displayed))
            assertEquals(raw, mapping.transformedToOriginal(displayed + 1))
        }
        assertEquals(2, mapping.transformedToOriginal(3))
        assertEquals(8, mapping.transformedToOriginal(10))
        assertEquals(12, mapping.transformedToOriginal(16))
        assertEquals(16, mapping.originalToTransformed(12))
    }

    @Test
    fun leavesOtherInternationalNumbersAndUnrecognisedInputUnchanged() {
        for (input in listOf("+441234567890", "+799912345678", "123", "+7 999", "+7abc")) {
            val result = PhoneNumberVisualTransformation.filter(AnnotatedString(input))
            assertEquals(input, result.text.text)
            for (offset in 0..input.length) {
                assertEquals(offset, result.offsetMapping.originalToTransformed(offset))
                assertEquals(offset, result.offsetMapping.transformedToOriginal(offset))
            }
        }
    }
}
