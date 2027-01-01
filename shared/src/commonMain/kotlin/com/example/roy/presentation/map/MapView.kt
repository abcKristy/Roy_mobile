package com.example.roy.presentation.map

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.roy.presentation.components.cards.AppCard
import com.example.roy.presentation.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.map_close
import roy.shared.generated.resources.map_people

@Composable
internal fun MapView(
    viewState: MapViewState,
    markers: List<MapMarker>,
    eventHandler: (MapViewEvent) -> Unit,
) {
    val surface = LocalMapSurface.current
    val dimensions = AppTheme.dimensions
    val spacing = dimensions.spacing
    val isOffline = !viewState.isOnline || viewState.isUsingCache
    val isEmpty = viewState.viewport == ViewportContent.Ready && viewState.points.isEmpty() &&
        viewState.renderStatus != MapRenderStatus.Failed && !isOffline
    BoxWithConstraints(Modifier.fillMaxSize().background(AppTheme.colors.background)) {
        val previewHeight = minOf(280.dp, maxHeight * 0.25f)
        key(surface, viewState.surfaceRevision) {
            surface.Content(
                state = MapSurfaceState(
                    initialCamera = viewState.camera,
                    cameraCommand = viewState.cameraCommand,
                    devicePosition = viewState.devicePosition,
                    selectedPointId = viewState.selectedPointId,
                    markers = markers,
                    onCameraApplied = { eventHandler(MapViewEvent.OnCameraApplied(it)) },
                    onCameraSettled = { eventHandler(MapViewEvent.OnCameraSettled(it)) },
                ),
                onViewportChanged = { eventHandler(MapViewEvent.OnViewportChanged(it)) },
                onPinSelected = { eventHandler(MapViewEvent.OnPinSelected(it)) },
                onMapTapped = { eventHandler(MapViewEvent.OnMapTapped(it)) },
                onRenderStatusChanged = { eventHandler(MapViewEvent.OnRenderingChanged(it)) },
                modifier = Modifier.fillMaxSize(),
            )
        }

        Column(
            modifier = Modifier.align(Alignment.TopCenter).widthIn(max = 640.dp).fillMaxWidth()
                .padding(
                    start = spacing.extraSmall,
                    top = spacing.extraSmall,
                    end = spacing.comfortable,
                    bottom = spacing.medium,
                ),
            verticalArrangement = Arrangement.spacedBy(spacing.extraSmall),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.small),
                verticalAlignment = Alignment.Top,
            ) {
                MapAttribution(
                    onOpenLink = { eventHandler(MapViewEvent.OnAttributionRequested(it)) },
                    modifier = Modifier.weight(1f).padding(bottom = spacing.medium - spacing.extraSmall),
                    isPlain = true,
                )
                Box(Modifier.padding(top = spacing.medium - spacing.extraSmall)) {
                    MapFilterButton(viewState.appliedFilter.isActive) { eventHandler(MapViewEvent.OnOpenFilters) }
                }
            }
            Column(
                modifier = Modifier.padding(start = spacing.comfortable - spacing.extraSmall),
                verticalArrangement = Arrangement.spacedBy(spacing.extraSmall),
            ) {
                MapFeedback(viewState, eventHandler)
            }
        }

        Column(
            modifier = Modifier.align(Alignment.BottomCenter).widthIn(max = 640.dp).fillMaxWidth()
                .padding(horizontal = spacing.comfortable, vertical = spacing.small),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing.small),
        ) {
            if (viewState.preview != null) FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.small, Alignment.End),
                verticalArrangement = Arrangement.spacedBy(spacing.small),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                if (viewState.preview != null) {
                    Box(Modifier.clip(RoundedCornerShape(AppTheme.dimensions.radii.pill))
                        .background(AppTheme.colors.surfaceElevated)) {
                        MapOverlayAction(stringResource(Res.string.map_close), { eventHandler(MapViewEvent.OnPreviewClosed) })
                    }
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
                    PointPreview.Loading -> AppCard(Modifier.fillMaxWidth()) {
                        PointDetailsButton(isEnabled = false) {}
                    }
                    is PointPreview.Failed -> AppCard(Modifier.fillMaxWidth()) {
                        MapStatus(pointErrorLabel(preview.error), MapViewEvent.OnRetryPreview, eventHandler)
                    }
                    null -> if (!isEmpty) MapSummaryCard(viewState)
                }
            }
        }

        val controlsHeight = dimensions.minimumTouchTarget * 3 + spacing.small * 2
        val controlsBottom = minOf(
            previewHeight + dimensions.minimumTouchTarget + spacing.small * 3,
            ((maxHeight - controlsHeight) / 2).coerceAtLeast(0.dp),
        )
        Box(
            modifier = Modifier.align(Alignment.BottomCenter).widthIn(max = 640.dp).fillMaxWidth()
                .padding(start = spacing.comfortable, end = spacing.comfortable, bottom = controlsBottom),
            contentAlignment = Alignment.CenterEnd,
        ) {
            MapCameraControls(
                camera = viewState.cameraCommand?.camera ?: viewState.camera,
                isLocating = viewState.isLocating,
                eventHandler = eventHandler,
            )
        }
    }
}
