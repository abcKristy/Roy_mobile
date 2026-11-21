package com.example.roy.presentation.chat

import androidx.lifecycle.viewModelScope
import com.example.roy.domain.auth.AuthResult
import com.example.roy.domain.auth.AuthError
import com.example.roy.domain.auth.AuthErrorCode
import com.example.roy.domain.auth.SessionCoordinator
import com.example.roy.domain.auth.SessionStatus
import com.example.roy.domain.auth.SessionTestRepository
import com.example.roy.domain.auth.SessionTestStore
import com.example.roy.domain.chat.ChatDetail
import com.example.roy.domain.chat.ChatHistoryPage
import com.example.roy.domain.chat.ChatHistoryRepository
import com.example.roy.domain.chat.ChatMessage
import com.example.roy.domain.chat.ChatListItem
import com.example.roy.domain.chat.ChatReadCursor
import com.example.roy.domain.chat.ChatReadReply
import com.example.roy.domain.chat.ChatRealtimeEvent
import com.example.roy.domain.chat.ChatWriteRepository
import com.example.roy.domain.points.PointDetailGateway
import com.example.roy.domain.points.PointTopicInput
import com.example.roy.domain.offline.CachedRoom
import com.example.roy.domain.offline.ChatCacheStore
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class TopicChatReconciliationTest {
    @Test
    fun reconnectDuringCacheReadRestoresLiveChatWithoutAnotherResume() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val fixture = Fixture().apply { historyGate.complete(Unit) }
        val cache = GatedRoomCache()
        val model = fixture.model(offlineCache = cache)
        try {
            model.handleEvent(TopicChatViewEvent.OnResume)
            runCurrent()
            assertTrue(model.viewState.value.canInteract)

            fixture.connectivity.value = false
            runCurrent()
            assertTrue(cache.readEntered.isCompleted)
            fixture.connectivity.value = true
            runCurrent()
            assertTrue(model.viewState.value.isOnline)
            assertEquals(1, fixture.detailCalls)

            cache.readGate.complete(Unit)
            runCurrent()

            assertNull(model.viewState.value.cachedFetchedAt)
            assertTrue(model.viewState.value.canInteract)
            assertEquals(2, fixture.detailCalls)
        } finally {
            model.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun failedReconnectWithoutNewEventKeepsCacheWithoutRetryLoop() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val fixture = Fixture().apply { historyGate.complete(Unit) }
        val cache = GatedRoomCache()
        val model = fixture.model(offlineCache = cache)
        try {
            model.handleEvent(TopicChatViewEvent.OnResume)
            runCurrent()
            fixture.connectivity.value = false
            runCurrent()
            cache.readGate.complete(Unit)
            runCurrent()

            fixture.isDetailUnavailable = true
            fixture.connectivity.value = true
            runCurrent()
            advanceTimeBy(60_000)
            runCurrent()

            assertTrue(model.viewState.value.isOnline)
            assertEquals(cache.fetchedAt, model.viewState.value.cachedFetchedAt)
            assertFalse(model.viewState.value.canInteract)
            assertEquals(2, fixture.detailCalls)
        } finally {
            model.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun backClosesExpandedActionsBeforeLeavingChat() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val fixture = Fixture()
        val model = fixture.model()
        try {
            model.handleEvent(TopicChatViewEvent.OnToggleActions)
            assertTrue(model.viewState.value.isActionsExpanded)
            model.handleEvent(TopicChatViewEvent.OnBack)
            assertFalse(model.viewState.value.isActionsExpanded)
        } finally {
            model.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun eventBetweenHistorySnapshotAndResponseIsMergedOnce() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val fixture = Fixture()
        val model = fixture.model()
        try {
            model.handleEvent(TopicChatViewEvent.OnResume)
            runCurrent()
            fixture.events.emit(ChatRealtimeEvent.MessageCreated(message(2)))
            runCurrent()
            assertTrue(model.viewState.value.messages.isEmpty())

            fixture.historyGate.complete(Unit)
            runCurrent()
            assertEquals(listOf(2L, 1L), model.viewState.value.messages.map(ChatMessage::messageSeq))
        } finally {
            model.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun delayedMembershipEventHidesDataUntilFreshDetailConfirmsAccess() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val fixture = Fixture()
        val model = fixture.model()
        try {
            fixture.historyGate.complete(Unit)
            model.handleEvent(TopicChatViewEvent.OnResume)
            runCurrent()
            assertTrue(model.viewState.value.canInteract)

            val verification = CompletableDeferred<Unit>()
            fixture.detailGate = verification
            fixture.events.emit(ChatRealtimeEvent.AccessLost("chat"))
            runCurrent()
            assertTrue(model.viewState.value.isAccessUncertain)
            assertFalse(model.viewState.value.canInteract)

            verification.complete(Unit)
            runCurrent()
            assertFalse(model.viewState.value.isAccessUncertain)
            assertTrue(model.viewState.value.canInteract)
        } finally {
            model.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun visibleReadRetriesTransientFailureWithoutAnotherVisibilityEvent() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val fixture = Fixture().apply { historyGate.complete(Unit) }
        var attempts = 0
        val model = fixture.model(ChatReadCursor { sequence ->
            if (++attempts == 1) AuthResult.Failure(AuthError(AuthErrorCode.Network))
            else AuthResult.Success(sequence)
        })
        try {
            model.handleEvent(TopicChatViewEvent.OnResume)
            runCurrent()
            model.handleEvent(TopicChatViewEvent.OnVisibleMessage(1L))
            advanceTimeBy(251)
            assertEquals(1, attempts)
            advanceTimeBy(1_000)
            assertEquals(2, attempts)
        } finally {
            model.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun reportCannotSubmitOfflineAndDiscardClearsDraft() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val auth = SessionTestRepository()
        val session = SessionCoordinator(auth, SessionTestStore().apply { saved = auth.first })
        session.restore()
        val scope = (session.state.value as SessionStatus.Active).scopeId
        val connectivity = MutableStateFlow(true)
        val model = ChatReportViewModel(ChatReportTarget("author", "Автор"), "chat", scope, session, UnusedWriter, connectivity)
        try {
            model.handleEvent(ChatReportEvent.OnEdit("Причина жалобы"))
            connectivity.value = false
            runCurrent()
            model.handleEvent(ChatReportEvent.OnSubmit)
            runCurrent()
            assertFalse(model.viewState.value.canSubmit)
            assertFalse(model.viewState.value.isSubmitting)
            model.discard()
            assertEquals("", model.viewState.value.reason)
        } finally {
            model.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    private class Fixture {
        val events = MutableSharedFlow<ChatRealtimeEvent>()
        val connectivity = MutableStateFlow(true)
        val historyGate = CompletableDeferred<Unit>()
        var detailGate: CompletableDeferred<Unit>? = null
        var detailCalls = 0
        var isDetailUnavailable = false

        private val repository = object : ChatHistoryRepository {
            override suspend fun detail(chatId: String, token: String): AuthResult<ChatReadReply<ChatDetail>> {
                detailCalls++
                if (isDetailUnavailable) {
                    check(detailCalls <= 3) { "Unexpected unbounded detail retry" }
                    return AuthResult.Failure(AuthError(AuthErrorCode.Network))
                }
                detailGate?.await()
                return AuthResult.Success(ChatReadReply.Data(ChatDetail(chatId, "point", "topic", "Бег", "Адрес", "fixture-user", 0, 1)))
            }

            override suspend fun history(chatId: String, token: String, beforeSeq: Long?, afterSeq: Long?) =
                AuthResult.Success(ChatReadReply.Data(
                    if (afterSeq == null) {
                        historyGate.await()
                        ChatHistoryPage(listOf(message(1)), null, null)
                    } else ChatHistoryPage(listOf(message(2)), null, null)
                ))

            override suspend fun search(chatId: String, token: String, query: String, cursor: String?) =
                error("Unexpected search")
        }

        suspend fun model(
            unread: ChatReadCursor = ChatReadCursor { AuthResult.Success(it) },
            offlineCache: ChatCacheStore? = null,
        ): TopicChatViewModel {
            val auth = SessionTestRepository()
            val session = SessionCoordinator(auth, SessionTestStore().apply { saved = auth.first })
            session.restore()
            val scope = (session.state.value as SessionStatus.Active).scopeId
            return TopicChatViewModel(
                scope, "point", "topic", "chat", session, repository, UnusedPointDetails,
                unread, UnusedWriter, { events }, connectivity, {}, offlineCache = offlineCache,
            )
        }
    }

    private class GatedRoomCache : ChatCacheStore {
        val fetchedAt = Instant.parse("2026-11-15T10:00:00Z")
        val readEntered = CompletableDeferred<Unit>()
        val readGate = CompletableDeferred<Unit>()
        private var room: CachedRoom? = null

        override suspend fun readRoom(userId: String, chatId: String): CachedRoom? {
            readEntered.complete(Unit)
            readGate.await()
            return room
        }

        override suspend fun saveRoom(userId: String, detail: ChatDetail, messages: List<ChatMessage>, nextBeforeSeq: Long?, refresh: Boolean) {
            room = CachedRoom(detail, messages, fetchedAt, nextBeforeSeq)
        }

        override suspend fun readChatList(userId: String) = error("Unexpected chat list read")
        override suspend fun saveChatList(userId: String, rows: List<ChatListItem>, complete: Boolean, refresh: Boolean) =
            error("Unexpected chat list write")
        override suspend fun evictRoom(userId: String, chatId: String) { room = null }
        override suspend fun clearPrivate() { room = null }
    }

    private object UnusedPointDetails : PointDetailGateway {
        override suspend fun point(pointId: String) = error("Unexpected point")
        override suspend fun memberships(pointId: String, scopeId: Long, chatIds: Set<String>) = error("Unexpected memberships")
        override suspend fun presets() = error("Unexpected presets")
        override suspend fun add(pointId: String, scopeId: Long, topic: PointTopicInput, key: String) = error("Unexpected add")
        override suspend fun join(chatId: String, scopeId: Long) = error("Unexpected join")
        override suspend fun leave(chatId: String, scopeId: Long) = error("Unexpected leave")
    }

    private object UnusedWriter : ChatWriteRepository {
        override suspend fun send(chatId: String, text: String, key: String, token: String) = error("Unexpected send")
        override suspend fun report(chatId: String, targetUserId: String, reason: String, key: String, token: String) =
            error("Unexpected report")
    }

    companion object {
        private fun message(sequence: Long) = ChatMessage(
            "message-" + sequence, "chat", sequence, "text", null, "Сообщение", null,
            Instant.parse("2026-11-15T10:00:00Z"),
        )
    }
}
