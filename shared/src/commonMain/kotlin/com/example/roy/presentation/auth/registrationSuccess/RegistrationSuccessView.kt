package com.example.roy.presentation.auth.registrationSuccess

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.roy.presentation.components.RoyActionButton
import com.example.roy.presentation.theme.RoyTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.map_pin
import roy.shared.generated.resources.registration_success_completed_body
import roy.shared.generated.resources.registration_success_continue
import roy.shared.generated.resources.registration_success_next_body
import roy.shared.generated.resources.registration_success_next_title
import roy.shared.generated.resources.registration_success_open_map
import roy.shared.generated.resources.registration_success_protected_body
import roy.shared.generated.resources.registration_success_protected_title
import roy.shared.generated.resources.registration_success_title
import roy.shared.generated.resources.registration_success_welcome
import roy.shared.generated.resources.registration_success_welcome_generic

private val TimelineLineWidth = 2.dp
private val DividerHeight = 1.dp

/** The auth shell consumes system insets; the CTA remains outside the scroll viewport. */
@Composable
internal fun RegistrationSuccessView(
    viewState: RegistrationSuccessViewState,
    eventHandler: (RegistrationSuccessViewEvent) -> Unit,
) {
    val dimensions = RoyTheme.dimensions
    val spacing = dimensions.spacing
    val colors = RoyTheme.colors
    val typography = RoyTheme.typography
    val markerSize = dimensions.avatarMedium
    val connector = colors.pin.copy(alpha = 0.24f)

    Column(
        modifier = Modifier.fillMaxSize().background(colors.background)
            .padding(horizontal = spacing.comfortable)
            .padding(bottom = spacing.medium),
    ) {
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(top = spacing.space48, bottom = spacing.extraLarge),
            verticalArrangement = Arrangement.spacedBy(spacing.extraLarge),
        ) {
            BasicText(
                text = if (viewState.displayName.isBlank()) {
                    stringResource(Res.string.registration_success_welcome_generic)
                } else {
                    stringResource(Res.string.registration_success_welcome, viewState.displayName)
                },
                modifier = Modifier.fillMaxWidth().semantics {
                    heading()
                    liveRegion = LiveRegionMode.Polite
                },
                style = typography.headingSmall.copy(color = colors.textPrimary),
            )
            Box(Modifier.fillMaxWidth().height(DividerHeight).background(colors.outline))
            Column(Modifier.fillMaxWidth()) {
                // Intrinsic row height follows the text, so the connector grows with text scaling.
                Row(
                    modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(spacing.compact),
                ) {
                    Box(modifier = Modifier.width(markerSize).fillMaxHeight()) {
                        Box(Modifier.align(Alignment.TopCenter).padding(top = markerSize)
                            .width(TimelineLineWidth).fillMaxHeight().background(connector))
                        RegistrationSuccessBadge(Modifier.size(markerSize).align(Alignment.TopCenter))
                    }
                    Column(
                        modifier = Modifier.weight(1f).padding(top = spacing.small, bottom = spacing.space64),
                        verticalArrangement = Arrangement.spacedBy(spacing.small),
                    ) {
                        TimelineTitle(stringResource(Res.string.registration_success_title))
                        BasicText(
                            text = stringResource(Res.string.registration_success_completed_body),
                            style = typography.body.copy(color = colors.textSecondary),
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.compact),
                    verticalAlignment = Alignment.Top,
                ) {
                    Box(Modifier.size(markerSize), contentAlignment = Alignment.Center) {
                        Box(Modifier.align(Alignment.TopCenter).width(TimelineLineWidth)
                            .height(markerSize / 2).background(connector))
                        Box(
                            modifier = Modifier.size(spacing.space40)
                                .background(colors.surfaceBeige, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Image(
                                painter = painterResource(Res.drawable.map_pin),
                                contentDescription = null,
                                modifier = Modifier.size(dimensions.iconSize),
                                colorFilter = ColorFilter.tint(if (RoyTheme.isDark) colors.pin else colors.primaryPressed),
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f).padding(top = spacing.small),
                        verticalArrangement = Arrangement.spacedBy(spacing.small),
                    ) {
                        TimelineTitle(stringResource(
                            if (viewState.isProtectedContinuation) Res.string.registration_success_protected_title
                            else Res.string.registration_success_next_title,
                        ))
                        BasicText(
                            text = stringResource(
                                if (viewState.isProtectedContinuation) Res.string.registration_success_protected_body
                                else Res.string.registration_success_next_body,
                            ),
                            style = typography.body.copy(color = colors.textSecondary),
                        )
                    }
                }
            }
        }
        RoyActionButton(
            text = stringResource(
                if (viewState.isProtectedContinuation) Res.string.registration_success_continue
                else Res.string.registration_success_open_map,
            ),
            onClick = { eventHandler(RegistrationSuccessViewEvent.OnContinue) },
            modifier = Modifier.fillMaxWidth().padding(top = spacing.medium).heightIn(min = 56.dp),
            isEnabled = !viewState.isContinuing,
            isSubmitting = viewState.isContinuing,
            background = SolidColor(colors.primaryPressed),
            textColor = colors.textOnPrimary,
        )
    }
}

@Composable
private fun TimelineTitle(text: String) {
    BasicText(
        text = text,
        modifier = Modifier.semantics { heading() },
        style = RoyTheme.typography.body.copy(
            color = RoyTheme.colors.textPrimary,
            fontWeight = FontWeight.SemiBold,
        ),
    )
}
