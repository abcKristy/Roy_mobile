package com.example.roy.presentation.points.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import com.example.roy.domain.map.Point
import com.example.roy.presentation.map.MapAttribution
import com.example.roy.presentation.map.MapCamera
import com.example.roy.presentation.map.MapMarker
import com.example.roy.presentation.map.MapRenderStatus
import com.example.roy.presentation.map.MapSurface
import com.example.roy.presentation.map.MapSurfaceState
import com.example.roy.presentation.components.feedback.LoadingMode
import com.example.roy.presentation.components.feedback.LoadingState
import com.example.roy.presentation.theme.AppTheme

/** Location context only: panning/zooming never selects, edits or joins a point. */
@Composable
internal fun PointLocationPreview(
    point: Point,
    surface: MapSurface?,
    description: String,
    loadingText: String,
    unavailableText: String,
    onOpenAttribution: (String) -> Unit,
    linkError: String? = null,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val spacing = AppTheme.dimensions.spacing
    var renderStatus by remember(point.id, point.position, surface) { mutableStateOf(MapRenderStatus.Loading) }
    val state = remember(point.id, point.position, point.address, point.topics) {
        MapSurfaceState(
            initialCamera = MapCamera(point.position, zoom = 15.0),
            selectedPointId = point.id,
            markers = listOf(MapMarker(point.id, point.position, point.address, point.topics.map { it.presetKey })),
        )
    }
    Column(modifier.fillMaxWidth()) {
    Box(
        modifier = Modifier.fillMaxWidth().aspectRatio(1.7f)
            .clip(RoundedCornerShape(AppTheme.dimensions.radii.large))
            .background(colors.surfaceElevated),
    ) {
        if (surface != null) {
            key(point.id, point.position, surface) {
                surface.Content(
                    state = state,
                    onViewportChanged = {},
                    onPinSelected = {},
                    onMapTapped = {},
                    onRenderStatusChanged = { renderStatus = it },
                    // Do not announce a marker button whose business action is intentionally absent.
                    modifier = Modifier.fillMaxSize().clearAndSetSemantics { contentDescription = description },
                )
            }
        }
        val status = when {
            surface == null || renderStatus == MapRenderStatus.Failed -> unavailableText
            else -> null
        }
        if (surface != null && renderStatus == MapRenderStatus.Loading) {
            LoadingState(
                mode = LoadingMode.Inline,
                contentDescription = loadingText,
                modifier = Modifier.align(Alignment.TopCenter),
            )
        }
        status?.let {
            BasicText(
                text = it,
                modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth()
                    .background(colors.surfaceElevated).padding(spacing.small),
                style = AppTheme.typography.bodySmall.copy(color = colors.textSecondary, textAlign = TextAlign.Center),
            )
        }
    }
    if (surface != null) MapAttribution(onOpenLink = onOpenAttribution)
    linkError?.let {
        BasicText(
            text = it,
            modifier = Modifier.padding(vertical = spacing.extraSmall),
            style = AppTheme.typography.caption.copy(color = colors.error),
        )
    }
    }
}
