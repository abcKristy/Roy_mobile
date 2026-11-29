package com.example.roy.presentation.auth.registrationSuccess

internal data class RegistrationSuccessViewState(
    val displayName: String = "",
    val phone: String = "",
    val birthDateLabel: String = "",
    val isContinuing: Boolean = false,
    val isProtectedContinuation: Boolean = false,
)
