package com.example.roy.presentation.auth.success

import androidx.lifecycle.viewModelScope
import com.example.roy.domain.auth.AuthResult
import com.example.roy.domain.auth.SessionCoordinator
import com.example.roy.domain.auth.SessionStatus
import com.example.roy.domain.map.Position
import com.example.roy.domain.meetings.NearbyMeetingRepository
import com.example.roy.presentation.core.BaseViewModel
import io.github.alexzhirkevich.compottie.LottieAnimatable
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

internal class AuthSuccessViewModel(
    private val session: SessionCoordinator,
    private val scopeId: Long,
    private val nearbyMeetings: NearbyMeetingRepository,
    center: Position,
    isUsingMapCenter: Boolean = true,
) : BaseViewModel<AuthSuccessViewState, AuthSuccessViewEvent, AuthSuccessViewAction>(AuthSuccessViewState(meetingContext = AuthSuccessMeetingContext(center, isUsingMapCenter))) {
    val animation = LottieAnimatable()
    private var load: Job? = null
    private var generation = 0L
    private val isCurrent get() = session.state.value == SessionStatus.Active(scopeId)

    init {
        viewModelScope.launch {
            val name = session.cachedUser(scopeId)?.displayName?.trim()?.takeIf { it.isNotEmpty() }
            if (isCurrent) updateState { it.copy(displayName = name) }
        }
        onRetry()
        viewModelScope.launch {
            session.state.collect {
                if (!isCurrent) {
                    load?.cancel()
                    updateState { AuthSuccessViewState() }
                }
            }
        }
    }

    override fun handleEvent(event: AuthSuccessViewEvent) {
        when (event) {
            AuthSuccessViewEvent.OnContinue -> onContinue()
            AuthSuccessViewEvent.OnRetry -> onRetry()
            is AuthSuccessViewEvent.OnContextChanged -> onContextChanged(event.context)
            AuthSuccessViewEvent.OnAnimationFinished -> onAnimationFinished()
        }
    }

    private fun onRetry() {
        if (!isCurrent || viewState.value.hasContinued || viewState.value.isLoadingMeetings) return
        val context = viewState.value.meetingContext ?: return
        val request = ++generation
        updateState { it.copy(isLoadingMeetings = true, hasMeetingsError = false) }
        load = viewModelScope.launch {
            val result = session.readProtected(scopeId) { nearbyMeetings.nearby(context.center, it) }
            if (!isCurrent || viewState.value.hasContinued || request != generation) return@launch
            when (result) {
                is AuthResult.Success -> updateState {
                    it.copy(meetings = result.value.items, hasMoreMeetings = result.value.hasMore,
                        isLoadingMeetings = false, hasMeetingsError = false)
                }
                is AuthResult.Failure -> updateState { it.copy(isLoadingMeetings = false, hasMeetingsError = true) }
            }
        }
    }

    private fun onContextChanged(context: AuthSuccessMeetingContext) {
        if (!isCurrent || viewState.value.hasContinued || viewState.value.meetingContext == context) return
        ++generation
        load?.cancel()
        updateState {
            it.copy(meetingContext = context, meetings = emptyList(), hasMoreMeetings = false,
                isLoadingMeetings = false, hasMeetingsError = false)
        }
        onRetry()
    }

    private fun onContinue() {
        if (!isCurrent || viewState.value.hasContinued) return
        updateState { it.copy(hasContinued = true) }
        load?.cancel()
        viewModelScope.launch { sendAction(AuthSuccessViewAction.Continue) }
    }

    private fun onAnimationFinished() {
        updateState { it.copy(hasAnimationFinished = true) }
    }
}
