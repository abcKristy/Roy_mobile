package com.example.roy.presentation.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.example.roy.presentation.components.RoyActionButton
import com.example.roy.presentation.components.TertiaryButton
import com.example.roy.presentation.theme.RoyTheme
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.*

internal sealed class GuestProfileViewEvent {
    data object OnLogin : GuestProfileViewEvent()
    data object OnClose : GuestProfileViewEvent()
    data object OnContinueAsGuest : GuestProfileViewEvent()
}

@Composable
internal fun GuestProfileView(eventHandler: (GuestProfileViewEvent) -> Unit) {
    val colors = RoyTheme.colors
    val dimensions = RoyTheme.dimensions
    val spacing = dimensions.spacing
    BoxWithConstraints(Modifier.fillMaxSize().background(colors.background).safeDrawingPadding()) {
        val viewportHeight = maxHeight
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                .heightIn(min = viewportHeight)
                .padding(horizontal = spacing.comfortable)
                .padding(top = spacing.comfortable, bottom = spacing.medium),
        ) {
            Box(
                Modifier.align(Alignment.End).size(dimensions.minimumTouchTarget)
                    .clickable(role = Role.Button) { eventHandler(GuestProfileViewEvent.OnClose) },
                contentAlignment = Alignment.Center,
            ) {
                Image(painterResource(Res.drawable.registration_close), stringResource(Res.string.login_guest_close),
                    Modifier.size(dimensions.iconSize), colorFilter = ColorFilter.tint(colors.textPrimary))
            }
            BasicText(stringResource(Res.string.login_guest_title), Modifier.semantics { heading() },
                style = RoyTheme.typography.headingLarge.copy(color = colors.textPrimary))
            Spacer(Modifier.height(spacing.compact))
            BasicText(stringResource(Res.string.login_guest_intro),
                style = RoyTheme.typography.bodySmall.copy(color = colors.textSecondary))
            Spacer(Modifier.height(spacing.compact))
            Column(verticalArrangement = Arrangement.spacedBy(spacing.compact)) {
                GuestProfileBenefit(Res.string.login_guest_nearby_title, Res.string.login_guest_nearby_intro)
                GuestProfileBenefit(Res.string.login_guest_neighborhood_title, Res.string.login_guest_neighborhood_intro)
                GuestProfileBenefit(Res.string.login_guest_after_title, Res.string.login_guest_after_intro)
            }
            Spacer(Modifier.height(spacing.large))
            Spacer(Modifier.weight(1f))
            RoyActionButton(
                text = stringResource(Res.string.auth_login_button),
                onClick = { eventHandler(GuestProfileViewEvent.OnLogin) },
                modifier = Modifier.fillMaxWidth().heightIn(min = dimensions.buttonMinHeight + spacing.extraSmall),
                isEnabled = true, isSubmitting = false,
                background = SolidColor(colors.primaryPressed), textColor = colors.textOnPrimary,
            )
            TertiaryButton(
                label = stringResource(Res.string.login_guest_continue),
                onClick = { eventHandler(GuestProfileViewEvent.OnContinueAsGuest) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/** RoyCard uses elevated surfaces; this local static benefit uses the Figma surface token. */
@Composable
private fun GuestProfileBenefit(title: StringResource, description: StringResource) {
    val colors = RoyTheme.colors
    val dimensions = RoyTheme.dimensions
    Column(
        Modifier.fillMaxWidth().background(colors.surface, RoundedCornerShape(dimensions.radii.card))
            .padding(dimensions.spacing.medium),
        verticalArrangement = Arrangement.spacedBy(dimensions.spacing.small),
    ) {
        BasicText(stringResource(title),
            style = RoyTheme.typography.body.copy(color = colors.textPrimary,
                fontWeight = RoyTheme.typography.button.fontWeight))
        BasicText(stringResource(description),
            style = RoyTheme.typography.bodySmall.copy(color = colors.textSecondary))
    }
}
