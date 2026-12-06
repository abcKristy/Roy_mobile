package com.example.roy.presentation.points.create

import androidx.lifecycle.viewModelScope
import com.example.roy.domain.auth.AuthError
import com.example.roy.domain.auth.AuthErrorCode
import com.example.roy.domain.auth.AuthResult
import com.example.roy.domain.auth.SessionCoordinator
import com.example.roy.domain.auth.SessionStatus
import com.example.roy.domain.auth.SessionTestRepository
import com.example.roy.domain.auth.SessionTestStore
import com.example.roy.domain.map.Position
import com.example.roy.domain.points.CreatePointAttempt
import com.example.roy.domain.points.CreatePointRepository
import com.example.roy.domain.points.CreatePointUseCase
import com.example.roy.domain.points.TopicPreset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class CreatePointTopicSearchTest {
    @Test
    fun searchAcceptsFullUnicodeBoundaryAndRejectsOversizedPasteWithoutTruncation() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val auth = SessionTestRepository()
        val sessions = SessionCoordinator(auth, SessionTestStore().apply { saved = auth.first })
        sessions.restore()
        val scope = (sessions.state.value as SessionStatus.Active).scopeId
        val model = CreatePointViewModel(Position(55.0, 37.0), CreatePointUseCase(Catalog(), sessions, scope))
        try {
            runCurrent()
            val boundary = "a".repeat(99) + "\uD83D\uDE00"
            model.handleEvent(CreatePointViewEvent.OnSearchTopics(boundary))
            assertEquals(boundary, model.viewState.value.topicQuery)
            model.handleEvent(CreatePointViewEvent.OnSearchTopics(boundary + "b"))
            assertEquals(boundary, model.viewState.value.topicQuery)
            val replacement = "\uD83D\uDE00".repeat(100)
            model.handleEvent(CreatePointViewEvent.OnSearchTopics(replacement))
            assertEquals(replacement, model.viewState.value.topicQuery)
            model.handleEvent(CreatePointViewEvent.OnSearchTopics(""))
            assertEquals("", model.viewState.value.topicQuery)
        } finally {
            model.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    private class Catalog : CreatePointRepository {
        override suspend fun getPresets() = AuthResult.Success(listOf(TopicPreset("other", "Other")))
        override suspend fun getContext(position: Position, accessToken: String) =
            AuthResult.Failure(AuthError(AuthErrorCode.Network))
        override suspend fun getAddress(position: Position, accessToken: String) =
            AuthResult.Failure(AuthError(AuthErrorCode.Network))
        override suspend fun create(attempt: CreatePointAttempt, accessToken: String) = error("Unexpected create")
    }
}
