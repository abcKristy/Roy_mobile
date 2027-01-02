package com.example.roy.presentation.onboarding

import androidx.lifecycle.SavedStateHandle
import com.example.roy.domain.location.LocationPermission
import com.example.roy.presentation.media.MediaAuthorization
import com.example.roy.presentation.media.MediaPermission
import com.example.roy.push.PushAuthorization
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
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
        assertEquals(3, model.viewState.value.step)
        assertFalse(model.viewState.value.hasCompleted)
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
        model.handleEvent(OnboardingViewEvent.OnSkip)
        assertTrue(model.viewState.value.hasCompleted)
    }

    @Test
    fun skippingIntroductionShowsOptionalPermissionsWithoutCompleting() {
        val store = TestOnboardingStore()
        val model = OnboardingViewModel(store)
        model.handleEvent(OnboardingViewEvent.OnSkip)
        assertEquals(3, model.viewState.value.step)
        assertFalse(model.viewState.value.hasCompleted)
        assertEquals(0, store.writes)
        model.handleEvent(OnboardingViewEvent.OnSkip)
        assertTrue(model.viewState.value.hasCompleted)
        assertEquals(1, store.writes)
    }

    @Test
    fun deniedLocationDoesNotRepeatOnResumeOrRecreationAndCanBeSkipped() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val store = TestOnboardingStore()
            val savedState = SavedStateHandle()
            val model = OnboardingViewModel(store, savedState)
            val actions = mutableListOf<OnboardingViewAction>()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { model.viewAction.collect { actions += it } }
            model.handleEvent(OnboardingViewEvent.OnLocationPermission)
            model.handleEvent(OnboardingViewEvent.OnSkip)
            runCurrent()
            assertTrue(actions.isEmpty())
            model.handleEvent(OnboardingViewEvent.OnLocationPermission)
            model.handleEvent(OnboardingViewEvent.OnLocationPermission)
            model.handleEvent(OnboardingViewEvent.OnSkip)
            runCurrent()
            assertEquals(listOf<OnboardingViewAction>(OnboardingViewAction.RequestLocation), actions)
            assertFalse(model.viewState.value.hasCompleted)
            model.handleEvent(OnboardingViewEvent.OnLocationFinished(LocationPermission.Denied))
            model.handleEvent(OnboardingViewEvent.OnLocationStatus(LocationPermission.Denied))
            model.handleEvent(OnboardingViewEvent.OnBack)
            model.handleEvent(OnboardingViewEvent.OnNext)
            runCurrent()
            assertEquals(1, actions.size)
            val recreated = OnboardingViewModel(store, savedState)
            val restoredActions = mutableListOf<OnboardingViewAction>()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { recreated.viewAction.collect { restoredActions += it } }
            recreated.handleEvent(OnboardingViewEvent.OnLocationStatus(LocationPermission.NotAsked))
            runCurrent()
            assertTrue(restoredActions.isEmpty())
            assertEquals(LocationPermission.Denied, recreated.viewState.value.locationPermission)
            recreated.handleEvent(OnboardingViewEvent.OnLocationPermission)
            runCurrent()
            assertEquals(listOf<OnboardingViewAction>(OnboardingViewAction.OpenLocationSettings), restoredActions)
            recreated.handleEvent(OnboardingViewEvent.OnSkip)
            assertTrue(recreated.viewState.value.hasCompleted)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun pushRequestDisablesRepeatedTapsAndDenialStillAllowsCompletion() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val model = OnboardingViewModel(TestOnboardingStore())
            val actions = mutableListOf<OnboardingViewAction>()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { model.viewAction.collect { actions += it } }
            model.handleEvent(OnboardingViewEvent.OnSkip)
            model.handleEvent(OnboardingViewEvent.OnPushStatus(PushAuthorization.NotAsked, false))
            model.handleEvent(OnboardingViewEvent.OnPushPermission)
            model.handleEvent(OnboardingViewEvent.OnPushPermission)
            model.handleEvent(OnboardingViewEvent.OnLocationPermission)
            runCurrent()
            assertEquals(listOf<OnboardingViewAction>(OnboardingViewAction.RequestPush), actions)
            assertTrue(model.viewState.value.isPermissionRequesting)
            model.handleEvent(OnboardingViewEvent.OnPushStatus(PushAuthorization.Denied, false))
            assertFalse(model.viewState.value.isPermissionRequesting)
            model.handleEvent(OnboardingViewEvent.OnNext)
            assertTrue(model.viewState.value.hasCompleted)
            runCurrent()
            assertEquals(1, actions.size)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun cameraAndGalleryStayIndependentOnRequestAndAfterReturningFromSettings() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val store = TestOnboardingStore()
            val model = OnboardingViewModel(store)
            val actions = mutableListOf<OnboardingViewAction>()
            backgroundScope.launch { model.viewAction.collect { actions += it } }
            model.handleEvent(OnboardingViewEvent.OnSkip)
            model.handleEvent(OnboardingViewEvent.OnMediaStatus(mapOf(MediaPermission.Camera to MediaAuthorization.Allowed)))
            model.handleEvent(OnboardingViewEvent.OnMediaPermission(MediaPermission.Camera))
            model.handleEvent(OnboardingViewEvent.OnMediaPermission(MediaPermission.Gallery))
            model.handleEvent(OnboardingViewEvent.OnMediaPermission(MediaPermission.Gallery))
            runCurrent()
            assertEquals(listOf<OnboardingViewAction>(OnboardingViewAction.RequestMedia(MediaPermission.Gallery)), actions)
            assertTrue(model.viewState.value.isPermissionRequesting)

            val afterSettings = mapOf(MediaPermission.Camera to MediaAuthorization.Denied, MediaPermission.Gallery to MediaAuthorization.Allowed)
            model.handleEvent(OnboardingViewEvent.OnMediaStatus(afterSettings, finished = MediaPermission.Gallery))
            assertEquals(afterSettings, model.viewState.value.mediaAuthorizations)
            assertFalse(model.viewState.value.isPermissionRequesting)
            model.handleEvent(OnboardingViewEvent.OnMediaPermission(MediaPermission.Camera))
            runCurrent()
            assertEquals(OnboardingViewAction.OpenMediaSettings, actions.last())
            model.handleEvent(OnboardingViewEvent.OnNext)
            assertTrue(store.completed)
        } finally {
            Dispatchers.resetMain()
        }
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
