package com.example.roy.presentation.auth.registrationSuccess

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.roy.presentation.components.RoyActionButton
import com.example.roy.presentation.theme.RoyTheme
import kotlinx.coroutines.currentCoroutineContext
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.auth_back
import roy.shared.generated.resources.registration_success_back
import roy.shared.generated.resources.registration_success_continue
import roy.shared.generated.resources.registration_success_mark
import roy.shared.generated.resources.registration_success_next_body
import roy.shared.generated.resources.registration_success_next_title
import roy.shared.generated.resources.registration_success_open_map
import roy.shared.generated.resources.registration_success_birth_date
import roy.shared.generated.resources.registration_success_phone_and_birth_date
import roy.shared.generated.resources.registration_success_phone
import roy.shared.generated.resources.registration_success_profile
import roy.shared.generated.resources.registration_success_protected_body
import roy.shared.generated.resources.registration_success_title
import roy.shared.generated.resources.registration_success_welcome
import roy.shared.generated.resources.registration_success_welcome_generic

/** The auth shell owns system insets; only this screen's content is scrollable. */
@Composable
internal fun RegistrationSuccessView(
    viewState: RegistrationSuccessViewState,
    eventHandler: (RegistrationSuccessViewEvent) -> Unit,
) {
    val dimensions = RoyTheme.dimensions
    val spacing = dimensions.spacing
    val colors = RoyTheme.colors
    val density = LocalDensity.current
    var headerHeight by remember { mutableIntStateOf(0) }

    Column(
        Modifier.fillMaxSize().background(colors.background)
            .padding(horizontal = spacing.comfortable)
            .padding(top = spacing.comfortable, bottom = spacing.medium),
    ) {
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            val illustrationHeight = (maxHeight - with(density) { headerHeight.toDp() })
                .coerceAtLeast(spacing.space64 * 2)
            val illustrationSize = (maxWidth + spacing.comfortable * 2) * SuccessIllustrationWidthRatio
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                Column(
                    Modifier.fillMaxWidth().onSizeChanged { headerHeight = it.height },
                    verticalArrangement = Arrangement.spacedBy(spacing.compact),
                ) {
                    // A full-height slot keeps the 48dp back target inside the scroll viewport.
                    Box(Modifier.fillMaxWidth().height(dimensions.minimumTouchTarget)) {
                        Box(
                            Modifier.requiredSize(dimensions.minimumTouchTarget)
                                .clickable(enabled = !viewState.isContinuing, role = Role.Button) {
                                    eventHandler(RegistrationSuccessViewEvent.OnBack)
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Image(
                                painter = painterResource(Res.drawable.auth_back),
                                contentDescription = stringResource(Res.string.registration_success_back),
                                modifier = Modifier.size(dimensions.iconSize),
                                colorFilter = ColorFilter.tint(colors.textPrimary),
                            )
                        }
                    }
                    BasicText(
                        text = stringResource(Res.string.registration_success_title),
                        modifier = Modifier.semantics {
                            heading()
                            liveRegion = LiveRegionMode.Polite
                        },
                        style = RoyTheme.typography.headingLarge.copy(color = colors.textPrimary),
                    )
                    BasicText(
                        text = if (viewState.displayName.isBlank()) {
                            stringResource(Res.string.registration_success_welcome_generic)
                        } else {
                            stringResource(Res.string.registration_success_welcome, viewState.displayName)
                        },
                        style = RoyTheme.typography.bodySmall.copy(
                            color = colors.textSecondary,
                            fontSize = 15.sp,
                        ),
                    )
                    SuccessContextCard(
                        title = if (viewState.displayName.isBlank()) {
                            stringResource(Res.string.registration_success_title)
                        } else {
                            stringResource(Res.string.registration_success_profile, viewState.displayName)
                        },
                        body = when {
                            viewState.phone.isNotBlank() && viewState.birthDateLabel.isNotBlank() -> stringResource(
                                Res.string.registration_success_phone_and_birth_date,
                                viewState.phone,
                                viewState.birthDateLabel,
                            )
                            viewState.phone.isNotBlank() -> stringResource(
                                Res.string.registration_success_phone,
                                viewState.phone,
                            )
                            viewState.birthDateLabel.isNotBlank() -> stringResource(
                                Res.string.registration_success_birth_date,
                                viewState.birthDateLabel,
                            )
                            else -> null
                        },
                    )
                    SuccessContextCard(
                        title = stringResource(Res.string.registration_success_next_title),
                        body = stringResource(
                            if (viewState.isProtectedContinuation) Res.string.registration_success_protected_body
                            else Res.string.registration_success_next_body,
                        ),
                    )
                }
                Box(
                    modifier = Modifier.fillMaxWidth().height(illustrationHeight).clipToBounds(),
                    contentAlignment = Alignment.Center,
                ) {
                    SuccessMark(Modifier.requiredSize(illustrationSize).offset(y = -spacing.extraLarge))
                }
            }
        }
        RoyActionButton(
            text = stringResource(
                if (viewState.isProtectedContinuation) Res.string.registration_success_continue
                else Res.string.registration_success_open_map,
            ),
            onClick = { eventHandler(RegistrationSuccessViewEvent.OnContinue) },
            modifier = Modifier.fillMaxWidth().padding(top = spacing.medium),
            isEnabled = !viewState.isContinuing,
            isSubmitting = viewState.isContinuing,
            // Existing pressed token keeps white CTA text legible without changing shared buttons.
            background = SolidColor(colors.primaryPressed),
            textColor = colors.textOnPrimary,
        )
    }
}

@Composable
private fun SuccessContextCard(title: String, body: String?) {
    val dimensions = RoyTheme.dimensions
    Column(
        modifier = Modifier.fillMaxWidth()
            .background(RoyTheme.colors.surface, RoundedCornerShape(dimensions.radii.card))
            .padding(dimensions.spacing.medium),
        verticalArrangement = Arrangement.spacedBy(dimensions.spacing.small),
    ) {
        BasicText(
            text = title,
            style = RoyTheme.typography.body.copy(
                color = RoyTheme.colors.textPrimary,
                fontSize = 17.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.SemiBold,
            ),
        )
        if (body != null) BasicText(
            text = body,
            style = RoyTheme.typography.bodySmall.copy(
                color = RoyTheme.colors.textSecondary,
                lineHeight = 18.sp,
            ),
        )
    }
}

@Composable
private fun SuccessMark(modifier: Modifier) {
    val scale = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        if ((currentCoroutineContext()[MotionDurationScale]?.scaleFactor ?: 1f) == 0f) {
            scale.snapTo(1f)
        } else {
            // Original Figma scale track, played once without delaying the primary action.
            scale.animateTo(1f, keyframes {
                durationMillis = 1200
                0f at 0
                1f at 350
                1.2f at 550
                1f at 780
                1.1f at 980
                1f at 1200
            })
        }
    }
    Image(
        painter = painterResource(Res.drawable.registration_success_mark),
        contentDescription = null,
        modifier = modifier.graphicsLayer { scaleX = scale.value; scaleY = scale.value },
    )
}

private const val SuccessIllustrationWidthRatio = 1.26f
