package com.example.roy.presentation.map

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.platform.LocalUriHandler
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.roy.domain.map.Position
import com.example.roy.presentation.components.overlays.AppDialog
import com.example.roy.presentation.components.overlays.AppSnackbarHostState
import com.example.roy.presentation.components.overlays.AppSnackbarMessage
import com.example.roy.presentation.core.CollectMviActions
import com.example.roy.presentation.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.map_create_question
import roy.shared.generated.resources.map_create_close
import roy.shared.generated.resources.map_create_confirm
import roy.shared.generated.resources.map_create_cancel
import roy.shared.generated.resources.map_empty
import roy.shared.generated.resources.map_filter_empty_title
import roy.shared.generated.resources.map_link_open_error
import roy.shared.generated.resources.map_point_gone
import roy.shared.generated.resources.map_single_pin_label

internal val LocalMapSurface = staticCompositionLocalOf<MapSurface> { error("Map renderer is required") }

@Composable
@OptIn(ExperimentalComposeUiApi::class)
internal fun MapScreen(
    viewModel: MapViewModel,
    snackbar: AppSnackbarHostState,
    nextMessageId: () -> Long,
    onOpenDetails: (String) -> Unit,
    onOpenFilters: () -> Unit,
    onCreatePoint: (Position) -> Boolean,
) {
    val viewState by viewModel.viewState.collectAsStateWithLifecycle()
    val uri = LocalUriHandler.current
    val linkFailure = stringResource(Res.string.map_link_open_error)
    val gone = stringResource(Res.string.map_point_gone)
    val empty = stringResource(Res.string.map_empty)
    val filteredEmpty = stringResource(Res.string.map_filter_empty_title)
    val eventHandler: (MapViewEvent) -> Unit = remember(viewModel) { viewModel::handleEvent }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { eventHandler(MapViewEvent.OnScreenResumed) }
    DisposableEffect(viewModel) {
        onDispose { eventHandler(MapViewEvent.OnScreenLeft) }
    }
    BackHandler(enabled = viewState.selectedPointId != null) { eventHandler(MapViewEvent.OnPreviewClosed) }
    val dark = AppTheme.isDark
    val isOffline = !viewState.isOnline || viewState.isUsingCache
    val surface = remember(dark, isOffline) {
        MapLibreSurface(
            styleUrl = if (isOffline) null else MapStyleConfig.url(dark),
            uiOptions = tabMapUiOptions,
        )
    }
    val selectedPoint = (viewState.preview as? PointPreview.Ready)?.point
    val renderedPoints = if (selectedPoint != null && viewState.points.none { it.id == selectedPoint.id }) {
        viewState.points + selectedPoint
    } else viewState.points
    val mapMarkers = renderedPoints.map { point ->
        val topic = point.topics.singleOrNull()
        val label = if (topic == null) {
            point.address
        } else {
            stringResource(Res.string.map_single_pin_label, point.address, topic.label)
        }
        MapMarker(
            pointId = point.id,
            position = point.position,
            label = label,
            topicKeys = point.topics.map { it.presetKey },
        )
    }
    val mapIds = mapMarkers.mapTo(mutableSetOf(), MapMarker::pointId)
    val profileMarkers = viewState.profilePoints.mapNotNull { point ->
        if (point.id in mapIds) null else MapMarker(point.id, point.position, point.address)
    }
    CollectMviActions(viewModel.viewAction) { action ->
        when (action) {
            is MapViewAction.OpenAttribution -> {
                try { uri.openUri(action.url) }
                catch (cancel: kotlinx.coroutines.CancellationException) { throw cancel }
                catch (_: Exception) { snackbar.show(AppSnackbarMessage(nextMessageId(), linkFailure)) }
            }
            MapViewAction.OpenFilters -> onOpenFilters()
            is MapViewAction.OpenDetails -> onOpenDetails(action.pointId)
            is MapViewAction.OpenCreate -> {
                if (!onCreatePoint(action.position)) eventHandler(MapViewEvent.OnCreateNavigationDeclined)
            }
            MapViewAction.ShowEmptyViewportSnackbar -> snackbar.show(
                AppSnackbarMessage(nextMessageId(), empty, durationMillis = 3_000),
            )
            MapViewAction.ShowFilteredEmptyViewportSnackbar -> snackbar.show(AppSnackbarMessage(nextMessageId(), filteredEmpty))
            MapViewAction.PointGone -> snackbar.show(AppSnackbarMessage(nextMessageId(), gone))
        }
    }
    CompositionLocalProvider(LocalMapSurface provides surface) {
        MapView(viewState, mapMarkers + profileMarkers, eventHandler)
    }
    if (viewState.createPosition != null) {
        AppDialog(
            title = stringResource(Res.string.map_create_question),
            confirmText = stringResource(Res.string.map_create_confirm),
            cancelText = stringResource(Res.string.map_create_cancel),
            onConfirm = { eventHandler(MapViewEvent.OnCreateRequested) },
            onCancel = { eventHandler(MapViewEvent.OnCreateCancelled) },
            dismissOnOutsideClick = true,
            closeLabel = stringResource(Res.string.map_create_close),
        )
    }
}

internal object MapStyleConfig {
    fun url(dark: Boolean): String = if (dark) {
        "https://tiles.openfreemap.org/styles/dark"
    } else {
        "https://tiles.openfreemap.org/styles/liberty"
    }
}
