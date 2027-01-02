package com.example.roy.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

@Composable
internal fun ForwardChevron(color: Color) {
    Canvas(Modifier.size(18.dp)) {
        val near = if (layoutDirection == LayoutDirection.Ltr) size.width / 3 else size.width * 2 / 3
        val far = size.width - near
        val chevron = Path().apply {
            moveTo(near, size.height / 5)
            lineTo(far, size.height / 2)
            lineTo(near, size.height * 4 / 5)
        }
        drawPath(chevron, color, style = Stroke(1.75.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}
