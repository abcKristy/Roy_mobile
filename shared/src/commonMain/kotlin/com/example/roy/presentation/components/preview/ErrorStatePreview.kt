package com.example.roy.presentation.components.preview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.roy.presentation.components.feedback.ErrorMode
import com.example.roy.presentation.components.feedback.ErrorState
import com.example.roy.presentation.components.feedback.LoadingMode
import com.example.roy.presentation.components.feedback.LoadingState
import com.example.roy.presentation.theme.AppTheme

@Preview(name = "Fullscreen error light", widthDp = 412, heightDp = 915)
@Composable
fun AppErrorLightPreview() {
    AppTheme(darkTheme = false) { ErrorPreviewContent() }
}

@Preview(name = "Fullscreen error dark", widthDp = 412, heightDp = 915)
@Composable
fun AppErrorDarkPreview() {
    AppTheme(darkTheme = true) { ErrorPreviewContent() }
}

@Preview(name = "Disabled retry light", widthDp = 412, heightDp = 915)
@Composable
fun AppErrorDisabledLightPreview() {
    AppTheme(darkTheme = false) { ErrorPreviewContent(isRetryEnabled = false) }
}

@Preview(name = "Disabled retry dark", widthDp = 412, heightDp = 915)
@Composable
fun AppErrorDisabledDarkPreview() {
    AppTheme(darkTheme = true) { ErrorPreviewContent(isRetryEnabled = false) }
}

@Preview(name = "Long error light", widthDp = 320, heightDp = 480, fontScale = 2f)
@Composable
fun AppErrorLongLightPreview() {
    AppTheme(darkTheme = false) { ErrorPreviewContent(isLongMessage = true) }
}

@Preview(name = "Long error dark", widthDp = 320, heightDp = 480, fontScale = 2f)
@Composable
fun AppErrorLongDarkPreview() {
    AppTheme(darkTheme = true) { ErrorPreviewContent(isLongMessage = true) }
}

@Preview(name = "Inline error light")
@Composable
fun AppErrorInlineLightPreview() {
    AppTheme(darkTheme = false) { InlineErrorPreview() }
}

@Preview(name = "Inline error dark")
@Composable
fun AppErrorInlineDarkPreview() {
    AppTheme(darkTheme = true) { InlineErrorPreview() }
}

@Composable
private fun ErrorPreviewContent(isRetryEnabled: Boolean = true, isLongMessage: Boolean = false) {
    var isRetrying by remember { mutableStateOf(false) }
    if (isRetrying) {
        LoadingState(LoadingMode.Fullscreen, "Загрузка")
    } else {
        ErrorState(
            safeMessage = if (isLongMessage) {
                "Не удалось загрузить встречи рядом. Проверьте подключение к интернету и попробуйте снова, когда сеть станет доступна."
            } else "Не удалось войти. Проверьте сеть и попробуйте снова.",
            isRetryEnabled = isRetryEnabled,
            onRetry = { isRetrying = true },
            mode = ErrorMode.Fullscreen,
        )
    }
}

@Composable
private fun InlineErrorPreview() {
    Box(Modifier.background(AppTheme.colors.background).padding(AppTheme.dimensions.spacing.medium)) {
        ErrorState("Проверьте подключение к интернету.", false, {})
    }
}
