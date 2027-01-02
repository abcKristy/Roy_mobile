package com.example.roy.presentation.components.overlays

import androidx.compose.ui.window.DialogProperties

internal actual fun fullscreenDialogProperties(dismissOnBackPress: Boolean): DialogProperties =
    DialogProperties(
        dismissOnBackPress = dismissOnBackPress,
        dismissOnClickOutside = false,
        usePlatformDefaultWidth = false,
        decorFitsSystemWindows = false,
    )
