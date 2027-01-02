package com.example.roy.presentation.onboarding

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.backhandler.BackHandler
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.roy.domain.location.DeviceLocation
import com.example.roy.domain.location.LocationPermission
import com.example.roy.presentation.core.CollectMviActions
import com.example.roy.presentation.media.MediaPermission
import com.example.roy.presentation.media.rememberMediaPermissions
import com.example.roy.push.PushRuntime
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/** Returns true while the introduction owns the app content. */
@Composable
internal fun OnboardingGate(location: DeviceLocation, pushRuntime: PushRuntime?): Boolean {
    val store = rememberOnboardingStore()
    val model = viewModel { OnboardingViewModel(store, createSavedStateHandle()) }
    val state by model.viewState.collectAsStateWithLifecycle()
    if (state.hasCompleted) return false
    OnboardingScreen(model, state, location, pushRuntime)
    return true
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun OnboardingScreen(
    model: OnboardingViewModel,
    state: OnboardingViewState,
    location: DeviceLocation,
    pushRuntime: PushRuntime?,
) {
    val eventHandler = remember(model) { model::handleEvent }
    val scope = rememberCoroutineScope()
    val media = rememberMediaPermissions()
    val syncMedia = remember(media, eventHandler) {
        { finished: MediaPermission? ->
            eventHandler(OnboardingViewEvent.OnMediaStatus(MediaPermission.entries.associateWith(media::authorization), finished))
        }
    }
    LifecycleResumeEffect(model, location, media) {
        eventHandler(OnboardingViewEvent.OnLocationStatus(location.permissionStatus()))
        syncMedia(null)
        onPauseOrDispose { }
    }
    LaunchedEffect(state.step, media) {
        if (state.step == 3) syncMedia(null)
    }
    LaunchedEffect(model, pushRuntime) {
        if (pushRuntime == null) {
            eventHandler(OnboardingViewEvent.OnPushStatus(null, false))
        } else {
            combine(pushRuntime.authorization, pushRuntime.isRequestingPermission) { authorization, isRequesting ->
                OnboardingViewEvent.OnPushStatus(authorization, isRequesting)
            }.collect(eventHandler)
        }
    }
    CollectMviActions(model.viewAction) { action ->
        // A consumed action is never replayed on resume or recreation.
        when (action) {
            OnboardingViewAction.RequestLocation -> scope.launch {
                var permission = LocationPermission.Unavailable
                try {
                    permission = location.requestPermission()
                } catch (cancelled: CancellationException) {
                    // Disposal must not replace real access with a synthetic failure.
                    permission = location.permissionStatus()
                    throw cancelled
                } catch (_: Exception) {
                    // Keep the optional permission recoverable through settings or skip.
                } finally {
                    eventHandler(OnboardingViewEvent.OnLocationFinished(permission))
                }
            }
            OnboardingViewAction.RequestPush -> {
                pushRuntime?.requestPermission()
                eventHandler(OnboardingViewEvent.OnPushStatus(
                    pushRuntime?.authorization?.value, pushRuntime?.isRequestingPermission?.value == true,
                ))
            }
            is OnboardingViewAction.RequestMedia -> scope.launch {
                try {
                    media.request(action.permission)
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    // The row stays available after an interrupted request.
                } finally {
                    syncMedia(action.permission)
                }
            }
            OnboardingViewAction.OpenLocationSettings, OnboardingViewAction.OpenMediaSettings -> location.openSettings()
            OnboardingViewAction.OpenPushSettings -> pushRuntime?.openSettings() ?: location.openSettings()
        }
    }
    BackHandler(enabled = state.step > 0) { eventHandler(OnboardingViewEvent.OnBack) }
    OnboardingView(viewState = state, eventHandler = eventHandler)
}
