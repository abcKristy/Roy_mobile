package com.example.roy

import androidx.lifecycle.ViewModelStore
import com.example.roy.data.chat.ChatSocket
import com.example.roy.data.chat.ChatSocketTransport
import com.example.roy.domain.auth.AuthCredentials
import com.example.roy.domain.auth.AuthResult
import com.example.roy.domain.auth.SessionCoordinator
import com.example.roy.domain.auth.SessionStatus
import com.example.roy.domain.auth.SessionTestRepository
import com.example.roy.domain.auth.SessionTestStore
import com.example.roy.domain.chat.ChatRealtimeEvent
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class AppRuntimeViewModelTest {
    @Test
    fun retainedConsumersReceiveNetworkAndRealtimeAfterUiCollectorIsReplaced() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = ViewModelStore()
        try {
            val session = SessionCoordinator(SessionTestRepository(), SessionTestStore())
            session.restore()
            session.authenticate(AuthCredentials.Login("fixture", "fixture"))
            val scopeId = (session.state.value as SessionStatus.Active).scopeId
            val connectivity = MutableStateFlow(true)
            val socket = RuntimeSocket()
            val runtime = AppRuntimeViewModel("http://127.0.0.1:18080", session, connectivity, transport(socket))
                .also { store.put("runtime", it) }
            // These references belong to a retained navigation ViewModel, not its UI collector.
            val retainedConnectivity = runtime.readyConnectivity
            val retainedRealtime = runtime.chatRealtime
            val events = mutableListOf<ChatRealtimeEvent>()
            backgroundScope.launch { retainedRealtime.events(scopeId, ROOM).collect { events += it } }
            val oldUi = backgroundScope.launch { retainedConnectivity.collect {} }
            runCurrent()
            assertTrue(retainedConnectivity.value)

            oldUi.cancel()
            val recreatedUiRuntime = store["runtime"] as AppRuntimeViewModel
            assertSame(runtime, recreatedUiRuntime)
            val newUi = backgroundScope.launch { recreatedUiRuntime.readyConnectivity.collect {} }
            connectivity.value = false
            runCurrent()
            assertFalse(retainedConnectivity.value)
            connectivity.value = true
            runCurrent()
            assertTrue(retainedConnectivity.value)
            socket.meetingChanged()
            runCurrent()
            assertTrue(events.any { it is ChatRealtimeEvent.MeetingChanged && it.chatId == ROOM })
            assertFalse(socket.closed)

            newUi.cancel()
            store.clear()
            runCurrent()
            assertTrue(socket.closed)
        } finally {
            store.clear()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun onlineIsPublishedOnlyAfterOfflineSessionVerificationCompletes() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = ViewModelStore()
        try {
            val repository = SessionTestRepository()
            val session = SessionCoordinator(repository, SessionTestStore().apply { saved = repository.first }, allowOfflineRestore = true)
            val connectivity = MutableStateFlow(false)
            val runtime = AppRuntimeViewModel("http://127.0.0.1:18080", session, connectivity, transport(RuntimeSocket()))
                .also { store.put("runtime", it) }
            runCurrent()
            session.restore()
            assertTrue(session.state.value is SessionStatus.Active)
            val verification = CompletableDeferred<Unit>()
            repository.profile = { verification.await(); AuthResult.Success(repository.user) }

            connectivity.value = true
            runCurrent()
            assertEquals(1, repository.profileReads)
            assertFalse(runtime.readyConnectivity.value)
            verification.complete(Unit)
            runCurrent()
            assertTrue(runtime.readyConnectivity.value)
        } finally {
            store.clear()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun retainedResyncCallbackUsesCurrentBindingAndOldDisposalCannotClearIt() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = ViewModelStore()
        try {
            val runtime = AppRuntimeViewModel(
                "http://127.0.0.1:18080", SessionCoordinator(SessionTestRepository(), SessionTestStore()),
                MutableStateFlow(false), transport(RuntimeSocket()),
            ).also { store.put("runtime", it) }
            val retainedCallback = runtime::requestChatListRefresh
            var oldCalls = 0
            var newCalls = 0
            val oldUnbind = runtime.bindChatListRefresh { oldCalls++ }
            retainedCallback()
            val newUnbind = runtime.bindChatListRefresh { newCalls++ }
            oldUnbind()
            retainedCallback()
            assertEquals(1, oldCalls)
            assertEquals(1, newCalls)
            newUnbind()
            retainedCallback()
            assertEquals(1, newCalls)
        } finally {
            store.clear()
            Dispatchers.resetMain()
        }
    }
}

private fun transport(socket: ChatSocket) = object : ChatSocketTransport {
    override fun open(url: String, accessToken: String) = socket
}

private class RuntimeSocket : ChatSocket {
    var closed = false
    override val incoming = Channel<String>(Channel.UNLIMITED).apply {
        trySend("""{"v":1,"type":"hello","heartbeatSeconds":30}""")
    }

    override fun send(text: String): Boolean {
        val command = Json.parseToJsonElement(text).jsonObject
        val reply = buildJsonObject {
            put("v", 1)
            put("type", "subscribed")
            put("requestId", command.getValue("requestId"))
            put("acceptedChatIds", command.getValue("chatIds"))
            put("rejectedChatIds", Json.parseToJsonElement("[]"))
        }
        return incoming.trySend(reply.toString()).isSuccess
    }

    fun meetingChanged() {
        check(incoming.trySend("""{"v":1,"type":"booking.changed","scope":{"kind":"chat","id":"$ROOM"},"payload":{"proposalId":"00000000-0000-4000-8000-000000000013"}}""").isSuccess)
    }

    override fun close() {
        closed = true
        incoming.cancel()
    }
}

private const val ROOM = "00000000-0000-4000-8000-000000000011"
