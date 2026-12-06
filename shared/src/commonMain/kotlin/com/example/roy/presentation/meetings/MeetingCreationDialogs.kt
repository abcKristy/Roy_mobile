package com.example.roy.presentation.meetings

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.roy.domain.meetings.MeetingProposal
import com.example.roy.presentation.components.DestructiveButton
import com.example.roy.presentation.components.SecondaryButton
import com.example.roy.presentation.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.meetings_close_booked_confirm_body
import roy.shared.generated.resources.meetings_close_dialog_body
import roy.shared.generated.resources.meetings_close_dialog_confirm
import roy.shared.generated.resources.meetings_close_dialog_title
import roy.shared.generated.resources.meetings_create_dialog_title
import roy.shared.generated.resources.meetings_dialog_dismiss
import roy.shared.generated.resources.point_detail_cancel

@Composable
internal fun MeetingCreateDialog(state: MeetingViewState, eventHandler: (MeetingViewEvent) -> Unit) {
    MeetingCreationDialogLayout(
        title = stringResource(Res.string.meetings_create_dialog_title),
        maxWidth = 340.dp,
        isBusy = state.isCreating || state.busyProposalId != null,
        onDismiss = { eventHandler(MeetingViewEvent.OnDismiss) },
    ) {
        state.issue?.let { MeetingIssueText(it) }
        MeetingCreateFields(state, eventHandler)
    }
}

@Composable
internal fun MeetingCloseDialog(
    proposal: MeetingProposal,
    viewState: MeetingViewState,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val isBusy = viewState.isCreating || viewState.busyProposalId != null
    MeetingCreationDialogLayout(
        title = stringResource(Res.string.meetings_close_dialog_title),
        maxWidth = 360.dp,
        isBusy = isBusy,
        onDismiss = onDismiss,
    ) {
        BasicText(
            text = stringResource(Res.string.meetings_close_dialog_body),
            style = AppTheme.typography.bodySmall.copy(color = AppTheme.colors.textSecondary),
        )
        if (proposal.booking?.status == "active") {
            BasicText(
                text = stringResource(
                    Res.string.meetings_close_booked_confirm_body,
                    meetingInterval(proposal.startsAt, proposal.endsAt),
                ),
                style = AppTheme.typography.bodySmall.copy(color = AppTheme.colors.textPrimary),
            )
        }
        viewState.issue?.let { MeetingIssueText(it) }
        MeetingCloseActions(
            isBusy = isBusy,
            isEnabled = viewState.isOnline && proposal.id in viewState.closableIds,
            onConfirm = onConfirm,
            onDismiss = onDismiss,
        )
    }
}

// Own chrome for Create/Close only; the other meeting sheets retain their existing frame.
@Composable
private fun MeetingCreationDialogLayout(
    title: String,
    maxWidth: Dp,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val dimensions = AppTheme.dimensions
    val spacing = dimensions.spacing
    val dismissLabel = stringResource(Res.string.meetings_dialog_dismiss)
    val iconColor = if (isBusy) AppTheme.colors.textDisabled else AppTheme.colors.textPrimary
    Dialog(
        onDismissRequest = { if (!isBusy) onDismiss() },
        properties = DialogProperties(
            dismissOnBackPress = !isBusy,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
        ),
    ) {
        Column(
            modifier = Modifier.imePadding().padding(spacing.comfortable)
                .widthIn(max = maxWidth).fillMaxWidth()
                .background(AppTheme.colors.surfaceElevated, RoundedCornerShape(dimensions.radii.dialog))
                .verticalScroll(rememberScrollState()).padding(spacing.large),
            verticalArrangement = Arrangement.spacedBy(spacing.compact),
        ) {
            Box(Modifier.fillMaxWidth()) {
                BasicText(
                    text = title,
                    modifier = Modifier.padding(top = spacing.extraSmall, end = spacing.large).semantics { heading() },
                    style = AppTheme.typography.headingSmall.copy(color = AppTheme.colors.textPrimary),
                )
                Box(
                    modifier = Modifier.align(Alignment.TopEnd).offset(x = spacing.medium, y = -spacing.medium)
                        .size(dimensions.minimumTouchTarget)
                        .clickable(enabled = !isBusy, role = Role.Button, onClick = onDismiss)
                        .semantics { contentDescription = dismissLabel },
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(Modifier.size(dimensions.iconSize)) {
                        val inset = size.width / 4
                        drawLine(iconColor, Offset(inset, inset), Offset(size.width - inset, size.height - inset), 2.dp.toPx())
                        drawLine(iconColor, Offset(size.width - inset, inset), Offset(inset, size.height - inset), 2.dp.toPx())
                    }
                }
            }
            content()
        }
    }
}

@Composable
private fun MeetingCloseActions(
    isBusy: Boolean,
    isEnabled: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val spacing = AppTheme.dimensions.spacing
    val cancel = stringResource(Res.string.point_detail_cancel)
    val confirm = stringResource(Res.string.meetings_close_dialog_confirm)
    val measurer = rememberTextMeasurer()
    val style = AppTheme.typography.button
    val labelWidthPx = maxOf(
        measurer.measure(AnnotatedString(cancel), style, softWrap = false).size.width,
        measurer.measure(AnnotatedString(confirm), style, softWrap = false).size.width,
    )
    val buttonWidth = maxOf(
        AppTheme.dimensions.minimumTouchTarget,
        with(LocalDensity.current) { labelWidthPx.toDp() } + spacing.medium * 2,
    )
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        if (maxWidth >= buttonWidth * 2 + spacing.compact) {
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.compact)) {
                SecondaryButton(cancel, onDismiss, Modifier.weight(1f), !isBusy)
                DestructiveButton(confirm, onConfirm, Modifier.weight(1f), isEnabled, isBusy)
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.compact)) {
                SecondaryButton(cancel, onDismiss, Modifier.fillMaxWidth(), !isBusy)
                DestructiveButton(confirm, onConfirm, Modifier.fillMaxWidth(), isEnabled, isBusy)
            }
        }
    }
}
