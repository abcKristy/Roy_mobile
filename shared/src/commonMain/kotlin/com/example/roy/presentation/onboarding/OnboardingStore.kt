package com.example.roy.presentation.onboarding

import androidx.compose.runtime.Composable

internal interface OnboardingStore {
    fun hasCompletedOnboarding(): Boolean
    fun completeOnboarding()
}

@Composable
internal expect fun rememberOnboardingStore(): OnboardingStore
