package com.example.roy.presentation.map

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.example.roy.domain.map.PointFilter
import com.example.roy.presentation.components.cards.RoyCard
import com.example.roy.presentation.components.feedback.LoadingMode
import com.example.roy.presentation.components.feedback.LoadingState
import com.example.roy.presentation.theme.RoyTheme
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.map_close
import roy.shared.generated.resources.map_create_here
import roy.shared.generated.resources.map_detail_loading
import roy.shared.generated.resources.map_filter_empty_short
import roy.shared.generated.resources.map_people
import roy.shared.generated.resources.map_places_nearby
import roy.shared.generated.resources.map_reset_filter
import roy.shared.generated.resources.protected_create

@Composable
internal fun MapView(
    viewState: MapViewState,
    markers: List<MapMarker>,
    eventHandler: (MapViewEvent) -> Unit,
) {
    val surface = LocalMapSurface.current
    val spacing = RoyTheme.dimensions.spacing
    val isOffline = !viewState.isOnline || viewState.isUsingCache
    val isEmpty = viewState.viewport == ViewportContent.Ready && viewState.points.isEmpty() &&
        viewState.renderStatus != MapRenderStatus.Failed && !isOffline
    val isFilteredEmpty = isEmpty && viewState.query?.filter?.isActive == true
    BoxWithConstraints(Modifier.fillMaxSize().background(RoyTheme.colors.background)) {
        val previewHeight = minOf(280.dp, maxHeight * 0.4f)
        val isStackedHeader = maxWidth < 360.dp || LocalDensity.current.fontScale >= 1.3f
        key(surface, viewState.surfaceRevision) {
            surface.Content(
                state = MapSurfaceState(
                    initialCamera = viewState.camera,
                    cameraCommand = viewState.cameraCommand,
                    devicePosition = viewState.devicePosition,
                    createPosition = viewState.createPosition,
                    selectedPointId = viewState.selectedPointId,
                    markers = markers,
                    onCameraApplied = { eventHandler(MapViewEvent.OnCameraApplied(it)) },
                    onCameraSettled = { eventHandler(MapViewEvent.OnCameraSettled(it)) },
                ),
                onViewportChanged = { eventHandler(MapViewEvent.OnViewportChanged(it)) },
                onPinSelected = { eventHandler(MapViewEvent.OnPinSelected(it)) },
                onMapTapped = { eventHandler(MapViewEvent.OnMapTapped(it)) },
                onRenderStatusChanged = { eventHandler(MapViewEvent.OnRenderingChanged(it)) },
                modifier = if (isFilteredEmpty) Modifier.fillMaxSize().blur(10.dp) else Modifier.fillMaxSize(),
            )
        }

        Column(
            modifier = Modifier.align(Alignment.TopCenter).widthIn(max = 640.dp).fillMaxWidth()
                .padding(horizontal = spacing.comfortable, vertical = spacing.medium),
            verticalArrangement = Arrangement.spacedBy(spacing.extraSmall),
        ) {
            if (isStackedHeader) {
                Column(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(RoyTheme.dimensions.radii.large))
                        .background(RoyTheme.colors.surfaceElevated).padding(spacing.medium),
                    verticalArrangement = Arrangement.spacedBy(spacing.extraSmall),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isFilteredEmpty) {
                            Box(Modifier.width(2.dp).height(24.dp).background(RoyTheme.colors.accent))
                            Spacer(Modifier.width(spacing.small))
                        }
                        BasicText(
                            text = stringResource(if (isFilteredEmpty) Res.string.map_filter_empty_short else Res.string.map_places_nearby),
                            modifier = Modifier.fillMaxWidth(),
                            style = RoyTheme.typography.bodySmall.copy(color = RoyTheme.colors.textPrimary),
                        )
                    }
                    if (isFilteredEmpty) {
                        MapOverlayAction(stringResource(Res.string.map_reset_filter), {
                            eventHandler(MapViewEvent.OnFilterChanged(PointFilter()))
                        })
                    } else {
                        MapFilterButton(viewState.appliedFilter.isActive) { eventHandler(MapViewEvent.OnOpenFilters) }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(RoyTheme.dimensions.radii.large))
                        .background(RoyTheme.colors.surfaceElevated).padding(start = spacing.medium),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (isFilteredEmpty) {
                        Box(Modifier.width(2.dp).height(24.dp).background(RoyTheme.colors.accent))
                        Spacer(Modifier.width(spacing.small))
                    }
                    BasicText(
                        text = stringResource(if (isFilteredEmpty) Res.string.map_filter_empty_short else Res.string.map_places_nearby),
                        modifier = Modifier.weight(1f),
                        style = RoyTheme.typography.bodySmall.copy(color = RoyTheme.colors.textPrimary),
                    )
                    if (isFilteredEmpty) {
                        MapOverlayAction(stringResource(Res.string.map_reset_filter), {
                            eventHandler(MapViewEvent.OnFilterChanged(PointFilter()))
                        })
                    } else {
                        MapFilterButton(viewState.appliedFilter.isActive) { eventHandler(MapViewEvent.OnOpenFilters) }
                    }
                }
            }
            MapFeedback(viewState, eventHandler)
        }

        if (isEmpty) {
            Box(Modifier.align(Alignment.Center).widthIn(max = 420.dp).padding(spacing.comfortable)) {
                MapEmptyFeedback(isFilteredEmpty, eventHandler)
            }
        }

        Column(
            modifier = Modifier.align(Alignment.BottomCenter).widthIn(max = 640.dp).fillMaxWidth()
                .padding(horizontal = spacing.comfortable, vertical = spacing.small),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing.small),
        ) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.small, Alignment.End),
                verticalArrangement = Arrangement.spacedBy(spacing.small),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                if (viewState.preview != null) {
                    Box(Modifier.clip(RoundedCornerShape(RoyTheme.dimensions.radii.pill))
                        .background(RoyTheme.colors.surfaceElevated)) {
                        MapOverlayAction(stringResource(Res.string.map_close), { eventHandler(MapViewEvent.OnPreviewClosed) })
                    }
                }
                Box(Modifier.clip(RoundedCornerShape(RoyTheme.dimensions.radii.pill))
                    .background(RoyTheme.colors.surfaceElevated)) {
                    MapOverlayAction(
                        label = stringResource(if (viewState.createPosition == null) Res.string.protected_create else Res.string.map_create_here),
                        onClick = { eventHandler(MapViewEvent.OnCreateRequested) },
                        isEnabled = !isOffline,
                    )
                }
                Box {
                    MapLocationButton(
                        isLocating = viewState.isLocating,
                        isEnabled = !viewState.isLocating,
                        onClick = { eventHandler(MapViewEvent.OnLocateRequested) },
                    )
                }
            }
            Column(Modifier.fillMaxWidth().heightIn(max = previewHeight).verticalScroll(rememberScrollState())) {
                when (val preview = viewState.preview) {
                    is PointPreview.Ready -> PointPreviewCard(
                        point = preview.point,
                        peopleLabel = stringResource(Res.string.map_people, preview.point.peopleCount),
                    ) {
                        PointDetailsButton(isEnabled = !isOffline) { eventHandler(MapViewEvent.OnDetailsRequested) }
                    }
                    PointPreview.Loading -> RoyCard(Modifier.fillMaxWidth()) {
                        LoadingState(LoadingMode.Inline, stringResource(Res.string.map_detail_loading))
                        PointDetailsButton(isEnabled = false) {}
                    }
                    is PointPreview.Failed -> RoyCard(Modifier.fillMaxWidth()) {
                        MapStatus(pointErrorLabel(preview.error), MapViewEvent.OnRetryPreview, eventHandler)
                    }
                    null -> if (!isEmpty) MapSummaryCard(viewState)
                }
            }
            if (!isOffline) MapAttribution(onOpenLink = { eventHandler(MapViewEvent.OnAttributionRequested(it)) })
        }
    }
}
