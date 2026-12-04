package com.example.roy.presentation.chat

import androidx.lifecycle.viewModelScope
import com.example.roy.data.offline.OfflineCache
import com.example.roy.data.offline.OfflineRecord
import com.example.roy.domain.auth.AuthError
import com.example.roy.domain.auth.AuthErrorCode
import com.example.roy.domain.auth.AuthResult
import com.example.roy.domain.auth.SessionCoordinator
import com.example.roy.domain.auth.SessionStatus
import com.example.roy.domain.auth.SessionTestRepository
import com.example.roy.domain.auth.SessionTestStore
import com.example.roy.domain.chat.ChatDetail
import com.example.roy.domain.chat.ChatHistoryPage
import com.example.roy.domain.chat.ChatHistoryRepository
import com.example.roy.domain.chat.ChatMessage
import com.example.roy.domain.chat.ChatReadCursor
import com.example.roy.domain.chat.ChatReadReply
import com.example.roy.domain.chat.ChatRealtimeEvent
import com.example.roy.domain.chat.ChatSendReply
import com.example.roy.domain.chat.ChatWriteRepository
import com.example.roy.domain.points.PointDetailGateway
import com.example.roy.domain.points.PointTopicInput
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class TopicChatSentMessageCacheTest {
    @Test
    fun successfulSendSurvivesDetailConnectionFailureOnResumeWithoutOnlineRepair() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val auth = SessionTestRepository()
        val sessions = SessionCoordinator(auth, SessionTestStore().apply { saved = auth.first })
        sessions.restore()
        val scope = (sessions.state.value as SessionStatus.Active).scopeId
        val repository = CanonicalRoom(auth.user.id)
        var storedChats: String? = null
        // Use the real serialized room store, not a fake saveRoom implementation.
        val cache = OfflineCache(
            OfflineRecord({ null }, { error("Unexpected pins write") }, {}),
            OfflineRecord({ storedChats }, { storedChats = it }, { storedChats = null }),
            object : Clock { override fun now() = fetchedAt },
        )
        val model = TopicChatViewModel(
            scope, "point", "topic", "chat", sessions, repository, UnusedPointDetails,
            ChatReadCursor { AuthResult.Success(it) }, repository,
            { MutableSharedFlow<ChatRealtimeEvent>() }, MutableStateFlow(true), {}, offlineCache = cache,
        )
        try {
            model.handleEvent(TopicChatViewEvent.OnResume)
            runCurrent()
            assertTrue(model.viewState.value.canInteract)
            assertEquals(40L, assertNotNull(cache.readRoom(auth.user.id, "chat")).detail.lastMessageSeq)
            assertEquals(1, repository.detailCalls)
            assertEquals(1, repository.historyCalls)

            model.handleEvent(TopicChatViewEvent.OnComposerEdited("own cache witness"))
            model.handleEvent(TopicChatViewEvent.OnSend)
            runCurrent()
            assertEquals(1, repository.sendCalls)
            assertEquals("own cache witness", model.viewState.value.messages.first().text)
            assertEquals(41L, model.viewState.value.messages.first().messageSeq)
            assertEquals("", model.viewState.value.composer.text)
            // A contiguous successful send must not require a repairing online read.
            assertEquals(1, repository.detailCalls)
            assertEquals(1, repository.historyCalls)

            repository.failDetailConnection = true
            model.handleEvent(TopicChatViewEvent.OnPause)
            model.handleEvent(TopicChatViewEvent.OnResume)
            runCurrent()
            assertEquals(2, repository.detailCalls)
            assertEquals(1, repository.historyCalls)
            assertTrue(model.viewState.value.isOnline) // Network failure is not physical offline.
            assertEquals(fetchedAt, model.viewState.value.cachedFetchedAt)
            assertFalse(model.viewState.value.canInteract)
            assertEquals(1, repository.sendCalls)

            // Meaningful RED on the current source: stale cached snapshot ends at40.
            assertEquals(41L, model.viewState.value.messages.first().messageSeq,
                "A server-confirmed send must survive the first read-only cache fallback")
            assertEquals(1, model.viewState.value.messages.count { it.messageSeq == 41L })
            assertEquals("own cache witness", model.viewState.value.messages.first().text)
            assertEquals(41L, assertNotNull(cache.readRoom(auth.user.id, "chat")).detail.lastMessageSeq)
        } finally {
            model.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    private class CanonicalRoom(private val owner: String) : ChatHistoryRepository, ChatWriteRepository {
        var failDetailConnection = false
        var detailCalls = 0
        var historyCalls = 0
        var sendCalls = 0
        private var lastSequence = 40L

        override suspend fun detail(chatId: String, token: String): AuthResult<ChatReadReply<ChatDetail>> {
            detailCalls++
            if (failDetailConnection) return AuthResult.Failure(AuthError(AuthErrorCode.Network))
            return AuthResult.Success(ChatReadReply.Data(
                ChatDetail(chatId, "point", "topic", "Бег", "Адрес", owner, 0, lastSequence),
            ))
        }

        override suspend fun history(chatId: String, token: String, beforeSeq: Long?, afterSeq: Long?):
            AuthResult<ChatReadReply<ChatHistoryPage>> {
            historyCalls++
            check(!failDetailConnection && beforeSeq == null && afterSeq == null) {
                "Unexpected repairing history request"
            }
            return AuthResult.Success(ChatReadReply.Data(
                ChatHistoryPage((1L..40L).map { message(it, "seed-$it") }, null, null),
            ))
        }

        override suspend fun send(chatId: String, text: String, key: String, token: String): AuthResult<ChatSendReply> {
            sendCalls++
            check(sendCalls == 1 && chatId == "chat" && text == "own cache witness" && key.isNotBlank())
            lastSequence = 41L
            return AuthResult.Success(ChatSendReply.Sent(message(lastSequence, text)))
        }

        override suspend fun search(chatId: String, token: String, query: String, cursor: String?) =
            error("Unexpected search")
        override suspend fun report(chatId: String, targetUserId: String, reason: String, key: String, token: String) =
            error("Unexpected report")
    }

    private object UnusedPointDetails : PointDetailGateway {
        override suspend fun point(pointId: String) = error("Unexpected point")
        override suspend fun memberships(pointId: String, scopeId: Long, chatIds: Set<String>) = error("Unexpected memberships")
        override suspend fun presets() = error("Unexpected presets")
        override suspend fun add(pointId: String, scopeId: Long, topic: PointTopicInput, key: String) = error("Unexpected add")
        override suspend fun join(chatId: String, scopeId: Long) = error("Unexpected join")
        override suspend fun leave(chatId: String, scopeId: Long) = error("Unexpected leave")
    }

    private companion object {
        val fetchedAt = Instant.parse("2026-12-04T10:00:00Z")
        fun message(sequence: Long, text: String) = ChatMessage(
            "message-$sequence", "chat", sequence, "text", null, text, null, fetchedAt,
        )
    }
}
