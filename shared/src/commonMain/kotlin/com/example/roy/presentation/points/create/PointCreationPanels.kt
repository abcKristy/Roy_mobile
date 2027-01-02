package com.example.roy.presentation.points.create

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.roy.presentation.components.PrimaryButton
import com.example.roy.presentation.components.SecondaryButton
import com.example.roy.presentation.components.TertiaryButton
import com.example.roy.presentation.components.fields.AppTextField
import com.example.roy.presentation.components.AppHeaderFormat
import com.example.roy.presentation.components.AppScreenHeader
import com.example.roy.presentation.theme.AppTheme

@Composable
internal fun EditCreatePointFieldDialog(
    title: String,
    body: String?,
    label: String,
    text: String,
    maxLength: Int,
    fieldError: String?,
    confirm: String,
    cancel: String,
    useTertiaryCancel: Boolean = false,
    eventHandler: (CreatePointViewEvent) -> Unit,
    onScrimClick: () -> Unit,
) {
    PointCreationPanelFrame(title, confirm, cancel, eventHandler, useTertiaryCancel, onScrimClick) {
        if (body != null) PanelSupportingText(body)
        val focus = remember { FocusRequester() }
        AppTextField(
            value = text,
            maxLength = maxLength,
            label = label,
            onValueChange = { eventHandler(CreatePointViewEvent.OnEditDialogText(it)) },
            modifier = Modifier.focusRequester(focus),
            errorText = fieldError,
            isCompact = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            onImeAction = { eventHandler(CreatePointViewEvent.OnConfirmDialog) },
        )
        LaunchedEffect(focus) { focus.requestFocus() }
    }
}

// Address and custom topic editors share this frame.
@Composable
private fun PointCreationPanelFrame(
    title: String,
    confirm: String,
    cancel: String,
    eventHandler: (CreatePointViewEvent) -> Unit,
    useTertiaryCancel: Boolean,
    onScrimClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    val onCancel = { eventHandler(CreatePointViewEvent.OnCancelDialog) }
    val cancelButton: @Composable (Modifier) -> Unit = { modifier ->
        if (useTertiaryCancel) TertiaryButton(cancel, onCancel, modifier)
        else SecondaryButton(cancel, onCancel, modifier)
    }
    PointCreationModal(onCancel = onCancel, onScrimClick = onScrimClick) { panelModifier ->
        val dimensions = AppTheme.dimensions
        Column(
            modifier = panelModifier
                .background(AppTheme.colors.surfaceElevated, RoundedCornerShape(dimensions.radii.dialog))
                .verticalScroll(rememberScrollState()).padding(dimensions.spacing.large),
            verticalArrangement = Arrangement.spacedBy(dimensions.spacing.compact),
        ) {
            AppScreenHeader(title = title, format = AppHeaderFormat.Dialog)
            content()
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val fontScale = LocalDensity.current.fontScale
                if (maxWidth < 240.dp || fontScale > 1.3f) {
                    Column(verticalArrangement = Arrangement.spacedBy(dimensions.spacing.small)) {
                        PrimaryButton(confirm, { eventHandler(CreatePointViewEvent.OnConfirmDialog) }, Modifier.fillMaxWidth())
                        cancelButton(Modifier.fillMaxWidth())
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(dimensions.spacing.compact)) {
                        cancelButton(Modifier.weight(1f))
                        PrimaryButton(confirm, { eventHandler(CreatePointViewEvent.OnConfirmDialog) }, Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
internal fun PointCreationModal(
    onCancel: () -> Unit,
    onScrimClick: () -> Unit,
    content: @Composable (Modifier) -> Unit,
) {
    val latestScrimClick = rememberUpdatedState(onScrimClick)
    Dialog(
        onDismissRequest = onCancel,
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false),
    ) {
        Box(Modifier.fillMaxSize().imePadding(), contentAlignment = Alignment.Center) {
            Box(Modifier.matchParentSize().pointerInput(Unit) {
                detectTapGestures { latestScrimClick.value() }
            })
            Box(
                Modifier.padding(horizontal = AppTheme.dimensions.spacing.large)
                    .widthIn(max = 420.dp).fillMaxWidth()
                    .pointerInput(Unit) { detectTapGestures {} },
            ) {
                content(Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun PanelSupportingText(text: String) {
    BasicText(text, style = AppTheme.typography.bodySmall.copy(color = AppTheme.colors.textSecondary))
}
