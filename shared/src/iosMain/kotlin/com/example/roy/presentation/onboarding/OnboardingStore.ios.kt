package com.example.roy.presentation.onboarding

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.Foundation.NSUserDefaults

@Composable
internal actual fun rememberOnboardingStore(): OnboardingStore = remember {
    val preferences = NSUserDefaults.standardUserDefaults
    object : OnboardingStore {
        override fun hasCompletedOnboarding() = preferences.boolForKey("has_completed_onboarding")
        override fun completeOnboarding() {
            preferences.setBool(true, forKey = "has_completed_onboarding")
        }
    }
}
