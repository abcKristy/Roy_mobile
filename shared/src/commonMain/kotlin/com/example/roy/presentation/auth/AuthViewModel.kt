package com.example.roy.presentation.auth

import androidx.lifecycle.viewModelScope
import com.example.roy.domain.auth.AuthInputLimits
import com.example.roy.domain.auth.fitsCodePointLimit
import com.example.roy.domain.auth.AuthErrorCode
import com.example.roy.domain.auth.AuthField
import com.example.roy.domain.auth.AuthFieldError
import com.example.roy.domain.auth.AuthFormInput
import com.example.roy.domain.auth.AuthMode
import com.example.roy.domain.auth.AuthResult
import com.example.roy.domain.auth.AuthValidationResult
import com.example.roy.domain.auth.MobilePhoneNumber
import com.example.roy.domain.auth.SessionCoordinator
import com.example.roy.domain.auth.ValidateAuthInput
import com.example.roy.presentation.core.BaseViewModel
import kotlinx.coroutines.launch

internal class AuthViewModel(
    mode: AuthMode,
    private val session: SessionCoordinator,
    private val validate: ValidateAuthInput,
) : BaseViewModel<AuthViewState, AuthViewEvent, AuthViewAction>(AuthViewState(mode)) {
    init {
        if (mode == AuthMode.Register) loadPolicy()
    }

    override fun handleEvent(event: AuthViewEvent) {
        if (viewState.value.isSubmitting) return
        when (event) {
            AuthViewEvent.OnBirthDatePickerOpened -> onBirthDatePickerOpened()
            AuthViewEvent.OnBirthDatePickerDismissed -> onBirthDatePickerDismissed()
            AuthViewEvent.OnBirthDateConfirmed -> onBirthDateConfirmed()
            is AuthViewEvent.OnBirthDateDraftChanged -> onBirthDateDraftChanged(event)
            is AuthViewEvent.OnPhoneChanged -> onPhoneChanged(event)
            is AuthViewEvent.OnDisplayNameChanged -> onDisplayNameChanged(event)
            is AuthViewEvent.OnAgeChanged -> onAgeChanged(event)
            is AuthViewEvent.OnConsentChanged -> onConsentChanged(event)
            is AuthViewEvent.OnSubmit -> onSubmit(event.password)
            is AuthViewEvent.OnPasswordChanged -> onPasswordChanged()
            AuthViewEvent.OnTogglePasswordVisibility -> onTogglePasswordVisibility()
            AuthViewEvent.OnOpenPolicy -> onOpenPolicy()
            AuthViewEvent.OnRetryPolicy -> onRetryPolicy()
            AuthViewEvent.OnSwitchMode -> onSwitchMode()
            AuthViewEvent.OnBack -> onBack()
        }
    }

    private fun onBirthDatePickerOpened() {
        updateState { it.copy(isBirthDatePickerVisible = true, birthDateDraft = it.birthDate ?: it.birthDateDraft) }
    }

    private fun onBirthDatePickerDismissed() {
        updateState { it.copy(isBirthDatePickerVisible = false) }
    }

    private fun onBirthDateDraftChanged(event: AuthViewEvent.OnBirthDateDraftChanged) {
        updateState { it.copy(birthDateDraft = event.value.coerceDay()) }
    }

    private fun onBirthDateConfirmed() {
        edit(AuthField.AgeYears) {
            copy(birthDate = birthDateDraft, ageInput = birthDateDraft.ageOn(currentBirthDate()).toString(),
                isBirthDatePickerVisible = false)
        }
    }

    private fun onPhoneChanged(event: AuthViewEvent.OnPhoneChanged) {
        updateState { state ->
            val phone = event.value ?: state.phone
            val errors = if (event.value != null && MobilePhoneNumber.format(phone) != null) {
                state.fieldErrors - AuthField.Phone
            } else {
                state.fieldErrors + (AuthField.Phone to AuthFieldError.InvalidPhone)
            }
            state.copy(
                phone = phone,
                fieldErrors = errors,
                phoneInputRejected = event.value == null,
                remoteFieldError = state.remoteFieldError?.takeUnless { it == AuthField.Phone },
                formError = null,
            )
        }
    }

    private fun onDisplayNameChanged(event: AuthViewEvent.OnDisplayNameChanged) {
        if (!event.value.fitsCodePointLimit(AuthInputLimits.DisplayName)) return
        edit(AuthField.DisplayName) { copy(displayName = event.value) }
    }

    private fun onAgeChanged(event: AuthViewEvent.OnAgeChanged) {
        edit(AuthField.AgeYears) { copy(ageInput = event.value) }
    }

    private fun onConsentChanged(event: AuthViewEvent.OnConsentChanged) {
        edit(AuthField.Consent) {
            copy(acceptedPrivacyPolicyVersion = policy?.version?.takeIf { event.checked })
        }
    }

    private fun onPasswordChanged() {
        edit(AuthField.Password) { this }
    }

    private fun onTogglePasswordVisibility() {
        updateState { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    private fun onOpenPolicy() {
        viewState.value.policy?.url?.let { url ->
            viewModelScope.launch { sendAction(AuthViewAction.OpenPolicy(url)) }
        }
    }

    private fun onRetryPolicy() {
        loadPolicy()
    }

    private fun onBack() {
        updateState { it.copy(isPasswordVisible = false) }
        viewModelScope.launch { sendAction(AuthViewAction.Back) }
    }

    private fun onSwitchMode() {
        updateState { it.copy(isPasswordVisible = false) }
        viewModelScope.launch { sendAction(AuthViewAction.SwitchMode) }
    }

    private fun edit(field: AuthField, change: AuthViewState.() -> AuthViewState) {
        updateState {
            it.change().copy(
                fieldErrors = it.fieldErrors - field,
                remoteFieldError = it.remoteFieldError?.takeUnless { previous -> previous == field },
                formError = null,
            )
        }
    }

    private fun onSubmit(password: String) {
        val state = viewState.value
        if (state.mode == AuthMode.Register && (state.policy == null || state.isPolicyLoading)) return
        val result = validate(
            AuthFormInput(
                mode = state.mode,
                phone = if (state.phoneInputRejected) "" else state.phone,
                password = password,
                displayName = state.displayName,
                ageInput = state.birthDate?.ageOn(currentBirthDate())?.toString() ?: state.ageInput,
                acceptedPrivacyPolicyVersion = state.acceptedPrivacyPolicyVersion,
            ),
        )
        when (result) {
            is AuthValidationResult.Invalid -> updateState {
                it.copy(fieldErrors = result.errors, remoteFieldError = null, formError = null)
            }
            is AuthValidationResult.Valid -> {
                updateState {
                    it.copy(isSubmitting = true, isPasswordVisible = false, fieldErrors = emptyMap(),
                        remoteFieldError = null, formError = null)
                }
                viewModelScope.launch {
                    when (val auth = session.authenticate(result.credentials)) {
                        is AuthResult.Success -> {
                            updateState { it.copy(isSubmitting = false) }
                            sendAction(AuthViewAction.Succeeded)
                        }
                        is AuthResult.Failure -> {
                            val error = auth.error
                            val field = when (error.code) {
                                AuthErrorCode.DuplicatePhone -> AuthField.Phone
                                AuthErrorCode.PolicyAcceptanceRequired -> null
                                else -> error.field
                            }
                            updateState {
                                it.copy(isSubmitting = false, remoteFieldError = field, formError = error.code)
                            }
                            if (error.code == AuthErrorCode.PolicyAcceptanceRequired) loadPolicy(invalidateConsent = true)
                        }
                    }
                }
            }
        }
    }

    private fun loadPolicy(invalidateConsent: Boolean = false) {
        val state = viewState.value
        if (state.mode != AuthMode.Register || state.isPolicyLoading) return
        updateState {
            it.copy(
                isPolicyLoading = true,
                acceptedPrivacyPolicyVersion = it.acceptedPrivacyPolicyVersion.takeUnless { invalidateConsent },
            )
        }
        viewModelScope.launch {
            val result = session.policy()
            val current = (result as? AuthResult.Success)?.value
            updateState {
                it.copy(
                    isPolicyLoading = false,
                    policy = current,
                    acceptedPrivacyPolicyVersion = it.acceptedPrivacyPolicyVersion?.takeIf { version ->
                        version == current?.version
                    },
                )
            }
        }
    }
}
