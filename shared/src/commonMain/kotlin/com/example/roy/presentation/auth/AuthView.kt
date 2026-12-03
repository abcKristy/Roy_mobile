package com.example.roy.presentation.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.example.roy.domain.auth.AuthField
import com.example.roy.domain.auth.AuthMode
import com.example.roy.presentation.auth.components.PasswordVisibilityButton
import com.example.roy.presentation.components.RoyActionButton
import com.example.roy.presentation.components.fields.RoyTextField
import com.example.roy.presentation.theme.RoyTheme
import org.jetbrains.compose.resources.painterResource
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
    val colors = RoyTheme.colors
    val dimensions = RoyTheme.dimensions
    val spacing = dimensions.spacing
    val enabled = !viewState.isSubmitting
    val passwordFocus = remember { FocusRequester() }
    val focus = LocalFocusManager.current
    val submit = {
        if (enabled) {
            focus.clearFocus()
            eventHandler(AuthViewEvent.OnSubmit(password))
        }
    }
    BoxWithConstraints(Modifier.fillMaxSize().background(colors.background).safeDrawingPadding().imePadding()) {
        val viewportHeight = maxHeight
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                .heightIn(min = viewportHeight)
                .padding(horizontal = spacing.comfortable)
                .padding(top = spacing.comfortable, bottom = spacing.medium),
        ) {
            if (canGoBack) {
                Box(
                    Modifier.size(dimensions.minimumTouchTarget)
                        .clickable(enabled = enabled, role = Role.Button) { eventHandler(AuthViewEvent.OnBack) },
                    contentAlignment = Alignment.Center,
                ) {
                    Image(painterResource(Res.drawable.auth_back), stringResource(Res.string.login_back),
                        Modifier.size(dimensions.iconSize), colorFilter = ColorFilter.tint(colors.textPrimary))
                }
            } else {
                Spacer(Modifier.height(dimensions.minimumTouchTarget))
            }
            BasicText(
                stringResource(if (errors.isNotEmpty()) Res.string.login_errors_title else Res.string.auth_login_title),
                Modifier.semantics { heading(); liveRegion = LiveRegionMode.Polite },
                style = RoyTheme.typography.headingLarge.copy(color = colors.textPrimary),
            )
            Spacer(Modifier.height(spacing.compact))
            BasicText(
                stringResource(if (errors.isNotEmpty()) Res.string.login_errors_intro else Res.string.auth_login_intro),
                style = RoyTheme.typography.bodySmall.copy(color = colors.textSecondary),
            )
            Spacer(Modifier.height(spacing.compact))
            Column(verticalArrangement = Arrangement.spacedBy(spacing.small)) {
                RoyTextField(
                    value = viewState.phone,
                    label = stringResource(Res.string.auth_phone),
                    onValueChange = { eventHandler(AuthViewEvent.OnPhoneChanged(it)) },
                    errorText = errors[AuthField.Phone], isEnabled = enabled,
                    placeholder = stringResource(Res.string.login_placeholder), isCompact = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next),
                    onImeAction = { passwordFocus.requestFocus() },
                )
                RoyTextField(
                    value = password,
                    label = stringResource(Res.string.auth_password),
                    onValueChange = { eventHandler(AuthViewEvent.OnPasswordChanged(it)) },
                    modifier = Modifier.focusRequester(passwordFocus),
                    errorText = errors[AuthField.Password], isEnabled = enabled,
                    placeholder = stringResource(Res.string.login_placeholder), isCompact = true,
                    visualTransformation = if (viewState.isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingContent = if (password.isEmpty()) null else ({
                        PasswordVisibilityButton(
                            isVisible = viewState.isPasswordVisible, isEnabled = enabled,
                            showLabel = stringResource(Res.string.auth_show_password),
                            hideLabel = stringResource(Res.string.auth_hide_password),
                            onToggle = { eventHandler(AuthViewEvent.OnTogglePasswordVisibility) },
                        )
                    }),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password,
                        autoCorrectEnabled = false, imeAction = ImeAction.Done),
                    onImeAction = { submit() },
                )
            }
            BasicText(
                stringResource(Res.string.auth_switch_register),
                Modifier.fillMaxWidth().heightIn(min = dimensions.minimumTouchTarget)
                    .clickable(enabled = enabled, role = Role.Button) { eventHandler(AuthViewEvent.OnSwitchMode) }
                    .padding(vertical = spacing.compact),
                style = RoyTheme.typography.bodySmall.copy(
                    fontWeight = RoyTheme.typography.button.fontWeight,
                    color = if (!enabled) colors.textDisabled else if (colors.background.luminance() > .5f)
                        colors.primaryPressed else colors.primaryHover,
                ),
            )
            if (formError != null) {
                BasicText(formError, Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    style = RoyTheme.typography.bodySmall.copy(color = colors.error))
            }
            Spacer(Modifier.height(spacing.large))
            Spacer(Modifier.weight(1f))
            RoyActionButton(
                text = stringResource(Res.string.auth_login_button), onClick = submit,
                modifier = Modifier.fillMaxWidth().heightIn(min = dimensions.buttonMinHeight + spacing.extraSmall),
                isEnabled = enabled, isSubmitting = viewState.isSubmitting,
                background = SolidColor(colors.primaryPressed), textColor = colors.textOnPrimary,
            )
        }
    }
}
