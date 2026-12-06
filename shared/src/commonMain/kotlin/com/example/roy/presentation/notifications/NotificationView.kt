package com.example.roy.presentation.notifications

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.roy.domain.notifications.NotificationChannel
import com.example.roy.domain.notifications.PushPermission
import com.example.roy.presentation.components.PrimaryButton
import com.example.roy.presentation.components.ScreenBackButton
import com.example.roy.presentation.components.SecondaryButton
import com.example.roy.presentation.components.TertiaryButton
import com.example.roy.presentation.components.cards.AppCard
import com.example.roy.presentation.components.feedback.ErrorState
import com.example.roy.presentation.components.feedback.LoadingMode
import com.example.roy.presentation.components.feedback.LoadingState
import com.example.roy.presentation.theme.AppTheme
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.*

@Composable
internal fun NotificationView(
    mode: NotificationMode,
    viewState: NotificationViewState,
    permission: PushPermission,
    eventHandler: (NotificationEvent) -> Unit,
) {
    if (mode == NotificationMode.Center) {
        NotificationCenterView(viewState, eventHandler)
        return
    }
    val spacing = AppTheme.dimensions.spacing
    Box(Modifier.fillMaxSize().background(AppTheme.colors.background)) {
        Column(Modifier.fillMaxSize().padding(horizontal = spacing.comfortable)
            .padding(top = if (viewState.isSettingsSaved) spacing.extraLarge else spacing.space40)) {
            if (viewState.isSettingsSaved) {
                NotificationSavedContent(Modifier.weight(1f))
                NotificationSettingsAction(
                    text = stringResource(Res.string.notification_settings_done),
                    onClick = { eventHandler(NotificationEvent.OnDone) },
                )
            } else if (permission == PushPermission.NotAsked && !viewState.isPermissionBannerDismissed) {
                NotificationPermissionExplanation(viewState, eventHandler)
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(bottom = spacing.medium),
                    verticalArrangement = Arrangement.spacedBy(spacing.compact),
                ) {
                    item(key = "heading") {
                        Column(verticalArrangement = Arrangement.spacedBy(spacing.small)) {
                            BasicText(
                                stringResource(Res.string.notification_settings_title),
                                Modifier.semantics { heading() },
                                style = AppTheme.typography.headingLarge.copy(color = AppTheme.colors.textPrimary),
                            )
                            BasicText(
                                stringResource(Res.string.notification_settings_hint),
                                style = AppTheme.typography.body.copy(fontSize = 15.sp, lineHeight = 20.sp,
                                    color = AppTheme.colors.textSecondary),
                            )
                        }
                    }
                    val settings = viewState.draftSettings ?: viewState.settings
                    if (settings != null) {
                        val enabled = viewState.isOnline && !viewState.isSettingsLoading && viewState.saving == null
                        item(key = "reminders") {
                            NotificationToggle(Res.string.notification_settings_reminders,
                                Res.string.notification_settings_reminders_hint, settings.remindersPushEnabled, enabled) {
                                eventHandler(NotificationEvent.OnChange(NotificationChannel.RemindersPush, it))
                            }
                        }
                        item(key = "personal") {
                            NotificationToggle(Res.string.notification_settings_personal,
                                Res.string.notification_settings_personal_hint, settings.personalPushEnabled, enabled) {
                                eventHandler(NotificationEvent.OnChange(NotificationChannel.PersonalPush, it))
                            }
                        }
                        item(key = "additional") {
                            NotificationToggle(Res.string.notification_settings_additional,
                                Res.string.notification_settings_additional_hint, settings.extraPushEnabled, enabled) {
                                eventHandler(NotificationEvent.OnChange(NotificationChannel.NearbyPush, it))
                            }
                        }
                        // This independent existing channel must remain available alongside the Figma push channels.
                        item(key = "in-app") {
                            NotificationToggle(Res.string.notifications_nearby_in_app,
                                Res.string.notification_settings_in_app_hint, settings.extraInAppEnabled, enabled) {
                                eventHandler(NotificationEvent.OnChange(NotificationChannel.NearbyInApp, it))
                            }
                        }
                    }
                    if (permission != PushPermission.Allowed) {
                        item(key = "permission") {
                            if (viewState.isPermissionBannerDismissed) {
                                TertiaryButton(stringResource(Res.string.notifications_permission_manage), {
                                    eventHandler(NotificationEvent.OnDismissPermission(false))
                                })
                            } else {
                                PermissionBanner(permission,
                                    onRequest = { eventHandler(NotificationEvent.OnRequestPermission) },
                                    onDismiss = { eventHandler(NotificationEvent.OnDismissPermission(true)) },
                                )
                            }
                        }
                    }
                    if (viewState.isSettingsLoading) item(key = "loading") {
                        LoadingState(LoadingMode.Inline, stringResource(Res.string.notifications_loading))
                    }
                    if (viewState.settingsIssue != null) item(key = "issue") {
                        ErrorState(viewState.settingsIssue.message(), viewState.isOnline && viewState.saving == null,
                            { eventHandler(NotificationEvent.OnRefresh(NotificationMode.Settings)) })
                    }
                }
                NotificationSettingsAction(
                    text = stringResource(if (viewState.saving != null) Res.string.notifications_saving
                        else Res.string.notification_settings_save),
                    onClick = { eventHandler(NotificationEvent.OnSave) },
                    isEnabled = viewState.isOnline && !viewState.isSettingsLoading && viewState.settings != null,
                    isSubmitting = viewState.saving != null,
                )
            }
        }
        ScreenBackButton(
            onClick = { eventHandler(NotificationEvent.OnBack) },
            contentDescription = stringResource(Res.string.notifications_back),
            modifier = Modifier.padding(start = spacing.comfortable),
        )
    }
}

@Composable
private fun ColumnScope.NotificationPermissionExplanation(
    viewState: NotificationViewState,
    eventHandler: (NotificationEvent) -> Unit,
) {
    val spacing = AppTheme.dimensions.spacing
    LazyColumn(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        contentPadding = PaddingValues(bottom = spacing.medium),
        verticalArrangement = Arrangement.spacedBy(spacing.compact),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.small)) {
                BasicText(stringResource(Res.string.notification_permission_title),
                    Modifier.semantics { heading() },
                    style = AppTheme.typography.headingLarge.copy(color = AppTheme.colors.textPrimary))
                BasicText(stringResource(Res.string.notification_permission_hint),
                    style = AppTheme.typography.body.copy(fontSize = 15.sp, lineHeight = 20.sp,
                        color = AppTheme.colors.textSecondary))
            }
        }
        item {
            NotificationPermissionExample(Res.string.notification_permission_meetings,
                Res.string.notification_permission_nearby, Res.string.notification_permission_nearby_hint)
        }
        item {
            NotificationPermissionExample(Res.string.notification_permission_messages,
                Res.string.notification_permission_message, Res.string.notification_permission_message_hint)
        }
        item {
            NotificationPermissionExample(Res.string.notification_permission_reminders,
                Res.string.notification_permission_reminder, Res.string.notification_permission_reminder_hint,
                Res.string.notification_permission_reminder_time)
        }
        if (viewState.isSettingsLoading) item {
            LoadingState(LoadingMode.Inline, stringResource(Res.string.notifications_loading))
        }
        if (viewState.settingsIssue != null) item {
            ErrorState(viewState.settingsIssue.message(), viewState.isOnline,
                { eventHandler(NotificationEvent.OnRefresh(NotificationMode.Settings)) })
        }
    }
    NotificationSettingsAction(stringResource(Res.string.notifications_permission_allow),
        { eventHandler(NotificationEvent.OnRequestPermission) })
    SecondaryButton(
        text = stringResource(Res.string.notifications_permission_later),
        onClick = { eventHandler(NotificationEvent.OnDismissPermission(true)) },
        modifier = Modifier.fillMaxWidth().padding(bottom = spacing.small),
    )
}

@Composable
private fun NotificationPermissionExample(
    category: StringResource,
    title: StringResource,
    description: StringResource,
    time: StringResource? = null,
) {
    val colors = AppTheme.colors
    val spacing = AppTheme.dimensions.spacing
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(AppTheme.dimensions.radii.card))
        .background(colors.surface).padding(spacing.medium),
        verticalArrangement = Arrangement.spacedBy(spacing.small)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween) {
            BasicText(stringResource(category),
                Modifier.border(1.dp, colors.outline, RoundedCornerShape(AppTheme.dimensions.radii.pill))
                    .padding(horizontal = spacing.small, vertical = 2.dp),
                style = AppTheme.typography.caption.copy(color = colors.textSecondary))
            if (time != null) BasicText(stringResource(time),
                style = AppTheme.typography.caption.copy(color = colors.textSecondary))
        }
        BasicText(stringResource(title), style = AppTheme.typography.body.copy(
            fontWeight = FontWeight.SemiBold, lineHeight = 20.sp, color = colors.textPrimary))
        BasicText(stringResource(description), style = AppTheme.typography.bodySmall.copy(
            fontSize = 13.sp, lineHeight = 18.sp, color = colors.textSecondary))
    }
}

@Composable
private fun NotificationSettingsAction(
    text: String,
    onClick: () -> Unit,
    isEnabled: Boolean = true,
    isSubmitting: Boolean = false,
) {
    PrimaryButton(text = text, onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(vertical = AppTheme.dimensions.spacing.small),
        isEnabled = isEnabled, isSubmitting = isSubmitting,
    )
}

@Composable
private fun NotificationSavedContent(modifier: Modifier) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val viewportHeight = maxHeight
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).heightIn(min = viewportHeight),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Box(Modifier.size(160.dp), contentAlignment = Alignment.Center) {
                Image(painterResource(Res.drawable.notification_saved_mark), contentDescription = null,
                    modifier = Modifier.requiredSize(518.4.dp))
            }
            Spacer(Modifier.height(AppTheme.dimensions.spacing.medium))
            BasicText(stringResource(Res.string.notification_settings_saved),
                Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
                style = AppTheme.typography.body.copy(fontSize = 15.sp, lineHeight = 20.sp,
                    color = AppTheme.colors.textPrimary, textAlign = TextAlign.Center))
        }
    }
}

@Composable
private fun PermissionBanner(permission: PushPermission, onRequest: () -> Unit, onDismiss: () -> Unit) {
    val denied = permission == PushPermission.Denied
    AppCard(Modifier.fillMaxWidth()) {
        BasicText(stringResource(if (denied) Res.string.notifications_permission_denied
            else Res.string.notifications_permission_not_asked),
            style = AppTheme.typography.body.copy(color = AppTheme.colors.textPrimary))
        SecondaryButton(stringResource(if (denied) Res.string.notifications_permission_settings
            else Res.string.notifications_permission_allow), onRequest)
        TertiaryButton(stringResource(Res.string.notifications_permission_later), onDismiss)
    }
}

@Composable
private fun NotificationToggle(
    label: StringResource,
    description: StringResource,
    checked: Boolean,
    enabled: Boolean,
    onChange: (Boolean) -> Unit,
) {
    val colors = AppTheme.colors
    val spacing = AppTheme.dimensions.spacing
    Row(
        Modifier.fillMaxWidth().sizeIn(minHeight = AppTheme.dimensions.minimumTouchTarget)
            .clip(RoundedCornerShape(AppTheme.dimensions.radii.card)).background(colors.surface)
            .toggleable(checked, enabled = enabled, role = Role.Switch, onValueChange = onChange)
            .padding(horizontal = spacing.medium, vertical = spacing.compact),
        horizontalArrangement = Arrangement.spacedBy(spacing.small), verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(spacing.extraSmall)) {
            BasicText(stringResource(label), style = AppTheme.typography.body.copy(fontWeight = FontWeight.SemiBold,
                lineHeight = 20.sp, color = if (enabled) colors.textPrimary else colors.textDisabled))
            BasicText(stringResource(description), style = AppTheme.typography.bodySmall.copy(fontSize = 13.sp,
                lineHeight = 18.sp, color = colors.textSecondary))
        }
        Row(Modifier.widthIn(min = 108.dp).alpha(if (enabled) 1f else 0.45f),
            horizontalArrangement = Arrangement.spacedBy(spacing.small), verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(if (checked) Res.drawable.notification_channel_on else Res.drawable.notification_channel_off),
                contentDescription = null, modifier = Modifier.size(48.dp, 28.dp))
            BasicText(stringResource(if (checked) Res.string.notification_settings_on else Res.string.notification_settings_off),
                style = AppTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold, color = colors.textPrimary))
        }
    }
}

@Composable
internal fun NotificationIssue.message(): String = stringResource(when (this) {
    NotificationIssue.Offline -> Res.string.notifications_offline
    NotificationIssue.Conflict -> Res.string.notifications_conflict
    NotificationIssue.InvalidCursor -> Res.string.notifications_invalid_cursor
    NotificationIssue.Unavailable -> Res.string.notifications_unavailable
    NotificationIssue.TargetUnavailable -> Res.string.notifications_target_unavailable
})
