package com.example.roy.presentation.chats

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import kotlin.time.Clock
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.example.roy.domain.auth.AuthErrorCode
import com.example.roy.domain.chat.ChatListItem
import com.example.roy.domain.chat.chatUnreadBadge
import com.example.roy.presentation.components.AppScreenHeader
import com.example.roy.presentation.components.PrimaryButton
import com.example.roy.presentation.components.feedback.FeedbackAnimation
import com.example.roy.presentation.components.SecondaryButton
import com.example.roy.presentation.components.feedback.EmptyCourtyardIllustration
import com.example.roy.presentation.components.feedback.EmptyState
import com.example.roy.presentation.components.feedback.ErrorState
import com.example.roy.presentation.components.feedback.LoadingMode
import com.example.roy.presentation.components.feedback.LoadingState
import com.example.roy.presentation.core.formatLocalDateTime
import com.example.roy.presentation.theme.AppTheme
import com.example.roy.presentation.offline.OfflineStatus
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.feedback_retry
import roy.shared.generated.resources.empty_chats_body
import roy.shared.generated.resources.chat_list_title
import roy.shared.generated.resources.chat_list_intro
import roy.shared.generated.resources.chat_list_error
import roy.shared.generated.resources.chat_list_load_more
import roy.shared.generated.resources.chat_list_loading
import roy.shared.generated.resources.chat_list_no_messages
import roy.shared.generated.resources.chat_list_read_error
import roy.shared.generated.resources.chat_list_unread
import roy.shared.generated.resources.empty_chats_open_map
import roy.shared.generated.resources.empty_chats_title
import roy.shared.generated.resources.offline_no_cache

@Composable
internal fun ChatListView(
    viewState: ChatListViewState,
    eventHandler: (ChatListViewEvent) -> Unit,
) {
    val spacing = AppTheme.dimensions.spacing
    val isOffline = !viewState.isOnline || viewState.cachedFetchedAt != null || viewState.error == AuthErrorCode.Network
    if (viewState.rows.isEmpty() && !isOffline) {
        Column(Modifier.fillMaxSize().padding(horizontal = spacing.comfortable, vertical = spacing.medium)) {
            AppScreenHeader(title = stringResource(Res.string.chat_list_title))
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                when {
                    viewState.isLoading -> ChatListSkeleton()
                    viewState.error != null -> ChatListFailure(chatListError(viewState.error)) { eventHandler(ChatListViewEvent.OnRetry) }
                    else -> ChatListEmptyContent { eventHandler(ChatListViewEvent.OnOpenMap) }
                }
            }
        }
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = spacing.comfortable, vertical = spacing.medium),
        verticalArrangement = Arrangement.spacedBy(spacing.compact),
    ) {
        item {
            AppScreenHeader(
                title = stringResource(Res.string.chat_list_title),
                subtitle = stringResource(Res.string.chat_list_intro),
            )
        }
        if (isOffline) item { OfflineStatus(viewState.cachedFetchedAt) }
        items(viewState.rows, key = { it.chatId }) { row ->
            ChatListRow(row) { eventHandler(ChatListViewEvent.OnOpenChat(row.chatId)) }
        }
        item {
            when {
                viewState.isLoading -> LoadingState(LoadingMode.Inline, stringResource(Res.string.chat_list_loading))
                viewState.error != null -> ErrorState(
                    if (isOffline && viewState.rows.isEmpty()) stringResource(Res.string.offline_no_cache) else chatListError(viewState.error),
                    true, { eventHandler(ChatListViewEvent.OnRetry) },
                )
                viewState.rows.isEmpty() -> BasicText(
                    stringResource(Res.string.empty_chats_title),
                    style = AppTheme.typography.body.copy(color = AppTheme.colors.textSecondary),
                )
                viewState.nextCursor != null && !isOffline -> SecondaryButton(
                    text = stringResource(Res.string.chat_list_load_more),
                    onClick = { eventHandler(ChatListViewEvent.OnLoadMore) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
internal fun EmptyChatList(onOpenMap: () -> Unit) {
    val spacing = AppTheme.dimensions.spacing
    Column(Modifier.fillMaxSize().padding(horizontal = spacing.comfortable, vertical = spacing.medium)) {
        AppScreenHeader(title = stringResource(Res.string.chat_list_title))
        Box(Modifier.weight(1f).fillMaxWidth()) { ChatListEmptyContent(onOpenMap) }
    }
}

@Composable
private fun ChatListEmptyContent(onOpenMap: () -> Unit) {
    val spacing = AppTheme.dimensions.spacing
    Column(Modifier.fillMaxSize()) {
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            val viewport = maxHeight
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).heightIn(min = viewport),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                EmptyState(
                    title = stringResource(Res.string.empty_chats_title),
                    body = stringResource(Res.string.empty_chats_body),
                    illustration = { EmptyCourtyardIllustration() },
                )
            }
        }
        PrimaryButton(
            text = stringResource(Res.string.empty_chats_open_map), onClick = onOpenMap,
            modifier = Modifier.fillMaxWidth().padding(vertical = spacing.small),
        )
    }
}

@Composable
private fun ChatListFailure(message: String, onRetry: () -> Unit) {
    val spacing = AppTheme.dimensions.spacing
    Column(Modifier.fillMaxSize()) {
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            val viewport = maxHeight
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).heightIn(min = viewport),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                FeedbackAnimation(isError = true, isCompact = viewport < 400.dp)
                Spacer(Modifier.height(spacing.space64))
                BasicText(message, style = AppTheme.typography.bodySmall.copy(
                    color = AppTheme.colors.textSecondary, textAlign = TextAlign.Center,
                ))
            }
        }
        PrimaryButton(
            text = stringResource(Res.string.feedback_retry), onClick = onRetry,
            modifier = Modifier.fillMaxWidth().padding(vertical = spacing.small),
        )
    }
}

@Composable
private fun ChatListSkeleton() {
    val dimensions = AppTheme.dimensions
    val description = stringResource(Res.string.chat_list_loading)
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(top = dimensions.spacing.medium)
            .clearAndSetSemantics {
                contentDescription = description
                progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate
            },
        verticalArrangement = Arrangement.spacedBy(dimensions.spacing.compact),
    ) {
        repeat(4) { index ->
            Row(
                Modifier.fillMaxWidth().height(70.dp)
                    .background(AppTheme.colors.surface, RoundedCornerShape(dimensions.radii.card))
                    .padding(dimensions.spacing.medium),
                horizontalArrangement = Arrangement.spacedBy(dimensions.spacing.large),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(dimensions.spacing.small)) {
                    Box(Modifier.fillMaxWidth(if (index % 2 == 0) 0.72f else 0.58f).height(12.dp)
                        .background(AppTheme.colors.outline, CircleShape))
                    Box(Modifier.fillMaxWidth(0.82f).height(10.dp)
                        .background(AppTheme.colors.outline, CircleShape))
                }
                Box(Modifier.size(40.dp, 10.dp).background(AppTheme.colors.outline, CircleShape))
            }
        }
    }
}
@Composable
private fun ChatListRow(item: ChatListItem, onClick: () -> Unit) {
    val dimensions = AppTheme.dimensions
    val colors = AppTheme.colors
    val type = AppTheme.typography
    val shape = RoundedCornerShape(dimensions.radii.card)
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = dimensions.minimumTouchTarget)
            .clip(shape).background(colors.surface).border(androidx.compose.ui.unit.Dp.Hairline, colors.outline, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(dimensions.spacing.medium),
        horizontalArrangement = Arrangement.spacedBy(dimensions.spacing.compact),
        verticalAlignment = Alignment.Top,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(dimensions.spacing.extraSmall)) {
            ChatListHeading(topic = item.topic, address = item.address)
            BasicText(
                item.preview ?: stringResource(Res.string.chat_list_no_messages),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                style = type.bodySmall.copy(color = colors.textSecondary),
            )
        }
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(dimensions.spacing.small)) {
            item.lastMessageAt?.let { timestamp ->
                BasicText(
                    formatChatListMessageTime(timestamp, Clock.System.now()),
                    Modifier.widthIn(max = 96.dp).clearAndSetSemantics {
                        contentDescription = formatLocalDateTime(timestamp)
                    },
                    style = type.caption.copy(color = colors.textSecondary),
                )
            }
            chatUnreadBadge(item.unreadCount)?.let { badge ->
                val description = stringResource(Res.string.chat_list_unread, badge)
                BasicText(
                    badge,
                    Modifier.background(colors.primaryActionBackground, CircleShape)
                        .padding(horizontal = dimensions.spacing.small, vertical = dimensions.spacing.extraSmall)
                        .clearAndSetSemantics { contentDescription = description },
                    style = type.caption.copy(color = colors.primaryActionContent),
                )
            }
        }
    }
}

@Composable
private fun ChatListHeading(topic: String, address: String) {
    val type = AppTheme.typography
    val colors = AppTheme.colors
    val topicStyle = type.button.copy(color = colors.textPrimary)
    val addressStyle = type.bodySmall.copy(color = colors.textSecondary)
    val measurer = rememberTextMeasurer()
    val inlineHeading = buildAnnotatedString {
        withStyle(topicStyle.toSpanStyle()) { append(topic) }
        append(" · ")
        append(address)
    }
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val inlineFits = address.isNotBlank() && !measurer.measure(
            text = inlineHeading,
            style = addressStyle,
            softWrap = false,
            maxLines = 1,
            constraints = Constraints(maxWidth = constraints.maxWidth),
        ).hasVisualOverflow
        if (inlineFits) {
            BasicText(inlineHeading, maxLines = 1, softWrap = false, style = addressStyle)
        } else {
            Column {
                BasicText(topic, maxLines = 2, overflow = TextOverflow.Ellipsis, style = topicStyle)
                if (address.isNotBlank()) {
                    BasicText(address, style = addressStyle)
                }
            }
        }
    }
}

@Composable
private fun chatListError(code: AuthErrorCode): String = stringResource(
    if (code == AuthErrorCode.Network) Res.string.chat_list_read_error else Res.string.chat_list_error,
)
