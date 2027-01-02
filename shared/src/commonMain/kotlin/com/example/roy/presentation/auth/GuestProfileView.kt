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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.roy.presentation.components.PrimaryButton
import com.example.roy.presentation.components.TertiaryButton
import com.example.roy.presentation.theme.AppTheme
import org.jetbrains.compose.resources.DrawableResource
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
    val colors = AppTheme.colors
    val dimensions = AppTheme.dimensions
    val spacing = dimensions.spacing
    Column(
        Modifier.fillMaxSize().background(colors.background).safeDrawingPadding()
            .padding(horizontal = spacing.comfortable)
            .padding(top = spacing.comfortable, bottom = spacing.medium),
    ) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val typography = AppTheme.typography
            val titleStyle = if (maxWidth < 340.dp) {
                typography.headingSmall.copy(fontWeight = typography.headingLarge.fontWeight)
            } else typography.headingLarge
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.small)) {
                BasicText(
                    text = stringResource(Res.string.login_guest_title),
                    modifier = Modifier.weight(1f).semantics { heading() },
                    style = titleStyle.copy(color = colors.textPrimary),
                )
                Box(
                    Modifier.size(dimensions.minimumTouchTarget)
                        .clickable(role = Role.Button) { eventHandler(GuestProfileViewEvent.OnClose) },
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painterResource(Res.drawable.registration_close),
                        stringResource(Res.string.login_guest_close),
                        Modifier.size(dimensions.iconSize),
                        colorFilter = ColorFilter.tint(colors.textPrimary),
                    )
                }
            }
        }
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(vertical = spacing.large),
        ) {
            val benefits = listOf(
                Res.drawable.profile_benefit_bookmark to Res.string.login_guest_save_meetings,
                Res.drawable.tab_chats to Res.string.login_guest_write_in_chat,
                Res.drawable.profile_benefit_create to Res.string.login_guest_create_meetings,
            )
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(dimensions.radii.card)).background(colors.surface),
            ) {
                benefits.forEachIndexed { index, (icon, label) ->
                    if (index > 0) {
                        Box(Modifier.fillMaxWidth().padding(horizontal = spacing.medium).height(1.dp).background(colors.outline))
                    }
                    GuestProfileBenefit(icon, label)
                }
            }
        }
        PrimaryButton(
            text = stringResource(Res.string.auth_login_button),
            onClick = { eventHandler(GuestProfileViewEvent.OnLogin) },
            modifier = Modifier.fillMaxWidth(),
        )
        TertiaryButton(
            label = stringResource(Res.string.login_guest_continue),
            onClick = { eventHandler(GuestProfileViewEvent.OnContinueAsGuest) },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun GuestProfileBenefit(icon: DrawableResource, title: StringResource) {
    val colors = AppTheme.colors
    val dimensions = AppTheme.dimensions
    Row(
        Modifier.fillMaxWidth().padding(dimensions.spacing.medium),
        horizontalArrangement = Arrangement.spacedBy(dimensions.spacing.compact),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(dimensions.iconSize),
            colorFilter = ColorFilter.tint(colors.pin),
        )
        BasicText(
            text = stringResource(title),
            modifier = Modifier.weight(1f),
            style = AppTheme.typography.button.copy(color = colors.textPrimary),
        )
    }
}
