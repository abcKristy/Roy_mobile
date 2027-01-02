package com.example.roy.presentation.components.overlays

import androidx.compose.runtime.Composable

/** UIKit owns system-bar appearance; the shared dialog does not change it. */
@Composable
internal actual fun FullscreenDialogSystemBars(isDark: Boolean) = Unit
