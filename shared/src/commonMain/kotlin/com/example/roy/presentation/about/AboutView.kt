package com.example.roy.presentation.about

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.roy.presentation.components.ScreenBackButton
import com.example.roy.presentation.components.SecondaryButton
import com.example.roy.presentation.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.about_version
import roy.shared.generated.resources.startup_logo

internal data class AboutCopy(
    val title: String,
    val back: String,
    val appName: String,
    val versionUnavailable: String,
    val contact: String,
    val documents: String,
    val privacy: String,
    val terms: String,
    val mapData: String,
    val osmCredit: String,
    val retryPolicy: String,
    val openError: String,
)

@Composable
internal fun AboutView(state: AboutViewState, copy: AboutCopy, eventHandler: (AboutViewEvent) -> Unit) {
    val colors = AppTheme.colors
    val dimensions = AppTheme.dimensions
    val spacing = dimensions.spacing
    Column(Modifier.fillMaxSize().background(colors.background)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = spacing.comfortable, vertical = spacing.extraSmall),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ScreenBackButton({ eventHandler(AboutViewEvent.OnBack) }, copy.back)
            BasicText(
                text = copy.title,
                modifier = Modifier.weight(1f).semantics { heading() },
                style = AppTheme.typography.headingSmall.copy(
                    color = colors.textPrimary, textAlign = TextAlign.Center, fontWeight = FontWeight.SemiBold,
                ),
            )
            Spacer(Modifier.size(dimensions.minimumTouchTarget))
        }
        AboutDivider()
        Column(
            Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(spacing.comfortable),
            verticalArrangement = Arrangement.spacedBy(spacing.medium),
        ) {
            Column(
                Modifier.fillMaxWidth().padding(bottom = spacing.small),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(spacing.extraSmall),
            ) {
                Image(painterResource(Res.drawable.startup_logo), null, Modifier.size(88.dp))
                BasicText(copy.appName, style = AppTheme.typography.headingMedium.copy(color = colors.textPrimary))
                BasicText(
                    state.version?.let { stringResource(Res.string.about_version, it) } ?: copy.versionUnavailable,
                    style = AppTheme.typography.bodySmall.copy(color = colors.textSecondary, textAlign = TextAlign.Center),
                )
            }
            AboutCard {
                AboutLinkRow(copy.contact, AboutLink.Contact, eventHandler)
            }
            AboutCard(copy.documents) {
                AboutLinkRow(copy.privacy, AboutLink.Privacy, eventHandler, state.isPolicyAvailable)
                AboutDivider()
                AboutLinkRow(copy.terms, AboutLink.Terms, eventHandler, state.isPolicyAvailable)
                if (!state.isPolicyAvailable) {
                    SecondaryButton(
                        copy.retryPolicy,
                        { eventHandler(AboutViewEvent.OnRefreshPolicy) },
                        modifier = Modifier.fillMaxWidth().padding(spacing.medium),
                        isEnabled = !state.isPolicyRefreshing,
                    )
                }
            }
            AboutCard(copy.mapData) {
                AboutLinkRow("OpenFreeMap", AboutLink.OpenFreeMap, eventHandler)
                AboutDivider()
                AboutLinkRow("OpenMapTiles", AboutLink.OpenMapTiles, eventHandler)
                AboutDivider()
                AboutLinkRow(copy.osmCredit, AboutLink.OpenStreetMap, eventHandler, isSecondary = true)
            }
            if (state.hasOpenError) {
                BasicText(
                    copy.openError,
                    Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    style = AppTheme.typography.body.copy(color = colors.textSecondary),
                )
            }
        }
    }
}

@Composable
private fun AboutCard(title: String? = null, content: @Composable () -> Unit) {
    val colors = AppTheme.colors
    val dimensions = AppTheme.dimensions
    val shape = RoundedCornerShape(dimensions.radii.card)
    Column(Modifier.fillMaxWidth().clip(shape).background(colors.surface).border(1.dp, colors.outline, shape)) {
        if (title != null) {
            BasicText(
                title,
                Modifier.padding(dimensions.spacing.medium).semantics { heading() },
                style = AppTheme.typography.body.copy(color = colors.textPrimary, fontWeight = FontWeight.SemiBold),
            )
        }
        content()
    }
}

@Composable
private fun AboutDivider() {
    Spacer(Modifier.fillMaxWidth().height(1.dp).background(AppTheme.colors.outline))
}

@Composable
private fun AboutLinkRow(
    title: String,
    link: AboutLink,
    eventHandler: (AboutViewEvent) -> Unit,
    isEnabled: Boolean = true,
    isSecondary: Boolean = false,
) {
    val colors = AppTheme.colors
    val dimensions = AppTheme.dimensions
    Row(
        Modifier.fillMaxWidth().heightIn(min = dimensions.minimumTouchTarget)
            .clickable(enabled = isEnabled, role = Role.Button) { eventHandler(AboutViewEvent.OnLinkClicked(link)) }
            .padding(horizontal = dimensions.spacing.medium, vertical = dimensions.spacing.extraSmall),
        horizontalArrangement = Arrangement.spacedBy(dimensions.spacing.small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val style = if (isSecondary) AppTheme.typography.bodySmall else AppTheme.typography.body
        val labelColor = when {
            !isEnabled -> colors.textDisabled
            isSecondary -> colors.textSecondary
            else -> colors.textPrimary
        }
        BasicText(title, Modifier.weight(1f), style.copy(color = labelColor))
        val arrowColor = if (isEnabled) colors.primaryActionBackground else colors.textDisabled
        Canvas(Modifier.size(18.dp)) {
            val chevron = Path().apply {
                moveTo(size.width / 3, size.height / 5)
                lineTo(size.width * 2 / 3, size.height / 2)
                lineTo(size.width / 3, size.height * 4 / 5)
            }
            scale(scaleX = if (layoutDirection == LayoutDirection.Ltr) 1f else -1f, scaleY = 1f) {
                drawPath(chevron, arrowColor, style = Stroke(1.75.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
        }
    }
}
