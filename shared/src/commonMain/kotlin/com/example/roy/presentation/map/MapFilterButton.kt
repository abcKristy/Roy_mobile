package com.example.roy.presentation.map

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.example.roy.presentation.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.map_filter
import roy.shared.generated.resources.map_filter_active
import roy.shared.generated.resources.map_filter_inactive
import roy.shared.generated.resources.map_filter_short

@Composable
internal fun MapFilterButton(isActive: Boolean, onClick: () -> Unit) {
    val label = stringResource(Res.string.map_filter_short)
    val description = stringResource(if (isActive) Res.string.map_filter_active else Res.string.map_filter_inactive)
    Box(
        modifier = Modifier.size(AppTheme.dimensions.minimumTouchTarget)
            // Explicit map design: white circular surface and black glyph in both themes.
            .clip(CircleShape)
            .background(Color.White, CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics {
                contentDescription = label
                stateDescription = description
            },
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(Res.drawable.map_filter),
            contentDescription = null,
            modifier = Modifier.size(AppTheme.dimensions.iconSize),
            colorFilter = ColorFilter.tint(Color.Black),
        )
        if (isActive) {
            Box(
                Modifier.align(Alignment.TopEnd).padding(AppTheme.dimensions.spacing.small)
                    .size(8.dp).background(AppTheme.colors.primaryActionBackground, CircleShape),
            )
        }
    }
}
