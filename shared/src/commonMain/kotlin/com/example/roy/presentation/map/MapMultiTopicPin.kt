package com.example.roy.presentation.map

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.roy.presentation.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.map_four
import roy.shared.generated.resources.map_four_selected
import roy.shared.generated.resources.map_selected
import roy.shared.generated.resources.map_single
import roy.shared.generated.resources.map_three
import roy.shared.generated.resources.map_three_selected
import roy.shared.generated.resources.map_two
import roy.shared.generated.resources.map_two_selected

@Composable
internal fun MapMultiTopicPin(
    topicCount: Int,
    isSelected: Boolean,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val image = when (topicCount) {
        2 -> if (isSelected) Res.drawable.map_two_selected else Res.drawable.map_two
        3 -> if (isSelected) Res.drawable.map_three_selected else Res.drawable.map_three
        4 -> if (isSelected) Res.drawable.map_four_selected else Res.drawable.map_four
        else -> if (isSelected) Res.drawable.map_selected else Res.drawable.map_single
    }
    val painter = rememberCountedMapPin(painterResource(image), topicCount, isSelected)
    MapPinBody(painter, isSelected, contentDescription, onClick, modifier)
}

@Composable
internal fun rememberCountedMapPin(base: Painter, topicCount: Int, isSelected: Boolean): Painter {
    if (topicCount <= 4) return base

    val colors = AppTheme.colors
    val measurer = rememberTextMeasurer()
    val label = topicCount.toString()
    val style = AppTheme.typography.caption.copy(
        color = colors.textPrimary,
        fontWeight = FontWeight.Bold,
        fontSize = if (label.length <= 2) 12.sp else 9.sp,
        lineHeight = 14.sp,
    )
    return remember(base, label, isSelected, colors.surfaceElevated, measurer, style) {
        object : Painter() {
            override val intrinsicSize = base.intrinsicSize

            override fun DrawScope.onDraw() {
                with(base) { draw(size) }
                val center = Offset(size.width / 2, size.height - (if (isSelected) 36.dp else 31.dp).toPx())
                drawCircle(colors.surfaceElevated, radius = 12.dp.toPx(), center = center)
                val text = measurer.measure(label, style = style, maxLines = 1, density = Density(density))
                drawText(text, topLeft = Offset(center.x - text.size.width / 2f, center.y - text.size.height / 2f))
            }
        }
    }
}
