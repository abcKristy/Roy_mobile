package com.example.roy.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import com.example.roy.presentation.theme.RoyTheme

/** Aligns the visible chevron with the content edge, keeping the full navigation touch target. */
@Composable
internal fun ScreenBackButton(
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    isEnabled: Boolean = true,
) {
    val dimensions = RoyTheme.dimensions
    val color = if (isEnabled) RoyTheme.colors.textPrimary else RoyTheme.colors.textDisabled
    Box(
        modifier.size(dimensions.minimumTouchTarget)
            .clickable(enabled = isEnabled, role = Role.Button, onClick = onClick)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.CenterStart,
    ) {
        Canvas(Modifier.size(dimensions.iconSize)) {
            // Same 6-by-12 chevron as auth_back, with its viewport whitespace removed.
            val unit = size.width / 24f
            fun x(value: Float) = if (layoutDirection == LayoutDirection.Ltr) value * unit else size.width - value * unit
            val path = Path().apply {
                moveTo(x(7f), 6f * unit)
                lineTo(x(1f), 12f * unit)
                lineTo(x(7f), 18f * unit)
            }
            drawPath(path, color, style = Stroke(width = 2f * unit, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}
