package com.example.roy.presentation.chat

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.roy.domain.chat.ChatMessage
import com.example.roy.domain.chat.ChatMessageAuthor
import com.example.roy.presentation.components.preview.AppPreviewSurface
import kotlin.time.Instant

@Preview(name = "Поиск — результаты, светлая тема", widthDp = 412, heightDp = 915)
@Composable
private fun ChatSearchLightPreview() {
    AppPreviewSurface(darkTheme = false) { TopicChatView(TopicChatViewState(search = searchPreviewState(), isLoading = false)) {} }
}

@Preview(name = "Поиск — результаты, тёмная тема", widthDp = 412, heightDp = 915)
@Composable
private fun ChatSearchDarkPreview() {
    AppPreviewSurface(darkTheme = true) { TopicChatView(TopicChatViewState(search = searchPreviewState(), isLoading = false)) {} }
}

@Preview(name = "Поиск — компактный, крупный шрифт", widthDp = 320, heightDp = 480, fontScale = 2f)
@Composable
private fun ChatSearchCompactPreview() {
    AppPreviewSurface(darkTheme = false) {
        TopicChatView(TopicChatViewState(
            search = TopicChatSearch(query = "встреча", hasSearched = true, issue = TopicChatIssue.Network),
            isLoading = false,
        )) {}
    }
}

private fun searchPreviewState() = TopicChatSearch(
    query = "вход",
    results = listOf(
        ChatMessage(
            "result", "chat", 1, "text", ChatMessageAuthor("other", "Ирина", null),
            "Увидимся у входа в парк.", null, Instant.parse("2026-12-04T10:00:00Z"),
        ),
    ),
    hasSearched = true,
    nextCursor = "next",
)

@Preview(name = "Поиск — запрос выполняется, светлая тема", widthDp = 412, heightDp = 915)
@Composable
private fun ChatSearchPendingLightPreview() {
    AppPreviewSurface(darkTheme = false) {
        TopicChatView(TopicChatViewState(search = TopicChatSearch(query = "вход", isLoading = true))) {}
    }
}

@Preview(name = "Поиск — ошибка следующей страницы, тёмная тема", widthDp = 412, heightDp = 915)
@Composable
private fun ChatSearchPageErrorDarkPreview() {
    AppPreviewSurface(darkTheme = true) {
        TopicChatView(TopicChatViewState(
            search = searchPreviewState().copy(issue = TopicChatIssue.Network),
            isLoading = false,
        )) {}
    }
}
