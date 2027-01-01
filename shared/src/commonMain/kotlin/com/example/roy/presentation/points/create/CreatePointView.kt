package com.example.roy.presentation.points.create

import com.example.roy.domain.auth.canReplaceInput
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import org.jetbrains.compose.resources.painterResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.startup_logo
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.roy.domain.points.OTHER_TOPIC_KEY
import com.example.roy.presentation.components.feedback.LoadingMode
import com.example.roy.presentation.components.feedback.LoadingState
import com.example.roy.presentation.components.ScreenBackButton
import com.example.roy.presentation.components.AppScreenHeader
import com.example.roy.presentation.components.AppHeaderFormat
import com.example.roy.presentation.components.PrimaryButton
import com.example.roy.presentation.components.SecondaryButton
import com.example.roy.presentation.components.TertiaryButton
import com.example.roy.presentation.theme.AppTheme

internal data class CreatePointText(
    val title: String,
    val searchTopics: String,
    val noTopics: String,
    val ownTopic: String,
    val changeTopic: String,
    val reviewTitle: String,
    val reviewSubtitle: String,
    val publishing: String,
    val creationFailed: String,
    val retryCreation: String,
    val coordinates: String,
    val topicTitle: String,
    val presetsLoading: String,
    val presetsFailure: String,
    val topicError: String?,
    val addressTitle: String,
    val addressSuggestionStatus: String,
    val acceptSuggestion: String,
    val editAddress: String,
    val addressError: String?,
    val quotaTitle: String,
    val weekQuota: String?,
    val monthQuota: String?,
    val blockedUntil: String?,
    val quotaLoading: String,
    val quotaError: String,
    val retry: String,
    val publish: String,
    val close: String,
    val issue: String?,
)

@Composable
internal fun CreatePointView(
    viewState: CreatePointViewState,
    text: CreatePointText,
    eventHandler: (CreatePointViewEvent) -> Unit,
) {
    val spacing = AppTheme.dimensions.spacing
    val contentScroll = key(viewState.step) { rememberScrollState() }
    val canLeave = !viewState.isSubmitting && !viewState.isCreated
    val isEditable = canLeave && !viewState.hasUncertainAttempt
    val hasSubmitError = viewState.hasUncertainAttempt ||
        viewState.issue == CreatePointIssue.Connection || viewState.issue == CreatePointIssue.Unavailable
    when {
        viewState.isSubmitting || viewState.isCreated -> CreatePointPublishing(text)
        hasSubmitError -> CreatePointSubmissionError(viewState, text, eventHandler)
        else -> Column(
            Modifier.fillMaxSize().background(AppTheme.colors.background).imePadding()
                .padding(horizontal = spacing.comfortable).padding(top = spacing.medium),
        ) {
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(contentScroll)
                    .padding(bottom = spacing.medium),
                verticalArrangement = Arrangement.spacedBy(spacing.large),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.small)) {
                    CreatePointToolbar(text, canLeave, viewState.step == CreatePointStep.Topics, eventHandler)
                    if (viewState.step == CreatePointStep.Review) CreatePointBody(text.reviewSubtitle)
                }
                if (viewState.step == CreatePointStep.Topics) {
                    TopicOptions(viewState, text, isEditable, eventHandler)
                } else {
                    CreatePointReviewCard {
                        val topic = viewState.draft.topic
                        CreatePointHeading(
                            topic?.customLabel ?: viewState.presets.firstOrNull { it.key == topic?.presetKey }?.label.orEmpty(),
                        )
                        text.topicError?.let { CreatePointError(it) }
                        if (viewState.isLoadingPresets) LoadingState(LoadingMode.Inline, text.presetsLoading)
                        if (viewState.hasPresetError) {
                            CreatePointError(text.presetsFailure)
                            SecondaryButton(text.retry, { eventHandler(CreatePointViewEvent.OnReloadPresets) }, isEnabled = isEditable)
                        }
                        TertiaryButton(
                            label = text.changeTopic,
                            onClick = { eventHandler(CreatePointViewEvent.OnChangeTopic) },
                            isEnabled = isEditable,
                        )
                    }
                    CreatePointReviewCard { AddressOverview(viewState, text, isEditable, eventHandler) }
                    CreatePointReviewCard { QuotaOverview(viewState, text, isEditable, eventHandler) }
                    CreatePointBody(text.coordinates)
                }
            }
            if (viewState.step == CreatePointStep.Review) {
                Column(
                    Modifier.fillMaxWidth().padding(vertical = spacing.small),
                    verticalArrangement = Arrangement.spacedBy(spacing.extraSmall),
                ) {
                    text.issue?.let { CreatePointError(it) }
                    PrimaryButton(
                        text = text.publish,
                        onClick = { eventHandler(CreatePointViewEvent.OnPublish) },
                        modifier = Modifier.fillMaxWidth(),
                        isEnabled = viewState.canPublish,
                    )
                }
            }
        }
    }
}

@Composable
private fun CreatePointToolbar(
    text: CreatePointText,
    canLeave: Boolean,
    isChoosingTopic: Boolean,
    eventHandler: (CreatePointViewEvent) -> Unit,
) {
    val onBack = { eventHandler(CreatePointViewEvent.OnClose) }
    if (isChoosingTopic) {
        ScreenBackButton(onClick = onBack, contentDescription = text.close, isEnabled = canLeave)
        AppScreenHeader(title = text.title, format = AppHeaderFormat.Sheet)
    } else {
        AppScreenHeader(
            title = text.reviewTitle,
            onBack = onBack,
            backLabel = text.close,
            isBackEnabled = canLeave,
            format = AppHeaderFormat.Sheet,
        )
    }
}

@Composable
private fun CreatePointReviewCard(content: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxWidth().background(AppTheme.colors.surface, RoundedCornerShape(AppTheme.dimensions.radii.card))
            .padding(AppTheme.dimensions.spacing.medium),
        verticalArrangement = Arrangement.spacedBy(AppTheme.dimensions.spacing.small),
    ) { content() }
}

@Composable
private fun CreatePointPublishing(text: CreatePointText) {
    LoadingState(
        mode = LoadingMode.Fullscreen,
        contentDescription = text.publishing,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
    )
}

@Composable
private fun CreatePointSubmissionError(
    state: CreatePointViewState,
    text: CreatePointText,
    eventHandler: (CreatePointViewEvent) -> Unit,
) {
    val spacing = AppTheme.dimensions.spacing
    Column(Modifier.fillMaxSize().background(AppTheme.colors.background).padding(horizontal = spacing.comfortable)
        .padding(top = spacing.medium)) {
        ScreenBackButton(
            onClick = { eventHandler(CreatePointViewEvent.OnClose) },
            contentDescription = text.close,
        )
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(vertical = spacing.large),
            verticalArrangement = Arrangement.spacedBy(spacing.space48, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(painterResource(Res.drawable.startup_logo), null, Modifier.size(192.dp))
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(spacing.small),
            ) {
                BasicText(text.creationFailed, Modifier.semantics { heading() },
                    style = AppTheme.typography.bodySmall.copy(color = AppTheme.colors.textSecondary, textAlign = TextAlign.Center))
                text.issue?.let {
                    BasicText(it, Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                        style = AppTheme.typography.bodySmall.copy(color = AppTheme.colors.textSecondary, textAlign = TextAlign.Center))
                }
            }
        }
        PrimaryButton(
            text = text.retryCreation,
            onClick = { eventHandler(CreatePointViewEvent.OnPublish) },
            modifier = Modifier.fillMaxWidth().padding(vertical = spacing.small),
            isEnabled = state.canPublish,
        )
    }
}

@Composable
private fun QuotaOverview(
    state: CreatePointViewState,
    text: CreatePointText,
    isEditable: Boolean,
    eventHandler: (CreatePointViewEvent) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(AppTheme.dimensions.spacing.small)) {
        CreatePointHeading(text.quotaTitle)
        text.weekQuota?.let { CreatePointBody(it) }
        text.monthQuota?.let { CreatePointBody(it) }
        text.blockedUntil?.let { CreatePointError(it) }
        if (state.isLoadingContext) LoadingState(LoadingMode.Inline, text.quotaLoading)
        if (state.hasContextError) CreatePointError(text.quotaError)
        if (!state.isLoadingContext && (state.hasContextError || state.blockedUntil != null)) {
            SecondaryButton(
                text = text.retry,
                onClick = { eventHandler(CreatePointViewEvent.OnReloadContext) },
                isEnabled = isEditable,
            )
        }
    }
}

@Composable
private fun TopicOptions(
    state: CreatePointViewState,
    text: CreatePointText,
    isEditable: Boolean,
    eventHandler: (CreatePointViewEvent) -> Unit,
) {
    val dimensions = AppTheme.dimensions
    Column(verticalArrangement = Arrangement.spacedBy(dimensions.spacing.large)) {
        CreatePointTopicSearch(state.topicQuery, text.searchTopics, isEditable) {
            eventHandler(CreatePointViewEvent.OnSearchTopics(it))
        }
        val matching = if (state.isLoadingPresets || state.hasPresetError) emptyList() else {
            state.presets.filter {
                it.key != OTHER_TOPIC_KEY && it.label.contains(state.topicQuery.trim(), ignoreCase = true)
            }
        }
        val topics = listOf(OTHER_TOPIC_KEY to text.ownTopic) + matching.map { it.key to it.label }
        Column(
            Modifier.fillMaxWidth().selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(dimensions.spacing.small),
        ) {
            for (row in topics.chunked(2)) {
                Row(
                    Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(dimensions.spacing.small),
                ) {
                    for ((key, label) in row) {
                        CreateTopicOption(
                            topicKey = key,
                            label = label,
                            isSelected = state.draft.topic?.presetKey == key,
                            isEnabled = isEditable,
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                        ) {
                            eventHandler(CreatePointViewEvent.OnSelectPreset(key))
                        }
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
        when {
            state.isLoadingPresets -> LoadingState(LoadingMode.Inline, text.presetsLoading)
            state.hasPresetError -> {
                CreatePointError(text.presetsFailure)
                SecondaryButton(text.retry, { eventHandler(CreatePointViewEvent.OnReloadPresets) }, isEnabled = isEditable)
            }
            matching.isEmpty() -> CreatePointBody(text.noTopics)
        }
        text.topicError?.let { CreatePointError(it) }
    }
}

/** A single-line search slot, local to this preset picker; query is owned by MVI state. */
@Composable
private fun CreatePointTopicSearch(query: String, label: String, isEnabled: Boolean, onQuery: (String) -> Unit) {
    var editorValue by remember { mutableStateOf(TextFieldValue(query)) }
    val displayed = if (editorValue.text == query) editorValue else editorValue.copy(text = query)
    val colors = AppTheme.colors
    val spacing = AppTheme.dimensions.spacing
    BasicTextField(
        value = displayed,
        onValueChange = { updated ->
            if (updated.text.canReplaceInput(query, 100)) {
                editorValue = updated
                if (updated.text != query) onQuery(updated.text)
            }
        },
        enabled = isEnabled,
        modifier = Modifier.fillMaxWidth().semantics { contentDescription = label },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        textStyle = AppTheme.typography.body.copy(color = colors.textPrimary),
        cursorBrush = SolidColor(colors.accent),
        decorationBox = { innerField ->
            Row(
                Modifier.fillMaxWidth().heightIn(min = AppTheme.dimensions.minimumTouchTarget)
                    .background(colors.surface, RoundedCornerShape(AppTheme.dimensions.radii.textField))
                    .padding(horizontal = spacing.medium, vertical = spacing.small),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.small),
            ) {
                Canvas(Modifier.size(20.dp)) {
                    drawCircle(colors.textSecondary, radius = size.minDimension * 0.3f,
                        center = Offset(size.width * 0.4f, size.height * 0.4f), style = Stroke(2.dp.toPx()))
                    drawLine(colors.textSecondary, Offset(size.width * 0.62f, size.height * 0.62f),
                        Offset(size.width * 0.9f, size.height * 0.9f), strokeWidth = 2.dp.toPx())
                }
                Box(Modifier.weight(1f)) {
                    if (query.isEmpty()) BasicText(label, style = AppTheme.typography.body.copy(color = colors.textSecondary))
                    innerField()
                }
            }
        },
    )
}

@Composable
private fun CreateTopicOption(
    topicKey: String,
    label: String,
    isSelected: Boolean,
    isEnabled: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val dimensions = AppTheme.dimensions
    val colors = AppTheme.colors
    val shape = RoundedCornerShape(dimensions.radii.button)
    Column(
        modifier.heightIn(min = 112.dp)
            .background(colors.surfaceElevated, shape)
            .border(1.dp, if (isSelected) colors.accent else colors.outline, shape)
            .selectable(selected = isSelected, enabled = isEnabled, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = dimensions.spacing.small, vertical = dimensions.spacing.compact),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(dimensions.spacing.extraSmall, Alignment.CenterVertically),
    ) {
        BasicText(
            text = topicPictogram(topicKey),
            modifier = Modifier.clearAndSetSemantics {},
            style = AppTheme.typography.headingLarge.copy(
                color = if (topicKey == OTHER_TOPIC_KEY) colors.primaryPressed else colors.textPrimary,
                fontSize = 36.sp,
            ),
        )
        BasicText(
            label,
            style = AppTheme.typography.button.copy(
                color = if (isEnabled) colors.textPrimary else colors.textDisabled,
                textAlign = TextAlign.Center,
            ),
        )
    }
}

private fun topicPictogram(key: String): String = when (key) {
    OTHER_TOPIC_KEY -> "+"
    "football" -> "⚽"
    "volleyball" -> "🏐"
    "basketball" -> "🏀"
    "tennis" -> "🎾"
    "running" -> "👟"
    "workout" -> "🏋️"
    "table_tennis" -> "🏓"
    "badminton" -> "🏸"
    "board_games" -> "🎲"
    "mafia" -> "🕵️"
    else -> "🏅"
}

@Composable
private fun AddressOverview(
    state: CreatePointViewState,
    text: CreatePointText,
    isEditable: Boolean,
    eventHandler: (CreatePointViewEvent) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(AppTheme.dimensions.spacing.small)) {
        CreatePointHeading(text.addressTitle)
        if (state.draft.address.isNotBlank()) {
            CreatePointBody(state.draft.address)
        } else {
            if (state.suggestionStatus == AddressSuggestionStatus.Loading) {
                LoadingState(LoadingMode.Inline, text.addressSuggestionStatus)
            } else {
                CreatePointBody(text.addressSuggestionStatus)
            }
            state.suggestion?.let {
                CreatePointBody(it)
                SecondaryButton(
                    text = text.acceptSuggestion,
                    onClick = { eventHandler(CreatePointViewEvent.OnAcceptSuggestion) },
                    modifier = Modifier.fillMaxWidth(),
                    isEnabled = isEditable,
                )
            }
        }
        text.addressError?.let { CreatePointError(it) }
        TertiaryButton(
            label = text.editAddress,
            onClick = { eventHandler(CreatePointViewEvent.OnEditAddress) },
            isEnabled = isEditable,
        )
    }
}

@Composable
internal fun ConfirmCreatePointDialog(
    title: String,
    body: String,
    confirm: String,
    cancel: String?,
    eventHandler: (CreatePointViewEvent) -> Unit,
) {
    CreatePointDialogFrame(title, confirm, cancel, eventHandler) { CreatePointBody(body) }
}

@Composable
private fun CreatePointDialogFrame(
    title: String,
    confirm: String,
    cancel: String?,
    eventHandler: (CreatePointViewEvent) -> Unit,
    content: @Composable () -> Unit,
) {
    Dialog(
        onDismissRequest = { eventHandler(CreatePointViewEvent.OnCancelDialog) },
        properties = DialogProperties(dismissOnClickOutside = false),
    ) {
        val dimensions = AppTheme.dimensions
        Column(
            modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth().imePadding()
                .background(AppTheme.colors.surfaceElevated, RoundedCornerShape(dimensions.radii.dialog))
                .verticalScroll(rememberScrollState()).padding(dimensions.spacing.large),
            verticalArrangement = Arrangement.spacedBy(dimensions.spacing.compact),
        ) {
            AppScreenHeader(title = title, format = AppHeaderFormat.Dialog)
            content()
            PrimaryButton(confirm, { eventHandler(CreatePointViewEvent.OnConfirmDialog) }, Modifier.fillMaxWidth())
            if (cancel != null) {
                SecondaryButton(cancel, { eventHandler(CreatePointViewEvent.OnCancelDialog) }, Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun CreatePointHeading(text: String) {
    BasicText(
        text,
        modifier = Modifier.semantics { heading() },
        style = AppTheme.typography.headingSmall.copy(color = AppTheme.colors.textPrimary),
    )
}

@Composable
private fun CreatePointBody(text: String) {
    BasicText(text, style = AppTheme.typography.body.copy(color = AppTheme.colors.textSecondary))
}

@Composable
private fun CreatePointError(text: String) {
    BasicText(
        text,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        style = AppTheme.typography.bodySmall.copy(color = AppTheme.colors.error),
    )
}
