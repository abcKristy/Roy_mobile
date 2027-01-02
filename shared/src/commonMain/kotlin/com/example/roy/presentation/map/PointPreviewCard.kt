package com.example.roy.presentation.map

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.roy.domain.map.Point
import com.example.roy.presentation.core.russianCountResource
import com.example.roy.presentation.core.topicPictogram
import com.example.roy.presentation.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.map_details
import roy.shared.generated.resources.map_people_few
import roy.shared.generated.resources.map_people_many
import roy.shared.generated.resources.map_people_one
import roy.shared.generated.resources.map_preview_topics_few
import roy.shared.generated.resources.map_preview_topics_many
import roy.shared.generated.resources.map_preview_topics_one

@Composable
internal fun PointPreviewCard(point: Point, isEnabled: Boolean, onOpen: () -> Unit) {
    val colors = AppTheme.colors
    val typography = AppTheme.typography
    val dimensions = AppTheme.dimensions
    val spacing = dimensions.spacing
    val shape = RoundedCornerShape(dimensions.radii.medium)
    Row(
        modifier = Modifier.heightIn(min = dimensions.minimumTouchTarget)
            .shadow(spacing.extraSmall, shape).clip(shape).background(colors.surfaceElevated)
            .clickable(enabled = isEnabled, onClickLabel = stringResource(Res.string.map_details), role = Role.Button, onClick = onOpen)
            .padding(start = spacing.compact, end = spacing.small, top = spacing.small, bottom = spacing.small),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.small),
    ) {
        Column(Modifier.weight(1f, fill = false), verticalArrangement = Arrangement.spacedBy(spacing.extraSmall)) {
            BasicText(
                point.address,
                modifier = Modifier.semantics { heading() },
                style = typography.body.copy(color = colors.textPrimary, fontWeight = typography.button.fontWeight),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            val labelStyle = typography.caption.copy(color = colors.textSecondary)
            val topicCount = point.topics.size
            if (topicCount > 1) {
                val countLabel = russianCountResource(
                    topicCount.toLong(), Res.string.map_preview_topics_one,
                    Res.string.map_preview_topics_few, Res.string.map_preview_topics_many,
                )
                BasicText(stringResource(countLabel, topicCount), style = labelStyle, maxLines = 1)
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(spacing.extraSmall), verticalAlignment = Alignment.CenterVertically) {
                    val topic = point.topics.singleOrNull()
                    if (topic != null) {
                        BasicText(topicPictogram(topic.presetKey), Modifier.clearAndSetSemantics {}, style = labelStyle)
                        BasicText(
                            topic.label, Modifier.weight(1f, fill = false),
                            style = labelStyle, maxLines = 1, overflow = TextOverflow.Ellipsis,
                        )
                        BasicText("·", style = labelStyle)
                    }
                    val people = russianCountResource(
                        point.peopleCount.toLong(), Res.string.map_people_one, Res.string.map_people_few, Res.string.map_people_many,
                    )
                    BasicText(stringResource(people, point.peopleCount), style = labelStyle)
                }
            }
        }
        val arrowColor = if (isEnabled) colors.primaryActionBackground else colors.textDisabled
        Canvas(Modifier.size(dimensions.iconSize)) {
            val unit = size.width / 24f
            fun x(value: Float) = if (layoutDirection == LayoutDirection.Ltr) value * unit else size.width - value * unit
            drawPath(Path().apply {
                moveTo(x(9f), 5f * unit)
                lineTo(x(16f), 12f * unit)
                lineTo(x(9f), 19f * unit)
            }, arrowColor, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}
