package com.example.roy.presentation.filters

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import com.example.roy.domain.points.OTHER_TOPIC_KEY
import com.example.roy.presentation.components.PrimaryButton
import com.example.roy.presentation.components.RoyScreenHeader
import com.example.roy.presentation.components.TertiaryButton
import com.example.roy.presentation.components.feedback.ErrorState
import com.example.roy.presentation.components.feedback.LoadingMode
import com.example.roy.presentation.components.feedback.LoadingState
import com.example.roy.presentation.components.fields.RoyTextField
import com.example.roy.presentation.theme.RoyTheme
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.map_filter_any_topic
import roy.shared.generated.resources.map_filter_apply
import roy.shared.generated.resources.map_filter_custom
import roy.shared.generated.resources.map_filter_label_error
import roy.shared.generated.resources.map_filter_loading
import roy.shared.generated.resources.map_filter_max
import roy.shared.generated.resources.map_filter_min
import roy.shared.generated.resources.map_filter_people
import roy.shared.generated.resources.map_filter_presets_failed
import roy.shared.generated.resources.map_filter_range_error
import roy.shared.generated.resources.map_filter_title
import roy.shared.generated.resources.map_filter_topic
import roy.shared.generated.resources.map_reset_filter
import roy.shared.generated.resources.protected_back

@Composable
internal fun MapFilterView(
    viewState: MapFilterViewState,
    eventHandler: (MapFilterEvent) -> Unit,
) {
    val spacing = RoyTheme.dimensions.spacing
    Column(
        Modifier.fillMaxSize().background(RoyTheme.colors.background)
            .imePadding().padding(horizontal = spacing.comfortable),
        verticalArrangement = Arrangement.spacedBy(spacing.medium),
    ) {
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(spacing.medium),
        ) {
            RoyScreenHeader(
                title = stringResource(Res.string.map_filter_title),
                onBack = { eventHandler(MapFilterEvent.OnBack) },
                backLabel = stringResource(Res.string.protected_back),
            )
            BasicText(
                stringResource(Res.string.map_filter_topic),
                style = RoyTheme.typography.body.copy(color = RoyTheme.colors.textPrimary),
            )
            Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(spacing.small)) {
                FilterTopicChoice(
                    stringResource(Res.string.map_filter_any_topic), viewState.topicKey == null,
                ) { eventHandler(MapFilterEvent.OnTopic(null)) }
                BoxWithConstraints {
                    val columns = if (maxWidth >= 340.dp && LocalDensity.current.fontScale < 1.3f) 2 else 1
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.small)) {
                        viewState.presets.chunked(columns).forEach { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(spacing.small)) {
                                row.forEach { preset ->
                                    FilterTopicChoice(preset.label, viewState.topicKey == preset.key, Modifier.weight(1f)) {
                                        eventHandler(MapFilterEvent.OnTopic(preset.key))
                                    }
                                }
                                if (row.size < columns) Box(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
            if (viewState.isLoadingPresets) {
                LoadingState(LoadingMode.Inline, stringResource(Res.string.map_filter_loading))
            }
            if (viewState.hasPresetError) {
                ErrorState(
                    safeMessage = stringResource(Res.string.map_filter_presets_failed),
                    isRetryEnabled = true,
                    onRetry = { eventHandler(MapFilterEvent.OnRetryPresets) },
                )
            }
            if (viewState.topicKey == OTHER_TOPIC_KEY) {
                RoyTextField(
                    viewState.customLabel, stringResource(Res.string.map_filter_custom),
                    { eventHandler(MapFilterEvent.OnCustomLabel(it)) },
                    errorText = if (viewState.isLabelValid) null else stringResource(Res.string.map_filter_label_error),
                )
            }
            BasicText(
                stringResource(Res.string.map_filter_people),
                style = RoyTheme.typography.body.copy(color = RoyTheme.colors.textPrimary),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.small)) {
                val keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                RoyTextField(
                    viewState.peopleMin, stringResource(Res.string.map_filter_min),
                    { eventHandler(MapFilterEvent.OnPeopleMin(it)) },
                    modifier = Modifier.weight(1f), keyboardOptions = keyboardOptions,
                )
                RoyTextField(
                    viewState.peopleMax, stringResource(Res.string.map_filter_max),
                    { eventHandler(MapFilterEvent.OnPeopleMax(it)) },
                    modifier = Modifier.weight(1f), keyboardOptions = keyboardOptions,
                )
            }
            if (!viewState.isRangeValid) {
                BasicText(
                    stringResource(Res.string.map_filter_range_error),
                    style = RoyTheme.typography.bodySmall.copy(color = RoyTheme.colors.error),
                )
            }
        }
        Column(
            Modifier.fillMaxWidth().padding(bottom = spacing.small),
            verticalArrangement = Arrangement.spacedBy(spacing.extraSmall),
        ) {
            TertiaryButton(
                stringResource(Res.string.map_reset_filter),
                { eventHandler(MapFilterEvent.OnReset) },
                modifier = Modifier.fillMaxWidth(),
                isEnabled = !viewState.isSubmitting,
            )
            PrimaryButton(
                stringResource(Res.string.map_filter_apply),
                { eventHandler(MapFilterEvent.OnApply) },
                modifier = Modifier.fillMaxWidth(),
                isEnabled = viewState.isRangeValid && viewState.isLabelValid && !viewState.isSubmitting,
                isSubmitting = viewState.isSubmitting,
            )
        }
    }
}

@Composable
private fun FilterTopicChoice(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val theme = RoyTheme.colors
    val spacing = RoyTheme.dimensions.spacing
    val shape = RoundedCornerShape(RoyTheme.dimensions.radii.pill)
    Row(
        modifier.fillMaxWidth().heightIn(min = RoyTheme.dimensions.minimumTouchTarget)
            .clip(shape)
            .background(if (selected) theme.secondary else theme.background)
            .border(if (selected) 2.dp else 1.dp, if (selected) theme.accent else theme.outline, shape)
            .selectable(selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = spacing.medium, vertical = spacing.compact),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.small),
    ) {
        Box(
            Modifier.size(RoyTheme.dimensions.iconSize).border(2.dp, theme.textPrimary, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) Box(Modifier.size(spacing.compact).background(theme.textPrimary, CircleShape))
        }
        BasicText(label, Modifier.weight(1f), style = RoyTheme.typography.body.copy(color = theme.textPrimary))
    }
}
