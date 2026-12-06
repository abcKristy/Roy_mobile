package com.example.roy.presentation.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.roy.domain.profile.ProfileProblem
import com.example.roy.presentation.components.DestructiveButton
import com.example.roy.presentation.components.PrimaryButton
import com.example.roy.presentation.components.SecondaryButton
import com.example.roy.domain.auth.AuthInputLimits
import com.example.roy.presentation.components.fields.AppTextField
import com.example.roy.presentation.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.auth_logout
import roy.shared.generated.resources.profile_cancel
import roy.shared.generated.resources.profile_check_deletion
import roy.shared.generated.resources.profile_current_password
import roy.shared.generated.resources.profile_delete_account
import roy.shared.generated.resources.profile_delete_body
import roy.shared.generated.resources.profile_delete_title
import roy.shared.generated.resources.profile_deletion_currently_available
import roy.shared.generated.resources.profile_deletion_uncertain
import roy.shared.generated.resources.profile_logout_body
import roy.shared.generated.resources.profile_logout_offline_body
import roy.shared.generated.resources.profile_logout_title
import roy.shared.generated.resources.profile_offline
import roy.shared.generated.resources.profile_session_stay

@Composable
internal fun ProfileLogoutConfirmationDialog(
    viewState: ProfileViewState,
    eventHandler: (ProfileViewEvent) -> Unit,
) {
    val busy = viewState.operation != null
    ProfileSessionConfirmationDialog(
        title = stringResource(Res.string.profile_logout_title),
        body = stringResource(if (viewState.isOnline) Res.string.profile_logout_body else Res.string.profile_logout_offline_body),
        isBusy = busy,
        onDismiss = { eventHandler(ProfileViewEvent.OnDialogDismissed) },
    ) {
        ProfileSessionOperationError(viewState)
        Column(verticalArrangement = Arrangement.spacedBy(AppTheme.dimensions.spacing.small)) {
            DestructiveButton(
                label = stringResource(Res.string.auth_logout),
                onClick = { eventHandler(ProfileViewEvent.OnDialogConfirmed) },
                modifier = Modifier.fillMaxWidth(),
                isEnabled = !busy,
                isSubmitting = busy,
            )
            SecondaryButton(
                text = stringResource(Res.string.profile_session_stay),
                onClick = { eventHandler(ProfileViewEvent.OnDialogDismissed) },
                modifier = Modifier.fillMaxWidth(),
                isEnabled = !busy,
            )
        }
    }
}

@Composable
internal fun ProfileDeletionConfirmationDialog(
    viewState: ProfileViewState,
    eventHandler: (ProfileViewEvent) -> Unit,
) {
    val busy = viewState.operation != null
    ProfileSessionConfirmationDialog(
        title = stringResource(Res.string.profile_delete_title),
        body = stringResource(Res.string.profile_delete_body),
        isBusy = busy,
        onDismiss = { eventHandler(ProfileViewEvent.OnDialogDismissed) },
    ) {
        if (viewState.isDeletionUncertain) {
            ProfileSessionMessage(
                text = stringResource(if (viewState.notice == ProfileNotice.DeletionCheckAvailable) {
                    Res.string.profile_deletion_currently_available
                } else {
                    Res.string.profile_deletion_uncertain
                }),
                isLive = true,
            )
        } else {
            val passwordError = viewState.error?.takeIf {
                viewState.failedOperation == ProfileOperation.Deletion && it == ProfileProblem.InvalidCurrentPassword
            }
            AppTextField(
                value = viewState.deletionPassword,
                maxLength = AuthInputLimits.Password,
                label = stringResource(Res.string.profile_current_password),
                onValueChange = { eventHandler(ProfileViewEvent.OnDeletionPasswordChanged(it)) },
                modifier = Modifier.fillMaxWidth(),
                errorText = passwordError?.let { stringResource(it.resource) },
                isEnabled = !busy,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                visualTransformation = PasswordVisualTransformation(),
            )
        }
        if (!viewState.isOnline) ProfileSessionMessage(stringResource(Res.string.profile_offline), isLive = true)
        ProfileSessionOperationError(viewState)
        Column(verticalArrangement = Arrangement.spacedBy(AppTheme.dimensions.spacing.small)) {
            if (viewState.isDeletionUncertain) {
                PrimaryButton(
                    text = stringResource(Res.string.profile_check_deletion),
                    onClick = { eventHandler(ProfileViewEvent.OnCheckDeletion) },
                    modifier = Modifier.fillMaxWidth(),
                    isEnabled = viewState.isOnline && !busy,
                    isSubmitting = busy,
                )
            } else {
                DestructiveButton(
                    label = stringResource(Res.string.profile_delete_account),
                    onClick = { eventHandler(ProfileViewEvent.OnDialogConfirmed) },
                    modifier = Modifier.fillMaxWidth(),
                    isEnabled = !busy && viewState.canSubmit && viewState.canDelete,
                    isSubmitting = busy,
                )
            }
            SecondaryButton(
                text = stringResource(Res.string.profile_cancel),
                onClick = { eventHandler(ProfileViewEvent.OnDialogDismissed) },
                modifier = Modifier.fillMaxWidth(),
                isEnabled = !busy,
            )
        }
    }
}

@Composable
private fun ProfileSessionConfirmationDialog(
    title: String,
    body: String,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit,
) {
    val dimensions = AppTheme.dimensions
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(dismissOnBackPress = !isBusy, dismissOnClickOutside = false),
    ) {
        Column(
            modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth().imePadding()
                .background(AppTheme.colors.background, RoundedCornerShape(dimensions.radii.dialog))
                .verticalScroll(rememberScrollState()).padding(dimensions.spacing.large),
            verticalArrangement = Arrangement.spacedBy(dimensions.spacing.large),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(dimensions.spacing.medium)) {
                BasicText(
                    text = title,
                    modifier = Modifier.semantics { heading() },
                    style = AppTheme.typography.headingMedium.copy(color = AppTheme.colors.textPrimary),
                )
                ProfileSessionMessage(body)
            }
            content()
        }
    }
}

@Composable
private fun ProfileSessionOperationError(viewState: ProfileViewState) {
    viewState.error?.takeUnless {
        it == ProfileProblem.InvalidCurrentPassword || it == ProfileProblem.DeletionUncertain
    }?.let { ProfileSessionMessage(stringResource(it.resource), isLive = true) }
}

@Composable
private fun ProfileSessionMessage(text: String, isLive: Boolean = false) {
    BasicText(
        text = text,
        modifier = if (isLive) Modifier.semantics { liveRegion = LiveRegionMode.Polite } else Modifier,
        style = AppTheme.typography.bodySmall.copy(color = AppTheme.colors.textSecondary),
    )
}
