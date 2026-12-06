package com.example.roy.presentation.chat

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.roy.presentation.components.preview.AppPreviewSurface as AppTheme

@Preview(name = "Жалоба — светлая тема")
@Composable
private fun ChatReportLightPreview() = ChatReportPreview(false)

@Preview(name = "Жалоба — тёмная тема")
@Composable
private fun ChatReportDarkPreview() = ChatReportPreview(true)

@Composable
private fun ChatReportPreview(darkTheme: Boolean) {
    AppTheme(darkTheme = darkTheme) {
        ChatReportView(ChatReportTarget("participant", "Участник"), ChatReportState(), eventHandler = {})
    }
}

@Preview(name = "Жалоба — длинное имя, крупный шрифт", widthDp = 320, heightDp = 480, fontScale = 2f)
@Composable
private fun ChatReportLongTargetPreview() {
    AppTheme(darkTheme = false) {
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
    AppTheme(darkTheme = true) {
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
    AppTheme(darkTheme = false) {
        ChatReportView(
            target = ChatReportTarget("participant", "Участник"),
            viewState = ChatReportState(feedback = ChatReportFeedback.Submitted),
            eventHandler = {},
        )
    }
}
