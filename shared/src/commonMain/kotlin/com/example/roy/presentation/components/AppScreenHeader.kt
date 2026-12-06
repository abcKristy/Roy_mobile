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
import com.example.roy.presentation.theme.AppTheme

/** A wrapping title and a back target that remain usable with enlarged text. */
@Composable
internal fun AppScreenHeader(
    title: String,
    onBack: (() -> Unit)? = null,
    backLabel: String? = null,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    isCompact: Boolean = false,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val dimensions = AppTheme.dimensions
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
                style = (if (isCompact) AppTheme.typography.headingSmall else AppTheme.typography.headingLarge)
                    .copy(color = AppTheme.colors.textPrimary),
                maxLines = if (isCompact) 2 else Int.MAX_VALUE,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle != null) BasicText(
                subtitle,
                style = AppTheme.typography.bodySmall.copy(color = AppTheme.colors.textSecondary),
                maxLines = if (isCompact) 2 else Int.MAX_VALUE,
                overflow = TextOverflow.Ellipsis,
            )
        }
        actions()
    }
}
