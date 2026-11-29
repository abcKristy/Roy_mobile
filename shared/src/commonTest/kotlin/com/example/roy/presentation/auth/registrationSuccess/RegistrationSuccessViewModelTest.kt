package com.example.roy.presentation.auth.registrationSuccess

import com.example.roy.domain.auth.AuthResult
import com.example.roy.domain.auth.AuthCredentials
import com.example.roy.domain.auth.SessionCoordinator
import com.example.roy.domain.auth.SessionStatus
import com.example.roy.domain.auth.SessionTestRepository
import com.example.roy.domain.auth.SessionTestStore
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class RegistrationSuccessViewModelTest {
    @Test
    fun cachedIdentityAndRapidContinueBackProduceOneContinuation() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = SessionTestRepository()
            val session = SessionCoordinator(repository, SessionTestStore())
            session.restore()
            session.authenticate(AuthCredentials.Login("+123", "fixture"))
            val scope = assertIs<SessionStatus.Active>(session.state.value).scopeId
            val model = RegistrationSuccessViewModel(scope, session, birthDateLabel = "14.05.2002")
            assertEquals("", model.viewState.value.birthDateLabel)
            val actions = mutableListOf<RegistrationSuccessViewAction>()
            backgroundScope.launch { model.viewAction.collect { actions += it } }
            runCurrent()
            assertEquals(repository.user.displayName, model.viewState.value.displayName)
            assertEquals(repository.user.phone, model.viewState.value.phone)
            assertEquals("14.05.2002", model.viewState.value.birthDateLabel)
            assertEquals(0, repository.profileReads)
            model.handleEvent(RegistrationSuccessViewEvent.OnContinue)
            model.handleEvent(RegistrationSuccessViewEvent.OnBack)
            model.handleEvent(RegistrationSuccessViewEvent.OnContinue)
            runCurrent()
            assertEquals(listOf<RegistrationSuccessViewAction>(RegistrationSuccessViewAction.OpenNextScreen), actions)
            assertTrue(model.viewState.value.isContinuing)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun staleScopeNeverDisplaysAnotherAccountsIdentityOrContinues() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val session = SessionCoordinator(SessionTestRepository().apply { revoke = { AuthResult.Success(Unit) } }, SessionTestStore())
            session.restore()
            session.authenticate(AuthCredentials.Login("+123", "fixture"))
            val scope = assertIs<SessionStatus.Active>(session.state.value).scopeId
            val model = RegistrationSuccessViewModel(scope - 1, session, birthDateLabel = "14.05.2002")
            val actions = mutableListOf<RegistrationSuccessViewAction>()
            backgroundScope.launch { model.viewAction.collect { actions += it } }
            runCurrent()
            model.handleEvent(RegistrationSuccessViewEvent.OnContinue)
            runCurrent()
            assertEquals("", model.viewState.value.displayName)
            assertEquals("", model.viewState.value.phone)
            assertEquals("", model.viewState.value.birthDateLabel)
            assertEquals(listOf<RegistrationSuccessViewAction>(RegistrationSuccessViewAction.CloseScreen), actions)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun accountChangeAfterLoadingClosesWithoutContinuing() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val session = SessionCoordinator(SessionTestRepository().apply { revoke = { AuthResult.Success(Unit) } }, SessionTestStore())
            session.restore()
            session.authenticate(AuthCredentials.Login("+123", "fixture"))
            val scope = assertIs<SessionStatus.Active>(session.state.value).scopeId
            val model = RegistrationSuccessViewModel(scope, session, birthDateLabel = "14.05.2002")
            assertEquals("", model.viewState.value.birthDateLabel)
            val actions = mutableListOf<RegistrationSuccessViewAction>()
            backgroundScope.launch { model.viewAction.collect { actions += it } }
            runCurrent()
            assertEquals("14.05.2002", model.viewState.value.birthDateLabel)
            session.logout(scope)
            model.handleEvent(RegistrationSuccessViewEvent.OnContinue)
            runCurrent()
            assertEquals("", model.viewState.value.birthDateLabel)
            assertEquals(listOf<RegistrationSuccessViewAction>(RegistrationSuccessViewAction.CloseScreen), actions)
        } finally {
            Dispatchers.resetMain()
        }
    }
}
