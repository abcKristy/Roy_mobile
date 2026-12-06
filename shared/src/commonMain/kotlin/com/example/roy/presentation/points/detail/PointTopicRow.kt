package com.example.roy.presentation.points.detail

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.example.roy.presentation.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.auth_back

/** Compact rows shared only by point details and its topic catalogue. */
@Composable
internal fun PointTopicRow(
    label: String,
    isSelected: Boolean,
    isEnabled: Boolean,
    onClick: () -> Unit,
    isCatalogue: Boolean = false,
    metadata: String? = null,
) {
    val colors = AppTheme.colors
    val spacing = AppTheme.dimensions.spacing
    val shape = RoundedCornerShape(AppTheme.dimensions.radii.large)
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
            .clip(shape).background(colors.surface)
            .border(if (isSelected) 2.dp else 1.dp, if (isSelected) colors.primaryPressed else colors.outline, shape)
            .clickable(enabled = isEnabled, role = if (isCatalogue) Role.RadioButton else Role.Button, onClick = onClick)
            .semantics {
                selected = isSelected
                metadata?.let { stateDescription = it }
            }
            .padding(horizontal = spacing.medium, vertical = spacing.compact),
        horizontalArrangement = Arrangement.spacedBy(spacing.small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicText(
            text = label,
            modifier = Modifier.weight(1f),
            style = AppTheme.typography.button.copy(color = if (isEnabled) colors.textPrimary else colors.textDisabled),
        )
        if (isCatalogue) {
            if (isSelected) Canvas(Modifier.size(AppTheme.dimensions.iconSize)) {
                val stroke = 2.dp.toPx()
                drawLine(colors.primaryPressed, Offset(size.width * .2f, size.height * .5f), Offset(size.width * .4f, size.height * .7f), stroke)
                drawLine(colors.primaryPressed, Offset(size.width * .4f, size.height * .7f), Offset(size.width * .8f, size.height * .3f), stroke)
            }
        } else {
            Image(
                painter = painterResource(Res.drawable.auth_back),
                contentDescription = null,
                colorFilter = ColorFilter.tint(colors.textPrimary),
                modifier = Modifier.size(AppTheme.dimensions.iconSize).rotate(180f),
            )
        }
    }
}