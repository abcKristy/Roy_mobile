package com.example.roy.presentation.map

import com.example.roy.domain.location.DeviceLocation
import com.example.roy.domain.location.DeviceLocationResult
import com.example.roy.data.offline.OfflineCache
import com.example.roy.data.offline.OfflineRecord
import com.example.roy.domain.map.BoundingBox
import com.example.roy.domain.map.LoadPoint
import com.example.roy.domain.map.LoadViewport
import com.example.roy.domain.map.Point
import com.example.roy.domain.map.PointError
import com.example.roy.domain.map.PointFilter
import com.example.roy.domain.map.PointPage
import com.example.roy.domain.map.PointRepository
import com.example.roy.domain.map.PointResult
import com.example.roy.domain.map.Position
import com.example.roy.domain.map.ViewportQuery
import com.example.roy.domain.profile.ProfileNearbyPoint
import kotlin.coroutines.Continuation
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class MapViewModelTest {
    @Test
    fun attributionRequestEmitsScreenAction() = mapTest {
        val model = model(ControlledPoints())
        val actions = mutableListOf<MapViewAction>()
        backgroundScope.launch { model.viewAction.collect { actions += it } }
        model.handleEvent(MapViewEvent.OnAttributionRequested("https://www.openstreetmap.org/copyright"))
        runCurrent()
        assertEquals(listOf<MapViewAction>(MapViewAction.OpenAttribution("https://www.openstreetmap.org/copyright")), actions)
    }

    @Test
    fun profileGroupNavigationCentersSinglePointAndFitsMultipleWithoutReplacingTheFilter() = mapTest {
        val model = model(ControlledPoints())
        val filter = PointFilter(topicKey = "football")
        model.handleEvent(MapViewEvent.OnFilterChanged(filter))
        val first = ProfileNearbyPoint("one", "Park", Position(55.76, 37.6))
        val second = ProfileNearbyPoint("two", "Court", Position(55.78, 37.62))

        model.handleEvent(MapViewEvent.OnShowProfileGroups(listOf(first)))
        assertEquals(first.position, model.viewState.value.cameraCommand?.camera?.center)
        assertTrue(model.viewState.value.cameraCommand!!.fitPositions.isEmpty())
        assertEquals(listOf(first), model.viewState.value.profilePoints)

        model.handleEvent(MapViewEvent.OnShowProfileGroups(listOf(first, second)))
        val command = assertNotNull(model.viewState.value.cameraCommand)
        assertEquals(listOf(first.position, second.position), command.fitPositions)
        assertEquals(filter, model.viewState.value.appliedFilter)
        val fittedCamera = MapCamera(Position(55.77, 37.61), 14.5)
        model.handleEvent(MapViewEvent.OnCameraSettled(fittedCamera))
        model.handleEvent(MapViewEvent.OnCameraApplied(command.requestId))
        assertEquals(fittedCamera, model.viewState.value.camera)
        assertNull(model.viewState.value.cameraCommand)

        model.handleEvent(MapViewEvent.OnScreenLeft)
        assertTrue(model.viewState.value.profilePoints.isEmpty())
        assertEquals(filter, model.viewState.value.appliedFilter)
    }

    @Test
    fun viewportIgnoresLateSuccessFromCancelledSource() = mapTest {
        val source = ControlledPoints()
        val model = model(source)
        model.handleEvent(MapViewEvent.OnViewportChanged(boundsA))
        runCurrent()
        model.handleEvent(MapViewEvent.OnViewportChanged(boundsB))
        runCurrent()

        source.page(boundsB).reply.resume(page(pointB))
        runCurrent()
        source.page(boundsA).reply.resume(page(pointA))
        runCurrent()

        assertEquals(ViewportQuery(boundsB), model.viewState.value.query)
        assertEquals(listOf(pointB), model.viewState.value.points)
        assertEquals(ViewportContent.Ready, model.viewState.value.viewport)
    }

    @Test
    fun failedNewFilterDoesNotShowOldPinsAndRetryUsesCurrentFilter() = mapTest {
        val source = ControlledPoints()
        val model = model(source)
        model.handleEvent(MapViewEvent.OnViewportChanged(boundsA))
        runCurrent()
        source.page(boundsA).reply.resume(page(pointA))
        runCurrent()

        val filter = PointFilter(topicKey = "football")
        model.handleEvent(MapViewEvent.OnFilterChanged(filter))
        runCurrent()
        val first = source.pages.last()
        first.reply.resume(page(pointB, "second"))
        runCurrent()
        val second = source.pages.last()
        assertEquals(first.query, second.query)
        assertEquals("second", second.cursor)
        second.reply.resume(PointResult.Failure(PointError.Network))
        runCurrent()

        assertTrue(model.viewState.value.points.isEmpty())
        assertEquals(filter, model.viewState.value.appliedFilter)
        assertEquals(ViewportContent.Failed(PointError.Network), model.viewState.value.viewport)
        model.handleEvent(MapViewEvent.OnRetryViewport)
        runCurrent()
        val retry = source.pages.last()
        assertEquals(ViewportQuery(boundsA, filter), retry.query)
        assertNull(retry.cursor)
        retry.reply.resume(page(pointB))
        runCurrent()
        assertEquals(listOf(pointB), model.viewState.value.points)
        assertEquals(ViewportContent.Ready, model.viewState.value.viewport)
    }

    @Test
    fun latestSelectionIgnoresOldSuccessAndGoneFailure() = mapTest {
        for (oldResult in listOf(
            PointResult.Success(pointA),
            PointResult.Failure(PointError.ResourceGone),
        )) {
            val source = ControlledPoints()
            val model = model(source)
            val actions = mutableListOf<MapViewAction>()
            val collector = backgroundScope.launch { model.viewAction.collect { actions += it } }

            model.handleEvent(MapViewEvent.OnPinSelected(pointA.id))
            runCurrent()
            model.handleEvent(MapViewEvent.OnPinSelected(pointB.id))
            runCurrent()
            source.detail(pointB.id).resume(PointResult.Success(pointB))
            runCurrent()
            source.detail(pointA.id).resume(oldResult)
            runCurrent()

            assertEquals(pointB.id, model.viewState.value.selectedPointId)
            assertEquals(PointPreview.Ready(pointB), model.viewState.value.preview)
            assertTrue(actions.isEmpty())
            collector.cancel()
        }
    }

    @Test
    fun closingPreviewIgnoresLateDetailAndCurrentGoneClearsSelection() = mapTest {
        val source = ControlledPoints()
        val model = model(source)
        val actions = mutableListOf<MapViewAction>()
        backgroundScope.launch { model.viewAction.collect { actions += it } }
        model.handleEvent(MapViewEvent.OnViewportChanged(boundsA))
        runCurrent()
        source.page(boundsA).reply.resume(page(pointA))
        runCurrent()
        model.handleEvent(MapViewEvent.OnPinSelected(pointA.id))
        runCurrent()
        val closed = source.detail(pointA.id)
        model.handleEvent(MapViewEvent.OnPreviewClosed)
        closed.resume(PointResult.Success(pointA))
        runCurrent()
        assertNull(model.viewState.value.selectedPointId)
        assertNull(model.viewState.value.preview)

        model.handleEvent(MapViewEvent.OnPinSelected(pointA.id))
        runCurrent()
        source.detail(pointA.id).resume(PointResult.Failure(PointError.ResourceGone))
        runCurrent()
        assertNull(model.viewState.value.selectedPointId)
        assertNull(model.viewState.value.preview)
        assertTrue(model.viewState.value.points.isEmpty())
        assertEquals(listOf<MapViewAction>(MapViewAction.PointGone), actions)
    }

    @Test
    fun detailsUsesCurrentReadyPointAndDoesNotReplayAfterCollectorRestarts() = mapTest {
        val source = ControlledPoints()
        val model = model(source)
        val actions = mutableListOf<MapViewAction>()
        val collector = backgroundScope.launch { model.viewAction.collect { actions += it } }

        model.handleEvent(MapViewEvent.OnPinSelected(pointA.id))
        runCurrent()
        source.detail(pointA.id).resume(PointResult.Success(pointA))
        runCurrent()
        model.handleEvent(MapViewEvent.OnPinSelected(pointB.id))
        model.handleEvent(MapViewEvent.OnDetailsRequested)
        runCurrent()
        assertTrue(actions.isEmpty())
        source.detail(pointB.id).resume(PointResult.Success(pointB))
        runCurrent()

        model.handleEvent(MapViewEvent.OnDetailsRequested)
        model.handleEvent(MapViewEvent.OnDetailsRequested)
        runCurrent()
        collector.cancel()
        runCurrent()
        backgroundScope.launch { model.viewAction.collect { actions += it } }
        runCurrent()

        assertEquals(listOf<MapViewAction>(MapViewAction.OpenDetails(pointB.id)), actions)
    }

    @Test
    fun reconnectRevalidatesCachedPreviewBeforeAllowingDetails() = mapTest {
        val source = ControlledPoints()
        val connectivity = MutableStateFlow(false)
        var snapshot: String? = null
        val cache = OfflineCache(
            OfflineRecord({ snapshot }, { snapshot = it }, { snapshot = null }),
            OfflineRecord({ null }, {}, {}),
        )
        cache.savePins(ViewportQuery(boundsA), listOf(pointA), MoscowCamera.center, MoscowCamera.zoom)
        val model = MapViewModel(
            LoadViewport(source), LoadPoint(source), DeviceLocation { DeviceLocationResult.Unavailable },
            offlineCache = cache, connectivity = connectivity,
        )
        val actions = mutableListOf<MapViewAction>()
        backgroundScope.launch { model.viewAction.collect { actions += it } }
        runCurrent()
        model.handleEvent(MapViewEvent.OnPinSelected(pointA.id))
        assertEquals(PointPreview.Ready(pointA), model.viewState.value.preview)

        connectivity.value = true
        runCurrent()
        source.page(boundsA).reply.resume(PointResult.Success(PointPage(emptyList(), null)))
        runCurrent()
        assertFalse(model.viewState.value.isUsingCache)
        assertEquals(PointPreview.Loading, model.viewState.value.preview)
        model.handleEvent(MapViewEvent.OnDetailsRequested)
        runCurrent()
        assertTrue(actions.isEmpty())

        source.detail(pointA.id).resume(PointResult.Failure(PointError.ResourceGone))
        runCurrent()
        assertNull(model.viewState.value.preview)
        assertNull(model.viewState.value.selectedPointId)
        assertEquals(listOf<MapViewAction>(MapViewAction.PointGone), actions)
        source.pages.last().reply.resume(PointResult.Success(PointPage(emptyList(), null)))
        runCurrent()
    }

    @Test
    fun pendingLocationRequestsAreCoalescedAndCameraCommandCanBeConsumedOnce() = mapTest {
        val result = CompletableDeferred<DeviceLocationResult>()
        var locationCalls = 0
        val location = DeviceLocation {
            locationCalls++
            result.await()
        }
        val model = model(ControlledPoints(), location)
        model.handleEvent(MapViewEvent.OnLocateRequested)
        model.handleEvent(MapViewEvent.OnLocateRequested)
        runCurrent()
        assertTrue(model.viewState.value.isLocating)
        assertEquals(1, locationCalls)

        result.complete(DeviceLocationResult.Located(pointA.position))
        runCurrent()
        val command = assertNotNull(model.viewState.value.cameraCommand)
        assertEquals(pointA.position, model.viewState.value.devicePosition)
        assertFalse(model.viewState.value.isLocating)
        model.handleEvent(MapViewEvent.OnCameraApplied(command.requestId))
        model.handleEvent(MapViewEvent.OnCameraApplied(command.requestId))
        assertNull(model.viewState.value.cameraCommand)
        assertEquals(command.camera, model.viewState.value.camera)
    }

    @Test
    fun backgroundTapAsksBeforeCreatingAndKeepsFirstPositionUntilAnswered() = mapTest {
        val model = model(ControlledPoints())
        val actions = mutableListOf<MapViewAction>()
        backgroundScope.launch { model.viewAction.collect { actions += it } }
        model.handleEvent(MapViewEvent.OnMapTapped(pointA.position))
        model.handleEvent(MapViewEvent.OnMapTapped(pointB.position))
        runCurrent()
        assertEquals(pointA.position, model.viewState.value.createPosition)
        assertTrue(actions.isEmpty())
        model.handleEvent(MapViewEvent.OnCreateRequested)
        model.handleEvent(MapViewEvent.OnCreateRequested)
        runCurrent()
        assertNull(model.viewState.value.createPosition)
        assertEquals(listOf<MapViewAction>(MapViewAction.OpenCreate(pointA.position)), actions)
        model.handleEvent(MapViewEvent.OnMapTapped(pointB.position))
        assertNull(model.viewState.value.createPosition)
        model.handleEvent(MapViewEvent.OnCreateNavigationDeclined)
        model.handleEvent(MapViewEvent.OnMapTapped(pointB.position))
        assertEquals(pointB.position, model.viewState.value.createPosition)
        model.handleEvent(MapViewEvent.OnCreateCancelled)
        model.handleEvent(MapViewEvent.OnCreateRequested)
        runCurrent()
        assertNull(model.viewState.value.createPosition)
        assertEquals(1, actions.size)
    }

    @Test
    fun goingOfflineDismissesCreationQuestionAndRejectsConfirmation() = mapTest {
        val connectivity = MutableStateFlow(true)
        val source = ControlledPoints()
        val model = MapViewModel(LoadViewport(source), LoadPoint(source),
            DeviceLocation { DeviceLocationResult.Unavailable }, connectivity = connectivity)
        val actions = mutableListOf<MapViewAction>()
        backgroundScope.launch { model.viewAction.collect { actions += it } }
        runCurrent()
        model.handleEvent(MapViewEvent.OnMapTapped(pointA.position))
        connectivity.value = false
        runCurrent()
        model.handleEvent(MapViewEvent.OnCreateRequested)
        model.handleEvent(MapViewEvent.OnMapTapped(pointB.position))
        runCurrent()
        assertNull(model.viewState.value.createPosition)
        assertTrue(actions.isEmpty())
    }

    @Test
    fun failedViewportDismissesCreationQuestionAndRejectsCachedCreation() = mapTest {
        val source = ControlledPoints()
        val model = model(source)
        val actions = mutableListOf<MapViewAction>()
        backgroundScope.launch { model.viewAction.collect { actions += it } }
        model.handleEvent(MapViewEvent.OnViewportChanged(boundsA))
        runCurrent()
        model.handleEvent(MapViewEvent.OnMapTapped(pointA.position))
        source.pages.last().reply.resume(PointResult.Failure(PointError.Network))
        runCurrent()
        model.handleEvent(MapViewEvent.OnCreateRequested)
        model.handleEvent(MapViewEvent.OnMapTapped(pointB.position))
        runCurrent()
        assertTrue(model.viewState.value.isUsingCache)
        assertNull(model.viewState.value.createPosition)
        assertTrue(actions.isEmpty())
    }

    @Test
    fun pinSelectionCancelsQuestionAndScreenReturnAllowsAnotherCreation() = mapTest {
        val model = model(ControlledPoints())
        val actions = mutableListOf<MapViewAction>()
        backgroundScope.launch { model.viewAction.collect { actions += it } }
        model.handleEvent(MapViewEvent.OnMapTapped(pointA.position))
        model.handleEvent(MapViewEvent.OnPinSelected(pointB.id))
        assertNull(model.viewState.value.createPosition)
        assertEquals(pointB.id, model.viewState.value.selectedPointId)
        model.handleEvent(MapViewEvent.OnMapTapped(pointA.position))
        assertNull(model.viewState.value.selectedPointId)
        model.handleEvent(MapViewEvent.OnCreateRequested)
        runCurrent()
        model.handleEvent(MapViewEvent.OnScreenLeft)
        model.handleEvent(MapViewEvent.OnScreenResumed)
        model.handleEvent(MapViewEvent.OnMapTapped(pointB.position))
        model.handleEvent(MapViewEvent.OnCreateRequested)
        runCurrent()
        assertEquals(listOf<MapViewAction>(MapViewAction.OpenCreate(pointA.position),
            MapViewAction.OpenCreate(pointB.position)), actions)
    }

    @Test
    fun emptyNoticeWaitsForMapAndDoesNotRepeatWhilePanningEmptyAreas() = mapTest {
        val source = ControlledPoints()
        val model = model(source)
        val actions = mutableListOf<MapViewAction>()
        backgroundScope.launch { model.viewAction.collect { actions += it } }
        model.handleEvent(MapViewEvent.OnViewportChanged(boundsA))
        runCurrent()
        source.pages.last().reply.resume(PointResult.Success(PointPage(emptyList(), null)))
        runCurrent()
        assertTrue(actions.isEmpty())
        model.handleEvent(MapViewEvent.OnRenderingChanged(MapRenderStatus.Ready))
        runCurrent()
        assertEquals(listOf<MapViewAction>(MapViewAction.ShowEmptyViewportSnackbar), actions)
        model.handleEvent(MapViewEvent.OnViewportChanged(boundsB))
        runCurrent()
        source.pages.last().reply.resume(PointResult.Success(PointPage(emptyList(), null)))
        model.handleEvent(MapViewEvent.OnRenderingChanged(MapRenderStatus.Ready))
        runCurrent()
        assertEquals(1, actions.size)
        model.handleEvent(MapViewEvent.OnViewportChanged(boundsA))
        runCurrent()
        source.pages.last().reply.resume(page(pointA))
        runCurrent()
        model.handleEvent(MapViewEvent.OnViewportChanged(boundsB))
        runCurrent()
        source.pages.last().reply.resume(PointResult.Success(PointPage(emptyList(), null)))
        runCurrent()
        assertEquals(2, actions.size)
    }

    @Test
    fun filteredEmptyNoticeWaitsForSuccessfulRender() = mapTest {
        val source = ControlledPoints()
        val model = model(source)
        val actions = mutableListOf<MapViewAction>()
        backgroundScope.launch { model.viewAction.collect { actions += it } }
        model.handleEvent(MapViewEvent.OnRenderingChanged(MapRenderStatus.Failed))
        model.handleEvent(MapViewEvent.OnViewportChanged(boundsA))
        runCurrent()
        source.pages.last().reply.resume(PointResult.Success(PointPage(emptyList(), null)))
        runCurrent()
        assertTrue(actions.isEmpty())
        model.handleEvent(MapViewEvent.OnFilterChanged(PointFilter(topicKey = "football")))
        runCurrent()
        source.pages.last().reply.resume(PointResult.Success(PointPage(emptyList(), null)))
        model.handleEvent(MapViewEvent.OnRenderingChanged(MapRenderStatus.Ready))
        runCurrent()
        assertEquals(listOf<MapViewAction>(MapViewAction.ShowFilteredEmptyViewportSnackbar), actions)
    }

    @Test
    fun filteredEmptyNoticeDeduplicatesPanAndResetsAfterFilterChangeOrNonemptyReply() = mapTest {
        val source = ControlledPoints()
        val model = model(source)
        val actions = mutableListOf<MapViewAction>()
        backgroundScope.launch { model.viewAction.collect { actions += it } }
        model.handleEvent(MapViewEvent.OnFilterChanged(PointFilter(topicKey = "football")))
        model.handleEvent(MapViewEvent.OnRenderingChanged(MapRenderStatus.Ready))
        model.handleEvent(MapViewEvent.OnViewportChanged(boundsA))
        runCurrent()
        assertTrue(actions.isEmpty())
        source.pages.last().reply.resume(PointResult.Success(PointPage(emptyList(), null)))
        runCurrent()
        assertEquals(listOf<MapViewAction>(MapViewAction.ShowFilteredEmptyViewportSnackbar), actions)
        model.handleEvent(MapViewEvent.OnViewportChanged(boundsB))
        runCurrent()
        source.pages.last().reply.resume(PointResult.Success(PointPage(emptyList(), null)))
        runCurrent()
        assertEquals(1, actions.size)
        model.handleEvent(MapViewEvent.OnFilterChanged(PointFilter(topicKey = "running")))
        runCurrent()
        assertEquals(1, actions.size)
        source.pages.last().reply.resume(PointResult.Success(PointPage(emptyList(), null)))
        runCurrent()
        assertEquals(2, actions.size)
        model.handleEvent(MapViewEvent.OnViewportChanged(boundsA))
        runCurrent()
        source.pages.last().reply.resume(page(pointA))
        runCurrent()
        model.handleEvent(MapViewEvent.OnViewportChanged(boundsB))
        runCurrent()
        source.pages.last().reply.resume(PointResult.Success(PointPage(emptyList(), null)))
        runCurrent()
        assertEquals(List<MapViewAction>(3) { MapViewAction.ShowFilteredEmptyViewportSnackbar }, actions)
    }

    @Test
    fun filteredViewportFailureAndOfflineDoNotEmitEmptyNotice() = mapTest {
        val source = ControlledPoints()
        val connectivity = MutableStateFlow(true)
        val model = MapViewModel(LoadViewport(source), LoadPoint(source),
            DeviceLocation { DeviceLocationResult.Unavailable }, connectivity = connectivity)
        val actions = mutableListOf<MapViewAction>()
        backgroundScope.launch { model.viewAction.collect { actions += it } }
        model.handleEvent(MapViewEvent.OnFilterChanged(PointFilter(topicKey = "football")))
        model.handleEvent(MapViewEvent.OnRenderingChanged(MapRenderStatus.Ready))
        model.handleEvent(MapViewEvent.OnViewportChanged(boundsA))
        runCurrent()
        source.pages.last().reply.resume(PointResult.Failure(PointError.Network))
        runCurrent()
        assertTrue(actions.isEmpty())
        connectivity.value = false
        runCurrent()
        model.handleEvent(MapViewEvent.OnViewportChanged(boundsB))
        runCurrent()
        assertTrue(actions.isEmpty())
        assertTrue(model.viewState.value.points.isEmpty())
        assertEquals(ViewportContent.Failed(PointError.Network), model.viewState.value.viewport)
    }

    @Test
    fun zoomAccumulatesPendingCommandsAndClampsWithoutMovingCenter() = mapTest {
        val model = model(ControlledPoints())
        model.handleEvent(MapViewEvent.OnCameraSettled(MapCamera(pointA.position, 12.0)))
        model.handleEvent(MapViewEvent.OnZoomIn)
        assertTrue(assertNotNull(model.viewState.value.cameraCommand).isZoomOnly)
        val oldCommand = assertNotNull(model.viewState.value.cameraCommand)
        model.handleEvent(MapViewEvent.OnZoomIn)
        model.handleEvent(MapViewEvent.OnCameraApplied(oldCommand.requestId))
        assertEquals(14.0, model.viewState.value.cameraCommand?.camera?.zoom)
        repeat(30) { model.handleEvent(MapViewEvent.OnZoomIn) }
        assertEquals(MapCamera(pointA.position, 20.0), model.viewState.value.cameraCommand?.camera)
        repeat(30) { model.handleEvent(MapViewEvent.OnZoomOut) }
        assertEquals(MapCamera(pointA.position, 0.0), model.viewState.value.cameraCommand?.camera)
    }

    @Test
    fun zoomPreservesPendingLocationTargetUntilLatestCameraCommandIsApplied() = mapTest {
        val locationResult = CompletableDeferred<DeviceLocationResult>()
        val model = model(ControlledPoints(), DeviceLocation { locationResult.await() })
        model.handleEvent(MapViewEvent.OnLocateRequested)
        runCurrent()
        locationResult.complete(DeviceLocationResult.Located(pointB.position))
        runCurrent()
        val locationCommand = assertNotNull(model.viewState.value.cameraCommand)
        assertFalse(locationCommand.isZoomOnly)
        assertEquals(MoscowCamera, model.viewState.value.camera)

        model.handleEvent(MapViewEvent.OnZoomIn)
        val firstZoom = assertNotNull(model.viewState.value.cameraCommand)
        assertEquals(MapCamera(pointB.position, 16.0), firstZoom.camera)
        assertFalse(firstZoom.isZoomOnly)
        assertTrue(firstZoom.requestId > locationCommand.requestId)
        model.handleEvent(MapViewEvent.OnZoomIn)
        model.handleEvent(MapViewEvent.OnZoomOut)
        val latest = assertNotNull(model.viewState.value.cameraCommand)
        assertEquals(MapCamera(pointB.position, 16.0), latest.camera)
        assertFalse(latest.isZoomOnly)
        assertTrue(latest.requestId > firstZoom.requestId)

        model.handleEvent(MapViewEvent.OnCameraApplied(locationCommand.requestId))
        model.handleEvent(MapViewEvent.OnCameraApplied(firstZoom.requestId))
        assertEquals(latest, model.viewState.value.cameraCommand)
        assertEquals(MoscowCamera, model.viewState.value.camera)
        model.handleEvent(MapViewEvent.OnCameraApplied(latest.requestId))
        assertNull(model.viewState.value.cameraCommand)
        assertEquals(latest.camera, model.viewState.value.camera)
        assertEquals(pointB.position, model.viewState.value.devicePosition)

        model.handleEvent(MapViewEvent.OnZoomOut)
        val appliedLocationZoom = assertNotNull(model.viewState.value.cameraCommand)
        assertTrue(appliedLocationZoom.isZoomOnly)
        assertEquals(MapCamera(pointB.position, 15.0), appliedLocationZoom.camera)
    }

    @Test
    fun returningWithLocationDisabledClearsOldMarkerWithoutLocatingAgain() = mapTest {
        var accessProblem: DeviceLocationResult? = null
        var locationCalls = 0
        val location = object : DeviceLocation {
            override fun accessProblem() = accessProblem
            override suspend fun locate(): DeviceLocationResult {
                locationCalls++
                return DeviceLocationResult.Located(pointA.position)
            }
        }
        val model = model(ControlledPoints(), location)
        model.handleEvent(MapViewEvent.OnLocateRequested)
        runCurrent()
        val command = assertNotNull(model.viewState.value.cameraCommand)
        model.handleEvent(MapViewEvent.OnCameraApplied(command.requestId))

        accessProblem = DeviceLocationResult.Disabled
        model.handleEvent(MapViewEvent.OnScreenResumed)
        assertNull(model.viewState.value.devicePosition)
        assertEquals(DeviceLocationResult.Disabled, model.viewState.value.locationProblem)
        assertEquals(command.camera, model.viewState.value.camera)
        assertNull(model.viewState.value.cameraCommand)
        assertEquals(1, locationCalls)
    }

    private fun mapTest(block: suspend TestScope.() -> Unit) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            block()
        } finally {
            Dispatchers.resetMain()
        }
    }

    private fun model(
        source: ControlledPoints,
        location: DeviceLocation = DeviceLocation { DeviceLocationResult.Unavailable },
    ) = MapViewModel(LoadViewport(source), LoadPoint(source), location)

    private class ControlledPoints : PointRepository {
        val pages = mutableListOf<PageRequest>()
        private val details = mutableMapOf<String, Continuation<PointResult<Point>>>()

        // Intentionally resume the old call even after its caller cancels.
        override suspend fun getViewportPage(query: ViewportQuery, cursor: String?): PointResult<PointPage> =
            suspendCoroutine { pages += PageRequest(query, cursor, it) }

        override suspend fun getPoint(pointId: String): PointResult<Point> =
            suspendCoroutine { details[pointId] = it }

        fun page(bounds: BoundingBox) = pages.single { it.query.bbox == bounds }

        fun detail(pointId: String) = details.getValue(pointId)
    }

    private data class PageRequest(
        val query: ViewportQuery,
        val cursor: String?,
        val reply: Continuation<PointResult<PointPage>>,
    )

    private companion object {
        val boundsA = BoundingBox(west = 37.59, south = 55.72, east = 37.63, north = 55.76)
        val boundsB = BoundingBox(west = 37.63, south = 55.76, east = 37.67, north = 55.80)
        val pointA = point("a", Position(latitude = 55.74, longitude = 37.61))
        val pointB = point("b", Position(latitude = 55.78, longitude = 37.65))

        fun page(point: Point, next: String? = null) = PointResult.Success(PointPage(listOf(point), next))

        fun point(id: String, position: Position): Point {
            val time = Instant.parse("2026-11-14T12:00:00Z")
            return Point(id, position, "Test address", "manual", 1, emptyList(), time, time)
        }
    }
}
