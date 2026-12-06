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
import com.example.roy.presentation.components.feedback.LoadingMode
import com.example.roy.presentation.components.feedback.LoadingState
import com.example.roy.presentation.core.formatLocalDateTime
import com.example.roy.presentation.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.map_api_failed
import roy.shared.generated.resources.map_basemap_failed
import roy.shared.generated.resources.map_cached_title
import roy.shared.generated.resources.map_change_filters
import roy.shared.generated.resources.map_empty
import roy.shared.generated.resources.map_filter_empty_hint
import roy.shared.generated.resources.map_filter_empty_title
import roy.shared.generated.resources.map_loading
import roy.shared.generated.resources.map_location_area
import roy.shared.generated.resources.map_location_denied
import roy.shared.generated.resources.map_location_disabled
import roy.shared.generated.resources.map_location_hint
import roy.shared.generated.resources.map_location_restricted
import roy.shared.generated.resources.map_location_unavailable
import roy.shared.generated.resources.map_offline
import roy.shared.generated.resources.map_retry
import roy.shared.generated.resources.map_summary_count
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
    if (state.preview != null || (state.viewport == ViewportContent.Ready && state.points.isEmpty())) {
        locationProblemLabel(state)?.let { MapStatus(it, null, eventHandler) }
    }
}

@Composable
internal fun MapSummaryCard(state: MapViewState) {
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
                MapSummaryCount(state.points.size)
            }
            location != null -> {
                MapSummaryTitle(stringResource(Res.string.map_location_area))
                MapSummaryText(location)
                MapSummaryText(stringResource(Res.string.map_location_hint))
                MapSummaryCount(state.points.size)
            }
            state.viewport == ViewportContent.Loading && state.points.isEmpty() -> {
                LoadingState(LoadingMode.Inline, stringResource(Res.string.map_loading))
            }
            else -> {
                MapSummaryTitle(stringResource(Res.string.map_summary_title))
                MapSummaryCount(state.points.size)
            }
        }
    }
}

@Composable
internal fun MapEmptyFeedback(isFiltered: Boolean, eventHandler: (MapViewEvent) -> Unit) {
    AppCard(Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite }) {
        MapSummaryTitle(stringResource(if (isFiltered) Res.string.map_filter_empty_title else Res.string.map_empty))
        if (isFiltered) {
            MapSummaryText(stringResource(Res.string.map_filter_empty_hint))
            MapOverlayAction(stringResource(Res.string.map_change_filters), { eventHandler(MapViewEvent.OnOpenFilters) })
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
private fun MapSummaryCount(count: Int) {
    BasicText(
        stringResource(Res.string.map_summary_count, count),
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
