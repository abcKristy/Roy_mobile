package com.example.roy.presentation.chat

import com.example.roy.domain.auth.canReplaceInput
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import com.example.roy.presentation.components.indicators.RoyLoadingIndicator
import com.example.roy.presentation.core.formatLocalDateTime
import com.example.roy.presentation.theme.RoyTheme
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.painterResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.action_in_progress
import roy.shared.generated.resources.chat_send_glyph
import roy.shared.generated.resources.chat_composer
import roy.shared.generated.resources.chat_read_only
import roy.shared.generated.resources.chat_flood
import roy.shared.generated.resources.chat_invalid_text
import roy.shared.generated.resources.chat_mute
import roy.shared.generated.resources.chat_reject_pattern
import roy.shared.generated.resources.chat_reject_phone
import roy.shared.generated.resources.chat_reject_profanity
import roy.shared.generated.resources.chat_reject_url
import roy.shared.generated.resources.chat_resend
import roy.shared.generated.resources.chat_send
import roy.shared.generated.resources.chat_send_failed
import roy.shared.generated.resources.chat_send_uncertain
import roy.shared.generated.resources.point_detail_network

@Composable
internal fun TopicChatComposer(
    state: ChatComposerState,
    isEnabled: Boolean,
    isOnline: Boolean,
    isReadOnly: Boolean = false,
    eventHandler: (TopicChatViewEvent) -> Unit,
) {
    val colors = RoyTheme.colors
    val typography = RoyTheme.typography
    val dimensions = RoyTheme.dimensions
    val spacing = dimensions.spacing
    val shape = RoundedCornerShape(dimensions.radii.textField)
    val label = stringResource(Res.string.chat_composer)
    val placeholder = stringResource(if (isReadOnly) Res.string.chat_read_only else Res.string.chat_composer)
    var editorValue by remember { mutableStateOf(TextFieldValue(state.text)) }
    val displayed = if (editorValue.text == state.text) editorValue else editorValue.copy(text = state.text)
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = spacing.small),
        verticalArrangement = Arrangement.spacedBy(spacing.small),
    ) {
        if (!isOnline) ComposerNotice(stringResource(Res.string.point_detail_network), isError = true)
        state.mutedUntil?.let {
            ComposerNotice(stringResource(Res.string.chat_mute, formatLocalDateTime(it)), isError = false)
        }
        if (state.retryAfterSeconds > 0) {
            ComposerNotice(stringResource(Res.string.chat_flood, state.retryAfterSeconds), isError = false)
        }
        state.issue?.let {
            ComposerNotice(
                stringResource(when (it) {
                    ChatComposerIssue.Uncertain -> Res.string.chat_send_uncertain
                    ChatComposerIssue.RejectedPhone -> Res.string.chat_reject_phone
                    ChatComposerIssue.RejectedUrl -> Res.string.chat_reject_url
                    ChatComposerIssue.RejectedProfanity -> Res.string.chat_reject_profanity
                    ChatComposerIssue.RejectedPattern -> Res.string.chat_reject_pattern
                    ChatComposerIssue.InvalidText -> Res.string.chat_invalid_text
                    ChatComposerIssue.SendFailed -> Res.string.chat_send_failed
                }),
                isError = true,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth().background(colors.surface, shape)
                .padding(spacing.extraSmall),
            horizontalArrangement = Arrangement.spacedBy(spacing.small),
            verticalAlignment = Alignment.Bottom,
        ) {
            BasicTextField(
                value = displayed,
                onValueChange = { updated ->
                    if (updated.text.canReplaceInput(state.text, 4096)) {
                        editorValue = updated
                        if (updated.text != state.text) eventHandler(TopicChatViewEvent.OnComposerEdited(updated.text))
                    }
                },
                modifier = Modifier.weight(1f).heightIn(min = dimensions.minimumTouchTarget)
                    .padding(horizontal = spacing.medium, vertical = spacing.compact)
                    .semantics { contentDescription = label },
                enabled = isEnabled,
                readOnly = state.isSending || isReadOnly,
                textStyle = typography.body.copy(color = colors.textPrimary),
                cursorBrush = SolidColor(colors.accent),
                maxLines = if (LocalDensity.current.fontScale >= 1.5f) 2 else 4,
                decorationBox = { innerTextField ->
                    if (state.text.isEmpty()) BasicText(placeholder, style = typography.body.copy(color = colors.textSecondary))
                    innerTextField()
                },
            )
            val sendLabel = stringResource(if (state.issue == ChatComposerIssue.Uncertain) Res.string.chat_resend else Res.string.chat_send)
            val sendingLabel = stringResource(Res.string.action_in_progress)
            val canSend = isEnabled && isOnline && state.canSend && !state.isSending
            Box(
                modifier = Modifier.size(dimensions.minimumTouchTarget).clip(CircleShape)
                    .background(if (canSend || state.isSending) colors.primaryActionBackground else colors.disabledActionBackground)
                    .clickable(enabled = canSend, role = Role.Button) { eventHandler(TopicChatViewEvent.OnSend) }
                    .semantics {
                        contentDescription = sendLabel
                        if (state.isSending) stateDescription = sendingLabel
                    },
                contentAlignment = Alignment.Center,
            ) {
                if (state.isSending) RoyLoadingIndicator(colors.primaryActionContent, Modifier.size(dimensions.iconSize))
                else Image(
                    painter = painterResource(Res.drawable.chat_send_glyph),
                    contentDescription = null,
                    modifier = Modifier.size(spacing.comfortable),
                    colorFilter = ColorFilter.tint(colors.primaryActionContent),
                )
            }
        }
    }
}

@Composable
private fun ComposerNotice(text: String, isError: Boolean) {
    val colors = RoyTheme.colors
    BasicText(
        text,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        style = RoyTheme.typography.bodySmall.copy(color = if (isError) colors.error else colors.textPrimary),
    )
}
