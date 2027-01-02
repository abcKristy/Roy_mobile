package com.example.roy.presentation.onboarding

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.roy.domain.location.LocationPermission
import com.example.roy.presentation.media.MediaAuthorization
import com.example.roy.presentation.media.MediaPermission
import com.example.roy.presentation.theme.AppTheme
import com.example.roy.push.PushAuthorization
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.onboarding_camera
import roy.shared.generated.resources.onboarding_gallery
import roy.shared.generated.resources.onboarding_permission_allow
import roy.shared.generated.resources.onboarding_permission_allow_named
import roy.shared.generated.resources.onboarding_permission_allowed_named
import roy.shared.generated.resources.onboarding_permissions_camera_body
import roy.shared.generated.resources.onboarding_permissions_camera_title
import roy.shared.generated.resources.onboarding_permissions_gallery_body
import roy.shared.generated.resources.onboarding_permissions_gallery_title
import roy.shared.generated.resources.onboarding_permissions_location_body
import roy.shared.generated.resources.onboarding_permissions_location_title
import roy.shared.generated.resources.onboarding_permissions_optional
import roy.shared.generated.resources.onboarding_permissions_push_body
import roy.shared.generated.resources.onboarding_permissions_push_title
import roy.shared.generated.resources.onboarding_ticket_place
import roy.shared.generated.resources.profile_notification_bell

@Composable
internal fun OnboardingPermissionChoices(state: OnboardingViewState, eventHandler: (OnboardingViewEvent) -> Unit) {
    val spacing = AppTheme.dimensions.spacing
    val enabled = !state.isPermissionRequesting
    Column(
        Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing.small),
    ) {
        PermissionCard(
            stringResource(Res.string.onboarding_permissions_location_title),
            stringResource(Res.string.onboarding_permissions_location_body),
            Res.drawable.onboarding_ticket_place, state.locationPermission == LocationPermission.Allowed, enabled,
        ) { eventHandler(OnboardingViewEvent.OnLocationPermission) }
        PermissionCard(
            stringResource(Res.string.onboarding_permissions_push_title),
            stringResource(Res.string.onboarding_permissions_push_body),
            Res.drawable.profile_notification_bell, state.pushAuthorization == PushAuthorization.Allowed, enabled,
        ) { eventHandler(OnboardingViewEvent.OnPushPermission) }
        PermissionCard(
            stringResource(Res.string.onboarding_permissions_camera_title),
            stringResource(Res.string.onboarding_permissions_camera_body),
            Res.drawable.onboarding_camera, state.mediaAuthorizations[MediaPermission.Camera] == MediaAuthorization.Allowed, enabled,
        ) { eventHandler(OnboardingViewEvent.OnMediaPermission(MediaPermission.Camera)) }
        PermissionCard(
            stringResource(Res.string.onboarding_permissions_gallery_title),
            stringResource(Res.string.onboarding_permissions_gallery_body),
            Res.drawable.onboarding_gallery, state.mediaAuthorizations[MediaPermission.Gallery] == MediaAuthorization.Allowed, enabled,
        ) { eventHandler(OnboardingViewEvent.OnMediaPermission(MediaPermission.Gallery)) }
        BasicText(
            stringResource(Res.string.onboarding_permissions_optional),
            Modifier.fillMaxWidth().padding(top = spacing.medium),
            style = AppTheme.typography.bodySmall.copy(color = AppTheme.colors.textSecondary, textAlign = TextAlign.Center),
        )
    }
}

@Composable
private fun PermissionCard(
    title: String, description: String, icon: DrawableResource, isAllowed: Boolean, isEnabled: Boolean, onClick: () -> Unit,
) {
    val colors = AppTheme.colors
    val dimensions = AppTheme.dimensions
    val spacing = dimensions.spacing
    BoxWithConstraints(
        Modifier.fillMaxWidth().background(colors.surface, RoundedCornerShape(dimensions.radii.large))
            .padding(spacing.compact),
    ) {
        val inlineAction = maxWidth >= 260.dp * LocalDensity.current.fontScale
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.compact),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier.size(40.dp).background(
                    colors.primaryActionBackground.copy(alpha = 0.1f).compositeOver(colors.surface),
                    RoundedCornerShape(dimensions.radii.medium),
                ),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painterResource(icon), contentDescription = null, modifier = Modifier.size(22.dp),
                    colorFilter = ColorFilter.tint(colors.primaryActionBackground),
                )
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(spacing.extraSmall)) {
                BasicText(title, style = AppTheme.typography.body.copy(color = colors.textPrimary, fontWeight = FontWeight.SemiBold))
                BasicText(description, style = AppTheme.typography.bodySmall.copy(color = colors.textSecondary))
                if (!inlineAction) PermissionAction(title, isAllowed, isEnabled, onClick, Modifier.align(Alignment.End))
            }
            if (inlineAction) PermissionAction(title, isAllowed, isEnabled, onClick)
        }
    }
}

@Composable
private fun PermissionAction(
    title: String, isAllowed: Boolean, isEnabled: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier,
) {
    val dimensions = AppTheme.dimensions
    val colors = AppTheme.colors
    val label = stringResource(
        if (isAllowed) Res.string.onboarding_permission_allowed_named else Res.string.onboarding_permission_allow_named,
        title,
    )
    if (isAllowed) {
        Box(modifier.size(32.dp).semantics { contentDescription = label },
            contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(22.dp)) {
                val color = colors.primaryActionBackground
                drawLine(color, Offset(size.width * 0.16f, size.height * 0.5f),
                    Offset(size.width * 0.4f, size.height * 0.74f), 2.dp.toPx(), cap = StrokeCap.Round)
                drawLine(color, Offset(size.width * 0.4f, size.height * 0.74f),
                    Offset(size.width * 0.84f, size.height * 0.26f), 2.dp.toPx(), cap = StrokeCap.Round)
            }
        }
        return
    }

    Box(
        modifier.sizeIn(minWidth = dimensions.minimumTouchTarget, minHeight = dimensions.minimumTouchTarget)
            .clip(RoundedCornerShape(dimensions.radii.medium)).background(colors.secondary)
            .clickable(enabled = isEnabled, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label }
            .padding(horizontal = dimensions.spacing.small, vertical = dimensions.spacing.extraSmall),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(
            stringResource(Res.string.onboarding_permission_allow),
            style = AppTheme.typography.bodySmall.copy(
                color = if (isEnabled) colors.textPrimary else colors.textDisabled,
                fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center,
            ),
        )
    }
}
