package com.example.roy.presentation.chat

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.roy.domain.chat.ChatDetail
import com.example.roy.domain.chat.ChatMessage
import com.example.roy.domain.chat.ChatMessageAuthor
import com.example.roy.domain.meetings.MeetingProposal
import com.example.roy.presentation.meetings.PinnedMeeting
import com.example.roy.presentation.components.preview.RoyPreviewSurface as RoyTheme
import kotlin.time.Instant
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.meetings_title

@Preview
@Composable
private fun TopicChatLightPreview() {
    RoyTheme(darkTheme = false) { TopicChatView(previewState()) {} }
}

@Preview
@Composable
private fun TopicChatDarkPreview() {
    RoyTheme(darkTheme = true) { TopicChatView(previewState()) {} }
}

private fun previewState(): TopicChatViewState {
    val time = Instant.parse("2026-11-12T15:00:00Z")
    return TopicChatViewState(
        detail = ChatDetail("chat", "point", "topic", "Футбол", "Садовая улица, 12", "self", 1, 2),
        messages = listOf(
            ChatMessage("c", "chat", 3, "text", ChatMessageAuthor("self", "Я", null), "Хорошо, скоро буду", null, time),
            ChatMessage("b", "chat", 2, "text", ChatMessageAuthor("other", "Ирина", null), "Увидимся у входа.", null, time),
            ChatMessage("a", "chat", 1, "system", null, null, "member_joined", time),
        ),
        isLoading = false,
    )
}

@Preview(name = "Чат — компактный, крупный шрифт", widthDp = 320, heightDp = 640, fontScale = 2f)
@Composable
private fun TopicChatCompactPreview() {
    RoyTheme(darkTheme = false) { TopicChatView(previewState()) {} }
}

@Preview(name = "Чат — действия, тёмная тема", widthDp = 360, heightDp = 640)
@Composable
private fun TopicChatActionsPreview() {
    RoyTheme(darkTheme = true) { TopicChatView(previewState().copy(isActionsExpanded = true)) {} }
}

@Preview(name = "Чат — длинный заголовок, действия, светлая тема", widthDp = 320, heightDp = 640, fontScale = 2f)
@Composable
private fun TopicChatCompactMeetingActionsPreview() {
    TopicChatCompactMeetingPreview(darkTheme = false, isActionsExpanded = true)
}

@Preview(name = "Чат — длинный заголовок, закреп, тёмная тема", widthDp = 320, heightDp = 640, fontScale = 2f)
@Composable
private fun TopicChatCompactPinnedMeetingPreview() {
    TopicChatCompactMeetingPreview(darkTheme = true, isActionsExpanded = false)
}

@Preview(name = "Чат — длинный заголовок, действия, тёмная тема", widthDp = 320, heightDp = 640, fontScale = 2f)
@Composable
private fun TopicChatCompactMeetingActionsDarkPreview() {
    TopicChatCompactMeetingPreview(darkTheme = true, isActionsExpanded = true)
}

@Preview(name = "Чат — длинный заголовок, закреп, светлая тема", widthDp = 320, heightDp = 640, fontScale = 2f)
@Composable
private fun TopicChatCompactPinnedMeetingLightPreview() {
    TopicChatCompactMeetingPreview(darkTheme = false, isActionsExpanded = false)
}

@Composable
private fun TopicChatCompactMeetingPreview(darkTheme: Boolean, isActionsExpanded: Boolean, isOffline: Boolean = false) {
    val proposal = MeetingProposal(
        id = "preview-proposal",
        chatId = "chat",
        proposedByUserId = "other",
        startsAt = Instant.parse("2026-11-21T18:45:00Z"),
        endsAt = Instant.parse("2026-11-21T20:15:00Z"),
        status = "ready_to_book",
        goingCount = 3,
        viewerGoing = true,
        booking = null,
        revision = 3,
        createdAt = Instant.parse("2026-11-20T15:00:00Z"),
        updatedAt = Instant.parse("2026-11-20T15:30:00Z"),
    )
    val state = previewState().let { sample ->
        sample.copy(
            detail = sample.detail?.copy(
                topicLabel = "Настольные игры и встречи с соседями",
                address = "Москва, сквер у Кремлёвской набережной, рядом с центральным входом",
                currentProposalId = proposal.id,
                currentProposalRevision = proposal.revision,
            ),
            isActionsExpanded = isActionsExpanded,
            isOnline = !isOffline,
            cachedFetchedAt = if (isOffline) Instant.parse("2026-11-21T09:00:00Z") else null,
        )
    }
    RoyTheme(darkTheme = darkTheme) {
        TopicChatView(
            viewState = state,
            meetingAction = {
                TopicChatMenuItem(
                    label = stringResource(Res.string.meetings_title),
                    onClick = {},
                    isEnabled = state.canInteract,
                )
            },
            pinnedMeeting = { PinnedMeeting(proposal = proposal, onOpen = {}) },
            eventHandler = {},
        )
    }
}

@Preview(name = "Чат — офлайн, действия, светлая тема", widthDp = 320, heightDp = 640, fontScale = 2f)
@Composable
private fun TopicChatOfflineActionsLightPreview() {
    TopicChatCompactMeetingPreview(darkTheme = false, isActionsExpanded = true, isOffline = true)
}

@Preview(name = "Чат — офлайн, действия, тёмная тема", widthDp = 320, heightDp = 640, fontScale = 2f)
@Composable
private fun TopicChatOfflineActionsDarkPreview() {
    TopicChatCompactMeetingPreview(darkTheme = true, isActionsExpanded = true, isOffline = true)
}

@Preview(name = "Чат — офлайн, закреп, светлая тема", widthDp = 320, heightDp = 640, fontScale = 2f)
@Composable
private fun TopicChatOfflinePinnedLightPreview() {
    TopicChatCompactMeetingPreview(darkTheme = false, isActionsExpanded = false, isOffline = true)
}

@Preview(name = "Чат — офлайн, закреп, тёмная тема", widthDp = 320, heightDp = 640, fontScale = 2f)
@Composable
private fun TopicChatOfflinePinnedDarkPreview() {
    TopicChatCompactMeetingPreview(darkTheme = true, isActionsExpanded = false, isOffline = true)
}

@Preview(name = "Чат — загрузка сохранённой истории, светлая тема", widthDp = 412, heightDp = 915)
@Composable
private fun TopicChatHistoryLoadingLightPreview() {
    RoyTheme(darkTheme = false) { TopicChatView(previewState().copy(isLoading = true)) {} }
}

@Preview(name = "Чат — загрузка сохранённой истории, тёмная тема", widthDp = 412, heightDp = 915)
@Composable
private fun TopicChatHistoryLoadingDarkPreview() {
    RoyTheme(darkTheme = true) { TopicChatView(previewState().copy(isLoading = true)) {} }
}

@Preview(name = "Чат — сохранённая история только для чтения, светлая тема", widthDp = 412, heightDp = 915)
@Composable
private fun TopicChatCachedReadOnlyLightPreview() {
    RoyTheme(darkTheme = false) { TopicChatView(previewReadOnlyState()) {} }
}

@Preview(name = "Чат — сохранённая история только для чтения, тёмная тема", widthDp = 412, heightDp = 915)
@Composable
private fun TopicChatCachedReadOnlyDarkPreview() {
    RoyTheme(darkTheme = true) { TopicChatView(previewReadOnlyState()) {} }
}

private fun previewReadOnlyState() = previewState().copy(
    isOnline = false,
    cachedFetchedAt = Instant.parse("2026-11-12T15:00:00Z"),
)
