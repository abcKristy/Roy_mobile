package com.example.roy.presentation.about

import com.example.roy.domain.auth.PrivacyPolicy
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class AboutViewModelTest {
    @Test
    fun legalNavigationUsesLatestPublishedPolicyAndStopsWhenPolicyIsRemoved() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val model = AboutViewModel("2.5 (42)")
            val actions = mutableListOf<AboutViewAction>()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { model.viewAction.collect { actions += it } }
            model.handleEvent(AboutViewEvent.OnLinkClicked(AboutLink.Privacy))
            runCurrent()
            assertTrue(actions.isEmpty())
            assertFalse(model.viewState.value.isPolicyAvailable)
            val policy = PrivacyPolicy("current", Instant.fromEpochSeconds(0), "https://example.test/privacy/current")
            model.handleEvent(AboutViewEvent.OnPolicyChanged(policy, false))
            model.handleEvent(AboutViewEvent.OnLinkClicked(AboutLink.Privacy))
            val newer = policy.copy(version = "newer", url = "https://example.test/privacy/newer")
            model.handleEvent(AboutViewEvent.OnPolicyChanged(newer, false))
            model.handleEvent(AboutViewEvent.OnLinkClicked(AboutLink.Terms))
            runCurrent()
            assertEquals(listOf<AboutViewAction>(
                AboutViewAction.OpenLegal(policy.url, policy.version, false),
                AboutViewAction.OpenLegal(newer.url, newer.version, true),
            ), actions)
            model.handleEvent(AboutViewEvent.OnPolicyChanged(null, false))
            model.handleEvent(AboutViewEvent.OnLinkClicked(AboutLink.Terms))
            runCurrent()
            assertEquals(2, actions.size)
            assertEquals("2.5 (42)", model.viewState.value.version)
        } finally { Dispatchers.resetMain() }
    }

    @Test
    fun contactAndProviderLinksUseApprovedDestinationsAndOpenFailureCanBeRetried() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val model = AboutViewModel(null)
            val actions = mutableListOf<AboutViewAction>()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { model.viewAction.collect { actions += it } }
            model.handleEvent(AboutViewEvent.OnOpenFailed)
            assertTrue(model.viewState.value.hasOpenError)
            listOf(AboutLink.Contact, AboutLink.OpenFreeMap, AboutLink.OpenMapTiles, AboutLink.OpenStreetMap)
                .forEach { model.handleEvent(AboutViewEvent.OnLinkClicked(it)) }
            runCurrent()
            assertEquals(listOf<AboutViewAction>(
                AboutViewAction.OpenUri("mailto:loluta2005@mail.ru"),
                AboutViewAction.OpenUri("https://openfreemap.org/"),
                AboutViewAction.OpenUri("https://openmaptiles.org/"),
                AboutViewAction.OpenUri("https://www.openstreetmap.org/copyright"),
            ), actions)
            assertFalse(model.viewState.value.hasOpenError)
            model.handleEvent(AboutViewEvent.OnPolicyChanged(null, true))
            model.handleEvent(AboutViewEvent.OnRefreshPolicy)
            runCurrent()
            assertEquals(4, actions.size)
        } finally { Dispatchers.resetMain() }
    }
}
