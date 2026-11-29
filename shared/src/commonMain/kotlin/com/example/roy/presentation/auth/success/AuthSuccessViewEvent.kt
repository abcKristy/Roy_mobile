package com.example.roy.presentation.auth.success

internal sealed class AuthSuccessViewEvent {
    data object OnContinue : AuthSuccessViewEvent()
    data class OnContextChanged(val context: AuthSuccessMeetingContext) : AuthSuccessViewEvent()
    data object OnRetry : AuthSuccessViewEvent()
    data object OnAnimationFinished : AuthSuccessViewEvent()
}
