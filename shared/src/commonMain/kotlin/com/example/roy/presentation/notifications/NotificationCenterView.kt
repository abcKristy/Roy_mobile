package com.example.roy.presentation.notifications

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.roy.domain.notifications.NotificationEntry
import com.example.roy.presentation.components.SecondaryButton
import com.example.roy.presentation.components.cards.RoyCard
import com.example.roy.presentation.components.feedback.EmptyState
import com.example.roy.presentation.components.feedback.ErrorState
import com.example.roy.presentation.components.feedback.LoadingMode
import com.example.roy.presentation.components.feedback.LoadingState
import com.example.roy.presentation.core.formatLocalDateTime
import com.example.roy.presentation.theme.RoyTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.*
import kotlin.time.Clock

@Composable
internal fun NotificationCenterView(state: NotificationViewState, eventHandler: (NotificationEvent) -> Unit) {
    val spacing = RoyTheme.dimensions.spacing
    val refresh = { eventHandler(NotificationEvent.OnRefresh(NotificationMode.Center)) }
    BoxWithConstraints(Modifier.fillMaxSize().background(RoyTheme.colors.background)) {
        val errorMaxHeight = maxHeight / 2
        Column(Modifier.fillMaxSize()) {
            if (state.centerIssue == NotificationIssue.TargetUnavailable && !state.isCenterLoading && !state.isLoadingMore) {
                ErrorState(
                    safeMessage = state.centerIssue.message(),
                    isRetryEnabled = state.isOnline,
                    onRetry = refresh,
                    modifier = Modifier.heightIn(max = errorMaxHeight)
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = spacing.comfortable)
                        .semantics { liveRegion = LiveRegionMode.Polite },
                )
            }
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(start = spacing.comfortable, end = spacing.comfortable, bottom = spacing.medium),
                verticalArrangement = Arrangement.spacedBy(spacing.compact),
            ) {
                item(key = "header") { NotificationCenterHeader(state, eventHandler) }
                item(key = "filters") { NotificationFilters(state.filter) { eventHandler(NotificationEvent.OnFilter(it)) } }
                items(state.visibleItems, key = NotificationEntry::id) { entry ->
                    NotificationCard(entry, state.isOnline) { eventHandler(NotificationEvent.OnOpen(entry.id)) }
                }
                if (state.isCenterLoading || state.isLoadingMore) {
                    item(key = "loading") { LoadingState(LoadingMode.Inline, stringResource(Res.string.notifications_loading)) }
                } else if (state.centerIssue != null) {
                    if (state.centerIssue != NotificationIssue.TargetUnavailable) {
                        item(key = "error") { ErrorState(state.centerIssue.message(), state.isOnline, refresh) }
                    }
                } else if (state.visibleItems.isEmpty()) {
                    item(key = "empty") {
                        EmptyState(
                            title = stringResource(if (state.items.isEmpty()) Res.string.notifications_empty else Res.string.notifications_filter_empty),
                            body = stringResource(if (state.items.isEmpty()) Res.string.notifications_empty_hint else Res.string.notifications_filter_empty_hint),
                            modifier = Modifier.padding(vertical = spacing.extraLarge),
                        )
                    }
                }
                if (state.nextCursor != null && !state.isCenterLoading && state.centerIssue == null) {
                    item(key = "more") {
                        SecondaryButton(
                            text = stringResource(Res.string.notifications_more),
                            onClick = { eventHandler(NotificationEvent.OnMore) },
                            modifier = Modifier.fillMaxWidth(),
                            isEnabled = state.isOnline && !state.isLoadingMore,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationCenterHeader(state: NotificationViewState, eventHandler: (NotificationEvent) -> Unit) {
    val dimensions = RoyTheme.dimensions
    val colors = RoyTheme.colors
    Column {
        Box(
            Modifier.size(dimensions.minimumTouchTarget).clickable(role = Role.Button) { eventHandler(NotificationEvent.OnBack) },
            contentAlignment = Alignment.Center,
        ) {
            Image(painterResource(Res.drawable.auth_back), stringResource(Res.string.notifications_back),
                Modifier.size(dimensions.iconSize), colorFilter = ColorFilter.tint(colors.textPrimary))
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(dimensions.spacing.small)) {
            BasicText(stringResource(Res.string.notifications_center),
                Modifier.weight(1f, fill = false).semantics { heading() },
                style = RoyTheme.typography.headingLarge.copy(color = colors.textPrimary))
            val unread = state.items.count { it.readAt == null }
            if (unread > 0) {
                val label = stringResource(Res.string.notifications_loaded_unread, unread)
                Box(Modifier.background(colors.primaryPressed, CircleShape)
                    .padding(horizontal = dimensions.spacing.small, vertical = dimensions.spacing.extraSmall)
                    .clearAndSetSemantics { contentDescription = label }) {
                    BasicText(unread.toString(), style = RoyTheme.typography.caption.copy(color = colors.textOnPrimary, fontWeight = FontWeight.Bold))
                }
            }
        }
    }
}

@Composable
private fun NotificationFilters(selected: NotificationFilter, onSelect: (NotificationFilter) -> Unit) {
    val dimensions = RoyTheme.dimensions
    val colors = RoyTheme.colors
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(dimensions.spacing.small)) {
        NotificationFilter.entries.forEach { filter ->
            Box(Modifier.sizeIn(minWidth = dimensions.minimumTouchTarget, minHeight = dimensions.minimumTouchTarget)
                .selectable(selected = selected == filter, role = Role.RadioButton, onClick = { onSelect(filter) }),
                contentAlignment = Alignment.Center) {
                BasicText(stringResource(filter.label()),
                    Modifier.clip(CircleShape).background(if (selected == filter) colors.primaryPressed else colors.surface)
                        .padding(dimensions.spacing.small),
                    style = RoyTheme.typography.caption.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold,
                        color = if (selected == filter) colors.textOnPrimary else colors.textSecondary))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun NotificationCard(entry: NotificationEntry, enabled: Boolean, onOpen: () -> Unit) {
    val colors = RoyTheme.colors
    val dimensions = RoyTheme.dimensions
    val unread = entry.readAt == null
    val status = stringResource(Res.string.notifications_unread)
    RoyCard(
        modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) { if (unread) stateDescription = status },
        onClick = onOpen.takeIf { enabled && (entry.target != null || unread) },
        containerColor = colors.surface,
    ) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(dimensions.spacing.extraSmall),
            maxItemsInEachRow = 2,
        ) {
            BasicText(stringResource(entry.category().label()),
                Modifier.border(1.dp, colors.outline, RoundedCornerShape(dimensions.radii.medium))
                    .padding(horizontal = dimensions.spacing.small, vertical = dimensions.spacing.extraSmall),
                style = RoyTheme.typography.caption.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold, color = colors.textSecondary))
            Row(horizontalArrangement = Arrangement.spacedBy(dimensions.spacing.small), verticalAlignment = Alignment.CenterVertically) {
                BasicText(notificationTime(entry), Modifier.weight(1f, fill = false),
                    style = RoyTheme.typography.caption.copy(fontSize = 13.sp, fontWeight = FontWeight.Normal, color = colors.textSecondary))
                if (unread) Box(Modifier.size(dimensions.spacing.small).background(colors.primaryGradient.start, CircleShape))
            }
        }
        BasicText(entry.title, style = RoyTheme.typography.body.copy(fontWeight = FontWeight.Bold,
            lineHeight = 20.sp, color = if (unread) colors.textPrimary else colors.textSecondary))
        if (entry.body.isNotBlank()) {
            BasicText(entry.body, style = RoyTheme.typography.bodySmall.copy(color = colors.textSecondary))
        }
    }
}

private fun NotificationFilter.label() = when (this) {
    NotificationFilter.All -> Res.string.notifications_filter_all
    NotificationFilter.Reminders -> Res.string.notifications_filter_reminders
    NotificationFilter.Personal -> Res.string.notifications_filter_personal
    NotificationFilter.Additional -> Res.string.notifications_filter_additional
}

@Composable
private fun notificationTime(entry: NotificationEntry): String {
    val age = Clock.System.now() - entry.createdAt
    return when {
        age.inWholeSeconds < 0 -> formatLocalDateTime(entry.createdAt)
        age.inWholeMinutes < 1 -> stringResource(Res.string.notifications_now)
        age.inWholeHours < 1 -> stringResource(Res.string.notifications_minutes, age.inWholeMinutes.toInt())
        age.inWholeHours < 24 -> stringResource(Res.string.notifications_hours, age.inWholeHours.toInt())
        else -> formatLocalDateTime(entry.createdAt)
    }
}
