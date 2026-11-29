package com.example.roy.presentation.onboarding

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

@Composable
internal actual fun rememberOnboardingStore(): OnboardingStore {
    val context = LocalContext.current.applicationContext
    return remember(context) {
        val preferences = context.getSharedPreferences("roy_onboarding", Context.MODE_PRIVATE)
        object : OnboardingStore {
            override fun hasCompletedOnboarding() = preferences.getBoolean("has_completed_onboarding", false)
            override fun completeOnboarding() {
                preferences.edit().putBoolean("has_completed_onboarding", true).apply()
            }
        }
    }
}
