package com.example.roy.presentation.points.detail

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.example.roy.presentation.theme.RoyTheme
import org.jetbrains.compose.resources.painterResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.auth_back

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
        Box(
            Modifier.size(RoyTheme.dimensions.minimumTouchTarget)
                .clickable(enabled = isEnabled, role = Role.Button, onClick = onBack),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(Res.drawable.auth_back),
                contentDescription = backLabel,
                colorFilter = ColorFilter.tint(RoyTheme.colors.textPrimary),
                modifier = Modifier.size(RoyTheme.dimensions.iconSize),
            )
        }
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