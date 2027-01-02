package com.example.roy.presentation.points.detail

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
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

/** Selectable preset in the add-topic catalogue. */
@Composable
internal fun PointTopicRow(
    label: String,
    isSelected: Boolean,
    isEnabled: Boolean,
    onClick: () -> Unit,
    metadata: String? = null,
) {
    val colors = AppTheme.colors
    val spacing = AppTheme.dimensions.spacing
    val shape = RoundedCornerShape(AppTheme.dimensions.radii.large)
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
            .clip(shape).background(colors.surface)
            .border(if (isSelected) 2.dp else 1.dp, if (isSelected) colors.primaryPressed else colors.outline, shape)
            .clickable(enabled = isEnabled, role = Role.RadioButton, onClick = onClick)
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
        if (isSelected) Canvas(Modifier.size(AppTheme.dimensions.iconSize)) {
            val stroke = 2.dp.toPx()
            drawLine(colors.primaryPressed, Offset(size.width * .2f, size.height * .5f), Offset(size.width * .4f, size.height * .7f), stroke)
            drawLine(colors.primaryPressed, Offset(size.width * .4f, size.height * .7f), Offset(size.width * .8f, size.height * .3f), stroke)
        }
    }
}

@Composable
internal fun PointDetailTopicRow(
    label: String,
    status: String,
    isSelected: Boolean,
    showSelection: Boolean,
    divider: Boolean,
    isEnabled: Boolean,
    onClick: () -> Unit,
) {
    val colors = AppTheme.colors
    val dimensions = AppTheme.dimensions
    val typography = AppTheme.typography
    if (divider) Box(Modifier.fillMaxWidth().height(1.dp).background(colors.outline))
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = dimensions.minimumTouchTarget)
            .clickable(enabled = isEnabled, role = Role.Button, onClick = onClick)
            .semantics { selected = isSelected }
            .padding(vertical = dimensions.spacing.small),
        horizontalArrangement = Arrangement.spacedBy(dimensions.spacing.small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            val titleColor = when {
                !isEnabled -> colors.textDisabled
                showSelection && isSelected -> colors.primaryPressed
                else -> colors.textPrimary
            }
            BasicText(label, style = typography.button.copy(color = titleColor))
            BasicText(status, style = typography.bodySmall.copy(color = colors.textSecondary))
        }
        Image(
            painter = painterResource(Res.drawable.auth_back),
            contentDescription = null,
            colorFilter = ColorFilter.tint(colors.textSecondary),
            modifier = Modifier.size(dimensions.iconSize).rotate(180f),
        )
    }
}
