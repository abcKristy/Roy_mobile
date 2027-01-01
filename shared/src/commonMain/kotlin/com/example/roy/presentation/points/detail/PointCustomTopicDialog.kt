package com.example.roy.presentation.points.detail

import com.example.roy.domain.points.MAX_CUSTOM_TOPIC_LENGTH
import com.example.roy.domain.auth.canReplaceInput
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.roy.presentation.components.AppHeaderFormat
import com.example.roy.presentation.components.AppScreenHeader
import com.example.roy.presentation.theme.AppTheme

@Composable
internal fun PointCustomTopicDialog(
    state: PointDetailState,
    strings: PointDetailStrings,
    eventHandler: (PointDetailEvent) -> Unit,
) {
    val isSubmitting = state.operation == PointDetailOperation.Add
    PointTopicDialogLayout(isSubmitting, { eventHandler(PointDetailEvent.OnCustomTopicDismissed) }) {
        PointCustomTopicContent(state, strings, eventHandler)
    }
}

@Composable
internal fun PointCustomTopicContent(
    state: PointDetailState,
    strings: PointDetailStrings,
    eventHandler: (PointDetailEvent) -> Unit,
) {
    val colors = AppTheme.colors
    val typography = AppTheme.typography
    val dimensions = AppTheme.dimensions
    val isSubmitting = state.operation == PointDetailOperation.Add
    val canSubmit = state.isOnline && !state.isBusy
    AppScreenHeader(title = strings.add, format = AppHeaderFormat.Dialog)
    BasicText(strings.customHint, style = typography.bodySmall.copy(color = colors.textSecondary))
    val shape = RoundedCornerShape(dimensions.radii.textField)
    val interactions = remember { MutableInteractionSource() }
    val isFocused by interactions.collectIsFocusedAsState()
    var editorValue by remember { mutableStateOf(TextFieldValue(state.customLabel)) }
    val displayed = if (editorValue.text == state.customLabel) editorValue else editorValue.copy(text = state.customLabel)
    BasicTextField(
        value = displayed,
        onValueChange = { updated ->
            if (updated.text.canReplaceInput(state.customLabel, MAX_CUSTOM_TOPIC_LENGTH)) {
                editorValue = updated
                if (updated.text != state.customLabel) eventHandler(PointDetailEvent.OnCustomLabelChanged(updated.text))
            }
        },
        modifier = Modifier.fillMaxWidth().semantics {
            contentDescription = strings.customName
            strings.sheetError?.let { error(it) }
        },
        enabled = !state.isBusy && state.isOnline,
        singleLine = true,
        interactionSource = interactions,
        textStyle = typography.body.copy(color = colors.textPrimary),
        cursorBrush = SolidColor(colors.accent),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = {
            if (canSubmit) eventHandler(PointDetailEvent.OnAddConfirmed)
        }),
        decorationBox = { field ->
            Box(
                modifier = Modifier.fillMaxWidth().heightIn(min = dimensions.buttonMinHeight)
                    .background(colors.surface, shape)
                    .border(if (isFocused) 2.dp else 1.dp, when {
                        strings.sheetError != null -> colors.error
                        isFocused -> colors.accent
                        else -> colors.outline
                    }, shape)
                    .padding(horizontal = dimensions.spacing.medium, vertical = dimensions.spacing.compact),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (state.customLabel.isEmpty()) BasicText(strings.customName, Modifier.clearAndSetSemantics {}, typography.body.copy(color = colors.textSecondary))
                field()
            }
        },
    )
    strings.sheetError?.let {
        BasicText(it, Modifier.semantics { liveRegion = LiveRegionMode.Polite }, typography.bodySmall.copy(color = colors.error))
    }
    PointTopicDialogActions(
        confirmText = strings.customSave,
        cancelText = strings.cancel,
        isSubmitting = isSubmitting,
        isEnabled = canSubmit,
        onConfirm = { eventHandler(PointDetailEvent.OnAddConfirmed) },
        onCancel = { eventHandler(PointDetailEvent.OnCustomTopicDismissed) },
    )
}
