package com.example.roy.presentation.map

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.example.roy.domain.map.Point
import com.example.roy.presentation.components.cards.RoyCard
import com.example.roy.presentation.theme.RoyTheme
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.map_location_title

@Composable
internal fun PointPreviewCard(
    point: Point,
    peopleLabel: String,
    modifier: Modifier = Modifier,
    actions: @Composable () -> Unit,
) {
    val colors = RoyTheme.colors
    val typography = RoyTheme.typography
    val spacing = RoyTheme.dimensions.spacing
    RoyCard(modifier = modifier.fillMaxWidth()) {
        BasicText(
            text = stringResource(Res.string.map_location_title),
            modifier = Modifier.semantics { heading() },
            style = typography.headingSmall.copy(color = colors.textPrimary),
        )
        BasicText(point.address, style = typography.bodySmall.copy(color = colors.textSecondary))
        BasicText(peopleLabel, style = typography.bodySmall.copy(color = colors.textSecondary))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(spacing.extraSmall),
            verticalArrangement = Arrangement.spacedBy(spacing.extraSmall),
        ) {
            for (topic in point.topics.take(6)) {
                BasicText(
                    topic.label,
                    modifier = Modifier.background(colors.surface, RoundedCornerShape(RoyTheme.dimensions.radii.pill))
                        .padding(horizontal = spacing.small, vertical = spacing.extraSmall),
                    style = typography.caption.copy(color = colors.textPrimary),
                )
            }
            if (point.topics.size > 6) {
                BasicText("+${point.topics.size - 6}", style = typography.caption.copy(color = colors.textSecondary))
            }
        }
        actions()
    }
}
