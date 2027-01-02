package com.example.roy.presentation.components.feedback

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.roy.presentation.components.AppActionButton
import com.example.roy.presentation.components.PrimaryButton
import com.example.roy.presentation.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.feedback_error_title
import roy.shared.generated.resources.feedback_retry

enum class ErrorMode { Inline, Fullscreen }

@Composable
fun ErrorState(
    safeMessage: String,
    isRetryEnabled: Boolean,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    mode: ErrorMode = ErrorMode.Inline,
) {
    if (mode == ErrorMode.Fullscreen) {
        FullscreenError(safeMessage, isRetryEnabled, onRetry, modifier)
        return
    }
    val colors = AppTheme.colors
    val typography = AppTheme.typography
    val spacing = AppTheme.dimensions.spacing
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = spacing.comfortable),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.medium),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing.extraSmall),
        ) {
            BasicText(
                text = stringResource(Res.string.feedback_error_title),
                modifier = Modifier.semantics { heading() },
                style = typography.headingMedium.copy(color = colors.textPrimary, textAlign = TextAlign.Center),
            )
            BasicText(
                text = safeMessage,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                style = typography.body.copy(color = colors.textSecondary, textAlign = TextAlign.Center),
            )
        }
        PrimaryButton(
            text = stringResource(Res.string.feedback_retry),
            onClick = onRetry,
            isEnabled = isRetryEnabled,
        )
    }
}

@Composable
private fun FullscreenError(
    safeMessage: String,
    isRetryEnabled: Boolean,
    onRetry: () -> Unit,
    modifier: Modifier,
) {
    val colors = AppTheme.colors
    val typography = AppTheme.typography
    val spacing = AppTheme.dimensions.spacing
    Column(modifier.fillMaxSize().background(colors.background).safeDrawingPadding()) {
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            val viewportHeight = maxHeight
            val isCompact = viewportHeight < 560.dp || LocalDensity.current.fontScale > 1.3f
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                    .heightIn(min = viewportHeight).padding(horizontal = spacing.comfortable, vertical = spacing.medium),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = if (isCompact) Arrangement.Center else Arrangement.Top,
            ) {
                if (!isCompact) Spacer(Modifier.height(viewportHeight * 0.32f))
                FeedbackAnimation(isError = true, isCompact = isCompact)
                Spacer(Modifier.height(if (isCompact) spacing.medium else spacing.space64 + spacing.large))
                BasicText(
                    text = stringResource(Res.string.feedback_error_title),
                    modifier = Modifier.fillMaxWidth().semantics { heading() },
                    style = typography.headingLarge.copy(color = colors.textPrimary, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),
                )
                BasicText(
                    text = safeMessage,
                    modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
                    style = typography.bodySmall.copy(color = colors.textSecondary, fontSize = 15.sp, textAlign = TextAlign.Center),
                )
            }
        }
        AppActionButton(
            text = stringResource(Res.string.feedback_retry),
            onClick = onRetry,
            modifier = Modifier.fillMaxWidth().padding(
                start = spacing.comfortable,
                end = spacing.comfortable,
                bottom = spacing.large,
            ),
            isEnabled = isRetryEnabled,
            isSubmitting = false,
            background = SolidColor(if (isRetryEnabled) colors.pin else colors.disabledActionBackground),
            textColor = colors.textOnPrimary,
        )
    }
}
