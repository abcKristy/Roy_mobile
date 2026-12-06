package com.example.roy.presentation.meetings

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.roy.domain.meetings.MeetingProposal
import com.example.roy.presentation.theme.AppTheme
import kotlin.time.Instant

@Preview(name = "Дата и время встречи — светлая тема", widthDp = 412, heightDp = 915)
@Composable
private fun MeetingCreateLightPreview() = MeetingCreatePreview(false)

@Preview(name = "Дата и время встречи — тёмная тема", widthDp = 412, heightDp = 915)
@Composable
private fun MeetingCreateDarkPreview() = MeetingCreatePreview(true)

@Composable
private fun MeetingCreatePreview(darkTheme: Boolean) {
    AppTheme(darkTheme = darkTheme) {
        MeetingDialogs(
            MeetingViewState(
                sheet = MeetingSheet.Create,
                draft = MeetingDraft(date = "2030-12-05", time = "18:30", durationMinutes = 90),
                canCreate = true,
            ),
            {},
        )
    }
}

@Preview(name = "Закрыть опрос — светлая тема", widthDp = 412, heightDp = 915)
@Composable
private fun MeetingCloseLightPreview() = MeetingClosePreview(false)

@Preview(name = "Закрыть опрос — тёмная тема", widthDp = 412, heightDp = 915)
@Composable
private fun MeetingCloseDarkPreview() = MeetingClosePreview(true)

@Preview(name = "Закрыть опрос — крупный шрифт", widthDp = 320, heightDp = 640, fontScale = 2f)
@Composable
private fun MeetingCloseCompactPreview() = MeetingClosePreview(false)

@Composable
private fun MeetingClosePreview(darkTheme: Boolean) {
    val start = Instant.parse("2030-12-05T15:30:00Z")
    val proposal = MeetingProposal(
        id = "preview-close-proposal",
        chatId = "preview-chat",
        proposedByUserId = "preview-author",
        startsAt = start,
        endsAt = Instant.parse("2030-12-05T17:00:00Z"),
        status = "voting",
        goingCount = 1,
        viewerGoing = true,
        booking = null,
        revision = 1L,
        createdAt = start,
        updatedAt = start,
    )
    AppTheme(darkTheme = darkTheme) {
        MeetingDialogs(
            MeetingViewState(
                sheet = MeetingSheet.Close(proposal.id),
                selectedProposal = proposal,
                viewerId = proposal.proposedByUserId,
                closableIds = setOf(proposal.id),
            ),
            {},
        )
    }
}
