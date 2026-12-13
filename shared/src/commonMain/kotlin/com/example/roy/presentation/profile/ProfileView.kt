package com.example.roy.presentation.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.roy.domain.auth.AuthUser
import com.example.roy.domain.profile.ProfileAvatar
import com.example.roy.domain.profile.ProfileProblem
import com.example.roy.presentation.components.DestructiveButton
import com.example.roy.presentation.components.PrimaryButton
import com.example.roy.presentation.components.SecondaryButton
import com.example.roy.presentation.components.TertiaryButton
import com.example.roy.presentation.components.feedback.ErrorState
import com.example.roy.presentation.components.ScreenBackButton
import com.example.roy.presentation.theme.AppTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.decodeToImageBitmap
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.profile_settings_about
import roy.shared.generated.resources.profile_settings_notification_feed
import roy.shared.generated.resources.profile_settings_logout
import roy.shared.generated.resources.profile_settings_edit_hint
import roy.shared.generated.resources.profile_settings_notifications_hint
import roy.shared.generated.resources.profile_settings_security
import roy.shared.generated.resources.profile_settings_security_hint
import roy.shared.generated.resources.profile_settings_account
import roy.shared.generated.resources.profile_settings_account_hint
import roy.shared.generated.resources.profile_settings_logout_hint
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.auth_network
import roy.shared.generated.resources.profile_edit
import roy.shared.generated.resources.profile_edit_hint
import roy.shared.generated.resources.profile_back
import roy.shared.generated.resources.profile_favorite_sports
import roy.shared.generated.resources.profile_settings_heading
import roy.shared.generated.resources.profile_security_hint
import roy.shared.generated.resources.profile_access_denied
import roy.shared.generated.resources.profile_age
import roy.shared.generated.resources.profile_avatar_removed
import roy.shared.generated.resources.profile_avatar_saved
import roy.shared.generated.resources.profile_cached
import roy.shared.generated.resources.profile_change_password
import roy.shared.generated.resources.profile_check_deletion
import roy.shared.generated.resources.profile_delete_account
import roy.shared.generated.resources.profile_deletion_currently_available
import roy.shared.generated.resources.profile_deletion_uncertain
import roy.shared.generated.resources.profile_image_too_large
import roy.shared.generated.resources.profile_invalid_current
import roy.shared.generated.resources.profile_invalid_image
import roy.shared.generated.resources.profile_invalid_name
import roy.shared.generated.resources.profile_name_saved
import roy.shared.generated.resources.profile_new_password
import roy.shared.generated.resources.profile_new_password_length
import roy.shared.generated.resources.profile_notification_settings
import roy.shared.generated.resources.profile_notifications
import roy.shared.generated.resources.profile_offline
import roy.shared.generated.resources.profile_phone
import roy.shared.generated.resources.profile_photo
import roy.shared.generated.resources.profile_pick_photo
import roy.shared.generated.resources.profile_policy
import roy.shared.generated.resources.profile_policy_retry
import roy.shared.generated.resources.profile_remove_photo
import roy.shared.generated.resources.profile_save_name
import roy.shared.generated.resources.profile_unavailable

@Composable
internal fun ProfileView(
    viewState: ProfileViewState,
    eventHandler: (ProfileViewEvent) -> Unit,
    policyOpenError: String? = null,
    page: ProfilePage = ProfilePage.Overview,
) {
    if (page == ProfilePage.Overview) {
        ProfileOverviewContent(viewState, eventHandler)
        return
    }
    val spacing = AppTheme.dimensions.spacing
    Column(
        Modifier.fillMaxSize().background(AppTheme.colors.background)
            .verticalScroll(rememberScrollState()).imePadding()
            .padding(spacing.comfortable),
        verticalArrangement = Arrangement.spacedBy(spacing.compact),
    ) {
        ScreenBackButton(
            onClick = { eventHandler(ProfileViewEvent.OnSettingsDismissed) },
            contentDescription = stringResource(Res.string.profile_back),
            isEnabled = viewState.operation == null && !viewState.isPickerPending && viewState.dialog == null &&
                !viewState.isFavoritesSaving && !viewState.isFavoritesEditorOpen,
        )
        val title = when (page) {
            ProfilePage.Settings -> Res.string.profile_settings_heading
            ProfilePage.Identity -> Res.string.profile_edit
            ProfilePage.Notifications -> Res.string.profile_notifications
            ProfilePage.Account -> Res.string.profile_settings_account
            ProfilePage.Security -> Res.string.profile_settings_security
            ProfilePage.Overview -> Res.string.profile_settings_heading
        }
        BasicText(stringResource(title), Modifier.semantics { heading() },
            style = AppTheme.typography.headingLarge.copy(color = AppTheme.colors.textPrimary))
        if (!viewState.isOnline) ProfileText(stringResource(Res.string.profile_offline), live = true)
        if (viewState.isCached) ProfileText(stringResource(Res.string.profile_cached))
        if (viewState.error != null && (viewState.user == null || viewState.failedOperation == ProfileOperation.Load)) {
            ErrorState(stringResource(viewState.error.resource), viewState.isOnline && viewState.operation == null,
                { eventHandler(ProfileViewEvent.OnLoad) })
        }
        when (page) {
            ProfilePage.Settings -> {
                ProfileSettingsRow(stringResource(Res.string.profile_edit), stringResource(Res.string.profile_settings_edit_hint), viewState.canEdit) {
                    eventHandler(ProfileViewEvent.OnSettingsSectionOpened(ProfileSettingsSection.Identity))
                }
                ProfileSettingsRow(stringResource(Res.string.profile_notifications), stringResource(Res.string.profile_settings_notifications_hint)) {
                    eventHandler(ProfileViewEvent.OnSettingsSectionOpened(ProfileSettingsSection.Notifications))
                }
                ProfileSettingsRow(stringResource(Res.string.profile_settings_security), stringResource(Res.string.profile_settings_security_hint), viewState.canEdit) {
                    eventHandler(ProfileViewEvent.OnSettingsSectionOpened(ProfileSettingsSection.Security))
                }
                ProfileSettingsRow(stringResource(Res.string.profile_settings_account), stringResource(Res.string.profile_settings_account_hint)) {
                    eventHandler(ProfileViewEvent.OnSettingsSectionOpened(ProfileSettingsSection.Account))
                }
                ProfileSettingsRow(stringResource(Res.string.profile_settings_about)) {
                    eventHandler(ProfileViewEvent.OnAboutRequested)
                }
            }
            ProfilePage.Identity -> {
                ProfileEditorContent(viewState, ProfileEditor.Identity, eventHandler)
                TertiaryButton(stringResource(Res.string.profile_favorite_sports),
                    { eventHandler(ProfileViewEvent.OnFavoritesEditorOpened) }, isEnabled = viewState.canEditFavorites)
            }
            ProfilePage.Security -> ProfileEditorContent(viewState, ProfileEditor.Password, eventHandler)
            ProfilePage.Notifications -> {
                ProfileSettingsRow(stringResource(Res.string.profile_settings_notification_feed)) {
                    eventHandler(ProfileViewEvent.OnNotificationsRequested)
                }
                ProfileSettingsRow(stringResource(Res.string.profile_notification_settings)) {
                    eventHandler(ProfileViewEvent.OnNotificationSettingsRequested)
                }
            }
            ProfilePage.Account -> {
                viewState.user?.let { ProfileIdentityText(it, Modifier.fillMaxWidth()) }
                val policy = viewState.policy
                if (policy != null) TertiaryButton(stringResource(Res.string.profile_policy, policy.version),
                    { eventHandler(ProfileViewEvent.OnOpenPolicy) })
                else if (viewState.isOnline) SecondaryButton(stringResource(Res.string.profile_policy_retry),
                    { eventHandler(ProfileViewEvent.OnRefreshPolicy) }, isEnabled = viewState.operation == null && !viewState.isPolicyRefreshing)
                DestructiveButton(stringResource(Res.string.profile_delete_account),
                    { eventHandler(ProfileViewEvent.OnDeleteAccountRequested) }, isEnabled = viewState.canSubmit)
                ProfileSettingsRow(stringResource(Res.string.profile_settings_logout), stringResource(Res.string.profile_settings_logout_hint),
                    viewState.operation == null && viewState.dialog == null && !viewState.isPickerPending) {
                    eventHandler(ProfileViewEvent.OnLogoutRequested)
                }
                if (viewState.error != null && viewState.dialog == null && viewState.failedOperation != ProfileOperation.Load) {
                    ProfileText(stringResource(viewState.error.resource), live = true)
                }
                if (viewState.isDeletionUncertain && viewState.dialog == null) {
                    ProfileDeletionStatus(viewState)
                    PrimaryButton(stringResource(Res.string.profile_check_deletion),
                        { eventHandler(ProfileViewEvent.OnCheckDeletion) },
                        isEnabled = viewState.isOnline && viewState.operation == null,
                        isSubmitting = viewState.operation == ProfileOperation.Deletion)
                }
            }
            ProfilePage.Overview -> Unit
        }
        policyOpenError?.let { ProfileText(it, live = true) }
    }
}

@Composable
private fun ProfileIdentityText(user: AuthUser, modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(AppTheme.dimensions.spacing.small)) {
        ProfileHeading(user.displayName)
        ProfileText(stringResource(Res.string.profile_phone, user.phone))
        ProfileText(stringResource(Res.string.profile_age, user.ageYears))
    }
}

/** P08 uses tighter card copy than the general-purpose card's fixed content padding. */
@Composable
private fun ProfileSettingsRow(
    title: String,
    description: String? = null,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
) {
    val dimensions = AppTheme.dimensions
    val shape = RoundedCornerShape(dimensions.radii.large)
    Column(
        Modifier.fillMaxWidth().heightIn(min = if (description == null) 76.dp else 80.dp).clip(shape)
            .background(AppTheme.colors.surface).border(1.dp, AppTheme.colors.outline, shape)
            .then(if (onClick != null) Modifier.clickable(enabled = enabled, role = Role.Button, onClick = onClick) else Modifier)
            .semantics(mergeDescendants = true) {
                if (!enabled) disabled()
            }
            .padding(horizontal = dimensions.spacing.medium, vertical = dimensions.spacing.medium),
        verticalArrangement = Arrangement.spacedBy(dimensions.spacing.extraSmall, Alignment.CenterVertically),
    ) {
        BasicText(title, style = AppTheme.typography.body.copy(
            fontWeight = FontWeight.SemiBold,
            color = if (enabled) AppTheme.colors.textPrimary else AppTheme.colors.textDisabled,
        ))
        if (description != null) BasicText(
            description, style = AppTheme.typography.bodySmall.copy(
                fontSize = 13.sp,
                color = if (enabled) AppTheme.colors.textSecondary else AppTheme.colors.textDisabled,
            ),
        )
    }
}

@Composable
internal fun ProfileEditorDialog(
    viewState: ProfileViewState,
    editor: ProfileEditor,
    eventHandler: (ProfileViewEvent) -> Unit,
) {
    val busy = viewState.operation != null || viewState.isPickerPending
    ProfileEditPanelFrame(isBusy = busy, onDismiss = { eventHandler(ProfileViewEvent.OnEditorDismissed) }) {
        ProfileHeading(stringResource(if (editor == ProfileEditor.Identity) Res.string.profile_edit else Res.string.profile_new_password))
        ProfileEditorContent(viewState, editor, eventHandler)
    }
}

@Composable
private fun ProfileEditorContent(viewState: ProfileViewState, editor: ProfileEditor, eventHandler: (ProfileViewEvent) -> Unit) {
        ProfileText(stringResource(if (editor == ProfileEditor.Identity) Res.string.profile_edit_hint else Res.string.profile_security_hint))
        if (editor == ProfileEditor.Identity) {
            viewState.user?.let { ProfileEditorIdentitySummary(viewState) }
            SecondaryButton(
                stringResource(Res.string.profile_pick_photo),
                { eventHandler(ProfileViewEvent.OnPickAvatarRequested) },
                modifier = Modifier.fillMaxWidth(),
                isEnabled = viewState.canSubmit,
            )
            if (viewState.hasAvatar) DestructiveButton(
                stringResource(Res.string.profile_remove_photo),
                { eventHandler(ProfileViewEvent.OnDeleteAvatarRequested) },
                modifier = Modifier.fillMaxWidth(),
                isEnabled = viewState.canSubmit,
            )
            viewState.error?.takeIf { viewState.failedOperation == ProfileOperation.Avatar && viewState.dialog == null }
                ?.let { ProfileText(stringResource(it.resource), live = true) }
            ProfileEditorNameField(viewState, eventHandler)
            ProfileEditorPhoneField(viewState)
            PrimaryButton(
                stringResource(Res.string.profile_save_name), { eventHandler(ProfileViewEvent.OnSaveName) },
                modifier = Modifier.fillMaxWidth(),
                isEnabled = viewState.canSaveName, isSubmitting = viewState.operation == ProfileOperation.Name,
            )
        } else {
            ProfileEditorPasswordFields(viewState, eventHandler)
            PrimaryButton(
                stringResource(Res.string.profile_change_password), { eventHandler(ProfileViewEvent.OnChangePasswordSubmitted) },
                modifier = Modifier.fillMaxWidth(),
                isEnabled = viewState.canChangePassword, isSubmitting = viewState.operation == ProfileOperation.Password,
            )
            viewState.error?.takeIf { viewState.failedOperation == ProfileOperation.Password &&
                it != ProfileProblem.InvalidCurrentPassword && it != ProfileProblem.InvalidNewPassword
            }?.let { ProfileText(stringResource(it.resource), live = true) }
        }
        viewState.notice?.let {
            val message = when (it) {
                ProfileNotice.NameSaved -> Res.string.profile_name_saved
                ProfileNotice.AvatarSaved -> Res.string.profile_avatar_saved
                ProfileNotice.AvatarRemoved -> Res.string.profile_avatar_removed
                ProfileNotice.DeletionCheckAvailable -> null
            }
            if (message != null) ProfileText(stringResource(message), live = true)
        }
}

@Composable
internal fun ProfileConfirmation(viewState: ProfileViewState, dialog: ProfileDialog, eventHandler: (ProfileViewEvent) -> Unit) {
    if (dialog == ProfileDialog.Logout) {
        ProfileLogoutConfirmationDialog(viewState, eventHandler)
        return
    }
    if (dialog == ProfileDialog.Deletion) {
        ProfileDeletionConfirmationDialog(viewState, eventHandler)
        return
    }
    if (dialog == ProfileDialog.AvatarRemoval) {
        ProfileAvatarRemovalPanel(viewState, eventHandler)
        return
    }
}

@Composable
private fun ProfileDeletionStatus(viewState: ProfileViewState) {
    val message = if (viewState.notice == ProfileNotice.DeletionCheckAvailable) {
        Res.string.profile_deletion_currently_available
    } else {
        Res.string.profile_deletion_uncertain
    }
    ProfileText(stringResource(message), live = true)
}

private val ProfileAvatarSize = 82.dp

@Composable
internal fun ProfileAvatarImage(name: String, avatar: ProfileAvatar.Image?, isHero: Boolean = false) {
    val image by produceState<ImageBitmap?>(null, avatar) {
        value = avatar?.let {
            try { withContext(Dispatchers.Default) { it.bytes.decodeToImageBitmap() } }
            catch (cancel: CancellationException) { throw cancel }
            catch (_: Exception) { null }
        }
    }
    val shape = CircleShape
    val size = ProfileAvatarSize
    val bitmap = image
    if (bitmap != null) {
        Image(bitmap, stringResource(Res.string.profile_photo), Modifier.size(size).clip(shape), contentScale = ContentScale.Crop)
    } else {
        val initials = name.split(Regex("\\s+")).mapNotNull { it.firstOrNull()?.uppercaseChar() }.take(2).joinToString("")
        Box(Modifier.size(size).background(if (isHero) AppTheme.colors.primaryGradient.start else AppTheme.colors.secondary, shape), contentAlignment = Alignment.Center) {
            if (!isHero) BasicText(initials, style = AppTheme.typography.headingMedium.copy(color = AppTheme.colors.textPrimary))
        }
    }
}

@Composable
private fun ProfileText(text: String, live: Boolean = false) {
    BasicText(
        text,
        if (live) Modifier.semantics { liveRegion = LiveRegionMode.Polite } else Modifier,
        style = AppTheme.typography.body.copy(color = AppTheme.colors.textSecondary),
    )
}

@Composable
private fun ProfileHeading(text: String) {
    BasicText(
        text, Modifier.semantics { heading() },
        style = AppTheme.typography.headingMedium.copy(color = AppTheme.colors.textPrimary),
    )
}

internal val ProfileProblem.resource
    get() = when (this) {
        ProfileProblem.InvalidName -> Res.string.profile_invalid_name
        ProfileProblem.InvalidCurrentPassword -> Res.string.profile_invalid_current
        ProfileProblem.InvalidNewPassword -> Res.string.profile_new_password_length
        ProfileProblem.InvalidImage -> Res.string.profile_invalid_image
        ProfileProblem.TooLarge -> Res.string.profile_image_too_large
        ProfileProblem.AccessDenied -> Res.string.profile_access_denied
        ProfileProblem.Network -> Res.string.auth_network
        ProfileProblem.DeletionUncertain -> Res.string.profile_deletion_uncertain
        ProfileProblem.Unavailable, ProfileProblem.UnexpectedResponse -> Res.string.profile_unavailable
    }
