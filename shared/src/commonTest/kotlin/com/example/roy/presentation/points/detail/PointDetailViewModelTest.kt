package com.example.roy.presentation.points.detail

import com.example.roy.domain.auth.AuthError
import com.example.roy.domain.auth.AuthErrorCode
import com.example.roy.domain.auth.AuthResult
import com.example.roy.domain.map.Point
import com.example.roy.domain.map.PointError
import com.example.roy.domain.map.PointResult
import com.example.roy.domain.map.PointTopic
import com.example.roy.domain.map.Position
import com.example.roy.domain.points.DetailReply
import com.example.roy.domain.points.PointDetailGateway
import com.example.roy.domain.points.PointTopicInput
import com.example.roy.domain.points.TopicPreset
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class PointDetailViewModelTest {
    @Test
    fun duplicateRefreshesAndSelectsExistingWithoutJoin() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val gateway = Gateway()
            val model = PointDetailViewModel(POINT_ID, null, 1, true, gateway)
            runCurrent()
            model.handleEvent(PointDetailEvent.OnPresetSelected("other"))
            model.handleEvent(PointDetailEvent.OnCustomLabelChanged("  шахматы  "))
            gateway.point = PointResult.Success(sample(Original, Existing))
            model.handleEvent(PointDetailEvent.OnAddConfirmed)
            runCurrent()

            assertEquals(listOf(Original, Existing), model.viewState.value.point?.topics)
            assertEquals(Existing.id, model.viewState.value.selectedTopicId)
            assertFalse(model.viewState.value.isAddSheetOpen)
            assertEquals(0, gateway.joins)
            assertEquals(listOf(PointTopicInput("other", "шахматы")), gateway.adds)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun leaveCancelKeepsMembershipAndConfirmedGoneInvalidatesPoint() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val gateway = Gateway()
            val model = PointDetailViewModel(POINT_ID, Original.id, 1, false, gateway)
            val actions = mutableListOf<PointDetailAction>()
            backgroundScope.launch { model.viewAction.collect { actions += it } }
            runCurrent()
            model.handleEvent(PointDetailEvent.OnLeaveRequested)
            model.handleEvent(PointDetailEvent.OnDialogDismissed)
            assertEquals(0, gateway.leaves)
            assertTrue(Original.chatId in model.viewState.value.memberChatIds)

            gateway.point = PointResult.Failure(PointError.ResourceGone)
            model.handleEvent(PointDetailEvent.OnLeaveRequested)
            model.handleEvent(PointDetailEvent.OnLeaveConfirmed)
            model.handleEvent(PointDetailEvent.OnLeaveConfirmed)
            runCurrent()

            assertEquals(1, gateway.leaves)
            assertTrue(model.viewState.value.isGone)
            assertTrue(PointDetailAction.PointChanged(POINT_ID, true) in actions)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun uncertainAddReusesKeyOnlyOnExplicitConfirm() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val gateway = Gateway().apply {
                addReply = DetailReply.AuthFailure(AuthError(AuthErrorCode.Network))
            }
            val model = PointDetailViewModel(POINT_ID, null, 1, true, gateway)
            runCurrent()
            model.handleEvent(PointDetailEvent.OnPresetSelected("other"))
            model.handleEvent(PointDetailEvent.OnCustomLabelChanged("Шахматы"))
            model.handleEvent(PointDetailEvent.OnAddConfirmed)
            model.handleEvent(PointDetailEvent.OnAddConfirmed)
            runCurrent()
            assertEquals(1, gateway.addKeys.size)
            assertEquals(PointDetailError.Network, model.viewState.value.sheetError)

            model.handleEvent(PointDetailEvent.OnAddConfirmed)
            runCurrent()
            assertEquals(2, gateway.addKeys.size)
            assertEquals(1, gateway.addKeys.distinct().size)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun guestJoinEmitsGuardWithSelectedTopicAndDoesNotMutate() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val gateway = Gateway()
            val model = PointDetailViewModel(POINT_ID, null, null, false, gateway)
            val actions = mutableListOf<PointDetailAction>()
            backgroundScope.launch { model.viewAction.collect { actions += it } }
            runCurrent()
            model.handleEvent(PointDetailEvent.OnJoinRequested)
            runCurrent()
            assertEquals(listOf<PointDetailAction>(PointDetailAction.RequireJoin(POINT_ID, Original.id, Original.chatId)), actions)
            assertEquals(0, gateway.joins)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun offlineBlocksMutationsAndClosesIdleDialogsButAllowsMemberChat() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val online = MutableStateFlow(true)
            val gateway = Gateway().apply { point = PointResult.Success(sample(Original, Existing)) }
            val model = PointDetailViewModel(POINT_ID, null, 1, false, gateway, online)
            val actions = mutableListOf<PointDetailAction>()
            backgroundScope.launch { model.viewAction.collect { actions += it } }
            runCurrent()
            model.handleEvent(PointDetailEvent.OnLeaveRequested)
            assertTrue(model.viewState.value.isLeaveDialogOpen)
            online.value = false
            runCurrent()
            assertFalse(model.viewState.value.isOnline)
            assertFalse(model.viewState.value.isLeaveDialogOpen)
            model.handleEvent(PointDetailEvent.OnLeaveConfirmed)
            model.handleEvent(PointDetailEvent.OnLeaveRequested)
            model.handleEvent(PointDetailEvent.OnAddRequested)
            model.handleEvent(PointDetailEvent.OnAddConfirmed)
            model.handleEvent(PointDetailEvent.OnJoinRequested)
            runCurrent()
            assertTrue(actions.any { it is PointDetailAction.OpenChat && it.chatId == Original.chatId })
            model.handleEvent(PointDetailEvent.OnTopicSelected(Existing.id))
            model.handleEvent(PointDetailEvent.OnJoinRequested)
            runCurrent()
            assertEquals(0, gateway.joins)
            assertEquals(0, gateway.leaves)
            assertTrue(gateway.addKeys.isEmpty())
            assertFalse(model.viewState.value.isAddSheetOpen)
            online.value = true
            runCurrent()
            model.handleEvent(PointDetailEvent.OnAddRequested)
            runCurrent()
            model.handleEvent(PointDetailEvent.OnPresetSelected("other"))
            model.handleEvent(PointDetailEvent.OnCustomLabelChanged("Шахматы"))
            assertTrue(model.viewState.value.isAddSheetOpen)
            online.value = false
            runCurrent()
            model.handleEvent(PointDetailEvent.OnAddConfirmed)
            runCurrent()
            assertFalse(model.viewState.value.isAddSheetOpen)
            assertTrue(gateway.addKeys.isEmpty())
            online.value = true
            runCurrent()
            model.handleEvent(PointDetailEvent.OnJoinRequested)
            runCurrent()
            assertEquals(1, gateway.joins)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun offlineDuringPendingAddKeepsAttemptUntilResultThenClosesDialog() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val online = MutableStateFlow(true)
            val reply = CompletableDeferred<DetailReply<PointTopic>>()
            val gateway = Gateway().apply { pendingAdd = reply }
            val model = PointDetailViewModel(POINT_ID, null, 1, true, gateway, online)
            runCurrent()
            model.handleEvent(PointDetailEvent.OnPresetSelected("other"))
            model.handleEvent(PointDetailEvent.OnCustomLabelChanged("Шахматы"))
            model.handleEvent(PointDetailEvent.OnAddConfirmed)
            runCurrent()
            online.value = false
            runCurrent()
            assertTrue(model.viewState.value.isAddSheetOpen)
            assertEquals(PointDetailOperation.Add, model.viewState.value.operation)
            model.handleEvent(PointDetailEvent.OnAddConfirmed)
            assertEquals(1, gateway.addKeys.size)
            reply.complete(DetailReply.AuthFailure(AuthError(AuthErrorCode.Network)))
            runCurrent()
            assertFalse(model.viewState.value.isAddSheetOpen)
            assertEquals(null, model.viewState.value.operation)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun initialOfflineDoesNotLaunchAddSheetOrGuestJoinGuard() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val online = MutableStateFlow(false)
            val gateway = Gateway()
            val model = PointDetailViewModel(POINT_ID, null, null, true, gateway, online)
            val actions = mutableListOf<PointDetailAction>()
            backgroundScope.launch { model.viewAction.collect { actions += it } }
            runCurrent()
            model.handleEvent(PointDetailEvent.OnJoinRequested)
            model.handleEvent(PointDetailEvent.OnAddRequested)
            runCurrent()
            assertFalse(model.viewState.value.isAddSheetOpen)
            assertTrue(actions.isEmpty())
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun topicSearchAcceptsUnicodeBoundaryAndPreservesQueryAfterOversizedPaste() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val model = PointDetailViewModel(POINT_ID, null, 1L, false, Gateway(), MutableStateFlow(true))
            runCurrent()
            model.handleEvent(PointDetailEvent.OnAddRequested)
            runCurrent()
            assertTrue(model.viewState.value.isAddSheetOpen)
            val boundary = "\uD83D\uDE00".repeat(100)
            model.handleEvent(PointDetailEvent.OnTopicQueryChanged(boundary))
            assertEquals(boundary, model.viewState.value.topicQuery)
            model.handleEvent(PointDetailEvent.OnTopicQueryChanged(boundary + "x"))
            assertEquals(boundary, model.viewState.value.topicQuery)
            model.handleEvent(PointDetailEvent.OnTopicQueryChanged("shorter"))
            assertEquals("shorter", model.viewState.value.topicQuery)
            model.handleEvent(PointDetailEvent.OnTopicQueryChanged(""))
            assertEquals("", model.viewState.value.topicQuery)
        } finally {
            Dispatchers.resetMain()
        }
    }

    private class Gateway : PointDetailGateway {
        var point: PointResult<Point> = PointResult.Success(sample(Original))
        val adds = mutableListOf<PointTopicInput>()
        val addKeys = mutableListOf<String>()
        var addReply: DetailReply<PointTopic> = DetailReply.Duplicate
        var pendingAdd: CompletableDeferred<DetailReply<PointTopic>>? = null
        var joins = 0
        var leaves = 0

        override suspend fun point(pointId: String) = point
        override suspend fun memberships(pointId: String, scopeId: Long, chatIds: Set<String>) =
            AuthResult.Success(setOf(Original.chatId))
        override suspend fun presets() = AuthResult.Success(listOf(TopicPreset("other", "Другое")))
        override suspend fun add(pointId: String, scopeId: Long, topic: PointTopicInput, key: String): DetailReply<PointTopic> {
            adds += topic
            addKeys += key
            return pendingAdd?.await() ?: addReply
        }
        override suspend fun join(chatId: String, scopeId: Long): DetailReply<Unit> {
            joins++
            return DetailReply.Success(Unit)
        }
        override suspend fun leave(chatId: String, scopeId: Long): DetailReply<Unit> {
            leaves++
            return DetailReply.Success(Unit)
        }
    }

    private companion object {
        const val POINT_ID = "point"
        val Original = PointTopic("topic-1", "other", "Бег", 2, "chat-1")
        val Existing = PointTopic("topic-2", "other", "Шахматы", 1, "chat-2")
        val Time = Instant.parse("2026-11-15T00:00:00Z")
        fun sample(vararg topics: PointTopic) = Point(
            POINT_ID, Position(55.7, 37.6), "Адрес", "manual", 2, topics.toList(), Time, Time,
        )
    }
}
