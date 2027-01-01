package com.example.roy.presentation.components.fields

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription as describeContent
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.TextFieldValue
import com.example.roy.domain.auth.canReplaceInput
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.roy.presentation.theme.AppTheme

@Composable
fun AppTextField(
    value: String,
    label: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    errorText: String? = null,
    isEnabled: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    onImeAction: ((ImeAction) -> Unit)? = null,
    contentDescription: String = label,
    trailingContent: (@Composable () -> Unit)? = null,
    placeholder: String? = null,
    isCompact: Boolean = false,
    isReadOnly: Boolean = false,
    valueTextStyle: TextStyle? = null,
    labelTextStyle: TextStyle? = null,
    maxLength: Int? = null,
) {
    var editorValue by remember { mutableStateOf(TextFieldValue(value)) }
    val displayed = if (editorValue.text == value) editorValue else editorValue.copy(text = value)
    AppTextField(
        value = displayed,
        onValueChange = { updated ->
            editorValue = updated
            if (updated.text != value) onValueChange(updated.text)
        },
        label = label, modifier = modifier, errorText = errorText, isEnabled = isEnabled,
        keyboardOptions = keyboardOptions, visualTransformation = visualTransformation,
        onImeAction = onImeAction, contentDescription = contentDescription, trailingContent = trailingContent,
        placeholder = placeholder, isCompact = isCompact, isReadOnly = isReadOnly,
        valueTextStyle = valueTextStyle, labelTextStyle = labelTextStyle, maxLength = maxLength,
    )
}

@Composable
fun AppTextField(
    value: TextFieldValue,
    label: String,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
    errorText: String? = null,
    isEnabled: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    onImeAction: ((ImeAction) -> Unit)? = null,
    contentDescription: String = label,
    trailingContent: (@Composable () -> Unit)? = null,
    placeholder: String? = null,
    isCompact: Boolean = false,
    isReadOnly: Boolean = false,
    valueTextStyle: TextStyle? = null,
    labelTextStyle: TextStyle? = null,
    maxLength: Int? = null,
    errorBelow: Boolean = !isCompact,
) {
    val colors = AppTheme.colors
    val typography = AppTheme.typography
    val dimensions = AppTheme.dimensions
    val shape = RoundedCornerShape(dimensions.radii.textField)
    val interactions = remember { MutableInteractionSource() }
    val isFocused by interactions.collectIsFocusedAsState()
    val borderColor = when {
        !isEnabled -> colors.outline
        errorText != null && errorBelow -> colors.error
        isFocused -> colors.accent
        else -> colors.surface
    }
    val borderWidth = if (isEnabled && (isFocused || (errorText != null && errorBelow))) 2.dp else 1.dp
    val valueColor = if (isEnabled) colors.textPrimary else colors.textDisabled
    val labelColor = if (isEnabled) colors.textSecondary else colors.textDisabled
    val fieldTextStyle = valueTextStyle ?: if (isCompact) typography.bodySmall else typography.body
    val verticalPadding = if (isCompact && label.isEmpty()) dimensions.spacing.none else dimensions.spacing.small

    Column(modifier, verticalArrangement = Arrangement.spacedBy(dimensions.spacing.extraSmall)) {
        BasicTextField(
            value = value,
            onValueChange = { updated ->
                if (maxLength == null || updated.text.canReplaceInput(value.text, maxLength)) onValueChange(updated)
            },
            modifier = Modifier
                .fillMaxWidth()
                .semantics {
                    describeContent = contentDescription
                    errorText?.let { error(it) }
                },
            enabled = isEnabled,
            readOnly = isReadOnly,
            textStyle = fieldTextStyle.copy(color = valueColor),
            keyboardOptions = keyboardOptions,
            keyboardActions = onImeAction?.let(::keyboardActionsFor) ?: KeyboardActions.Default,
            singleLine = true,
            visualTransformation = visualTransformation,
            interactionSource = interactions,
            cursorBrush = SolidColor(colors.accent),
            decorationBox = { innerField ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = if (isCompact) dimensions.minimumTouchTarget else dimensions.textFieldMinHeight)
                        .background(colors.surface, shape)
                        .border(borderWidth, borderColor, shape)
                        .padding(horizontal = dimensions.spacing.medium, vertical = verticalPadding),
                    verticalAlignment = if (trailingContent == null && label.isNotEmpty()) Alignment.Top else Alignment.CenterVertically,
                ) {
                    Column(
                        Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(dimensions.spacing.small),
                    ) {
                        if (label.isNotEmpty()) {
                            BasicText(
                                text = label,
                                modifier = Modifier.clearAndSetSemantics {},
                                style = (labelTextStyle ?: typography.caption).copy(color = labelColor),
                            )
                        }
                        androidx.compose.foundation.layout.Box {
                            if (value.text.isEmpty() && placeholder != null) BasicText(
                                text = placeholder,
                                modifier = Modifier.clearAndSetSemantics {},
                                style = (valueTextStyle ?: typography.bodySmall).copy(color = labelColor),
                            )
                            innerField()
                        }
                        if (!errorBelow && errorText != null) BasicText(
                            text = errorText,
                            style = typography.caption.copy(color = colors.error),
                        )
                    }
                    trailingContent?.invoke()
                }
            },
        )
        if (errorText != null && errorBelow) {
            BasicText(
                text = errorText,
                modifier = Modifier.padding(horizontal = dimensions.spacing.medium),
                style = typography.bodySmall.copy(color = colors.error),
            )
        }
    }
}

private fun keyboardActionsFor(onAction: (ImeAction) -> Unit) = KeyboardActions(
    onDone = { onAction(ImeAction.Done) },
    onGo = { onAction(ImeAction.Go) },
    onNext = { onAction(ImeAction.Next) },
    onPrevious = { onAction(ImeAction.Previous) },
    onSearch = { onAction(ImeAction.Search) },
    onSend = { onAction(ImeAction.Send) },
)
