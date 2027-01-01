package com.example.roy.presentation.chat

import androidx.lifecycle.viewModelScope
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
import com.example.roy.domain.chat.ChatSearchPage
import com.example.roy.domain.chat.ChatWriteRepository
import com.example.roy.domain.points.PointDetailGateway
import com.example.roy.domain.points.PointTopicInput
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withContext
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class TopicChatSearchTest {
    @Test
    fun queryWaitsForDebounceAndOnlyLatestEditIsSent() = withChat { fixture, model ->
        model.handleEvent(TopicChatViewEvent.OnOpenSearch)
        model.handleEvent(TopicChatViewEvent.OnSearchQueryChanged("park"))
        runCurrent()
        advanceTimeBy(349)
        assertTrue(fixture.searchRequests.isEmpty())
        model.handleEvent(TopicChatViewEvent.OnSearchQueryChanged("  parks  "))
        runCurrent()
        advanceTimeBy(349)
        runCurrent()
        assertTrue(fixture.searchRequests.isEmpty())
        advanceTimeBy(1)
        runCurrent()
        assertEquals(listOf<Pair<String, String?>>("parks" to null), fixture.searchRequests)
        assertTrue(model.viewState.value.search!!.hasSearched)
        assertFalse(model.viewState.value.search!!.isLoading)
    }

    @Test
    fun submittedQueriesRespectMinimumAndMaximumCodePointLengths() = withChat { fixture, model ->
        model.handleEvent(TopicChatViewEvent.OnOpenSearch)
        for (invalid in listOf("ab", "x".repeat(257))) {
            model.handleEvent(TopicChatViewEvent.OnSearchQueryChanged(invalid))
            model.handleEvent(TopicChatViewEvent.OnSearchSubmitted)
            advanceTimeBy(351)
            runCurrent()
            assertEquals(TopicChatIssue.SearchQuery, model.viewState.value.search!!.issue)
            assertTrue(fixture.searchRequests.isEmpty())
        }
        for (valid in listOf("abc", "x".repeat(256))) {
            model.handleEvent(TopicChatViewEvent.OnSearchQueryChanged(valid))
            model.handleEvent(TopicChatViewEvent.OnSearchSubmitted)
            runCurrent()
            assertEquals(valid, fixture.searchRequests.last().first)
            assertNull(model.viewState.value.search!!.issue)
        }
        assertEquals(2, fixture.searchRequests.size)
    }

    @Test
    fun backClosesSearchBeforeNavigationAndReopenPreservesDraftAndHistory() = withChat { _, model ->
        val actions = mutableListOf<TopicChatViewAction>()
        backgroundScope.launch { model.viewAction.collect { actions += it } }
        val originalHistory = model.viewState.value.messages
        model.handleEvent(TopicChatViewEvent.OnComposerEdited("Unsent draft"))
        runCurrent()
        model.handleEvent(TopicChatViewEvent.OnOpenSearch)
        model.handleEvent(TopicChatViewEvent.OnSearchQueryChanged("park"))
        advanceTimeBy(351)
        runCurrent()
        model.handleEvent(TopicChatViewEvent.OnBack)
        runCurrent()
        assertNull(model.viewState.value.search)
        assertTrue(actions.isEmpty())
        assertEquals("Unsent draft", model.viewState.value.composer.text)
        assertEquals(originalHistory, model.viewState.value.messages)

        model.handleEvent(TopicChatViewEvent.OnOpenSearch)
        assertEquals(TopicChatSearch(), model.viewState.value.search)
        model.handleEvent(TopicChatViewEvent.OnBack)
        model.handleEvent(TopicChatViewEvent.OnBack)
        runCurrent()
        assertEquals(listOf<TopicChatViewAction>(TopicChatViewAction.CloseScreen), actions)
    }

    @Test
    fun searchCancelsQueuedReadAndRejectsReadAndOlderHistoryEvents() = withChat { fixture, model ->
        val originalHistory = model.viewState.value.messages
        fixture.searchReply = { _, _ -> page(listOf(message(99)), null) }
        model.handleEvent(TopicChatViewEvent.OnVisibleMessage(10))
        runCurrent()
        model.handleEvent(TopicChatViewEvent.OnOpenSearch)
        model.handleEvent(TopicChatViewEvent.OnSearchQueryChanged("park"))
        model.handleEvent(TopicChatViewEvent.OnSearchSubmitted)
        runCurrent()
        model.handleEvent(TopicChatViewEvent.OnVisibleMessage(10))
        model.handleEvent(TopicChatViewEvent.OnVisibleMessage(99))
        model.handleEvent(TopicChatViewEvent.OnLoadOlder)
        advanceTimeBy(351)
        runCurrent()
        assertTrue(fixture.reads.isEmpty())
        assertTrue(fixture.olderRequests.isEmpty())
        assertEquals(originalHistory, model.viewState.value.messages)
        assertEquals(listOf(message(99)), model.viewState.value.search!!.results)

        model.handleEvent(TopicChatViewEvent.OnCloseSearch)
        model.handleEvent(TopicChatViewEvent.OnVisibleMessage(10))
        model.handleEvent(TopicChatViewEvent.OnLoadOlder)
        advanceTimeBy(251)
        runCurrent()
        assertEquals(listOf(10L), fixture.reads)
        assertEquals(listOf(10L), fixture.olderRequests)
    }

    @Test
    fun clearingQueryDiscardsLateSuccessFromCanceledRequest() = withChat { fixture, model ->
        assertClearDiscardsLateReply(fixture, model, page(listOf(message(99)), "stale-cursor"))
    }

    @Test
    fun clearingQueryDiscardsLateErrorFromCanceledRequest() = withChat { fixture, model ->
        assertClearDiscardsLateReply(fixture, model, AuthResult.Failure(AuthError(AuthErrorCode.Network)))
    }

    @Test
    fun failedMoreRetainsResultsAndRetryUsesSameCursorWithoutDuplicateRequests() = withChat { fixture, model ->
        val moreGate = CompletableDeferred<Unit>()
        var moreAttempts = 0
        fixture.searchReply = { _, cursor ->
            if (cursor == null) page(listOf(message(99)), "next-page")
            else {
                moreAttempts++
                if (moreAttempts == 1) {
                    moreGate.await()
                    AuthResult.Failure(AuthError(AuthErrorCode.Network))
                } else page(listOf(message(99), message(98)), null)
            }
        }
        model.handleEvent(TopicChatViewEvent.OnOpenSearch)
        model.handleEvent(TopicChatViewEvent.OnSearchQueryChanged("park"))
        model.handleEvent(TopicChatViewEvent.OnSearchSubmitted)
        runCurrent()
        model.handleEvent(TopicChatViewEvent.OnSearchMore)
        runCurrent()
        model.handleEvent(TopicChatViewEvent.OnSearchMore)
        runCurrent()
        assertEquals(1, moreAttempts)
        assertTrue(model.viewState.value.search!!.isLoading)
        assertEquals(listOf(message(99)), model.viewState.value.search!!.results)
        moreGate.complete(Unit)
        runCurrent()
        assertEquals(TopicChatIssue.Network, model.viewState.value.search!!.issue)
        assertEquals("next-page", model.viewState.value.search!!.nextCursor)
        assertEquals(listOf(message(99)), model.viewState.value.search!!.results)
        model.handleEvent(TopicChatViewEvent.OnSearchMore)
        runCurrent()
        assertEquals(listOf("park" to null, "park" to "next-page", "park" to "next-page"), fixture.searchRequests)
        assertEquals(listOf(message(99), message(98)), model.viewState.value.search!!.results)
        assertNull(model.viewState.value.search!!.nextCursor)
        assertNull(model.viewState.value.search!!.issue)
        assertFalse(model.viewState.value.search!!.isLoading)
    }

    private suspend fun TestScope.assertClearDiscardsLateReply(
        fixture: Fixture,
        model: TopicChatViewModel,
        lateReply: AuthResult<ChatReadReply<ChatSearchPage>>,
    ) {
        val gate = CompletableDeferred<Unit>()
        val entered = CompletableDeferred<Unit>()
        fixture.searchReply = { _, _ ->
            // Deliberately return after cancellation to exercise the response guard.
            withContext(NonCancellable) {
                entered.complete(Unit)
                gate.await()
                lateReply
            }
        }
        try {
            model.handleEvent(TopicChatViewEvent.OnOpenSearch)
            model.handleEvent(TopicChatViewEvent.OnSearchQueryChanged("park"))
            model.handleEvent(TopicChatViewEvent.OnSearchSubmitted)
            runCurrent()
            assertTrue(entered.isCompleted)
            model.handleEvent(TopicChatViewEvent.OnSearchQueryChanged(""))
            assertEquals(TopicChatSearch(), model.viewState.value.search)
            gate.complete(Unit)
            runCurrent()
            assertEquals(TopicChatSearch(), model.viewState.value.search)
            assertEquals(listOf(message(10)), model.viewState.value.messages)
        } finally {
            gate.complete(Unit)
        }
    }

    private fun withChat(block: suspend TestScope.(Fixture, TopicChatViewModel) -> Unit) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val fixture = Fixture()
        val model = fixture.model()
        try {
            model.handleEvent(TopicChatViewEvent.OnResume)
            runCurrent()
            assertTrue(model.viewState.value.canInteract)
            block(fixture, model)
        } finally {
            model.viewModelScope.cancel()
            runCurrent()
            Dispatchers.resetMain()
        }
    }

    private class Fixture {
        val searchRequests = mutableListOf<Pair<String, String?>>()
        val olderRequests = mutableListOf<Long>()
        val reads = mutableListOf<Long>()
        var searchReply: suspend (String, String?) -> AuthResult<ChatReadReply<ChatSearchPage>> = { _, _ ->
            page(emptyList(), null)
        }
        private val history = object : ChatHistoryRepository {
            override suspend fun detail(chatId: String, token: String): AuthResult<ChatReadReply<ChatDetail>> =
                AuthResult.Success(ChatReadReply.Data(ChatDetail("chat", "point", "topic", "Running", "Park", "fixture-user", 0, 10)))

            override suspend fun history(chatId: String, token: String, beforeSeq: Long?, afterSeq: Long?): AuthResult<ChatReadReply<ChatHistoryPage>> {
                check(afterSeq == null) { "Unexpected catch-up" }
                if (beforeSeq != null) olderRequests += beforeSeq
                val page = if (beforeSeq == null) ChatHistoryPage(listOf(message(10)), 10, null)
                    else ChatHistoryPage(listOf(message(9)), null, null)
                return AuthResult.Success(ChatReadReply.Data(page))
            }

            override suspend fun search(chatId: String, token: String, query: String, cursor: String?): AuthResult<ChatReadReply<ChatSearchPage>> {
                searchRequests += query to cursor
                return searchReply(query, cursor)
            }
        }

        suspend fun model(): TopicChatViewModel {
            val auth = SessionTestRepository()
            val session = SessionCoordinator(auth, SessionTestStore().apply { saved = auth.first })
            session.restore()
            val scope = (session.state.value as SessionStatus.Active).scopeId
            return TopicChatViewModel(
                scope, "point", "topic", "chat", session, history, UnusedPointDetails,
                ChatReadCursor { sequence -> reads += sequence; AuthResult.Success(sequence) },
                UnusedWriter, { MutableSharedFlow<ChatRealtimeEvent>() }, MutableStateFlow(true), {},
            )
        }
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
        private fun page(messages: List<ChatMessage>, cursor: String?): AuthResult<ChatReadReply<ChatSearchPage>> =
            AuthResult.Success(ChatReadReply.Data(ChatSearchPage(messages, cursor)))

        private fun message(sequence: Long) = ChatMessage(
            "message-$sequence", "chat", sequence, "text", null, "Message $sequence", null,
            Instant.parse("2026-12-13T10:00:00Z"),
        )
    }
}
