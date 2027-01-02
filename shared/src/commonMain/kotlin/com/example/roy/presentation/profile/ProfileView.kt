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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.roy.domain.profile.ProfileAvatar
import com.example.roy.domain.profile.ProfileProblem
import com.example.roy.presentation.components.PrimaryButton
import com.example.roy.presentation.components.feedback.ErrorState
import com.example.roy.presentation.components.AppScreenHeader
import com.example.roy.presentation.theme.AppTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.decodeToImageBitmap
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.profile_settings_security
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.auth_network
import roy.shared.generated.resources.profile_edit
import roy.shared.generated.resources.profile_back
import roy.shared.generated.resources.profile_settings_heading
import roy.shared.generated.resources.profile_security_hint
import roy.shared.generated.resources.profile_access_denied
import roy.shared.generated.resources.profile_deletion_uncertain
import roy.shared.generated.resources.profile_cached
import roy.shared.generated.resources.profile_change_password
import roy.shared.generated.resources.profile_image_too_large
import roy.shared.generated.resources.profile_invalid_current
import roy.shared.generated.resources.profile_invalid_image
import roy.shared.generated.resources.profile_invalid_name
import roy.shared.generated.resources.profile_new_password
import roy.shared.generated.resources.profile_new_password_length
import roy.shared.generated.resources.profile_notification_settings
import roy.shared.generated.resources.profile_notifications
import roy.shared.generated.resources.profile_offline
import roy.shared.generated.resources.profile_photo
import roy.shared.generated.resources.profile_unavailable

@Composable
internal fun ProfileView(
    viewState: ProfileViewState,
    eventHandler: (ProfileViewEvent) -> Unit,
    page: ProfilePage = ProfilePage.Overview,
    unreadNotificationCount: Long? = null,
) {
    if (page == ProfilePage.Overview) {
        ProfileOverviewContent(viewState, eventHandler, unreadNotificationCount)
        return
    }
    if (page == ProfilePage.Account) {
        ProfileAccountView(viewState, eventHandler)
        return
    }
    val spacing = AppTheme.dimensions.spacing
    Column(
        Modifier.fillMaxSize().background(AppTheme.colors.background)
            .verticalScroll(rememberScrollState()).imePadding()
            .padding(horizontal = spacing.comfortable)
            .padding(top = spacing.medium, bottom = spacing.comfortable),
        verticalArrangement = Arrangement.spacedBy(spacing.compact),
    ) {
        val title = when (page) {
            ProfilePage.Settings -> Res.string.profile_settings_heading
            ProfilePage.Identity -> Res.string.profile_edit
            ProfilePage.Notifications -> Res.string.profile_notifications
            ProfilePage.Security -> Res.string.profile_settings_security
            ProfilePage.Overview, ProfilePage.Account -> Res.string.profile_settings_heading
        }
        val canGoBack = viewState.operation == null && !viewState.isPickerPending && viewState.dialog == null &&
            !viewState.isFavoritesSaving && !viewState.isFavoritesEditorOpen
        val onBack = { eventHandler(ProfileViewEvent.OnSettingsDismissed) }
        if (page == ProfilePage.Identity) {
            ProfileSectionHeader(stringResource(title), canGoBack, onBack)
        } else {
            AppScreenHeader(
                title = stringResource(title),
                onBack = onBack,
                backLabel = stringResource(Res.string.profile_back),
                isBackEnabled = canGoBack,
            )
        }
        ProfileLoadFeedback(viewState, eventHandler)
        when (page) {
            ProfilePage.Settings -> ProfileSettingsHome(viewState, eventHandler)
            ProfilePage.Identity -> ProfileIdentityEditor(viewState, eventHandler)
            ProfilePage.Security -> ProfilePasswordEditor(viewState, eventHandler)
            ProfilePage.Notifications -> {
                ProfileSettingsRow(stringResource(Res.string.profile_notification_settings)) {
                    eventHandler(ProfileViewEvent.OnNotificationSettingsRequested)
                }
            }
            ProfilePage.Overview, ProfilePage.Account -> Unit
        }
    }
}

@Composable
internal fun ProfileLoadFeedback(viewState: ProfileViewState, eventHandler: (ProfileViewEvent) -> Unit) {
    if (!viewState.isOnline) ProfileText(stringResource(Res.string.profile_offline), live = true)
    if (viewState.isCached) ProfileText(stringResource(Res.string.profile_cached))
    if (viewState.error != null && (viewState.user == null || viewState.failedOperation == ProfileOperation.Load)) {
        ErrorState(stringResource(viewState.error.resource), viewState.isOnline && viewState.operation == null,
            { eventHandler(ProfileViewEvent.OnLoad) })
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
        if (editor == ProfileEditor.Identity) ProfileIdentityEditor(viewState, eventHandler)
        else ProfilePasswordEditor(viewState, eventHandler)
    }
}

@Composable
private fun ProfilePasswordEditor(viewState: ProfileViewState, eventHandler: (ProfileViewEvent) -> Unit) {
    ProfileText(stringResource(Res.string.profile_security_hint))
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

private val ProfileAvatarSize = 82.dp

@Composable
internal fun ProfileAvatarImage(
    name: String,
    avatar: ProfileAvatar.Image?,
    isHero: Boolean = false,
    placeholder: (@Composable (Dp) -> Unit)? = null,
) {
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
    } else if (placeholder != null) {
        placeholder(size)
    } else {
        val initials = name.split(Regex("\\s+")).mapNotNull { it.firstOrNull()?.uppercaseChar() }.take(2).joinToString("")
        Box(Modifier.size(size).background(if (isHero) AppTheme.colors.primaryGradient.start else AppTheme.colors.secondary, shape), contentAlignment = Alignment.Center) {
            if (!isHero) BasicText(initials, style = AppTheme.typography.headingMedium.copy(color = AppTheme.colors.textPrimary))
        }
    }
}

@Composable
internal fun ProfileText(text: String, live: Boolean = false) {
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
