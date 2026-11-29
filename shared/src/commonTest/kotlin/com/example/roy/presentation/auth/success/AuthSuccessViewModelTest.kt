package com.example.roy.presentation.auth.success

import com.example.roy.domain.meetings.NearbyMeetingPage
import com.example.roy.domain.meetings.NearbyMeetingRepository
import com.example.roy.domain.map.Position
import com.example.roy.domain.auth.AuthResult
import com.example.roy.domain.auth.AuthError
import com.example.roy.domain.auth.AuthErrorCode
import kotlinx.coroutines.CompletableDeferred
import kotlin.test.assertFalse
import com.example.roy.domain.auth.AuthCredentials
import com.example.roy.domain.auth.SessionCoordinator
import com.example.roy.domain.auth.SessionStatus
import com.example.roy.domain.auth.SessionTestRepository
import com.example.roy.domain.auth.SessionTestStore
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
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
class AuthSuccessViewModelTest {
    @Test
    fun welcomesTheAuthenticatedCachedUserWithoutAnotherNetworkRequest() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = SessionTestRepository()
            val session = SessionCoordinator(repository, SessionTestStore())
            session.restore()
            session.authenticate(AuthCredentials.Login("+123", "fixture"))
            val scope = assertIs<SessionStatus.Active>(session.state.value).scopeId
            val model = AuthSuccessViewModel(session, scope, emptyFeed, center)
            runCurrent()
            assertEquals("Анна", model.viewState.value.displayName)
            assertEquals(0, repository.profileReads)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun staleScopeDoesNotExposeTheCurrentAccountName() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = SessionTestRepository()
            val session = SessionCoordinator(repository, SessionTestStore())
            session.restore()
            session.authenticate(AuthCredentials.Login("+123", "fixture"))
            val scope = assertIs<SessionStatus.Active>(session.state.value).scopeId
            val model = AuthSuccessViewModel(session, scope + 1, emptyFeed, center)
            runCurrent()
            assertNull(model.viewState.value.displayName)
            assertEquals(0, repository.profileReads)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun rapidContinueAndBackEventsProduceOneContinuationWithoutWaitingForAnimation() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val session = SessionCoordinator(SessionTestRepository(), SessionTestStore())
            session.restore()
            session.authenticate(AuthCredentials.Login("+123", "fixture"))
            val scope = assertIs<SessionStatus.Active>(session.state.value).scopeId
            val model = AuthSuccessViewModel(session, scope, emptyFeed, center)
            val actions = mutableListOf<AuthSuccessViewAction>()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                model.viewAction.collect { actions.add(it) }
            }
            model.handleEvent(AuthSuccessViewEvent.OnContinue)
            model.handleEvent(AuthSuccessViewEvent.OnContinue)
            model.handleEvent(AuthSuccessViewEvent.OnAnimationFinished)
            model.handleEvent(AuthSuccessViewEvent.OnContinue)
            runCurrent()
            assertEquals(listOf<AuthSuccessViewAction>(AuthSuccessViewAction.Continue), actions)
            assertTrue(model.viewState.value.hasContinued)
            assertTrue(model.viewState.value.hasAnimationFinished)
        } finally {
            Dispatchers.resetMain()
        }
    }
    @Test
    fun loadingCoalescesRetriesAndFailureCanRecoverToEmptyWithoutBlockingContinue() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val session = SessionCoordinator(SessionTestRepository(), SessionTestStore())
            session.restore()
            session.authenticate(AuthCredentials.Login("+123", "fixture"))
            val scope = assertIs<SessionStatus.Active>(session.state.value).scopeId
            val first = CompletableDeferred<AuthResult<NearbyMeetingPage>>()
            var calls = 0
            val repository = NearbyMeetingRepository { position, _ ->
                assertEquals(center, position)
                calls++
                if (calls == 1) first.await() else AuthResult.Success(NearbyMeetingPage(emptyList(), false))
            }
            val model = AuthSuccessViewModel(session, scope, repository, center)
            runCurrent()
            assertTrue(model.viewState.value.isLoadingMeetings)
            model.handleEvent(AuthSuccessViewEvent.OnRetry)
            runCurrent()
            assertEquals(1, calls)
            first.complete(AuthResult.Failure(AuthError(AuthErrorCode.Network)))
            runCurrent()
            assertTrue(model.viewState.value.hasMeetingsError)
            assertFalse(model.viewState.value.isLoadingMeetings)
            model.handleEvent(AuthSuccessViewEvent.OnRetry)
            runCurrent()
            assertEquals(2, calls)
            assertFalse(model.viewState.value.hasMeetingsError)
            assertTrue(model.viewState.value.meetings.isEmpty())
        } finally { Dispatchers.resetMain() }
    }

    @Test
    fun logoutClearsIdentityAndCancelsTheInFlightFeed() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val auth = SessionTestRepository().apply { revoke = { AuthResult.Success(Unit) } }
            val session = SessionCoordinator(auth, SessionTestStore())
            session.restore()
            session.authenticate(AuthCredentials.Login("+123", "fixture"))
            val scope = assertIs<SessionStatus.Active>(session.state.value).scopeId
            val pending = CompletableDeferred<AuthResult<NearbyMeetingPage>>()
            val model = AuthSuccessViewModel(session, scope, NearbyMeetingRepository { _, _ -> pending.await() }, center)
            runCurrent()
            assertEquals("Анна", model.viewState.value.displayName)
            session.logout(scope)
            runCurrent()
            pending.complete(AuthResult.Success(NearbyMeetingPage(emptyList(), true)))
            runCurrent()
            assertNull(model.viewState.value.displayName)
            assertTrue(model.viewState.value.meetings.isEmpty())
            assertFalse(model.viewState.value.hasMoreMeetings)
        } finally { Dispatchers.resetMain() }
    }

    private val center = Position(55.75, 37.61)
    private val emptyFeed = NearbyMeetingRepository { _, _ -> AuthResult.Success(NearbyMeetingPage(emptyList(), false)) }

    @Test
    fun changedLocationContextDiscardsOldDistancesAndIgnoresUncancelledOldResult() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val session = SessionCoordinator(SessionTestRepository(), SessionTestStore())
            session.restore()
            session.authenticate(AuthCredentials.Login("+123", "fixture"))
            val scope = assertIs<SessionStatus.Active>(session.state.value).scopeId
            val first = CompletableDeferred<AuthResult<NearbyMeetingPage>>()
            val requested = mutableListOf<Position>()
            val repository = NearbyMeetingRepository { position, _ ->
                requested.add(position)
                if (requested.size == 1) kotlinx.coroutines.withContext(kotlinx.coroutines.NonCancellable) { first.await() }
                else AuthResult.Success(NearbyMeetingPage(emptyList(), false))
            }
            val model = AuthSuccessViewModel(session, scope, repository, center)
            runCurrent()
            val changed = AuthSuccessMeetingContext(Position(56.0, 38.0), isUsingMapCenter = false)
            model.handleEvent(AuthSuccessViewEvent.OnContextChanged(changed))
            runCurrent()
            assertEquals(changed, model.viewState.value.meetingContext)
            assertEquals(listOf(center, changed.center), requested)
            assertFalse(model.viewState.value.hasMeetingsError)
            first.complete(AuthResult.Failure(AuthError(AuthErrorCode.Network)))
            runCurrent()
            assertFalse(model.viewState.value.hasMeetingsError)
            assertFalse(model.viewState.value.isLoadingMeetings)
            assertTrue(model.viewState.value.meetings.isEmpty())
        } finally { Dispatchers.resetMain() }
    }

}
