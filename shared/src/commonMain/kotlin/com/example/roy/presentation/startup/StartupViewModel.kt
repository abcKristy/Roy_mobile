package com.example.roy.presentation.startup

import com.example.roy.presentation.core.BaseViewModel
import io.github.alexzhirkevich.compottie.LottieAnimatable

/** Installation-scoped completion; injected by the platform composition root. */
internal interface FirstLaunchStore {
    fun hasCompletedLoading(): Boolean
    fun completeLoading()
}

internal data class StartupViewState(
    val isFirstLaunch: Boolean,
    val hasAnimationFinished: Boolean = false,
    val hasAnimationFailed: Boolean = false,
) {
    val isBlocking: Boolean get() = isFirstLaunch && !hasAnimationFinished && !hasAnimationFailed
    fun shouldShowStartup(isSessionRestoring: Boolean): Boolean = isSessionRestoring || isBlocking
}

internal sealed class StartupViewEvent {
    data object OnAnimationCompleted : StartupViewEvent()
    data object OnAnimationFailed : StartupViewEvent()
}

internal class StartupViewModel(private val store: FirstLaunchStore) :
    BaseViewModel<StartupViewState, StartupViewEvent, Nothing>(
        StartupViewState(isFirstLaunch = !runCatching { store.hasCompletedLoading() }.getOrDefault(false)),
    ) {
    // Retains rendered progress and iteration across Activity recreation and lifecycle pauses.
    val animation = LottieAnimatable()

    override fun handleEvent(event: StartupViewEvent) {
        when (event) {
            StartupViewEvent.OnAnimationCompleted -> onAnimationCompleted()
            StartupViewEvent.OnAnimationFailed -> onAnimationFailed()
        }
    }

    private fun onAnimationCompleted() {
        if (!viewState.value.isBlocking) return
        // A failed write must not strand the launch; the next launch will retry the introduction.
        runCatching { store.completeLoading() }
        updateState { it.copy(hasAnimationFinished = true) }
    }

    private fun onAnimationFailed() {
        if (viewState.value.isBlocking) updateState { it.copy(hasAnimationFailed = true) }
    }
}
