package com.example.roy.presentation.auth.registrationSuccess

internal sealed class RegistrationSuccessViewEvent {
    data object OnContinue : RegistrationSuccessViewEvent()
    data object OnBack : RegistrationSuccessViewEvent()
}
