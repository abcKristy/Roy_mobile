package com.example.roy.presentation.points.detail

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.example.roy.domain.map.PointTopic
import com.example.roy.presentation.components.SecondaryButton
import com.example.roy.presentation.components.PrimaryButton
import com.example.roy.presentation.components.TertiaryButton
import com.example.roy.presentation.components.feedback.ErrorState
import com.example.roy.presentation.components.feedback.LoadingMode
import com.example.roy.presentation.components.feedback.LoadingState
import com.example.roy.presentation.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.startup_logo

internal data class PointDetailStrings(
    val back: String,
    val map: String,
    val mapDescription: String,
    val mapLoading: String,
    val mapUnavailable: String,
    val loading: String,
    val gone: String,
    val goneBody: String,
    val empty: String,
    val totalPeople: String,
    val topicCounts: Map<String, String>,
    val description: String,
    val join: String,
    val open: String,
    val add: String,
    val topicsTitle: String,
    val topicSearch: String,
    val noMatchingTopics: String,
    val addToPoint: String,
    val leave: String,
    val leaveTitle: String,
    val leaveBody: String,
    val cancel: String,
    val retry: String,
    val selectExisting: String,
    val existing: String,
    val customLabel: String,
    val customHint: String,
    val customName: String,
    val customSave: String,
    val error: String?,
    val sheetError: String?,
)

@Composable
internal fun PointDetailView(
    viewState: PointDetailState,
    strings: PointDetailStrings,
    eventHandler: (PointDetailEvent) -> Unit,
    mapPreview: @Composable () -> Unit = {},
) {
    if (viewState.isGone) {
        RemovedPointView(strings, eventHandler)
        return
    }
    val colors = AppTheme.colors
    val typography = AppTheme.typography
    val spacing = AppTheme.dimensions.spacing
    val point = viewState.point
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = spacing.comfortable).padding(top = spacing.medium),
        verticalArrangement = Arrangement.spacedBy(spacing.compact),
    ) {
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(spacing.compact),
        ) {
            PointDetailHeader(
                title = point?.address.orEmpty(),
                isEnabled = viewState.operation == null,
                onBack = { eventHandler(PointDetailEvent.OnBack) },
                backLabel = strings.back,
                subtitle = point?.let { strings.totalPeople },
            )
            if (point != null) {
                mapPreview()
                BasicText(
                    strings.topicsTitle,
                    Modifier.semantics { heading() },
                    style = typography.button.copy(color = colors.textPrimary),
                )
                if (point.topics.isEmpty()) {
                    BasicText(strings.empty, style = typography.body.copy(color = colors.textSecondary))
                }
                for (topic in point.topics) {
                    PointTopicRow(
                        label = topic.label,
                        isSelected = viewState.selectedTopicId == topic.id,
                        isEnabled = !viewState.isBusy,
                        onClick = { eventHandler(PointDetailEvent.OnTopicSelected(topic.id)) },
                        metadata = strings.topicCounts.getValue(topic.id),
                    )
                    if (viewState.selectedTopicId == topic.id) {
                        Column(verticalArrangement = Arrangement.spacedBy(spacing.small)) {
                            BasicText(strings.description, style = typography.bodySmall.copy(color = colors.textSecondary))
                            MembershipActions(topic, viewState, strings, eventHandler)
                        }
                    }
                }
            }
            if (viewState.isLoading) LoadingState(LoadingMode.Inline, strings.loading)
            strings.error?.let { error ->
                ErrorState(error, !viewState.isBusy, { eventHandler(PointDetailEvent.OnRetry) })
            }
        }
        if (point != null) {
            if (viewState.selectedTopic != null) SecondaryButton(
                text = strings.add,
                onClick = { eventHandler(PointDetailEvent.OnAddRequested) },
                modifier = Modifier.fillMaxWidth().padding(bottom = spacing.medium),
                isEnabled = !viewState.isBusy && viewState.isOnline,
            ) else PrimaryButton(
                text = strings.add,
                onClick = { eventHandler(PointDetailEvent.OnAddRequested) },
                modifier = Modifier.fillMaxWidth().padding(bottom = spacing.medium),
                isEnabled = !viewState.isBusy && viewState.isOnline,
            )
        }
    }
}
@Composable
private fun MembershipActions(
    topic: PointTopic,
    viewState: PointDetailState,
    strings: PointDetailStrings,
    eventHandler: (PointDetailEvent) -> Unit,
) {
    val isMember = topic.chatId in viewState.memberChatIds
    PrimaryButton(
        text = if (isMember) strings.open else strings.join,
        onClick = { eventHandler(PointDetailEvent.OnJoinRequested) },
        modifier = Modifier.fillMaxWidth(),
        isEnabled = !viewState.isBusy && (isMember || viewState.isOnline) && (!viewState.isAuthorized || viewState.isMembershipKnown || isMember),
        isSubmitting = viewState.operation == PointDetailOperation.Join,
    )
    if (isMember) {
        TertiaryButton(
            label = strings.leave,
            onClick = { eventHandler(PointDetailEvent.OnLeaveRequested) },
            modifier = Modifier.fillMaxWidth(),
            isEnabled = !viewState.isBusy && viewState.isOnline,
        )
    }
}

@Composable
private fun RemovedPointView(
    strings: PointDetailStrings,
    eventHandler: (PointDetailEvent) -> Unit,
) {
    val spacing = AppTheme.dimensions.spacing
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = spacing.comfortable),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            val minimumHeight = maxHeight
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).heightIn(min = minimumHeight),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Image(
                    painter = painterResource(Res.drawable.startup_logo),
                    contentDescription = null,
                    modifier = Modifier.size(160.dp),
                )
            }
            Spacer(Modifier.height(spacing.space48 + spacing.space48))
            BasicText(
                text = strings.gone,
                modifier = Modifier.fillMaxWidth().semantics {
                    heading()
                    liveRegion = LiveRegionMode.Polite
                },
                style = AppTheme.typography.headingLarge.copy(
                    color = AppTheme.colors.textPrimary,
                    textAlign = TextAlign.Center,
                ),
            )
            Spacer(Modifier.height(spacing.compact))
            BasicText(
                text = strings.goneBody,
                modifier = Modifier.fillMaxWidth(),
                style = AppTheme.typography.bodySmall.copy(
                    color = AppTheme.colors.textSecondary,
                    textAlign = TextAlign.Center,
                ),
            )
            Spacer(Modifier.height(spacing.space64))
        }
        }
        PrimaryButton(
            text = strings.map,
            onClick = { eventHandler(PointDetailEvent.OnBack) },
            modifier = Modifier.fillMaxWidth().padding(bottom = spacing.medium),
        )
    }
}
