package com.example.roy.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.example.roy.presentation.theme.AppTheme

internal enum class AppHeaderFormat { Screen, Sheet, Dialog }
internal enum class AppHeaderActionPlacement { Inline, Below }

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
    format: AppHeaderFormat = AppHeaderFormat.Screen,
    isBackEnabled: Boolean = true,
    actionPlacement: AppHeaderActionPlacement = AppHeaderActionPlacement.Inline,
    isSubtitleInline: Boolean = false,
    titleFontWeight: FontWeight? = null,
) {
    val dimensions = AppTheme.dimensions
    val titleStyle = when {
        isCompact || format == AppHeaderFormat.Dialog -> AppTheme.typography.headingSmall
        format == AppHeaderFormat.Sheet -> AppTheme.typography.headingMedium
        else -> AppTheme.typography.headingLarge
    }
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(dimensions.spacing.extraSmall)) {
        Row(
            Modifier.fillMaxWidth().then(
                if (format != AppHeaderFormat.Dialog) Modifier.heightIn(min = dimensions.minimumTouchTarget) else Modifier,
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensions.spacing.small),
        ) {
            if (onBack != null) {
                ScreenBackButton(
                    onClick = onBack,
                    contentDescription = requireNotNull(backLabel),
                    isEnabled = isBackEnabled,
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(dimensions.spacing.extraSmall),
            ) {
                BasicText(
                    title,
                    Modifier.semantics { heading() },
                    style = titleStyle.copy(
                        color = AppTheme.colors.textPrimary,
                        fontWeight = titleFontWeight ?: titleStyle.fontWeight,
                    ),
                    maxLines = if (isCompact) 2 else Int.MAX_VALUE,
                    overflow = TextOverflow.Ellipsis,
                )
                if (isSubtitleInline && subtitle != null) HeaderSubtitle(subtitle, isCompact)
            }
            if (actionPlacement == AppHeaderActionPlacement.Inline) actions()
        }
        if (!isSubtitleInline && subtitle != null) {
            HeaderSubtitle(
                subtitle,
                isCompact,
                modifier = if (onBack != null) Modifier.padding(start = dimensions.minimumTouchTarget + dimensions.spacing.small) else Modifier,
            )
        }
        if (actionPlacement == AppHeaderActionPlacement.Below) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
                content = actions,
            )
        }
    }
}

@Composable
private fun HeaderSubtitle(subtitle: String, isCompact: Boolean, modifier: Modifier = Modifier) {
    BasicText(
        subtitle,
        modifier = modifier,
        style = AppTheme.typography.bodySmall.copy(color = AppTheme.colors.textSecondary),
        maxLines = if (isCompact) 2 else Int.MAX_VALUE,
        overflow = TextOverflow.Ellipsis,
    )
}
