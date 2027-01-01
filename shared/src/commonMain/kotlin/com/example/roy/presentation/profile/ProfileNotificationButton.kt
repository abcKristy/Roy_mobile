package com.example.roy.presentation.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.roy.presentation.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.profile_notification_bell
import roy.shared.generated.resources.notifications_unread_count
import roy.shared.generated.resources.profile_notification_unread_empty
import roy.shared.generated.resources.profile_notification_unread_unknown

@Composable
internal fun ProfileNotificationButton(
    unreadCount: Long?,
    eventHandler: (ProfileViewEvent) -> Unit,
) {
    val label = stringResource(Res.string.profile_notification_bell)
    val unreadDescription = when {
        unreadCount == null || unreadCount < 0L -> stringResource(Res.string.profile_notification_unread_unknown)
        unreadCount == 0L -> stringResource(Res.string.profile_notification_unread_empty)
        else -> stringResource(Res.string.notifications_unread_count, unreadCount.toString())
    }
    val dimensions = AppTheme.dimensions
    Box(
        Modifier.size(dimensions.minimumTouchTarget)
            .semantics(mergeDescendants = true) {
                contentDescription = label
                stateDescription = unreadDescription
            }
            .clickable(role = Role.Button) { eventHandler(ProfileViewEvent.OnNotificationsRequested) },
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painterResource(Res.drawable.profile_notification_bell),
            contentDescription = null,
            modifier = Modifier.size(dimensions.iconSize),
            colorFilter = ColorFilter.tint(AppTheme.colors.textPrimary),
        )
        profileNotificationBadge(unreadCount)?.let { badge ->
            Box(
                Modifier.align(Alignment.TopEnd)
                    .widthIn(min = 20.dp, max = dimensions.minimumTouchTarget)
                    .heightIn(min = 20.dp, max = 32.dp)
                    .background(AppTheme.colors.primaryActionBackground, RoundedCornerShape(dimensions.radii.pill))
                    .padding(horizontal = 4.dp, vertical = 2.dp)
                    .clearAndSetSemantics {},
                contentAlignment = Alignment.Center,
            ) {
                BasicText(
                    badge,
                    style = AppTheme.typography.caption.copy(
                        color = AppTheme.colors.primaryActionContent,
                        lineHeight = TextUnit.Unspecified,
                    ),
                    maxLines = 1,
                    softWrap = false,
                    // The exact count remains in button semantics while compact text fits its 48 dp target.
                    autoSize = TextAutoSize.StepBased(minFontSize = 1.sp, maxFontSize = 12.sp),
                )
            }
        }
    }
}

internal fun profileNotificationBadge(unreadCount: Long?): String? = when {
    unreadCount == null || unreadCount <= 0L -> null
    unreadCount > 99L -> "99+"
    else -> unreadCount.toString()
}
