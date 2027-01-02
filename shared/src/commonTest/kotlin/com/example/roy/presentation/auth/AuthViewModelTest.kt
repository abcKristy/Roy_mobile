package com.example.roy.presentation.auth

import com.example.roy.domain.auth.AuthCredentials
import com.example.roy.domain.auth.AuthMode
import com.example.roy.domain.auth.AuthResult
import com.example.roy.domain.auth.SessionCoordinator
import com.example.roy.domain.auth.SessionStatus
import com.example.roy.domain.auth.SessionTestRepository
import com.example.roy.domain.auth.SessionTestStore
import com.example.roy.domain.auth.ValidateAuthInput
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import com.example.roy.domain.auth.PrivacyPolicy
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {
    @Test
    fun returningFromReaderRefreshesVersionAndInvalidatesOnlyChangedConsent() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val fixture = SessionTestRepository()
            val initial = fixture.privacyPolicy().value
            var policy = initial
            val repository = object : com.example.roy.domain.auth.AuthRepository by fixture {
                override suspend fun privacyPolicy() = AuthResult.Success(policy)
            }
            val session = SessionCoordinator(repository, SessionTestStore())
            session.restore()
            val model = AuthViewModel(AuthMode.Register, session, ValidateAuthInput())
            runCurrent()
            model.handleEvent(AuthViewEvent.OnDisplayNameChanged("Reader user"))
            model.handleEvent(AuthViewEvent.OnPhoneChanged("+79990000123"))
            model.handleEvent(AuthViewEvent.OnConsentChanged(true))
            model.handleEvent(AuthViewEvent.OnRetryPolicy)
            assertTrue(model.viewState.value.isPolicyLoading)
            runCurrent()
            assertEquals(initial.version, model.viewState.value.acceptedPrivacyPolicyVersion)
            policy = PrivacyPolicy("new-version", initial.publishedAt, initial.url)
            model.handleEvent(AuthViewEvent.OnRetryPolicy)
            assertTrue(model.viewState.value.isPolicyLoading)
            runCurrent()
            assertEquals("new-version", model.viewState.value.policy?.version)
            assertNull(model.viewState.value.acceptedPrivacyPolicyVersion)
            assertEquals("Reader user", model.viewState.value.displayName)
            assertEquals("+79990000123", model.viewState.value.phone)
        } finally { Dispatchers.resetMain() }
    }

    @Test
    fun rapidSubmitEventsStartOneServerRequest() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val fixture = SessionTestRepository()
            val complete = CompletableDeferred<Unit>()
            var loginCalls = 0
            val repository = object : com.example.roy.domain.auth.AuthRepository by fixture {
                override suspend fun login(credentials: AuthCredentials.Login): AuthResult.Success<com.example.roy.domain.auth.AuthSession> {
                    loginCalls++
                    complete.await()
                    return AuthResult.Success(fixture.first)
                }
            }
            val session = SessionCoordinator(repository, SessionTestStore())
            session.restore()
            val model = AuthViewModel(AuthMode.Login, session, ValidateAuthInput())
            model.handleEvent(AuthViewEvent.OnPhoneChanged("+79991234567"))
            model.handleEvent(AuthViewEvent.OnSubmit("fixture"))
            model.handleEvent(AuthViewEvent.OnSubmit("fixture"))
            runCurrent()
            assertEquals(1, loginCalls)
            complete.complete(Unit)
            runCurrent()
            assertIs<SessionStatus.Active>(session.state.value)
        } finally {
            Dispatchers.resetMain()
        }
    }
    @Test
    fun cancellingDatePickerKeepsCommittedBirthdayAndReopeningDropsDraft() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val session = SessionCoordinator(SessionTestRepository(), SessionTestStore())
            session.restore()
            val model = AuthViewModel(AuthMode.Register, session, ValidateAuthInput())
            runCurrent()
            val first = BirthDate(2002, 5, 14)
            model.handleEvent(AuthViewEvent.OnBirthDatePickerOpened)
            model.handleEvent(AuthViewEvent.OnBirthDateDraftChanged(first))
            model.handleEvent(AuthViewEvent.OnBirthDateConfirmed)
            assertEquals(first, model.viewState.value.birthDate)
            assertEquals(false, model.viewState.value.isBirthDatePickerVisible)
            model.handleEvent(AuthViewEvent.OnBirthDatePickerOpened)
            model.handleEvent(AuthViewEvent.OnBirthDateDraftChanged(BirthDate(2018, 6, 1)))
            model.handleEvent(AuthViewEvent.OnBirthDatePickerDismissed)
            assertEquals(first, model.viewState.value.birthDate)
            model.handleEvent(AuthViewEvent.OnBirthDatePickerOpened)
            assertEquals(first, model.viewState.value.birthDateDraft)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun registrationRejectsInvalidAndUnderageDatesAndSubmitsOnlyFullYears() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val fixture = SessionTestRepository()
            var submitted: AuthCredentials.Register? = null
            val repository = object : com.example.roy.domain.auth.AuthRepository by fixture {
                override suspend fun register(credentials: AuthCredentials.Register): AuthResult.Success<com.example.roy.domain.auth.AuthSession> {
                    submitted = credentials
                    return AuthResult.Success(fixture.first)
                }
            }
            val session = SessionCoordinator(repository, SessionTestStore())
            session.restore()
            assertIs<SessionStatus.Guest>(session.state.value)
            val model = AuthViewModel(AuthMode.Register, session, ValidateAuthInput())
            runCurrent()
            model.handleEvent(AuthViewEvent.OnDisplayNameChanged("Fixture"))
            model.handleEvent(AuthViewEvent.OnPhoneChanged("+79991234567"))
            model.handleEvent(AuthViewEvent.OnConsentChanged(true))
            val today = currentBirthDate()
            model.handleEvent(AuthViewEvent.OnBirthDateDraftChanged(today.copy(year = today.year - 11)))
            model.handleEvent(AuthViewEvent.OnBirthDateConfirmed)
            model.handleEvent(AuthViewEvent.OnSubmit("password"))
            runCurrent()
            assertEquals(null, submitted)
            assertEquals(com.example.roy.domain.auth.AuthFieldError.InvalidAge,
                model.viewState.value.fieldErrors[com.example.roy.domain.auth.AuthField.AgeYears])
            model.handleEvent(AuthViewEvent.OnBirthDateInputChanged("31.02.1999"))
            assertEquals(null, model.viewState.value.birthDate)
            model.handleEvent(AuthViewEvent.OnSubmit("password"))
            runCurrent()
            assertEquals(null, submitted)
            val adult = today.copy(year = today.year - 20).coerceDay()
            model.handleEvent(AuthViewEvent.OnBirthDateInputChanged(adult.formatted))
            assertEquals(adult, model.viewState.value.birthDate)
            assertTrue(model.viewState.value.fieldErrors.isEmpty())
            model.handleEvent(AuthViewEvent.OnSubmit("password"))
            runCurrent()
            assertEquals(20, submitted?.ageYears)
        } finally {
            Dispatchers.resetMain()
        }
    }

}
