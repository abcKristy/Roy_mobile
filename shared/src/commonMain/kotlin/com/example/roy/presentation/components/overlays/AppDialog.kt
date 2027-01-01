package com.example.roy.presentation.components.overlays

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.roy.presentation.components.DestructiveButton
import com.example.roy.presentation.components.PrimaryButton
import com.example.roy.presentation.components.TertiaryButton
import com.example.roy.presentation.components.AppHeaderFormat
import com.example.roy.presentation.components.AppScreenHeader
import com.example.roy.presentation.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.registration_close

@Composable
fun AppDialog(
    title: String,
    body: String? = null,
    confirmText: String,
    cancelText: String,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    isSubmitting: Boolean = false,
    isDestructive: Boolean = false,
    dismissOnOutsideClick: Boolean = false,
    closeLabel: String? = null,
) {
    val colors = AppTheme.colors
    val typography = AppTheme.typography
    val dimensions = AppTheme.dimensions
    Dialog(
        onDismissRequest = { if (!isSubmitting) onCancel() },
        properties = DialogProperties(
            dismissOnBackPress = !isSubmitting,
            dismissOnClickOutside = dismissOnOutsideClick && !isSubmitting,
        ),
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .background(colors.surfaceElevated, RoundedCornerShape(dimensions.radii.dialog))
                .verticalScroll(rememberScrollState())
                .padding(dimensions.spacing.large),
            verticalArrangement = Arrangement.spacedBy(dimensions.spacing.compact),
        ) {
            AppScreenHeader(
                title = title,
                format = AppHeaderFormat.Dialog,
                actions = {
                    if (closeLabel != null) {
                        Box(
                            modifier = Modifier.size(dimensions.minimumTouchTarget)
                                .clickable(enabled = !isSubmitting, role = Role.Button, onClick = onCancel),
                            contentAlignment = Alignment.Center,
                        ) {
                            Image(
                                painter = painterResource(Res.drawable.registration_close),
                                contentDescription = closeLabel,
                                modifier = Modifier.size(dimensions.iconSize),
                                colorFilter = ColorFilter.tint(
                                    if (isSubmitting) colors.textDisabled else colors.textPrimary,
                                ),
                            )
                        }
                    }
                },
            )
            if (body != null) {
                BasicText(text = body, style = typography.body.copy(color = colors.textSecondary))
            }
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (isDestructive) {
                    DestructiveButton(
                        label = confirmText,
                        onClick = onConfirm,
                        modifier = Modifier.fillMaxWidth(),
                        isSubmitting = isSubmitting,
                    )
                } else {
                    PrimaryButton(
                        text = confirmText,
                        onClick = onConfirm,
                        modifier = Modifier.fillMaxWidth(),
                        isSubmitting = isSubmitting,
                    )
                }
                TertiaryButton(
                    label = cancelText,
                    onClick = onCancel,
                    modifier = Modifier.fillMaxWidth(),
                    isEnabled = !isSubmitting,
                )
            }
        }
    }
}
