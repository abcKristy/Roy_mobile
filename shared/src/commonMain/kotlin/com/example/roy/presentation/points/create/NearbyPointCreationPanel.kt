package com.example.roy.presentation.points.create

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.roy.domain.map.Position
import com.example.roy.domain.points.NearbyPoint
import com.example.roy.presentation.components.AppHeaderFormat
import com.example.roy.presentation.components.AppScreenHeader
import com.example.roy.presentation.components.PrimaryButton
import com.example.roy.presentation.components.TertiaryButton
import com.example.roy.presentation.map.MapAttribution
import com.example.roy.presentation.map.MapCamera
import com.example.roy.presentation.map.MapLibreSurface
import com.example.roy.presentation.map.MapMarker
import com.example.roy.presentation.map.MapRenderStatus
import com.example.roy.presentation.map.MapStyleConfig
import com.example.roy.presentation.map.MapSurfaceState
import com.example.roy.presentation.components.overlays.fullscreenDialogProperties
import com.example.roy.presentation.theme.AppTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.log2
import kotlin.math.roundToInt
import kotlinx.coroutines.CancellationException
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.create_point_cancel
import roy.shared.generated.resources.create_point_nearby_continue
import roy.shared.generated.resources.create_point_nearby_distance
import roy.shared.generated.resources.create_point_nearby_many
import roy.shared.generated.resources.create_point_nearby_map
import roy.shared.generated.resources.create_point_nearby_map_unavailable
import roy.shared.generated.resources.create_point_nearby_one
import roy.shared.generated.resources.create_point_nearby_selected
import roy.shared.generated.resources.create_point_nearby_title
import roy.shared.generated.resources.map_link_open_error
import roy.shared.generated.resources.map_nearby

@Composable
internal fun NearbyPointCreationPanel(
    position: Position,
    points: List<NearbyPoint>,
    eventHandler: (CreatePointViewEvent) -> Unit,
    showMap: Boolean = true,
) {
    val colors = AppTheme.colors
    val dimensions = AppTheme.dimensions
    val spacing = dimensions.spacing
    val onCancel = { eventHandler(CreatePointViewEvent.OnCancelDialog) }
    Dialog(onDismissRequest = onCancel, properties = fullscreenDialogProperties()) {
        BoxWithConstraints(Modifier.fillMaxSize().background(colors.surface).windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))) {
            val maxSheetHeight = maxHeight * 0.65f
            Column(Modifier.fillMaxSize()) {
                Box(Modifier.fillMaxWidth().weight(1f)) {
                    if (showMap) NearbyComparisonMap(position, points)
                }
                Column(
                    Modifier.fillMaxWidth().heightIn(max = maxSheetHeight)
                        .background(
                            colors.surfaceElevated,
                            RoundedCornerShape(topStart = dimensions.radii.dialog, topEnd = dimensions.radii.dialog),
                        )
                        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
                        .padding(spacing.medium),
                    verticalArrangement = Arrangement.spacedBy(spacing.small),
                ) {
                    AppScreenHeader(
                        title = stringResource(Res.string.create_point_nearby_title),
                        format = AppHeaderFormat.Dialog,
                    )
                    BasicText(
                        stringResource(if (points.size == 1) Res.string.create_point_nearby_one else Res.string.create_point_nearby_many),
                        style = AppTheme.typography.bodySmall.copy(color = colors.textSecondary),
                    )
                    LazyColumn(Modifier.fillMaxWidth().weight(1f, fill = false)) {
                        items(points, key = NearbyPoint::id) { point ->
                            NearbyPointRow(point)
                        }
                    }
                    PrimaryButton(
                        stringResource(Res.string.create_point_nearby_continue),
                        { eventHandler(CreatePointViewEvent.OnConfirmDialog) },
                        Modifier.fillMaxWidth(),
                    )
                    TertiaryButton(stringResource(Res.string.create_point_cancel), onCancel, Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Composable
private fun NearbyPointRow(point: NearbyPoint) {
    val spacing = AppTheme.dimensions.spacing
    val colors = AppTheme.colors
    Row(
        Modifier.fillMaxWidth().padding(vertical = spacing.compact),
        horizontalArrangement = Arrangement.spacedBy(spacing.small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(painterResource(Res.drawable.map_nearby), contentDescription = null, modifier = Modifier.size(22.dp))
        BasicText(point.address, Modifier.weight(1f), AppTheme.typography.body.copy(color = colors.textPrimary))
        BasicText(
            stringResource(Res.string.create_point_nearby_distance, point.distanceMeters.roundToInt()),
            style = AppTheme.typography.bodySmall.copy(color = colors.textSecondary),
            maxLines = 1,
        )
    }
    Spacer(Modifier.fillMaxWidth().height(1.dp).background(colors.outline))
}

@Composable
private fun NearbyComparisonMap(position: Position, points: List<NearbyPoint>) {
    val dark = AppTheme.isDark
    val surface = remember(dark) { MapLibreSurface(MapStyleConfig.url(dark)) }
    val description = stringResource(Res.string.create_point_nearby_map)
    val selectedLabel = stringResource(Res.string.create_point_nearby_selected)
    val state = remember(position, points, selectedLabel) {
        val camera = MapCamera(position, comparisonZoom(position, points))
        MapSurfaceState(
            initialCamera = camera,
            markers = listOf(MapMarker(SelectedLocationKey, position, selectedLabel)) +
                points.map { MapMarker(it.id, it.position, it.address, isMuted = true) },
            selectedPointId = SelectedLocationKey,
        )
    }
    val colors = AppTheme.colors
    val uriHandler = LocalUriHandler.current
    var renderStatus by remember { mutableStateOf(MapRenderStatus.Loading) }
    var hasLinkError by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxWidth().weight(1f)) {
            surface.Content(
                state,
                onViewportChanged = {},
                onPinSelected = {},
                onMapTapped = {},
                onRenderStatusChanged = { renderStatus = it },
                modifier = Modifier.fillMaxSize().clearAndSetSemantics { contentDescription = description },
            )
            if (renderStatus == MapRenderStatus.Failed || hasLinkError) {
                val message = if (hasLinkError) Res.string.map_link_open_error else Res.string.create_point_nearby_map_unavailable
                BasicText(
                    stringResource(message),
                    Modifier.fillMaxWidth().background(colors.surfaceElevated).padding(AppTheme.dimensions.spacing.small),
                    style = AppTheme.typography.bodySmall.copy(color = colors.textSecondary),
                )
            }
        }
        MapAttribution(onOpenLink = { url ->
            try {
                uriHandler.openUri(url)
                hasLinkError = false
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (_: Exception) {
                hasLinkError = true
            }
        })
    }
}

private const val SelectedLocationKey = "nearby-comparison-selected"

private fun comparisonZoom(position: Position, points: List<NearbyPoint>): Double {
    val radius = (points.maxOfOrNull(NearbyPoint::distanceMeters) ?: 0.0).coerceAtLeast(35.0)
    val metersPerPixel = radius / 90.0
    val metersPerPixelAtZoomZero = 156543.03392 * cos(position.latitude * PI / 180).coerceAtLeast(0.08)
    return log2(metersPerPixelAtZoomZero / metersPerPixel).coerceIn(12.0, 19.0)
}
