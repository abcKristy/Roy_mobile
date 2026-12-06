package com.example.roy.presentation.auth.registrationSuccess

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.roy.presentation.theme.AppTheme

@Preview(name = "Registration success light", widthDp = 412, heightDp = 807)
@Composable
internal fun RegistrationSuccessLightPreview() {
    AppTheme(darkTheme = false) {
        RegistrationSuccessView(RegistrationSuccessViewState(displayName = "Анна", phone = "+7 999 123-45-67", birthDateLabel = "14.05.2002")) {}
    }
}

@Preview(name = "Registration success dark", widthDp = 412, heightDp = 807)
@Composable
internal fun RegistrationSuccessDarkPreview() {
    AppTheme(darkTheme = true) {
        RegistrationSuccessView(RegistrationSuccessViewState(displayName = "Анна", phone = "+7 999 123-45-67", birthDateLabel = "14.05.2002")) {}
    }
}

@Preview(name = "Registration success large text", widthDp = 320, heightDp = 480, fontScale = 2f)
@Composable
internal fun RegistrationSuccessLargeTextPreview() {
    AppTheme(darkTheme = false) {
        RegistrationSuccessView(
            RegistrationSuccessViewState(displayName = "Александра-Мария", phone = "+7 999 123-45-67", birthDateLabel = "14.05.2002"),
        ) {}
    }
}
