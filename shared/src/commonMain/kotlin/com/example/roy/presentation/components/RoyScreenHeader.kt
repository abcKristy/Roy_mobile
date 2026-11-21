package com.example.roy.presentation.components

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
import androidx.compose.ui.text.style.TextOverflow
import com.example.roy.presentation.theme.RoyTheme
import org.jetbrains.compose.resources.painterResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.auth_back

/** A wrapping title and a back target that remain usable with enlarged text. */
@Composable
internal fun RoyScreenHeader(
    title: String,
    onBack: (() -> Unit)? = null,
    backLabel: String? = null,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    isCompact: Boolean = false,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val dimensions = RoyTheme.dimensions
    Row(
        modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimensions.spacing.small),
    ) {
        if (onBack != null) {
            Box(
                Modifier.size(dimensions.minimumTouchTarget)
                    .clickable(role = Role.Button, onClick = onBack),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painterResource(Res.drawable.auth_back),
                    contentDescription = requireNotNull(backLabel),
                    modifier = Modifier.size(dimensions.iconSize),
                    colorFilter = ColorFilter.tint(RoyTheme.colors.textPrimary),
                )
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(dimensions.spacing.extraSmall)) {
            BasicText(
                title,
                Modifier.semantics { heading() },
                style = (if (isCompact) RoyTheme.typography.headingSmall else RoyTheme.typography.headingLarge)
                    .copy(color = RoyTheme.colors.textPrimary),
                maxLines = if (isCompact) 2 else Int.MAX_VALUE,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle != null) BasicText(
                subtitle,
                style = RoyTheme.typography.bodySmall.copy(color = RoyTheme.colors.textSecondary),
                maxLines = if (isCompact) 2 else Int.MAX_VALUE,
                overflow = TextOverflow.Ellipsis,
            )
        }
        actions()
    }
}
