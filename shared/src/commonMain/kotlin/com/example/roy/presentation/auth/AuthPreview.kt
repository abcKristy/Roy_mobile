package com.example.roy.presentation.auth

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.roy.domain.auth.AuthMode
import com.example.roy.presentation.theme.RoyTheme

@Preview(name = "Login light")
@Composable
internal fun AuthLoginPreview() {
    RoyTheme(darkTheme = false) {
        AuthView(AuthViewState(AuthMode.Login), emptyMap(), null, "") {}
    }
}

@Preview(name = "Registration dark")
@Composable
internal fun AuthRegistrationPreview() {
    RoyTheme(darkTheme = true) {
        AuthView(AuthViewState(AuthMode.Register), emptyMap(), null, "") {}
    }
}

@Preview(name = "Login dark")
@Composable
internal fun AuthLoginPreviewPaired() {
    RoyTheme(darkTheme = true) {
        AuthView(AuthViewState(AuthMode.Login), emptyMap(), null, "") {}
    }
}

@Preview(name = "Registration light")
@Composable
internal fun AuthRegistrationPreviewPaired() {
    RoyTheme(darkTheme = false) {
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

@Preview(name = "Registration enlarged", fontScale = 2f, widthDp = 320, heightDp = 640)
@Composable
internal fun RegistrationEnlargedPreview() = RegistrationStatePreview(dark = false, hasErrors = true)

@Composable
private fun RegistrationStatePreview(dark: Boolean, hasErrors: Boolean = false, picker: Boolean = false) {
    val state = AuthViewState(
        mode = AuthMode.Register,
        displayName = "Анна",
        phone = "+79991234567",
        birthDate = BirthDate(if (hasErrors) 2018 else 2002, 5, 14),
        policy = com.example.roy.domain.auth.PrivacyPolicy("preview", kotlin.time.Instant.parse("2026-01-01T00:00:00Z"), "https://example.com/privacy"),
        acceptedPrivacyPolicyVersion = "preview",
        isBirthDatePickerVisible = picker,
    )
    RoyTheme(darkTheme = dark) {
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
