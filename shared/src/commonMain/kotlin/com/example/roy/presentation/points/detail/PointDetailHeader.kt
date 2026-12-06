package com.example.roy.presentation.points.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.example.roy.presentation.components.ScreenBackButton
import com.example.roy.presentation.theme.RoyTheme

@Composable
internal fun PointDetailHeader(
    title: String,
    backLabel: String,
    isEnabled: Boolean,
    onBack: () -> Unit,
    subtitle: String? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val spacing = RoyTheme.dimensions.spacing
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(spacing.extraSmall)) {
        ScreenBackButton(
            onClick = onBack,
            contentDescription = backLabel,
            isEnabled = isEnabled,
        )
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            BasicText(
                title,
                Modifier.weight(1f).semantics { heading() },
                style = RoyTheme.typography.headingLarge.copy(color = RoyTheme.colors.textPrimary),
            )
            actions()
        }
        subtitle?.takeIf { it.isNotBlank() }?.let {
            BasicText(it, style = RoyTheme.typography.bodySmall.copy(color = RoyTheme.colors.textSecondary))
        }
    }
}