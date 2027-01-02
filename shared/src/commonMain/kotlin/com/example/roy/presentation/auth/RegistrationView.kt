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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.roy.domain.auth.AuthInputLimits
import com.example.roy.presentation.auth.components.BirthDateVisualTransformation
import com.example.roy.presentation.auth.components.PasswordField
import com.example.roy.presentation.auth.components.PhoneField
import com.example.roy.presentation.components.AppHeaderFormat
import com.example.roy.presentation.components.AppScreenHeader
import com.example.roy.domain.auth.AuthField
import com.example.roy.domain.auth.MobilePhoneNumber
import com.example.roy.presentation.auth.components.ConsentCheckbox
import com.example.roy.presentation.auth.components.PolicyLink
import com.example.roy.presentation.auth.components.PasswordVisibilityButton
import com.example.roy.presentation.components.PrimaryButton
import com.example.roy.presentation.components.fields.AppTextField
import com.example.roy.presentation.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.*

/** Registration composes the shared authentication fields in its own form layout. */
@Composable
internal fun RegistrationView(
    viewState: AuthViewState,
    errors: Map<AuthField, String>,
    formError: String?,
    password: String,
    eventHandler: (AuthViewEvent) -> Unit,
) {
    val colors = AppTheme.colors
    val dimensions = AppTheme.dimensions
    val spacing = dimensions.spacing
    val fieldTextStyle = AppTheme.typography.bodySmall.copy(fontSize = 15.sp)
    val fieldLabelStyle = AppTheme.typography.caption.copy(fontWeight = FontWeight.Bold)
    val enabled = !viewState.isSubmitting
    val ready = enabled && viewState.isPhoneValid && viewState.policy != null && !viewState.isPolicyLoading &&
        viewState.acceptedPrivacyPolicyVersion == viewState.policy.version
    val focus = LocalFocusManager.current
    val phoneFocus = remember { FocusRequester() }
    val passwordFocus = remember { FocusRequester() }
    val birthDateFocus = remember { FocusRequester() }
    val hasErrors = errors.isNotEmpty()
    val isFilled = viewState.displayName.isNotBlank() && viewState.phone.length > MobilePhoneNumber.Prefix.length && password.isNotBlank() &&
        viewState.birthDate != null
    val openDate = {
        focus.clearFocus()
        eventHandler(AuthViewEvent.OnBirthDatePickerOpened)
    }
    val submit = {
        if (ready) {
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
                title = stringResource(when {
                    hasErrors -> Res.string.registration_errors_title
                    isFilled -> Res.string.registration_check_title
                    else -> Res.string.auth_create_title
                }),
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                onBack = { eventHandler(AuthViewEvent.OnSwitchMode) },
                backLabel = stringResource(Res.string.auth_return_login),
                isBackEnabled = enabled,
                format = headerFormat,
                titleFontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(spacing.compact))
            BasicText(
                if (isFilled && !hasErrors) {
                    stringResource(Res.string.registration_check_intro, viewState.displayName.trim())
                } else stringResource(when {
                    hasErrors -> Res.string.registration_errors_intro
                    else -> Res.string.auth_create_intro
                }),
                style = fieldTextStyle.copy(color = colors.textSecondary),
            )
            Spacer(Modifier.height(spacing.compact))
            Column(verticalArrangement = Arrangement.spacedBy(spacing.small)) {
                AppTextField(
                    value = viewState.displayName,
                    maxLength = AuthInputLimits.DisplayName,
                    label = stringResource(Res.string.auth_name),
                    onValueChange = { eventHandler(AuthViewEvent.OnDisplayNameChanged(it)) },
                    errorText = errors[AuthField.DisplayName], isEnabled = enabled,
                    placeholder = stringResource(Res.string.registration_placeholder), isCompact = true,
                    valueTextStyle = fieldTextStyle,
                    labelTextStyle = fieldLabelStyle,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    onImeAction = { phoneFocus.requestFocus() },
                )
                PhoneField(
                    value = viewState.phone,
                    label = stringResource(Res.string.auth_phone),
                    onValueChange = { eventHandler(AuthViewEvent.OnPhoneChanged(it)) },
                    modifier = Modifier.focusRequester(phoneFocus),
                    errorText = errors[AuthField.Phone], isEnabled = enabled,
                    isCompact = true,
                    valueTextStyle = fieldTextStyle,
                    labelTextStyle = fieldLabelStyle,
                    onImeNext = { passwordFocus.requestFocus() },
                )
                PasswordField(
                    value = password,
                    label = stringResource(Res.string.auth_password),
                    onValueChange = { eventHandler(AuthViewEvent.OnPasswordChanged(it)) },
                    modifier = Modifier.focusRequester(passwordFocus),
                    errorText = errors[AuthField.Password], isEnabled = enabled,
                    placeholder = stringResource(Res.string.registration_placeholder), isCompact = true,
                    valueTextStyle = fieldTextStyle,
                    labelTextStyle = fieldLabelStyle,
                    isVisible = viewState.isPasswordVisible,
                    visibilityButton = if (password.isEmpty()) null else ({
                        PasswordVisibilityButton(
                            isVisible = viewState.isPasswordVisible, isEnabled = enabled,
                            showLabel = stringResource(Res.string.auth_show_password),
                            hideLabel = stringResource(Res.string.auth_hide_password),
                            onToggle = { eventHandler(AuthViewEvent.OnTogglePasswordVisibility) },
                        )
                    }),
                    imeAction = ImeAction.Next,
                    onImeAction = { birthDateFocus.requestFocus() },
                )
                val birthDateLabel = stringResource(Res.string.registration_birth_date)
                val calendarLabel = stringResource(Res.string.registration_open_birth_date_calendar)
                AppTextField(
                    value = viewState.birthDateInput,
                    label = birthDateLabel,
                    onValueChange = { eventHandler(AuthViewEvent.OnBirthDateInputChanged(it)) },
                    modifier = Modifier.focusRequester(birthDateFocus),
                    errorText = errors[AuthField.AgeYears],
                    isEnabled = enabled,
                    isCompact = true,
                    valueTextStyle = fieldTextStyle,
                    labelTextStyle = fieldLabelStyle,
                    placeholder = stringResource(Res.string.registration_date_placeholder),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                    visualTransformation = BirthDateVisualTransformation,
                    onImeAction = { focus.clearFocus() },
                    trailingContent = {
                        Box(
                            modifier = Modifier.size(dimensions.minimumTouchTarget)
                                .clickable(enabled = enabled, role = Role.Button, onClick = openDate)
                                .semantics { contentDescription = calendarLabel },
                            contentAlignment = Alignment.Center,
                        ) {
                            Image(
                                painter = painterResource(Res.drawable.onboarding_ticket_calendar),
                                contentDescription = null,
                                colorFilter = ColorFilter.tint(if (enabled) colors.textSecondary else colors.textDisabled),
                                modifier = Modifier.size(dimensions.iconSize),
                            )
                        }
                    },
                )
            }
            if (formError != null) {
                Spacer(Modifier.height(spacing.compact))
                BasicText(formError, Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    style = AppTheme.typography.bodySmall.copy(color = colors.error))
            }
            Spacer(Modifier.height(spacing.large))
            Spacer(Modifier.weight(1f))
            RegistrationConsent(viewState, enabled, eventHandler)
            errors[AuthField.Consent]?.let {
                BasicText(it, style = AppTheme.typography.caption.copy(color = colors.error))
            }
            PrimaryButton(
                text = stringResource(Res.string.auth_create_title_button), onClick = submit,
                modifier = Modifier.fillMaxWidth(), isEnabled = ready, isSubmitting = viewState.isSubmitting,
            )
        }
    }

}

@Composable
private fun RegistrationConsent(state: AuthViewState, enabled: Boolean, eventHandler: (AuthViewEvent) -> Unit) {
    val colors = AppTheme.colors
    val available = state.policy != null && !state.isPolicyLoading
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppTheme.dimensions.spacing.small),
        verticalAlignment = Alignment.CenterVertically) {
        ConsentCheckbox(
            isChecked = state.acceptedPrivacyPolicyVersion != null,
            isEnabled = enabled && !state.isPolicyLoading,
            policyVersion = state.policy?.version,
            label = stringResource(Res.string.auth_consent),
            onCheckedChange = { eventHandler(AuthViewEvent.OnConsentChanged(it)) },
        )
        if (available) {
            val intro = stringResource(Res.string.registration_consent_intro)
            val policy = stringResource(Res.string.registration_policy)
            val text = buildAnnotatedString {
                append(intro)
                pushLink(LinkAnnotation.Clickable("policy", TextLinkStyles(SpanStyle(
                    color = if (colors.background.luminance() > .5f) colors.primaryPressed else colors.primaryHover, textDecoration = TextDecoration.Underline,
                ))) { if (enabled) eventHandler(AuthViewEvent.OnOpenPolicy) })
                append(policy)
                pop()
            }
            BasicText(text, Modifier.weight(1f).heightIn(min = AppTheme.dimensions.minimumTouchTarget)
                .wrapContentHeight(Alignment.CenterVertically),
                style = AppTheme.typography.caption.copy(
                    color = colors.textPrimary, fontSize = 13.sp, lineHeight = 17.sp, fontWeight = FontWeight.Normal,
                ))
        } else {
            PolicyLink(state.policy?.url, state.isPolicyLoading, enabled,
                stringResource(Res.string.registration_policy),
                stringResource(Res.string.auth_policy_retry),
                { eventHandler(AuthViewEvent.OnOpenPolicy) }, { eventHandler(AuthViewEvent.OnRetryPolicy) },
                Modifier.weight(1f))
        }
    }
}
