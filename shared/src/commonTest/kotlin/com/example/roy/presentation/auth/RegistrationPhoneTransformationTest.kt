package com.example.roy.presentation.auth

import androidx.compose.ui.text.AnnotatedString
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RegistrationPhoneTransformationTest {
    @Test
    fun formatsRussianNumberWithoutChangingTheInput() {
        val original = AnnotatedString("+79991234567")
        val result = RegistrationPhoneTransformation.filter(original)
        assertEquals("+7 999 123-45-67", result.text.text)
        assertEquals("+79991234567", original.text)
    }

    @Test
    fun keepsEveryCursorPositionValidWhileTypingOrEditing() {
        val number = "+79991234567"
        for (length in 0..number.length) {
            val result = RegistrationPhoneTransformation.filter(AnnotatedString(number.take(length)))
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
        }
        val result = RegistrationPhoneTransformation.filter(AnnotatedString(number))
        assertEquals(2, result.offsetMapping.transformedToOriginal(2))
        assertEquals(2, result.offsetMapping.transformedToOriginal(3))
        assertEquals(5, result.offsetMapping.transformedToOriginal(6))
        assertEquals(5, result.offsetMapping.transformedToOriginal(7))
    }

    @Test
    fun leavesOtherInternationalNumbersAndUnrecognisedInputUnchanged() {
        for (input in listOf("+441234567890", "+799912345678", "123", "+7 999", "+7abc")) {
            val result = RegistrationPhoneTransformation.filter(AnnotatedString(input))
            assertEquals(input, result.text.text)
            for (offset in 0..input.length) {
                assertEquals(offset, result.offsetMapping.originalToTransformed(offset))
                assertEquals(offset, result.offsetMapping.transformedToOriginal(offset))
            }
        }
    }
}
