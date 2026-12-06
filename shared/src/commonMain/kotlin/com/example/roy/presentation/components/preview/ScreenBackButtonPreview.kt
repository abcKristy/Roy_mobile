package com.example.roy.presentation.components.preview

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import com.example.roy.presentation.components.ScreenBackButton
import com.example.roy.presentation.theme.AppTheme

@Preview(name = "Back aligned light")
@Composable
private fun ScreenBackLightPreview() {
    AppButtonPreviewSurface(darkTheme = false) { BackAndTitle() }
}

@Preview(name = "Back aligned dark", fontScale = 2f)
@Composable
private fun ScreenBackDarkPreview() {
    AppButtonPreviewSurface(darkTheme = true) { BackAndTitle() }
}

@Preview(name = "Back aligned RTL")
@Composable
private fun ScreenBackRtlPreview() {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        AppButtonPreviewSurface(darkTheme = false) { BackAndTitle() }
    }
}

@Composable
private fun BackAndTitle() {
    Column {
        ScreenBackButton(onClick = {}, contentDescription = "Back")
        BasicText("Title", style = AppTheme.typography.headingLarge.copy(color = AppTheme.colors.textPrimary))
    }
}
