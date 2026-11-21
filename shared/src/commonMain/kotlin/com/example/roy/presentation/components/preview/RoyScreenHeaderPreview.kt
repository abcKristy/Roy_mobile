package com.example.roy.presentation.components.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.roy.presentation.components.RoyScreenHeader

@Preview(name = "Screen header light")
@Composable
internal fun RoyScreenHeaderLightPreview() {
    RoyButtonPreviewSurface(darkTheme = false) { HeaderContent() }
}

@Preview(name = "Screen header dark", fontScale = 2f)
@Composable
internal fun RoyScreenHeaderDarkPreview() {
    RoyButtonPreviewSurface(darkTheme = true) { HeaderContent() }
}

@Composable
private fun HeaderContent() {
    RoyScreenHeader(
        title = "Настройки профиля",
        onBack = {},
        backLabel = "Назад",
        subtitle = "Управляйте данными своего профиля",
    )
}
