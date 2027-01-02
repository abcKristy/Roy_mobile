package com.example.roy.presentation.meetings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.roy.domain.meetings.MeetingOverlap
import com.example.roy.domain.meetings.MeetingVote
import com.example.roy.presentation.components.TertiaryButton
import com.example.roy.presentation.components.feedback.LoadingMode
import com.example.roy.presentation.components.feedback.LoadingState
import com.example.roy.presentation.components.AppHeaderFormat
import com.example.roy.presentation.components.AppScreenHeader
import com.example.roy.presentation.components.overlays.fullscreenDialogProperties
import com.example.roy.presentation.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.meetings_detail
import roy.shared.generated.resources.meetings_loading
import roy.shared.generated.resources.protected_back

@Composable
internal fun MeetingDialogs(
    viewState: MeetingViewState,
    eventHandler: (MeetingViewEvent) -> Unit,
    avatarContent: @Composable (MeetingVote) -> Unit = { MeetingVoterAvatar(it) },
) {
    val isBusy = viewState.isCreating || viewState.busyProposalId != null
    val dismiss = { eventHandler(MeetingViewEvent.OnDismiss) }
    val proposal = viewState.selectedProposal
    when (val sheet = viewState.sheet) {
        null -> Unit
        MeetingSheet.List -> MeetingBrowserListPanel(viewState, eventHandler)
        MeetingSheet.Create -> MeetingCreateDialog(viewState, eventHandler)
        is MeetingSheet.Detail, is MeetingSheet.Voters -> MeetingProposalPanel(
            requireNotNull(sheet.proposalId), viewState, eventHandler, avatarContent,
        )
        is MeetingSheet.Booking -> if (proposal != null && proposal.id == sheet.proposalId) {
            MeetingBookingConfirmationPanel(
                proposal = proposal,
                issue = viewState.issue,
                isEnabled = viewState.isOnline && proposal.id in viewState.bookableIds,
                onConfirm = { eventHandler(MeetingViewEvent.OnBookConfirmed) },
                onDismiss = dismiss,
                isSubmitting = isBusy,
            )
        } else {
            MeetingMissingSelection(viewState, dismiss)
        }
        is MeetingSheet.Overlap -> MeetingOverlapDialog(sheet.proposalId, sheet.conflicts, viewState, eventHandler)
        is MeetingSheet.Close -> if (proposal != null && proposal.id == sheet.proposalId) {
            MeetingCloseDialog(
                proposal = proposal,
                viewState = viewState,
                onConfirm = { eventHandler(MeetingViewEvent.OnCloseConfirmed) },
                onDismiss = dismiss,
            )
        } else {
            MeetingMissingSelection(viewState, dismiss)
        }
    }
}

@Composable
private fun MeetingOverlapDialog(
    proposalId: String,
    conflicts: List<MeetingOverlap>,
    state: MeetingViewState,
    eventHandler: (MeetingViewEvent) -> Unit,
) {
    val isSubmitting = state.busyProposalId != null
    MeetingOverlapConfirmationPanel(
        conflicts = conflicts,
        issue = state.issue,
        isEnabled = state.isOnline && proposalId in state.bookableIds && !isSubmitting,
        isSubmitting = isSubmitting,
        onConfirm = { eventHandler(MeetingViewEvent.OnOverlapConfirmed) },
        onDismiss = { eventHandler(MeetingViewEvent.OnDismiss) },
    )
}

@Composable
private fun MeetingMissingSelection(state: MeetingViewState, onDismiss: () -> Unit) {
    MeetingSheetFrame(title = stringResource(Res.string.meetings_detail), onDismiss = onDismiss) {
        val issue = state.issue
        if (issue != null) {
            MeetingIssueText(issue)
        } else {
            LoadingState(LoadingMode.Inline, stringResource(Res.string.meetings_loading))
        }
    }
}

@Composable
private fun MeetingSheetFrame(
    title: String,
    onDismiss: () -> Unit,
    isDismissEnabled: Boolean = true,
    dismissLabel: String = stringResource(Res.string.protected_back),
    content: @Composable ColumnScope.() -> Unit,
) {
    val dimensions = AppTheme.dimensions
    Dialog(
        onDismissRequest = { if (isDismissEnabled) onDismiss() },
        properties = fullscreenDialogProperties(dismissOnBackPress = isDismissEnabled),
    ) {
        Box(
            Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Column(
                modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth()
                    .background(
                        AppTheme.colors.surfaceElevated,
                        RoundedCornerShape(topStart = dimensions.radii.dialog, topEnd = dimensions.radii.dialog),
                    )
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
                    .padding(dimensions.spacing.medium),
                verticalArrangement = Arrangement.spacedBy(dimensions.spacing.small),
            ) {
                MeetingHeading(title)
                content()
                TertiaryButton(label = dismissLabel, onClick = onDismiss, isEnabled = isDismissEnabled)
            }
        }
    }
}

@Composable
private fun MeetingHeading(text: String) {
    AppScreenHeader(title = text, format = AppHeaderFormat.Sheet)
}

@Composable
private fun MeetingBody(text: String) {
    BasicText(text, style = AppTheme.typography.body.copy(color = AppTheme.colors.textPrimary))
}
