package com.example.roy.presentation.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.roy.presentation.auth.components.PasswordField
import com.example.roy.presentation.auth.components.PhoneField
import com.example.roy.presentation.components.AppHeaderFormat
import com.example.roy.presentation.components.AppScreenHeader
import com.example.roy.domain.auth.AuthField
import com.example.roy.domain.auth.AuthMode
import com.example.roy.presentation.auth.components.PasswordVisibilityButton
import com.example.roy.presentation.components.PrimaryButton
import com.example.roy.presentation.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.*

@Composable
internal fun AuthView(
    viewState: AuthViewState,
    errors: Map<AuthField, String>,
    formError: String?,
    password: String,
    canGoBack: Boolean = false,
    eventHandler: (AuthViewEvent) -> Unit,
) {
    if (viewState.mode == AuthMode.Register) {
        RegistrationView(viewState, errors, formError, password, eventHandler)
        return
    }
    val colors = AppTheme.colors
    val dimensions = AppTheme.dimensions
    val spacing = dimensions.spacing
    val enabled = !viewState.isSubmitting
    val canSubmit = enabled && viewState.isPhoneValid
    val passwordFocus = remember { FocusRequester() }
    val focus = LocalFocusManager.current
    val submit = {
        if (canSubmit) {
            focus.clearFocus()
            eventHandler(AuthViewEvent.OnSubmit(password))
        }
    }
    BoxWithConstraints(Modifier.fillMaxSize().background(colors.background).safeDrawingPadding().imePadding()) {
        val viewportHeight = maxHeight
        val headerFormat = if (maxWidth < 360.dp) AppHeaderFormat.Sheet else AppHeaderFormat.Screen
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                .heightIn(min = viewportHeight)
                .padding(horizontal = spacing.comfortable)
                .padding(top = spacing.comfortable, bottom = spacing.medium),
        ) {
            AppScreenHeader(
                title = stringResource(if (errors.isNotEmpty()) Res.string.login_errors_title else Res.string.auth_login_title),
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                onBack = if (canGoBack) ({ eventHandler(AuthViewEvent.OnBack) }) else null,
                backLabel = stringResource(Res.string.login_back),
                isBackEnabled = enabled,
                format = headerFormat,
            )
            Spacer(Modifier.height(spacing.compact))
            BasicText(
                stringResource(if (errors.isNotEmpty()) Res.string.login_errors_intro else Res.string.auth_login_intro),
                style = AppTheme.typography.bodySmall.copy(color = colors.textSecondary),
            )
            Spacer(Modifier.height(spacing.compact))
            Column(verticalArrangement = Arrangement.spacedBy(spacing.small)) {
                PhoneField(
                    value = viewState.phone,
                    label = stringResource(Res.string.auth_phone),
                    onValueChange = { eventHandler(AuthViewEvent.OnPhoneChanged(it)) },
                    errorText = errors[AuthField.Phone], isEnabled = enabled,
                    isCompact = true,
                    onImeNext = { passwordFocus.requestFocus() },
                )
                PasswordField(
                    value = password,
                    label = stringResource(Res.string.auth_password),
                    onValueChange = { eventHandler(AuthViewEvent.OnPasswordChanged(it)) },
                    modifier = Modifier.focusRequester(passwordFocus),
                    errorText = errors[AuthField.Password], isEnabled = enabled,
                    placeholder = stringResource(Res.string.login_placeholder), isCompact = true,
                    isVisible = viewState.isPasswordVisible,
                    visibilityButton = if (password.isEmpty()) null else ({
                        PasswordVisibilityButton(
                            isVisible = viewState.isPasswordVisible, isEnabled = enabled,
                            showLabel = stringResource(Res.string.auth_show_password),
                            hideLabel = stringResource(Res.string.auth_hide_password),
                            onToggle = { eventHandler(AuthViewEvent.OnTogglePasswordVisibility) },
                        )
                    }),
                    imeAction = ImeAction.Done,
                    onImeAction = { submit() },
                )
            }
            BasicText(
                stringResource(Res.string.auth_switch_register),
                Modifier.fillMaxWidth().heightIn(min = dimensions.minimumTouchTarget)
                    .clickable(enabled = enabled, role = Role.Button) { eventHandler(AuthViewEvent.OnSwitchMode) }
                    .padding(vertical = spacing.compact),
                style = AppTheme.typography.bodySmall.copy(
                    fontWeight = AppTheme.typography.button.fontWeight,
                    color = if (!enabled) colors.textDisabled else if (colors.background.luminance() > .5f)
                        colors.primaryPressed else colors.primaryHover,
                ),
            )
            if (formError != null) {
                BasicText(formError, Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    style = AppTheme.typography.bodySmall.copy(color = colors.error))
            }
            Spacer(Modifier.height(spacing.large))
            Spacer(Modifier.weight(1f))
            PrimaryButton(
                text = stringResource(Res.string.auth_login_button), onClick = submit,
                modifier = Modifier.fillMaxWidth().heightIn(min = dimensions.buttonMinHeight + spacing.extraSmall),
                isEnabled = canSubmit, isSubmitting = viewState.isSubmitting,
            )
        }
    }
}
