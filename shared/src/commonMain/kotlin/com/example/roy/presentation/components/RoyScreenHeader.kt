package com.example.roy.presentation.components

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
import androidx.compose.ui.text.style.TextOverflow
import com.example.roy.presentation.theme.RoyTheme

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
            ScreenBackButton(
                onClick = onBack,
                contentDescription = requireNotNull(backLabel),
            )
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
