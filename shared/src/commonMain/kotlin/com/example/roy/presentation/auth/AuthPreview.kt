package com.example.roy.presentation.auth

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.roy.domain.auth.AuthMode
import com.example.roy.presentation.theme.AppTheme

@Preview(name = "Login light")
@Composable
internal fun AuthLoginPreview() {
    AppTheme(darkTheme = false) {
        AuthView(AuthViewState(AuthMode.Login), emptyMap(), null, "") {}
    }
}

@Preview(name = "Registration dark")
@Composable
internal fun AuthRegistrationPreview() {
    AppTheme(darkTheme = true) {
        AuthView(AuthViewState(AuthMode.Register), emptyMap(), null, "") {}
    }
}

@Preview(name = "Login dark")
@Composable
internal fun AuthLoginPreviewPaired() {
    AppTheme(darkTheme = true) {
        AuthView(AuthViewState(AuthMode.Login), emptyMap(), null, "") {}
    }
}

@Preview(name = "Registration light")
@Composable
internal fun AuthRegistrationPreviewPaired() {
    AppTheme(darkTheme = false) {
        AuthView(AuthViewState(AuthMode.Register), emptyMap(), null, "") {}
    }
}

@Preview(name = "Registration errors light")
@Composable
internal fun RegistrationErrorsLightPreview() = RegistrationStatePreview(dark = false, hasErrors = true)

@Preview(name = "Registration errors dark")
@Composable
internal fun RegistrationErrorsDarkPreview() = RegistrationStatePreview(dark = true, hasErrors = true)

@Preview(name = "Registration filled light")
@Composable
internal fun RegistrationFilledLightPreview() = RegistrationStatePreview(dark = false)

@Preview(name = "Registration filled dark")
@Composable
internal fun RegistrationFilledDarkPreview() = RegistrationStatePreview(dark = true)

@Preview(name = "Registration picker light")
@Composable
internal fun RegistrationPickerLightPreview() = RegistrationStatePreview(dark = false, picker = true)

@Preview(name = "Registration picker dark")
@Composable
internal fun RegistrationPickerDarkPreview() = RegistrationStatePreview(dark = true, picker = true)

@Preview(name = "Registration picker compact light", widthDp = 360, heightDp = 640)
@Composable
internal fun RegistrationPickerCompactLightPreview() = RegistrationStatePreview(dark = false, picker = true)

@Preview(name = "Registration picker compact dark", widthDp = 360, heightDp = 640)
@Composable
internal fun RegistrationPickerCompactDarkPreview() = RegistrationStatePreview(dark = true, picker = true)

@Preview(name = "Registration picker enlarged", fontScale = 2f, widthDp = 360, heightDp = 640)
@Composable
internal fun RegistrationPickerEnlargedPreview() = RegistrationStatePreview(dark = false, picker = true)

@Preview(name = "Registration enlarged", fontScale = 2f, widthDp = 320, heightDp = 640)
@Composable
internal fun RegistrationEnlargedPreview() = RegistrationStatePreview(dark = false, hasErrors = true)

@Composable
private fun RegistrationStatePreview(dark: Boolean, hasErrors: Boolean = false, picker: Boolean = false) {
    val state = AuthViewState(
        mode = AuthMode.Register,
        displayName = "Анна",
        phone = "+79991234567",
        birthDateInput = BirthDate(if (hasErrors) 2018 else 2002, 5, 14).digits,
        policy = com.example.roy.domain.auth.PrivacyPolicy("preview", kotlin.time.Instant.parse("2026-01-01T00:00:00Z"), "https://example.com/privacy"),
        acceptedPrivacyPolicyVersion = "preview",
        isBirthDatePickerVisible = picker,
    )
    AppTheme(darkTheme = dark) {
        val errors = if (hasErrors) mapOf(
            com.example.roy.domain.auth.AuthField.DisplayName to "Укажите имя",
            com.example.roy.domain.auth.AuthField.Phone to "Проверьте номер телефона",
            com.example.roy.domain.auth.AuthField.Password to "Минимум 8 символов",
            com.example.roy.domain.auth.AuthField.AgeYears to "Вам должно быть не меньше 12 лет",
        ) else emptyMap()
        AuthView(state, errors, null, "password12") {}
        if (picker) com.example.roy.presentation.auth.components.BirthDateDialog(
            date = state.birthDateDraft, onChange = {}, onConfirm = {}, onDismiss = {},
        )
    }
}


@Preview(name = "Login errors light")
@Composable
internal fun LoginErrorsLightPreview() = LoginStatePreview(dark = false, hasErrors = true)

@Preview(name = "Login errors dark")
@Composable
internal fun LoginErrorsDarkPreview() = LoginStatePreview(dark = true, hasErrors = true)

@Preview(name = "Login filled light")
@Composable
internal fun LoginFilledLightPreview() = LoginStatePreview(dark = false)

@Preview(name = "Login filled dark")
@Composable
internal fun LoginFilledDarkPreview() = LoginStatePreview(dark = true)

@Preview(name = "Login submitting light")
@Composable
internal fun LoginSubmittingLightPreview() = LoginStatePreview(dark = false, isSubmitting = true)

@Preview(name = "Login submitting dark")
@Composable
internal fun LoginSubmittingDarkPreview() = LoginStatePreview(dark = true, isSubmitting = true)

@Preview(name = "Login enlarged", fontScale = 2f, widthDp = 320, heightDp = 640)
@Composable
internal fun LoginEnlargedPreview() = LoginStatePreview(dark = false, hasErrors = true)

@Composable
private fun LoginStatePreview(dark: Boolean, hasErrors: Boolean = false, isSubmitting: Boolean = false) {
    AppTheme(darkTheme = dark) {
        AuthView(
            viewState = AuthViewState(AuthMode.Login, phone = if (hasErrors) "" else "+79991234567",
                isSubmitting = isSubmitting),
            errors = if (hasErrors) mapOf(
                com.example.roy.domain.auth.AuthField.Phone to "Введите номер в формате +7 9XX XXX XX XX",
                com.example.roy.domain.auth.AuthField.Password to "Введите пароль",
            ) else emptyMap(),
            formError = null, password = if (hasErrors || isSubmitting) "" else "password", canGoBack = true,
        ) {}
    }
}

@Preview(name = "Guest profile light")
@Composable
internal fun GuestProfileLightPreview() {
    AppTheme(darkTheme = false) { GuestProfileView {} }
}

@Preview(name = "Guest profile dark")
@Composable
internal fun GuestProfileDarkPreview() {
    AppTheme(darkTheme = true) { GuestProfileView {} }
}

@Preview(name = "Guest profile enlarged", fontScale = 2f, widthDp = 320, heightDp = 640)
@Composable
internal fun GuestProfileEnlargedPreview() {
    AppTheme(darkTheme = false) { GuestProfileView {} }
}

@Preview(name = "Login phone limit light")
@Composable
internal fun AuthPhoneLimitLightPreview() {
    AppTheme(darkTheme = false) {
        AuthView(AuthViewState(AuthMode.Login, phone = "+79000000000"), emptyMap(), null, "") {}
    }
}

@Preview(name = "Login phone limit dark")
@Composable
internal fun AuthPhoneLimitDarkPreview() {
    AppTheme(darkTheme = true) {
        AuthView(AuthViewState(AuthMode.Login, phone = "+79000000000"), emptyMap(), null, "") {}
    }
}

@Preview(name = "Login visible password light")
@Composable
internal fun LoginVisiblePasswordLightPreview() = VisiblePasswordPreview(dark = false)

@Preview(name = "Login visible password dark")
@Composable
internal fun LoginVisiblePasswordDarkPreview() = VisiblePasswordPreview(dark = true)

@Composable
private fun VisiblePasswordPreview(dark: Boolean) {
    AppTheme(darkTheme = dark) {
        AuthView(
            viewState = AuthViewState(AuthMode.Login, phone = "+79990000000", isPasswordVisible = true),
            errors = emptyMap(), formError = null, password = "demo-password",
            eventHandler = {},
        )
    }
}

@Preview(name = "Registration policy pending light")
@Composable
internal fun RegistrationPolicyPendingLightPreview() = RegistrationPolicyPendingPreview(dark = false)

@Preview(name = "Registration policy pending dark")
@Composable
internal fun RegistrationPolicyPendingDarkPreview() = RegistrationPolicyPendingPreview(dark = true)

@Composable
private fun RegistrationPolicyPendingPreview(dark: Boolean) {
    AppTheme(darkTheme = dark) {
        AuthView(
            viewState = AuthViewState(AuthMode.Register, phone = "+79990000000", isPolicyLoading = true),
            errors = emptyMap(), formError = null, password = "demo-password",
            eventHandler = {},
        )
    }
}
