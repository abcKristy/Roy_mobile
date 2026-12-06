package com.example.roy.presentation.profile

import com.example.roy.domain.auth.AuthUser
import kotlin.time.Instant
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ProfileInputLimitsTest {
    @Test
    fun passwordChangeRequiresNewMinimumAndBothMaximums() {
        val state = ProfileViewState(user = AuthUser("id", "Name", null, "+79000000000", 20, null, Instant.parse("2026-01-01T00:00:00Z")),
            currentPassword = "old", newPassword = "🔐".repeat(16))
        assertTrue(state.canChangePassword)
        assertFalse(state.copy(newPassword = "short").canChangePassword)
        assertFalse(state.copy(newPassword = "x".repeat(17)).canChangePassword)
        assertFalse(state.copy(currentPassword = "x".repeat(17)).canChangePassword)
        assertTrue(state.copy(deletionPassword = "x".repeat(16)).canDelete)
        assertFalse(state.copy(deletionPassword = "x".repeat(17)).canDelete)
    }
}
