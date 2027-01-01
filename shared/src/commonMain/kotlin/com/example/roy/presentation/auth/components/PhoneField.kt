package com.example.roy.presentation.auth.components

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import com.example.roy.presentation.components.fields.AppTextField

@Composable
internal fun PhoneField(
    value: String,
    label: String,
    contentDescription: String = label,
    errorText: String?,
    isEnabled: Boolean,
    onValueChange: (String) -> Unit,
    onImeNext: () -> Unit,
    modifier: Modifier = Modifier,
    focusRequest: Int = 0,
    isCompact: Boolean = false,
    valueTextStyle: TextStyle? = null,
    labelTextStyle: TextStyle? = null,
) {
    val focusRequester = remember { FocusRequester() }
    var editorValue by remember { mutableStateOf(TextFieldValue(value)) }
    val displayed = if (editorValue.text == value) editorValue else editorValue.copy(text = value)
    LaunchedEffect(focusRequest) {
        if (focusRequest != 0 && isEnabled) focusRequester.requestFocus()
    }
    AppTextField(
        value = displayed, label = label, contentDescription = contentDescription,
        onValueChange = { edited ->
            val normalized = normalizePhoneInput(edited, displayed)
            editorValue = normalized
            if (normalized.text != value) onValueChange(normalized.text)
        },
        modifier = modifier.focusRequester(focusRequester),
        errorText = errorText, isEnabled = isEnabled, placeholder = "+7",
        isCompact = isCompact, valueTextStyle = valueTextStyle, labelTextStyle = labelTextStyle,
        visualTransformation = PhoneNumberVisualTransformation,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next),
        onImeAction = { onImeNext() },
    )
}
