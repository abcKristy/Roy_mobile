package com.example.roy.presentation.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.roy.presentation.components.RoyActionButton
import com.example.roy.presentation.components.cards.RoyCard
import com.example.roy.presentation.theme.RoyTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.*

@Composable
internal fun OnboardingView(viewState: OnboardingViewState, eventHandler: (OnboardingViewEvent) -> Unit) {
    val spacing = RoyTheme.dimensions.spacing
    val colors = RoyTheme.colors
    Column(
        Modifier.fillMaxSize().background(colors.background).safeDrawingPadding()
            .padding(horizontal = spacing.comfortable),
    ) {
        key(viewState.step) {
            Column(
                Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                    .padding(top = spacing.comfortable, bottom = spacing.large),
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    if (viewState.step > 0) {
                        Box(
                            Modifier.size(RoyTheme.dimensions.minimumTouchTarget)
                                .clickable(role = Role.Button) { eventHandler(OnboardingViewEvent.OnBack) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Image(painterResource(Res.drawable.auth_back), stringResource(Res.string.onboarding_back),
                                Modifier.size(RoyTheme.dimensions.iconSize), colorFilter = ColorFilter.tint(colors.textPrimary))
                        }
                    } else Spacer(Modifier.size(RoyTheme.dimensions.minimumTouchTarget))
                    Spacer(Modifier.weight(1f))
                    Box(Modifier.heightIn(min = RoyTheme.dimensions.minimumTouchTarget)
                        .clickable(role = Role.Button) { eventHandler(OnboardingViewEvent.OnSkip) }
                        .padding(start = spacing.small), contentAlignment = Alignment.CenterEnd) {
                        BasicText(stringResource(Res.string.onboarding_skip),
                            style = RoyTheme.typography.bodySmall.copy(color = colors.textSecondary))
                    }
                }
                val title = when (viewState.step) {
                    0 -> Res.string.onboarding_title_nearby
                    1 -> Res.string.onboarding_title_chat
                    else -> Res.string.onboarding_title_point
                }
                val body = when (viewState.step) {
                    0 -> Res.string.onboarding_body_nearby
                    1 -> Res.string.onboarding_body_chat
                    else -> Res.string.onboarding_body_point
                }
                Box(Modifier.fillMaxWidth().heightIn(min = 72.dp), contentAlignment = Alignment.CenterStart) {
                    BasicText(stringResource(title), style = RoyTheme.typography.headingLarge.copy(
                        color = colors.textPrimary, fontWeight = FontWeight.Bold),
                        modifier = Modifier.semantics { heading() })
                }
                Spacer(Modifier.height(spacing.compact))
                BasicText(stringResource(body), style = RoyTheme.typography.bodySmall.copy(
                    color = colors.textSecondary, fontSize = 15.sp), modifier = Modifier.heightIn(min = 40.dp))
                Spacer(Modifier.height(spacing.large))
                when (viewState.step) {
                    0 -> NearbyScene()
                    1 -> ChatScene()
                    else -> PointScene()
                }
            }
        }
        val stepLabel = stringResource(Res.string.onboarding_step, viewState.step + 1)
        Row(
            Modifier.fillMaxWidth().semantics(mergeDescendants = true) {
                contentDescription = stepLabel
                liveRegion = LiveRegionMode.Polite
            },
            horizontalArrangement = Arrangement.spacedBy(spacing.small, Alignment.CenterHorizontally),
        ) {
            repeat(3) { step ->
                Box(Modifier.size(width = if (step == viewState.step) spacing.large else spacing.small,
                    height = spacing.small).background(if (step == viewState.step) colors.pin else colors.textSecondary,
                    RoundedCornerShape(RoyTheme.dimensions.radii.pill)))
            }
        }
        Spacer(Modifier.height(spacing.comfortable))
        RoyActionButton(
            text = stringResource(if (viewState.step == 2) Res.string.onboarding_start else Res.string.onboarding_next),
            onClick = { eventHandler(OnboardingViewEvent.OnNext) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
            // The darker brand token preserves readable white labels at normal text sizes.
            isEnabled = true, isSubmitting = false, background = SolidColor(colors.primaryPressed), textColor = colors.textOnPrimary,
        )
        Spacer(Modifier.height(spacing.space48))
    }
}

@Composable
private fun Scene(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().background(RoyTheme.colors.surface,
        RoundedCornerShape(RoyTheme.dimensions.radii.extraLarge)).padding(RoyTheme.dimensions.spacing.medium),
        verticalArrangement = Arrangement.spacedBy(RoyTheme.dimensions.spacing.compact), content = content)
}

@Composable
private fun SceneTitle(text: String, modifier: Modifier = Modifier) {
    BasicText(text, modifier, style = RoyTheme.typography.body.copy(color = RoyTheme.colors.textPrimary,
        fontSize = 17.sp, lineHeight = 22.sp, fontWeight = FontWeight.Bold))
}

@Composable
private fun SceneBody(text: String) {
    BasicText(text, style = RoyTheme.typography.bodySmall.copy(color = RoyTheme.colors.textSecondary, lineHeight = 18.sp))
}

@Composable
private fun InfoCard(title: String, body: String) {
    Column(Modifier.fillMaxWidth().background(RoyTheme.colors.surface,
        RoundedCornerShape(RoyTheme.dimensions.radii.card)).padding(RoyTheme.dimensions.spacing.medium)
        .semantics(mergeDescendants = true) {},
        verticalArrangement = Arrangement.spacedBy(RoyTheme.dimensions.spacing.small)) {
        SceneTitle(title)
        SceneBody(body)
    }
}

@Composable
private fun NearbyScene() {
    Scene {
        Image(painterResource(Res.drawable.onboarding_map), contentDescription = null,
            modifier = Modifier.fillMaxWidth().aspectRatio(2f).clip(RoundedCornerShape(RoyTheme.dimensions.radii.large)),
            contentScale = ContentScale.Crop)
        RoyCard(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}) {
            SceneTitle(stringResource(Res.string.onboarding_today))
            SceneBody(stringResource(Res.string.onboarding_meeting))
        }
    }
    Spacer(Modifier.height(RoyTheme.dimensions.spacing.small))
    InfoCard(stringResource(Res.string.onboarding_people_title), stringResource(Res.string.onboarding_people_body))
}

@Composable
private fun ChatScene() {
    Scene {
        Column(Modifier.fillMaxWidth().heightIn(min = 170.dp)
            .background(RoyTheme.colors.background, RoundedCornerShape(RoyTheme.dimensions.radii.large))
            .padding(RoyTheme.dimensions.spacing.medium),
            verticalArrangement = Arrangement.spacedBy(RoyTheme.dimensions.spacing.small)) {
            ChatBubble(stringResource(Res.string.onboarding_message_first), false)
            ChatBubble(stringResource(Res.string.onboarding_message_second), true)
            ChatBubble(stringResource(Res.string.onboarding_message_third), false)
        }
    }
    Spacer(Modifier.height(RoyTheme.dimensions.spacing.compact))
    InfoCard(stringResource(Res.string.onboarding_chat_title), stringResource(Res.string.onboarding_chat_body))
}

@Composable
private fun ChatBubble(text: String, outgoing: Boolean) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (outgoing) Arrangement.End else Arrangement.Start) {
        BasicText(text, modifier = Modifier.widthIn(max = 280.dp)
            .background(if (outgoing) RoyTheme.colors.primaryPressed else RoyTheme.colors.surface,
                RoundedCornerShape(RoyTheme.dimensions.radii.button))
            .padding(horizontal = RoyTheme.dimensions.spacing.compact, vertical = RoyTheme.dimensions.spacing.small),
            style = RoyTheme.typography.caption.copy(fontWeight = FontWeight.Normal,
                color = if (outgoing) RoyTheme.colors.textOnPrimary else RoyTheme.colors.textPrimary))
    }
}

@Composable
private fun PointScene() {
    Scene {
        RoyCard(Modifier.fillMaxWidth().heightIn(min = 105.dp).semantics(mergeDescendants = true) {}) {
            BasicText(stringResource(Res.string.onboarding_point_title), style = RoyTheme.typography.body.copy(
                color = RoyTheme.colors.textPrimary, fontWeight = FontWeight.Bold, lineHeight = 20.sp))
            BasicText(stringResource(Res.string.onboarding_point_details), style = RoyTheme.typography.bodySmall.copy(
                color = RoyTheme.colors.textSecondary, fontSize = 13.sp, lineHeight = 17.sp))
            BasicText(stringResource(Res.string.onboarding_point_people), style = RoyTheme.typography.bodySmall.copy(
                color = RoyTheme.colors.textPrimary, fontSize = 13.sp, lineHeight = 17.sp))
        }
    }
    Spacer(Modifier.height(RoyTheme.dimensions.spacing.compact))
    InfoCard(stringResource(Res.string.onboarding_point_status), stringResource(Res.string.onboarding_point_capacity))
}
