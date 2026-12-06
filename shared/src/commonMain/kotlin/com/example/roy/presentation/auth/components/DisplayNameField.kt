package com.example.roy.presentation.auth.components

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.example.roy.domain.auth.AuthInputLimits
import com.example.roy.presentation.components.fields.AppTextField

@Composable
internal fun DisplayNameField(
    value: String,
    label: String,
    errorText: String?,
    isEnabled: Boolean,
    onValueChange: (String) -> Unit,
    onImeNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AppTextField(
        value = value,
        maxLength = AuthInputLimits.DisplayName,
        label = label,
        onValueChange = onValueChange,
        modifier = modifier,
        errorText = errorText,
        isEnabled = isEnabled,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Next),
        onImeAction = { onImeNext() },
    )
}
