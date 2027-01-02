package com.example.roy.presentation.auth

import com.example.roy.domain.auth.AuthErrorCode
import com.example.roy.domain.auth.AuthField
import com.example.roy.domain.auth.AuthFieldError
import com.example.roy.domain.auth.AuthMode
import com.example.roy.domain.auth.MobilePhoneNumber
import com.example.roy.domain.auth.PrivacyPolicy

internal data class AuthViewState(
    val mode: AuthMode,
    val phone: String = MobilePhoneNumber.Prefix,
    val displayName: String = "",
    val birthDateInput: String = "",
    val birthDateDraft: BirthDate = BirthDate(2002, 5, 14),
    val isBirthDatePickerVisible: Boolean = false,
    val policy: PrivacyPolicy? = null,
    val isPolicyLoading: Boolean = false,
    val acceptedPrivacyPolicyVersion: String? = null,
    val isPasswordVisible: Boolean = false,
    val isSubmitting: Boolean = false,
    val fieldErrors: Map<AuthField, AuthFieldError> = emptyMap(),
    val remoteFieldError: AuthField? = null,
    val formError: AuthErrorCode? = null,
    val phoneInputRejected: Boolean = false,
) {
    val isPhoneValid: Boolean get() = !phoneInputRejected && MobilePhoneNumber.isValid(phone)
    val birthDate: BirthDate? get() = BirthDate.parse(birthDateInput)
}
