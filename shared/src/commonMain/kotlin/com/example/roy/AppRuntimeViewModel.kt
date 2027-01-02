package com.example.roy

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.roy.data.chat.ChatRealtimeClient
import com.example.roy.data.chat.ChatSocketTransport
import com.example.roy.domain.auth.SessionCoordinator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/** App-owned dependencies must live as long as retained navigation ViewModels. */
internal class AppRuntimeViewModel(
    origin: String,
    session: SessionCoordinator,
    connectivity: Flow<Boolean>,
    socketTransport: ChatSocketTransport,
) : ViewModel() {
    private val network = MutableStateFlow<Boolean?>(null)
    val networkConnectivity = network.asStateFlow()
    private val screenRefresh = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val screenRefreshes = screenRefresh.asSharedFlow()
    private val ready = MutableStateFlow(false)
    val readyConnectivity = ready.asStateFlow()
    val chatRealtime = ChatRealtimeClient(origin, socketTransport, session, viewModelScope)
    private var chatListRefresh: (() -> Unit)? = null

    init {
        viewModelScope.launch {
            connectivity.collectLatest { online ->
                network.value = online
                session.setOnline(online)
                ready.value = online
            }
        }
    }

    fun requestScreenRefresh() {
        screenRefresh.tryEmit(Unit)
    }

    fun bindChatListRefresh(callback: () -> Unit): () -> Unit {
        chatListRefresh = callback
        return {
            if (chatListRefresh === callback) chatListRefresh = null
        }
    }

    fun requestChatListRefresh() {
        chatListRefresh?.invoke()
    }

    override fun onCleared() {
        chatListRefresh = null
    }
}
