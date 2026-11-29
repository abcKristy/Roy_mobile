package com.example.roy.presentation.auth.success

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.roy.presentation.components.RoyActionButton
import com.example.roy.presentation.components.TertiaryButton
import com.example.roy.presentation.components.indicators.RoyLoadingIndicator
import com.example.roy.presentation.components.cards.RoyCard
import com.example.roy.presentation.theme.RoyTheme

private val SuccessSlot = 160.dp
// The supplied 640px canvas includes a 518px glow and a ~52px checkmark.
// Render at its authored scale; sizing the entire canvas to 160dp would shrink the mark to 13dp.
private val SuccessCanvas = 640.dp

@Composable
internal fun AuthSuccessView(
    viewState: AuthSuccessViewState,
    title: String,
    status: String,
    nearestTitle: String,
    nearbyTitle: String,
    loadingLabel: String,
    emptyTitle: String,
    emptyBody: String,
    retryLabel: String,
    unavailableTitle: String,
    unavailableBody: String,
    actionLabel: String,
    animationPainter: Painter?,
    eventHandler: (AuthSuccessViewEvent) -> Unit,
    modifier: Modifier = Modifier,
    nearestMeeting: AuthSuccessMeetingUi? = null,
    nearbyMeetings: List<AuthSuccessMeetingUi> = emptyList(),
    isLoadingMeetings: Boolean = false,
    hasMeetingsError: Boolean = false,
    sourceNote: String? = null,
    moreMeetingsNote: String? = null,
) {
    val colors = RoyTheme.colors
    val spacing = RoyTheme.dimensions.spacing
    val typography = RoyTheme.typography
    Column(modifier.fillMaxSize().background(colors.background).padding(horizontal = spacing.comfortable)) {
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(top = spacing.comfortable, bottom = spacing.large),
            verticalArrangement = Arrangement.spacedBy(spacing.compact),
        ) {
            BasicText(
                text = title,
                modifier = Modifier.fillMaxWidth().semantics { heading(); stateDescription = status; liveRegion = LiveRegionMode.Polite },
                style = typography.headingLarge.copy(color = colors.textPrimary),
            )
            Box(Modifier.fillMaxWidth().height(SuccessSlot), contentAlignment = Alignment.Center) {
                if (animationPainter != null) {
                    Image(
                        painter = animationPainter,
                        contentDescription = null,
                        modifier = Modifier.requiredSize(SuccessCanvas),
                    )
                }
            }
            sourceNote?.let {
                BasicText(text = it, style = typography.caption.copy(color = colors.textSecondary))
            }
            BasicText(
                text = nearestTitle,
                modifier = Modifier.semantics { heading() },
                style = typography.button.copy(color = colors.textPrimary),
            )
            when {
                isLoadingMeetings -> Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = spacing.medium)
                        .semantics(mergeDescendants = true) {
                            progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate
                            liveRegion = LiveRegionMode.Polite
                        },
                    horizontalArrangement = Arrangement.spacedBy(spacing.compact),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RoyLoadingIndicator(colors.textSecondary, Modifier.size(RoyTheme.dimensions.iconSize))
                    BasicText(text = loadingLabel, style = typography.bodySmall.copy(color = colors.textSecondary))
                }
                hasMeetingsError -> RoyCard(modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite }) {
                    BasicText(text = unavailableTitle, style = typography.button.copy(color = colors.textPrimary))
                    BasicText(text = unavailableBody, style = typography.bodySmall.copy(color = colors.textSecondary))
                    TertiaryButton(
                        label = retryLabel,
                        onClick = { eventHandler(AuthSuccessViewEvent.OnRetry) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                nearestMeeting == null -> RoyCard(modifier = Modifier.fillMaxWidth()) {
                    BasicText(text = emptyTitle, style = typography.button.copy(color = colors.textPrimary))
                    BasicText(text = emptyBody, style = typography.bodySmall.copy(color = colors.textSecondary))
                }
                else -> {
                    RoyCard(modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}) {
                        BasicText(text = nearestMeeting.title, style = typography.button.copy(color = colors.textPrimary))
                        nearestMeeting.details?.let {
                            BasicText(text = it, style = typography.bodySmall.copy(color = colors.textSecondary))
                        }
                    }
                    if (nearbyMeetings.isNotEmpty()) {
                        BasicText(
                            text = nearbyTitle,
                            modifier = Modifier.semantics { heading() },
                            style = typography.button.copy(color = colors.textPrimary),
                        )
                        nearbyMeetings.take(4).forEach { meeting ->
                            Column(
                                modifier = Modifier.fillMaxWidth()
                                    .background(colors.surface, RoundedCornerShape(RoyTheme.dimensions.radii.medium))
                                    .padding(spacing.compact).semantics(mergeDescendants = true) {},
                                verticalArrangement = Arrangement.spacedBy(spacing.extraSmall),
                            ) {
                                BasicText(text = meeting.title, style = typography.bodySmall.copy(color = colors.textPrimary))
                                meeting.details?.let {
                                    BasicText(text = it, style = typography.caption.copy(color = colors.textSecondary))
                                }
                            }
                        }
                    }
                    moreMeetingsNote?.let {
                        BasicText(text = it, style = typography.caption.copy(color = colors.textSecondary))
                    }
                }
            }
        }
        RoyActionButton(
            text = actionLabel,
            onClick = { eventHandler(AuthSuccessViewEvent.OnContinue) },
            modifier = Modifier.fillMaxWidth().padding(bottom = spacing.medium).heightIn(min = 56.dp),
            isEnabled = !viewState.hasContinued,
            isSubmitting = false,
            background = SolidColor(colors.primaryPressed),
            textColor = colors.textOnPrimary,
        )
    }
}
