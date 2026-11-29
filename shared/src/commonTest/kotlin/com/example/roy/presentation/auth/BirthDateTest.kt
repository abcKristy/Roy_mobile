package com.example.roy.presentation.auth

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class BirthDateTest {
    @Test fun keepsCalendarDaysValidWhenChangingMonthAndYear() {
        assertEquals(BirthDate(2024, 2, 29), BirthDate(2024, 2, 31).coerceDay())
        assertEquals(BirthDate(2025, 2, 28), BirthDate(2025, 2, 29).coerceDay())
        assertEquals(28, BirthDate.daysInMonth(1900, 2))
        assertEquals(29, BirthDate.daysInMonth(2000, 2))
        assertEquals(30, BirthDate.daysInMonth(2026, 4))
    }
    @Test fun sendsFullYearsOnBirthdayBoundary() {
        val birthday = BirthDate(2014, 6, 1)
        assertEquals(11, birthday.ageOn(BirthDate(2026, 5, 31)))
        assertEquals(12, birthday.ageOn(BirthDate(2026, 6, 1)))
        assertEquals(12, birthday.ageOn(BirthDate(2026, 6, 2)))
        assertTrue(BirthDate(2027, 1, 1).ageOn(BirthDate(2026, 11, 29)) < 0)
        assertEquals(7, BirthDate(2018, 12, 1).ageOn(BirthDate(2026, 11, 29)))
    }
    @Test fun formatsTheSelectedDateWithoutTimezoneConversion() {
        assertEquals("01.06.2018", BirthDate(2018, 6, 1).formatted)
    }
}
