package com.example.roy.presentation.auth

import androidx.compose.ui.text.AnnotatedString
import com.example.roy.presentation.auth.components.BirthDateVisualTransformation
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class BirthDateInputTest {
    @Test
    fun rejectsImpossibleDatesAndAcceptsLeapDaysOnlyInLeapYears() {
        assertNull(BirthDate.parse("29021900"))
        assertNull(BirthDate.parse("31042000"))
        assertNull(BirthDate.parse("01002000"))
        assertEquals(BirthDate(2000, 2, 29), BirthDate.parse("29022000"))
    }

    @Test
    fun separatorsKeepValidCursorOffsetsAcrossEachPartialInput() {
        val digits = "29022000"
        for (length in 0..digits.length) {
            val value = digits.take(length)
            val display = BirthDateVisualTransformation.filter(AnnotatedString(value))
            for (offset in 0..value.length) {
                val mapped = display.offsetMapping.originalToTransformed(offset)
                assertEquals(offset, display.offsetMapping.transformedToOriginal(mapped))
            }
            assertEquals(value, display.text.text.replace(".", ""))
        }
        val display = BirthDateVisualTransformation.filter(AnnotatedString(digits))
        assertEquals("29.02.2000", display.text.text)
        assertEquals(2, display.offsetMapping.transformedToOriginal(2))
        assertEquals(2, display.offsetMapping.transformedToOriginal(3))
        assertEquals(4, display.offsetMapping.transformedToOriginal(5))
        assertEquals(4, display.offsetMapping.transformedToOriginal(6))
    }
}
