package com.example.roy.presentation.chats

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.roy.domain.chat.ChatListItem
import com.example.roy.presentation.components.preview.AppPreviewSurface as AppTheme
import kotlin.time.Instant

@Preview(name = "Мои чаты — светлая тема")
@Composable
private fun ChatListLightPreview() = ChatListPreview(false)

@Preview(name = "Мои чаты — тёмная тема")
@Composable
private fun ChatListDarkPreview() = ChatListPreview(true)

@Composable
private fun ChatListPreview(darkTheme: Boolean) {
    val timestamp = Instant.parse("2026-11-15T11:00:00Z")
    val row = ChatListItem(
        "chat", "point", "topic", "football", "Футбол", "Тестовый сквер, 1",
        "Участник присоединился", timestamp, timestamp, 102,
    )
    AppTheme(darkTheme = darkTheme) {
        ChatListView(ChatListViewState(listOf(row), isLoading = false), eventHandler = {})
    }
}

@Preview(name = "Чаты — пусто, светлая тема")
@Composable
private fun ChatListEmptyPreview() {
    AppTheme(darkTheme = false) { ChatListView(ChatListViewState(isLoading = false), {}) }
}

@Preview(name = "Чаты — крупный шрифт", widthDp = 320, heightDp = 640, fontScale = 2f)
@Composable
private fun ChatListCompactPreview() = ChatListPreview(true)

@Preview(name = "Чаты — загрузка, светлая тема")
@Composable
private fun ChatListLoadingLightPreview() {
    AppTheme(darkTheme = false) { ChatListView(ChatListViewState(), {}) }
}

@Preview(name = "Чаты — загрузка, тёмная тема")
@Composable
private fun ChatListLoadingDarkPreview() {
    AppTheme(darkTheme = true) { ChatListView(ChatListViewState(), {}) }
}

@Preview(name = "Чаты — пусто, тёмная тема")
@Composable
private fun ChatListEmptyDarkPreview() {
    AppTheme(darkTheme = true) { ChatListView(ChatListViewState(isLoading = false), {}) }
}

@Preview(name = "Чаты — ошибка, светлая тема")
@Composable
private fun ChatListErrorLightPreview() {
    AppTheme(darkTheme = false) {
        ChatListView(ChatListViewState(isLoading = false, error = com.example.roy.domain.auth.AuthErrorCode.ServiceUnavailable), {})
    }
}

@Preview(name = "Чаты — ошибка, тёмная тема")
@Composable
private fun ChatListErrorDarkPreview() {
    AppTheme(darkTheme = true) {
        ChatListView(ChatListViewState(isLoading = false, error = com.example.roy.domain.auth.AuthErrorCode.ServiceUnavailable), {})
    }
}