package com.example.roy.presentation.meetings

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.roy.domain.meetings.MeetingProposal
import com.example.roy.presentation.components.PrimaryButton
import com.example.roy.presentation.components.SecondaryButton
import com.example.roy.presentation.components.TertiaryButton
import com.example.roy.presentation.components.feedback.ErrorState
import com.example.roy.presentation.components.feedback.LoadingMode
import com.example.roy.presentation.components.feedback.LoadingState
import com.example.roy.presentation.components.AppHeaderFormat
import com.example.roy.presentation.components.AppScreenHeader
import com.example.roy.presentation.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.meeting_browser_close
import roy.shared.generated.resources.meeting_browser_open_proposal
import roy.shared.generated.resources.meetings_create
import roy.shared.generated.resources.meetings_empty
import roy.shared.generated.resources.meetings_history
import roy.shared.generated.resources.meetings_history_empty
import roy.shared.generated.resources.meetings_loading
import roy.shared.generated.resources.meetings_more
import roy.shared.generated.resources.meetings_pinned
import roy.shared.generated.resources.meetings_refresh_list
import roy.shared.generated.resources.meetings_title

// Dedicated browser chrome; shared proposal cards, actions and avatar loading stay unchanged.
@Composable
internal fun MeetingBrowserListPanel(state: MeetingViewState, eventHandler: (MeetingViewEvent) -> Unit) {
    val spacing = AppTheme.dimensions.spacing
    val pinned = state.currentProposal
    val history = state.proposals.filterNot { it.id == pinned?.id }
    val isBusy = state.isCreating || state.busyProposalId != null
    MeetingBrowserPanelFrame(
        title = stringResource(Res.string.meetings_title),
        isBusy = isBusy,
        onDismiss = { eventHandler(MeetingViewEvent.OnDismiss) },
    ) {
        PrimaryButton(
            text = stringResource(Res.string.meetings_create),
            onClick = { eventHandler(MeetingViewEvent.OnCreateRequested) },
            modifier = Modifier.fillMaxWidth(),
            isEnabled = state.canCreate && state.isOnline && !isBusy,
        )
        LazyColumn(
            modifier = Modifier.weight(1f, fill = false),
            verticalArrangement = Arrangement.spacedBy(spacing.medium),
        ) {
            if (pinned != null) {
                item(key = "meeting-pinned") {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.small)) {
                        MeetingBrowserHeading(stringResource(Res.string.meetings_pinned))
                        MeetingBrowserProposal(pinned, state, eventHandler)
                    }
                }
            }
            if (history.isNotEmpty()) {
                item(key = "meeting-history-title") {
                    MeetingBrowserHeading(stringResource(Res.string.meetings_history))
                }
            }
            items(history, key = { it.id }) { proposal -> MeetingBrowserProposal(proposal, state, eventHandler) }
            item(key = "meeting-history-footer") {
                val issue = state.issue
                when {
                    state.isLoading -> LoadingState(LoadingMode.Inline, stringResource(Res.string.meetings_loading))
                    issue == MeetingIssue.Unavailable -> Column(verticalArrangement = Arrangement.spacedBy(spacing.small)) {
                        MeetingIssueText(issue)
                        SecondaryButton(
                            text = stringResource(Res.string.meetings_refresh_list),
                            onClick = { eventHandler(MeetingViewEvent.OnRefresh) },
                            modifier = Modifier.fillMaxWidth(),
                            isEnabled = state.isOnline && !isBusy,
                        )
                    }
                    issue != null && (issue == MeetingIssue.InvalidCursor ||
                        (issue != MeetingIssue.Cancelled && history.isEmpty() && pinned == null)) -> ErrorState(
                        safeMessage = stringResource(issue.resource),
                        isRetryEnabled = state.isOnline && !isBusy,
                        onRetry = { eventHandler(MeetingViewEvent.OnRefresh) },
                    )
                    issue != null -> MeetingIssueText(issue)
                    pinned == null && history.isEmpty() -> MeetingBrowserBody(stringResource(Res.string.meetings_empty))
                    !state.hasMore && history.isEmpty() -> MeetingBrowserBody(stringResource(Res.string.meetings_history_empty))
                }
            }
            if (state.hasMore && !state.isLoading) {
                item(key = "meeting-history-more") {
                    SecondaryButton(
                        text = stringResource(Res.string.meetings_more),
                        onClick = { eventHandler(MeetingViewEvent.OnProposalsLoadMore) },
                        modifier = Modifier.fillMaxWidth(),
                        isEnabled = state.isOnline && !isBusy,
                    )
                }
            }
        }
    }
}

@Composable
private fun MeetingBrowserProposal(
    proposal: MeetingProposal,
    state: MeetingViewState,
    eventHandler: (MeetingViewEvent) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(AppTheme.dimensions.spacing.extraSmall)) {
        MeetingProposalCard(proposal, state, eventHandler)
        TertiaryButton(
            label = stringResource(Res.string.meeting_browser_open_proposal),
            onClick = { eventHandler(MeetingViewEvent.OnProposalSelected(proposal.id)) },
            modifier = Modifier.fillMaxWidth(),
            isEnabled = !state.isCreating && state.busyProposalId == null,
        )
    }
}

@Composable
internal fun MeetingBrowserPanelFrame(
    title: String,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    maxHeightFraction: Float = 1f,
    isTitleCompact: Boolean = false,
    headerActions: @Composable RowScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    val dimensions = AppTheme.dimensions
    val colors = AppTheme.colors
    val closeLabel = stringResource(Res.string.meeting_browser_close)
    Dialog(
        onDismissRequest = { if (!isBusy) onDismiss() },
        properties = DialogProperties(
            dismissOnBackPress = !isBusy,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
        ),
    ) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize().safeDrawingPadding().imePadding(),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Column(
                modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth().heightIn(max = maxHeight * maxHeightFraction)
                    .background(
                        colors.surfaceElevated,
                        RoundedCornerShape(topStart = dimensions.radii.dialog, topEnd = dimensions.radii.dialog),
                    )
                    .padding(dimensions.spacing.medium),
                verticalArrangement = Arrangement.spacedBy(dimensions.spacing.medium),
            ) {
                AppScreenHeader(
                    title = title,
                    format = AppHeaderFormat.Sheet,
                    isCompact = isTitleCompact,
                    actions = {
                        headerActions()
                        Box(
                            modifier = Modifier.size(dimensions.minimumTouchTarget)
                                .clickable(enabled = !isBusy, role = Role.Button, onClick = onDismiss)
                                .semantics { contentDescription = closeLabel },
                            contentAlignment = Alignment.Center,
                        ) {
                            val iconColor = if (isBusy) colors.textDisabled else colors.textPrimary
                            Canvas(Modifier.size(dimensions.iconSize)) {
                                val inset = size.width / 4
                                drawLine(iconColor, Offset(inset, inset), Offset(size.width - inset, size.height - inset), 2.dp.toPx())
                                drawLine(iconColor, Offset(size.width - inset, inset), Offset(inset, size.height - inset), 2.dp.toPx())
                            }
                        }
                    },
                )
                content()
            }
        }
    }
}

@Composable
private fun MeetingBrowserHeading(text: String) {
    BasicText(
        text = text,
        modifier = Modifier.semantics { heading() },
        style = AppTheme.typography.body.copy(color = AppTheme.colors.textSecondary),
    )
}

@Composable
private fun MeetingBrowserBody(text: String) {
    BasicText(text, style = AppTheme.typography.body.copy(color = AppTheme.colors.textSecondary))
}
