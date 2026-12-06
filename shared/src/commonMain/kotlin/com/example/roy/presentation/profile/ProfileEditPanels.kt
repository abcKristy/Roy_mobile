package com.example.roy.presentation.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.roy.domain.profile.ProfileProblem
import com.example.roy.presentation.components.DestructiveButton
import com.example.roy.presentation.components.SecondaryButton
import com.example.roy.domain.auth.AuthInputLimits
import com.example.roy.presentation.components.fields.AppTextField
import com.example.roy.presentation.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.profile_cancel
import roy.shared.generated.resources.profile_current_password
import roy.shared.generated.resources.profile_editor_phone_label
import roy.shared.generated.resources.profile_editor_phone_read_only
import roy.shared.generated.resources.profile_invalid_name
import roy.shared.generated.resources.profile_name
import roy.shared.generated.resources.profile_new_password
import roy.shared.generated.resources.profile_offline
import roy.shared.generated.resources.profile_remove_photo
import roy.shared.generated.resources.profile_remove_photo_body

// P04/P09 are adapted to the existing centered dialogs. This frame is scoped to
// the two editors and avatar confirmation; logout and account deletion keep their frame.
@Composable
internal fun ProfileEditPanelFrame(
    isBusy: Boolean,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val dimensions = AppTheme.dimensions
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = !isBusy,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
        ),
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().safeDrawingPadding().imePadding()
                .padding(dimensions.spacing.comfortable),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth()
                    .background(AppTheme.colors.background, RoundedCornerShape(dimensions.radii.dialog))
                    .verticalScroll(rememberScrollState()).padding(dimensions.spacing.comfortable),
                verticalArrangement = Arrangement.spacedBy(dimensions.spacing.compact),
                content = content,
            )
        }
    }
}

@Composable
internal fun ProfileEditPanelHeading(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(AppTheme.dimensions.spacing.small)) {
        BasicText(
            text = title,
            modifier = Modifier.semantics { heading() },
            style = AppTheme.typography.headingMedium.copy(color = AppTheme.colors.textPrimary),
        )
        BasicText(
            text = subtitle,
            style = AppTheme.typography.bodySmall.copy(color = AppTheme.colors.textSecondary),
        )
    }
}

@Composable
internal fun ProfileEditorIdentitySummary(viewState: ProfileViewState) {
    val user = viewState.user ?: return
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = AppTheme.dimensions.spacing.compact),
        horizontalArrangement = Arrangement.spacedBy(AppTheme.dimensions.spacing.medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ProfileAvatarImage(user.displayName, viewState.avatar)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AppTheme.dimensions.spacing.extraSmall)) {
            BasicText(
                text = user.displayName,
                style = AppTheme.typography.headingSmall.copy(color = AppTheme.colors.textPrimary),
            )
        }
    }
}

@Composable
internal fun ProfileEditorNameField(viewState: ProfileViewState, eventHandler: (ProfileViewEvent) -> Unit) {
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    AppTextField(
        value = viewState.nameDraft,
        maxLength = AuthInputLimits.DisplayName,
        label = stringResource(Res.string.profile_name),
        onValueChange = { eventHandler(ProfileViewEvent.OnNameChanged(it)) },
        modifier = Modifier.fillMaxWidth(),
        errorText = viewState.editorError(ProfileOperation.Name) ?: if (viewState.isNameInvalid) {
            stringResource(Res.string.profile_invalid_name)
        } else null,
        isEnabled = viewState.canSubmit,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
        onImeAction = {
            focus.clearFocus(force = true)
            keyboard?.hide()
        },
    )
}

@Composable
internal fun ProfileEditorPhoneField(viewState: ProfileViewState) {
    val user = viewState.user ?: return
    AppTextField(
        value = user.phone,
        label = stringResource(Res.string.profile_editor_phone_label),
        onValueChange = {},
        modifier = Modifier.fillMaxWidth(),
        isEnabled = false,
        isReadOnly = true,
    )
    BasicText(
        text = stringResource(Res.string.profile_editor_phone_read_only),
        style = AppTheme.typography.caption.copy(color = AppTheme.colors.textSecondary),
    )
}

@Composable
internal fun ProfileEditorPasswordFields(viewState: ProfileViewState, eventHandler: (ProfileViewEvent) -> Unit) {
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val newPasswordFocus = remember { FocusRequester() }
    val finishInput: () -> Unit = {
        focus.clearFocus(force = true)
        keyboard?.hide()
    }
    AppTextField(
        value = viewState.currentPassword,
        maxLength = AuthInputLimits.Password,
        label = stringResource(Res.string.profile_current_password),
        onValueChange = { eventHandler(ProfileViewEvent.OnCurrentPasswordChanged(it)) },
        modifier = Modifier.fillMaxWidth(),
        errorText = viewState.editorError(ProfileOperation.Password, ProfileProblem.InvalidCurrentPassword),
        isEnabled = viewState.canSubmit,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
        visualTransformation = PasswordVisualTransformation(),
        onImeAction = { action ->
            when (action) {
                ImeAction.Next -> newPasswordFocus.requestFocus()
                ImeAction.Done -> finishInput()
                else -> Unit
            }
        },
    )
    AppTextField(
        value = viewState.newPassword,
        maxLength = AuthInputLimits.Password,
        label = stringResource(Res.string.profile_new_password),
        onValueChange = { eventHandler(ProfileViewEvent.OnNewPasswordChanged(it)) },
        modifier = Modifier.fillMaxWidth().focusRequester(newPasswordFocus),
        errorText = viewState.editorError(ProfileOperation.Password, ProfileProblem.InvalidNewPassword),
        isEnabled = viewState.canSubmit,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
        visualTransformation = PasswordVisualTransformation(),
        onImeAction = { finishInput() },
    )
}

// No direct Figma frame exists for this confirmation. Preserve the existing
// destructive confirm/cancel contract, using only the scoped editor surface.
@Composable
internal fun ProfileAvatarRemovalPanel(viewState: ProfileViewState, eventHandler: (ProfileViewEvent) -> Unit) {
    val busy = viewState.operation != null
    val dismiss = { eventHandler(ProfileViewEvent.OnDialogDismissed) }
    ProfileEditPanelFrame(isBusy = busy, onDismiss = dismiss) {
        ProfileEditPanelHeading(
            title = stringResource(Res.string.profile_remove_photo),
            subtitle = stringResource(Res.string.profile_remove_photo_body),
        )
        if (!viewState.isOnline) ProfileEditorStatus(stringResource(Res.string.profile_offline))
        DestructiveButton(
            label = stringResource(Res.string.profile_remove_photo),
            onClick = { eventHandler(ProfileViewEvent.OnDialogConfirmed) },
            modifier = Modifier.fillMaxWidth(),
            isEnabled = !busy && viewState.canSubmit,
            isSubmitting = busy,
        )
        viewState.error?.takeUnless {
            it == ProfileProblem.InvalidCurrentPassword || it == ProfileProblem.DeletionUncertain
        }?.let { ProfileEditorStatus(stringResource(it.resource)) }
        SecondaryButton(
            text = stringResource(Res.string.profile_cancel),
            onClick = dismiss,
            modifier = Modifier.fillMaxWidth(),
            isEnabled = !busy,
        )
    }
}

@Composable
private fun ProfileEditorStatus(text: String) {
    BasicText(
        text = text,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        style = AppTheme.typography.bodySmall.copy(color = AppTheme.colors.textSecondary),
    )
}

@Composable
private fun ProfileViewState.editorError(operation: ProfileOperation, expected: ProfileProblem? = null): String? =
    error?.takeIf { failedOperation == operation && (expected == null || expected == it) }?.let { stringResource(it.resource) }
