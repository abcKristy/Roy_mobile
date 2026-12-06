package com.example.roy.presentation.chat

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.roy.presentation.components.PrimaryButton
import com.example.roy.presentation.components.SecondaryButton
import com.example.roy.presentation.components.fields.RoyTextField
import com.example.roy.presentation.core.CollectMviActions
import com.example.roy.presentation.theme.RoyTheme
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.auth_network
import roy.shared.generated.resources.chat_report_cancel
import roy.shared.generated.resources.chat_report_close
import roy.shared.generated.resources.chat_report_description
import roy.shared.generated.resources.chat_report_duplicate
import roy.shared.generated.resources.chat_report_failed
import roy.shared.generated.resources.chat_report_forbidden
import roy.shared.generated.resources.chat_report_heading
import roy.shared.generated.resources.chat_report_invalid
import roy.shared.generated.resources.chat_report_placeholder
import roy.shared.generated.resources.chat_report_reason
import roy.shared.generated.resources.chat_report_retry
import roy.shared.generated.resources.chat_report_submit
import roy.shared.generated.resources.chat_report_submitted
import roy.shared.generated.resources.chat_report_title

@Composable
internal fun ChatReportDialog(target: ChatReportTarget, model: ChatReportViewModel, onDismiss: () -> Unit) {
    val state by model.viewState.collectAsStateWithLifecycle()
    val eventHandler = remember(model) { model::handleEvent }
    DisposableEffect(model) { onDispose { model.discard() } }
    CollectMviActions(model.viewAction) { onDismiss() }
    ChatReportView(target, state, eventHandler)
}

@Composable
internal fun ChatReportView(
    target: ChatReportTarget,
    viewState: ChatReportState,
    eventHandler: (ChatReportEvent) -> Unit,
) {
    val colors = RoyTheme.colors
    val type = RoyTheme.typography
    ChatDialogFrame(
        isSubmitting = viewState.isSubmitting,
        onDismiss = { eventHandler(ChatReportEvent.OnClose) },
    ) {
        ChatDialogHeading(
            title = stringResource(Res.string.chat_report_heading),
            closeLabel = stringResource(Res.string.chat_report_close),
            onClose = { eventHandler(ChatReportEvent.OnClose) },
            isEnabled = !viewState.isSubmitting,
        )
        BasicText(
            text = stringResource(Res.string.chat_report_title, target.displayName),
            style = type.bodySmall.copy(color = colors.textSecondary),
        )
        if (!viewState.isFinal) {
            BasicText(
                text = stringResource(Res.string.chat_report_description),
                style = type.bodySmall.copy(color = colors.textSecondary),
            )
            RoyTextField(
                value = viewState.reason,
                maxLength = 1000,
                label = stringResource(Res.string.chat_report_reason),
                placeholder = stringResource(Res.string.chat_report_placeholder),
                onValueChange = { eventHandler(ChatReportEvent.OnEdit(it)) },
                isEnabled = !viewState.isSubmitting,
                errorText = if (viewState.reason.isNotBlank() && !viewState.isSubmitting && !viewState.isReasonValid)
                    stringResource(Res.string.chat_report_invalid) else null,
            )
        }
        viewState.feedback?.let { feedback ->
            val message = when (feedback) {
                ChatReportFeedback.Submitted -> Res.string.chat_report_submitted
                ChatReportFeedback.Duplicate -> Res.string.chat_report_duplicate
                ChatReportFeedback.Forbidden -> Res.string.chat_report_forbidden
                ChatReportFeedback.InvalidReason -> Res.string.chat_report_invalid
                ChatReportFeedback.Retry -> Res.string.chat_report_retry
                ChatReportFeedback.Failed -> Res.string.chat_report_failed
            }
            BasicText(
                stringResource(message),
                Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                style = type.body.copy(color = colors.textPrimary),
            )
        }
        if (!viewState.isFinal) {
            if (!viewState.isOnline) {
                BasicText(stringResource(Res.string.auth_network), style = type.body.copy(color = colors.textPrimary))
            }
            PrimaryButton(
                text = stringResource(Res.string.chat_report_submit),
                onClick = { eventHandler(ChatReportEvent.OnSubmit) },
                modifier = Modifier.fillMaxWidth(),
                isEnabled = viewState.canSubmit,
                isSubmitting = viewState.isSubmitting,
            )
        }
        SecondaryButton(
            text = stringResource(if (viewState.isFinal) Res.string.chat_report_close else Res.string.chat_report_cancel),
            onClick = { eventHandler(ChatReportEvent.OnClose) },
            modifier = Modifier.fillMaxWidth(),
            isEnabled = !viewState.isSubmitting,
        )
    }
}
