package com.example.roy.presentation.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.roy.presentation.components.ForwardChevron
import com.example.roy.presentation.theme.AppTheme
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.map_information
import roy.shared.generated.resources.profile_edit
import roy.shared.generated.resources.profile_notification_bell
import roy.shared.generated.resources.profile_notifications
import roy.shared.generated.resources.profile_settings_about
import roy.shared.generated.resources.profile_settings_account
import roy.shared.generated.resources.profile_settings_account_hint
import roy.shared.generated.resources.profile_settings_edit_hint
import roy.shared.generated.resources.profile_settings_lock
import roy.shared.generated.resources.profile_settings_notifications_hint
import roy.shared.generated.resources.profile_settings_security
import roy.shared.generated.resources.profile_settings_security_hint
import roy.shared.generated.resources.profile_settings_shield
import roy.shared.generated.resources.tab_profile

@Composable
internal fun ProfileSettingsHome(state: ProfileViewState, eventHandler: (ProfileViewEvent) -> Unit) {
    val colors = AppTheme.colors
    val radii = AppTheme.dimensions.radii
    val spacing = AppTheme.dimensions.spacing
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(radii.large))
            .background(colors.primaryGradient.start.copy(alpha = 0.18f).compositeOver(colors.surface))
            .clickable(enabled = state.canEdit, role = Role.Button) {
                eventHandler(ProfileViewEvent.OnSettingsSectionOpened(ProfileSettingsSection.Identity))
            }
            .padding(spacing.medium),
        verticalArrangement = Arrangement.spacedBy(spacing.small),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ProfileAvatarImage(state.user?.displayName.orEmpty(), state.avatar, placeholder = {
            Box(Modifier.size(it).background(colors.surfaceElevated, CircleShape), contentAlignment = Alignment.Center) {
                Image(
                    painterResource(Res.drawable.tab_profile),
                    contentDescription = null,
                    modifier = Modifier.size(spacing.space48),
                    colorFilter = ColorFilter.tint(colors.textDisabled),
                )
            }
        })
        SettingsRowContent(
            title = stringResource(Res.string.profile_edit),
            description = stringResource(Res.string.profile_settings_edit_hint),
            enabled = state.canEdit,
        )
    }

    Column {
        SettingsDivider()
        SettingsLink(
            stringResource(Res.string.profile_notifications),
            stringResource(Res.string.profile_settings_notifications_hint),
            Res.drawable.profile_notification_bell,
        ) { eventHandler(ProfileViewEvent.OnSettingsSectionOpened(ProfileSettingsSection.Notifications)) }
        SettingsDivider()
        SettingsLink(
            stringResource(Res.string.profile_settings_security),
            stringResource(Res.string.profile_settings_security_hint),
            Res.drawable.profile_settings_shield,
            enabled = state.canEdit,
        ) { eventHandler(ProfileViewEvent.OnSettingsSectionOpened(ProfileSettingsSection.Security)) }
        SettingsDivider()
        SettingsLink(
            stringResource(Res.string.profile_settings_account),
            stringResource(Res.string.profile_settings_account_hint),
            Res.drawable.profile_settings_lock,
        ) { eventHandler(ProfileViewEvent.OnSettingsSectionOpened(ProfileSettingsSection.Account)) }
        SettingsDivider()
        SettingsLink(
            stringResource(Res.string.profile_settings_about),
            description = null,
            Res.drawable.map_information,
        ) { eventHandler(ProfileViewEvent.OnAboutRequested) }
        SettingsDivider()
    }
}

@Composable
private fun SettingsLink(
    title: String,
    description: String?,
    icon: DrawableResource,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val dimensions = AppTheme.dimensions
    Row(
        Modifier.fillMaxWidth().heightIn(min = dimensions.minimumTouchTarget)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = dimensions.spacing.extraSmall, vertical = dimensions.spacing.compact),
        horizontalArrangement = Arrangement.spacedBy(dimensions.spacing.medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(dimensions.iconSize),
            colorFilter = ColorFilter.tint(if (enabled) AppTheme.colors.textPrimary else AppTheme.colors.textDisabled),
        )
        SettingsRowContent(title, description, enabled, Modifier.weight(1f))
    }
}

@Composable
private fun SettingsRowContent(title: String, description: String?, enabled: Boolean, modifier: Modifier = Modifier) {
    val colors = AppTheme.colors
    val spacing = AppTheme.dimensions.spacing
    Row(
        modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(spacing.small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(spacing.extraSmall)) {
            BasicText(
                title,
                style = AppTheme.typography.body.copy(
                    color = if (enabled) colors.textPrimary else colors.textDisabled,
                    fontWeight = FontWeight.SemiBold,
                ),
            )
            if (description != null) {
                BasicText(
                    description,
                    style = AppTheme.typography.bodySmall.copy(color = if (enabled) colors.textSecondary else colors.textDisabled),
                )
            }
        }
        ForwardChevron(if (enabled) colors.textSecondary else colors.textDisabled)
    }
}

@Composable
private fun SettingsDivider() {
    Spacer(Modifier.fillMaxWidth().height(1.dp).background(AppTheme.colors.outline))
}
