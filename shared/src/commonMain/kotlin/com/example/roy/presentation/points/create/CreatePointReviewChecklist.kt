package com.example.roy.presentation.points.create

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.roy.presentation.components.PrimaryButton
import com.example.roy.presentation.components.SecondaryButton
import com.example.roy.presentation.components.TertiaryButton
import com.example.roy.presentation.components.feedback.LoadingMode
import com.example.roy.presentation.components.feedback.LoadingState
import com.example.roy.presentation.core.topicPictogram
import com.example.roy.presentation.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.auth_back

@Composable
internal fun CreatePointReviewChecklist(
    state: CreatePointViewState,
    text: CreatePointText,
    isEditable: Boolean,
    eventHandler: (CreatePointViewEvent) -> Unit,
) {
    val dimensions = AppTheme.dimensions
    val colors = AppTheme.colors
    val spacing = dimensions.spacing
    val topic = state.draft.topic
    val topicName = topic?.customLabel ?: state.presets.firstOrNull { it.key == topic?.presetKey }?.label
    val hasAddress = state.draft.address.isNotBlank()
    Column(verticalArrangement = Arrangement.spacedBy(spacing.large)) {
        Column(verticalArrangement = Arrangement.spacedBy(spacing.medium)) {
            ChecklistItem(isComplete = topicName != null, connectsToNext = true) {
                CreatePointBody(text.topicTitle)
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.small),
                ) {
                    if (topic != null) {
                        BasicText(
                            topicPictogram(topic.presetKey),
                            Modifier.clearAndSetSemantics {},
                            style = AppTheme.typography.headingSmall.copy(color = colors.textPrimary),
                        )
                    }
                    BasicText(
                        topicName.orEmpty(),
                        Modifier.weight(1f),
                        style = AppTheme.typography.headingSmall.copy(color = colors.textPrimary),
                    )
                    Box(
                        Modifier.size(dimensions.minimumTouchTarget)
                            .clickable(enabled = isEditable, role = Role.Button) {
                                eventHandler(CreatePointViewEvent.OnChangeTopic)
                            }.semantics { contentDescription = text.changeTopic },
                        contentAlignment = Alignment.Center,
                    ) {
                        BasicText(
                            "✎",
                            Modifier.clearAndSetSemantics {},
                            style = AppTheme.typography.body.copy(
                                color = if (isEditable) colors.textPrimary else colors.textDisabled,
                                fontSize = 24.sp,
                            ),
                        )
                    }
                }
                text.topicError?.let { CreatePointError(it) }
                if (state.isLoadingPresets) LoadingState(LoadingMode.Inline, text.presetsLoading)
                if (state.hasPresetError) {
                    CreatePointError(text.presetsFailure)
                    SecondaryButton(text.retry, { eventHandler(CreatePointViewEvent.OnReloadPresets) }, isEnabled = isEditable)
                }
            }

            ChecklistItem(isComplete = hasAddress) {
                BasicText(text.addressTitle, style = AppTheme.typography.headingSmall.copy(color = colors.textPrimary))
                if (hasAddress) {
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
                            text.acceptSuggestion,
                            { eventHandler(CreatePointViewEvent.OnAcceptSuggestion) },
                            Modifier.fillMaxWidth(),
                            isEnabled = isEditable,
                        )
                    }
                }
                text.addressError?.let { CreatePointError(it) }
                val editAddress = { eventHandler(CreatePointViewEvent.OnEditAddress) }
                if (hasAddress) {
                    TertiaryButton(text.editAddress, editAddress, isEnabled = isEditable)
                } else {
                    PrimaryButton(text.editAddress, editAddress, Modifier.fillMaxWidth(), isEnabled = isEditable)
                }
            }
        }

        Column {
            val quota = listOfNotNull(text.weekQuota, text.monthQuota)
            ChecklistDisclosure(
                title = text.quotaTitle,
                summary = {
                    Column(horizontalAlignment = Alignment.End) {
                        quota.forEach { CreatePointBody(it) }
                    }
                },
            ) {
                quota.forEach { CreatePointBody(it) }
            }
            text.blockedUntil?.let { CreatePointError(it) }
            if (state.isLoadingContext) LoadingState(LoadingMode.Inline, text.quotaLoading)
            if (state.hasContextError) CreatePointError(text.quotaError)
            if (!state.isLoadingContext && (state.hasContextError || state.blockedUntil != null)) {
                SecondaryButton(text.retry, { eventHandler(CreatePointViewEvent.OnReloadContext) }, isEnabled = isEditable)
            }
            ChecklistDisclosure(title = text.coordinatesTitle) {
                CreatePointBody(text.coordinates)
            }
        }
    }
}

@Composable
private fun ChecklistItem(
    isComplete: Boolean,
    connectsToNext: Boolean = false,
    content: @Composable () -> Unit,
) {
    val dimensions = AppTheme.dimensions
    val colors = AppTheme.colors
    val markerSize = dimensions.iconSize + dimensions.spacing.extraSmall
    val lineColor = colors.primaryActionBackground
    Row(
        Modifier.fillMaxWidth().drawBehind {
            if (connectsToNext) {
                val center = markerSize.toPx() / 2
                drawLine(
                    lineColor,
                    Offset(center, center),
                    Offset(center, size.height + dimensions.spacing.medium.toPx() + center),
                    strokeWidth = 1.dp.toPx(),
                )
            }
        },
        horizontalArrangement = Arrangement.spacedBy(dimensions.spacing.medium),
    ) {
        Canvas(Modifier.size(markerSize).background(colors.background, CircleShape)) {
            if (isComplete) {
                drawCircle(lineColor)
                val start = Offset(size.width * .28f, size.height * .51f)
                val middle = Offset(size.width * .43f, size.height * .65f)
                val end = Offset(size.width * .73f, size.height * .33f)
                drawLine(colors.primaryActionContent, start, middle, 2.dp.toPx(), StrokeCap.Round)
                drawLine(colors.primaryActionContent, middle, end, 2.dp.toPx(), StrokeCap.Round)
            } else {
                val stroke = 2.dp.toPx()
                drawCircle(colors.primaryHover, radius = (size.minDimension - stroke) / 2, style = Stroke(stroke))
            }
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(dimensions.spacing.extraSmall),
            content = { content() },
        )
    }
}

@Composable
private fun ChecklistDisclosure(
    title: String,
    summary: @Composable (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    var isExpanded by rememberSaveable { mutableStateOf(false) }
    val dimensions = AppTheme.dimensions
    val colors = AppTheme.colors
    Spacer(Modifier.fillMaxWidth().height(1.dp).background(colors.outline))
    Row(
        Modifier.fillMaxWidth().heightIn(min = dimensions.minimumTouchTarget)
            .clickable(role = Role.Button) { isExpanded = !isExpanded }
            .padding(vertical = dimensions.spacing.small),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimensions.spacing.small),
    ) {
        Image(
            painterResource(Res.drawable.auth_back),
            contentDescription = null,
            modifier = Modifier.size(dimensions.iconSize).rotate(if (isExpanded) 90f else 270f),
            colorFilter = ColorFilter.tint(colors.textPrimary),
        )
        BasicText(title, Modifier.weight(1f), style = AppTheme.typography.button.copy(color = colors.textPrimary))
        if (!isExpanded) summary?.invoke()
    }
    if (isExpanded) {
        Column(
            Modifier.fillMaxWidth().padding(
                start = dimensions.iconSize + dimensions.spacing.small,
                bottom = dimensions.spacing.small,
            ),
            verticalArrangement = Arrangement.spacedBy(dimensions.spacing.extraSmall),
        ) { content() }
    }
}
