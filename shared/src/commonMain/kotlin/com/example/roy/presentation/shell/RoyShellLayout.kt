package com.example.roy.presentation.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.roy.presentation.components.overlays.RoySnackbarHost
import com.example.roy.presentation.components.overlays.RoySnackbarHostState
import com.example.roy.presentation.theme.RoyTheme

@Composable
internal fun RoyShellLayout(
    snackbar: RoySnackbarHostState,
    tabs: @Composable () -> Unit,
    content: @Composable () -> Unit,
) {
    val colors = RoyTheme.colors
    val spacing = RoyTheme.dimensions.spacing
    val insets = WindowInsets.safeDrawing
    val horizontalInsets = insets.only(WindowInsetsSides.Horizontal)
    Column(Modifier.fillMaxSize().background(colors.background)
        .windowInsetsPadding(insets.only(WindowInsetsSides.Top + WindowInsetsSides.Bottom))) {
        Box(Modifier.weight(1f).fillMaxWidth().windowInsetsPadding(horizontalInsets)) {
            content()
            RoySnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).padding(spacing.medium))
        }
        tabs()
    }
}
