package com.example.roy.presentation.map

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.roy.presentation.theme.AppTheme

@Composable
internal fun AnchoredPointPreview(
    modifier: Modifier,
    projectPoint: () -> DpOffset?,
    content: @Composable () -> Unit,
) {
    val colors = AppTheme.colors
    val spacing = AppTheme.dimensions.spacing
    Layout(modifier = modifier, content = {
        content()
        for (pointsDown in listOf(true, false)) {
            Canvas(Modifier) {
                val baseY = if (pointsDown) 0f else size.height
                val tipY = if (pointsDown) size.height else 0f
                drawPath(Path().apply {
                    moveTo(0f, baseY)
                    lineTo(size.width / 2f, tipY)
                    lineTo(size.width, baseY)
                    close()
                }, colors.surfaceElevated)
            }
        }
    }) { measurables, constraints ->
        val viewport = IntSize(constraints.maxWidth, constraints.maxHeight)
        val edgePadding = spacing.compact.roundToPx()
        val topInset = spacing.space64.roundToPx().coerceAtMost(viewport.height / 3)
        val pointerSize = IntSize(spacing.medium.roundToPx(), spacing.small.roundToPx())
        val card = measurables[0].measure(Constraints(
            maxWidth = minOf(320.dp.roundToPx(), viewport.width - 2 * edgePadding).coerceAtLeast(0),
            maxHeight = (viewport.height - topInset - edgePadding - pointerSize.height).coerceAtLeast(0),
        ))
        val pointerConstraints = Constraints.fixed(pointerSize.width, pointerSize.height)
        val downPointer = measurables[1].measure(pointerConstraints)
        val upPointer = measurables[2].measure(pointerConstraints)
        val pinHeight = SelectedMapPinHeight.roundToPx()
        val pinGap = spacing.extraSmall.roundToPx()
        layout(viewport.width, viewport.height) {
            val projected = projectPoint() ?: return@layout
            if (!projected.x.value.isFinite() || !projected.y.value.isFinite()) return@layout
            val anchor = IntOffset(projected.x.roundToPx(), projected.y.roundToPx())
            val placement = pointPreviewPlacement(
                viewport, anchor, IntSize(card.width, card.height), pointerSize, edgePadding, topInset, pinHeight, pinGap,
            ) ?: return@layout
            card.place(placement.card)
            val pointer = if (placement.isAboveMarker) downPointer else upPointer
            pointer.place(placement.pointer)
        }
    }
}

internal data class PointPreviewPlacement(val card: IntOffset, val pointer: IntOffset, val isAboveMarker: Boolean)

internal fun pointPreviewPlacement(
    viewport: IntSize,
    anchor: IntOffset,
    card: IntSize,
    pointer: IntSize,
    edgePadding: Int,
    topInset: Int,
    pinHeight: Int,
    pinGap: Int,
): PointPreviewPlacement? {
    if (anchor.x !in 0 until viewport.width || anchor.y !in 0 until viewport.height) return null
    val bottomEdge = viewport.height - edgePadding
    val aboveY = anchor.y - pinHeight - pinGap - pointer.height - card.height
    val belowY = anchor.y + pinGap + pointer.height
    val isAbove = aboveY >= topInset || (
        belowY + card.height > bottomEdge && anchor.y - pinHeight - topInset > bottomEdge - anchor.y
    )
    val cardLeft = (anchor.x - card.width / 2).coerceIn(edgePadding, (viewport.width - edgePadding - card.width).coerceAtLeast(edgePadding))
    val cardTop = (if (isAbove) aboveY else belowY).coerceIn(topInset, (bottomEdge - card.height).coerceAtLeast(topInset))
    val cornerInset = minOf(edgePadding, (card.width - pointer.width).coerceAtLeast(0) / 2)
    val left = cardLeft + cornerInset
    val right = (cardLeft + card.width - cornerInset - pointer.width).coerceAtLeast(left)
    val pointerLeft = (anchor.x - pointer.width / 2).coerceIn(left, right)
    val pointerTop = if (isAbove) cardTop + card.height else cardTop - pointer.height
    return PointPreviewPlacement(IntOffset(cardLeft, cardTop), IntOffset(pointerLeft, pointerTop), isAbove)
}
