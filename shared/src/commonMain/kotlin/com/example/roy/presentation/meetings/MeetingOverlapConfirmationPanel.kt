package com.example.roy.presentation.meetings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.example.roy.domain.meetings.MeetingOverlap
import com.example.roy.presentation.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.meeting_booking_overlap_warning
import roy.shared.generated.resources.meetings_overlap_active
import roy.shared.generated.resources.meetings_overlap_body
import roy.shared.generated.resources.meetings_overlap_continue
import roy.shared.generated.resources.meetings_overlap_title

@Composable
internal fun MeetingOverlapConfirmationPanel(
    conflicts: List<MeetingOverlap>,
    issue: MeetingIssue?,
    isEnabled: Boolean,
    isSubmitting: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val dimensions = AppTheme.dimensions
    val warningColor = AppTheme.colors.warning
    val warningStripeWidth = dimensions.spacing.extraSmall
    MeetingBookingConfirmationLayout(
        title = stringResource(Res.string.meetings_overlap_title),
        confirmLabel = stringResource(Res.string.meetings_overlap_continue),
        issue = issue,
        isEnabled = isEnabled,
        isSubmitting = isSubmitting,
        onConfirm = onConfirm,
        onDismiss = onDismiss,
    ) {
        BasicText(
            text = stringResource(Res.string.meeting_booking_overlap_warning),
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(dimensions.radii.medium))
                .background(AppTheme.colors.surfaceBeige)
                .drawBehind { drawRect(warningColor, size = Size(warningStripeWidth.toPx(), size.height)) }
                .padding(dimensions.spacing.medium)
                .semantics { liveRegion = LiveRegionMode.Polite },
            style = AppTheme.typography.body.copy(color = AppTheme.colors.textPrimary),
        )
        MeetingBookingBody(stringResource(Res.string.meetings_overlap_body))
        Column(verticalArrangement = Arrangement.spacedBy(dimensions.spacing.small)) {
            MeetingBookingBody(stringResource(Res.string.meetings_overlap_active))
            conflicts.forEach { conflict ->
                BasicText(
                    text = meetingInterval(conflict.startsAt, conflict.endsAt),
                    style = AppTheme.typography.body.copy(color = AppTheme.colors.textPrimary),
                )
            }
        }
    }
}
