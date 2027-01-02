package com.example.roy.presentation.components.overlays

import androidx.compose.runtime.Composable

/** Applies window-local system icon contrast without changing the app theme. */
@Composable
internal expect fun FullscreenDialogSystemBars(isDark: Boolean)
