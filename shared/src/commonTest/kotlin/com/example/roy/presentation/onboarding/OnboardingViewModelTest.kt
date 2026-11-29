package com.example.roy.presentation.onboarding

import androidx.lifecycle.SavedStateHandle
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class OnboardingViewModelTest {
    @Test
    fun nextAndBackKeepIntroductionIncompleteUntilLastStep() {
        val store = TestOnboardingStore()
        val model = OnboardingViewModel(store)
        model.handleEvent(OnboardingViewEvent.OnBack)
        assertEquals(0, model.viewState.value.step)
        model.handleEvent(OnboardingViewEvent.OnNext)
        model.handleEvent(OnboardingViewEvent.OnNext)
        assertEquals(2, model.viewState.value.step)
        assertEquals(0, store.writes)
        model.handleEvent(OnboardingViewEvent.OnBack)
        assertEquals(1, model.viewState.value.step)
        assertFalse(model.viewState.value.hasCompleted)
        model.handleEvent(OnboardingViewEvent.OnNext)
        model.handleEvent(OnboardingViewEvent.OnNext)
        assertTrue(model.viewState.value.hasCompleted)
        assertTrue(store.completed)
        assertEquals(1, store.writes)
    }

    @Test
    fun skipCompletesIntroductionAndRepeatedEventsDoNotWriteAgain() {
        val store = TestOnboardingStore()
        val model = OnboardingViewModel(store)
        model.handleEvent(OnboardingViewEvent.OnSkip)
        model.handleEvent(OnboardingViewEvent.OnSkip)
        model.handleEvent(OnboardingViewEvent.OnNext)
        model.handleEvent(OnboardingViewEvent.OnBack)
        assertTrue(model.viewState.value.hasCompleted)
        assertEquals(1, store.writes)
        assertTrue(OnboardingViewModel(store).viewState.value.hasCompleted)
    }

    @Test
    fun restoredStepAndCompletionSurviveRecreation() {
        val store = TestOnboardingStore()
        val savedState = SavedStateHandle()
        val original = OnboardingViewModel(store, savedState)
        original.handleEvent(OnboardingViewEvent.OnNext)
        val recreated = OnboardingViewModel(store, savedState)
        assertEquals(1, recreated.viewState.value.step)
        recreated.handleEvent(OnboardingViewEvent.OnSkip)
        store.completed = false
        assertTrue(OnboardingViewModel(store, savedState).viewState.value.hasCompleted)
        assertEquals(1, store.writes)
    }

    @Test
    fun failedPersistenceDoesNotTrapUserAndNextLaunchCanRetry() {
        val store = TestOnboardingStore(failsWrites = true)
        val model = OnboardingViewModel(store)
        model.handleEvent(OnboardingViewEvent.OnSkip)
        assertTrue(model.viewState.value.hasCompleted)
        model.handleEvent(OnboardingViewEvent.OnSkip)
        assertEquals(1, store.writes)
        assertFalse(OnboardingViewModel(store).viewState.value.hasCompleted)
    }

    @Test
    fun failedReadStillAllowsIntroductionAndCompletion() {
        val store = object : OnboardingStore {
            override fun hasCompletedOnboarding(): Boolean = error("Storage unavailable")
            override fun completeOnboarding() = Unit
        }
        val model = OnboardingViewModel(store)
        assertFalse(model.viewState.value.hasCompleted)
        model.handleEvent(OnboardingViewEvent.OnSkip)
        assertTrue(model.viewState.value.hasCompleted)
    }
}

private class TestOnboardingStore(private val failsWrites: Boolean = false) : OnboardingStore {
    var completed = false
    var writes = 0
    override fun hasCompletedOnboarding() = completed
    override fun completeOnboarding() {
        writes++
        check(!failsWrites) { "Storage unavailable" }
        completed = true
    }
}
