package com.example.roy.presentation.meetings

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.example.roy.domain.meetings.MeetingBooking
import com.example.roy.domain.meetings.MeetingProposal
import com.example.roy.presentation.components.PrimaryButton
import com.example.roy.presentation.components.SecondaryButton
import com.example.roy.presentation.components.TertiaryButton
import com.example.roy.presentation.components.cards.AppCard
import com.example.roy.presentation.components.feedback.LoadingMode
import com.example.roy.presentation.components.feedback.LoadingState
import com.example.roy.presentation.core.formatLocalDateTime
import com.example.roy.presentation.theme.AppTheme
import kotlin.time.Instant
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.meeting_browser_open_proposal
import roy.shared.generated.resources.meetings_book
import roy.shared.generated.resources.meetings_booking_active
import roy.shared.generated.resources.meetings_booking_cancelled
import roy.shared.generated.resources.meetings_booking_cancelled_at
import roy.shared.generated.resources.meetings_booking_number
import roy.shared.generated.resources.meetings_booking_yours
import roy.shared.generated.resources.meetings_booking_by_name
import roy.shared.generated.resources.meetings_booking_by_member
import roy.shared.generated.resources.meetings_cancel_closed_by_author
import roy.shared.generated.resources.meetings_cancel_insufficient_votes
import roy.shared.generated.resources.meetings_cancel_point_deleted
import roy.shared.generated.resources.meetings_interval
import roy.shared.generated.resources.meetings_list_across_days
import roy.shared.generated.resources.meetings_list_same_day
import roy.shared.generated.resources.meetings_row_collapsed
import roy.shared.generated.resources.meetings_row_expanded
import roy.shared.generated.resources.meetings_overlap_active
import roy.shared.generated.resources.meetings_overlap_other_priority
import roy.shared.generated.resources.meetings_overlap_own_priority
import roy.shared.generated.resources.meetings_pending
import roy.shared.generated.resources.meetings_pinned
import roy.shared.generated.resources.meetings_rebook
import roy.shared.generated.resources.meetings_status_booked
import roy.shared.generated.resources.meetings_status_closed
import roy.shared.generated.resources.meetings_status_ready
import roy.shared.generated.resources.meetings_status_unknown
import roy.shared.generated.resources.meetings_status_voting
import roy.shared.generated.resources.meetings_unvote
import roy.shared.generated.resources.meetings_vote
import roy.shared.generated.resources.meetings_vote_count
import roy.shared.generated.resources.meetings_voters

@Composable
internal fun PinnedMeeting(proposal: MeetingProposal, onOpen: () -> Unit) {
    val colors = AppTheme.colors
    val typography = AppTheme.typography
    AppCard(modifier = Modifier.fillMaxWidth(), onClick = onOpen) {
        BasicText(
            text = stringResource(Res.string.meetings_pinned),
            style = typography.bodySmall.copy(color = colors.textSecondary),
        )
        BasicText(
            text = meetingInterval(proposal.startsAt, proposal.endsAt),
            style = typography.bodySmall.copy(color = colors.textPrimary),
        )
        BasicText(stringResource(Res.string.meetings_vote_count, proposal.goingCount),
            style = typography.caption.copy(color = colors.textSecondary))
    }
}

@Composable
internal fun MeetingProposalCard(
    proposal: MeetingProposal,
    state: MeetingViewState,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    eventHandler: (MeetingViewEvent) -> Unit,
) {
    val colors = AppTheme.colors
    val dimensions = AppTheme.dimensions
    val spacing = dimensions.spacing
    val shape = RoundedCornerShape(dimensions.radii.card)
    val isPending = state.busyProposalId == proposal.id
    val isActionAllowed = state.isOnline && state.busyProposalId == null
    val expandedLabel = stringResource(if (isExpanded) Res.string.meetings_row_expanded else Res.string.meetings_row_collapsed)
    Column(Modifier.fillMaxWidth().clip(shape).background(colors.surfaceElevated).border(1.dp, colors.outline, shape)) {
        Row(
            Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onToggle)
                .semantics { stateDescription = expandedLabel }.padding(spacing.compact),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.small),
        ) {
            MeetingCalendarIcon()
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(spacing.extraSmall)) {
                BasicText(meetingListInterval(proposal.startsAt, proposal.endsAt),
                    style = AppTheme.typography.bodySmall.copy(color = colors.textPrimary))
                MeetingStatusPill(proposal.status)
            }
            MeetingListChevron(isExpanded)
        }
        if (isExpanded) {
            Column(
                Modifier.fillMaxWidth().padding(start = spacing.compact, end = spacing.compact, bottom = spacing.compact),
                verticalArrangement = Arrangement.spacedBy(spacing.extraSmall),
            ) {
                proposal.booking?.let { MeetingBookingDetails(it, state.viewerId) }
                BasicText(
                    stringResource(Res.string.meetings_vote_count, proposal.goingCount),
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    style = AppTheme.typography.bodySmall.copy(color = colors.textPrimary),
                )
                state.issue?.takeUnless { it == MeetingIssue.InvalidCursor }?.let { MeetingIssueText(it) }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(spacing.small)) {
                    SecondaryButton(
                        text = stringResource(Res.string.meetings_voters),
                        onClick = { eventHandler(MeetingViewEvent.OnVotersRequested(proposal.id)) },
                        isEnabled = isActionAllowed,
                    )
                    if (proposal.id in state.votableIds) {
                        val voteLabel = stringResource(if (proposal.viewerGoing) Res.string.meetings_unvote else Res.string.meetings_vote)
                        val onVote = { eventHandler(MeetingViewEvent.OnVote(proposal.id, !proposal.viewerGoing)) }
                        if (proposal.viewerGoing) SecondaryButton(voteLabel, onVote, isEnabled = isActionAllowed)
                        else PrimaryButton(voteLabel, onVote, isEnabled = isActionAllowed)
                    }
                }
                if (isPending) LoadingState(LoadingMode.Inline, stringResource(Res.string.meetings_pending))
                MeetingBookAction(proposal, state, eventHandler)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TertiaryButton(
                        label = stringResource(Res.string.meeting_browser_open_proposal),
                        onClick = { eventHandler(MeetingViewEvent.OnProposalSelected(proposal.id)) },
                        modifier = Modifier.weight(1f),
                        isEnabled = !isPending && state.busyProposalId == null,
                    )
                    if (proposal.id in state.closableIds) {
                        MeetingProposalActions(isActionAllowed) { eventHandler(MeetingViewEvent.OnCloseRequested(proposal.id)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun MeetingListChevron(isExpanded: Boolean) {
    val color = AppTheme.colors.textPrimary
    Canvas(Modifier.size(AppTheme.dimensions.iconSize).rotate(if (isExpanded) 180f else 0f)) {
        val unit = size.width / 24f
        drawPath(Path().apply {
            moveTo(6 * unit, 9 * unit)
            lineTo(12 * unit, 15 * unit)
            lineTo(18 * unit, 9 * unit)
        }, color, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
private fun meetingListInterval(start: Instant, end: Instant): String {
    val startDate = meetingLocalDateLabel(start)
    val startTime = meetingLocalClockTime(start)
    val endTime = meetingLocalClockTime(end)
    return if (meetingLocalDate(start) == meetingLocalDate(end)) {
        stringResource(Res.string.meetings_list_same_day, startDate, startTime, endTime)
    } else {
        stringResource(Res.string.meetings_list_across_days, startDate, startTime, meetingLocalDateLabel(end), endTime)
    }
}

@Composable
internal fun MeetingBookAction(proposal: MeetingProposal, state: MeetingViewState, eventHandler: (MeetingViewEvent) -> Unit) {
    if (proposal.id !in state.bookableIds) return
    PrimaryButton(
        text = stringResource(
            if (proposal.booking?.status == "cancelled") Res.string.meetings_rebook else Res.string.meetings_book,
        ),
        onClick = { eventHandler(MeetingViewEvent.OnBookRequested(proposal.id)) },
        modifier = Modifier.fillMaxWidth(),
        isEnabled = state.isOnline && state.busyProposalId == null,
    )
}

@Composable
internal fun MeetingBookingDetails(booking: MeetingBooking, viewerId: String?) {
    val colors = AppTheme.colors
    val type = AppTheme.typography
    val spacing = AppTheme.dimensions.spacing
    Column(Modifier.padding(vertical = spacing.extraSmall), verticalArrangement = Arrangement.spacedBy(spacing.extraSmall)) {
        when (booking.status) {
            "active" -> {
                BasicText(stringResource(Res.string.meetings_booking_active), style = type.body.copy(color = colors.textPrimary))
                BasicText(stringResource(Res.string.meetings_booking_number, booking.bookingOrder),
                    style = type.bodySmall.copy(color = colors.textSecondary))
                val owner = when {
                    viewerId != null && viewerId == booking.bookedByUserId -> stringResource(Res.string.meetings_booking_yours)
                    !booking.bookedByDisplayName.isNullOrBlank() -> stringResource(Res.string.meetings_booking_by_name, booking.bookedByDisplayName)
                    else -> stringResource(Res.string.meetings_booking_by_member)
                }
                BasicText(owner, style = type.bodySmall.copy(color = colors.textSecondary))
                if (booking.overlappingActive.isNotEmpty()) {
                    BasicText(stringResource(Res.string.meetings_overlap_active), style = type.body.copy(color = colors.textPrimary))
                    booking.overlappingActive.forEach { overlap ->
                        val priority = if (booking.bookingOrder < overlap.bookingOrder) {
                            Res.string.meetings_overlap_own_priority
                        } else {
                            Res.string.meetings_overlap_other_priority
                        }
                        BasicText(
                            stringResource(priority, meetingInterval(overlap.startsAt, overlap.endsAt)),
                            style = type.bodySmall.copy(color = colors.textSecondary),
                        )
                    }
                }
            }
            "cancelled" -> {
                BasicText(stringResource(Res.string.meetings_booking_cancelled), style = type.body.copy(color = colors.textPrimary))
                meetingCancelReasonResource(booking.cancelReason)?.let {
                    BasicText(stringResource(it), style = type.bodySmall.copy(color = colors.textSecondary))
                }
                booking.cancelledAt?.let {
                    BasicText(stringResource(Res.string.meetings_booking_cancelled_at, formatLocalDateTime(it)),
                        style = type.bodySmall.copy(color = colors.textSecondary))
                }
            }
        }
    }
}

@Composable
internal fun meetingInterval(start: Instant, end: Instant): String =
    stringResource(Res.string.meetings_interval, formatLocalDateTime(start), formatLocalDateTime(end))

internal fun meetingCancelReasonResource(reason: String?): StringResource? = when (reason) {
    "closed_by_author" -> Res.string.meetings_cancel_closed_by_author
    "insufficient_votes" -> Res.string.meetings_cancel_insufficient_votes
    "point_deleted" -> Res.string.meetings_cancel_point_deleted
    else -> null
}

internal fun String.resourceForStatus(): StringResource = when (this) {
    "voting" -> Res.string.meetings_status_voting
    "ready_to_book" -> Res.string.meetings_status_ready
    "booked" -> Res.string.meetings_status_booked
    "closed" -> Res.string.meetings_status_closed
    else -> Res.string.meetings_status_unknown
}
