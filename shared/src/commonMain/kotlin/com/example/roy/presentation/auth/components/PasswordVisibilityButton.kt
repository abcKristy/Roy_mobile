package com.example.roy.presentation.auth.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.semantics.Role
import com.example.roy.presentation.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.auth_eye
import roy.shared.generated.resources.auth_eye_off

@Composable
internal fun PasswordVisibilityButton(
    isVisible: Boolean,
    isEnabled: Boolean,
    showLabel: String,
    hideLabel: String,
    onToggle: () -> Unit,
) {
    val colors = AppTheme.colors
    val dimensions = AppTheme.dimensions
    Box(
        modifier = Modifier.size(dimensions.minimumTouchTarget).clickable(
            enabled = isEnabled,
            role = Role.Button,
            onClick = onToggle,
        ),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(if (isVisible) Res.drawable.auth_eye_off else Res.drawable.auth_eye),
            contentDescription = if (isVisible) hideLabel else showLabel,
            modifier = Modifier.size(dimensions.iconSize),
            colorFilter = ColorFilter.tint(if (isEnabled) colors.textSecondary else colors.textDisabled),
        )
    }
}
