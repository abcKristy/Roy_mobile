package com.example.roy.presentation.chat

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.roy.presentation.components.preview.RoyPreviewSurface

@Preview(name = "Выход из чата — светлая тема", widthDp = 412, heightDp = 915)
@Composable
private fun ChatLeaveLightPreview() {
    RoyPreviewSurface(darkTheme = false) { ChatLeaveDialog(isLeaving = false, eventHandler = {}) }
}

@Preview(name = "Выход из чата — тёмная тема", widthDp = 412, heightDp = 915)
@Composable
private fun ChatLeaveDarkPreview() {
    RoyPreviewSurface(darkTheme = true) { ChatLeaveDialog(isLeaving = false, eventHandler = {}) }
}

@Preview(name = "Выход из чата — отправка, крупный шрифт", widthDp = 320, heightDp = 480, fontScale = 2f)
@Composable
private fun ChatLeaveSubmittingPreview() {
    RoyPreviewSurface(darkTheme = false) { ChatLeaveDialog(isLeaving = true, eventHandler = {}) }
}
