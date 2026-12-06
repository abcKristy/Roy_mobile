package com.example.roy.presentation.points.detail

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import org.jetbrains.compose.resources.painterResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.registration_close
import com.example.roy.presentation.theme.AppTheme

@Composable
internal fun PointLeaveConfirmation(
    state: PointDetailState,
    strings: PointDetailStrings,
    eventHandler: (PointDetailEvent) -> Unit,
) {
    PointTopicDialogLayout(state.operation == PointDetailOperation.Leave, { eventHandler(PointDetailEvent.OnDialogDismissed) }) {
        PointLeaveConfirmationContent(state, strings, eventHandler)
    }
}

@Composable
internal fun PointLeaveConfirmationContent(
    state: PointDetailState,
    strings: PointDetailStrings,
    eventHandler: (PointDetailEvent) -> Unit,
) {
    val isSubmitting = state.operation == PointDetailOperation.Leave
    Row(horizontalArrangement = Arrangement.spacedBy(AppTheme.dimensions.spacing.small), verticalAlignment = Alignment.CenterVertically) {
        BasicText(
            strings.leaveTitle,
            Modifier.weight(1f).semantics { heading() },
            AppTheme.typography.headingSmall.copy(color = AppTheme.colors.textPrimary),
        )
        Box(
            Modifier.size(AppTheme.dimensions.minimumTouchTarget).clickable(
                enabled = !isSubmitting,
                role = Role.Button,
                onClick = { eventHandler(PointDetailEvent.OnDialogDismissed) },
            ),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painterResource(Res.drawable.registration_close),
                contentDescription = strings.cancel,
                modifier = Modifier.size(AppTheme.dimensions.iconSize),
                colorFilter = ColorFilter.tint(AppTheme.colors.textPrimary),
            )
        }
    }
    BasicText(strings.leaveBody, style = AppTheme.typography.bodySmall.copy(color = AppTheme.colors.textSecondary))
    PointTopicDialogActions(
        confirmText = strings.leave,
        cancelText = strings.cancel,
        isSubmitting = isSubmitting,
        isEnabled = state.isOnline && !state.isBusy,
        isDestructive = true,
        onConfirm = { eventHandler(PointDetailEvent.OnLeaveConfirmed) },
        onCancel = { eventHandler(PointDetailEvent.OnDialogDismissed) },
    )
}
