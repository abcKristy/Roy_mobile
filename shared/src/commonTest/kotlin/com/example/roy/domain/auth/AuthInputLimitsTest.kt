package com.example.roy.domain.auth

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AuthInputLimitsTest {
    @Test
    fun countsCodePointsForTypedAndPastedSupplementaryCharacters() {
        assertTrue("🔐".repeat(16).fitsCodePointLimit(AuthInputLimits.Password))
        assertFalse(("🔐".repeat(16) + "x").fitsCodePointLimit(AuthInputLimits.Password))
        assertTrue("a".repeat(80).fitsCodePointLimit(AuthInputLimits.DisplayName))
        assertFalse("a".repeat(81).fitsCodePointLimit(AuthInputLimits.DisplayName))
        assertTrue("".fitsCodePointLimit(AuthInputLimits.Password))
    }
}
