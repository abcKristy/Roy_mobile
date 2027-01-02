package com.example.roy.presentation.chat

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.example.roy.presentation.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.chat_actions
import roy.shared.generated.resources.chat_actions_hide
import roy.shared.generated.resources.chat_leave
import roy.shared.generated.resources.chat_overflow
import roy.shared.generated.resources.chat_search

private val MenuMaxWidth = 256.dp
private val MenuMaxHeight = 320.dp
private val MenuItemMinHeight = 44.dp

@Composable
internal fun TopicChatActionsMenu(
    isExpanded: Boolean,
    canInteract: Boolean,
    isOnline: Boolean,
    onToggle: () -> Unit,
    meetingAction: (@Composable () -> Unit)?,
    eventHandler: (TopicChatViewEvent) -> Unit,
) {
    val colors = AppTheme.colors
    val dimensions = AppTheme.dimensions
    val label = stringResource(if (isExpanded) Res.string.chat_actions_hide else Res.string.chat_actions)
    val offsetY = with(LocalDensity.current) { dimensions.minimumTouchTarget.roundToPx() }
    Box {
        Box(
            Modifier.size(dimensions.minimumTouchTarget)
                .clickable(role = Role.Button, onClick = onToggle)
                .semantics { contentDescription = label },
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(Res.drawable.chat_overflow),
                contentDescription = null,
                modifier = Modifier.size(dimensions.iconSize),
                colorFilter = ColorFilter.tint(colors.textPrimary),
            )
        }
        if (isExpanded) Popup(
            alignment = Alignment.TopEnd,
            offset = IntOffset(0, offsetY),
            onDismissRequest = onToggle,
            properties = PopupProperties(focusable = true),
        ) {
            val shape = RoundedCornerShape(dimensions.radii.large)
            Column(
                Modifier.widthIn(max = MenuMaxWidth).heightIn(max = MenuMaxHeight)
                    .shadow(dimensions.spacing.small, shape)
                    .background(colors.surfaceElevated, shape)
                    .border(Dp.Hairline, colors.outline, shape)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = dimensions.spacing.extraSmall),
            ) {
                meetingAction?.invoke()
                TopicChatMenuItem(
                    label = stringResource(Res.string.chat_search),
                    isEnabled = canInteract,
                    onClick = {
                        onToggle()
                        eventHandler(TopicChatViewEvent.OnOpenSearch)
                    },
                )
                TopicChatMenuItem(
                    label = stringResource(Res.string.chat_leave),
                    isEnabled = canInteract && isOnline,
                    onClick = {
                        onToggle()
                        eventHandler(TopicChatViewEvent.OnLeaveRequested)
                    },
                )
            }
        }
    }
}

@Composable
internal fun TopicChatMenuItem(label: String, onClick: () -> Unit, isEnabled: Boolean = true) {
    val dimensions = AppTheme.dimensions
    Box(
        Modifier.fillMaxWidth().heightIn(min = MenuItemMinHeight)
            .clickable(enabled = isEnabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = dimensions.spacing.medium, vertical = dimensions.spacing.small),
        contentAlignment = Alignment.CenterStart,
    ) {
        BasicText(
            label,
            style = AppTheme.typography.body.copy(
                color = if (isEnabled) AppTheme.colors.textPrimary else AppTheme.colors.textDisabled,
            ),
        )
    }
}
