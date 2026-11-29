package com.example.roy.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.roy.presentation.auth.success.AuthSuccessMeetingContext
import com.example.roy.presentation.auth.success.AuthSuccessScreen

@Composable
internal fun AuthNavHost(
    session: SessionCoordinator,
    nearbyMeetings: NearbyMeetingRepository,
    meetingContext: () -> AuthSuccessMeetingContext,
    onCancel: (() -> Unit)? = null,
    onSucceeded: () -> Unit = {},
    onRegistrationSucceeded: () -> Unit = onSucceeded,
) {
    val nav = rememberNavController()
    val status by session.state.collectAsStateWithLifecycle()
    NavHost(nav, startDestination = RoyRoute.Login) {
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
                AuthScreen(AuthMode.Login, session, onCancel, onSucceeded = {}) {
                    if (nav.currentDestination?.hasRoute<RoyRoute.Login>() == true) {
                        nav.navigate(RoyRoute.Register) { launchSingleTop = true }
                    }
                }
            }
        }
        composable<RoyRoute.Register> {
            // Registration keeps its existing completion; its separate success screen is outside this change.
            AuthScreen(AuthMode.Register, session, onCancel, onRegistrationSucceeded) {
                if (nav.currentDestination?.hasRoute<RoyRoute.Register>() == true) {
                    nav.popBackStack<RoyRoute.Login>(inclusive = false)
                }
            }
        }
    }
}
