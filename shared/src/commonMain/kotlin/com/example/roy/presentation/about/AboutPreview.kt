package com.example.roy.presentation.about

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.roy.presentation.theme.AppTheme

@Preview(name = "About light")
@Composable
internal fun AboutLightPreview() = AboutPreviewContent(false)

@Preview(name = "About dark", fontScale = 2f)
@Composable
internal fun AboutDarkPreview() = AboutPreviewContent(true)

@Composable
private fun AboutPreviewContent(dark: Boolean) {
    AppTheme(darkTheme = dark) {
        AboutView(AboutViewState(version = "preview (42)", isPolicyAvailable = true), aboutCopy(), {})
    }
}
