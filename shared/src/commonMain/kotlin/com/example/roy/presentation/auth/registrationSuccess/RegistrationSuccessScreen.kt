package com.example.roy.presentation.auth.registrationSuccess

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.backhandler.BackHandler
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.roy.domain.auth.SessionCoordinator
import com.example.roy.domain.auth.SessionStatus
import com.example.roy.presentation.core.CollectMviActions

@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun RegistrationSuccessScreen(
    scopeId: Long,
    session: SessionCoordinator,
    isProtectedContinuation: Boolean,
    onContinue: () -> Unit,
    onSessionUnavailable: () -> Unit,
    birthDateLabel: String = "",
) {
    val model = viewModel(key = "registration-success/$scopeId") {
        RegistrationSuccessViewModel(scopeId, session, isProtectedContinuation, birthDateLabel)
    }
    val viewState by model.viewState.collectAsStateWithLifecycle()
    val eventHandler: (RegistrationSuccessViewEvent) -> Unit = remember(model) { model::handleEvent }
    BackHandler { eventHandler(RegistrationSuccessViewEvent.OnBack) }
    CollectMviActions(model.viewAction) { action ->
        when (action) {
            RegistrationSuccessViewAction.OpenNextScreen -> {
                if (session.state.value == SessionStatus.Active(scopeId)) onContinue()
                else onSessionUnavailable()
            }
            RegistrationSuccessViewAction.CloseScreen -> onSessionUnavailable()
        }
    }
    RegistrationSuccessView(viewState = viewState, eventHandler = eventHandler)
}
