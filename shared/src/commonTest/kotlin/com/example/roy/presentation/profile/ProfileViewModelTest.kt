package com.example.roy.presentation.profile

import com.example.roy.domain.auth.AuthCredentials
import com.example.roy.domain.auth.AuthResult
import com.example.roy.domain.auth.AuthUser
import com.example.roy.domain.auth.SessionCoordinator
import com.example.roy.domain.auth.SessionStatus
import com.example.roy.domain.auth.SessionTestRepository
import com.example.roy.domain.auth.SessionTestStore
import com.example.roy.domain.profile.PickImageResult
import com.example.roy.domain.profile.ProfileAvatar
import com.example.roy.domain.profile.ProfileProblem
import com.example.roy.domain.profile.ProfileRepository
import com.example.roy.domain.profile.ProfileResult
import com.example.roy.domain.profile.ProfileOverview
import com.example.roy.domain.profile.ProfileSport
import com.example.roy.domain.profile.ProfileNearbyGroups
import com.example.roy.domain.location.DeviceLocation
import com.example.roy.domain.location.DeviceLocationResult
import com.example.roy.domain.location.LocationPermission
import com.example.roy.domain.map.Position
import kotlinx.coroutines.launch
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModelTest {
    @Test
    fun settingsUseNavigationActionsAndBackDiscardsSensitiveDrafts() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val fixture = Fixture.create()
            val actions = mutableListOf<ProfileViewAction>()
            backgroundScope.launch { fixture.model.viewAction.collect { actions += it } }
            fixture.model.handleEvent(ProfileViewEvent.OnLoad)
            runCurrent()
            fixture.model.handleEvent(ProfileViewEvent.OnSettingsOpened)
            fixture.model.handleEvent(ProfileViewEvent.OnSettingsSectionOpened(ProfileSettingsSection.Security))
            fixture.model.handleEvent(ProfileViewEvent.OnPageEntered(ProfilePage.Security))
            fixture.model.handleEvent(ProfileViewEvent.OnCurrentPasswordChanged("current-secret"))
            fixture.model.handleEvent(ProfileViewEvent.OnNewPasswordChanged("new-secret"))
            fixture.model.handleEvent(ProfileViewEvent.OnSettingsDismissed)
            runCurrent()
            assertEquals(listOf(ProfileViewAction.OpenSettings,
                ProfileViewAction.OpenSection(ProfileSettingsSection.Security), ProfileViewAction.GoBack), actions)
            assertEquals("", fixture.model.viewState.value.currentPassword)
            assertEquals("", fixture.model.viewState.value.newPassword)
            assertEquals(null, fixture.model.viewState.value.editor)
        } finally { Dispatchers.resetMain() }
    }

    @Test
    fun pendingAvatarPickerBlocksBackAndKeepsDraftUntilCancelled() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val fixture = Fixture.create()
            val actions = mutableListOf<ProfileViewAction>()
            backgroundScope.launch { fixture.model.viewAction.collect { actions += it } }
            fixture.model.handleEvent(ProfileViewEvent.OnLoad)
            runCurrent()
            fixture.model.handleEvent(ProfileViewEvent.OnPageEntered(ProfilePage.Identity))
            fixture.model.handleEvent(ProfileViewEvent.OnNameChanged("Unsaved name"))
            fixture.model.handleEvent(ProfileViewEvent.OnPickAvatarRequested(ProfileImageSource.Gallery))
            fixture.model.handleEvent(ProfileViewEvent.OnSettingsDismissed)
            runCurrent()
            assertEquals(listOf<ProfileViewAction>(ProfileViewAction.OpenImagePicker(ProfileImageSource.Gallery)), actions)
            assertEquals("Unsaved name", fixture.model.viewState.value.nameDraft)
            fixture.model.handleEvent(ProfileViewEvent.OnAvatarPicked(PickImageResult.Cancelled))
            fixture.model.handleEvent(ProfileViewEvent.OnSettingsDismissed)
            runCurrent()
            assertEquals(ProfileViewAction.GoBack, actions.last())
            assertEquals(fixture.model.viewState.value.user?.displayName, fixture.model.viewState.value.nameDraft)
        } finally { Dispatchers.resetMain() }
    }

    @Test
    fun policyMetadataLoadsIndependentlyWhenProfileRequestFails() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val fixture = Fixture.create()
            fixture.repository.isUnavailable = true
            fixture.model.handleEvent(ProfileViewEvent.OnLoad)
            runCurrent()
            assertEquals(ProfileProblem.Unavailable, fixture.model.viewState.value.error)
            fixture.model.handleEvent(ProfileViewEvent.OnRefreshPolicy)
            runCurrent()
            assertTrue(fixture.model.viewState.value.policy != null)
            assertEquals(1, fixture.repository.profileReads)
            assertEquals(ProfileProblem.Unavailable, fixture.model.viewState.value.error)
        } finally { Dispatchers.resetMain() }
    }

    @Test
    fun resumeDuringPendingLocationWaitsForFixAndRequestsNearbySummary() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val locator = Location().apply { gate = CompletableDeferred() }
            val fixture = Fixture.create(locator)
            fixture.model.handleEvent(ProfileViewEvent.OnResumed)
            runCurrent()
            assertEquals(0, fixture.repository.overviewReads)
            fixture.model.handleEvent(ProfileViewEvent.OnLoad)
            fixture.model.handleEvent(ProfileViewEvent.OnResumed)
            runCurrent()
            assertEquals(1, fixture.repository.overviewReads)
            fixture.model.handleEvent(ProfileViewEvent.OnLocationRequested)
            runCurrent()
            fixture.model.handleEvent(ProfileViewEvent.OnResumed)
            fixture.model.handleEvent(ProfileViewEvent.OnOverviewRetry)
            runCurrent()
            assertTrue(fixture.model.viewState.value.isLocating)
            assertFalse(fixture.model.viewState.value.canEditFavorites)
            fixture.model.handleEvent(ProfileViewEvent.OnFavoritesEditorOpened)
            fixture.model.handleEvent(ProfileViewEvent.OnSaveFavoriteSports)
            assertFalse(fixture.model.viewState.value.isFavoritesEditorOpen)
            assertEquals(0, fixture.repository.favoriteWrites)
            assertEquals(1, fixture.repository.overviewReads)
            val overviewGate = CompletableDeferred<Unit>()
            fixture.repository.overviewGate = overviewGate
            locator.gate!!.complete(Unit)
            runCurrent()
            assertFalse(fixture.model.viewState.value.isLocating)
            assertTrue(fixture.model.viewState.value.isOverviewLoading)
            assertEquals(Position(55.7, 37.6), fixture.repository.lastPosition)
            overviewGate.complete(Unit)
            runCurrent()
            assertEquals(2, fixture.repository.overviewReads)
            assertEquals(2L, fixture.model.viewState.value.overview?.nearbyGroups?.count)
        } finally { Dispatchers.resetMain() }
    }
    @Test
    fun overviewFailureDoesNotHideIdentityAndRetryRefreshesCanonicalData() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val fixture = Fixture.create()
            fixture.repository.overviewProblem = ProfileProblem.Unavailable
            fixture.model.handleEvent(ProfileViewEvent.OnLoad)
            runCurrent()
            assertTrue(fixture.model.viewState.value.user != null)
            assertEquals(null, fixture.model.viewState.value.error)
            assertEquals(ProfileProblem.Unavailable, fixture.model.viewState.value.overviewError)
            fixture.repository.overviewProblem = null
            fixture.model.handleEvent(ProfileViewEvent.OnOverviewRetry)
            runCurrent()
            assertEquals(7L, fixture.model.viewState.value.overview?.meetingCount)
            assertEquals(null, fixture.model.viewState.value.overviewError)
            assertEquals(1, fixture.repository.profileReads)
        } finally { Dispatchers.resetMain() }
    }

    @Test
    fun favoriteDraftCancelsWithoutWriteAndSavingUsesCanonicalSelection() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val fixture = Fixture.create()
            fixture.model.handleEvent(ProfileViewEvent.OnLoad)
            runCurrent()
            fixture.model.handleEvent(ProfileViewEvent.OnFavoritesEditorOpened)
            fixture.model.handleEvent(ProfileViewEvent.OnFavoriteSportToggled("running"))
            fixture.model.handleEvent(ProfileViewEvent.OnFavoritesEditorDismissed)
            assertEquals(0, fixture.repository.favoriteWrites)
            fixture.model.handleEvent(ProfileViewEvent.OnFavoritesEditorOpened)
            assertEquals(setOf("football"), fixture.model.viewState.value.favoriteSportKeysDraft)
            fixture.model.handleEvent(ProfileViewEvent.OnFavoriteSportToggled("unknown"))
            assertFalse(fixture.model.viewState.value.canSaveFavorites)
            fixture.model.handleEvent(ProfileViewEvent.OnFavoriteSportToggled("running"))
            fixture.model.handleEvent(ProfileViewEvent.OnSaveFavoriteSports)
            runCurrent()
            assertEquals(listOf("football", "running"), fixture.repository.lastFavoriteKeys)
            assertFalse(fixture.model.viewState.value.isFavoritesEditorOpen)
            assertEquals(listOf("football", "running"), fixture.model.viewState.value.overview?.favoriteSports?.map { it.key })
        } finally { Dispatchers.resetMain() }
    }

    @Test
    fun locationRequiresExplicitRequestAndRevokedPermissionRemovesNearbyEvenOffline() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val locator = Location()
            val fixture = Fixture.create(locator)
            fixture.model.handleEvent(ProfileViewEvent.OnLoad)
            runCurrent()
            assertEquals(0, locator.requests)
            assertEquals(null, fixture.repository.lastPosition)
            fixture.model.handleEvent(ProfileViewEvent.OnLocationRequested)
            runCurrent()
            assertEquals(Position(55.7, 37.6), fixture.repository.lastPosition)
            assertEquals(2L, fixture.model.viewState.value.overview?.nearbyGroups?.count)
            fixture.online.value = false
            runCurrent()
            locator.problem = DeviceLocationResult.Denied
            fixture.model.handleEvent(ProfileViewEvent.OnOverviewRetry)
            fixture.model.handleEvent(ProfileViewEvent.OnLocationRequested)
            assertEquals(null, fixture.model.viewState.value.overview?.nearbyGroups)
            assertEquals(1, locator.requests)
            fixture.session.logout((fixture.session.state.value as SessionStatus.Active).scopeId)
            runCurrent()
            fixture.model.handleEvent(ProfileViewEvent.OnOverviewRetry)
            assertEquals(null, fixture.model.viewState.value.overview)
        } finally { Dispatchers.resetMain() }
    }

    @Test
    fun locationDialogDismissesOrOpensSettingsAndResumeUpdatesPermission() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val locator = Location().apply { problem = DeviceLocationResult.Denied }
            val fixture = Fixture.create(locator)
            val model = fixture.model
            model.handleEvent(ProfileViewEvent.OnLoad)
            runCurrent()
            assertEquals(false, model.viewState.value.isLocationAllowed)
            model.handleEvent(ProfileViewEvent.OnLocationRequested)
            assertEquals(ProfileDialog.NearbyLocation, model.viewState.value.dialog)
            model.handleEvent(ProfileViewEvent.OnDialogDismissed)
            assertEquals(null, model.viewState.value.dialog)
            assertEquals(0, locator.settingsOpened)

            model.handleEvent(ProfileViewEvent.OnLocationRequested)
            model.handleEvent(ProfileViewEvent.OnDialogConfirmed)
            assertEquals(null, model.viewState.value.dialog)
            assertEquals(1, locator.settingsOpened)
            assertEquals(0, locator.requests)

            locator.problem = null
            model.handleEvent(ProfileViewEvent.OnResumed)
            runCurrent()
            assertEquals(true, model.viewState.value.isLocationAllowed)
            assertEquals(0, locator.requests)
            model.handleEvent(ProfileViewEvent.OnLocationRequested)
            runCurrent()
            assertEquals(1, locator.requests)
            assertEquals(2L, model.viewState.value.overview?.nearbyGroups?.count)
        } finally { Dispatchers.resetMain() }
    }

    private class Location : DeviceLocation {
        var requests = 0
        var settingsOpened = 0
        var problem: DeviceLocationResult? = null
        var gate: CompletableDeferred<Unit>? = null
        override suspend fun locate(): DeviceLocationResult {
            requests++
            gate?.await()
            return problem ?: DeviceLocationResult.Located(Position(55.7, 37.6))
        }
        override fun permissionStatus() =
            if (problem == DeviceLocationResult.Denied) LocationPermission.Denied else LocationPermission.Allowed
        override fun openSettings() { settingsOpened++ }
        override fun accessProblem() = problem
    }
    @Test
    fun dismissingEditorsClearsSecretsAndDiscardsOnlyUnsavedName() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val fixture = Fixture.create()
            val model = fixture.model
            model.handleEvent(ProfileViewEvent.OnLoad)
            runCurrent()
            val user = model.viewState.value.user
            model.handleEvent(ProfileViewEvent.OnEditorOpened(ProfileEditor.Identity))
            assertEquals(ProfileEditor.Identity, model.viewState.value.editor)
            model.handleEvent(ProfileViewEvent.OnNameChanged("Unsaved name"))
            model.handleEvent(ProfileViewEvent.OnEditorDismissed)
            assertEquals(user?.displayName, model.viewState.value.nameDraft)
            assertEquals(user, model.viewState.value.user)
            model.handleEvent(ProfileViewEvent.OnEditorOpened(ProfileEditor.Password))
            model.handleEvent(ProfileViewEvent.OnCurrentPasswordChanged("fixture-current"))
            model.handleEvent(ProfileViewEvent.OnNewPasswordChanged("fixture-new"))
            model.handleEvent(ProfileViewEvent.OnEditorDismissed)
            assertEquals(null, model.viewState.value.editor)
            assertEquals("", model.viewState.value.currentPassword)
            assertEquals("", model.viewState.value.newPassword)
            assertEquals(user, model.viewState.value.user)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun profileBellAndNotificationSettingsKeepSeparateNavigationActions() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val fixture = Fixture.create()
            val actions = mutableListOf<ProfileViewAction>()
            backgroundScope.launch { fixture.model.viewAction.collect { actions += it } }
            fixture.model.handleEvent(ProfileViewEvent.OnPageEntered(ProfilePage.Overview))
            fixture.model.handleEvent(ProfileViewEvent.OnNotificationsRequested)
            runCurrent()
            assertEquals(listOf<ProfileViewAction>(ProfileViewAction.OpenNotifications), actions)
            fixture.model.handleEvent(ProfileViewEvent.OnSettingsOpened)
            fixture.model.handleEvent(ProfileViewEvent.OnPageEntered(ProfilePage.Settings))
            fixture.model.handleEvent(ProfileViewEvent.OnNotificationSettingsRequested)
            fixture.model.handleEvent(ProfileViewEvent.OnSettingsDismissed)
            runCurrent()
            assertEquals(listOf(
                ProfileViewAction.OpenNotifications,
                ProfileViewAction.OpenSettings,
                ProfileViewAction.OpenNotificationSettings,
                ProfileViewAction.GoBack,
            ), actions)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun notificationNavigationEmitsActionsOnlyForCurrentSession() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val fixture = Fixture.create()
            val actions = mutableListOf<ProfileViewAction>()
            backgroundScope.launch { fixture.model.viewAction.collect { actions += it } }
            fixture.model.handleEvent(ProfileViewEvent.OnNotificationsRequested)
            fixture.model.handleEvent(ProfileViewEvent.OnNotificationSettingsRequested)
            runCurrent()
            assertEquals(listOf(ProfileViewAction.OpenNotifications, ProfileViewAction.OpenNotificationSettings), actions)
            fixture.session.logout((fixture.session.state.value as SessionStatus.Active).scopeId)
            fixture.model.handleEvent(ProfileViewEvent.OnNotificationsRequested)
            fixture.model.handleEvent(ProfileViewEvent.OnNotificationSettingsRequested)
            runCurrent()
            assertEquals(2, actions.size)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun cancelledAvatarPickerDoesNotUploadAndKeepsCanonicalPhoto() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val fixture = Fixture.create()
            fixture.model.handleEvent(ProfileViewEvent.OnLoad)
            runCurrent()
            val avatar = fixture.model.viewState.value.avatar
            fixture.model.handleEvent(ProfileViewEvent.OnPickAvatarRequested(ProfileImageSource.Camera))
            assertTrue(fixture.model.viewState.value.isPickerPending)
            fixture.model.handleEvent(ProfileViewEvent.OnAvatarPicked(PickImageResult.Cancelled))
            assertFalse(fixture.model.viewState.value.isPickerPending)
            assertEquals(avatar, fixture.model.viewState.value.avatar)
            assertEquals(0, fixture.repository.uploadCount)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun deletionTimeoutBlocksReplayAndVerificationUsesReadOnly() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val fixture = Fixture.create()
            val model = fixture.model
            model.handleEvent(ProfileViewEvent.OnLoad)
            runCurrent()
            model.handleEvent(ProfileViewEvent.OnDeleteAccountRequested)
            model.handleEvent(ProfileViewEvent.OnDeletionPasswordChanged("fixture"))
            model.handleEvent(ProfileViewEvent.OnDialogConfirmed)
            model.handleEvent(ProfileViewEvent.OnDialogConfirmed)
            runCurrent()
            assertTrue(model.viewState.value.isDeletionUncertain)
            assertEquals("", model.viewState.value.deletionPassword)
            fixture.online.value = false
            runCurrent()
            fixture.online.value = true
            runCurrent()
            model.handleEvent(ProfileViewEvent.OnDialogConfirmed)
            runCurrent()
            assertEquals(1, fixture.repository.deletionCount)
            model.handleEvent(ProfileViewEvent.OnCheckDeletion)
            runCurrent()
            assertEquals(2, fixture.repository.profileReads)
            assertEquals(1, fixture.repository.deletionCount)
            assertTrue(model.viewState.value.isDeletionUncertain)
            assertFalse(model.viewState.value.canSubmit)
            assertEquals(ProfileNotice.DeletionCheckAvailable, model.viewState.value.notice)
            model.handleEvent(ProfileViewEvent.OnDialogDismissed)
            model.handleEvent(ProfileViewEvent.OnLogoutRequested)
            assertEquals(ProfileDialog.Logout, model.viewState.value.dialog)
            model.handleEvent(ProfileViewEvent.OnDialogConfirmed)
            runCurrent()
            assertEquals(SessionStatus.Guest, fixture.session.state.value)
            assertEquals(1, fixture.repository.deletionCount)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun canonicalNameSurvivesOfflineProfileRestart() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val fixture = Fixture.create()
            fixture.model.handleEvent(ProfileViewEvent.OnLoad)
            runCurrent()
            fixture.model.handleEvent(ProfileViewEvent.OnNameChanged("Новое имя"))
            fixture.model.handleEvent(ProfileViewEvent.OnSaveName)
            runCurrent()
            val restarted = SessionCoordinator(SessionTestRepository(), fixture.store, allowOfflineRestore = true)
            restarted.setOnline(false)
            restarted.restore()
            val scope = (restarted.state.value as SessionStatus.Active).scopeId
            val offline = ProfileViewModel(scope, restarted, fixture.repository, MutableStateFlow(false))
            runCurrent()
            offline.handleEvent(ProfileViewEvent.OnLoad)
            runCurrent()
            assertEquals("Новое имя", offline.viewState.value.user?.displayName)
            assertTrue(offline.viewState.value.isCached)
            assertEquals(1, fixture.repository.profileReads)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun populatedProfileRefreshesOnReconnectAndOnlyAllowsEditsAfterSuccess() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val fixture = Fixture.create()
            val model = fixture.model
            model.handleEvent(ProfileViewEvent.OnLoad)
            runCurrent()
            assertTrue(model.viewState.value.canSubmit)
            fixture.online.value = false
            runCurrent()
            assertTrue(model.viewState.value.isCached)
            fixture.repository.isUnavailable = true
            fixture.online.value = true
            runCurrent()
            assertEquals(2, fixture.repository.profileReads)
            assertEquals(ProfileProblem.Unavailable, model.viewState.value.error)
            assertFalse(model.viewState.value.canSubmit)
            fixture.repository.isUnavailable = false
            model.handleEvent(ProfileViewEvent.OnLoad)
            runCurrent()
            assertEquals(3, fixture.repository.profileReads)
            assertTrue(model.viewState.value.canSubmit)
        } finally {
            Dispatchers.resetMain()
        }
    }

    private class Fixture(
        val model: ProfileViewModel,
        val repository: Repository,
        val online: MutableStateFlow<Boolean>,
        val session: SessionCoordinator,
        val store: SessionTestStore,
    ) {
        companion object {
            suspend fun create(location: DeviceLocation? = null): Fixture {
                val store = SessionTestStore()
                val auth = SessionTestRepository().apply { revoke = { AuthResult.Success(Unit) } }
                val session = SessionCoordinator(auth, store)
                session.restore()
                session.authenticate(AuthCredentials.Login("+123", "fixture"))
                val scope = (session.state.value as SessionStatus.Active).scopeId
                val current = requireNotNull(session.cachedUser(scope))
                val repository = Repository(AuthUser(
                    current.id, current.displayName, "/api/v1/users/${current.id}/avatar",
                    current.phone, current.ageYears, current.messageMutedUntil, current.createdAt,
                ))
                val online = MutableStateFlow(true)
                return Fixture(ProfileViewModel(scope, session, repository, online, location), repository, online, session, store)
            }
        }
    }

    private class Repository(private var user: AuthUser) : ProfileRepository {
        var overviewProblem: ProfileProblem? = null
        var overviewReads = 0
        var overviewGate: CompletableDeferred<Unit>? = null
        var lastPosition: Position? = null
        var favoriteWrites = 0
        var lastFavoriteKeys = emptyList<String>()
        private val sports = listOf(ProfileSport("football", "Футбол"), ProfileSport("running", "Бег"))
        private var favorites = sports.take(1)
        override suspend fun getOverview(position: Position?, token: String): AuthResult<ProfileResult<ProfileOverview>> {
            overviewReads++
            lastPosition = position
            overviewGate?.await()
            overviewProblem?.let { return AuthResult.Success(ProfileResult.Rejected(it)) }
            return AuthResult.Success(ProfileResult.Value(ProfileOverview(favorites, sports, 7, 2,
                position?.let { ProfileNearbyGroups(2, sports) }, null)))
        }
        override suspend fun saveFavoriteSports(keys: List<String>, token: String): AuthResult<ProfileResult<List<ProfileSport>>> {
            favoriteWrites++
            lastFavoriteKeys = keys
            favorites = sports.filter { it.key in keys }
            return AuthResult.Success(ProfileResult.Value(favorites))
        }
        var profileReads = 0
        var uploadCount = 0
        var deletionCount = 0
        var isUnavailable = false

        override suspend fun getProfile(token: String): AuthResult<ProfileResult<AuthUser>> {
            profileReads++
            if (isUnavailable) return AuthResult.Success(ProfileResult.Rejected(ProfileProblem.Unavailable))
            return AuthResult.Success(ProfileResult.Value(user))
        }

        override suspend fun updateName(name: String, token: String): AuthResult<ProfileResult<AuthUser>> {
            user = AuthUser(user.id, name, user.avatarUrl, user.phone, user.ageYears, user.messageMutedUntil, user.createdAt)
            return AuthResult.Success(ProfileResult.Value(user))
        }

        override suspend fun uploadAvatar(image: PickImageResult.Selected, token: String): AuthResult<ProfileResult<String>> {
            uploadCount++
            return AuthResult.Success(ProfileResult.Value(requireNotNull(user.avatarUrl)))
        }

        override suspend fun readAvatar(userId: String, etag: String?, token: String): AuthResult<ProfileResult<ProfileAvatar>> =
            AuthResult.Success(ProfileResult.Value(ProfileAvatar.Image(byteArrayOf(1), "image/png", "tag")))

        override suspend fun deleteAvatar(token: String): AuthResult<ProfileResult<Unit>> = error("Unexpected removal")

        override suspend fun changePassword(current: String, replacement: String, token: String): AuthResult<ProfileResult<Unit>> =
            error("Unexpected password change")

        override suspend fun deleteAccount(current: String, confirm: Boolean, token: String): AuthResult<ProfileResult<Unit>> {
            deletionCount++
            return AuthResult.Success(ProfileResult.Rejected(ProfileProblem.DeletionUncertain))
        }
    }
}
