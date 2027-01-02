package com.example.roy.presentation.map

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.example.roy.domain.location.DeviceLocationResult
import com.example.roy.domain.map.PointError
import com.example.roy.presentation.components.SecondaryButton
import com.example.roy.presentation.components.cards.AppCard
import com.example.roy.presentation.core.formatLocalDateTime
import com.example.roy.presentation.core.russianCountResource
import com.example.roy.presentation.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.map_api_failed
import roy.shared.generated.resources.map_basemap_failed
import roy.shared.generated.resources.map_cached_title
import roy.shared.generated.resources.map_location_area
import roy.shared.generated.resources.map_location_denied
import roy.shared.generated.resources.map_location_disabled
import roy.shared.generated.resources.map_location_hint
import roy.shared.generated.resources.map_location_restricted
import roy.shared.generated.resources.map_location_unavailable
import roy.shared.generated.resources.map_offline
import roy.shared.generated.resources.map_retry
import roy.shared.generated.resources.map_summary_count
import roy.shared.generated.resources.map_nearby_count_one
import roy.shared.generated.resources.map_nearby_count_few
import roy.shared.generated.resources.map_nearby_count_many
import roy.shared.generated.resources.map_summary_title
import roy.shared.generated.resources.offline_fetched_at
import roy.shared.generated.resources.offline_no_basemap
import roy.shared.generated.resources.offline_no_cache

@Composable
internal fun MapFeedback(state: MapViewState, eventHandler: (MapViewEvent) -> Unit) {
    val isOffline = !state.isOnline || state.isUsingCache
    if (isOffline) {
        if (state.viewport is ViewportContent.Failed && state.fetchedAt == null) {
            MapStatus(stringResource(Res.string.offline_no_cache), MapViewEvent.OnRetryViewport, eventHandler)
        } else if (state.preview != null) {
            MapSummaryCard(state)
        }
    } else {
        if (state.renderStatus == MapRenderStatus.Failed) {
            MapStatus(stringResource(Res.string.map_basemap_failed), MapViewEvent.OnRetryBasemap, eventHandler)
        }
        val content = state.viewport
        if (content is ViewportContent.Failed) {
            MapStatus(pointErrorLabel(content.error), MapViewEvent.OnRetryViewport, eventHandler)
        }
    }
    // The bottom summary owns location feedback unless a selected point occupies that space.
    if (state.preview != null || (state.viewport == ViewportContent.Ready && state.visiblePointCount() == 0)) {
        locationProblemLabel(state)?.let { MapStatus(it, null, eventHandler) }
    }
}

@Composable
internal fun MapSummaryCard(state: MapViewState) {
    // No confirmed points yet: pending must not look like a successful empty result.
    val pointCount = state.visiblePointCount()
    if (state.viewport == ViewportContent.Loading && pointCount == 0) return
    val isOffline = !state.isOnline || state.isUsingCache
    if (isOffline && state.viewport is ViewportContent.Failed && state.fetchedAt == null) return
    val location = locationProblemLabel(state)
    if (!isOffline && location == null && state.viewport is ViewportContent.Failed) return
    AppCard(Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite }) {
        when {
            isOffline -> {
                MapSummaryTitle(stringResource(Res.string.map_cached_title))
                state.fetchedAt?.let {
                    MapSummaryText(stringResource(Res.string.offline_fetched_at, formatLocalDateTime(it)))
                }
                MapSummaryText(stringResource(Res.string.offline_no_basemap))
                MapSummaryCount(pointCount, isCached = true)
            }
            location != null -> {
                MapSummaryTitle(stringResource(Res.string.map_location_area))
                MapSummaryText(location)
                MapSummaryText(stringResource(Res.string.map_location_hint))
                MapSummaryCount(pointCount)
            }
            else -> {
                MapSummaryTitle(stringResource(Res.string.map_summary_title))
                MapSummaryCount(pointCount)
            }
        }
    }
}

@Composable
private fun MapSummaryTitle(text: String) {
    BasicText(text, style = AppTheme.typography.headingSmall.copy(color = AppTheme.colors.textPrimary))
}

@Composable
private fun MapSummaryText(text: String) {
    BasicText(text, style = AppTheme.typography.bodySmall.copy(color = AppTheme.colors.textSecondary))
}

@Composable
private fun MapSummaryCount(count: Int, isCached: Boolean = false) {
    val label = if (isCached) Res.string.map_summary_count else russianCountResource(
        count.toLong(),
        one = Res.string.map_nearby_count_one,
        few = Res.string.map_nearby_count_few,
        many = Res.string.map_nearby_count_many,
    )
    BasicText(
        stringResource(label, count),
        style = AppTheme.typography.caption.copy(
            color = if (AppTheme.isDark) AppTheme.colors.primaryHover else AppTheme.colors.primaryPressed,
        ),
    )
}

@Composable
private fun locationProblemLabel(state: MapViewState): String? {
    val label = when (state.locationProblem) {
        DeviceLocationResult.Denied -> Res.string.map_location_denied
        DeviceLocationResult.Restricted -> Res.string.map_location_restricted
        DeviceLocationResult.Disabled -> Res.string.map_location_disabled
        DeviceLocationResult.Unavailable -> Res.string.map_location_unavailable
        else -> null
    }
    return label?.let { stringResource(it) }
}

@Composable
internal fun MapStatus(text: String, retry: MapViewEvent?, eventHandler: (MapViewEvent) -> Unit) {
    AppCard {
        BasicText(
            text,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            style = AppTheme.typography.bodySmall.copy(color = AppTheme.colors.textPrimary),
        )
        if (retry != null) SecondaryButton(stringResource(Res.string.map_retry), { eventHandler(retry) })
    }
}

@Composable
internal fun pointErrorLabel(error: PointError): String =
    stringResource(if (error == PointError.Network) Res.string.map_offline else Res.string.map_api_failed)

private fun MapViewState.visiblePointCount(): Int {
    val loadedIds = points.mapTo(mutableSetOf()) { it.id }
    val bounds = query?.bbox
    val focusedCount = profilePoints.count { point ->
        point.id !in loadedIds && (bounds == null ||
            point.position.latitude in bounds.south..bounds.north && point.position.longitude in bounds.west..bounds.east)
    }
    return points.size + focusedCount
}
