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
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.sp
import com.example.roy.domain.auth.AuthField
import com.example.roy.presentation.auth.components.ConsentCheckbox
import com.example.roy.presentation.auth.components.PolicyLink
import com.example.roy.presentation.auth.components.PasswordVisibilityButton
import com.example.roy.presentation.components.RoyActionButton
import com.example.roy.presentation.components.fields.RoyTextField
import com.example.roy.presentation.theme.RoyTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.*

/** Registration has its own layout so login keeps its existing native phone and password controls. */
@Composable
internal fun RegistrationView(
    viewState: AuthViewState,
    errors: Map<AuthField, String>,
    formError: String?,
    password: String,
    eventHandler: (AuthViewEvent) -> Unit,
) {
    val colors = RoyTheme.colors
    val dimensions = RoyTheme.dimensions
    val spacing = dimensions.spacing
    val fieldTextStyle = RoyTheme.typography.bodySmall.copy(fontSize = 15.sp)
    val fieldLabelStyle = RoyTheme.typography.caption.copy(fontWeight = FontWeight.Bold)
    val enabled = !viewState.isSubmitting
    val ready = enabled && viewState.policy != null && !viewState.isPolicyLoading &&
        viewState.acceptedPrivacyPolicyVersion == viewState.policy.version
    val focus = LocalFocusManager.current
    val phoneFocus = remember { FocusRequester() }
    val passwordFocus = remember { FocusRequester() }
    val hasErrors = errors.isNotEmpty()
    val isFilled = viewState.displayName.isNotBlank() && viewState.phone.isNotBlank() && password.isNotBlank() &&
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
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                .heightIn(min = viewportHeight)
                .padding(horizontal = spacing.comfortable)
                .padding(top = spacing.comfortable, bottom = spacing.medium),
        ) {
            Box(
                Modifier.size(dimensions.minimumTouchTarget)
                    .clickable(enabled = enabled, role = Role.Button) { eventHandler(AuthViewEvent.OnSwitchMode) },
                contentAlignment = Alignment.Center,
            ) {
                Image(painterResource(Res.drawable.auth_back), stringResource(Res.string.auth_return_login),
                    Modifier.size(dimensions.iconSize), colorFilter = ColorFilter.tint(colors.textPrimary))
            }
            BasicText(
                stringResource(when {
                    hasErrors -> Res.string.registration_errors_title
                    isFilled -> Res.string.registration_check_title
                    else -> Res.string.auth_create_title
                }),
                Modifier.semantics { heading(); liveRegion = LiveRegionMode.Polite },
                style = RoyTheme.typography.headingLarge.copy(
                    color = colors.textPrimary, lineHeight = 37.sp, fontWeight = FontWeight.Bold,
                ),
            )
            Spacer(Modifier.height(spacing.compact))
            BasicText(
                if (isFilled && !hasErrors) {
                    stringResource(Res.string.registration_check_intro, viewState.displayName.trim())
                } else stringResource(when {
                    errors.containsKey(AuthField.AgeYears) -> Res.string.registration_minimum_age
                    hasErrors -> Res.string.registration_errors_intro
                    else -> Res.string.auth_create_intro
                }),
                style = fieldTextStyle.copy(color = colors.textSecondary),
            )
            Spacer(Modifier.height(spacing.compact))
            Column(verticalArrangement = Arrangement.spacedBy(spacing.small)) {
                RoyTextField(
                    value = viewState.displayName,
                    label = stringResource(Res.string.auth_name),
                    onValueChange = { eventHandler(AuthViewEvent.OnDisplayNameChanged(it)) },
                    errorText = errors[AuthField.DisplayName], isEnabled = enabled,
                    placeholder = stringResource(Res.string.registration_placeholder), isCompact = true,
                    valueTextStyle = fieldTextStyle,
                    labelTextStyle = fieldLabelStyle,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    onImeAction = { phoneFocus.requestFocus() },
                )
                RoyTextField(
                    value = viewState.phone,
                    label = stringResource(Res.string.auth_phone),
                    onValueChange = { eventHandler(AuthViewEvent.OnPhoneChanged(it)) },
                    modifier = Modifier.focusRequester(phoneFocus),
                    errorText = errors[AuthField.Phone], isEnabled = enabled,
                    placeholder = stringResource(Res.string.registration_placeholder), isCompact = true,
                    valueTextStyle = fieldTextStyle,
                    labelTextStyle = fieldLabelStyle,
                    visualTransformation = RegistrationPhoneTransformation,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next),
                    onImeAction = { passwordFocus.requestFocus() },
                )
                RoyTextField(
                    value = password,
                    label = stringResource(Res.string.auth_password),
                    onValueChange = { eventHandler(AuthViewEvent.OnPasswordChanged(it)) },
                    modifier = Modifier.focusRequester(passwordFocus),
                    errorText = errors[AuthField.Password], isEnabled = enabled,
                    placeholder = stringResource(Res.string.registration_placeholder), isCompact = true,
                    valueTextStyle = fieldTextStyle.copy(
                        letterSpacing = if (password.isNotEmpty() && !viewState.isPasswordVisible) 12.sp else 0.sp,
                    ),
                    labelTextStyle = fieldLabelStyle,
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
                        autoCorrectEnabled = false, imeAction = ImeAction.Next),
                    onImeAction = { openDate() },
                )
                val birthDateLabel = stringResource(Res.string.registration_birth_date)
                Box {
                    RoyTextField(
                        value = viewState.birthDate?.formatted.orEmpty(), label = birthDateLabel,
                        onValueChange = {}, errorText = errors[AuthField.AgeYears],
                        isEnabled = enabled, isReadOnly = true, isCompact = true,
                        valueTextStyle = fieldTextStyle,
                        labelTextStyle = fieldLabelStyle,
                        placeholder = stringResource(Res.string.registration_date_placeholder),
                        modifier = Modifier.clearAndSetSemantics {},
                    )
                    Box(Modifier.matchParentSize().clickable(enabled = enabled, role = Role.Button, onClick = openDate)
                        .semantics {
                            contentDescription = birthDateLabel
                            stateDescription = viewState.birthDate?.formatted.orEmpty()
                            errors[AuthField.AgeYears]?.let { error(it) }
                        })
                }
            }
            if (formError != null) {
                Spacer(Modifier.height(spacing.compact))
                BasicText(formError, Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    style = RoyTheme.typography.bodySmall.copy(color = colors.error))
            }
            Spacer(Modifier.height(spacing.large))
            Spacer(Modifier.weight(1f))
            RegistrationConsent(viewState, enabled, eventHandler)
            errors[AuthField.Consent]?.let {
                BasicText(it, style = RoyTheme.typography.caption.copy(color = colors.error))
            }
            RoyActionButton(
                text = stringResource(Res.string.auth_create_title_button), onClick = submit,
                modifier = Modifier.fillMaxWidth(), isEnabled = ready, isSubmitting = viewState.isSubmitting,
                background = SolidColor(colors.primaryPressed.copy(alpha = if (ready || viewState.isSubmitting) 1f else .4f)),
                textColor = colors.textOnPrimary,
            )
        }
    }

}

@Composable
private fun RegistrationConsent(state: AuthViewState, enabled: Boolean, eventHandler: (AuthViewEvent) -> Unit) {
    val colors = RoyTheme.colors
    val available = state.policy != null && !state.isPolicyLoading
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(RoyTheme.dimensions.spacing.small),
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
            BasicText(text, Modifier.weight(1f).heightIn(min = RoyTheme.dimensions.minimumTouchTarget)
                .wrapContentHeight(Alignment.CenterVertically),
                style = RoyTheme.typography.caption.copy(
                    color = colors.textPrimary, fontSize = 13.sp, lineHeight = 17.sp, fontWeight = FontWeight.Normal,
                ))
        } else {
            PolicyLink(state.policy?.url, state.isPolicyLoading, enabled,
                stringResource(Res.string.registration_policy), stringResource(Res.string.auth_policy_loading),
                stringResource(Res.string.auth_policy_retry),
                { eventHandler(AuthViewEvent.OnOpenPolicy) }, { eventHandler(AuthViewEvent.OnRetryPolicy) },
                Modifier.weight(1f))
        }
    }
}
