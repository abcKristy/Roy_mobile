package com.example.roy.presentation.chat

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.roy.presentation.components.preview.RoyPreviewSurface as RoyTheme

@Preview(name = "Жалоба — светлая тема")
@Composable
private fun ChatReportLightPreview() = ChatReportPreview(false)

@Preview(name = "Жалоба — тёмная тема")
@Composable
private fun ChatReportDarkPreview() = ChatReportPreview(true)

@Composable
private fun ChatReportPreview(darkTheme: Boolean) {
    RoyTheme(darkTheme = darkTheme) {
        ChatReportView(ChatReportTarget("participant", "Участник"), ChatReportState(), eventHandler = {})
    }
}

@Preview(name = "Жалоба — длинное имя, крупный шрифт", widthDp = 320, heightDp = 480, fontScale = 2f)
@Composable
private fun ChatReportLongTargetPreview() {
    RoyTheme(darkTheme = false) {
        ChatReportView(
            target = ChatReportTarget("participant", "Александра с длинным отображаемым именем"),
            viewState = ChatReportState(reason = "Опишу причину жалобы", feedback = ChatReportFeedback.Retry),
            eventHandler = {},
        )
    }
}

@Preview(name = "Жалоба — отправка, тёмная тема")
@Composable
private fun ChatReportSubmittingPreview() {
    RoyTheme(darkTheme = true) {
        ChatReportView(
            target = ChatReportTarget("participant", "Участник"),
            viewState = ChatReportState(reason = "Причина жалобы", isSubmitting = true),
            eventHandler = {},
        )
    }
}

@Preview(name = "Жалоба — результат, светлая тема")
@Composable
private fun ChatReportSubmittedPreview() {
    RoyTheme(darkTheme = false) {
        ChatReportView(
            target = ChatReportTarget("participant", "Участник"),
            viewState = ChatReportState(feedback = ChatReportFeedback.Submitted),
            eventHandler = {},
        )
    }
}
