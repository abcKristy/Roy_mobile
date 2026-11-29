package com.example.roy.presentation.onboarding

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.backhandler.BackHandler
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel

/** Returns true while the introduction owns the app content. */
@Composable
internal fun OnboardingGate(): Boolean {
    val store = rememberOnboardingStore()
    val model = viewModel { OnboardingViewModel(store, createSavedStateHandle()) }
    val state by model.viewState.collectAsStateWithLifecycle()
    if (state.hasCompleted) return false
    OnboardingScreen(model, state)
    return true
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun OnboardingScreen(model: OnboardingViewModel, state: OnboardingViewState) {
    val eventHandler: (OnboardingViewEvent) -> Unit = model::handleEvent
    BackHandler(enabled = state.step > 0) { eventHandler(OnboardingViewEvent.OnBack) }
    OnboardingView(viewState = state, eventHandler = eventHandler)
}
