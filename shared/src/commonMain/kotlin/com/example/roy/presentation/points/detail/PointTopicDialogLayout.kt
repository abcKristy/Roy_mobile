package com.example.roy.presentation.points.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.roy.presentation.components.DestructiveButton
import com.example.roy.presentation.components.PrimaryButton
import com.example.roy.presentation.components.SecondaryButton
import com.example.roy.presentation.theme.AppTheme

@Composable
internal fun PointTopicDialogLayout(
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Dialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        properties = DialogProperties(
            dismissOnBackPress = !isSubmitting,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
        ),
    ) {
        Column(
            modifier = Modifier.imePadding().padding(AppTheme.dimensions.spacing.comfortable)
                .widthIn(max = 420.dp).fillMaxWidth()
                .background(AppTheme.colors.surfaceElevated, RoundedCornerShape(AppTheme.dimensions.radii.dialog))
                .verticalScroll(rememberScrollState()).padding(AppTheme.dimensions.spacing.large),
            verticalArrangement = Arrangement.spacedBy(AppTheme.dimensions.spacing.compact),
            content = content,
        )
    }
}

@Composable
internal fun PointTopicDialogActions(
    confirmText: String,
    cancelText: String,
    isSubmitting: Boolean,
    isEnabled: Boolean,
    isDestructive: Boolean = false,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
) {
    val spacing = AppTheme.dimensions.spacing
    val measurer = rememberTextMeasurer()
    val style = AppTheme.typography.button
    val confirmWidth = measurer.measure(AnnotatedString(confirmText), style, softWrap = false).size.width
    val cancelWidth = measurer.measure(AnnotatedString(cancelText), style, softWrap = false).size.width
    val labelWidth = with(LocalDensity.current) { maxOf(confirmWidth, cancelWidth).toDp() }
    // Shared buttons use 16dp horizontal padding; measure actual labels at the active font scale.
    val minimumButtonWidth = maxOf(AppTheme.dimensions.minimumTouchTarget, labelWidth + spacing.medium * 2)
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val rowFits = maxWidth >= minimumButtonWidth * 2 + spacing.compact
        val confirm: @Composable (Modifier) -> Unit = { modifier ->
            if (isDestructive) {
                DestructiveButton(confirmText, onConfirm, modifier, isEnabled, isSubmitting)
            } else {
                PrimaryButton(confirmText, onConfirm, modifier, isEnabled, isSubmitting)
            }
        }
        if (rowFits) {
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.compact)) {
                SecondaryButton(cancelText, onCancel, Modifier.weight(1f), !isSubmitting)
                confirm(Modifier.weight(1f))
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.compact)) {
                SecondaryButton(cancelText, onCancel, Modifier.fillMaxWidth(), !isSubmitting)
                confirm(Modifier.fillMaxWidth())
            }
        }
    }
}
