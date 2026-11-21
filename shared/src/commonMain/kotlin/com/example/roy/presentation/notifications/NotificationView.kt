package com.example.roy.presentation.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.roy.domain.notifications.NotificationChannel
import com.example.roy.domain.notifications.NotificationEntry
import com.example.roy.domain.notifications.PushPermission
import com.example.roy.presentation.components.RoyScreenHeader
import com.example.roy.presentation.components.feedback.EmptyState
import com.example.roy.presentation.components.SecondaryButton
import com.example.roy.presentation.components.TertiaryButton
import com.example.roy.presentation.components.cards.RoyCard
import com.example.roy.presentation.components.feedback.ErrorState
import com.example.roy.presentation.components.feedback.LoadingMode
import com.example.roy.presentation.components.feedback.LoadingState
import com.example.roy.presentation.core.formatLocalDateTime
import com.example.roy.presentation.theme.RoyTheme
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.notifications_settings_hint
import roy.shared.generated.resources.notifications_empty_hint
import roy.shared.generated.resources.notifications_enabled
import roy.shared.generated.resources.notifications_disabled
import roy.shared.generated.resources.notifications_back
import roy.shared.generated.resources.notifications_center
import roy.shared.generated.resources.notifications_conflict
import roy.shared.generated.resources.notifications_empty
import roy.shared.generated.resources.notifications_invalid_cursor
import roy.shared.generated.resources.notifications_loading
import roy.shared.generated.resources.notifications_more
import roy.shared.generated.resources.notifications_nearby_in_app
import roy.shared.generated.resources.notifications_nearby_push
import roy.shared.generated.resources.notifications_offline
import roy.shared.generated.resources.notifications_permission_allow
import roy.shared.generated.resources.notifications_permission_denied
import roy.shared.generated.resources.notifications_permission_later
import roy.shared.generated.resources.notifications_permission_manage
import roy.shared.generated.resources.notifications_permission_not_asked
import roy.shared.generated.resources.notifications_permission_settings
import roy.shared.generated.resources.notifications_personal
import roy.shared.generated.resources.notifications_reminders
import roy.shared.generated.resources.notifications_saving
import roy.shared.generated.resources.notifications_settings
import roy.shared.generated.resources.notifications_target_unavailable
import roy.shared.generated.resources.notifications_unavailable
import roy.shared.generated.resources.notifications_unread

@Composable
internal fun NotificationView(
    mode: NotificationMode,
    viewState: NotificationViewState,
    permission: PushPermission,
    eventHandler: (NotificationEvent) -> Unit,
) {
    val colors = RoyTheme.colors
    val spacing = RoyTheme.dimensions.spacing
    val refresh = { eventHandler(NotificationEvent.OnRefresh(mode)) }
    val loading = if (mode == NotificationMode.Settings) viewState.isSettingsLoading else viewState.isCenterLoading
    val issue = if (mode == NotificationMode.Settings) viewState.settingsIssue else viewState.centerIssue
    val isTargetUnavailable = mode == NotificationMode.Center && issue == NotificationIssue.TargetUnavailable
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val errorMaxHeight = maxHeight / 2
        Column(Modifier.fillMaxSize()) {
            if (isTargetUnavailable && !loading && !viewState.isLoadingMore) {
                ErrorState(
                    safeMessage = NotificationIssue.TargetUnavailable.message(),
                    isRetryEnabled = viewState.isOnline,
                    onRetry = refresh,
                    modifier = Modifier.heightIn(max = errorMaxHeight)
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = spacing.comfortable),
                )
            }
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = spacing.comfortable),
                contentPadding = PaddingValues(vertical = spacing.comfortable),
                verticalArrangement = Arrangement.spacedBy(spacing.compact),
            ) {
                item {
                    RoyScreenHeader(
                        title = stringResource(if (mode == NotificationMode.Settings) Res.string.notifications_settings else Res.string.notifications_center),
                        onBack = { eventHandler(NotificationEvent.OnBack) },
                        backLabel = stringResource(Res.string.notifications_back),
                        subtitle = if (mode == NotificationMode.Settings) stringResource(Res.string.notifications_settings_hint) else null,
                    )
                }
                if (mode == NotificationMode.Settings) {
                    if (permission != PushPermission.Allowed) {
                        item {
                            if (viewState.isPermissionBannerDismissed) {
                                TertiaryButton(stringResource(Res.string.notifications_permission_manage), {
                                    eventHandler(NotificationEvent.OnDismissPermission(false))
                                })
                            } else {
                                PermissionBanner(
                                    permission,
                                    onRequest = { eventHandler(NotificationEvent.OnRequestPermission) },
                                    onDismiss = { eventHandler(NotificationEvent.OnDismissPermission(true)) },
                                )
                            }
                        }
                    }
                    viewState.settings?.let { settings ->
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(spacing.compact)) {
                                val enabled = viewState.isOnline && !viewState.isSettingsLoading && viewState.saving == null
                                NotificationToggle(Res.string.notifications_reminders, settings.remindersPushEnabled, enabled) {
                                    eventHandler(NotificationEvent.OnChange(NotificationChannel.RemindersPush, it))
                                }
                                NotificationToggle(Res.string.notifications_personal, settings.personalPushEnabled, enabled) {
                                    eventHandler(NotificationEvent.OnChange(NotificationChannel.PersonalPush, it))
                                }
                                NotificationToggle(Res.string.notifications_nearby_push, settings.extraPushEnabled, enabled) {
                                    eventHandler(NotificationEvent.OnChange(NotificationChannel.NearbyPush, it))
                                }
                                NotificationToggle(Res.string.notifications_nearby_in_app, settings.extraInAppEnabled, enabled) {
                                    eventHandler(NotificationEvent.OnChange(NotificationChannel.NearbyInApp, it))
                                }
                            }
                        }
                    }
                    if (viewState.saving != null) item { LoadingState(LoadingMode.Inline, stringResource(Res.string.notifications_saving)) }
                } else {
                    items(viewState.items, key = NotificationEntry::id) { entry ->
                        NotificationCard(entry, viewState.isOnline) { eventHandler(NotificationEvent.OnOpen(entry.id)) }
                    }
                }
                if (loading || viewState.isLoadingMore) {
                    item { LoadingState(LoadingMode.Inline, stringResource(Res.string.notifications_loading)) }
                } else if (issue != null) {
                    if (!isTargetUnavailable) item { ErrorState(issue.message(), viewState.isOnline, refresh) }
                } else if (mode == NotificationMode.Center && viewState.items.isEmpty()) {
                    item {
                        EmptyState(
                            title = stringResource(Res.string.notifications_empty),
                            body = stringResource(Res.string.notifications_empty_hint),
                            modifier = Modifier.padding(vertical = spacing.extraLarge),
                        )
                    }
                }
                if (mode == NotificationMode.Center && viewState.nextCursor != null && !loading && issue == null) {
                    item {
                        SecondaryButton(
                            stringResource(Res.string.notifications_more),
                            { eventHandler(NotificationEvent.OnMore) },
                            Modifier.fillMaxWidth(),
                            viewState.isOnline && !viewState.isLoadingMore,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionBanner(permission: PushPermission, onRequest: () -> Unit, onDismiss: () -> Unit) {
    val denied = permission == PushPermission.Denied
    RoyCard(Modifier.fillMaxWidth()) {
        BasicText(
            stringResource(if (denied) Res.string.notifications_permission_denied else Res.string.notifications_permission_not_asked),
            style = RoyTheme.typography.body.copy(color = RoyTheme.colors.textPrimary),
        )
        SecondaryButton(
            stringResource(if (denied) Res.string.notifications_permission_settings else Res.string.notifications_permission_allow),
            onRequest,
        )
        TertiaryButton(stringResource(Res.string.notifications_permission_later), onDismiss)
    }
}

@Composable
private fun NotificationToggle(label: StringResource, checked: Boolean, enabled: Boolean, onChange: (Boolean) -> Unit) {
    val colors = RoyTheme.colors
    Row(
        Modifier.fillMaxWidth().sizeIn(minHeight = RoyTheme.dimensions.minimumTouchTarget)
            .clip(RoundedCornerShape(RoyTheme.dimensions.radii.card))
            .background(colors.surface)
            .toggleable(checked, enabled = enabled, role = Role.Switch, onValueChange = onChange)
            .padding(RoyTheme.dimensions.spacing.medium),
        horizontalArrangement = Arrangement.spacedBy(RoyTheme.dimensions.spacing.small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(RoyTheme.dimensions.spacing.extraSmall)) {
            BasicText(
                stringResource(label),
                style = RoyTheme.typography.headingSmall.copy(color = if (enabled) colors.textPrimary else colors.textDisabled),
            )
            BasicText(
                stringResource(if (checked) Res.string.notifications_enabled else Res.string.notifications_disabled),
                style = RoyTheme.typography.bodySmall.copy(color = colors.textSecondary),
            )
        }
        Box(
            Modifier.size(width = 42.dp, height = 24.dp)
                .background(if (checked && enabled) colors.accent else colors.secondary, CircleShape)
                .border(1.dp, colors.outline, CircleShape).padding(3.dp),
            contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart,
        ) {
            Box(Modifier.size(18.dp).background(if (enabled) colors.textPrimary else colors.textDisabled, CircleShape))
        }
    }
}

@Composable
private fun NotificationCard(entry: NotificationEntry, enabled: Boolean, onOpen: () -> Unit) {
    val colors = RoyTheme.colors
    RoyCard(
        Modifier.fillMaxWidth().border(1.dp, colors.outline, RoundedCornerShape(RoyTheme.dimensions.radii.card)),
        onClick = onOpen.takeIf { enabled && (entry.target != null || entry.readAt == null) },
    ) {
        if (entry.readAt == null) {
            BasicText(
                stringResource(Res.string.notifications_unread),
                style = RoyTheme.typography.bodySmall.copy(color = colors.accent),
            )
        }
        BasicText(entry.title, style = RoyTheme.typography.headingSmall.copy(color = colors.textPrimary))
        if (entry.body.isNotBlank()) {
            BasicText(entry.body, style = RoyTheme.typography.bodySmall.copy(color = colors.textSecondary))
        }
        BasicText(formatLocalDateTime(entry.createdAt), style = RoyTheme.typography.bodySmall.copy(color = colors.textSecondary))
    }
}

@Composable
private fun NotificationIssue.message(): String = stringResource(when (this) {
    NotificationIssue.Offline -> Res.string.notifications_offline
    NotificationIssue.Conflict -> Res.string.notifications_conflict
    NotificationIssue.InvalidCursor -> Res.string.notifications_invalid_cursor
    NotificationIssue.Unavailable -> Res.string.notifications_unavailable
    NotificationIssue.TargetUnavailable -> Res.string.notifications_target_unavailable
})
