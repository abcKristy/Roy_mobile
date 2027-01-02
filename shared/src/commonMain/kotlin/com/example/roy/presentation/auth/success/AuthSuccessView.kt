package com.example.roy.presentation.auth.success

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.roy.presentation.components.PrimaryButton
import com.example.roy.presentation.components.TertiaryButton
import com.example.roy.presentation.components.cards.AppCard
import com.example.roy.presentation.components.feedback.LoadingMode
import com.example.roy.presentation.components.feedback.LoadingState
import com.example.roy.presentation.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.auth_success_centered_welcome

// Preserve the supplied animation; the compact badge crops its wide decorative glow.
// A 176dp canvas retains a ~14dp checkmark from the original 640px artwork.
private val HeaderAnimationCanvas = 176.dp
private val CenteredAnimationCanvas = 136.dp * 3
private val CenteredAnimationVisibleSize = 280.dp
private val CenteredLayoutMinimumHeight = 620.dp
private val PosterAccentWidth = 3.dp
private val DividerHeight = 1.dp
private val TwoColumnMinimumWidth = 320.dp
private const val TwoColumnMaximumFontScale = 1.3f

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
    if (nearestMeeting == null && !hasMeetingsError) {
        EmptyAuthSuccessView(
            status = status,
            emptyTitle = emptyTitle,
            emptyBody = emptyBody,
            loadingLabel = loadingLabel,
            actionLabel = actionLabel,
            animationPainter = animationPainter,
            isLoading = isLoadingMeetings,
            canContinue = !viewState.hasContinued,
            onContinue = { eventHandler(AuthSuccessViewEvent.OnContinue) },
            modifier = modifier,
        )
        return
    }

    val colors = AppTheme.colors
    val spacing = AppTheme.dimensions.spacing
    val typography = AppTheme.typography
    val timeColor = if (AppTheme.isDark) colors.pin else colors.primaryPressed
    Column(modifier.fillMaxSize().background(colors.background).padding(horizontal = spacing.comfortable)) {
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(top = spacing.large, bottom = spacing.large),
            verticalArrangement = Arrangement.spacedBy(spacing.extraLarge),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.large)) {
                val largeText = LocalDensity.current.fontScale > TwoColumnMaximumFontScale
                Column(
                    modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {
                        heading()
                        liveRegion = LiveRegionMode.Polite
                    },
                    verticalArrangement = Arrangement.spacedBy(spacing.small),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(spacing.compact),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier.size(AppTheme.dimensions.avatarMedium).clip(CircleShape)
                                .background(colors.pin.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (animationPainter != null) {
                                Image(animationPainter, contentDescription = null, modifier = Modifier.requiredSize(HeaderAnimationCanvas))
                            }
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(spacing.extraSmall)) {
                            BasicText(text = status, style = typography.bodySmall.copy(color = colors.textSecondary))
                            if (!largeText) BasicText(text = title, style = typography.headingSmall.copy(color = colors.textPrimary))
                        }
                    }
                    if (largeText) BasicText(text = title, style = typography.headingSmall.copy(color = colors.textPrimary))
                }
                PosterDivider()
            }
            Column(verticalArrangement = Arrangement.spacedBy(spacing.compact)) {
                BasicText(
                    text = nearestTitle,
                    modifier = Modifier.semantics { heading() },
                    style = typography.button.copy(color = colors.textPrimary),
                )
                sourceNote?.let {
                    BasicText(text = it, style = typography.bodySmall.copy(color = colors.textSecondary))
                }
                when {
                    isLoadingMeetings -> LoadingState(
                        mode = LoadingMode.Inline,
                        contentDescription = loadingLabel,
                        modifier = Modifier.fillMaxWidth().padding(vertical = spacing.medium)
                            .semantics { liveRegion = LiveRegionMode.Polite },
                    )
                    hasMeetingsError -> AppCard(modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite }) {
                        BasicText(text = unavailableTitle, style = typography.button.copy(color = colors.textPrimary))
                        BasicText(text = unavailableBody, style = typography.bodySmall.copy(color = colors.textSecondary))
                        TertiaryButton(
                            label = retryLabel,
                            onClick = { eventHandler(AuthSuccessViewEvent.OnRetry) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    nearestMeeting != null -> Row(
                        modifier = Modifier.fillMaxWidth().padding(top = spacing.medium)
                            .height(IntrinsicSize.Min).semantics(mergeDescendants = true) {},
                        horizontalArrangement = Arrangement.spacedBy(spacing.compact),
                    ) {
                        Box(Modifier.width(PosterAccentWidth).fillMaxHeight()
                            .background(timeColor, RoundedCornerShape(AppTheme.dimensions.radii.pill)))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(spacing.small),
                        ) {
                            BasicText(text = nearestMeeting.time, style = typography.body.copy(
                                color = timeColor, fontWeight = FontWeight.Medium))
                            BasicText(text = nearestMeeting.title, style = typography.headingSmall.copy(color = colors.textPrimary))
                            nearestMeeting.details?.let {
                                BasicText(text = it, style = typography.bodySmall.copy(color = colors.textSecondary))
                            }
                        }
                    }
                    else -> Unit
                }
            }
            if (!isLoadingMeetings && !hasMeetingsError && nearestMeeting != null) {
                if (nearbyMeetings.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.compact)) {
                        BasicText(
                            text = nearbyTitle,
                            modifier = Modifier.semantics { heading() },
                            style = typography.button.copy(color = colors.textPrimary),
                        )
                        val visibleMeetings = nearbyMeetings.take(4)
                        visibleMeetings.forEachIndexed { index, meeting ->
                            NearbyPosterRow(meeting)
                            if (index < visibleMeetings.lastIndex) PosterDivider()
                        }
                    }
                }
                moreMeetingsNote?.let {
                    BasicText(text = it, style = typography.caption.copy(color = colors.textSecondary))
                }
            }
        }
        PrimaryButton(
            text = actionLabel,
            onClick = { eventHandler(AuthSuccessViewEvent.OnContinue) },
            modifier = Modifier.fillMaxWidth().padding(bottom = spacing.medium).heightIn(min = 56.dp),
            isEnabled = !viewState.hasContinued,
            isSubmitting = false,
        )
    }
}

@Composable
private fun EmptyAuthSuccessView(
    status: String,
    emptyTitle: String,
    emptyBody: String,
    loadingLabel: String,
    actionLabel: String,
    animationPainter: Painter?,
    isLoading: Boolean,
    canContinue: Boolean,
    onContinue: () -> Unit,
    modifier: Modifier,
) {
    val colors = AppTheme.colors
    val spacing = AppTheme.dimensions.spacing
    val type = AppTheme.typography
    val density = LocalDensity.current
    val safeDrawing = WindowInsets.safeDrawing
    val centerOffset = with(density) {
        (safeDrawing.getBottom(density) - safeDrawing.getTop(density)).toDp() / 2
    }
    BoxWithConstraints(
        modifier.fillMaxSize().background(colors.background).safeDrawingPadding()
            .padding(horizontal = spacing.comfortable),
    ) {
        // The export has transparent margins. Reserve its visible peak rather than the whole canvas.
        val visibleSize = minOf(CenteredAnimationVisibleSize, maxWidth)
        val canvasSize = CenteredAnimationCanvas * (visibleSize / CenteredAnimationVisibleSize)
        val header: @Composable (Modifier) -> Unit = { headerModifier ->
            Column(
                headerModifier.fillMaxWidth().semantics(mergeDescendants = true) { heading() },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(spacing.extraSmall),
            ) {
                BasicText(status, style = type.bodySmall.copy(color = colors.textSecondary, textAlign = TextAlign.Center))
                BasicText(
                    stringResource(Res.string.auth_success_centered_welcome),
                    style = type.headingLarge.copy(color = colors.textPrimary, textAlign = TextAlign.Center),
                )
            }
        }
        val animation: @Composable (Modifier) -> Unit = { animationModifier ->
            Box(animationModifier.size(visibleSize), contentAlignment = Alignment.Center) {
                if (animationPainter != null) {
                    Image(animationPainter, contentDescription = null, modifier = Modifier.requiredSize(canvasSize))
                }
            }
        }
        val footer: @Composable (Modifier) -> Unit = { footerModifier ->
            Column(
                footerModifier.fillMaxWidth().padding(bottom = spacing.medium),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(spacing.extraLarge),
            ) {
                if (isLoading) {
                    LoadingState(LoadingMode.Inline, loadingLabel)
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(spacing.extraSmall),
                    ) {
                        BasicText(emptyTitle, style = type.button.copy(color = colors.textPrimary, textAlign = TextAlign.Center))
                        BasicText(emptyBody, style = type.bodySmall.copy(color = colors.textSecondary, textAlign = TextAlign.Center))
                    }
                }
                PrimaryButton(
                    text = actionLabel,
                    onClick = onContinue,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                    isEnabled = canContinue,
                )
            }
        }
        if (maxHeight >= CenteredLayoutMinimumHeight && density.fontScale <= TwoColumnMaximumFontScale) {
            header(Modifier.align(Alignment.TopCenter).padding(top = spacing.extraLarge))
            animation(Modifier.align(Alignment.Center).offset(y = centerOffset))
            footer(Modifier.align(Alignment.BottomCenter))
        } else {
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(top = spacing.large),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(spacing.medium),
            ) {
                header(Modifier)
                animation(Modifier)
                footer(Modifier)
            }
        }
    }
}

@Composable
private fun NearbyPosterRow(meeting: AuthSuccessMeetingUi) {
    val spacing = AppTheme.dimensions.spacing
    val typography = AppTheme.typography
    val colors = AppTheme.colors
    val fontScale = LocalDensity.current.fontScale
    BoxWithConstraints(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}) {
        if (maxWidth >= TwoColumnMinimumWidth && fontScale <= TwoColumnMaximumFontScale) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = spacing.small),
                horizontalArrangement = Arrangement.spacedBy(spacing.medium),
                verticalAlignment = Alignment.Top,
            ) {
                BasicText(
                    text = meeting.title,
                    modifier = Modifier.weight(1f),
                    style = typography.body.copy(color = colors.textPrimary),
                )
                BasicText(
                    text = meeting.time,
                    modifier = Modifier.weight(1f),
                    style = typography.bodySmall.copy(color = colors.textSecondary, textAlign = TextAlign.End),
                )
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = spacing.small),
                verticalArrangement = Arrangement.spacedBy(spacing.extraSmall),
            ) {
                BasicText(text = meeting.title, style = typography.body.copy(color = colors.textPrimary))
                BasicText(text = meeting.time, style = typography.bodySmall.copy(color = colors.textSecondary))
            }
        }
    }
}

@Composable
private fun PosterDivider() {
    Box(Modifier.fillMaxWidth().height(DividerHeight).background(AppTheme.colors.outline))
}
