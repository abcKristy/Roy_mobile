package com.example.roy.presentation.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.roy.presentation.components.AppActionButton
import com.example.roy.presentation.components.ForwardChevron
import com.example.roy.presentation.components.PrimaryButton
import com.example.roy.presentation.components.SecondaryButton
import com.example.roy.presentation.components.overlays.fullscreenDialogProperties
import com.example.roy.presentation.theme.AppLightColors
import com.example.roy.presentation.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.profile_avatar_removed
import roy.shared.generated.resources.profile_avatar_saved
import roy.shared.generated.resources.profile_cancel
import roy.shared.generated.resources.profile_edit_hint
import roy.shared.generated.resources.profile_favorite_sports
import roy.shared.generated.resources.profile_favorite_sports_empty
import roy.shared.generated.resources.profile_name_saved
import roy.shared.generated.resources.profile_photo_camera
import roy.shared.generated.resources.profile_photo_gallery
import roy.shared.generated.resources.profile_pick_photo
import roy.shared.generated.resources.profile_remove_photo
import roy.shared.generated.resources.profile_save_changes
import roy.shared.generated.resources.tab_profile

@Composable
internal fun ProfileIdentityEditor(state: ProfileViewState, eventHandler: (ProfileViewEvent) -> Unit) {
    val colors = AppTheme.colors
    val spacing = AppTheme.dimensions.spacing
    val keyboard = LocalSoftwareKeyboardController.current
    val focus = LocalFocusManager.current
    var showPhotoSources by rememberSaveable { mutableStateOf(false) }
    ProfileText(stringResource(Res.string.profile_edit_hint))
    state.user?.let { user ->
        Column(
            Modifier.fillMaxWidth().background(
                AppLightColors.primaryGradient.start.copy(alpha = 0.16f)
                    .compositeOver(AppLightColors.surfaceElevated),
                RoundedCornerShape(AppTheme.dimensions.radii.large),
            ).padding(spacing.medium),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing.small),
        ) {
            ProfileAvatarImage(user.displayName, state.avatar, placeholder = {
                Box(Modifier.size(it).background(colors.surfaceElevated, CircleShape), contentAlignment = Alignment.Center) {
                    Image(
                        painterResource(Res.drawable.tab_profile), contentDescription = null,
                        modifier = Modifier.size(spacing.space48),
                        colorFilter = ColorFilter.tint(colors.textDisabled),
                    )
                }
            })
            BasicText(
                user.displayName,
                style = AppTheme.typography.headingSmall.copy(color = AppLightColors.textPrimary, textAlign = TextAlign.Center),
            )
        }
    }
    Column(Modifier.fillMaxWidth()) {
        AppActionButton(
            text = stringResource(Res.string.profile_pick_photo),
            onClick = {
                focus.clearFocus(force = true)
                keyboard?.hide()
                showPhotoSources = true
            },
            modifier = Modifier.fillMaxWidth(),
            isEnabled = state.canSubmit,
            isSubmitting = state.operation == ProfileOperation.Avatar && state.dialog == null,
            background = null,
            textColor = if (state.canSubmit) colors.error else colors.textDisabled,
        )
        if (state.hasAvatar) {
            AppActionButton(
                text = stringResource(Res.string.profile_remove_photo),
                onClick = { eventHandler(ProfileViewEvent.OnDeleteAvatarRequested) },
                modifier = Modifier.fillMaxWidth(),
                isEnabled = state.canSubmit,
                isSubmitting = false,
                background = null,
                textColor = if (state.canSubmit) colors.textSecondary else colors.textDisabled,
            )
        }
    }
    state.error?.takeIf { state.failedOperation == ProfileOperation.Avatar && state.dialog == null }
        ?.let { ProfileText(stringResource(it.resource), live = true) }
    ProfileEditorNameField(state, eventHandler)
    FavoriteSportPreview(state) { eventHandler(ProfileViewEvent.OnFavoritesEditorOpened) }
    val notice = when (state.notice) {
        ProfileNotice.NameSaved -> Res.string.profile_name_saved
        ProfileNotice.AvatarSaved -> Res.string.profile_avatar_saved
        ProfileNotice.AvatarRemoved -> Res.string.profile_avatar_removed
        ProfileNotice.DeletionCheckAvailable, null -> null
    }
    if (notice != null) ProfileText(stringResource(notice), live = true)

    if (showPhotoSources) {
        ProfilePhotoSourceSheet(onDismiss = { showPhotoSources = false }) { source ->
            showPhotoSources = false
            eventHandler(ProfileViewEvent.OnPickAvatarRequested(source))
        }
    }
}

@Composable
internal fun ProfileIdentitySaveButton(
    state: ProfileViewState,
    eventHandler: (ProfileViewEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    PrimaryButton(
        stringResource(Res.string.profile_save_changes),
        { eventHandler(ProfileViewEvent.OnSaveName) },
        modifier = modifier.fillMaxWidth(),
        isEnabled = state.canSaveName,
        isSubmitting = state.operation == ProfileOperation.Name,
    )
}

@Composable
private fun FavoriteSportPreview(state: ProfileViewState, onClick: () -> Unit) {
    val colors = AppTheme.colors
    val spacing = AppTheme.dimensions.spacing
    Column(
        Modifier.fillMaxWidth().clickable(enabled = state.canEditFavorites, role = Role.Button, onClick = onClick)
            .padding(vertical = spacing.small),
        verticalArrangement = Arrangement.spacedBy(spacing.small),
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.small),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicText(
                stringResource(Res.string.profile_favorite_sports),
                Modifier.weight(1f),
                AppTheme.typography.body.copy(color = colors.textPrimary, fontWeight = FontWeight.SemiBold),
            )
            ForwardChevron(if (state.canEditFavorites) colors.textSecondary else colors.textDisabled)
        }
        val favorites = state.overview?.favoriteSports.orEmpty()
        if (favorites.isEmpty()) {
            ProfileOverviewText(stringResource(Res.string.profile_favorite_sports_empty))
        } else {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(spacing.small), verticalArrangement = Arrangement.spacedBy(spacing.small)) {
                favorites.forEach { sport ->
                    BasicText(
                        "${sport.label} ✓",
                        Modifier.background(colors.primaryActionBackground, RoundedCornerShape(AppTheme.dimensions.radii.pill))
                            .padding(horizontal = spacing.compact, vertical = spacing.small),
                        AppTheme.typography.bodySmall.copy(color = colors.textOnPrimary),
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfilePhotoSourceSheet(onDismiss: () -> Unit, onSourceSelected: (ProfileImageSource) -> Unit) {
    val dimensions = AppTheme.dimensions
    val closeLabel = stringResource(Res.string.profile_cancel)
    Dialog(onDismiss, fullscreenDialogProperties()) {
        Box(
            Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Box(Modifier.fillMaxSize().clickable(role = Role.Button, onClick = onDismiss)
                .semantics { contentDescription = closeLabel })
            Column(
                Modifier.widthIn(max = 480.dp).fillMaxWidth()
                    .background(
                        AppTheme.colors.surfaceElevated,
                        RoundedCornerShape(topStart = dimensions.radii.dialog, topEnd = dimensions.radii.dialog),
                    )
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
                    .verticalScroll(rememberScrollState()).padding(dimensions.spacing.comfortable),
                verticalArrangement = Arrangement.spacedBy(dimensions.spacing.small),
            ) {
                PrimaryButton(stringResource(Res.string.profile_photo_camera), { onSourceSelected(ProfileImageSource.Camera) }, Modifier.fillMaxWidth())
                SecondaryButton(stringResource(Res.string.profile_photo_gallery), { onSourceSelected(ProfileImageSource.Gallery) }, Modifier.fillMaxWidth())
            }
        }
    }
}
