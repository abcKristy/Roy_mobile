package com.example.roy.presentation.points.create

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.text.style.TextAlign
import org.jetbrains.compose.resources.painterResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.auth_back
import roy.shared.generated.resources.startup_logo
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.roy.domain.points.OTHER_TOPIC_KEY
import com.example.roy.presentation.components.PrimaryButton
import com.example.roy.presentation.components.SecondaryButton
import com.example.roy.presentation.components.TertiaryButton
import com.example.roy.presentation.components.fields.RoyTextField
import com.example.roy.presentation.theme.RoyTheme

internal data class CreatePointText(
    val title: String,
    val topicsSubtitle: String,
    val searchTopics: String,
    val noTopics: String,
    val addTopic: String,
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
    val other: String,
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
    val spacing = RoyTheme.dimensions.spacing
    val contentScroll = key(viewState.step) { rememberScrollState() }
    val canLeave = !viewState.isSubmitting && !viewState.isCreated
    val isEditable = canLeave && !viewState.hasUncertainAttempt
    val hasSubmitError = viewState.hasUncertainAttempt ||
        viewState.issue == CreatePointIssue.Connection || viewState.issue == CreatePointIssue.Unavailable
    when {
        viewState.isSubmitting || viewState.isCreated -> CreatePointPublishing(text)
        hasSubmitError -> CreatePointSubmissionError(viewState, text, eventHandler)
        else -> Column(
            Modifier.fillMaxSize().background(RoyTheme.colors.background).imePadding()
                .padding(horizontal = spacing.comfortable),
        ) {
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(contentScroll)
                    .padding(bottom = spacing.medium),
                verticalArrangement = Arrangement.spacedBy(spacing.large),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.small)) {
                    CreatePointToolbar(text, canLeave, viewState.step == CreatePointStep.Topics, eventHandler)
                    BasicText(
                        if (viewState.step == CreatePointStep.Topics) text.title else text.reviewTitle,
                        Modifier.semantics { heading() },
                        style = RoyTheme.typography.headingLarge.copy(color = RoyTheme.colors.textPrimary),
                    )
                    CreatePointBody(if (viewState.step == CreatePointStep.Topics) text.topicsSubtitle else text.reviewSubtitle)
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
                        if (viewState.isLoadingPresets) CreatePointBody(text.presetsLoading)
                        if (viewState.hasPresetError) {
                            CreatePointError(text.presetsFailure)
                            TertiaryButton(text.retry, { eventHandler(CreatePointViewEvent.OnReloadPresets) }, isEnabled = isEditable)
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
    val dimensions = RoyTheme.dimensions
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(dimensions.minimumTouchTarget)
                .clickable(enabled = canLeave, role = Role.Button) { eventHandler(CreatePointViewEvent.OnClose) },
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(Res.drawable.auth_back),
                contentDescription = text.close,
                modifier = Modifier.size(dimensions.iconSize),
                colorFilter = ColorFilter.tint(RoyTheme.colors.textPrimary),
            )
        }
        Box(Modifier.weight(1f))
        if (isChoosingTopic) TertiaryButton(
            label = text.addTopic,
            onClick = { eventHandler(CreatePointViewEvent.OnSelectPreset(OTHER_TOPIC_KEY)) },
            isEnabled = canLeave,
        )
    }
}

@Composable
private fun CreatePointReviewCard(content: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxWidth().background(RoyTheme.colors.surface, RoundedCornerShape(RoyTheme.dimensions.radii.card))
            .padding(RoyTheme.dimensions.spacing.medium),
        verticalArrangement = Arrangement.spacedBy(RoyTheme.dimensions.spacing.small),
    ) { content() }
}

@Composable
private fun CreatePointPublishing(text: CreatePointText) {
    val colors = RoyTheme.colors
    val spacing = RoyTheme.dimensions.spacing
    Column(
        Modifier.fillMaxSize().background(colors.background).padding(spacing.comfortable)
            .semantics { progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate },
        verticalArrangement = Arrangement.spacedBy(spacing.space64, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Static representation of C10. No new motion or success state is inferred from the source.
        Canvas(Modifier.size(180.dp, 32.dp)) {
            val dotColors = listOf(colors.primaryGradient.start, colors.primaryGradient.end,
                colors.primaryGradient.start, colors.primaryGradient.end, colors.geo, colors.primaryGradient.end)
            dotColors.forEachIndexed { index, color ->
                drawCircle(color, radius = (if (index == 4) 8f else 10f).dp.toPx(),
                    center = Offset(size.width * (index + 0.5f) / 6f, size.height * (if (index in 2..4) 0.65f else 0.35f)))
            }
        }
        BasicText(
            text.publishing,
            Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            style = RoyTheme.typography.bodySmall.copy(color = colors.textSecondary, textAlign = TextAlign.Center),
        )
    }
}

@Composable
private fun CreatePointSubmissionError(
    state: CreatePointViewState,
    text: CreatePointText,
    eventHandler: (CreatePointViewEvent) -> Unit,
) {
    val spacing = RoyTheme.dimensions.spacing
    Column(Modifier.fillMaxSize().background(RoyTheme.colors.background).padding(horizontal = spacing.comfortable)) {
        CreatePointToolbar(text, canLeave = true, isChoosingTopic = false, eventHandler = eventHandler)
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
                    style = RoyTheme.typography.bodySmall.copy(color = RoyTheme.colors.textSecondary, textAlign = TextAlign.Center))
                text.issue?.let {
                    BasicText(it, Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                        style = RoyTheme.typography.bodySmall.copy(color = RoyTheme.colors.textSecondary, textAlign = TextAlign.Center))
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
    Column(verticalArrangement = Arrangement.spacedBy(RoyTheme.dimensions.spacing.small)) {
        CreatePointHeading(text.quotaTitle)
        text.weekQuota?.let { CreatePointBody(it) }
        text.monthQuota?.let { CreatePointBody(it) }
        text.blockedUntil?.let { CreatePointError(it) }
        if (state.isLoadingContext) CreatePointBody(text.quotaLoading)
        if (state.hasContextError) CreatePointError(text.quotaError)
        if (!state.isLoadingContext && (state.hasContextError || state.blockedUntil != null)) {
            TertiaryButton(
                label = text.retry,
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
    val dimensions = RoyTheme.dimensions
    Column(verticalArrangement = Arrangement.spacedBy(dimensions.spacing.large)) {
        CreatePointTopicSearch(state.topicQuery, text.searchTopics, isEditable) {
            eventHandler(CreatePointViewEvent.OnSearchTopics(it))
        }
        when {
            state.isLoadingPresets -> CreatePointBody(text.presetsLoading)
            state.hasPresetError -> {
                CreatePointError(text.presetsFailure)
                TertiaryButton(text.retry, { eventHandler(CreatePointViewEvent.OnReloadPresets) }, isEnabled = isEditable)
            }
            else -> Column(
                Modifier.fillMaxWidth().selectableGroup(),
                verticalArrangement = Arrangement.spacedBy(dimensions.spacing.small),
            ) {
                val matching = state.presets.filter { it.key != OTHER_TOPIC_KEY && it.label.contains(state.topicQuery.trim(), ignoreCase = true) }
                if (matching.isEmpty()) CreatePointBody(text.noTopics)
                for (preset in matching) {
                    CreateTopicOption(preset.label, state.draft.topic?.presetKey == preset.key, isEditable) {
                        eventHandler(CreatePointViewEvent.OnSelectPreset(preset.key))
                    }
                }
                val topic = state.draft.topic
                if (topic?.presetKey == OTHER_TOPIC_KEY) {
                    CreateTopicOption(topic.customLabel ?: text.other, true, isEditable) {
                        eventHandler(CreatePointViewEvent.OnSelectPreset(OTHER_TOPIC_KEY))
                    }
                }
            }
        }
        text.topicError?.let { CreatePointError(it) }
    }
}

/** A single-line search slot, local to this preset picker; query is owned by MVI state. */
@Composable
private fun CreatePointTopicSearch(query: String, label: String, isEnabled: Boolean, onQuery: (String) -> Unit) {
    val colors = RoyTheme.colors
    val spacing = RoyTheme.dimensions.spacing
    BasicTextField(
        value = query,
        onValueChange = onQuery,
        enabled = isEnabled,
        modifier = Modifier.fillMaxWidth().semantics { contentDescription = label },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        textStyle = RoyTheme.typography.body.copy(color = colors.textPrimary),
        cursorBrush = SolidColor(colors.accent),
        decorationBox = { innerField ->
            Row(
                Modifier.fillMaxWidth().heightIn(min = RoyTheme.dimensions.minimumTouchTarget)
                    .background(colors.surface, RoundedCornerShape(RoyTheme.dimensions.radii.textField))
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
                    if (query.isEmpty()) BasicText(label, style = RoyTheme.typography.body.copy(color = colors.textSecondary))
                    innerField()
                }
            }
        },
    )
}

@Composable
private fun CreateTopicOption(label: String, isSelected: Boolean, isEnabled: Boolean, onClick: () -> Unit) {
    val dimensions = RoyTheme.dimensions
    val colors = RoyTheme.colors
    val shape = RoundedCornerShape(dimensions.radii.button)
    Box(
        Modifier.fillMaxWidth().heightIn(min = 56.dp)
            .background(colors.surface, shape)
            .border(1.dp, if (isSelected) colors.accent else colors.outline, shape)
            .selectable(selected = isSelected, enabled = isEnabled, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = dimensions.spacing.medium, vertical = dimensions.spacing.compact),
        contentAlignment = Alignment.CenterStart,
    ) {
        BasicText(label, style = RoyTheme.typography.button.copy(color = if (isEnabled) colors.textPrimary else colors.textDisabled))
    }
}

@Composable
private fun AddressOverview(
    state: CreatePointViewState,
    text: CreatePointText,
    isEditable: Boolean,
    eventHandler: (CreatePointViewEvent) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(RoyTheme.dimensions.spacing.small)) {
        CreatePointHeading(text.addressTitle)
        if (state.draft.address.isNotBlank()) {
            CreatePointBody(state.draft.address)
        } else {
            CreatePointBody(text.addressSuggestionStatus)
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
internal fun EditCreatePointFieldDialog(
    title: String,
    body: String?,
    label: String,
    text: String,
    fieldError: String?,
    count: String,
    confirm: String,
    cancel: String,
    eventHandler: (CreatePointViewEvent) -> Unit,
) {
    CreatePointDialogFrame(title, confirm, cancel, eventHandler) {
        if (body != null) CreatePointBody(body)
        val focus = remember { FocusRequester() }
        RoyTextField(
            value = text,
            label = label,
            onValueChange = { eventHandler(CreatePointViewEvent.OnEditDialogText(it)) },
            modifier = Modifier.focusRequester(focus),
            errorText = fieldError,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            onImeAction = { eventHandler(CreatePointViewEvent.OnConfirmDialog) },
        )
        CreatePointBody(count)
        LaunchedEffect(focus) { focus.requestFocus() }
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
        val dimensions = RoyTheme.dimensions
        Column(
            modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth().imePadding()
                .background(RoyTheme.colors.surfaceElevated, RoundedCornerShape(dimensions.radii.dialog))
                .verticalScroll(rememberScrollState()).padding(dimensions.spacing.large),
            verticalArrangement = Arrangement.spacedBy(dimensions.spacing.compact),
        ) {
            CreatePointHeading(title)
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
        style = RoyTheme.typography.headingSmall.copy(color = RoyTheme.colors.textPrimary),
    )
}

@Composable
private fun CreatePointBody(text: String) {
    BasicText(text, style = RoyTheme.typography.body.copy(color = RoyTheme.colors.textSecondary))
}

@Composable
private fun CreatePointError(text: String) {
    BasicText(
        text,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        style = RoyTheme.typography.bodySmall.copy(color = RoyTheme.colors.error),
    )
}
