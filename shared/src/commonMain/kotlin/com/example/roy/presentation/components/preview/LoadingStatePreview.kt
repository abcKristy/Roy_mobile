package com.example.roy.presentation.components.preview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.roy.presentation.components.feedback.LoadingMode
import com.example.roy.presentation.components.feedback.LoadingState
import com.example.roy.presentation.theme.RoyTheme

@Preview(name = "Content loading light", widthDp = 412, heightDp = 915)
@Composable
fun RoyLoadingLightPreview() {
    RoyTheme(darkTheme = false) { LoadingState(LoadingMode.Fullscreen, "Загрузка") }
}

@Preview(name = "Content loading dark", widthDp = 412, heightDp = 915)
@Composable
fun RoyLoadingDarkPreview() {
    RoyTheme(darkTheme = true) { LoadingState(LoadingMode.Fullscreen, "Загрузка") }
}

@Preview(name = "Inline loading light")
@Composable
fun RoyLoadingInlineLightPreview() {
    RoyTheme(darkTheme = false) { InlineLoadingPreview() }
}

@Preview(name = "Inline loading dark")
@Composable
fun RoyLoadingInlineDarkPreview() {
    RoyTheme(darkTheme = true) { InlineLoadingPreview() }
}

@Composable
private fun InlineLoadingPreview() {
    Box(Modifier.background(RoyTheme.colors.background).padding(RoyTheme.dimensions.spacing.medium)) {
        LoadingState(LoadingMode.Inline, "Загружаем встречи рядом")
    }
}
