package com.example.roy.presentation.components.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.roy.presentation.components.AppScreenHeader

@Preview(name = "Screen header light")
@Composable
internal fun AppScreenHeaderLightPreview() {
    AppButtonPreviewSurface(darkTheme = false) { HeaderContent() }
}

@Preview(name = "Screen header dark", fontScale = 2f)
@Composable
internal fun AppScreenHeaderDarkPreview() {
    AppButtonPreviewSurface(darkTheme = true) { HeaderContent() }
}

@Composable
private fun HeaderContent() {
    AppScreenHeader(
        title = "Настройки профиля",
        onBack = {},
        backLabel = "Назад",
        subtitle = "Управляйте данными своего профиля",
    )
}
