package com.example.roy.presentation.auth.components

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp
import com.example.roy.presentation.theme.AppTheme
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.example.roy.domain.auth.AuthInputLimits
import com.example.roy.presentation.components.fields.AppTextField

@Composable
internal fun PasswordField(
    value: String,
    label: String,
    errorText: String?,
    isEnabled: Boolean,
    imeAction: ImeAction,
    onValueChange: (String) -> Unit,
    onImeAction: () -> Unit,
    modifier: Modifier = Modifier,
    isVisible: Boolean = false,
    visibilityButton: (@Composable () -> Unit)? = null,
    placeholder: String? = null,
    isCompact: Boolean = false,
    valueTextStyle: TextStyle? = null,
    labelTextStyle: TextStyle? = null,
    contentDescription: String = label,
) {
    val textStyle = valueTextStyle ?: if (isCompact) AppTheme.typography.bodySmall else AppTheme.typography.body
    AppTextField(
        value = value,
        maxLength = AuthInputLimits.Password,
        label = label,
        contentDescription = contentDescription,
        placeholder = placeholder,
        isCompact = isCompact,
        valueTextStyle = textStyle.copy(
            letterSpacing = if (value.isNotEmpty() && !isVisible) MaskedPasswordLetterSpacing else 0.sp,
        ),
        labelTextStyle = labelTextStyle,
        onValueChange = onValueChange,
        modifier = modifier,
        errorText = errorText,
        isEnabled = isEnabled,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password,
            autoCorrectEnabled = false,
            imeAction = imeAction,
        ),
        visualTransformation = if (isVisible) VisualTransformation.None else PasswordVisualTransformation(),
        onImeAction = { onImeAction() },
        trailingContent = visibilityButton,
    )
}

private val MaskedPasswordLetterSpacing = 12.sp
