package com.example.roy.presentation.map

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.roy.presentation.components.AppActionButton
import com.example.roy.presentation.theme.AppTheme

/** Text action for map overlays; retains the shared focus/pressed and touch-target behavior. */
@Composable
internal fun MapOverlayAction(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isEnabled: Boolean = true,
) {
    val actionColor = if (AppTheme.isDark) AppTheme.colors.primaryHover else AppTheme.colors.primaryPressed
    AppActionButton(
        text = label,
        onClick = onClick,
        modifier = modifier,
        isEnabled = isEnabled,
        isSubmitting = false,
        background = null,
        textColor = if (isEnabled) actionColor else AppTheme.colors.textDisabled,
    )
}
