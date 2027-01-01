package com.example.roy.presentation.notifications

import androidx.lifecycle.viewModelScope
import com.example.roy.domain.auth.AuthCredentials
import com.example.roy.domain.auth.AuthError
import com.example.roy.domain.auth.AuthErrorCode
import com.example.roy.domain.auth.AuthRepository
import com.example.roy.domain.auth.AuthResult
import com.example.roy.domain.auth.AuthSession
import com.example.roy.domain.auth.AuthUser
import com.example.roy.domain.auth.SessionCoordinator
import com.example.roy.domain.auth.SessionStatus
import com.example.roy.domain.auth.SessionTestRepository
import com.example.roy.domain.auth.SessionTestStore
import com.example.roy.domain.map.Position
import com.example.roy.domain.notifications.NotificationChannel
import com.example.roy.domain.notifications.NotificationEntry
import com.example.roy.domain.notifications.NotificationPage
import com.example.roy.domain.notifications.NotificationRepository
import com.example.roy.domain.notifications.NotificationSettings
import com.example.roy.domain.notifications.NotificationSettingsWrite
import com.example.roy.domain.notifications.NotificationTarget
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.test.assertNull
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class NotificationViewModelTest {
    @Test
    fun changingCategoryPreservesLoadedPageAndFiltersPresentation() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val fixture = Fixture()
        val model = fixture.model()
        try {
            runCurrent()
            model.handleEvent(NotificationEvent.OnRefresh(NotificationMode.Center))
            runCurrent()
            model.handleEvent(NotificationEvent.OnFilter(NotificationFilter.Personal))
            assertEquals(NotificationFilter.Personal, model.viewState.value.filter)
            assertEquals(emptyList(), model.viewState.value.visibleItems)
            assertEquals(listOf(fixture.entry), model.viewState.value.items)
            model.handleEvent(NotificationEvent.OnFilter(NotificationFilter.Reminders))
            assertEquals(listOf(fixture.entry), model.viewState.value.visibleItems)
            model.handleEvent(NotificationEvent.OnFilter(NotificationFilter.All))
            assertEquals(listOf(fixture.entry), model.viewState.value.visibleItems)
        } finally {
            model.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun categoriesKeepAllSupportedAndUnknownKindsVisible() {
        val entry = Fixture().entry
        val state = NotificationViewState(items = listOf(
            entry.copy(id = "nearby", kind = "nearby_meeting"),
            entry.copy(id = "reminder", kind = "reminder_1h"),
            entry.copy(id = "message", kind = "chat_message"),
            entry.copy(id = "vote", kind = "proposal_vote"),
            entry.copy(id = "new", kind = "future_kind"),
        ))
        assertEquals(listOf("nearby", "reminder"), state.copy(filter = NotificationFilter.Reminders).visibleItems.map { it.id })
        assertEquals(listOf("message"), state.copy(filter = NotificationFilter.Personal).visibleItems.map { it.id })
        assertEquals(listOf("vote", "new"), state.copy(filter = NotificationFilter.Additional).visibleItems.map { it.id })
        assertEquals(5, state.visibleItems.size)
    }

    @Test
    fun confirmationReturnsServerTargetAndUpdatesTheLoadedNotification() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val fixture = Fixture()
        val model = fixture.model()
        try {
            runCurrent()
            model.handleEvent(NotificationEvent.OnRefresh(NotificationMode.Center))
            runCurrent()
            val confirmed = fixture.entry.copy(readAt = fixture.entry.createdAt, target = NotificationTarget.fromPush(
                "1", "nearby_meeting", fixture.entry.id, "00000000-0000-0000-0000-000000000004", null, null,
            ))
            fixture.confirm = { AuthResult.Success(confirmed) }

            val result = assertIs<AuthResult.Success<NotificationEntry>>(model.confirmNotification(fixture.entry.id))

            assertEquals(confirmed, result.value)
            assertEquals(listOf(confirmed), model.viewState.value.items)
            assertEquals(listOf(fixture.entry.id), fixture.confirmedIds)
            assertNotNull(result.value.target)
        } finally {
            model.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun rejectedConfirmationPreservesUnreadNotificationAndReturnsNoTarget() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val fixture = Fixture()
        val model = fixture.model()
        try {
            runCurrent()
            model.handleEvent(NotificationEvent.OnRefresh(NotificationMode.Center))
            runCurrent()
            val rejected = AuthResult.Failure(AuthError(AuthErrorCode.ServiceUnavailable))
            fixture.confirm = { rejected }

            assertEquals(rejected, model.confirmNotification(fixture.entry.id))
            assertEquals(listOf(fixture.entry), model.viewState.value.items)
            assertEquals(listOf(fixture.entry.id), fixture.confirmedIds)
        } finally {
            model.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun delayedConfirmationFromPreviousAccountCannotReturnItsTargetOrRestoreItsItems() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val fixture = Fixture()
        val model = fixture.model()
        var nextModel: NotificationViewModel? = null
        try {
            runCurrent()
            model.handleEvent(NotificationEvent.OnRefresh(NotificationMode.Center))
            runCurrent()
            assertEquals(listOf(fixture.entry), model.viewState.value.items)
            val reply = CompletableDeferred<AuthResult<NotificationEntry>>()
            fixture.confirm = { reply.await() }
            val pending = async { model.confirmNotification(fixture.entry.id) }
            runCurrent()
            assertEquals(listOf(fixture.entry.id), fixture.confirmedIds)

            assertIs<AuthResult.Success<Unit>>(fixture.coordinator.logout())
            runCurrent()
            assertEquals(emptyList(), model.viewState.value.items)
            val original = fixture.loginSession
            fixture.loginSession = AuthSession(
                "other-access", original.expiresAt, "other-refresh", original.refreshExpiresAt,
                AuthUser("other-user", "Other", null, "+456", 22, null, original.user.createdAt),
            )
            assertIs<AuthResult.Success<Unit>>(fixture.coordinator.authenticate(AuthCredentials.Login("+456", "fixture")))
            nextModel = fixture.model()
            runCurrent()
            reply.complete(AuthResult.Success(fixture.entry.copy(readAt = fixture.entry.createdAt)))

            val result = assertIs<AuthResult.Failure>(pending.await())
            assertEquals(AuthErrorCode.SessionExpired, result.error.code)
            assertEquals(emptyList(), model.viewState.value.items)
            assertEquals(emptyList(), nextModel.viewState.value.items)
            assertEquals("other-user", fixture.coordinator.cachedUser(
                assertIs<SessionStatus.Active>(fixture.coordinator.state.value).scopeId,
            )?.id)
        } finally {
            nextModel?.viewModelScope?.cancel()
            model.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun settingsConflictReloadsWithoutRepeatingTheWrite() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val fixture = Fixture()
        val model = fixture.model()
        try {
            runCurrent()
            model.handleEvent(NotificationEvent.OnChange(NotificationChannel.PersonalPush, false))
            model.handleEvent(NotificationEvent.OnSave)
            runCurrent()
            assertEquals(1, fixture.updates.size)
            assertEquals(0L, fixture.updates.single().revision)
            assertEquals(2, fixture.readCount)
            assertEquals(1L, model.viewState.value.settings?.revision)
            assertEquals(NotificationIssue.Conflict, model.viewState.value.settingsIssue)
            assertFalse(model.viewState.value.isSettingsSaved)
            assertEquals(model.viewState.value.settings, model.viewState.value.draftSettings)
        } finally {
            model.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun changesStayLocalUntilOneConfirmedSave() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val fixture = Fixture()
        val model = fixture.model()
        val reply = CompletableDeferred<AuthResult<NotificationSettingsWrite>>()
        fixture.write = { reply.await() }
        try {
            runCurrent()
            val original = assertNotNull(model.viewState.value.settings)
            model.handleEvent(NotificationEvent.OnChange(NotificationChannel.PersonalPush, false))
            model.handleEvent(NotificationEvent.OnChange(NotificationChannel.RemindersPush, true))
            assertEquals(emptyList(), fixture.updates)
            assertEquals(original, model.viewState.value.settings)
            val draft = assertNotNull(model.viewState.value.draftSettings)
            assertTrue(draft.remindersPushEnabled)
            assertFalse(draft.personalPushEnabled)
            model.handleEvent(NotificationEvent.OnSave)
            model.handleEvent(NotificationEvent.OnSave)
            runCurrent()
            assertEquals(listOf(draft), fixture.updates)
            assertNotNull(model.viewState.value.saving)
            assertFalse(model.viewState.value.isSettingsSaved)
            val saved = draft.copy(revision = 1)
            reply.complete(AuthResult.Success(NotificationSettingsWrite.Saved(saved)))
            runCurrent()
            assertEquals(saved, model.viewState.value.settings)
            assertEquals(saved, model.viewState.value.draftSettings)
            assertTrue(model.viewState.value.isSettingsSaved)
            assertNull(model.viewState.value.saving)
            model.handleEvent(NotificationEvent.OnDone)
            assertFalse(model.viewState.value.isSettingsSaved)
        } finally {
            model.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun rejectedSaveKeepsDraftForRetryWithoutSuccess() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val fixture = Fixture()
        val model = fixture.model()
        fixture.write = { AuthResult.Failure(AuthError(AuthErrorCode.Network)) }
        try {
            runCurrent()
            val original = model.viewState.value.settings
            model.handleEvent(NotificationEvent.OnChange(NotificationChannel.PersonalPush, false))
            val draft = model.viewState.value.draftSettings
            model.handleEvent(NotificationEvent.OnSave)
            runCurrent()
            assertEquals(original, model.viewState.value.settings)
            assertEquals(draft, model.viewState.value.draftSettings)
            assertEquals(NotificationIssue.Offline, model.viewState.value.settingsIssue)
            assertFalse(model.viewState.value.isSettingsSaved)
            assertNull(model.viewState.value.saving)
        } finally {
            model.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun refreshAndReconnectKeepUnsavedDraftAndItsRevision() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val fixture = Fixture()
        val model = fixture.model()
        try {
            runCurrent()
            model.handleEvent(NotificationEvent.OnChange(NotificationChannel.PersonalPush, false))
            val draft = model.viewState.value.draftSettings
            model.handleEvent(NotificationEvent.OnRefresh(NotificationMode.Settings))
            runCurrent()
            assertEquals(draft, model.viewState.value.draftSettings)
            assertEquals(1L, model.viewState.value.settings?.revision)
            fixture.isOnline.value = false
            runCurrent()
            model.handleEvent(NotificationEvent.OnSave)
            assertEquals(emptyList(), fixture.updates)
            fixture.isOnline.value = true
            runCurrent()
            assertEquals(draft, model.viewState.value.draftSettings)
            assertEquals(2L, model.viewState.value.settings?.revision)
            assertTrue(model.viewState.value.hasSettingsChanges)
            model.handleEvent(NotificationEvent.OnBack)
            assertEquals(model.viewState.value.settings, model.viewState.value.draftSettings)
            assertFalse(model.viewState.value.hasSettingsChanges)
        } finally {
            model.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun leavingDuringSaveDoesNotReopenSuccessOnCompletion() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val fixture = Fixture()
        val model = fixture.model()
        val reply = CompletableDeferred<AuthResult<NotificationSettingsWrite>>()
        fixture.write = { reply.await() }
        try {
            runCurrent()
            model.handleEvent(NotificationEvent.OnChange(NotificationChannel.PersonalPush, false))
            val draft = assertNotNull(model.viewState.value.draftSettings)
            model.handleEvent(NotificationEvent.OnSave)
            runCurrent()
            model.handleEvent(NotificationEvent.OnBack)
            reply.complete(AuthResult.Success(NotificationSettingsWrite.Saved(draft.copy(revision = 1))))
            runCurrent()
            assertEquals(1L, model.viewState.value.settings?.revision)
            assertFalse(model.viewState.value.isSettingsSaved)
            assertNull(model.viewState.value.saving)
        } finally {
            model.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun viewportSendsLatestOptedInCenterAndDropsOfflineWork() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val fixture = Fixture()
        val model = fixture.model()
        try {
            runCurrent()
            model.onViewportSettled(Position(52.1, 20.1))
            advanceTimeBy(250)
            model.onViewportSettled(Position(52.2, 20.2))
            advanceTimeBy(501)
            assertEquals(listOf(Position(52.2, 20.2)), fixture.locations)
            model.onViewportSettled(Position(52.3, 20.3))
            fixture.isOnline.value = false
            runCurrent()
            model.onViewportSettled(Position(52.4, 20.4))
            fixture.isOnline.value = true
            runCurrent()
            advanceTimeBy(1_000)
            assertEquals(listOf(Position(52.2, 20.2)), fixture.locations)
        } finally {
            model.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun unreadTotalDoesNotDependOnLoadedPagesAndRefreshDoesNotMarkRead() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val fixture = Fixture()
        fixture.unread = { AuthResult.Success(100L) }
        fixture.page = { cursor -> NotificationPage(listOf(fixture.entry.copy(id = cursor ?: fixture.entry.id)), "next") }
        val model = fixture.model()
        try {
            runCurrent()
            assertEquals(100L, model.viewState.value.unreadCount)
            assertEquals(emptyList(), model.viewState.value.items)
            model.handleEvent(NotificationEvent.OnRefresh(NotificationMode.Center))
            runCurrent()
            model.handleEvent(NotificationEvent.OnMore)
            runCurrent()
            assertEquals(2, model.viewState.value.items.size)
            assertEquals(100L, model.viewState.value.unreadCount)
            assertEquals(emptyList(), fixture.confirmedIds)
            fixture.unread = { AuthResult.Success(Long.MAX_VALUE) }
            model.handleEvent(NotificationEvent.OnInvalidated)
            runCurrent()
            assertEquals(Long.MAX_VALUE, model.viewState.value.unreadCount)
            fixture.unread = { AuthResult.Failure(AuthError(AuthErrorCode.Network)) }
            model.handleEvent(NotificationEvent.OnUnreadRefresh)
            runCurrent()
            assertNull(model.viewState.value.unreadCount)
            fixture.unread = { AuthResult.Success(0L) }
            fixture.isOnline.value = false
            runCurrent()
            fixture.isOnline.value = true
            runCurrent()
            assertEquals(0L, model.viewState.value.unreadCount)
        } finally {
            model.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun repeatedOpenConfirmsOnceAndReconcilesServerTotalWithoutLocalDecrement() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val fixture = Fixture()
        fixture.unread = { AuthResult.Success(99L) }
        val model = fixture.model()
        val reply = CompletableDeferred<AuthResult<NotificationEntry>>()
        fixture.confirm = { reply.await() }
        try {
            runCurrent()
            model.handleEvent(NotificationEvent.OnRefresh(NotificationMode.Center))
            runCurrent()
            model.handleEvent(NotificationEvent.OnOpen(fixture.entry.id))
            model.handleEvent(NotificationEvent.OnOpen(fixture.entry.id))
            runCurrent()
            assertEquals(listOf(fixture.entry.id), fixture.confirmedIds)
            // A new event can arrive while a read is confirmed: the server remains authoritative.
            fixture.unread = { AuthResult.Success(100L) }
            reply.complete(AuthResult.Success(fixture.entry.copy(readAt = fixture.entry.createdAt)))
            runCurrent()
            assertEquals(100L, model.viewState.value.unreadCount)
            model.handleEvent(NotificationEvent.OnOpen(fixture.entry.id))
            runCurrent()
            assertEquals(listOf(fixture.entry.id), fixture.confirmedIds)
        } finally {
            model.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun invalidatedInFlightCountIsDiscardedAndBurstSignalsCoalesceIntoFreshRead() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val fixture = Fixture()
        val reply = CompletableDeferred<AuthResult<Long>>()
        fixture.unread = { reply.await() }
        val model = fixture.model()
        try {
            runCurrent()
            assertNull(model.viewState.value.unreadCount)
            repeat(3) { model.handleEvent(NotificationEvent.OnInvalidated) }
            fixture.unread = { AuthResult.Success(1L) }
            reply.complete(AuthResult.Success(99L))
            runCurrent()
            assertEquals(2, fixture.unreadCalls)
            assertEquals(1L, model.viewState.value.unreadCount)
        } finally {
            model.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun logoutClearsCountCancelsPendingReadAndCannotLeakIntoNextAccount() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val fixture = Fixture()
        val model = fixture.model()
        var nextModel: NotificationViewModel? = null
        try {
            runCurrent()
            assertEquals(0L, model.viewState.value.unreadCount)
            val pending = CompletableDeferred<AuthResult<Long>>()
            var cancelled = false
            fixture.unread = { try { pending.await() } finally { cancelled = true } }
            model.handleEvent(NotificationEvent.OnUnreadRefresh)
            runCurrent()
            assertIs<AuthResult.Success<Unit>>(fixture.coordinator.logout())
            runCurrent()
            assertTrue(cancelled)
            assertNull(model.viewState.value.unreadCount)
            val requests = fixture.unreadCalls
            model.handleEvent(NotificationEvent.OnUnreadRefresh)
            runCurrent()
            assertEquals(requests, fixture.unreadCalls)
            val original = fixture.loginSession
            fixture.loginSession = AuthSession(
                "other-access", original.expiresAt, "other-refresh", original.refreshExpiresAt,
                AuthUser("other-user", "Other", null, "+456", 22, null, original.user.createdAt),
            )
            fixture.unread = { AuthResult.Success(1L) }
            assertIs<AuthResult.Success<Unit>>(fixture.coordinator.authenticate(AuthCredentials.Login("+456", "fixture")))
            nextModel = fixture.model()
            runCurrent()
            pending.complete(AuthResult.Success(99L))
            runCurrent()
            assertNull(model.viewState.value.unreadCount)
            assertEquals(1L, nextModel.viewState.value.unreadCount)
        } finally {
            model.viewModelScope.cancel()
            nextModel?.viewModelScope?.cancel()
            Dispatchers.resetMain()
        }
    }

    private class Fixture : NotificationRepository {
        private val auth = SessionTestRepository().apply { revoke = { AuthResult.Success(Unit) } }
        var loginSession = auth.first
        val coordinator = SessionCoordinator(object : AuthRepository by auth {
            override suspend fun login(credentials: AuthCredentials.Login) = AuthResult.Success(loginSession)
        }, SessionTestStore().apply { saved = auth.first })
        val isOnline = MutableStateFlow(true)
        val updates = mutableListOf<NotificationSettings>()
        val locations = mutableListOf<Position>()
        var unreadCalls = 0
        var unread: suspend () -> AuthResult<Long> = { AuthResult.Success(0L) }
        var page: (String?) -> NotificationPage = { NotificationPage(listOf(entry), null) }
        var readCount = 0
        val confirmedIds = mutableListOf<String>()
        val entry = NotificationEntry(
            "00000000-0000-0000-0000-000000000001", "nearby_meeting", "Meeting", "Synthetic notification",
            NotificationTarget.fromPush("1", "nearby_meeting", "00000000-0000-0000-0000-000000000001",
                "00000000-0000-0000-0000-000000000002", null, null),
            Instant.parse("2026-11-20T12:00:00Z"), null,
        )
        var confirm: suspend (String) -> AuthResult<NotificationEntry> = { error("Unexpected markRead") }
        var write: suspend (NotificationSettings) -> AuthResult<NotificationSettingsWrite> = {
            AuthResult.Success(NotificationSettingsWrite.Conflict(null))
        }

        suspend fun model(): NotificationViewModel {
            coordinator.restore()
            val scope = (coordinator.state.value as SessionStatus.Active).scopeId
            return NotificationViewModel(scope, coordinator, this, isOnline)
        }

        override suspend fun settings(token: String): AuthResult<NotificationSettings> =
            AuthResult.Success(NotificationSettings(false, true, true, false, (readCount++).toLong()))

        override suspend fun update(value: NotificationSettings, token: String): AuthResult<NotificationSettingsWrite> {
            updates += value
            return write(value)
        }

        override suspend fun unreadCount(token: String): AuthResult<Long> {
            unreadCalls++
            return unread()
        }
        override suspend fun list(cursor: String?, token: String) = AuthResult.Success(page(cursor))
        override suspend fun markRead(id: String, token: String): AuthResult<NotificationEntry> {
            confirmedIds += id
            return confirm(id)
        }

        override suspend fun setLocation(latitude: Double, longitude: Double, token: String): AuthResult<Unit> {
            locations += Position(latitude, longitude)
            return AuthResult.Success(Unit)
        }

        override suspend fun removeLocation(token: String): AuthResult<Unit> = AuthResult.Success(Unit)
    }
}
