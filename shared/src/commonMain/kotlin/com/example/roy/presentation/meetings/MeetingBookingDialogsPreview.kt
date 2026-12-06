package com.example.roy.presentation.meetings

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.roy.domain.meetings.MeetingOverlap
import com.example.roy.domain.meetings.MeetingProposal
import com.example.roy.presentation.theme.AppTheme
import kotlin.time.Instant

@Preview(name = "Booking confirmation light")
@Composable
private fun MeetingBookingLightPreview() = MeetingBookingPanelPreview(false)

@Preview(name = "Booking confirmation dark")
@Composable
private fun MeetingBookingDarkPreview() = MeetingBookingPanelPreview(true)

@Preview(name = "Booking confirmation compact", widthDp = 320, heightDp = 640, fontScale = 2f)
@Composable
private fun MeetingBookingCompactPreview() = MeetingBookingPanelPreview(false)

@Preview(name = "Booking overlap light")
@Composable
private fun MeetingBookingOverlapLightPreview() = MeetingBookingOverlapPanelPreview(false)

@Preview(name = "Booking overlap dark")
@Composable
private fun MeetingBookingOverlapDarkPreview() = MeetingBookingOverlapPanelPreview(true)

@Preview(name = "Booking overlap compact", widthDp = 320, heightDp = 640, fontScale = 2f)
@Composable
private fun MeetingBookingOverlapCompactPreview() = MeetingBookingOverlapPanelPreview(true)

@Composable
private fun MeetingBookingPanelPreview(darkTheme: Boolean) {
    AppTheme(darkTheme = darkTheme) {
        MeetingBookingConfirmationPanel(
            proposal = bookingDialogPreviewProposal(),
            issue = null,
            isEnabled = true,
            isSubmitting = false,
            onConfirm = {},
            onDismiss = {},
        )
    }
}

@Composable
private fun MeetingBookingOverlapPanelPreview(darkTheme: Boolean) {
    val proposal = bookingDialogPreviewProposal()
    AppTheme(darkTheme = darkTheme) {
        MeetingOverlapConfirmationPanel(
            conflicts = listOf(MeetingOverlap(
                bookingId = "preview-conflicting-booking",
                proposalId = "preview-conflicting-proposal",
                startsAt = proposal.startsAt,
                endsAt = proposal.endsAt,
                bookedAt = proposal.createdAt,
                bookingOrder = 1,
            )),
            issue = null,
            isEnabled = true,
            isSubmitting = false,
            onConfirm = {},
            onDismiss = {},
        )
    }
}

private fun bookingDialogPreviewProposal(): MeetingProposal {
    val createdAt = Instant.parse("2026-12-04T10:00:00Z")
    return MeetingProposal(
        id = "preview-booking-proposal",
        chatId = "preview-booking-chat",
        proposedByUserId = "preview-author",
        startsAt = Instant.parse("2026-12-05T15:00:00Z"),
        endsAt = Instant.parse("2026-12-05T16:00:00Z"),
        status = "ready_to_book",
        goingCount = 3,
        viewerGoing = true,
        booking = null,
        revision = 2,
        createdAt = createdAt,
        updatedAt = createdAt,
    )
}
