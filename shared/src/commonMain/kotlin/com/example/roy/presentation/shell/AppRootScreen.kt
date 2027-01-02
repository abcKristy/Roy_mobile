package com.example.roy.presentation.shell

import com.example.roy.domain.legal.LegalDocumentLoader
import androidx.compose.runtime.Composable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.backhandler.BackHandler
import com.example.roy.presentation.auth.GuestProfileView
import com.example.roy.presentation.auth.GuestProfileViewEvent
import com.example.roy.MeetingNotificationTarget
import com.example.roy.AppRuntimeViewModel
import com.example.roy.presentation.onboarding.OnboardingGate
import com.example.roy.domain.auth.AuthResult
import roy.shared.generated.resources.notifications_target_unavailable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.toRoute
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.roy.domain.auth.SessionCoordinator
import com.example.roy.domain.auth.SessionStatus
import com.example.roy.domain.location.DeviceLocation
import com.example.roy.domain.map.LoadPoint
import com.example.roy.domain.map.LoadViewport
import com.example.roy.domain.map.PointRepository
import com.example.roy.domain.map.PointFilterStore
import com.example.roy.domain.points.CreatePointRepository
import com.example.roy.domain.points.CreatePointUseCase
import com.example.roy.domain.points.PointDetailOperations
import com.example.roy.presentation.auth.success.AuthSuccessMeetingContext
import com.example.roy.presentation.navigation.AuthNavHost
import com.example.roy.presentation.filters.MapFilterEvent
import com.example.roy.presentation.filters.MapFilterScreen
import com.example.roy.presentation.filters.MapFilterViewModel
import com.example.roy.presentation.map.MapScreen
import com.example.roy.presentation.map.MapViewModel
import com.example.roy.presentation.map.MapViewEvent
import com.example.roy.presentation.points.create.CreatePointScreen
import com.example.roy.presentation.points.create.CreatePointViewModel
import com.example.roy.presentation.points.detail.PointDetailScreen
import com.example.roy.presentation.points.detail.PointDetailViewModel
import com.example.roy.presentation.navigation.AppRoute
import com.example.roy.presentation.components.overlays.AppSnackbarHostState
import com.example.roy.presentation.components.overlays.AppSnackbarMessage
import com.example.roy.presentation.core.CollectMviActions
import com.example.roy.presentation.components.feedback.LoadingMode
import com.example.roy.presentation.components.feedback.LoadingState
import com.example.roy.presentation.components.feedback.ErrorMode
import com.example.roy.presentation.components.feedback.ErrorState
import com.example.roy.presentation.navigation.MainTab
import com.example.roy.presentation.navigation.AuthReturnCoordinator
import com.example.roy.presentation.navigation.PendingProtectedIntent
import com.example.roy.presentation.navigation.ProtectedNavigation
import com.example.roy.data.chat.ChatRealtimeClient
import com.example.roy.domain.meetings.NearbyMeetingRepository
import com.example.roy.domain.meetings.MeetingRepository
import com.example.roy.domain.meetings.MeetingVoterAvatarLoader
import com.example.roy.presentation.meetings.MeetingViewModel
import com.example.roy.domain.chat.ChatHistoryRepository
import com.example.roy.domain.chat.ChatRealtimeEvent
import com.example.roy.data.offline.OfflineCache
import com.example.roy.data.notifications.PushRegistration
import com.example.roy.domain.profile.ProfileRepository
import com.example.roy.domain.notifications.NotificationRepository
import com.example.roy.domain.notifications.NotificationTarget
import com.example.roy.domain.notifications.PushPermission
import com.example.roy.presentation.notifications.NotificationEvent
import com.example.roy.presentation.notifications.NotificationMode
import com.example.roy.presentation.notifications.NotificationScreen
import com.example.roy.presentation.notifications.NotificationViewModel
import com.example.roy.presentation.profile.ProfilePage
import com.example.roy.presentation.profile.ProfileSettingsSection
import com.example.roy.presentation.profile.ProfileViewEvent
import com.example.roy.presentation.about.AboutScreen
import com.example.roy.presentation.profile.ProfileScreen
import com.example.roy.presentation.profile.ProfileViewModel
import com.example.roy.push.PushRuntime
import com.example.roy.domain.chat.ChatReadReply
import com.example.roy.domain.chat.ChatListOperations
import com.example.roy.domain.chat.ChatReadCursor
import com.example.roy.domain.chat.ChatWriteRepository
import com.example.roy.presentation.chat.ChatReportDialog
import com.example.roy.presentation.chat.ChatReportViewModel
import com.example.roy.presentation.chat.LeaveTopicResult
import com.example.roy.presentation.chat.TopicChatScreen
import com.example.roy.presentation.chat.TopicChatViewEvent
import com.example.roy.presentation.chat.TopicChatViewModel
import com.example.roy.presentation.chats.ChatListScreen
import com.example.roy.presentation.chats.ChatListViewModel
import com.example.roy.presentation.chats.ChatListViewEvent
import com.example.roy.presentation.chats.EmptyChatList
import com.example.roy.presentation.points.detail.PointDetailEvent
import com.example.roy.presentation.navigation.AppNavHost
import com.example.roy.presentation.navigation.ProtectedTargetPanel
import com.example.roy.presentation.navigation.mainTab
import com.example.roy.presentation.navigation.openTab
import kotlinx.coroutines.flow.Flow
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.auth_restore
import roy.shared.generated.resources.protected_unavailable
import roy.shared.generated.resources.map_point_gone

@Composable
@OptIn(ExperimentalComposeUiApi::class)
internal fun AppRootScreen(
    session: SessionCoordinator,
    points: PointRepository,
    location: DeviceLocation,
    sessionStatus: SessionStatus,
    continuation: AuthReturnCoordinator,
    createPoints: CreatePointRepository,
    pointDetails: PointDetailOperations,
    filterStore: PointFilterStore,
    chatHistory: ChatHistoryRepository,
    chatWriter: ChatWriteRepository,
    chatList: ChatListOperations,
    chatRealtime: ChatRealtimeClient,
    runtime: AppRuntimeViewModel,
    meetings: MeetingRepository,
    meetingAvatarsForScope: (Long) -> MeetingVoterAvatarLoader,
    connectivity: Flow<Boolean>,
    meetingTargets: Flow<MeetingNotificationTarget>,
    notificationTargets: Flow<NotificationTarget>,
    profiles: ProfileRepository,
    notifications: NotificationRepository,
    pushRuntime: PushRuntime?,
    registration: PushRegistration?,
    offlineCache: OfflineCache?,
    legalDocuments: LegalDocumentLoader,
    nearbyMeetings: NearbyMeetingRepository,
    guestProfile: (@Composable () -> Unit)? = null,
    appVersion: String? = null,
) {
    if (OnboardingGate(location = location, pushRuntime = pushRuntime)) return
    val owner = remember {
        object : ViewModelStoreOwner {
            override val viewModelStore = ViewModelStore()
        }
    }
    DisposableEffect(owner) { onDispose { owner.viewModelStore.clear() } }
    val activeChatScope = (sessionStatus as? SessionStatus.Active)?.scopeId
    val chatsOwner = remember(activeChatScope) {
        object : ViewModelStoreOwner {
            override val viewModelStore = ViewModelStore()
        }
    }
    DisposableEffect(chatsOwner) { onDispose { chatsOwner.viewModelStore.clear() } }
    val listModel = activeChatScope?.let { scopeId ->
        viewModel(viewModelStoreOwner = chatsOwner) { ChatListViewModel(scopeId, chatList, offlineCache, session, connectivity) }
    }
    DisposableEffect(runtime, listModel) {
        val unbind = runtime.bindChatListRefresh { listModel?.handleEvent(ChatListViewEvent.OnRefresh) }
        onDispose { unbind() }
    }
    val notificationModel = activeChatScope?.let { scopeId ->
        viewModel(viewModelStoreOwner = chatsOwner) {
            NotificationViewModel(scopeId, session, notifications, connectivity)
        }
    }
    val profileModel = activeChatScope?.let { scopeId ->
        viewModel(viewModelStoreOwner = chatsOwner) {
            ProfileViewModel(scopeId, session, profiles, connectivity, location = location) { registration?.logout(scopeId) ?: session.logout(scopeId) }
        }
    }
    val appLifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(appLifecycle, activeChatScope, notificationModel) {
        val scopeId = activeChatScope ?: return@LaunchedEffect
        appLifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            chatRealtime.events(scopeId).collect { event ->
                if (event == ChatRealtimeEvent.NotificationsChanged || event == ChatRealtimeEvent.Resync) {
                    notificationModel?.handleEvent(NotificationEvent.OnInvalidated)
                }
            }
        }
    }
    val latestNotificationModel by rememberUpdatedState(notificationModel)
    val permission = pushRuntime?.authorization?.collectAsStateWithLifecycle()?.value
        ?.let { PushPermission.valueOf(it.name) } ?: PushPermission.Denied
    val viewModel = viewModel(viewModelStoreOwner = owner) { AppRootViewModel(session) }
    val operations by viewModel.viewState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val snackbar = remember { AppSnackbarHostState() }
    // Keep the profile's auth host alive across Guest -> Active until success is acknowledged.
    var isProfileAuthOpen by rememberSaveable { mutableStateOf(false) }
    var isGuestLoginOpen by rememberSaveable { mutableStateOf(false) }
    val isProfileAuthConfirmationVisible = isProfileAuthOpen && sessionStatus is SessionStatus.Active &&
        backStackEntry?.destination?.hasRoute<AppRoute.Profile>() == true
    LaunchedEffect(backStackEntry, sessionStatus) {
        val destination = backStackEntry?.destination ?: return@LaunchedEffect
        if (!destination.hasRoute<AppRoute.Profile>()) {
            isProfileAuthOpen = false
            isGuestLoginOpen = false
        } else if (sessionStatus == SessionStatus.Guest) {
            isProfileAuthOpen = true
        }
    }
    var snackbarMessageId by remember { mutableLongStateOf(0L) }
    var changedPoint by remember { mutableStateOf<LeaveTopicResult?>(null) }
    val expiration by session.expiration.collectAsStateWithLifecycle()
    val mapModel = viewModel(viewModelStoreOwner = owner) {
        MapViewModel(LoadViewport(points), LoadPoint(points), location, filterStore, offlineCache, connectivity) {
            latestNotificationModel?.onViewportSettled(it)
        }
    }
    LaunchedEffect(runtime, navController, profileModel, listModel, notificationModel, sessionStatus) {
        runtime.screenRefreshes.collect {
            val entry = navController.currentBackStackEntry ?: return@collect
            val destination = entry.destination
            when {
                destination.hasRoute<AppRoute.Map>() -> mapModel.handleEvent(MapViewEvent.OnRetryViewport)
                destination.hasRoute<AppRoute.Profile>() && sessionStatus == SessionStatus.VerificationUnavailable ->
                    session.restore()
                destination.hasRoute<AppRoute.Profile>() -> profileModel?.handleEvent(ProfileViewEvent.OnOverviewRetry)
                destination.hasRoute<AppRoute.Settings>() || destination.hasRoute<AppRoute.SettingsSection>() ->
                    profileModel?.handleEvent(ProfileViewEvent.OnLoad)
                destination.hasRoute<AppRoute.About>() -> profileModel?.handleEvent(ProfileViewEvent.OnRefreshPolicy)
                destination.hasRoute<AppRoute.Chats>() -> listModel?.handleEvent(ChatListViewEvent.OnRefresh)
                destination.hasRoute<AppRoute.Notifications>() -> notificationModel?.handleEvent(
                    NotificationEvent.OnRefresh(
                        if (entry.toRoute<AppRoute.Notifications>().settings) NotificationMode.Settings else NotificationMode.Center,
                    ),
                )
            }
        }
    }
    val goneMessage = stringResource(Res.string.map_point_gone)
    val notificationUnavailable = stringResource(Res.string.notifications_target_unavailable)
    val eventHandler: (AppRootViewEvent) -> Unit = remember(viewModel) { viewModel::handleEvent }

    fun openPoint(route: AppRoute.PointDetails) {
        navController.navigate(route) {
            popUpTo<AppRoute.Map> { inclusive = false }
        }
    }

    fun openChat(pointId: String, topicId: String, chatId: String, proposalId: String? = null) {
        val active = session.state.value as? SessionStatus.Active ?: return
        navController.navigate(AppRoute.TopicChat(pointId, topicId, chatId, isMember = true, scopeId = active.scopeId, proposalId = proposalId)) {
            launchSingleTop = proposalId == null
        }
    }

    fun navigate(effect: ProtectedNavigation?) {
        when (effect) {
            null -> Unit
            is ProtectedNavigation.OpenAuth -> {
                if (navController.currentDestination?.hasRoute<AppRoute.ProtectedAuth>() == true ||
                    navController.currentDestination?.hasRoute<AppRoute.ProtectedTarget>() == true
                ) navController.popBackStack()
                navController.navigate(AppRoute.ProtectedAuth(effect.flowId)) { launchSingleTop = true }
            }
            is ProtectedNavigation.Continue -> {
                if ((session.state.value as? SessionStatus.Active)?.scopeId != effect.scopeId) return
                when (val intent = effect.intent) {
                    is PendingProtectedIntent.CreatePoint, is PendingProtectedIntent.OpenChatTarget -> {
                        continuation.showTarget(effect)
                        navController.navigate(AppRoute.ProtectedTarget) { launchSingleTop = true }
                    }
                    is PendingProtectedIntent.OpenTopic -> openPoint(AppRoute.PointDetails(intent.pointId, intent.topicId))
                    is PendingProtectedIntent.AddTopic -> openPoint(AppRoute.PointDetails(intent.pointId, offerAddTopic = true))
                }
            }
        }
    }

    fun request(intent: PendingProtectedIntent): Boolean {
        val current = navController.currentDestination
        if (current?.hasRoute<AppRoute.ProtectedTarget>() == true) return false
        val effect = continuation.request(intent, session.state.value) ?: return false
        navigate(effect)
        return true
    }

    fun isCurrentTarget(expected: ProtectedNavigation.Continue): Boolean =
        navController.currentDestination?.hasRoute<AppRoute.ProtectedTarget>() == true &&
            continuation.currentTarget === expected

    LaunchedEffect(sessionStatus, expiration) {
        val effect = continuation.onSessionChanged(sessionStatus)
        if (sessionStatus == SessionStatus.Guest) {
            navigate(continuation.onSessionExpired(expiration) ?: effect)
        } else {
            navigate(effect)
        }
    }

    var deferredMeeting by remember { mutableStateOf<Pair<Long?, MeetingNotificationTarget>?>(null) }
    var deferredNotification by remember { mutableStateOf<Pair<Long?, NotificationTarget>?>(null) }
    LaunchedEffect(meetingTargets) {
        meetingTargets.collect { target ->
            deferredMeeting = (session.state.value as? SessionStatus.Active)?.scopeId to target
        }
    }
    LaunchedEffect(notificationTargets) {
        notificationTargets.collect { target ->
            deferredNotification = (session.state.value as? SessionStatus.Active)?.scopeId to target
        }
    }
    fun openNotification(target: NotificationTarget) {
        if (target.chatId == null) {
            openPoint(AppRoute.PointDetails(target.pointId))
            return
        }
        navigate(continuation.request(
            PendingProtectedIntent.OpenChatTarget(target.pointId, target.chatId, target.proposalId), session.state.value,
        ))
    }
    LaunchedEffect(deferredNotification, backStackEntry, activeChatScope, isProfileAuthConfirmationVisible) {
        if (isProfileAuthConfirmationVisible) return@LaunchedEffect
        val (scope, target) = deferredNotification ?: return@LaunchedEffect
        if (activeChatScope == null || (scope != null && scope != activeChatScope)) {
            deferredNotification = null
            return@LaunchedEffect
        }
        val destination = navController.currentDestination ?: return@LaunchedEffect
        if (destination.hasRoute<AppRoute.ProtectedTarget>() || destination.hasRoute<AppRoute.ProtectedAuth>()) return@LaunchedEffect
        val result = notificationModel?.confirmNotification(target.notificationId)
        if (session.state.value != SessionStatus.Active(activeChatScope)) return@LaunchedEffect
        deferredNotification = null
        val confirmed = (result as? AuthResult.Success)?.value?.target
        if (confirmed == null) {
            snackbar.show(AppSnackbarMessage(++snackbarMessageId, notificationUnavailable))
        } else {
            openNotification(confirmed)
        }
    }
    LaunchedEffect(deferredMeeting, backStackEntry, activeChatScope, isProfileAuthConfirmationVisible) {
        if (isProfileAuthConfirmationVisible) return@LaunchedEffect
        val (scope, target) = deferredMeeting ?: return@LaunchedEffect
        if (scope != null && scope != activeChatScope) {
            deferredMeeting = null
            return@LaunchedEffect
        }
        val destination = navController.currentDestination ?: return@LaunchedEffect
        if (destination.hasRoute<AppRoute.ProtectedTarget>() || destination.hasRoute<AppRoute.ProtectedAuth>()) {
            return@LaunchedEffect
        }
        deferredMeeting = null
        navigate(continuation.request(
            PendingProtectedIntent.OpenChatTarget(target.pointId, target.chatId, target.proposalId), session.state.value,
        ))
    }

    LaunchedEffect(backStackEntry) {
        val destination = navController.currentDestination ?: return@LaunchedEffect
        if (!destination.hasRoute<AppRoute.ProtectedTarget>()) continuation.clearTarget()
    }

    CollectMviActions(viewModel.viewAction) { action ->
        when (action) {
            is AppRootViewAction.OpenTab -> {
                val current = navController.currentDestination
                if (!isProfileAuthConfirmationVisible &&
                    current?.hasRoute<AppRoute.Settings>() != true &&
                    current?.hasRoute<AppRoute.SettingsSection>() != true &&
                    current?.hasRoute<AppRoute.About>() != true &&
                    current?.hasRoute<AppRoute.LegalDocument>() != true &&
                    current?.hasRoute<AppRoute.ProtectedAuth>() != true &&
                    current?.hasRoute<AppRoute.ProtectedTarget>() != true &&
                    current?.hasRoute<AppRoute.MapFilters>() != true &&
                    current?.hasRoute<AppRoute.PointDetails>() != true &&
                    current?.hasRoute<AppRoute.Notifications>() != true &&
                    current?.hasRoute<AppRoute.TopicChat>() != true
                ) navController.openTab(action.tab)
            }
        }
    }

    @Composable
    fun ProfileDestination(page: ProfilePage) {
        val model = profileModel
        val notificationState = notificationModel?.viewState?.collectAsStateWithLifecycle()?.value
        LifecycleResumeEffect(notificationModel, page) {
            if (page == ProfilePage.Overview) notificationModel?.handleEvent(NotificationEvent.OnUnreadRefresh)
            onPauseOrDispose { }
        }
        if (model == null) {
            LaunchedEffect(Unit) { navController.popBackStack(AppRoute.Profile, false) }
        } else ProfileScreen(
            model = model,
            unreadNotificationCount = notificationState?.unreadCount,
            page = page,
            onBack = { navController.popBackStack() },
            onOpenSettings = { navController.navigate(AppRoute.Settings) { launchSingleTop = true } },
            onOpenSection = { navController.navigate(AppRoute.SettingsSection(it.name)) { launchSingleTop = true } },
            onOpenAbout = { navController.navigate(AppRoute.About) { launchSingleTop = true } },
            onOpenNearbyGroups = { points ->
                mapModel.handleEvent(MapViewEvent.OnShowProfileGroups(points))
                navController.openTab(MainTab.Map)
            },
            onOpenNotifications = { navController.navigate(AppRoute.Notifications()) },
            onOpenNotificationSettings = { navController.navigate(AppRoute.Notifications(settings = true)) },
        )
    }
    LaunchedEffect(backStackEntry, profileModel) {
        val destination = backStackEntry?.destination ?: return@LaunchedEffect
        if (!destination.hasRoute<AppRoute.Profile>() && !destination.hasRoute<AppRoute.Settings>() &&
            !destination.hasRoute<AppRoute.SettingsSection>() && !destination.hasRoute<AppRoute.About>() &&
            !destination.hasRoute<AppRoute.LegalDocument>() && !destination.hasRoute<AppRoute.Notifications>()) {
            profileModel?.handleEvent(ProfileViewEvent.OnScreenClosed)
        }
    }
    AppShellLayout(
        snackbar = snackbar,
        isSnackbarAtTop = backStackEntry?.destination?.hasRoute<AppRoute.Map>() == true,
        tabs = {
            val destination = backStackEntry?.destination
            val isGuestProfileVisible = sessionStatus == SessionStatus.Guest &&
                destination?.hasRoute<AppRoute.Profile>() == true
            if (!isProfileAuthConfirmationVisible && !isGuestProfileVisible &&
                destination?.hasRoute<AppRoute.Settings>() != true &&
                destination?.hasRoute<AppRoute.SettingsSection>() != true &&
                destination?.hasRoute<AppRoute.About>() != true &&
                destination?.hasRoute<AppRoute.LegalDocument>() != true &&
                destination?.hasRoute<AppRoute.ProtectedAuth>() != true &&
                destination?.hasRoute<AppRoute.ProtectedTarget>() != true &&
                destination?.hasRoute<AppRoute.MapFilters>() != true &&
                destination?.hasRoute<AppRoute.PointDetails>() != true &&
                destination?.hasRoute<AppRoute.Notifications>() != true &&
                destination?.hasRoute<AppRoute.TopicChat>() != true
            ) {
                AppRootView(
                    viewState = AppRootViewState(destination.mainTab()),
                    eventHandler = eventHandler,
                )
            }
        },
        content = {
            AppNavHost(
                legalDocuments = legalDocuments,
                navController = navController,
                profile = {
                    when {
                        guestProfile != null -> guestProfile()
                        sessionStatus == SessionStatus.Guest && !isGuestLoginOpen -> {
                            val dismissGuestProfile = {
                                isGuestLoginOpen = false
                                navController.openTab(MainTab.Map)
                            }
                            BackHandler(onBack = dismissGuestProfile)
                            GuestProfileView { event ->
                                when (event) {
                                    GuestProfileViewEvent.OnLogin -> isGuestLoginOpen = true
                                    GuestProfileViewEvent.OnClose,
                                    GuestProfileViewEvent.OnContinueAsGuest -> dismissGuestProfile()
                                }
                            }
                        }
                        sessionStatus == SessionStatus.Guest || isProfileAuthOpen -> AuthNavHost(
                            session = session,
                            legalDocuments = legalDocuments,
                            nearbyMeetings = nearbyMeetings,
                            meetingContext = {
                                val map = mapModel.viewState.value
                                val fix = map.devicePosition?.takeIf { location.accessProblem() == null }
                                AuthSuccessMeetingContext(fix ?: map.camera.center, isUsingMapCenter = fix == null)
                            },
                            onLoginBack = { isGuestLoginOpen = false },
                            onSucceeded = {
                                isProfileAuthOpen = false
                                navController.openTab(MainTab.Map)
                            },
                            onRegistrationSucceeded = {
                                isProfileAuthOpen = false
                                navController.openTab(MainTab.Map)
                            },
                        )
                        profileModel != null -> ProfileDestination(ProfilePage.Overview)
                        else -> ProfileSessionView(operations, eventHandler)
                    }
                },
                settings = { ProfileDestination(ProfilePage.Settings) },
                settingsSection = { route ->
                    val page = ProfilePage.entries.firstOrNull { it.name == route.section } ?: ProfilePage.Settings
                    ProfileDestination(page)
                },
                about = {
                    val aboutProfile = profileModel?.viewState?.collectAsStateWithLifecycle()?.value
                    val policy = aboutProfile?.policy
                    if (profileModel == null) {
                        LaunchedEffect(Unit) { navController.popBackStack(AppRoute.Profile, false) }
                    } else
                    AboutScreen(
                        appVersion = appVersion,
                        policy = policy,
                        onBack = { navController.popBackStack() },
                        onOpenLegal = { url, version, isTerms ->
                            navController.navigate(AppRoute.LegalDocument(url, version, isTerms))
                        },
                        isPolicyRefreshing = aboutProfile?.isPolicyRefreshing == true,
                        onRefreshPolicy = { profileModel?.handleEvent(ProfileViewEvent.OnRefreshPolicy) },
                    )
                },
                map = {
                    MapScreen(
                        viewModel = mapModel,
                        snackbar = snackbar,
                        nextMessageId = { ++snackbarMessageId },
                        onOpenDetails = { pointId ->
                            if (navController.currentDestination?.hasRoute<AppRoute.Map>() == true) {
                                navController.navigate(AppRoute.PointDetails(pointId)) { launchSingleTop = true }
                            }
                        },
                        onOpenFilters = {
                            if (navController.currentDestination?.hasRoute<AppRoute.Map>() == true) {
                                navController.navigate(AppRoute.MapFilters) { launchSingleTop = true }
                            }
                        },
                        onCreatePoint = {
                            navController.currentDestination?.hasRoute<AppRoute.Map>() == true &&
                                request(PendingProtectedIntent.CreatePoint(it))
                        },
                    )
                },
                mapFilters = {
                    val filters = viewModel {
                        MapFilterViewModel(mapModel.viewState.value.appliedFilter, createPoints::getPresets)
                    }
                    LaunchedEffect(filters, runtime) {
                        runtime.screenRefreshes.collect {
                            if (navController.currentDestination?.hasRoute<AppRoute.MapFilters>() == true) {
                                filters.handleEvent(MapFilterEvent.OnRetryPresets)
                            }
                        }
                    }
                    MapFilterScreen(
                        viewModel = filters,
                        onBack = {
                            if (navController.currentDestination?.hasRoute<AppRoute.MapFilters>() == true) {
                                navController.popBackStack()
                            }
                        },
                        onApplied = {
                            if (navController.currentDestination?.hasRoute<AppRoute.MapFilters>() == true) {
                                mapModel.handleEvent(MapViewEvent.OnFilterChanged(it))
                                navController.popBackStack()
                            }
                        },
                    )
                },
                pointDetails = { route ->
                    val scopeId = (sessionStatus as? SessionStatus.Active)?.scopeId
                    val detailModel = viewModel(key = "detail/" + route.pointId + "/" + (scopeId ?: "guest")) {
                        PointDetailViewModel(route.pointId, route.topicId, scopeId, route.offerAddTopic, pointDetails, connectivity)
                    }
                    fun isCurrentDetail(): Boolean {
                        val entry = navController.currentBackStackEntry
                        return entry?.destination?.hasRoute<AppRoute.PointDetails>() == true &&
                            entry.toRoute<AppRoute.PointDetails>() == route &&
                            (session.state.value as? SessionStatus.Active)?.scopeId == scopeId
                    }
                    LaunchedEffect(backStackEntry, changedPoint, detailModel) {
                        if (isCurrentDetail() && changedPoint?.pointId == route.pointId) {
                            changedPoint = null
                            detailModel.handleEvent(PointDetailEvent.OnRetry)
                        }
                    }
                    LaunchedEffect(detailModel, runtime) {
                        runtime.screenRefreshes.collect {
                            if (isCurrentDetail()) detailModel.handleEvent(PointDetailEvent.OnRetry)
                        }
                    }
                    PointDetailScreen(
                        viewModel = detailModel,
                        onBack = { if (isCurrentDetail()) navController.popBackStack() },
                        onRequireJoin = { pointId, topicId, _ ->
                            if (isCurrentDetail()) request(PendingProtectedIntent.OpenTopic(pointId, topicId))
                        },
                        onRequireAddTopic = { if (isCurrentDetail()) request(PendingProtectedIntent.AddTopic(it)) },
                        onOpenChat = { pointId, topicId, chatId ->
                            if (isCurrentDetail()) openChat(pointId, topicId, chatId)
                        },
                        onPointChanged = { pointId, isGone ->
                            mapModel.handleEvent(MapViewEvent.OnPointChanged(pointId, isGone))
                            if (isGone) {
                                if (isCurrentDetail() && (route.topicId != null || route.offerAddTopic)) {
                                    navController.popBackStack<AppRoute.Map>(inclusive = false)
                                }
                                snackbar.show(AppSnackbarMessage(++snackbarMessageId, goneMessage))
                            }
                        },
                    )
                },
                topicChat = { route ->
                    fun isCurrentChat(): Boolean {
                        val entry = navController.currentBackStackEntry
                        return entry?.destination?.hasRoute<AppRoute.TopicChat>() == true &&
                            entry.toRoute<AppRoute.TopicChat>() == route
                    }
                    if (route.isMember && (sessionStatus as? SessionStatus.Active)?.scopeId == route.scopeId) {
                        val meetingModel = viewModel(key = "meetings/" + route.scopeId + "/" + route.chatId + "/" + route.proposalId) {
                            MeetingViewModel(route.scopeId, route.chatId, session, chatHistory, meetings, route.proposalId)
                        }
                        val chatModel = viewModel(key = "chat/" + route.scopeId + "/" + route.chatId) {
                            TopicChatViewModel(
                                route.scopeId, route.pointId, route.topicId, route.chatId, session, chatHistory,
                                pointDetails, ChatReadCursor(route.scopeId, route.chatId, chatList), chatWriter,
                                { chatRealtime.events(route.scopeId, route.chatId) }, connectivity,
                                runtime::requestChatListRefresh,
                                meetingModel::onRealtimeChange,
                                offlineCache,
                            )
                        }
                        fun onMembershipChanged(result: LeaveTopicResult) {
                            if (!isCurrentChat() || session.state.value != SessionStatus.Active(route.scopeId)) return
                            changedPoint = result
                            listModel?.handleEvent(ChatListViewEvent.OnMembershipLost(result.chatId))
                            mapModel.handleEvent(MapViewEvent.OnPointChanged(result.pointId, result.isPointGone))
                        }
                        LaunchedEffect(chatModel, runtime) {
                            runtime.screenRefreshes.collect {
                                if (isCurrentChat()) chatModel.handleEvent(TopicChatViewEvent.OnRetry)
                            }
                        }
                        TopicChatScreen(
                            viewModel = chatModel,
                            onBack = {
                                if (isCurrentChat()) {
                                    if (changedPoint?.isPointGone == true && changedPoint?.chatId == route.chatId) {
                                        navController.popBackStack<AppRoute.Map>(inclusive = false)
                                    } else navController.popBackStack()
                                }
                            },
                            onLeft = { result ->
                                onMembershipChanged(result)
                                if (isCurrentChat() && session.state.value == SessionStatus.Active(route.scopeId)) {
                                    if (result.isPointGone) navController.popBackStack<AppRoute.Map>(inclusive = false)
                                    else navController.popBackStack()
                                }
                            },
                            onAccessLost = ::onMembershipChanged,
                            meetings = meetingModel,
                            loadVoterAvatar = remember(route.scopeId, meetingAvatarsForScope) {
                                meetingAvatarsForScope(route.scopeId)
                            },
                            reportContent = { target, onDismiss ->
                                val report = viewModel(key = "report/" + route.scopeId + "/" + route.chatId + "/" + target.userId) {
                                    ChatReportViewModel(target, route.chatId, route.scopeId, session, chatWriter, connectivity)
                                }
                                ChatReportDialog(target, report, onDismiss)
                            },
                        )
                    } else {
                        LaunchedEffect(route) {
                            if (isCurrentChat()) navController.popBackStack<AppRoute.Map>(inclusive = false)
                        }
                    }
                },
                protectedAuth = { flowId ->
                    if (continuation.isAuthOpen(flowId)) {
                        AuthNavHost(
                            session = session,
                            legalDocuments = legalDocuments,
                            nearbyMeetings = nearbyMeetings,
                            meetingContext = {
                                val map = mapModel.viewState.value
                                val fix = map.devicePosition?.takeIf { location.accessProblem() == null }
                                AuthSuccessMeetingContext(fix ?: map.camera.center, isUsingMapCenter = fix == null)
                            },
                            onCancel = {
                                if (continuation.cancelAuth(flowId)) navController.popBackStack()
                            },
                            onSucceeded = {
                                val active = session.state.value as? SessionStatus.Active
                                if (active != null && continuation.isAuthOpen(flowId)) {
                                    val transition = continuation.authSucceeded(flowId, active)
                                    navController.popBackStack()
                                    navigate(transition)
                                }
                            },
                        )
                    } else {
                        LaunchedEffect(flowId) {
                            val entry = navController.currentBackStackEntry
                            if (entry?.destination?.hasRoute<AppRoute.ProtectedAuth>() == true &&
                                entry.toRoute<AppRoute.ProtectedAuth>().flowId == flowId
                            ) {
                                navController.popBackStack<AppRoute.Map>(inclusive = false)
                            }
                        }
                    }
                },
                protectedTarget = {
                    val current = continuation.currentTarget
                    val intent = current?.intent as? PendingProtectedIntent.CreatePoint
                    val meeting = current?.intent as? PendingProtectedIntent.OpenChatTarget
                    if (current != null && meeting != null && sessionStatus == SessionStatus.Active(current.scopeId)) {
                        var retry by remember(current) { mutableLongStateOf(0L) }
                        var failed by remember(current) { mutableStateOf(false) }
                        ProtectedTargetPanel {
                            if (failed) {
                                ErrorState(
                                    stringResource(Res.string.protected_unavailable),
                                    isRetryEnabled = true,
                                    onRetry = { failed = false; retry++ },
                                    mode = ErrorMode.Fullscreen,
                                )
                            } else LoadingState(LoadingMode.Fullscreen, stringResource(Res.string.auth_restore))
                        }
                        LaunchedEffect(current, retry) {
                            val result = session.readProtected(current.scopeId) { chatHistory.detail(meeting.chatId, it) }
                            if (!isCurrentTarget(current) || session.state.value != SessionStatus.Active(current.scopeId)) {
                                return@LaunchedEffect
                            }
                            if (result is AuthResult.Failure) {
                                failed = true
                                return@LaunchedEffect
                            }
                            val detail = ((result as? AuthResult.Success)?.value as? ChatReadReply.Data)?.value
                            continuation.clearTarget()
                            navController.popBackStack()
                            if (detail != null && detail.id == meeting.chatId && detail.pointId == meeting.pointId) {
                                openChat(detail.pointId, detail.topicId, detail.id, meeting.proposalId)
                            } else {
                                snackbar.show(AppSnackbarMessage(++snackbarMessageId, goneMessage))
                            }
                        }
                    } else if (current != null && intent != null && (sessionStatus as? SessionStatus.Active)?.scopeId == current.scopeId) {
                        val createModel = viewModel {
                            CreatePointViewModel(intent.position, CreatePointUseCase(createPoints, session, current.scopeId))
                        }
                        CreatePointScreen(
                            viewModel = createModel,
                            onClose = {
                                if (isCurrentTarget(current)) {
                                    continuation.clearTarget()
                                    navController.popBackStack()
                                }
                            },
                            onCreated = { destination ->
                                if (isCurrentTarget(current) &&
                                    (session.state.value as? SessionStatus.Active)?.scopeId == current.scopeId
                                ) {
                                    continuation.clearTarget()
                                    mapModel.handleEvent(MapViewEvent.OnPointChanged(destination.pointId, isGone = false))
                                    navController.popBackStack<AppRoute.Map>(inclusive = false)
                                    openChat(destination.pointId, destination.topicId, destination.chatId)
                                }
                            },
                            onSessionExpired = {
                                if ((session.state.value as? SessionStatus.Active)?.scopeId != current.scopeId &&
                                    isCurrentTarget(current)
                                ) {
                                    continuation.clearTarget()
                                    navController.popBackStack<AppRoute.Map>(inclusive = false)
                                }
                            },
                        )
                    } else {
                        LaunchedEffect(sessionStatus) {
                            if (navController.currentDestination?.hasRoute<AppRoute.ProtectedTarget>() == true) {
                                navController.popBackStack<AppRoute.Map>(inclusive = false)
                            }
                        }
                    }
                },
                chats = {
                    val active = sessionStatus as? SessionStatus.Active
                    val openMap = {
                        if (navController.currentDestination?.hasRoute<AppRoute.Chats>() == true) {
                            eventHandler(AppRootViewEvent.OnTabSelected(MainTab.Map))
                        }
                    }
                    if (active == null || listModel == null) {
                        EmptyChatList(openMap)
                    } else {
                        ChatListScreen(
                            viewModel = listModel,
                            realtime = remember(chatRealtime, active.scopeId) {
                                { ids -> chatRealtime.events(active.scopeId, ids) }
                            },
                            onOpenChat = { row ->
                                if (session.state.value == active &&
                                    navController.currentDestination?.hasRoute<AppRoute.Chats>() == true
                                ) openChat(row.pointId, row.topicId, row.chatId)
                            },
                            onOpenMap = openMap,
                        )
                    }
                },
                notifications = { route ->
                    if (notificationModel == null) {
                        LaunchedEffect(sessionStatus) { navController.popBackStack() }
                    } else {
                        NotificationScreen(
                            notificationModel,
                            if (route.settings) NotificationMode.Settings else NotificationMode.Center,
                            permission,
                            onRequestPermission = {
                                when (permission) {
                                    PushPermission.Denied, PushPermission.Allowed -> pushRuntime?.openSettings()
                                    PushPermission.NotAsked -> pushRuntime?.requestPermission()
                                    else -> Unit
                                }
                            },
                            onBack = { navController.popBackStack() },
                            onOpenTarget = ::openNotification,
                        )
                    }
                },
            )
        },
    )
}
