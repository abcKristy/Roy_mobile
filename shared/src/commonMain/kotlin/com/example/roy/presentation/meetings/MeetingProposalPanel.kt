package com.example.roy.presentation.meetings

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.example.roy.domain.meetings.MeetingProposal
import com.example.roy.domain.meetings.MeetingVote
import com.example.roy.presentation.components.PrimaryButton
import com.example.roy.presentation.components.SecondaryButton
import com.example.roy.presentation.components.TertiaryButton
import com.example.roy.presentation.components.feedback.ErrorState
import com.example.roy.presentation.components.feedback.LoadingMode
import com.example.roy.presentation.components.feedback.LoadingState
import com.example.roy.presentation.core.formatLocalDateTime
import com.example.roy.presentation.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.chat_actions
import roy.shared.generated.resources.chat_author_deleted
import roy.shared.generated.resources.chat_overflow
import roy.shared.generated.resources.meetings_close_proposal
import roy.shared.generated.resources.meetings_detail
import roy.shared.generated.resources.meetings_end_label
import roy.shared.generated.resources.meetings_info_tab
import roy.shared.generated.resources.meetings_loading
import roy.shared.generated.resources.meetings_start_label
import roy.shared.generated.resources.meetings_unvote
import roy.shared.generated.resources.meetings_vote
import roy.shared.generated.resources.meetings_voters_empty
import roy.shared.generated.resources.meetings_voters_loading
import roy.shared.generated.resources.meetings_voters_more
import roy.shared.generated.resources.meetings_voters_tab

@Composable
internal fun MeetingProposalPanel(
    proposalId: String,
    state: MeetingViewState,
    eventHandler: (MeetingViewEvent) -> Unit,
    avatarContent: @Composable (MeetingVote) -> Unit = { MeetingVoterAvatar(it) },
) {
    val isBusy = state.isCreating || state.busyProposalId != null
    val proposal = state.selectedProposal?.takeIf { it.id == proposalId }
    MeetingBrowserPanelFrame(
        title = stringResource(Res.string.meetings_detail),
        isBusy = isBusy,
        onDismiss = { eventHandler(MeetingViewEvent.OnDismiss) },
        maxHeightFraction = 0.88f,
        isTitleCompact = true,
        headerActions = {
            if (proposalId in state.closableIds) {
                MeetingProposalActions(!isBusy) { eventHandler(MeetingViewEvent.OnCloseRequested(proposalId)) }
            }
        },
    ) {
        if (proposal == null) {
            when (val issue = state.issue) {
                null -> LoadingState(LoadingMode.Inline, stringResource(Res.string.meetings_loading))
                MeetingIssue.Gone, MeetingIssue.NotMember -> MeetingIssueText(issue)
                else -> ErrorState(
                    safeMessage = stringResource(issue.resource),
                    isRetryEnabled = state.isOnline && !isBusy,
                    onRetry = { eventHandler(MeetingViewEvent.OnRefresh) },
                )
            }
            return@MeetingBrowserPanelFrame
        }
        MeetingProposalSummary(proposal)
        val showVoters = state.sheet is MeetingSheet.Voters
        MeetingProposalTabs(
            showVoters = showVoters,
            goingCount = proposal.goingCount,
            isEnabled = !isBusy,
            onDetails = { eventHandler(MeetingViewEvent.OnProposalSelected(proposalId)) },
            onVoters = { eventHandler(MeetingViewEvent.OnVotersRequested(proposalId)) },
        )
        state.issue?.let { MeetingIssueText(it) }
        if (showVoters) {
            MeetingProposalVoters(Modifier.weight(1f), state, isBusy, eventHandler, avatarContent)
        } else {
            MeetingProposalDetails(Modifier.weight(1f), proposal, state, eventHandler)
        }
        if (proposalId in state.votableIds) {
            PrimaryButton(
                text = stringResource(if (proposal.viewerGoing) Res.string.meetings_unvote else Res.string.meetings_vote),
                onClick = { eventHandler(MeetingViewEvent.OnVote(proposalId, !proposal.viewerGoing)) },
                modifier = Modifier.fillMaxWidth(),
                isEnabled = state.isOnline && !isBusy,
                isSubmitting = state.busyProposalId == proposalId,
            )
        }
    }
}

@Composable
private fun MeetingProposalSummary(proposal: MeetingProposal) {
    val colors = AppTheme.colors
    val dimensions = AppTheme.dimensions
    Column(verticalArrangement = Arrangement.spacedBy(dimensions.spacing.small)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(dimensions.spacing.small),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MeetingCalendarIcon()
            BasicText(
                meetingInterval(proposal.startsAt, proposal.endsAt),
                style = AppTheme.typography.bodySmall.copy(color = colors.textPrimary),
            )
        }
        MeetingStatusPill(proposal.status)
    }
}

@Composable
internal fun MeetingStatusPill(status: String) {
    val colors = AppTheme.colors
    val dimensions = AppTheme.dimensions
    val statusColor = if (status == "voting") colors.error else colors.textSecondary
    BasicText(
        stringResource(status.resourceForStatus()),
        modifier = Modifier.background(statusColor.copy(alpha = 0.10f), RoundedCornerShape(dimensions.radii.pill))
            .padding(horizontal = dimensions.spacing.compact, vertical = dimensions.spacing.extraSmall)
            .semantics { liveRegion = LiveRegionMode.Polite },
        style = AppTheme.typography.bodySmall.copy(color = statusColor),
    )
}

@Composable
private fun MeetingProposalTabs(
    showVoters: Boolean,
    goingCount: Int,
    isEnabled: Boolean,
    onDetails: () -> Unit,
    onVoters: () -> Unit,
) {
    val dimensions = AppTheme.dimensions
    val shape = RoundedCornerShape(dimensions.radii.medium)
    Row(
        Modifier.fillMaxWidth().background(AppTheme.colors.surface, shape)
            .padding(dimensions.spacing.extraSmall).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(dimensions.spacing.extraSmall),
    ) {
        MeetingProposalTab(Modifier.weight(1f), stringResource(Res.string.meetings_info_tab), !showVoters, isEnabled, onDetails)
        MeetingProposalTab(Modifier.weight(1f), stringResource(Res.string.meetings_voters_tab, goingCount), showVoters, isEnabled, onVoters)
    }
}

@Composable
private fun MeetingProposalTab(modifier: Modifier, label: String, isSelected: Boolean, isEnabled: Boolean, onSelect: () -> Unit) {
    val dimensions = AppTheme.dimensions
    val colors = AppTheme.colors
    val shape = RoundedCornerShape(dimensions.radii.small)
    Box(
        modifier.heightIn(min = dimensions.minimumTouchTarget).clip(shape)
            .background(if (isSelected) colors.surfaceElevated else colors.surface)
            .then(if (isSelected) Modifier.border(1.dp, colors.outline, shape) else Modifier)
            .selectable(selected = isSelected, enabled = isEnabled, role = Role.Tab, onClick = { if (!isSelected) onSelect() })
            .padding(dimensions.spacing.small),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(
            label,
            style = AppTheme.typography.bodySmall.copy(
                color = if (isSelected) colors.textPrimary else colors.textSecondary,
                textAlign = TextAlign.Center,
            ),
        )
    }
}

@Composable
private fun MeetingProposalDetails(
    modifier: Modifier,
    proposal: MeetingProposal,
    state: MeetingViewState,
    eventHandler: (MeetingViewEvent) -> Unit,
) {
    val type = AppTheme.typography
    val colors = AppTheme.colors
    Column(
        modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(AppTheme.dimensions.spacing.medium),
    ) {
        BasicText(stringResource(Res.string.meetings_start_label, formatLocalDateTime(proposal.startsAt)),
            style = type.body.copy(color = colors.textPrimary))
        BasicText(stringResource(Res.string.meetings_end_label, formatLocalDateTime(proposal.endsAt)),
            style = type.body.copy(color = colors.textPrimary))
        proposal.booking?.let { MeetingBookingDetails(it, state.viewerId) }
        MeetingBookAction(proposal, state, eventHandler)
    }
}

@Composable
private fun MeetingProposalVoters(
    modifier: Modifier,
    state: MeetingViewState,
    isBusy: Boolean,
    eventHandler: (MeetingViewEvent) -> Unit,
    avatarContent: @Composable (MeetingVote) -> Unit,
) {
    val spacing = AppTheme.dimensions.spacing
    val issue = state.votersIssue
    if (state.voters.isEmpty() && !state.isLoadingVoters && issue == null) {
        Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(spacing.small)) {
                MeetingVotersIcon()
                BasicText(
                    stringResource(Res.string.meetings_voters_empty),
                    style = AppTheme.typography.body.copy(color = AppTheme.colors.textSecondary, textAlign = TextAlign.Center),
                )
            }
        }
        return
    }
    LazyColumn(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(spacing.small)) {
        itemsIndexed(state.voters, key = { index, voter -> voter.userId ?: "${voter.createdAt}/$index" }) { _, voter ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = spacing.small),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.compact),
            ) {
                avatarContent(voter)
                BasicText(
                    if (voter.userId == null) stringResource(Res.string.chat_author_deleted) else voter.displayName,
                    modifier = Modifier.weight(1f),
                    style = AppTheme.typography.body.copy(color = AppTheme.colors.textPrimary),
                )
            }
        }
        item(key = "voter-footer") {
            when {
                state.isLoadingVoters -> LoadingState(LoadingMode.Inline, stringResource(Res.string.meetings_voters_loading))
                issue != null -> ErrorState(
                    safeMessage = stringResource(issue.resource),
                    isRetryEnabled = state.isOnline && !isBusy,
                    onRetry = { eventHandler(MeetingViewEvent.OnVotersRetry) },
                )
                state.hasMoreVoters -> SecondaryButton(
                    text = stringResource(Res.string.meetings_voters_more),
                    onClick = { eventHandler(MeetingViewEvent.OnVotersLoadMore) },
                    modifier = Modifier.fillMaxWidth(),
                    isEnabled = state.isOnline && !isBusy,
                )
            }
        }
    }
}

@Composable
internal fun MeetingProposalActions(isEnabled: Boolean, onClose: () -> Unit) {
    var isExpanded by remember { mutableStateOf(false) }
    val dimensions = AppTheme.dimensions
    val colors = AppTheme.colors
    val offsetY = with(LocalDensity.current) { dimensions.minimumTouchTarget.roundToPx() }
    val shape = RoundedCornerShape(dimensions.radii.medium)
    val label = stringResource(Res.string.chat_actions)
    Box {
        Box(
            Modifier.size(dimensions.minimumTouchTarget).clickable(enabled = isEnabled, role = Role.Button) { isExpanded = true },
            contentAlignment = Alignment.Center,
        ) {
            Image(painterResource(Res.drawable.chat_overflow), label, Modifier.size(dimensions.iconSize),
                colorFilter = ColorFilter.tint(if (isEnabled) colors.textPrimary else colors.textDisabled))
        }
        if (isExpanded) Popup(
            alignment = Alignment.TopEnd,
            offset = IntOffset(0, offsetY),
            onDismissRequest = { isExpanded = false },
            properties = PopupProperties(focusable = true),
        ) {
            Box(Modifier.shadow(dimensions.spacing.small, shape).background(colors.surfaceElevated, shape)
                .border(1.dp, colors.outline, shape).padding(horizontal = dimensions.spacing.extraSmall)) {
                TertiaryButton(
                    label = stringResource(Res.string.meetings_close_proposal),
                    onClick = {
                        isExpanded = false
                        onClose()
                    },
                    isEnabled = isEnabled,
                )
            }
        }
    }
}

@Composable
internal fun MeetingCalendarIcon() {
    val color = AppTheme.colors.textSecondary
    Canvas(Modifier.size(AppTheme.dimensions.spacing.comfortable)) {
        val unit = size.width / 20f
        val stroke = 1.5.dp.toPx()
        drawRoundRect(color, Offset(2 * unit, 4 * unit), Size(16 * unit, 14 * unit), CornerRadius(2 * unit), style = Stroke(stroke))
        drawLine(color, Offset(2 * unit, 8 * unit), Offset(18 * unit, 8 * unit), stroke)
        drawLine(color, Offset(6 * unit, 2 * unit), Offset(6 * unit, 6 * unit), stroke)
        drawLine(color, Offset(14 * unit, 2 * unit), Offset(14 * unit, 6 * unit), stroke)
    }
}

@Composable
private fun MeetingVotersIcon() {
    val color = AppTheme.colors.textSecondary
    Canvas(Modifier.size(AppTheme.dimensions.spacing.space48)) {
        val unit = size.width / 48f
        val style = Stroke(1.75.dp.toPx())
        drawCircle(color, 6 * unit, Offset(24 * unit, 15 * unit), style = style)
        drawCircle(color, 4 * unit, Offset(10 * unit, 19 * unit), style = style)
        drawCircle(color, 4 * unit, Offset(38 * unit, 19 * unit), style = style)
        drawArc(color, 180f, 180f, false, Offset(13 * unit, 24 * unit), Size(22 * unit, 27 * unit), style = style)
        drawArc(color, 180f, 105f, false, Offset(3 * unit, 26 * unit), Size(14 * unit, 20 * unit), style = style)
        drawArc(color, 255f, 105f, false, Offset(31 * unit, 26 * unit), Size(14 * unit, 20 * unit), style = style)
    }
}
