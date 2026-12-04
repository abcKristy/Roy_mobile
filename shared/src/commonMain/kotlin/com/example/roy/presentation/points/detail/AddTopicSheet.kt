package com.example.roy.presentation.points.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.roy.domain.points.OTHER_TOPIC_KEY
import com.example.roy.presentation.components.PrimaryButton
import com.example.roy.presentation.components.TertiaryButton
import com.example.roy.presentation.components.feedback.LoadingMode
import com.example.roy.presentation.components.feedback.LoadingState
import com.example.roy.presentation.components.fields.RoyTextField
import com.example.roy.presentation.theme.RoyTheme

@Composable
internal fun AddTopicSheet(
    state: PointDetailState,
    strings: PointDetailStrings,
    eventHandler: (PointDetailEvent) -> Unit,
) {
    val isSubmitting = state.operation == PointDetailOperation.Add
    Dialog(
        onDismissRequest = { eventHandler(PointDetailEvent.OnDialogDismissed) },
        properties = DialogProperties(
            dismissOnBackPress = !isSubmitting,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
        ),
    ) {
        AddTopicCatalogue(state, strings, eventHandler)
    }
}

@Composable
internal fun AddTopicCatalogue(
    state: PointDetailState,
    strings: PointDetailStrings,
    eventHandler: (PointDetailEvent) -> Unit,
) {
    val isSubmitting = state.operation == PointDetailOperation.Add
    val spacing = RoyTheme.dimensions.spacing
    val topicScroll = rememberScrollState()
    val scrollScope = rememberCoroutineScope()
    LaunchedEffect(state.presetKey) {
        if (state.presetKey == OTHER_TOPIC_KEY) topicScroll.scrollTo(0)
    }
    val visiblePresets = state.presets.filter { it.label.contains(state.topicQuery.trim(), ignoreCase = true) }
    Column(
        modifier = Modifier.fillMaxSize().background(RoyTheme.colors.background)
            .safeDrawingPadding().imePadding().padding(horizontal = spacing.comfortable),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.compact),
    ) {
        Column(
            Modifier.widthIn(max = 560.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(spacing.compact),
        ) {
            PointDetailHeader(
                title = strings.topicsTitle,
                backLabel = strings.back,
                isEnabled = !isSubmitting,
                onBack = { eventHandler(PointDetailEvent.OnDialogDismissed) },
                actions = {
                    TertiaryButton(
                        label = strings.add,
                        onClick = {
                            eventHandler(PointDetailEvent.OnCustomTopicRequested)
                            scrollScope.launch { topicScroll.animateScrollTo(0) }
                        },
                        isEnabled = !state.isBusy && state.isOnline && state.presets.any { it.key == OTHER_TOPIC_KEY },
                    )
                },
            )
            RoyTextField(
                value = state.topicQuery,
                label = strings.topicSearch,
                onValueChange = { eventHandler(PointDetailEvent.OnTopicQueryChanged(it)) },
                modifier = Modifier.fillMaxWidth(),
                isEnabled = !state.isBusy,
                isCompact = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            )
        }
        Column(
            modifier = Modifier.weight(1f).widthIn(max = 560.dp).fillMaxWidth().verticalScroll(topicScroll),
            verticalArrangement = Arrangement.spacedBy(spacing.small),
        ) {
            if (state.isLoadingPresets) LoadingState(LoadingMode.Inline, strings.loading)
            if (!state.isLoadingPresets && state.presets.isNotEmpty() && visiblePresets.isEmpty()) {
                BasicText(strings.noMatchingTopics, style = RoyTheme.typography.body.copy(color = RoyTheme.colors.textSecondary))
            }
            // Preserve the existing custom-label editor in this host; no nested dialog.
            if (state.presetKey == OTHER_TOPIC_KEY) {
                RoyTextField(
                    value = state.customLabel,
                    label = strings.customLabel,
                    onValueChange = { eventHandler(PointDetailEvent.OnCustomLabelChanged(it)) },
                    isEnabled = !isSubmitting,
                    errorText = strings.sheetError.takeIf { state.sheetError == PointDetailError.InvalidTopic },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    onImeAction = { eventHandler(PointDetailEvent.OnAddConfirmed) },
                )
            }
            for (preset in visiblePresets) {
                PointTopicRow(
                    label = preset.label,
                    isSelected = preset.key == state.presetKey,
                    isEnabled = !state.isBusy,
                    onClick = { eventHandler(PointDetailEvent.OnPresetSelected(preset.key)) },
                    isCatalogue = true,
                    metadata = strings.existing.takeIf {
                        preset.key != OTHER_TOPIC_KEY && state.point?.topics?.any { it.presetKey == preset.key } == true
                    },
                )
            }
            strings.sheetError?.takeUnless {
                state.sheetError == PointDetailError.InvalidTopic && state.presetKey == OTHER_TOPIC_KEY
            }?.let { error ->
                BasicText(
                    error,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    style = RoyTheme.typography.body.copy(color = RoyTheme.colors.error),
                )
            }
        }
        if (state.presets.isEmpty() && !state.isLoadingPresets) {
            PrimaryButton(
                text = strings.retry,
                onClick = { eventHandler(PointDetailEvent.OnPresetsRetry) },
                modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth().padding(bottom = spacing.medium),
                isEnabled = state.isOnline && !state.isBusy,
            )
        } else {
            val isExistingPreset = state.presetKey != OTHER_TOPIC_KEY &&
                state.point?.topics?.any { it.presetKey == state.presetKey } == true
            PrimaryButton(
                text = if (isExistingPreset) strings.selectExisting else strings.addToPoint,
                onClick = { eventHandler(PointDetailEvent.OnAddConfirmed) },
                modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth().padding(bottom = spacing.medium),
                isEnabled = state.isOnline && !state.isBusy && state.presetKey != null,
                isSubmitting = isSubmitting,
            )
        }
    }
}