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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.roy.domain.location.LocationPermission
import com.example.roy.push.PushAuthorization
import com.example.roy.presentation.components.SecondaryButton
import com.example.roy.presentation.components.PrimaryButton
import com.example.roy.presentation.components.ScreenBackButton
import com.example.roy.presentation.components.cards.AppCard
import com.example.roy.presentation.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.*

@Composable
internal fun OnboardingView(viewState: OnboardingViewState, eventHandler: (OnboardingViewEvent) -> Unit) {
    val spacing = AppTheme.dimensions.spacing
    val colors = AppTheme.colors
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
                        ScreenBackButton(
                            onClick = { eventHandler(OnboardingViewEvent.OnBack) },
                            contentDescription = stringResource(Res.string.onboarding_back),
                            isEnabled = !viewState.isPermissionRequesting,
                        )
                    } else Spacer(Modifier.size(AppTheme.dimensions.minimumTouchTarget))
                    Spacer(Modifier.weight(1f))
                    Box(Modifier.heightIn(min = AppTheme.dimensions.minimumTouchTarget)
                        .clickable(enabled = !viewState.isPermissionRequesting, role = Role.Button) { eventHandler(OnboardingViewEvent.OnSkip) }
                        .padding(start = spacing.small), contentAlignment = Alignment.CenterEnd) {
                        BasicText(stringResource(if (viewState.step == 3) Res.string.onboarding_permissions_later else Res.string.onboarding_skip),
                            style = AppTheme.typography.bodySmall.copy(color = colors.textSecondary))
                    }
                }
                val title = when (viewState.step) {
                    0 -> Res.string.onboarding_title_nearby
                    1 -> Res.string.onboarding_title_chat
                    2 -> Res.string.onboarding_title_point
                    else -> Res.string.onboarding_permissions_title
                }
                val body = when (viewState.step) {
                    0 -> Res.string.onboarding_body_nearby
                    1 -> Res.string.onboarding_body_chat
                    2 -> Res.string.onboarding_body_point
                    else -> Res.string.onboarding_permissions_body
                }
                Box(Modifier.fillMaxWidth().heightIn(min = 72.dp), contentAlignment = Alignment.CenterStart) {
                    BasicText(stringResource(title), style = AppTheme.typography.headingLarge.copy(
                        color = colors.textPrimary, fontWeight = FontWeight.Bold),
                        modifier = Modifier.semantics { heading() })
                }
                Spacer(Modifier.height(spacing.compact))
                BasicText(stringResource(body), style = AppTheme.typography.bodySmall.copy(
                    color = colors.textSecondary, fontSize = 15.sp), modifier = Modifier.heightIn(min = 40.dp))
                Spacer(Modifier.height(spacing.large))
                when (viewState.step) {
                    0 -> NearbyScene()
                    1 -> ChatScene()
                    2 -> PointScene()
                    else -> PermissionChoices(viewState, eventHandler)
                }
            }
        }
        val stepLabel = stringResource(Res.string.onboarding_permissions_step, viewState.step + 1)
        Row(
            Modifier.fillMaxWidth().semantics(mergeDescendants = true) {
                contentDescription = stepLabel
                liveRegion = LiveRegionMode.Polite
            },
            horizontalArrangement = Arrangement.spacedBy(spacing.small, Alignment.CenterHorizontally),
        ) {
            repeat(4) { step ->
                Box(Modifier.size(width = if (step == viewState.step) spacing.large else spacing.small,
                    height = spacing.small).background(if (step == viewState.step) colors.pin else colors.textSecondary,
                    RoundedCornerShape(AppTheme.dimensions.radii.pill)))
            }
        }
        Spacer(Modifier.height(spacing.comfortable))
        PrimaryButton(
            text = stringResource(if (viewState.step == 3) Res.string.onboarding_start else Res.string.onboarding_next),
            onClick = { eventHandler(OnboardingViewEvent.OnNext) },
            isEnabled = !viewState.isPermissionRequesting,
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
        )
        Spacer(Modifier.height(spacing.compact))
    }
}

@Composable
private fun Scene(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().background(AppTheme.colors.surface,
        RoundedCornerShape(AppTheme.dimensions.radii.extraLarge)).padding(AppTheme.dimensions.spacing.medium),
        verticalArrangement = Arrangement.spacedBy(AppTheme.dimensions.spacing.compact), content = content)
}

@Composable
private fun SceneTitle(text: String, modifier: Modifier = Modifier) {
    BasicText(text, modifier, style = AppTheme.typography.body.copy(color = AppTheme.colors.textPrimary,
        fontSize = 17.sp, lineHeight = 22.sp, fontWeight = FontWeight.Bold))
}

@Composable
private fun SceneBody(text: String) {
    BasicText(text, style = AppTheme.typography.bodySmall.copy(color = AppTheme.colors.textSecondary, lineHeight = 18.sp))
}

@Composable
private fun InfoCard(title: String, body: String) {
    Column(Modifier.fillMaxWidth().background(AppTheme.colors.surface,
        RoundedCornerShape(AppTheme.dimensions.radii.card)).padding(AppTheme.dimensions.spacing.medium)
        .semantics(mergeDescendants = true) {},
        verticalArrangement = Arrangement.spacedBy(AppTheme.dimensions.spacing.small)) {
        SceneTitle(title)
        SceneBody(body)
    }
}

@Composable
private fun NearbyScene() {
    Scene {
        Image(painterResource(Res.drawable.onboarding_map), contentDescription = null,
            modifier = Modifier.fillMaxWidth().aspectRatio(2f).clip(RoundedCornerShape(AppTheme.dimensions.radii.large)),
            contentScale = ContentScale.Crop)
        AppCard(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}) {
            SceneTitle(stringResource(Res.string.onboarding_today))
            SceneBody(stringResource(Res.string.onboarding_meeting))
        }
    }
    Spacer(Modifier.height(AppTheme.dimensions.spacing.small))
    InfoCard(stringResource(Res.string.onboarding_people_title), stringResource(Res.string.onboarding_people_body))
}

@Composable
private fun ChatScene() {
    Scene {
        Column(Modifier.fillMaxWidth().heightIn(min = 170.dp)
            .background(AppTheme.colors.background, RoundedCornerShape(AppTheme.dimensions.radii.large))
            .padding(AppTheme.dimensions.spacing.medium),
            verticalArrangement = Arrangement.spacedBy(AppTheme.dimensions.spacing.small)) {
            ChatBubble(stringResource(Res.string.onboarding_message_first), false)
            ChatBubble(stringResource(Res.string.onboarding_message_second), true)
            ChatBubble(stringResource(Res.string.onboarding_message_third), false)
        }
    }
    Spacer(Modifier.height(AppTheme.dimensions.spacing.compact))
    InfoCard(stringResource(Res.string.onboarding_chat_title), stringResource(Res.string.onboarding_chat_body))
}

@Composable
private fun ChatBubble(text: String, outgoing: Boolean) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (outgoing) Arrangement.End else Arrangement.Start) {
        BasicText(text, modifier = Modifier.widthIn(max = 280.dp)
            .background(if (outgoing) AppTheme.colors.primaryPressed else AppTheme.colors.surface,
                RoundedCornerShape(AppTheme.dimensions.radii.button))
            .padding(horizontal = AppTheme.dimensions.spacing.compact, vertical = AppTheme.dimensions.spacing.small),
            style = AppTheme.typography.caption.copy(fontWeight = FontWeight.Normal,
                color = if (outgoing) AppTheme.colors.textOnPrimary else AppTheme.colors.textPrimary))
    }
}

@Composable
private fun PointScene() {
    Scene {
        AppCard(Modifier.fillMaxWidth().heightIn(min = 105.dp).semantics(mergeDescendants = true) {}) {
            BasicText(stringResource(Res.string.onboarding_point_title), style = AppTheme.typography.body.copy(
                color = AppTheme.colors.textPrimary, fontWeight = FontWeight.Bold, lineHeight = 20.sp))
            BasicText(stringResource(Res.string.onboarding_point_details), style = AppTheme.typography.bodySmall.copy(
                color = AppTheme.colors.textSecondary, fontSize = 13.sp, lineHeight = 17.sp))
            BasicText(stringResource(Res.string.onboarding_point_people), style = AppTheme.typography.bodySmall.copy(
                color = AppTheme.colors.textPrimary, fontSize = 13.sp, lineHeight = 17.sp))
        }
    }
    Spacer(Modifier.height(AppTheme.dimensions.spacing.compact))
    InfoCard(stringResource(Res.string.onboarding_point_status), stringResource(Res.string.onboarding_point_capacity))
}


@Composable
private fun PermissionChoices(state: OnboardingViewState, eventHandler: (OnboardingViewEvent) -> Unit) {
    val locationStatus = when (state.locationPermission) {
        LocationPermission.NotAsked -> Res.string.onboarding_permissions_location_body
        LocationPermission.Allowed -> Res.string.onboarding_permissions_location_allowed
        LocationPermission.Denied, LocationPermission.Restricted -> Res.string.onboarding_permissions_location_denied
        LocationPermission.Unavailable -> Res.string.onboarding_permissions_location_unavailable
    }
    val pushStatus = when (state.pushAuthorization) {
        PushAuthorization.NotAsked -> Res.string.onboarding_permissions_push_body
        PushAuthorization.Allowed -> Res.string.onboarding_permissions_push_allowed
        PushAuthorization.Denied -> Res.string.onboarding_permissions_push_denied
        null -> Res.string.onboarding_permissions_push_unavailable
    }
    SceneTitle(stringResource(Res.string.onboarding_permissions_location_title))
    Spacer(Modifier.height(AppTheme.dimensions.spacing.small))
    SceneBody(stringResource(locationStatus))
    Spacer(Modifier.height(AppTheme.dimensions.spacing.compact))
    SecondaryButton(
        text = stringResource(when (state.locationPermission) {
            LocationPermission.NotAsked -> Res.string.onboarding_permissions_allow_location
            LocationPermission.Allowed -> Res.string.onboarding_permissions_allowed
            else -> Res.string.onboarding_permissions_settings
        }),
        onClick = { eventHandler(OnboardingViewEvent.OnLocationPermission) },
        isEnabled = !state.isPermissionRequesting && state.locationPermission != LocationPermission.Allowed,
        modifier = Modifier.fillMaxWidth(),
    )
    Spacer(Modifier.height(AppTheme.dimensions.spacing.large))
    SceneTitle(stringResource(Res.string.onboarding_permissions_push_title))
    Spacer(Modifier.height(AppTheme.dimensions.spacing.small))
    SceneBody(stringResource(pushStatus))
    Spacer(Modifier.height(AppTheme.dimensions.spacing.compact))
    SecondaryButton(
        text = stringResource(when (state.pushAuthorization) {
            PushAuthorization.Denied -> Res.string.onboarding_permissions_settings
            PushAuthorization.Allowed -> Res.string.onboarding_permissions_allowed
            else -> Res.string.onboarding_permissions_allow_push
        }),
        onClick = { eventHandler(OnboardingViewEvent.OnPushPermission) },
        isEnabled = !state.isPermissionRequesting && state.pushAuthorization != null &&
            state.pushAuthorization != PushAuthorization.Allowed,
        modifier = Modifier.fillMaxWidth(),
    )
}
