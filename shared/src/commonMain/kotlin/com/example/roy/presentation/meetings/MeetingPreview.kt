package com.example.roy.presentation.meetings

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.roy.domain.meetings.MeetingOverlap
import com.example.roy.domain.meetings.MeetingProposal
import com.example.roy.presentation.theme.AppTheme
import kotlin.time.Instant

@Preview(name = "Meetings light")
@Composable
private fun MeetingLightPreview() {
    AppTheme(darkTheme = false) {
        MeetingDialogs(MeetingViewState(sheet = MeetingSheet.List, canCreate = true), {})
    }
}

@Preview(name = "Meetings dark")
@Composable
private fun MeetingDarkPreview() {
    AppTheme(darkTheme = true) {
        MeetingDialogs(MeetingViewState(sheet = MeetingSheet.List, canCreate = true), {})
    }
}

@Preview(name = "Список встреч — ошибка обновления, светлая тема")
@Composable
private fun MeetingCachedListErrorLightPreview() = MeetingCachedListErrorPreview(false)

@Preview(name = "Список встреч — ошибка обновления, тёмная тема")
@Composable
private fun MeetingCachedListErrorDarkPreview() = MeetingCachedListErrorPreview(true)

@Composable
private fun MeetingCachedListErrorPreview(darkTheme: Boolean) {
    val start = Instant.parse("2026-11-23T12:00:00Z")
    val proposal = MeetingProposal(
        id = "preview-cached-proposal",
        chatId = "preview-chat",
        proposedByUserId = "preview-author",
        startsAt = start,
        endsAt = Instant.parse("2026-11-23T13:00:00Z"),
        status = "voting",
        goingCount = 1,
        viewerGoing = false,
        booking = null,
        revision = 1L,
        createdAt = start,
        updatedAt = start,
    )
    AppTheme(darkTheme = darkTheme) {
        MeetingDialogs(
            MeetingViewState(
                sheet = MeetingSheet.List,
                proposals = listOf(proposal),
                issue = MeetingIssue.Unavailable,
                isOnline = true,
                isLoading = false,
            ),
            {},
        )
    }
}

@Preview(name = "Пересечение броней — светлая тема")
@Composable
private fun MeetingOverlapLightPreview() {
    AppTheme(darkTheme = false) {
        MeetingDialogs(overlapPreviewState(), {})
    }
}

@Preview(name = "Создание встречи — компактный, светлая тема", widthDp = 320, heightDp = 640, fontScale = 2f)
@Composable
private fun MeetingCreateCompactLightPreview() = MeetingCreateCompactPreview(false)

@Preview(name = "Создание встречи — компактный, тёмная тема", widthDp = 320, heightDp = 640, fontScale = 2f)
@Composable
private fun MeetingCreateCompactDarkPreview() = MeetingCreateCompactPreview(true)

@Composable
private fun MeetingCreateCompactPreview(darkTheme: Boolean) {
    AppTheme(darkTheme = darkTheme) {
        MeetingDialogs(
            MeetingViewState(
                sheet = MeetingSheet.Create,
                draft = MeetingDraft(date = "2026-11-23", time = "18:30", durationMinutes = 60),
                canCreate = true,
            ),
            {},
        )
    }
}

@Preview(name = "Пересечение броней — компактный, крупный шрифт", widthDp = 320, heightDp = 640, fontScale = 2f)
@Composable
private fun MeetingOverlapCompactDarkPreview() {
    AppTheme(darkTheme = true) {
        MeetingDialogs(overlapPreviewState(), {})
    }
}

private fun overlapPreviewState(): MeetingViewState {
    val proposalId = "preview-proposal"
    val conflicts = listOf(
        MeetingOverlap(
            bookingId = "preview-booking-first",
            proposalId = "preview-conflict-first",
            startsAt = Instant.parse("2026-11-21T18:00:00Z"),
            endsAt = Instant.parse("2026-11-21T19:00:00Z"),
            bookedAt = Instant.parse("2026-11-20T15:00:00Z"),
            bookingOrder = 1,
        ),
        MeetingOverlap(
            bookingId = "preview-booking-second",
            proposalId = "preview-conflict-second",
            startsAt = Instant.parse("2026-11-21T18:30:00Z"),
            endsAt = Instant.parse("2026-11-21T20:00:00Z"),
            bookedAt = Instant.parse("2026-11-20T15:30:00Z"),
            bookingOrder = 2,
        ),
    )
    return MeetingViewState(
        sheet = MeetingSheet.Overlap(proposalId = proposalId, conflicts = conflicts),
        isOnline = true,
        bookableIds = setOf(proposalId),
    )
}
