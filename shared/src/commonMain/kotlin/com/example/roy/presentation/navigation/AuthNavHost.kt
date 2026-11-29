package com.example.roy.presentation.navigation

import com.example.roy.domain.legal.LegalDocumentLoader
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.roy.domain.auth.AuthMode
import com.example.roy.domain.auth.SessionCoordinator
import com.example.roy.domain.auth.SessionStatus
import com.example.roy.domain.meetings.NearbyMeetingRepository
import com.example.roy.presentation.auth.AuthScreen
import com.example.roy.presentation.auth.registrationSuccess.RegistrationSuccessScreen
import com.example.roy.presentation.components.feedback.LoadingMode
import com.example.roy.presentation.components.feedback.LoadingState
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.auth_restore
import com.example.roy.presentation.auth.success.AuthSuccessMeetingContext
import com.example.roy.presentation.auth.success.AuthSuccessScreen

@Composable
internal fun AuthNavHost(
    session: SessionCoordinator,
    legalDocuments: LegalDocumentLoader,
    nearbyMeetings: NearbyMeetingRepository,
    meetingContext: () -> AuthSuccessMeetingContext,
    onCancel: (() -> Unit)? = null,
    onSucceeded: () -> Unit = {},
    onRegistrationSucceeded: () -> Unit = onSucceeded,
    onLoginBack: (() -> Unit)? = null,
) {
    val nav = rememberNavController()
    val status by session.state.collectAsStateWithLifecycle()
    NavHost(nav, startDestination = RoyRoute.Login) {
        legalDocumentDestination(nav, legalDocuments)
        composable<RoyRoute.Login> {
            val active = status as? SessionStatus.Active
            if (active != null) {
                AuthSuccessScreen(
                    session = session,
                    scopeId = active.scopeId,
                    nearbyMeetings = nearbyMeetings,
                    meetingContext = meetingContext,
                    onContinue = onSucceeded,
                    isReturningToAction = onCancel != null,
                )
            } else {
                AuthScreen(AuthMode.Login, session, onCancel ?: onLoginBack, onSucceeded = {}, onOpenPolicy = { url, version ->
                        nav.navigate(RoyRoute.LegalDocument(url, version)) { launchSingleTop = true }
                    }) {
                    if (nav.currentDestination?.hasRoute<RoyRoute.Login>() == true) {
                        nav.navigate(RoyRoute.Register) { launchSingleTop = true }
                    }
                }
            }
        }
        composable<RoyRoute.Register> {
            var birthDateLabel by rememberSaveable { mutableStateOf("") }
            val active = status as? SessionStatus.Active
            when {
                active != null -> {
                    // Keep the confirmation tied to the account that completed this registration.
                    val confirmationScope = rememberSaveable { active.scopeId }
                    RegistrationSuccessScreen(
                        scopeId = confirmationScope,
                        session = session,
                        isProtectedContinuation = onCancel != null,
                        birthDateLabel = birthDateLabel,
                        onContinue = onRegistrationSucceeded,
                        onSessionUnavailable = { (onCancel ?: onRegistrationSucceeded)() },
                    )
                }
                status == SessionStatus.Restoring -> LoadingState(
                    mode = LoadingMode.Fullscreen,
                    contentDescription = stringResource(Res.string.auth_restore),
                )
                else -> AuthScreen(
                    mode = AuthMode.Register,
                    session = session,
                    onCancel = onCancel,
                    onSucceeded = {},
                    onOpenPolicy = { url, version ->
                        nav.navigate(RoyRoute.LegalDocument(url, version)) { launchSingleTop = true }
                    },
                    onRegistrationSubmitted = { birthDateLabel = it?.formatted.orEmpty() },
                    onSwitchMode = {
                        if (nav.currentDestination?.hasRoute<RoyRoute.Register>() == true) {
                            nav.popBackStack<RoyRoute.Login>(inclusive = false)
                        }
                    },
                )
            }
        }
    }
}
