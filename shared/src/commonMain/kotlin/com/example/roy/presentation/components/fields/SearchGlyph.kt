package com.example.roy.presentation.components.fields

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.roy.presentation.theme.AppTheme

@Composable
internal fun SearchGlyph() {
    val color = AppTheme.colors.textSecondary
    Canvas(Modifier.size(AppTheme.dimensions.spacing.comfortable)) {
        val strokeWidth = 2.dp.toPx()
        drawCircle(
            color,
            radius = size.minDimension * 0.3f,
            center = Offset(size.width * 0.4f, size.height * 0.4f),
            style = Stroke(strokeWidth),
        )
        drawLine(
            color,
            Offset(size.width * 0.62f, size.height * 0.62f),
            Offset(size.width * 0.9f, size.height * 0.9f),
            strokeWidth = strokeWidth,
        )
    }
}
