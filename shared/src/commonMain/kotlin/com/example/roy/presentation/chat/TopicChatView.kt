package com.example.roy.presentation.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.roy.presentation.components.TertiaryButton
import com.example.roy.presentation.components.RoyScreenHeader
import com.example.roy.presentation.components.feedback.ErrorMode
import com.example.roy.presentation.components.feedback.ErrorState
import com.example.roy.presentation.components.feedback.LoadingMode
import com.example.roy.presentation.components.feedback.LoadingState
import com.example.roy.presentation.theme.RoyTheme
import com.example.roy.presentation.offline.OfflineStatus
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.chat_actions
import roy.shared.generated.resources.chat_actions_hide
import roy.shared.generated.resources.chat_empty
import roy.shared.generated.resources.chat_history_loading
import roy.shared.generated.resources.chat_leave
import roy.shared.generated.resources.chat_search
import roy.shared.generated.resources.protected_back
import roy.shared.generated.resources.chat_title
import roy.shared.generated.resources.offline_no_cache

@Composable
internal fun TopicChatView(
    viewState: TopicChatViewState,
    meetingAction: (@Composable () -> Unit)? = null,
    pinnedMeeting: (@Composable () -> Unit)? = null,
    onOpenMeeting: ((String) -> Unit)? = null,
    isHistoryBehindMeetingSheet: Boolean = false,
    eventHandler: (TopicChatViewEvent) -> Unit,
) {
    val colors = RoyTheme.colors
    val typography = RoyTheme.typography
    val spacing = RoyTheme.dimensions.spacing
    val listState = rememberLazyListState()
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val visibleDetail = viewState.detail.takeUnless { viewState.isAccessUncertain }
    val isKeyboardVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    val isOffline = !viewState.isOnline || viewState.historyIssue == TopicChatIssue.Network || viewState.cachedFetchedAt != null
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize().background(colors.background)
            .navigationBarsPadding().imePadding().padding(horizontal = spacing.medium),
    ) {
        val secondaryMaxHeight = maxHeight * 0.30f
        Column(Modifier.fillMaxSize()) {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val stackActions = maxWidth < 360.dp && LocalDensity.current.fontScale >= 1.5f
                val boundOfflineContent = stackActions && isOffline
                val secondaryScroll = rememberScrollState()
                val toggleActions: @Composable () -> Unit = {
                    if (visibleDetail != null) TertiaryButton(
                        label = stringResource(if (viewState.isActionsExpanded) Res.string.chat_actions_hide else Res.string.chat_actions),
                        onClick = {
                            focusManager.clearFocus()
                            keyboard?.hide()
                            eventHandler(TopicChatViewEvent.OnToggleActions)
                        },
                    )
                }
                Column {
                    RoyScreenHeader(
                        title = visibleDetail?.topicLabel ?: stringResource(Res.string.chat_title),
                        subtitle = visibleDetail?.address,
                        isCompact = true,
                        onBack = { eventHandler(TopicChatViewEvent.OnBack) },
                        backLabel = stringResource(Res.string.protected_back),
                        actions = { if (!stackActions) toggleActions() },
                    )
                    Column(
                        if (boundOfflineContent) Modifier.fillMaxWidth()
                            .heightIn(max = secondaryMaxHeight).verticalScroll(secondaryScroll)
                        else Modifier.fillMaxWidth(),
                    ) {
                        if (isOffline) OfflineStatus(viewState.cachedFetchedAt)
                        if (visibleDetail != null && (stackActions || (viewState.isActionsExpanded && !isKeyboardVisible))) {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(spacing.small)) {
                                if (stackActions) toggleActions()
                                if (viewState.isActionsExpanded && !isKeyboardVisible) {
                                    meetingAction?.invoke()
                                    TertiaryButton(
                                        label = stringResource(Res.string.chat_search),
                                        onClick = { eventHandler(TopicChatViewEvent.OnOpenSearch) },
                                        isEnabled = viewState.canInteract,
                                    )
                                    TertiaryButton(
                                        label = stringResource(Res.string.chat_leave),
                                        onClick = { eventHandler(TopicChatViewEvent.OnLeaveRequested) },
                                        isEnabled = viewState.canInteract && viewState.isOnline,
                                    )
                                }
                            }
                        }
                        if (!isKeyboardVisible && !viewState.isActionsExpanded) pinnedMeeting?.invoke()
                        if (viewState.isLoading && visibleDetail != null) {
                            LoadingState(LoadingMode.Inline, stringResource(Res.string.chat_history_loading))
                        }
                        viewState.historyIssue?.takeIf { !viewState.isAccessUncertain && viewState.messages.isNotEmpty() }?.let { issue ->
                            ErrorState(stringResource(issue.stringResource), true, { eventHandler(TopicChatViewEvent.OnRetry) })
                        }
                    }
                }
            }
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                when {
                    !viewState.isAccessUncertain && viewState.messages.isNotEmpty() -> ChatHistoryList(
                        viewState = viewState,
                        listState = listState,
                        eventHandler = eventHandler,
                        isHistoryBehindMeetingSheet = isHistoryBehindMeetingSheet,
                        onOpenMeeting = onOpenMeeting,
                    )
                    viewState.isLoading -> LoadingState(LoadingMode.Fullscreen, stringResource(Res.string.chat_history_loading))
                    viewState.historyIssue != null -> {
                        val issue = viewState.historyIssue
                        val mayRetry = issue == TopicChatIssue.Network || issue == TopicChatIssue.Unavailable
                        if (mayRetry) {
                            val message = if (issue == TopicChatIssue.Network && visibleDetail == null) Res.string.offline_no_cache
                                else issue.stringResource
                            ErrorState(stringResource(message), true, { eventHandler(TopicChatViewEvent.OnRetry) }, mode = ErrorMode.Fullscreen)
                        } else {
                            BasicText(
                                text = stringResource(issue.stringResource),
                                style = typography.body.copy(color = colors.textPrimary),
                                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                            )
                        }
                    }
                    viewState.isAccessUncertain -> LoadingState(LoadingMode.Fullscreen, stringResource(Res.string.chat_history_loading))
                    else -> BasicText(stringResource(Res.string.chat_empty), style = typography.body.copy(color = colors.textSecondary))
                }
            }
            if (visibleDetail != null) {
                TopicChatComposer(
                    state = viewState.composer,
                    isEnabled = viewState.canInteract && !viewState.isLeaveDialogOpen && viewState.reportTarget == null,
                    isOnline = viewState.isOnline,
                    eventHandler = eventHandler,
                )
            }
        }
    }
}
