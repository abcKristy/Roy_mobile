package com.example.roy.presentation.meetings

import com.example.roy.domain.auth.canReplaceInput
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.error
import androidx.compose.ui.text.input.ImeAction
import roy.shared.generated.resources.meetings_create_date_label
import roy.shared.generated.resources.meetings_create_time_label
import roy.shared.generated.resources.meetings_date
import roy.shared.generated.resources.meetings_time
import roy.shared.generated.resources.meetings_create_date_hint
import roy.shared.generated.resources.meetings_create_time_hint
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.roy.presentation.components.PrimaryButton
import com.example.roy.presentation.components.SecondaryButton
import com.example.roy.presentation.components.TertiaryButton
import com.example.roy.presentation.components.cards.AppCard
import com.example.roy.presentation.components.fields.AppTextField
import com.example.roy.presentation.components.AppHeaderFormat
import com.example.roy.presentation.components.AppScreenHeader
import com.example.roy.presentation.theme.AppTheme
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.meetings_choose
import roy.shared.generated.resources.meetings_choose_date
import roy.shared.generated.resources.meetings_choose_time
import roy.shared.generated.resources.meetings_duration
import roy.shared.generated.resources.meetings_duration_custom
import roy.shared.generated.resources.meetings_duration_minutes
import roy.shared.generated.resources.meetings_minutes
import roy.shared.generated.resources.meetings_submit
import roy.shared.generated.resources.point_detail_cancel
import kotlin.time.Clock

@Composable
internal fun MeetingCreateFields(state: MeetingViewState, eventHandler: (MeetingViewEvent) -> Unit) {
    val draft = state.draft
    val spacing = AppTheme.dimensions.spacing
    Column(verticalArrangement = Arrangement.spacedBy(spacing.compact)) {
        MeetingDateTimeFields(draft, isEnabled = !state.isCreating, eventHandler = eventHandler)
        BasicText(
            text = stringResource(Res.string.meetings_duration),
            style = AppTheme.typography.body.copy(color = AppTheme.colors.textPrimary),
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(spacing.small),
            verticalArrangement = Arrangement.spacedBy(spacing.small),
        ) {
            for (minutes in listOf(60, 90, 120, 180)) {
                MeetingDurationOption(
                    label = stringResource(Res.string.meetings_minutes, minutes),
                    isSelected = draft.durationMinutes == minutes,
                    isEnabled = !state.isCreating,
                    onSelect = { eventHandler(MeetingViewEvent.OnDurationChanged(minutes)) },
                )
            }
            MeetingDurationOption(
                label = stringResource(Res.string.meetings_duration_custom),
                isSelected = draft.durationMinutes == null,
                isEnabled = !state.isCreating,
                onSelect = { eventHandler(MeetingViewEvent.OnDurationChanged(null)) },
            )
        }
        if (draft.durationMinutes == null) {
            AppTextField(
                value = draft.customMinutes,
                // The draft parses positive Int minutes; there is no smaller duration maximum.
                maxLength = 10,
                label = stringResource(Res.string.meetings_duration_minutes),
                onValueChange = { eventHandler(MeetingViewEvent.OnCustomDurationChanged(it)) },
                errorText = draft.durationIssue?.let { stringResource(it.resource) },
                isEnabled = !state.isCreating,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
        } else {
            draft.durationIssue?.let { MeetingIssueText(it) }
        }
        PrimaryButton(
            text = stringResource(Res.string.meetings_submit),
            onClick = { eventHandler(MeetingViewEvent.OnCreateConfirmed) },
            modifier = Modifier.fillMaxWidth(),
            isEnabled = state.canCreate,
            isSubmitting = state.isCreating,
        )
    }
}

@Composable
private fun MeetingDurationOption(label: String, isSelected: Boolean, isEnabled: Boolean, onSelect: () -> Unit) {
    AppCard(isSelected = isSelected, onClick = onSelect.takeIf { isEnabled }, containerColor = AppTheme.colors.surface) {
        BasicText(label, style = AppTheme.typography.bodySmall.copy(color = AppTheme.colors.textPrimary))
    }
}

@Composable
private fun MeetingDateTimeField(
    value: String,
    label: String,
    onValueChange: (String) -> Unit,
    errorText: String?,
    isEnabled: Boolean,
    chooseLabel: String,
    inputLabel: String,
    formatHint: String,
    maxLength: Int,
    isChooseEnabled: Boolean,
    onChoose: () -> Unit,
) {
    val dimensions = AppTheme.dimensions
    val colors = AppTheme.colors
    val focusManager = LocalFocusManager.current
    var editorValue by remember { mutableStateOf(TextFieldValue(value)) }
    val displayed = if (editorValue.text == value) editorValue else editorValue.copy(text = value)
    val interactions = remember { MutableInteractionSource() }
    val isFocused by interactions.collectIsFocusedAsState()
    val shape = RoundedCornerShape(dimensions.radii.textField)
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val stacked = maxWidth < 360.dp && LocalDensity.current.fontScale >= 1.5f
        val chooseAction: @Composable () -> Unit = {
            TertiaryButton(
                label = if (stacked) chooseLabel else stringResource(Res.string.meetings_choose),
                onClick = onChoose,
                modifier = Modifier.semantics { contentDescription = chooseLabel },
                isEnabled = isChooseEnabled,
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(dimensions.spacing.small)) {
            BasicText(
                label,
                Modifier.clearAndSetSemantics {},
                AppTheme.typography.caption.copy(color = colors.textSecondary),
            )
            BasicTextField(
                value = displayed,
                onValueChange = { updated ->
                    if (updated.text.canReplaceInput(value, maxLength)) {
                        editorValue = updated
                        if (updated.text != value) onValueChange(updated.text)
                    }
                },
                modifier = Modifier.fillMaxWidth().semantics {
                    contentDescription = inputLabel
                    errorText?.let { error(it) }
                },
                enabled = isEnabled,
                singleLine = true,
                interactionSource = interactions,
                textStyle = AppTheme.typography.body.copy(color = if (isEnabled) colors.textPrimary else colors.textDisabled),
                cursorBrush = SolidColor(colors.accent),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii, imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Next) }),
                decorationBox = { field ->
                    Row(
                        modifier = Modifier.fillMaxWidth().heightIn(min = dimensions.buttonMinHeight)
                            .background(colors.surfaceElevated, shape)
                            .border(if (isFocused) 2.dp else 1.dp, when {
                                errorText != null -> colors.error
                                isFocused -> colors.accent
                                else -> colors.outline
                            }, shape)
                            .padding(start = dimensions.spacing.medium, end = dimensions.spacing.extraSmall),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(Modifier.weight(1f).padding(vertical = dimensions.spacing.compact)) {
                            if (value.isEmpty()) BasicText(
                                formatHint,
                                Modifier.clearAndSetSemantics {},
                                AppTheme.typography.body.copy(color = colors.textSecondary),
                            )
                            field()
                        }
                        if (!stacked) chooseAction()
                    }
                },
            )
            errorText?.let {
                BasicText(it, style = AppTheme.typography.bodySmall.copy(color = colors.error))
            }
            if (stacked) chooseAction()
        }
    }
}

@Composable
private fun MeetingDateTimeFields(
    draft: MeetingDraft,
    isEnabled: Boolean,
    eventHandler: (MeetingViewEvent) -> Unit,
) {
    var datePicker by remember { mutableStateOf<String?>(null) }
    var timePicker by remember { mutableStateOf<String?>(null) }
    val chooseDate = stringResource(Res.string.meetings_choose_date)
    val chooseTime = stringResource(Res.string.meetings_choose_time)
    MeetingDateTimeField(
        value = draft.date,
        maxLength = 10,
        label = stringResource(Res.string.meetings_create_date_label),
        onValueChange = { eventHandler(MeetingViewEvent.OnDateChanged(it)) },
        errorText = draft.dateIssue?.let { stringResource(it.resource) },
        isEnabled = isEnabled,
        chooseLabel = chooseDate,
        inputLabel = stringResource(Res.string.meetings_date),
        formatHint = stringResource(Res.string.meetings_create_date_hint),
        isChooseEnabled = isEnabled,
        onChoose = {
            datePicker = draft.date.takeIf { draft.isDateEdited && isMeetingCalendarDate(it) }
                ?: meetingLocalDate(Clock.System.now())
        },
    )
    MeetingDateTimeField(
        value = draft.time,
        maxLength = 5,
        label = stringResource(Res.string.meetings_create_time_label),
        onValueChange = { eventHandler(MeetingViewEvent.OnTimeChanged(it)) },
        errorText = draft.timeIssue?.let { stringResource(it.resource) },
        isEnabled = isEnabled,
        chooseLabel = chooseTime,
        inputLabel = stringResource(Res.string.meetings_time),
        formatHint = stringResource(Res.string.meetings_create_time_hint),
        isChooseEnabled = isEnabled,
        onChoose = {
            timePicker = draft.time.takeIf { draft.isTimeEdited && isMeetingClockTime(it) }
                ?: meetingLocalClockTime(Clock.System.now())
        },
    )
    datePicker?.let { initialDate ->
        MeetingValueInputDialog(
            inputKind = MeetingValueInput.Date,
            initialValue = initialDate,
            onDismiss = { datePicker = null },
            onConfirm = { chosenDate ->
                eventHandler(MeetingViewEvent.OnDateChanged(chosenDate))
                datePicker = null
            },
        )
    }
    timePicker?.let { initialTime ->
        MeetingValueInputDialog(
            inputKind = MeetingValueInput.Time,
            initialValue = initialTime,
            onDismiss = { timePicker = null },
            onConfirm = { chosenTime ->
                eventHandler(MeetingViewEvent.OnTimeChanged(chosenTime))
                timePicker = null
            },
        )
    }
}

private enum class MeetingValueInput(
    val title: StringResource,
    val label: StringResource,
    val maxLength: Int,
    val issue: MeetingIssue,
) {
    Date(Res.string.meetings_choose_date, Res.string.meetings_date, 10, MeetingIssue.InvalidDate),
    Time(Res.string.meetings_choose_time, Res.string.meetings_time, 5, MeetingIssue.InvalidTime);

    fun isValid(value: String): Boolean = when (this) {
        Date -> isMeetingCalendarDate(value)
        Time -> isMeetingClockTime(value)
    }
}

@Composable
private fun MeetingValueInputDialog(
    inputKind: MeetingValueInput,
    initialValue: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var input by remember(initialValue) {
        mutableStateOf(TextFieldValue(initialValue, selection = TextRange(0, initialValue.length)))
    }
    var isValidationVisible by remember { mutableStateOf(false) }
    val focus = remember { FocusRequester() }
    val isValid = inputKind.isValid(input.text)
    val confirm = { onConfirm(input.text) }
    val dimensions = AppTheme.dimensions
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth()
                .background(AppTheme.colors.surfaceElevated, RoundedCornerShape(dimensions.radii.dialog))
                .verticalScroll(rememberScrollState()).padding(dimensions.spacing.medium),
            verticalArrangement = Arrangement.spacedBy(dimensions.spacing.small),
        ) {
            AppScreenHeader(title = stringResource(inputKind.title), format = AppHeaderFormat.Dialog)
            AppTextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier.focusRequester(focus),
                label = stringResource(inputKind.label),
                errorText = if (!isValid && (isValidationVisible || input.text.length == inputKind.maxLength)) {
                    stringResource(inputKind.issue.resource)
                } else null,
                maxLength = inputKind.maxLength,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii, imeAction = ImeAction.Done),
                onImeAction = { if (isValid) confirm() else isValidationVisible = true },
            )
            PrimaryButton(
                stringResource(Res.string.meetings_choose), confirm, Modifier.fillMaxWidth(),
                isEnabled = isValid,
            )
            SecondaryButton(stringResource(Res.string.point_detail_cancel), onDismiss, Modifier.fillMaxWidth())
            LaunchedEffect(focus) { focus.requestFocus() }
        }
    }
}
