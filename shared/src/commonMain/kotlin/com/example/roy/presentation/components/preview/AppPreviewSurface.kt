package com.example.roy.presentation.components.preview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.roy.presentation.theme.AppTheme

/** Supplies the shell surface and insets when a View is rendered independently. */
@Composable
internal fun AppPreviewSurface(darkTheme: Boolean, content: @Composable () -> Unit) {
    AppTheme(darkTheme = darkTheme) {
        Box(Modifier.fillMaxSize().background(AppTheme.colors.background).safeDrawingPadding()) {
            content()
        }
    }
}
