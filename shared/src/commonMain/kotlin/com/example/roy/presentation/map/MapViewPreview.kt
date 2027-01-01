package com.example.roy.presentation.map

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.example.roy.domain.location.DeviceLocationResult
import com.example.roy.domain.map.BoundingBox
import com.example.roy.domain.map.Point
import com.example.roy.domain.map.PointFilter
import com.example.roy.domain.map.PointTopic
import com.example.roy.domain.map.Position
import com.example.roy.domain.map.ViewportQuery
import com.example.roy.presentation.theme.AppTheme
import kotlin.time.Instant

@Preview
@Composable
private fun MapViewLightPreview() = MapViewPreview(dark = false)

@Preview
@Composable
private fun MapViewDarkPreview() = MapViewPreview(dark = true)

@Preview(name = "Compact large text", widthDp = 320, heightDp = 640, fontScale = 2f)
@Composable
private fun MapLargeTextPreview() = MapViewPreview(dark = false)

@Preview(name = "Selected point light")
@Composable
private fun MapSelectedLightPreview() = MapViewPreview(false, previewMapState.copy(
    selectedPointId = previewMapPoint.id, preview = PointPreview.Ready(previewMapPoint),
))

@Preview(name = "Selected point dark")
@Composable
private fun MapSelectedDarkPreview() = MapViewPreview(true, previewMapState.copy(
    selectedPointId = previewMapPoint.id, preview = PointPreview.Ready(previewMapPoint),
))

@Preview(name = "Filtered empty light")
@Composable
private fun MapEmptyLightPreview() = MapViewPreview(false, emptyMapState)

@Preview(name = "Filtered empty dark")
@Composable
private fun MapEmptyDarkPreview() = MapViewPreview(true, emptyMapState)

@Preview(name = "Empty map light")
@Composable
private fun MapUnfilteredEmptyLightPreview() = MapViewPreview(false, previewMapState.copy(points = emptyList()))

@Preview(name = "Empty map dark")
@Composable
private fun MapUnfilteredEmptyDarkPreview() = MapViewPreview(true, previewMapState.copy(points = emptyList()))

@Preview(name = "Locating")
@Composable
private fun MapLocatingPreview() = MapViewPreview(false, previewMapState.copy(isLocating = true))

@Preview(name = "Location disabled light")
@Composable
private fun MapLocationLightPreview() = MapViewPreview(false, previewMapState.copy(locationProblem = DeviceLocationResult.Disabled))

@Preview(name = "Location disabled dark")
@Composable
private fun MapLocationDarkPreview() = MapViewPreview(true, previewMapState.copy(locationProblem = DeviceLocationResult.Disabled))

@Preview(name = "Cached map light")
@Composable
private fun MapOfflineLightPreview() = MapViewPreview(false, previewMapState.copy(isOnline = false, isUsingCache = true))

@Preview(name = "Cached map dark")
@Composable
private fun MapOfflineDarkPreview() = MapViewPreview(true, previewMapState.copy(isOnline = false, isUsingCache = true))

@Preview(name = "Quiet initial fetch light")
@Composable
private fun MapInitialFetchLightPreview() = MapViewPreview(false, MapViewState())

@Preview(name = "Quiet initial fetch dark")
@Composable
private fun MapInitialFetchDarkPreview() = MapViewPreview(true, MapViewState())

@Preview(name = "Quiet refresh light")
@Composable
private fun MapRefreshLightPreview() = MapViewPreview(false, previewMapState.copy(viewport = ViewportContent.Loading))

@Preview(name = "Quiet refresh dark")
@Composable
private fun MapRefreshDarkPreview() = MapViewPreview(true, previewMapState.copy(viewport = ViewportContent.Loading))

@Preview(name = "Pending selected point light")
@Composable
private fun MapPendingSelectedLightPreview() = MapViewPreview(false, pendingSelectedState)

@Preview(name = "Pending selected point dark")
@Composable
private fun MapPendingSelectedDarkPreview() = MapViewPreview(true, pendingSelectedState)

@Preview(name = "Pending selected compact large text", widthDp = 320, heightDp = 640, fontScale = 2f)
@Composable
private fun MapPendingSelectedCompactPreview() = MapViewPreview(false, pendingSelectedState)

@Preview(name = "Active filter light")
@Composable
private fun MapActiveFilterLightPreview() = MapViewPreview(false, previewMapState.copy(appliedFilter = PointFilter(topicKey = "football")))

@Preview(name = "Active filter dark")
@Composable
private fun MapActiveFilterDarkPreview() = MapViewPreview(true, previewMapState.copy(appliedFilter = PointFilter(topicKey = "football")))

private val previewMapPoint = Point(
    id = "preview-point",
    position = Position(55.75, 37.61),
    address = "Садовая улица, 12",
    addressSource = "manual",
    peopleCount = 3,
    topics = listOf(PointTopic("football", "football", "Футбол", 3, "preview-chat")),
    createdAt = Instant.parse("2026-12-03T09:00:00Z"),
    updatedAt = Instant.parse("2026-12-03T09:00:00Z"),
)
private val previewMapState = MapViewState(
    viewport = ViewportContent.Ready,
    renderStatus = MapRenderStatus.Ready,
    points = listOf(previewMapPoint),
    fetchedAt = previewMapPoint.updatedAt,
)
private val pendingSelectedState = previewMapState.copy(
    selectedPointId = previewMapPoint.id,
    preview = PointPreview.Loading,
)
private val emptyMapState = previewMapState.copy(
    points = emptyList(),
    appliedFilter = PointFilter(topicKey = "running"),
    query = ViewportQuery(BoundingBox(37.0, 55.0, 38.0, 56.0), PointFilter(topicKey = "running")),
)

@Composable
private fun MapViewPreview(dark: Boolean, state: MapViewState = previewMapState) {
    AppTheme(darkTheme = dark) {
        CompositionLocalProvider(LocalMapSurface provides PreviewMapSurface) {
            MapView(
                viewState = state,
                markers = state.points.map { MapMarker(it.id, it.position, it.address, it.topics.map { topic -> topic.presetKey }) },
                eventHandler = {},
            )
        }
    }
}

private object PreviewMapSurface : MapSurface {
    @Composable
    override fun Content(
        state: MapSurfaceState,
        onViewportChanged: (BoundingBox) -> Unit,
        onPinSelected: (String) -> Unit,
        onMapTapped: (Position) -> Unit,
        onRenderStatusChanged: (MapRenderStatus) -> Unit,
        modifier: Modifier,
        selectedPointOverlay: (@Composable () -> Unit)?,
    ) {
        BoxWithConstraints(modifier.background(AppTheme.colors.background), contentAlignment = Alignment.Center) {
            Row(
                Modifier.padding(24.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                state.markers.forEach { marker ->
                    MapPointPin(
                        marker.topicKeys.firstOrNull(),
                        isSelected = marker.pointId == state.selectedPointId,
                        contentDescription = marker.label,
                        onClick = {},
                    )
                }
                if (state.devicePosition != null) MapDeviceMarker()
            }
            if (selectedPointOverlay != null) {
                val anchor = DpOffset(maxWidth / 2, maxHeight / 2 + SelectedMapPinHeight / 2)
                AnchoredPointPreview(Modifier.matchParentSize(), projectPoint = { anchor }, content = selectedPointOverlay)
            }
        }
    }
}
