package com.example.roy.presentation.onboarding

import androidx.compose.runtime.Immutable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.roy.domain.location.LocationPermission
import com.example.roy.presentation.core.BaseViewModel
import com.example.roy.presentation.media.MediaAuthorization
import com.example.roy.presentation.media.MediaPermission
import com.example.roy.push.PushAuthorization
import kotlinx.coroutines.launch

private const val StepKey = "onboarding_step"
private const val CompletedKey = "onboarding_completed"
private const val LocationAskedKey = "onboarding_location_asked"
private const val PushAskedKey = "onboarding_push_asked"
private const val LastStep = 3

@Immutable
internal data class OnboardingViewState(
    val step: Int = 0,
    val hasCompleted: Boolean = false,
    val locationPermission: LocationPermission = LocationPermission.NotAsked,
    val pushAuthorization: PushAuthorization? = null,
    val isLocationRequesting: Boolean = false,
    val isPushRequesting: Boolean = false,
    val mediaAuthorizations: Map<MediaPermission, MediaAuthorization> = emptyMap(),
    val requestingMedia: MediaPermission? = null,
) {
    val isPermissionRequesting: Boolean get() = isLocationRequesting || isPushRequesting || requestingMedia != null
}

internal sealed class OnboardingViewEvent {
    data object OnNext : OnboardingViewEvent()
    data object OnBack : OnboardingViewEvent()
    data object OnSkip : OnboardingViewEvent()
    data object OnLocationPermission : OnboardingViewEvent()
    data object OnPushPermission : OnboardingViewEvent()
    data class OnMediaPermission(val permission: MediaPermission) : OnboardingViewEvent()
    data class OnMediaStatus(
        val authorizations: Map<MediaPermission, MediaAuthorization>,
        val finished: MediaPermission? = null,
    ) : OnboardingViewEvent()
    data class OnLocationStatus(val permission: LocationPermission) : OnboardingViewEvent()
    data class OnLocationFinished(val permission: LocationPermission) : OnboardingViewEvent()
    data class OnPushStatus(val authorization: PushAuthorization?, val isRequesting: Boolean) : OnboardingViewEvent()
}

internal sealed class OnboardingViewAction {
    data object RequestLocation : OnboardingViewAction()
    data object RequestPush : OnboardingViewAction()
    data class RequestMedia(val permission: MediaPermission) : OnboardingViewAction()
    data object OpenMediaSettings : OnboardingViewAction()
    data object OpenLocationSettings : OnboardingViewAction()
    data object OpenPushSettings : OnboardingViewAction()
}

internal class OnboardingViewModel(
    private val store: OnboardingStore,
    private val savedState: SavedStateHandle = SavedStateHandle(),
) : BaseViewModel<OnboardingViewState, OnboardingViewEvent, OnboardingViewAction>(
    OnboardingViewState(
        step = (savedState.get<Int>(StepKey) ?: 0).coerceIn(0, LastStep),
        hasCompleted = savedState.get<Boolean>(CompletedKey) == true ||
            runCatching { store.hasCompletedOnboarding() }.getOrDefault(false),
    ),
) {
    override fun handleEvent(event: OnboardingViewEvent) {
        if (viewState.value.hasCompleted) return
        when (event) {
            OnboardingViewEvent.OnNext -> onNext()
            OnboardingViewEvent.OnBack -> onBack()
            OnboardingViewEvent.OnSkip -> onSkip()
            OnboardingViewEvent.OnLocationPermission -> onLocationPermission()
            OnboardingViewEvent.OnPushPermission -> onPushPermission()
            is OnboardingViewEvent.OnMediaPermission -> onMediaPermission(event.permission)
            is OnboardingViewEvent.OnMediaStatus -> updateState {
                it.copy(mediaAuthorizations = event.authorizations, requestingMedia = it.requestingMedia.takeUnless { request -> request == event.finished })
            }
            is OnboardingViewEvent.OnLocationStatus -> onLocationStatus(event.permission, false)
            is OnboardingViewEvent.OnLocationFinished -> onLocationStatus(event.permission, true)
            is OnboardingViewEvent.OnPushStatus -> onPushStatus(event)
        }
    }

    private fun onNext() {
        if (viewState.value.isPermissionRequesting) return
        val currentStep = viewState.value.step
        if (currentStep == LastStep) onComplete() else setStep(currentStep + 1)
    }

    private fun onBack() {
        if (!viewState.value.isPermissionRequesting) setStep((viewState.value.step - 1).coerceAtLeast(0))
    }

    private fun onSkip() {
        if (viewState.value.isPermissionRequesting) return
        if (viewState.value.step == LastStep) onComplete() else setStep(LastStep)
    }

    private fun onLocationPermission() {
        val state = viewState.value
        if (state.step != LastStep || state.isPermissionRequesting || state.locationPermission == LocationPermission.Allowed) return
        if (state.locationPermission == LocationPermission.Denied || state.locationPermission == LocationPermission.Restricted || state.locationPermission == LocationPermission.Unavailable ||
            savedState.get<Boolean>(LocationAskedKey) == true
        ) {
            emit(OnboardingViewAction.OpenLocationSettings)
        } else {
            savedState[LocationAskedKey] = true
            updateState { it.copy(isLocationRequesting = true) }
            emit(OnboardingViewAction.RequestLocation)
        }
    }

    private fun onPushPermission() {
        val state = viewState.value
        if (state.step != LastStep || state.isPermissionRequesting || state.pushAuthorization == PushAuthorization.Allowed) return
        if (state.pushAuthorization != PushAuthorization.NotAsked || savedState.get<Boolean>(PushAskedKey) == true) {
            emit(OnboardingViewAction.OpenPushSettings)
        } else {
            savedState[PushAskedKey] = true
            updateState { it.copy(isPushRequesting = true) }
            emit(OnboardingViewAction.RequestPush)
        }
    }

    private fun onMediaPermission(permission: MediaPermission) {
        val state = viewState.value
        if (state.step != LastStep || state.isPermissionRequesting) return
        when (state.mediaAuthorizations[permission] ?: MediaAuthorization.NotAsked) {
            MediaAuthorization.Allowed -> Unit
            MediaAuthorization.Denied -> emit(OnboardingViewAction.OpenMediaSettings)
            MediaAuthorization.NotAsked -> {
                updateState { it.copy(requestingMedia = permission) }
                emit(OnboardingViewAction.RequestMedia(permission))
            }
        }
    }

    private fun onLocationStatus(permission: LocationPermission, isFinished: Boolean) {
        val effectivePermission = if (permission == LocationPermission.NotAsked && savedState.get<Boolean>(LocationAskedKey) == true) {
            LocationPermission.Denied
        } else permission
        updateState { it.copy(locationPermission = effectivePermission,
            isLocationRequesting = if (isFinished) false else it.isLocationRequesting) }
    }

    private fun onPushStatus(event: OnboardingViewEvent.OnPushStatus) {
        val authorization = if (event.authorization == PushAuthorization.NotAsked &&
            savedState.get<Boolean>(PushAskedKey) == true && !event.isRequesting
        ) PushAuthorization.Denied else event.authorization
        updateState { it.copy(pushAuthorization = authorization, isPushRequesting = event.isRequesting) }
    }

    private fun emit(action: OnboardingViewAction) {
        viewModelScope.launch { sendAction(action) }
    }

    private fun setStep(step: Int) {
        savedState[StepKey] = step
        updateState { it.copy(step = step) }
    }

    private fun onComplete() {
        // Storage failure must never prevent access to the application.
        runCatching { store.completeOnboarding() }
        savedState[CompletedKey] = true
        updateState { it.copy(hasCompleted = true) }
    }
}
