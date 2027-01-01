package com.example.roy.presentation.components.preview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.roy.presentation.components.SecondaryButton
import com.example.roy.presentation.components.overlays.AppSnackbarAction
import com.example.roy.presentation.components.overlays.AppSnackbarHostState
import com.example.roy.presentation.components.overlays.AppSnackbarMessage
import com.example.roy.presentation.navigation.MainTab
import com.example.roy.presentation.navigation.MainTabs
import com.example.roy.presentation.shell.AppShellLayout
import com.example.roy.presentation.theme.AppTheme

@Preview(name = "Snackbar light")
@Composable
fun AppSnackbarLightPreview() {
    SnackbarPreviewContent(initialDark = false)
}

@Preview(name = "Snackbar dark")
@Composable
fun AppSnackbarDarkPreview() {
    SnackbarPreviewContent(initialDark = true)
}

@Composable
private fun SnackbarPreviewContent(initialDark: Boolean, isAtTop: Boolean = false) {
    val state = remember { AppSnackbarHostState() }
    var dark by remember { mutableStateOf(initialDark) }
    var isActionHandled by remember { mutableStateOf(false) }
    val first = AppSnackbarMessage(1, "Нет точек по фильтру", durationMillis = 20_000)
    val second = AppSnackbarMessage(2, "Показано новое сообщение", durationMillis = 8_000)
    val action = AppSnackbarMessage(
        id = 3,
        text = "Фильтр применён",
        action = AppSnackbarAction("Сбросить") { isActionHandled = true },
        durationMillis = 20_000,
    )
    AppTheme(darkTheme = dark) {
        val spacing = AppTheme.dimensions.spacing
        val colors = AppTheme.colors
        AppShellLayout(snackbar = state, isSnackbarAtTop = isAtTop, tabs = { MainTabs(MainTab.Map, onTabSelected = {}) }) {
            Column(
                modifier = Modifier.padding(spacing.medium),
                verticalArrangement = Arrangement.spacedBy(spacing.small),
            ) {
                SecondaryButton("Показать", onClick = { state.show(first) })
                SecondaryButton("Заменить", onClick = { state.show(second) })
                SecondaryButton("Сменить тему", onClick = { dark = !dark })
                SecondaryButton("Добавить действие", onClick = { state.show(action) })
                if (isActionHandled) {
                    BasicText("Фильтр сброшен", style = AppTheme.typography.body.copy(color = colors.textPrimary))
                }
            }
        }
    }
}

@Preview(name = "Opaque map snackbar light")
@Composable
fun MapSnackbarLightPreview() = SnackbarPreviewContent(initialDark = false, isAtTop = true)

@Preview(name = "Opaque map snackbar dark")
@Composable
fun MapSnackbarDarkPreview() = SnackbarPreviewContent(initialDark = true, isAtTop = true)
