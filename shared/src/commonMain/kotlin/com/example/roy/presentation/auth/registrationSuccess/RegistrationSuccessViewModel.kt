package com.example.roy.presentation.auth.registrationSuccess

import androidx.lifecycle.viewModelScope
import com.example.roy.domain.auth.MobilePhoneNumber
import com.example.roy.domain.auth.SessionCoordinator
import com.example.roy.domain.auth.SessionStatus
import com.example.roy.presentation.core.BaseViewModel
import kotlinx.coroutines.launch

internal class RegistrationSuccessViewModel(
    private val scopeId: Long,
    private val session: SessionCoordinator,
    isProtectedContinuation: Boolean = false,
    birthDateLabel: String = "",
) : BaseViewModel<RegistrationSuccessViewState, RegistrationSuccessViewEvent, RegistrationSuccessViewAction>(
    RegistrationSuccessViewState(isContinuing = true, isProtectedContinuation = isProtectedContinuation),
) {
    private var isReady = false
    private var hasCompleted = false

    init {
        viewModelScope.launch {
            val user = session.cachedUser(scopeId)
            if (user == null) {
                closeUnavailableSession()
            } else {
                isReady = true
                updateState { it.copy(displayName = user.displayName, phone = MobilePhoneNumber.display(user.phone), birthDateLabel = birthDateLabel, isContinuing = false) }
            }
        }
    }

    private val sessionObserver = viewModelScope.launch {
        session.state.collect { status ->
            if (status != SessionStatus.Active(scopeId)) closeUnavailableSession()
        }
    }

    override fun handleEvent(event: RegistrationSuccessViewEvent) {
        when (event) {
            RegistrationSuccessViewEvent.OnContinue -> onContinue()
            RegistrationSuccessViewEvent.OnBack -> onBack()
        }
    }

    private fun onContinue() {
        completeRegistration()
    }

    private fun onBack() {
        completeRegistration()
    }

    private fun completeRegistration() {
        if (!isReady || hasCompleted) return
        hasCompleted = true
        updateState { it.copy(isContinuing = true) }
        viewModelScope.launch {
            if (session.cachedUser(scopeId) == null) {
                updateState { it.copy(displayName = "", phone = "", birthDateLabel = "") }
                sendAction(RegistrationSuccessViewAction.CloseScreen)
            } else {
                sendAction(RegistrationSuccessViewAction.OpenNextScreen)
            }
        }
    }

    private suspend fun closeUnavailableSession() {
        updateState { it.copy(displayName = "", phone = "", birthDateLabel = "", isContinuing = true) }
        if (hasCompleted) return
        hasCompleted = true
        sendAction(RegistrationSuccessViewAction.CloseScreen)
    }
}
