package com.example.roy.presentation.points.detail

import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import com.example.roy.presentation.components.AppHeaderFormat
import com.example.roy.presentation.components.AppHeaderActionPlacement
import com.example.roy.presentation.components.AppScreenHeader

@Composable
internal fun PointDetailHeader(
    title: String,
    backLabel: String,
    isEnabled: Boolean,
    onBack: () -> Unit,
    subtitle: String? = null,
    actions: @Composable RowScope.() -> Unit = {},
    format: AppHeaderFormat = AppHeaderFormat.Screen,
    actionPlacement: AppHeaderActionPlacement = AppHeaderActionPlacement.Inline,
) {
    AppScreenHeader(
        title = title,
        onBack = onBack,
        backLabel = backLabel,
        subtitle = subtitle?.takeIf { it.isNotBlank() },
        actions = actions,
        format = format,
        isBackEnabled = isEnabled,
        actionPlacement = actionPlacement,
    )
}
