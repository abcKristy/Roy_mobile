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
import com.example.roy.presentation.theme.RoyTheme

@Preview(name = "Fullscreen error light", widthDp = 412, heightDp = 915)
@Composable
fun RoyErrorLightPreview() {
    RoyTheme(darkTheme = false) { ErrorPreviewContent() }
}

@Preview(name = "Fullscreen error dark", widthDp = 412, heightDp = 915)
@Composable
fun RoyErrorDarkPreview() {
    RoyTheme(darkTheme = true) { ErrorPreviewContent() }
}

@Preview(name = "Disabled retry light", widthDp = 412, heightDp = 915)
@Composable
fun RoyErrorDisabledLightPreview() {
    RoyTheme(darkTheme = false) { ErrorPreviewContent(isRetryEnabled = false) }
}

@Preview(name = "Disabled retry dark", widthDp = 412, heightDp = 915)
@Composable
fun RoyErrorDisabledDarkPreview() {
    RoyTheme(darkTheme = true) { ErrorPreviewContent(isRetryEnabled = false) }
}

@Preview(name = "Long error light", widthDp = 320, heightDp = 480, fontScale = 2f)
@Composable
fun RoyErrorLongLightPreview() {
    RoyTheme(darkTheme = false) { ErrorPreviewContent(isLongMessage = true) }
}

@Preview(name = "Long error dark", widthDp = 320, heightDp = 480, fontScale = 2f)
@Composable
fun RoyErrorLongDarkPreview() {
    RoyTheme(darkTheme = true) { ErrorPreviewContent(isLongMessage = true) }
}

@Preview(name = "Inline error light")
@Composable
fun RoyErrorInlineLightPreview() {
    RoyTheme(darkTheme = false) { InlineErrorPreview() }
}

@Preview(name = "Inline error dark")
@Composable
fun RoyErrorInlineDarkPreview() {
    RoyTheme(darkTheme = true) { InlineErrorPreview() }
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
    Box(Modifier.background(RoyTheme.colors.background).padding(RoyTheme.dimensions.spacing.medium)) {
        ErrorState("Проверьте подключение к интернету.", false, {})
    }
}
