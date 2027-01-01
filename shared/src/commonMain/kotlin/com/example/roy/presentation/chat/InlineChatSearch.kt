package com.example.roy.presentation.chat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import com.example.roy.domain.chat.ChatMessage
import com.example.roy.presentation.components.ScreenBackButton
import com.example.roy.presentation.components.SecondaryButton
import com.example.roy.presentation.components.feedback.ErrorState
import com.example.roy.presentation.components.fields.AppTextField
import com.example.roy.presentation.components.fields.SearchGlyph
import com.example.roy.presentation.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.chat_search_clear
import roy.shared.generated.resources.chat_search_close
import roy.shared.generated.resources.chat_search_empty
import roy.shared.generated.resources.chat_search_field
import roy.shared.generated.resources.chat_search_more
import roy.shared.generated.resources.chat_search_unavailable

@Composable
internal fun InlineChatSearchHeader(
    state: TopicChatSearch,
    eventHandler: (TopicChatViewEvent) -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(AppTheme.dimensions.spacing.small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ScreenBackButton(
            onClick = {
                focusManager.clearFocus()
                keyboard?.hide()
                eventHandler(TopicChatViewEvent.OnBack)
            },
            contentDescription = stringResource(Res.string.chat_search_close),
        )
        AppTextField(
            value = state.query,
            maxLength = 256,
            modifier = Modifier.weight(1f),
            label = "",
            contentDescription = stringResource(Res.string.chat_search_field),
            isCompact = true,
            onValueChange = { eventHandler(TopicChatViewEvent.OnSearchQueryChanged(it)) },
            errorText = state.issue?.takeIf { it == TopicChatIssue.SearchQuery }?.let { stringResource(it.stringResource) },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            onImeAction = { eventHandler(TopicChatViewEvent.OnSearchSubmitted) },
            trailingContent = {
                if (state.query.isEmpty()) {
                    Box(
                        modifier = Modifier.size(AppTheme.dimensions.minimumTouchTarget),
                        contentAlignment = Alignment.Center,
                    ) { SearchGlyph() }
                } else {
                    ChatDialogCloseButton(
                        label = stringResource(Res.string.chat_search_clear),
                        onClose = { eventHandler(TopicChatViewEvent.OnSearchQueryChanged("")) },
                    )
                }
            },
        )
    }
}

@Composable
internal fun InlineChatSearchResults(
    state: TopicChatSearch,
    currentUserId: String?,
    eventHandler: (TopicChatViewEvent) -> Unit,
) {
    val colors = AppTheme.colors
    val typography = AppTheme.typography
    val spacing = AppTheme.dimensions.spacing
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = spacing.small),
        verticalArrangement = Arrangement.spacedBy(spacing.small),
    ) {
        items(state.results, key = ChatMessage::id) { message ->
            TopicChatMessageCard(message, currentUserId, isReportEnabled = false, eventHandler = eventHandler)
        }
        item(key = "search-status") {
            when {
                state.isLoading -> {
                    // Keep existing results and the disabled paging action during a request.
                    // Initial search stays neutral until a result or error is known.
                    if (state.nextCursor != null) SecondaryButton(
                        text = stringResource(Res.string.chat_search_more),
                        onClick = { eventHandler(TopicChatViewEvent.OnSearchMore) },
                        isEnabled = false,
                    )
                }
                state.issue != null && state.issue != TopicChatIssue.SearchQuery -> ErrorState(
                    stringResource(if (state.issue == TopicChatIssue.Unavailable) Res.string.chat_search_unavailable else state.issue.stringResource),
                    true,
                    { eventHandler(if (state.nextCursor == null) TopicChatViewEvent.OnSearchSubmitted else TopicChatViewEvent.OnSearchMore) },
                )
                state.hasSearched && state.results.isEmpty() -> BasicText(
                    stringResource(Res.string.chat_search_empty),
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    style = typography.body.copy(color = colors.textSecondary),
                )
                state.nextCursor != null -> SecondaryButton(
                    text = stringResource(Res.string.chat_search_more),
                    onClick = { eventHandler(TopicChatViewEvent.OnSearchMore) },
                )
            }
        }
    }
}
