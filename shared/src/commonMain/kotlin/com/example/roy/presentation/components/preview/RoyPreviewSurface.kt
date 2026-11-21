package com.example.roy.presentation.components.preview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.roy.presentation.theme.RoyTheme

/** Supplies the shell surface and insets when a View is rendered independently. */
@Composable
internal fun RoyPreviewSurface(darkTheme: Boolean, content: @Composable () -> Unit) {
    RoyTheme(darkTheme = darkTheme) {
        Box(Modifier.fillMaxSize().background(RoyTheme.colors.background).safeDrawingPadding()) {
            content()
        }
    }
}
