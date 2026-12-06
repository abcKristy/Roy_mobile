package com.example.roy.presentation.components.preview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.roy.presentation.components.feedback.LoadingMode
import com.example.roy.presentation.components.feedback.LoadingState
import com.example.roy.presentation.theme.AppTheme

@Preview(name = "Content loading light", widthDp = 412, heightDp = 915)
@Composable
fun AppLoadingLightPreview() {
    AppTheme(darkTheme = false) { LoadingState(LoadingMode.Fullscreen, "Загрузка") }
}

@Preview(name = "Content loading dark", widthDp = 412, heightDp = 915)
@Composable
fun AppLoadingDarkPreview() {
    AppTheme(darkTheme = true) { LoadingState(LoadingMode.Fullscreen, "Загрузка") }
}

@Preview(name = "Inline loading light")
@Composable
fun AppLoadingInlineLightPreview() {
    AppTheme(darkTheme = false) { InlineLoadingPreview() }
}

@Preview(name = "Inline loading dark")
@Composable
fun AppLoadingInlineDarkPreview() {
    AppTheme(darkTheme = true) { InlineLoadingPreview() }
}

@Composable
private fun InlineLoadingPreview() {
    Box(Modifier.background(AppTheme.colors.background).padding(AppTheme.dimensions.spacing.medium)) {
        LoadingState(LoadingMode.Inline, "Загружаем встречи рядом")
    }
}
