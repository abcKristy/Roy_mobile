package com.example.roy.presentation.chat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.roy.presentation.components.DestructiveButton
import com.example.roy.presentation.components.SecondaryButton
import com.example.roy.presentation.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.chat_dialog_close
import roy.shared.generated.resources.chat_leave_body
import roy.shared.generated.resources.chat_leave_confirm
import roy.shared.generated.resources.chat_leave_stay
import roy.shared.generated.resources.chat_leave_title

@Composable
internal fun ChatLeaveDialog(isLeaving: Boolean, eventHandler: (TopicChatViewEvent) -> Unit) {
    ChatDialogFrame(
        isSubmitting = isLeaving,
        onDismiss = { eventHandler(TopicChatViewEvent.OnLeaveDismissed) },
    ) {
        ChatDialogHeading(
            title = stringResource(Res.string.chat_leave_title),
            closeLabel = stringResource(Res.string.chat_dialog_close),
            onClose = { eventHandler(TopicChatViewEvent.OnLeaveDismissed) },
            isEnabled = !isLeaving,
        )
        BasicText(
            text = stringResource(Res.string.chat_leave_body),
            style = AppTheme.typography.bodySmall.copy(color = AppTheme.colors.textSecondary),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(AppTheme.dimensions.spacing.small),
        ) {
            SecondaryButton(
                text = stringResource(Res.string.chat_leave_stay),
                onClick = { eventHandler(TopicChatViewEvent.OnLeaveDismissed) },
                modifier = Modifier.weight(1f),
                isEnabled = !isLeaving,
            )
            DestructiveButton(
                label = stringResource(Res.string.chat_leave_confirm),
                onClick = { eventHandler(TopicChatViewEvent.OnLeaveConfirmed) },
                modifier = Modifier.weight(1f),
                isSubmitting = isLeaving,
            )
        }
    }
}
