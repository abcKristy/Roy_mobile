package com.example.roy.presentation.components.feedback

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.feedback_loading_title
import roy.shared.generated.resources.feedback_loading_subtitle
import com.example.roy.presentation.components.indicators.AppLoadingIndicator
import com.example.roy.presentation.theme.AppTheme

enum class LoadingMode { Inline, Fullscreen }

@Composable
fun LoadingState(
    mode: LoadingMode,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val typography = AppTheme.typography
    val dimensions = AppTheme.dimensions
    val semantics = Modifier.clearAndSetSemantics {
        this.contentDescription = contentDescription
        progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate
    }
    when (mode) {
        LoadingMode.Inline -> Row(
            modifier = modifier.then(semantics),
            horizontalArrangement = Arrangement.spacedBy(dimensions.spacing.small),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppLoadingIndicator(colors.primaryGradient.start, Modifier.size(dimensions.spacing.medium))
            BasicText(contentDescription, style = typography.bodySmall.copy(color = colors.textPrimary))
        }
        LoadingMode.Fullscreen -> BoxWithConstraints(
            modifier = modifier.fillMaxSize().background(colors.background).safeDrawingPadding()
                .padding(dimensions.spacing.comfortable),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                    .heightIn(min = maxHeight).then(semantics),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(dimensions.spacing.comfortable, Alignment.CenterVertically),
            ) {
                FeedbackAnimation(isError = false)
                BasicText(
                    text = stringResource(Res.string.feedback_loading_title),
                    modifier = Modifier.fillMaxWidth(),
                    style = typography.headingLarge.copy(color = colors.textPrimary, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),
                )
                BasicText(
                    text = stringResource(Res.string.feedback_loading_subtitle),
                    modifier = Modifier.fillMaxWidth(),
                    style = typography.bodySmall.copy(color = colors.textSecondary, fontSize = 15.sp, textAlign = TextAlign.Center),
                )
            }
        }
    }
}
