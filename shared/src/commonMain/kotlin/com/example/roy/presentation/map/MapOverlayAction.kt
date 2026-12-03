package com.example.roy.presentation.map

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.roy.presentation.components.RoyActionButton
import com.example.roy.presentation.theme.RoyTheme

/** Text action for map overlays; retains the shared focus/pressed and touch-target behavior. */
@Composable
internal fun MapOverlayAction(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isEnabled: Boolean = true,
) {
    val actionColor = if (RoyTheme.isDark) RoyTheme.colors.primaryHover else RoyTheme.colors.primaryPressed
    RoyActionButton(
        text = label,
        onClick = onClick,
        modifier = modifier,
        isEnabled = isEnabled,
        isSubmitting = false,
        background = null,
        textColor = if (isEnabled) actionColor else RoyTheme.colors.textDisabled,
    )
}
