package com.example.roy.presentation.shell

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import com.example.roy.presentation.components.overlays.AppSnackbarHostState
import com.example.roy.presentation.navigation.MainTab
import com.example.roy.presentation.theme.AppTheme

@Preview(name = "App shell light")
@Composable
private fun AppRootLightPreview() {
    AppTheme(darkTheme = false) { RootPreviewContent(MainTab.Map) }
}

@Preview(name = "App shell dark")
@Composable
private fun AppRootDarkPreview() {
    AppTheme(darkTheme = true) { RootPreviewContent(MainTab.Chats) }
}

@Composable
private fun RootPreviewContent(tab: MainTab) {
    AppShellLayout(
        snackbar = remember { AppSnackbarHostState() },
        tabs = { AppRootView(AppRootViewState(tab), eventHandler = {}) },
        content = {},
    )
}
