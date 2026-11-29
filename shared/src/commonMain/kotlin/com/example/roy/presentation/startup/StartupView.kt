package com.example.roy.presentation.startup

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.roy.presentation.theme.RoyTheme
import androidx.compose.ui.graphics.painter.Painter
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.startup_logo
import org.jetbrains.compose.resources.painterResource

private val LogoSlot = 88.dp
// The supplied 180px canvas has ~110px of artwork; preserve the Figma 62.53dp mark.
private val AnimationCanvas = (180f * 62.53f / 110f).dp

@Composable
internal fun StartupView(
    title: String,
    tagline: String,
    subtitle: String,
    loadingDescription: String,
    modifier: Modifier = Modifier,
    logoPainter: Painter? = null,
) {
    val colors = RoyTheme.colors
    val typography = RoyTheme.typography
    val spacing = RoyTheme.dimensions.spacing
    BoxWithConstraints(
        modifier = modifier.fillMaxSize().background(colors.background)
            .safeDrawingPadding()
            .padding(start = spacing.comfortable, end = spacing.comfortable,
                top = spacing.comfortable, bottom = spacing.medium),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                .heightIn(min = maxHeight)
                .semantics(mergeDescendants = true) {
                    stateDescription = loadingDescription
                    progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing.compact, Alignment.CenterVertically),
        ) {
            StartupLogo(logoPainter)
            BasicText(
                text = title,
                modifier = Modifier.fillMaxWidth(),
                style = typography.display.copy(color = colors.textPrimary, textAlign = TextAlign.Center,
                    fontSize = 42.sp, lineHeight = 55.sp, fontWeight = FontWeight.Bold),
            )
            BasicText(
                text = tagline,
                modifier = Modifier.fillMaxWidth(),
                style = typography.headingSmall.copy(color = colors.textPrimary, textAlign = TextAlign.Center,
                    fontSize = 18.sp, lineHeight = 23.sp, fontWeight = FontWeight.Bold),
            )
            BasicText(
                text = subtitle,
                modifier = Modifier.fillMaxWidth(),
                style = typography.bodySmall.copy(color = colors.textSecondary, textAlign = TextAlign.Center,
                    fontSize = 15.sp),
            )
        }
    }
}

@Composable
private fun StartupLogo(painter: Painter?) {
    Box(Modifier.size(LogoSlot), contentAlignment = Alignment.Center) {
        if (painter == null) {
            Image(
                painter = painterResource(Res.drawable.startup_logo),
                contentDescription = null,
                modifier = Modifier.size(LogoSlot),
            )
        } else {
            Image(painter = painter, contentDescription = null, modifier = Modifier.requiredSize(AnimationCanvas))
        }
    }
}
