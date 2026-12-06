package com.example.roy.presentation.points.create

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.roy.presentation.components.PrimaryButton
import com.example.roy.presentation.components.SecondaryButton
import com.example.roy.presentation.components.cards.RoyCard
import com.example.roy.presentation.components.fields.RoyTextField
import com.example.roy.presentation.theme.RoyTheme

@Composable
internal fun EditCreatePointFieldDialog(
    title: String,
    body: String?,
    label: String,
    text: String,
    maxLength: Int,
    fieldError: String?,
    count: String,
    confirm: String,
    cancel: String,
    eventHandler: (CreatePointViewEvent) -> Unit,
) {
    PointCreationPanelFrame(title, confirm, cancel, eventHandler) {
        if (body != null) PanelSupportingText(body)
        val focus = remember { FocusRequester() }
        RoyTextField(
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
        BasicText(
            text = count,
            style = RoyTheme.typography.caption.copy(color = RoyTheme.colors.textSecondary),
        )
        LaunchedEffect(focus) { focus.requestFocus() }
    }
}

@Composable
internal fun NearbyPointCreationPanel(
    title: String,
    body: String,
    points: List<String>,
    confirm: String,
    cancel: String,
    eventHandler: (CreatePointViewEvent) -> Unit,
) {
    PointCreationPanelFrame(title, confirm, cancel, eventHandler, hasFullWidthActions = true) {
        PanelSupportingText(body)
        for (point in points) {
            RoyCard(modifier = Modifier.fillMaxWidth(), containerColor = RoyTheme.colors.surface) {
                BasicText(
                    text = point,
                    style = RoyTheme.typography.body.copy(color = RoyTheme.colors.textPrimary),
                )
            }
        }
    }
}

// Only the three assigned panels use this frame. Quota/blocking dialogs retain their frame.
@Composable
private fun PointCreationPanelFrame(
    title: String,
    confirm: String,
    cancel: String,
    eventHandler: (CreatePointViewEvent) -> Unit,
    hasFullWidthActions: Boolean = false,
    content: @Composable () -> Unit,
) {
    Dialog(
        onDismissRequest = { eventHandler(CreatePointViewEvent.OnCancelDialog) },
        properties = DialogProperties(dismissOnClickOutside = false),
    ) {
        val dimensions = RoyTheme.dimensions
        Column(
            modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth().imePadding()
                .background(RoyTheme.colors.surfaceElevated, RoundedCornerShape(dimensions.radii.dialog))
                .verticalScroll(rememberScrollState()).padding(dimensions.spacing.large),
            verticalArrangement = Arrangement.spacedBy(dimensions.spacing.compact),
        ) {
            BasicText(
                text = title,
                modifier = Modifier.semantics { heading() },
                style = RoyTheme.typography.headingSmall.copy(color = RoyTheme.colors.textPrimary),
            )
            content()
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val fontScale = LocalDensity.current.fontScale
                if (hasFullWidthActions || maxWidth < 240.dp || fontScale > 1.3f) {
                    Column(verticalArrangement = Arrangement.spacedBy(dimensions.spacing.small)) {
                        PrimaryButton(confirm, { eventHandler(CreatePointViewEvent.OnConfirmDialog) }, Modifier.fillMaxWidth())
                        SecondaryButton(cancel, { eventHandler(CreatePointViewEvent.OnCancelDialog) }, Modifier.fillMaxWidth())
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(dimensions.spacing.compact)) {
                        SecondaryButton(cancel, { eventHandler(CreatePointViewEvent.OnCancelDialog) }, Modifier.weight(1f))
                        PrimaryButton(confirm, { eventHandler(CreatePointViewEvent.OnConfirmDialog) }, Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun PanelSupportingText(text: String) {
    BasicText(text, style = RoyTheme.typography.bodySmall.copy(color = RoyTheme.colors.textSecondary))
}
