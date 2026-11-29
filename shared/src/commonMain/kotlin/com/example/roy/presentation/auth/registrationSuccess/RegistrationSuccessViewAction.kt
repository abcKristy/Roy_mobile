package com.example.roy.presentation.auth.registrationSuccess

internal sealed class RegistrationSuccessViewAction {
    data object OpenNextScreen : RegistrationSuccessViewAction()
    data object CloseScreen : RegistrationSuccessViewAction()
}
