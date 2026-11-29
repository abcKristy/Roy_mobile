package com.example.roy.presentation.onboarding

import androidx.compose.runtime.Immutable
import androidx.lifecycle.SavedStateHandle
import com.example.roy.presentation.core.BaseViewModel

private const val StepKey = "onboarding_step"
private const val CompletedKey = "onboarding_completed"
private const val LastStep = 2

@Immutable
internal data class OnboardingViewState(
    val step: Int = 0,
    val hasCompleted: Boolean = false,
)

internal sealed class OnboardingViewEvent {
    data object OnNext : OnboardingViewEvent()
    data object OnBack : OnboardingViewEvent()
    data object OnSkip : OnboardingViewEvent()
}

internal class OnboardingViewModel(
    private val store: OnboardingStore,
    private val savedState: SavedStateHandle = SavedStateHandle(),
) : BaseViewModel<OnboardingViewState, OnboardingViewEvent, Nothing>(
    OnboardingViewState(
        step = (savedState.get<Int>(StepKey) ?: 0).coerceIn(0, LastStep),
        hasCompleted = savedState.get<Boolean>(CompletedKey) == true ||
            runCatching { store.hasCompletedOnboarding() }.getOrDefault(false),
    ),
) {
    override fun handleEvent(event: OnboardingViewEvent) {
        if (viewState.value.hasCompleted) return
        when (event) {
            OnboardingViewEvent.OnNext -> onNext()
            OnboardingViewEvent.OnBack -> onBack()
            OnboardingViewEvent.OnSkip -> onComplete()
        }
    }

    private fun onNext() {
        val currentStep = viewState.value.step
        if (currentStep == LastStep) onComplete() else setStep(currentStep + 1)
    }

    private fun onBack() {
        setStep((viewState.value.step - 1).coerceAtLeast(0))
    }

    private fun setStep(step: Int) {
        savedState[StepKey] = step
        updateState { it.copy(step = step) }
    }

    private fun onComplete() {
        // Introduction persistence must never prevent access to the application.
        // If storage fails, a fresh launch can offer the introduction again.
        runCatching { store.completeOnboarding() }
        savedState[CompletedKey] = true
        updateState { it.copy(hasCompleted = true) }
    }
}
