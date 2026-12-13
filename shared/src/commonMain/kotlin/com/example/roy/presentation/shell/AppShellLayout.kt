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
import com.example.roy.presentation.components.overlays.AppSnackbarHost
import com.example.roy.presentation.components.overlays.AppSnackbarHostState
import com.example.roy.presentation.theme.AppTheme

@Composable
internal fun AppShellLayout(
    snackbar: AppSnackbarHostState,
    isSnackbarAtTop: Boolean = false,
    tabs: @Composable () -> Unit,
    content: @Composable () -> Unit,
) {
    val colors = AppTheme.colors
    val spacing = AppTheme.dimensions.spacing
    val insets = WindowInsets.safeDrawing
    val horizontalInsets = insets.only(WindowInsetsSides.Horizontal)
    Column(Modifier.fillMaxSize().background(colors.background)
        .windowInsetsPadding(insets.only(WindowInsetsSides.Top + WindowInsetsSides.Bottom))) {
        Box(Modifier.weight(1f).fillMaxWidth().windowInsetsPadding(horizontalInsets)) {
            content()
            AppSnackbarHost(
                state = snackbar,
                modifier = Modifier.align(if (isSnackbarAtTop) Alignment.TopCenter else Alignment.BottomCenter)
                    .padding(spacing.medium),
                isOpaque = isSnackbarAtTop,
            )
        }
        tabs()
    }
}
