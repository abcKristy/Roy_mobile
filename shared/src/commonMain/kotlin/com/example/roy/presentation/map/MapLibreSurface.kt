package com.example.roy.presentation.map

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.semantics.contentDescription
import com.example.roy.presentation.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.map_device_position
import com.example.roy.domain.map.BoundingBox
import com.example.roy.domain.map.Position
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import org.maplibre.compose.camera.CameraFit
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.interaction.ClickResult
import org.maplibre.compose.interaction.MapInteractions
import org.maplibre.compose.util.DpPadding
import org.maplibre.compose.logging.MapLogLevel
import org.maplibre.compose.logging.MapLogSource
import org.maplibre.compose.logging.MapLogger
import org.maplibre.compose.logging.MapLogging
import org.maplibre.compose.map.LocalMapState
import org.maplibre.compose.map.MapEvent
import org.maplibre.compose.map.MapUiOptions
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.RenderStats
import org.maplibre.compose.map.StyleLoadState
import org.maplibre.compose.map.rememberMapState
import org.maplibre.compose.style.BaseStyle
import org.maplibre.compose.util.DelicateMaplibreComposeApi
import org.maplibre.compose.util.VisibleBounds
import org.jetbrains.compose.resources.painterResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.map_nearby
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.semantics
import org.maplibre.compose.layers.SymbolLayer
import org.maplibre.compose.sources.rememberGeoJsonSource
import org.maplibre.compose.sources.GeoJsonData
import org.maplibre.compose.expressions.dsl.case
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.expressions.dsl.feature
import org.maplibre.compose.expressions.dsl.image
import org.maplibre.compose.expressions.dsl.asNumber
import org.maplibre.compose.expressions.dsl.switch
import org.maplibre.compose.expressions.value.SymbolAnchor
import org.maplibre.spatialk.geojson.Feature
import org.maplibre.spatialk.geojson.FeatureCollection
import org.maplibre.spatialk.geojson.Point
import org.maplibre.spatialk.geojson.Position as LibrePosition

internal class MapLibreSurface(
    private val styleUrl: String?,
    private val uiOptions: MapUiOptions = MapUiOptions.Standard,
) : MapSurface {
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
        var useEmptyStyle by remember(styleUrl) { mutableStateOf(false) }
        val colors = AppTheme.colors
        val deviceSize = AppTheme.dimensions.spacing.medium
        val deviceLabel = stringResource(Res.string.map_device_position)
        val map = rememberMapState(
            baseStyle = if (useEmptyStyle || styleUrl == null) BaseStyle.Empty else BaseStyle.Uri(styleUrl),
            initialCameraPosition = state.initialCamera.toLibreCamera(),
        ) {
            state.devicePosition?.let { position ->
                val source = rememberGeoJsonSource(GeoJsonData.Features(Point(position.toLibrePosition())))
                val painter = remember(colors.geo, colors.surfaceElevated) {
                    object : Painter() {
                        override val intrinsicSize = Size(16f, 16f)
                        override fun DrawScope.onDraw() {
                            drawCircle(colors.surfaceElevated)
                            drawCircle(colors.geo, radius = (size.minDimension / 2 - 2.dp.toPx()).coerceAtLeast(0f))
                        }
                    }
                }
                SymbolLayer(
                    id = "device-position",
                    source = source,
                    iconImage = image(painter, size = DpSize(deviceSize, deviceSize)),
                    iconAllowOverlap = const(true),
                    iconIgnorePlacement = const(true),
                )
            }
            MapPointSymbolLayer(state.markers, state.selectedPointId, onPinSelected)
        }
        val viewportChanged by rememberUpdatedState(onViewportChanged)
        val cameraSettled by rememberUpdatedState(state.onCameraSettled)
        val mapTapped by rememberUpdatedState(onMapTapped)
        val renderStatusChanged by rememberUpdatedState(onRenderStatusChanged)
        val interactions = remember {
            MapInteractions {
                callbacks {
                    click {
                        onUnhandled { event ->
                            val position = event.position
                            position?.let { mapTapped(Position(latitude = it.latitude, longitude = it.longitude)) }
                            ClickResult.Consume
                        }
                    }
                }
            }
        }

        LaunchedEffect(map) {
            snapshotFlow { map.viewport?.visibleBounds?.toRoyBounds()?.takeUnless { map.isCameraMoving } }
                .filterNotNull()
                .collect { bounds ->
                    val camera = map.cameraPosition
                    cameraSettled(MapCamera(Position(camera.center.latitude, camera.center.longitude), camera.zoom))
                    viewportChanged(bounds)
                }
        }
        val tileFailure = remember(map) { MutableStateFlow(false) }
        LaunchedEffect(map) {
            val generations = NativeTileFailures.generations
            val generationAtAttach = generations.value
            generations.collect { generation ->
                if (generation != generationAtAttach) tileFailure.value = true
            }
        }
        LaunchedEffect(map) {
            map.events.collect {
                if (it is MapEvent.FrameRendered && it.stats?.mode == RenderStats.Mode.Full) {
                    tileFailure.value = false
                }
            }
        }
        LaunchedEffect(map, tileFailure) {
            snapshotFlow {
                when (map.style.loadState) {
                    StyleLoadState.Ready -> MapRenderStatus.Ready
                    is StyleLoadState.Failed -> MapRenderStatus.Failed
                    else -> MapRenderStatus.Loading
                }
            }.combine(tileFailure) { style, hasTileFailure ->
                if (useEmptyStyle || hasTileFailure) MapRenderStatus.Failed else style
            }.collect { status ->
                if (map.style.loadState is StyleLoadState.Failed) useEmptyStyle = true
                renderStatusChanged(status)
            }
        }
        LaunchedEffect(map, state.cameraCommand?.requestId) {
            state.cameraCommand?.let {
                val camera = when {
                    it.isZoomOnly -> map.cameraPosition.copy(zoom = it.camera.zoom)
                    it.fitPositions.isNotEmpty() -> {
                        val positions = it.fitPositions.unwrappedCoordinates()
                        try {
                            val fit = CameraFit(fitPadding = DpPadding(left = 48.dp, top = 96.dp, right = 64.dp, bottom = 128.dp))
                            val fitted = map.cameraForCoordinates(positions, fit)
                            fitted.copy(zoom = fitted.zoom.coerceAtMost(17.0))
                        } catch (_: IllegalStateException) {
                            it.camera.toLibreCamera()
                        }
                    }
                    else -> it.camera.toLibreCamera()
                }
                map.setCameraPosition(camera)
                if (it.fitPositions.isNotEmpty()) {
                    val longitude = ((camera.center.longitude + 540.0) % 360.0) - 180.0
                    cameraSettled(MapCamera(Position(camera.center.latitude, longitude), camera.zoom))
                }
                state.onCameraApplied(it.requestId)
            }
        }

        // Native symbols draw and hit-test in the basemap frame. These non-drawing nodes
        // only expose each point to accessibility; they do not intercept physical gestures.
        MaplibreMap(modifier = modifier.semantics {
            if (state.devicePosition != null) contentDescription = deviceLabel
        }, state = map, interactions = interactions, uiOptions = uiOptions) {
            state.markers.forEach { marker ->
                key(marker.pointId) {
                    Box(Modifier.placedAt(marker.position.toLibrePosition(), Alignment.BottomCenter)
                        .size(AppTheme.dimensions.minimumTouchTarget)
                        .semantics {
                            contentDescription = marker.label
                            role = Role.Button
                            selected = marker.pointId == state.selectedPointId
                            onClick { onPinSelected(marker.pointId); true }
                        })
                }
            }
            val selected = state.markers.firstOrNull { it.pointId == state.selectedPointId }
            if (selected != null && selectedPointOverlay != null) {
                AnchoredPointPreview(
                    modifier = Modifier.matchParentSize(),
                    projectPoint = {
                        if (map.viewport == null) null else map.screenLocationFromPosition(selected.position.toLibrePosition())
                    },
                    content = selectedPointOverlay,
                )
            }
        }
    }
}

private val regularPinSize = DpSize(38.dp, 48.dp)
private val selectedPinSize = DpSize(44.dp, SelectedMapPinHeight)
private val pointPinStyles = listOf(Res.drawable.map_nearby to regularPinSize) +
    (1..4).map { mapTopicPinImage(it, false) to regularPinSize } +
    (1..4).map { mapTopicPinImage(it, true) to selectedPinSize }
private val pointPinStyleIndices = pointPinStyles.mapIndexed { index, (resource, _) -> resource to index }.toMap()

@Composable
private fun MapPointSymbolLayer(markers: List<MapMarker>, selectedPointId: String?, onPinSelected: (String) -> Unit) {
    val map = LocalMapState.current
    val orderedMarkers by remember(map, markers) {
        derivedStateOf {
            if (map?.viewport == null) {
                markers.sortedByDescending { it.position.latitude }
            } else {
                markers.map { marker ->
                    val y = map.screenLocationFromPosition(marker.position.toLibrePosition())?.y?.value
                    marker to (y ?: Float.NEGATIVE_INFINITY)
                }.sortedBy { (_, y) -> y }.map { (marker, _) -> marker }
            }
        }
    }
    val pins = remember(orderedMarkers, selectedPointId) {
        FeatureCollection(orderedMarkers.mapIndexed { index, marker ->
            val selected = marker.pointId == selectedPointId
            val resource = if (marker.isMuted && !selected) {
                Res.drawable.map_nearby
            } else {
                mapTopicPinImage(marker.topicKeys.size, selected)
            }
            Feature(
                geometry = Point(marker.position.toLibrePosition()),
                properties = buildJsonObject {
                    put("point-id", marker.pointId)
                    put("pin-style", pointPinStyleIndices.getValue(resource))
                    put("pin-order", index)
                },
            )
        })
    }
    val source = rememberGeoJsonSource(GeoJsonData.Features(pins))
    val icons = pointPinStyles.map { (resource, size) -> image(painterResource(resource), size = size) }
    SymbolLayer(
        id = "map-points",
        source = source,
        // Higher sort keys draw over lower keys when overlap is allowed.
        sortKey = feature["pin-order"].asNumber(),
        iconImage = switch(
            input = feature["pin-style"],
            cases = icons.mapIndexed { index, icon -> case(index, icon) },
            fallback = icons.first(),
        ),
        iconAnchor = const(SymbolAnchor.Bottom),
        iconAllowOverlap = const(true),
        iconIgnorePlacement = const(true),
        hitPadding = 8.dp,
        onClick = { features ->
            val frontPin = features.maxByOrNull { it.properties?.get("pin-order")?.jsonPrimitive?.intOrNull ?: -1 }
            val pointId = frontPin?.properties?.get("point-id")?.jsonPrimitive?.contentOrNull
            if (pointId == null) {
                ClickResult.Pass
            } else {
                onPinSelected(pointId)
                ClickResult.Consume
            }
        },
    )
}

@OptIn(DelicateMaplibreComposeApi::class)
private object NativeTileFailures {
    private val failures = MutableStateFlow(0L)
    val generations get() = failures

    init {
        val previous = MapLogging.logger
        // MapLibre exposes tile failures through a process-wide native diagnostic.
        MapLogging.logger = MapLogger { record ->
            if (record.source == MapLogSource.NativeEngine && record.level == MapLogLevel.Error &&
                record.category == "Style" && record.message.startsWith("Failed to load tile ")
            ) {
                failures.update { it + 1 }
            }
            if (previous != null && record.level >= previous.minLevel) previous.log(record)
        }
    }
}

private fun MapCamera.toLibreCamera() = CameraPosition(
    center = LibrePosition(longitude = center.longitude, latitude = center.latitude),
    zoom = zoom,
)

private fun VisibleBounds.toRoyBounds(): BoundingBox? {
    val wrapped = toBoundingBox()
    val south = south.coerceIn(-90.0, 90.0)
    val north = north.coerceIn(-90.0, 90.0)
    if (south >= north || west >= east) return null
    val west = wrapped.southwest.longitude
    val east = wrapped.northeast.longitude
    // The public API accepts one non-wrapping bbox. Keep both sides visible at the date line.
    return if (west < east) BoundingBox(west, south, east, north)
    else BoundingBox(-180.0, south, 180.0, north)
}

private fun Position.toLibrePosition() = LibrePosition(longitude = longitude, latitude = latitude)

private fun List<Position>.unwrappedCoordinates(): List<LibrePosition> {
    val reference = first().longitude
    return map { position ->
        val longitude = reference + ((position.longitude - reference + 540.0) % 360.0) - 180.0
        LibrePosition(longitude = longitude, latitude = position.latitude)
    }
}
