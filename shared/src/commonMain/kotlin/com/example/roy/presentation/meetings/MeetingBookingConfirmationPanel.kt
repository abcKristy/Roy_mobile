package com.example.roy.presentation.meetings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.roy.domain.meetings.MeetingProposal
import com.example.roy.presentation.components.PrimaryButton
import com.example.roy.presentation.components.SecondaryButton
import com.example.roy.presentation.theme.RoyTheme
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.meeting_booking_interval_label
import roy.shared.generated.resources.meetings_book
import roy.shared.generated.resources.meetings_book_confirm_title
import roy.shared.generated.resources.meetings_vote_count
import roy.shared.generated.resources.point_detail_cancel

@Composable
internal fun MeetingBookingConfirmationPanel(
    proposal: MeetingProposal,
    issue: MeetingIssue?,
    isEnabled: Boolean,
    isSubmitting: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    MeetingBookingConfirmationLayout(
        title = stringResource(Res.string.meetings_book_confirm_title),
        confirmLabel = stringResource(Res.string.meetings_book),
        issue = issue,
        isEnabled = isEnabled,
        isSubmitting = isSubmitting,
        onConfirm = onConfirm,
        onDismiss = onDismiss,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
                .background(RoyTheme.colors.surfaceBeige, RoundedCornerShape(RoyTheme.dimensions.radii.medium))
                .padding(RoyTheme.dimensions.spacing.medium),
            verticalArrangement = Arrangement.spacedBy(RoyTheme.dimensions.spacing.small),
        ) {
            MeetingBookingBody(stringResource(Res.string.meeting_booking_interval_label))
            BasicText(
                text = meetingInterval(proposal.startsAt, proposal.endsAt),
                style = RoyTheme.typography.headingSmall.copy(color = RoyTheme.colors.textPrimary),
            )
            MeetingBookingBody(stringResource(Res.string.meetings_vote_count, proposal.goingCount))
        }
    }
}

// Local to the two booking confirmations; other meeting sheets retain their own frame.
@Composable
internal fun MeetingBookingConfirmationLayout(
    title: String,
    confirmLabel: String,
    issue: MeetingIssue?,
    isEnabled: Boolean,
    isSubmitting: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val dimensions = RoyTheme.dimensions
    Dialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        properties = DialogProperties(
            dismissOnBackPress = !isSubmitting,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
        ),
    ) {
        Column(
            modifier = Modifier.safeDrawingPadding().imePadding().padding(dimensions.spacing.medium)
                .widthIn(max = 420.dp).fillMaxWidth()
                .background(RoyTheme.colors.surfaceElevated, RoundedCornerShape(dimensions.radii.dialog))
                .verticalScroll(rememberScrollState()).padding(dimensions.spacing.large),
            verticalArrangement = Arrangement.spacedBy(dimensions.spacing.medium),
        ) {
            BasicText(
                text = title,
                modifier = Modifier.semantics { heading() },
                style = RoyTheme.typography.headingMedium.copy(color = RoyTheme.colors.textPrimary),
            )
            content()
            issue?.let { MeetingIssueText(it) }
            // Long booking labels and large fonts always get the full available width.
            PrimaryButton(
                text = confirmLabel,
                onClick = onConfirm,
                modifier = Modifier.fillMaxWidth(),
                isEnabled = isEnabled && !isSubmitting,
                isSubmitting = isSubmitting,
            )
            SecondaryButton(
                text = stringResource(Res.string.point_detail_cancel),
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                isEnabled = !isSubmitting,
            )
        }
    }
}

@Composable
internal fun MeetingBookingBody(text: String) {
    BasicText(text = text, style = RoyTheme.typography.body.copy(color = RoyTheme.colors.textSecondary))
}
