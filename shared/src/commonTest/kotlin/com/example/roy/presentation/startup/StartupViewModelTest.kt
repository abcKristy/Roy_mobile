package com.example.roy.presentation.startup

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class StartupViewModelTest {
    @Test
    fun firstLaunchWaitsForCompletionEvenWhenSessionIsReady() {
        val store = FakeStore()
        val model = StartupViewModel(store)
        assertTrue(model.viewState.value.shouldShowStartup(isSessionRestoring = false))
        assertEquals(0, store.writes)
        model.handleEvent(StartupViewEvent.OnAnimationCompleted)
        assertFalse(model.viewState.value.shouldShowStartup(isSessionRestoring = false))
        assertEquals(1, store.writes)
        model.handleEvent(StartupViewEvent.OnAnimationCompleted)
        assertEquals(1, store.writes)
    }

    @Test
    fun completedAnimationStillWaitsForSessionRestore() {
        val model = StartupViewModel(FakeStore())
        model.handleEvent(StartupViewEvent.OnAnimationCompleted)
        assertTrue(model.viewState.value.shouldShowStartup(isSessionRestoring = true))
        assertFalse(model.viewState.value.shouldShowStartup(isSessionRestoring = false))
    }

    @Test
    fun subsequentLaunchDoesNotWaitForAnotherPlayback() {
        val store = FakeStore(completed = true)
        val model = StartupViewModel(store)
        assertFalse(model.viewState.value.shouldShowStartup(isSessionRestoring = false))
        assertTrue(model.viewState.value.shouldShowStartup(isSessionRestoring = true))
        model.handleEvent(StartupViewEvent.OnAnimationCompleted)
        assertEquals(0, store.writes)
    }

    @Test
    fun interruptedLaunchDoesNotPersistPrematurely() {
        val store = FakeStore()
        StartupViewModel(store)
        val relaunched = StartupViewModel(store)
        assertEquals(0, store.writes)
        assertTrue(relaunched.viewState.value.isBlocking)
    }

    @Test
    fun animationFailureUnblocksWithoutMarkingIntroductionComplete() {
        val store = FakeStore()
        val model = StartupViewModel(store)
        model.handleEvent(StartupViewEvent.OnAnimationFailed)
        assertFalse(model.viewState.value.shouldShowStartup(isSessionRestoring = false))
        assertTrue(model.viewState.value.shouldShowStartup(isSessionRestoring = true))
        assertEquals(0, store.writes)
        assertTrue(StartupViewModel(store).viewState.value.isBlocking)
    }

    private class FakeStore(var completed: Boolean = false) : FirstLaunchStore {
        var writes = 0
        override fun hasCompletedLoading() = completed
        override fun completeLoading() {
            completed = true
            writes++
        }
    }
}
