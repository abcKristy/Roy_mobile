package com.example.roy.presentation.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import com.example.roy.domain.chat.ChatMessage
import com.example.roy.presentation.components.TertiaryButton
import com.example.roy.presentation.theme.AppTheme
import com.example.roy.presentation.meetings.meetingCancelReasonResource
import com.example.roy.presentation.core.formatLocalDateTime
import com.example.roy.presentation.core.formatLocalTime
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.chat_author_deleted
import roy.shared.generated.resources.meetings_detail
import roy.shared.generated.resources.chat_message_report
import roy.shared.generated.resources.chat_system_booking_cancelled
import roy.shared.generated.resources.chat_system_default
import roy.shared.generated.resources.chat_system_meeting_booked
import roy.shared.generated.resources.chat_system_meeting_closed
import roy.shared.generated.resources.chat_system_meeting_proposed
import roy.shared.generated.resources.chat_system_meeting_ready
import roy.shared.generated.resources.chat_system_member_joined
import roy.shared.generated.resources.chat_system_member_joined_named
import roy.shared.generated.resources.chat_system_member_left
import roy.shared.generated.resources.chat_system_point_deleted

private const val MessageMaxWidthFraction = 0.86f

@Composable
internal fun TopicChatMessageCard(
    message: ChatMessage,
    currentUserId: String?,
    isReportEnabled: Boolean,
    eventHandler: (TopicChatViewEvent) -> Unit,
    onOpenMeeting: ((String) -> Unit)? = null,
) {
    val typography = AppTheme.typography
    val colors = AppTheme.colors
    val spacing = AppTheme.dimensions.spacing
    if (message.type != "text") {
        val actorName = message.systemActorDisplayName?.takeIf { it.isNotBlank() }
        val label = if (message.systemKind == "member_joined" && actorName != null) {
            stringResource(Res.string.chat_system_member_joined_named, actorName)
        } else {
            stringResource(chatSystemMessageLabel(message.systemKind))
        }
        val proposalId = message.systemProposalId
        val openProposal = if (proposalId != null && onOpenMeeting != null) {
            { onOpenMeeting(proposalId) }
        } else null
        val isInlineProposalLink = message.systemKind == "meeting_proposed" || message.systemKind == "meeting_closed"
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = spacing.small),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing.extraSmall),
        ) {
            if (isInlineProposalLink && openProposal != null) {
                Box(
                    modifier = Modifier.heightIn(min = AppTheme.dimensions.minimumTouchTarget)
                        .clickable(role = Role.Button, onClick = openProposal).padding(horizontal = spacing.small),
                    contentAlignment = Alignment.Center,
                ) {
                    BasicText(label, style = typography.bodySmall.copy(
                        color = colors.textPrimary,
                        textAlign = TextAlign.Center,
                        textDecoration = TextDecoration.Underline,
                    ))
                }
            } else {
                BasicText(label, style = typography.bodySmall.copy(color = colors.textSecondary, textAlign = TextAlign.Center))
            }
            if (message.systemKind == "meeting_booking_cancelled") {
                meetingCancelReasonResource(message.systemReason)?.let { reason ->
                    BasicText(
                        stringResource(reason),
                        style = typography.bodySmall.copy(color = colors.textSecondary, textAlign = TextAlign.Center),
                    )
                }
            }
            MessageTime(message)
            if (!isInlineProposalLink && openProposal != null) {
                TertiaryButton(
                    label = stringResource(Res.string.meetings_detail),
                    onClick = openProposal,
                )
            }
        }
        return
    }

    val author = message.author
    val authorId = author?.id
    val own = authorId != null && authorId == currentUserId
    val label = if (authorId == null) stringResource(Res.string.chat_author_deleted) else requireNotNull(author).displayName
    val canReport = isReportEnabled && authorId != null && !own
    val reportLabel = stringResource(Res.string.chat_message_report)
    val report = { eventHandler(TopicChatViewEvent.OnReportRequested(message.id)) }
    val interaction = if (canReport) Modifier
        .pointerInput(message.id) { detectTapGestures(onLongPress = { report() }) }
        .semantics {
            customActions = listOf(CustomAccessibilityAction(reportLabel) { report(); true })
        } else Modifier
    val radii = AppTheme.dimensions.radii
    val bubble = RoundedCornerShape(
        topStart = radii.button, topEnd = radii.button,
        bottomEnd = if (own) radii.small else radii.button,
        bottomStart = if (own) radii.button else radii.small,
    )
    val contentColor = if (own) colors.primaryActionContent else colors.textPrimary
    BoxWithConstraints(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = if (own) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        Column(
            modifier = Modifier.widthIn(max = maxWidth * MessageMaxWidthFraction)
                .background(if (own) colors.primaryActionBackground else colors.surfaceElevated, bubble)
                .then(if (own) Modifier else Modifier.border(Dp.Hairline, colors.outline, bubble))
                .then(interaction)
                .padding(horizontal = spacing.compact, vertical = spacing.small),
            verticalArrangement = Arrangement.spacedBy(spacing.extraSmall),
        ) {
            if (!own) {
                BasicText(label, style = typography.caption.copy(color = colors.textSecondary))
            }
            BasicText(message.text.orEmpty(), style = typography.bodySmall.copy(color = contentColor))
            BasicText(
                text = formatLocalTime(message.createdAt),
                modifier = Modifier.align(Alignment.End),
                style = typography.caption.copy(color = if (own) contentColor else colors.textSecondary),
            )
        }
    }
}

@Composable
private fun MessageTime(message: ChatMessage) {
    BasicText(
        formatLocalDateTime(message.createdAt),
        style = AppTheme.typography.caption.copy(color = AppTheme.colors.textSecondary),
    )
}

internal fun chatSystemMessageLabel(kind: String?): StringResource = when (kind) {
    "member_joined" -> Res.string.chat_system_member_joined
    "member_left" -> Res.string.chat_system_member_left
    "meeting_proposed" -> Res.string.chat_system_meeting_proposed
    "meeting_ready" -> Res.string.chat_system_meeting_ready
    "meeting_booked" -> Res.string.chat_system_meeting_booked
    "meeting_booking_cancelled" -> Res.string.chat_system_booking_cancelled
    "meeting_closed" -> Res.string.chat_system_meeting_closed
    "point_deleted" -> Res.string.chat_system_point_deleted
    else -> Res.string.chat_system_default
}
