package com.example.roy.presentation.filters

import com.example.roy.domain.auth.canReplaceInput
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.roy.domain.points.MAX_CUSTOM_TOPIC_LENGTH
import com.example.roy.domain.points.OTHER_TOPIC_KEY
import com.example.roy.presentation.components.AppHeaderFormat
import com.example.roy.presentation.components.AppScreenHeader
import com.example.roy.presentation.components.PrimaryButton
import com.example.roy.presentation.components.TertiaryButton
import com.example.roy.presentation.components.feedback.ErrorState
import com.example.roy.presentation.components.feedback.LoadingMode
import com.example.roy.presentation.components.feedback.LoadingState
import com.example.roy.presentation.components.fields.AppTextField
import com.example.roy.presentation.core.pointTopicChoices
import com.example.roy.presentation.theme.AppTheme
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.*

private const val MaxPeople = 50

@Composable
internal fun MapFilterView(
    viewState: MapFilterViewState,
    eventHandler: (MapFilterEvent) -> Unit,
) {
    val spacing = AppTheme.dimensions.spacing
    val colors = AppTheme.colors
    val isEnabled = !viewState.isSubmitting
    val canApply = viewState.isRangeValid && viewState.isLabelValid && isEnabled
    val hasSelection = viewState.topicKey != null || viewState.peopleMin != "0" || viewState.peopleMax != "50"
    val topics = pointTopicChoices(viewState.presets, stringResource(Res.string.point_own_topic))
    Column(
        Modifier.fillMaxSize().background(colors.background).navigationBarsPadding()
            .padding(horizontal = spacing.comfortable).padding(top = spacing.medium),
    ) {
        AppScreenHeader(
            title = stringResource(Res.string.map_filter_title),
            format = AppHeaderFormat.Sheet,
            actions = {
                Box(
                    Modifier.size(AppTheme.dimensions.minimumTouchTarget)
                        .clickable(enabled = isEnabled, role = Role.Button) { eventHandler(MapFilterEvent.OnBack) },
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painterResource(Res.drawable.registration_close),
                        stringResource(Res.string.map_filter_close),
                        Modifier.size(AppTheme.dimensions.iconSize),
                        colorFilter = ColorFilter.tint(colors.textPrimary),
                    )
                }
            },
        )
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(top = spacing.medium),
            verticalArrangement = Arrangement.spacedBy(spacing.large),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.small)) {
                FilterSectionTitle(stringResource(Res.string.map_filter_topic))
                BasicText(
                    stringResource(if (viewState.topicKey == null) Res.string.map_filter_any_topic else Res.string.map_filter_selected),
                    Modifier.fillMaxWidth().heightIn(min = AppTheme.dimensions.minimumTouchTarget)
                        .clickable(enabled = isEnabled, role = Role.Button) { eventHandler(MapFilterEvent.OnTopic(null)) }
                        .wrapContentHeight(Alignment.CenterVertically),
                    style = AppTheme.typography.bodySmall.copy(color = colors.textSecondary),
                )
                BoxWithConstraints(Modifier.selectableGroup()) {
                    val columns = if (maxWidth >= 320.dp && LocalDensity.current.fontScale < 1.3f) 2 else 1
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.small)) {
                        topics.chunked(columns).forEach { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(spacing.small)) {
                                row.forEach { preset ->
                                    FilterTopicChoice(
                                        label = preset.label,
                                        selected = viewState.topicKey == preset.key,
                                        enabled = isEnabled,
                                        modifier = Modifier.weight(1f),
                                        onClick = {
                                            eventHandler(MapFilterEvent.OnTopic(preset.key.takeUnless { viewState.topicKey == it }))
                                        },
                                    )
                                }
                                if (row.size < columns) Box(Modifier.weight(1f))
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
                        isRetryEnabled = isEnabled,
                        onRetry = { eventHandler(MapFilterEvent.OnRetryPresets) },
                    )
                }
                if (viewState.topicKey == OTHER_TOPIC_KEY) {
                    AppTextField(
                        value = viewState.customLabel,
                        maxLength = MAX_CUSTOM_TOPIC_LENGTH,
                        label = stringResource(Res.string.map_filter_custom),
                        onValueChange = { eventHandler(MapFilterEvent.OnCustomLabel(it)) },
                        isEnabled = isEnabled,
                        errorText = if (viewState.isLabelValid) null else stringResource(Res.string.map_filter_label_error),
                    )
                }
            }
            Column {
                val rangeError = if (viewState.isRangeValid) null else stringResource(Res.string.map_filter_range_error)
                FilterSectionTitle(stringResource(Res.string.map_filter_people))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(spacing.medium)) {
                    FilterPeopleInput(
                        value = viewState.peopleMin,
                        label = stringResource(Res.string.map_filter_min),
                        description = stringResource(Res.string.map_filter_min_description),
                        errorText = rangeError,
                        enabled = isEnabled,
                        modifier = Modifier.weight(1f),
                        onValueChange = { eventHandler(MapFilterEvent.OnPeopleMin(it)) },
                    )
                    FilterPeopleInput(
                        value = viewState.peopleMax,
                        label = stringResource(Res.string.map_filter_max),
                        description = stringResource(Res.string.map_filter_max_description),
                        errorText = rangeError,
                        enabled = isEnabled,
                        modifier = Modifier.weight(1f),
                        alignEnd = true,
                        onValueChange = { eventHandler(MapFilterEvent.OnPeopleMax(it)) },
                    )
                }
                if (rangeError == null) {
                    FilterPeopleRange(
                        min = viewState.peopleMin.toInt(),
                        max = viewState.peopleMax.toInt(),
                        enabled = isEnabled,
                        onRangeChange = { min, max -> eventHandler(MapFilterEvent.OnPeopleRange(min, max)) },
                    )
                } else {
                    BasicText(
                        rangeError,
                        style = AppTheme.typography.bodySmall.copy(color = colors.error),
                    )
                }
            }
        }
        Column(
            Modifier.fillMaxWidth().padding(top = spacing.small, bottom = spacing.large),
            verticalArrangement = Arrangement.spacedBy(spacing.small),
        ) {
            PrimaryButton(
                text = stringResource(Res.string.map_filter_apply),
                onClick = { eventHandler(MapFilterEvent.OnApply) },
                modifier = Modifier.fillMaxWidth(),
                isEnabled = canApply,
                isSubmitting = viewState.isSubmitting,
            )
            if (hasSelection) {
                TertiaryButton(
                    stringResource(Res.string.map_filter_reset),
                    { eventHandler(MapFilterEvent.OnReset) },
                    modifier = Modifier.fillMaxWidth(),
                    isEnabled = isEnabled,
                )
            }
        }
    }
}

@Composable
private fun FilterSectionTitle(text: String) {
    BasicText(
        text, Modifier.semantics { heading() },
        style = AppTheme.typography.body.copy(color = AppTheme.colors.textPrimary, fontWeight = FontWeight.SemiBold),
    )
}

@Composable
private fun FilterTopicChoice(label: String, selected: Boolean, enabled: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val colors = AppTheme.colors
    val spacing = AppTheme.dimensions.spacing
    val shape = RoundedCornerShape(AppTheme.dimensions.radii.pill)
    Box(
        modifier.fillMaxWidth().heightIn(min = AppTheme.dimensions.minimumTouchTarget)
            .clip(shape).background(if (selected) colors.primaryActionBackground else colors.background)
            .border(1.dp, if (selected) colors.primaryActionBackground else colors.outline, shape)
            .selectable(selected, enabled = enabled, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = spacing.medium, vertical = spacing.small),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(
            label,
            style = AppTheme.typography.bodySmall.copy(
                color = if (selected) colors.primaryActionContent else colors.textPrimary,
                fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center,
            ),
        )
    }
}

@Composable
private fun FilterPeopleInput(
    value: String,
    label: String,
    description: String,
    errorText: String?,
    enabled: Boolean,
    modifier: Modifier,
    alignEnd: Boolean = false,
    onValueChange: (String) -> Unit,
) {
    var editorValue by remember { mutableStateOf(TextFieldValue(value)) }
    val displayed = if (editorValue.text == value) editorValue else editorValue.copy(text = value)
    Row(
        modifier.heightIn(min = AppTheme.dimensions.minimumTouchTarget),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (alignEnd) Arrangement.End else Arrangement.Start,
    ) {
        BasicText(
            label, Modifier.clearAndSetSemantics {},
            style = AppTheme.typography.bodySmall.copy(color = AppTheme.colors.textPrimary, fontWeight = FontWeight.SemiBold),
        )
        BasicTextField(
            value = displayed,
            onValueChange = { updated ->
                if (updated.text.canReplaceInput(value, 2)) {
                    editorValue = updated
                    if (updated.text != value) onValueChange(updated.text)
                }
            },
            enabled = enabled, singleLine = true,
            modifier = Modifier.width(56.dp).heightIn(min = AppTheme.dimensions.minimumTouchTarget)
                .semantics {
                    contentDescription = description
                    errorText?.let { error(it) }
                },
            textStyle = AppTheme.typography.bodySmall.copy(
                color = AppTheme.colors.textPrimary, fontWeight = FontWeight.SemiBold,
                textAlign = if (alignEnd) TextAlign.End else TextAlign.Start,
            ),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            cursorBrush = SolidColor(AppTheme.colors.pin),
            decorationBox = { inner -> Box(Modifier.padding(start = AppTheme.dimensions.spacing.extraSmall), contentAlignment = Alignment.Center) { inner() } },
        )
    }
}

@Composable
private fun FilterPeopleRange(min: Int, max: Int, enabled: Boolean, onRangeChange: (Int, Int) -> Unit) {
    val colors = AppTheme.colors
    val target = AppTheme.dimensions.minimumTouchTarget
    val labelHeight = AppTheme.dimensions.spacing.large
    BoxWithConstraints(Modifier.fillMaxWidth().height(target + labelHeight)) {
        val travel = (maxWidth - target).coerceAtLeast(1.dp)
        val travelPx = with(LocalDensity.current) { travel.toPx() }
        androidx.compose.foundation.Canvas(Modifier.fillMaxWidth().height(target).align(Alignment.BottomCenter)) {
            val inset = target.toPx() / 2
            val y = size.height / 2
            val start = inset + (size.width - 2 * inset) * min / MaxPeople
            val end = inset + (size.width - 2 * inset) * max / MaxPeople
            drawLine(colors.outline, androidx.compose.ui.geometry.Offset(inset, y), androidx.compose.ui.geometry.Offset(size.width - inset, y), 2.dp.toPx())
            drawLine(colors.pin, androidx.compose.ui.geometry.Offset(start, y), androidx.compose.ui.geometry.Offset(end, y), 3.dp.toPx())
        }
        FilterRangeThumb(
            value = min, bounds = 0..max, enabled = enabled,
            label = stringResource(Res.string.map_filter_min_description), travelPx = travelPx,
            modifier = Modifier.offset { IntOffset((travelPx * min / MaxPeople).roundToInt(), 0) },
            onValueChange = { onRangeChange(it, max) },
        )
        FilterRangeThumb(
            value = max, bounds = min..MaxPeople, enabled = enabled,
            label = stringResource(Res.string.map_filter_max_description), travelPx = travelPx,
            modifier = Modifier.offset { IntOffset((travelPx * max / MaxPeople).roundToInt(), 0) },
            onValueChange = { onRangeChange(min, it) },
        )
    }
}

@Composable
private fun FilterRangeThumb(
    value: Int, bounds: IntRange, enabled: Boolean, label: String,
    travelPx: Float, modifier: Modifier, onValueChange: (Int) -> Unit,
) {
    var dragValue by remember { mutableFloatStateOf(0f) }
    val latestValue by rememberUpdatedState(value)
    val latestBounds by rememberUpdatedState(bounds)
    val latestOnValueChange by rememberUpdatedState(onValueChange)
    Column(modifier.width(AppTheme.dimensions.minimumTouchTarget), horizontalAlignment = Alignment.CenterHorizontally) {
        BasicText(
            value.toString(), Modifier.height(AppTheme.dimensions.spacing.large).clearAndSetSemantics {},
            style = AppTheme.typography.caption.copy(color = AppTheme.colors.textPrimary),
        )
        Box(
            Modifier.size(AppTheme.dimensions.minimumTouchTarget)
                .semantics {
                    contentDescription = label
                    progressBarRangeInfo = ProgressBarRangeInfo(value.toFloat(), bounds.first.toFloat()..bounds.last.toFloat())
                    if (!enabled) disabled()
                    setProgress { requested ->
                        if (enabled) latestOnValueChange(requested.roundToInt().coerceIn(latestBounds))
                        enabled
                    }
                }
                .draggable(
                    state = rememberDraggableState { delta ->
                        dragValue = (dragValue + delta / travelPx * MaxPeople).coerceIn(latestBounds.first.toFloat(), latestBounds.last.toFloat())
                        latestOnValueChange(dragValue.roundToInt())
                    },
                    orientation = Orientation.Horizontal, enabled = enabled,
                    onDragStarted = { dragValue = latestValue.toFloat() },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Box(Modifier.size(AppTheme.dimensions.spacing.large).background(AppTheme.colors.pin, CircleShape))
        }
    }
}
