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
    @Test
    fun restoredOverlongTextCanKeepSelectionAndShrinkUntilWithinLimit() {
        val restored = "a".repeat(20)
        assertTrue(restored.canReplaceInput(restored, 16))
        assertTrue("a".repeat(19).canReplaceInput(restored, 16))
        assertTrue("a".repeat(16).canReplaceInput("a".repeat(17), 16))
        assertFalse("a".repeat(17).canReplaceInput("a".repeat(16), 16))
        assertFalse((restored + "b").canReplaceInput(restored, 16))
        assertFalse(("b" + restored.drop(1)).canReplaceInput(restored, 16))
    }

    @Test
    fun shorteningUsesCodePointsRatherThanUtf16Units() {
        val restored = "🔐".repeat(18)
        assertTrue(("🔐".repeat(16) + "x").canReplaceInput(restored, 16))
        assertFalse("x".repeat(18).canReplaceInput(restored, 16))
        assertFalse("x".repeat(19).canReplaceInput(restored, 16))
        assertTrue("🔐".repeat(16).canReplaceInput("x".repeat(17), 16))
    }

    @Test
    fun ordinaryEditsAndEmptyDeletionRemainAcceptedWithinLimit() {
        assertTrue("".canReplaceInput("a".repeat(20), 16))
        assertTrue("replacement".canReplaceInput("previous", 16))
        assertTrue("🔐".repeat(16).canReplaceInput("", 16))
        assertFalse("🔐".repeat(17).canReplaceInput("", 16))
    }
}
