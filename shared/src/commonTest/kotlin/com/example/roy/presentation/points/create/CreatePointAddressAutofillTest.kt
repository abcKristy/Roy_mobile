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
import com.example.roy.domain.points.PointAddressSource
import com.example.roy.domain.points.TopicPreset
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class CreatePointAddressAutofillTest {
    @Test
    fun foundFillsUntouchedDraftWithoutAcceptanceOrPublication() = withModel { model, repository ->
        repository.address.complete(AuthResult.Success("Provider address"))
        runCurrent()
        assertEquals("Provider address", model.viewState.value.draft.address)
        assertEquals(PointAddressSource.Provider, model.viewState.value.draft.addressSource)
        assertEquals(AddressSuggestionStatus.Found, model.viewState.value.suggestionStatus)
        assertEquals(1, repository.addressRequests)
    }

    @Test
    fun lateFoundPreservesConfirmedManualAddress() = withModel { model, repository ->
        model.handleEvent(CreatePointViewEvent.OnEditAddress)
        model.handleEvent(CreatePointViewEvent.OnEditDialogText("My address"))
        model.handleEvent(CreatePointViewEvent.OnConfirmDialog)
        repository.address.complete(AuthResult.Success("Provider address"))
        runCurrent()
        assertEquals("My address", model.viewState.value.draft.address)
        assertEquals(PointAddressSource.Manual, model.viewState.value.draft.addressSource)
    }

    @Test
    fun lateFoundPreservesOpenClearedEditorAndDraft() = withModel { model, repository ->
        model.handleEvent(CreatePointViewEvent.OnEditAddress)
        model.handleEvent(CreatePointViewEvent.OnEditDialogText("Typed address"))
        model.handleEvent(CreatePointViewEvent.OnEditDialogText(""))
        repository.address.complete(AuthResult.Success("Provider address"))
        runCurrent()
        assertEquals(CreatePointDialog.Address(""), model.viewState.value.dialog)
        assertEquals("", model.viewState.value.draft.address)
        assertNull(model.viewState.value.draft.addressSource)
    }

    @Test
    fun cancelledEditorStillPreventsLateAutofill() = withModel { model, repository ->
        model.handleEvent(CreatePointViewEvent.OnEditAddress)
        model.handleEvent(CreatePointViewEvent.OnEditDialogText(""))
        model.handleEvent(CreatePointViewEvent.OnCancelDialog)
        repository.address.complete(AuthResult.Success("Provider address"))
        runCurrent()
        assertEquals("", model.viewState.value.draft.address)
        assertNull(model.viewState.value.dialog)
    }

    @Test
    fun noneLeavesManualPublicationAvailable() = withModel { model, repository ->
        repository.address.complete(AuthResult.Success(null))
        runCurrent()
        assertEquals(AddressSuggestionStatus.None, model.viewState.value.suggestionStatus)
        enterManualDraft(model)
        assertTrue(model.viewState.value.canPublish)
    }

    @Test
    fun unavailableLeavesManualPublicationAvailable() = withModel { model, repository ->
        repository.address.complete(AuthResult.Failure(AuthError(AuthErrorCode.ServiceUnavailable)))
        runCurrent()
        assertEquals(AddressSuggestionStatus.Failed, model.viewState.value.suggestionStatus)
        enterManualDraft(model)
        assertTrue(model.viewState.value.canPublish)
    }

    @Test
    fun networkFailureLeavesManualPublicationAvailable() = withModel { model, repository ->
        repository.address.complete(AuthResult.Failure(AuthError(AuthErrorCode.Network)))
        runCurrent()
        enterManualDraft(model)
        assertTrue(model.viewState.value.canPublish)
    }

    private fun enterManualDraft(model: CreatePointViewModel) {
        model.handleEvent(CreatePointViewEvent.OnSelectPreset("books"))
        model.handleEvent(CreatePointViewEvent.OnEditAddress)
        model.handleEvent(CreatePointViewEvent.OnEditDialogText("Manual address"))
        model.handleEvent(CreatePointViewEvent.OnConfirmDialog)
        assertEquals(PointAddressSource.Manual, model.viewState.value.draft.addressSource)
    }

    private fun withModel(block: suspend TestScope.(CreatePointViewModel, Catalog) -> Unit) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val auth = SessionTestRepository()
        val sessions = SessionCoordinator(auth, SessionTestStore().apply { saved = auth.first })
        sessions.restore()
        val scope = (sessions.state.value as SessionStatus.Active).scopeId
        val repository = Catalog()
        val model = CreatePointViewModel(Position(55.0, 37.0), CreatePointUseCase(repository, sessions, scope))
        try {
            runCurrent()
            block(model, repository)
        } finally {
            model.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    private class Catalog : CreatePointRepository {
        val address = CompletableDeferred<AuthResult<String?>>()
        var addressRequests = 0
        override suspend fun getPresets() = AuthResult.Success(listOf(TopicPreset("books", "Books")))
        override suspend fun getContext(position: Position, accessToken: String) =
            AuthResult.Failure(AuthError(AuthErrorCode.Network))
        override suspend fun getAddress(position: Position, accessToken: String): AuthResult<String?> {
            addressRequests++
            return address.await()
        }
        override suspend fun create(attempt: CreatePointAttempt, accessToken: String) = error("Unexpected publication")
    }
}
