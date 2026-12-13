package com.example.roy.presentation.notifications

import androidx.lifecycle.viewModelScope
import com.example.roy.domain.auth.AuthErrorCode
import com.example.roy.domain.auth.AuthResult
import com.example.roy.domain.auth.SessionCoordinator
import com.example.roy.domain.auth.SessionStatus
import com.example.roy.domain.map.Position
import com.example.roy.domain.notifications.NotificationChannel
import com.example.roy.domain.notifications.NotificationEntry
import com.example.roy.domain.notifications.NotificationRepository
import com.example.roy.domain.notifications.NotificationSettings
import com.example.roy.domain.notifications.NotificationSettingsWrite
import com.example.roy.presentation.core.BaseViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

internal enum class NotificationMode { Settings, Center }
internal enum class NotificationIssue { Offline, Conflict, InvalidCursor, Unavailable, TargetUnavailable }

internal class NotificationViewModel(
    private val scopeId: Long,
    private val session: SessionCoordinator,
    private val repository: NotificationRepository,
    connectivity: Flow<Boolean>,
) : BaseViewModel<NotificationViewState, NotificationEvent, NotificationAction>(NotificationViewState()) {
    private var settingsJob: Job? = null
    private var centerJob: Job? = null
    private var unreadJob: Job? = null
    private var unreadInvalidated = false
    private var locationDebounce: Job? = null
    private var locationWrite: Job? = null
    private var pendingLocation: Position? = null
    private var lastLocation: Position? = null
    private val reading = mutableSetOf<String>()
    private var centerVisible = false
    private var centerInvalidated = false
    private var settingsSaveGeneration = 0L

    init {
        viewModelScope.launch {
            session.state.collect { if (!current()) clear() }
        }
        viewModelScope.launch {
            connectivity.collect { isOnline ->
                if (!current()) return@collect
                val wasOnline = viewState.value.isOnline
                updateState { it.copy(isOnline = isOnline) }
                if (!isOnline) {
                    locationDebounce?.cancel()
                    pendingLocation = null
                    unreadJob?.cancel()
                    unreadJob = null
                    updateState { it.copy(
                        isSettingsLoading = false, isCenterLoading = false, isLoadingMore = false,
                        settingsIssue = NotificationIssue.Offline, centerIssue = NotificationIssue.Offline,
                    ) }
                } else if (!wasOnline) {
                    loadSettings()
                    refreshUnreadCount()
                    if (centerVisible) loadCenter()
                }
            }
        }
    }

    override fun handleEvent(event: NotificationEvent) {
        when (event) {
            NotificationEvent.OnUnreadRefresh -> refreshUnreadCount()
            NotificationEvent.OnInvalidated -> invalidateCenter()
            is NotificationEvent.OnRefresh -> onRefresh(event)
            is NotificationEvent.OnChange -> onChange(event.channel, event.enabled)
            is NotificationEvent.OnOpen -> onOpen(event.entryId)
            is NotificationEvent.OnFilter -> onFilter(event.filter)
            NotificationEvent.OnSave -> onSave()
            NotificationEvent.OnDone -> onDone()
            NotificationEvent.OnMore -> onMore()
            NotificationEvent.OnBack -> onBack()
            NotificationEvent.OnRequestPermission -> onRequestPermission()
            is NotificationEvent.OnDismissPermission -> onDismissPermission(event)
        }
    }

    private fun onRefresh(event: NotificationEvent.OnRefresh) {
        refreshUnreadCount()
        when (event.mode) {
            NotificationMode.Settings -> loadSettings()
            NotificationMode.Center -> loadCenter()
        }
    }

    private fun onFilter(filter: NotificationFilter) {
        updateState { it.copy(filter = filter) }
    }

    private fun onMore() {
        viewState.value.nextCursor?.let(::loadCenter)
    }

    private fun onBack() {
        settingsSaveGeneration++
        updateState { it.copy(draftSettings = it.settings, isSettingsSaved = false) }
        viewModelScope.launch { sendAction(NotificationAction.Back) }
    }

    private fun onDone() {
        if (viewState.value.isSettingsSaved) onBack()
    }

    private fun onRequestPermission() {
        viewModelScope.launch {
            if (current()) sendAction(NotificationAction.RequestPermission)
        }
    }

    private fun onDismissPermission(event: NotificationEvent.OnDismissPermission) {
        updateState { it.copy(isPermissionBannerDismissed = event.dismissed) }
    }

    fun setCenterVisible(visible: Boolean) {
        centerVisible = visible
    }

    private fun invalidateCenter() {
        refreshUnreadCount()
        if (centerVisible) {
            centerInvalidated = true
            loadCenter()
        }
    }

    private fun markRead(id: String) {
        if (!current() || !viewState.value.isOnline || viewState.value.items.any { it.id == id && it.readAt != null }) return
        if (!reading.add(id)) return
        viewModelScope.launch {
            try {
                val result = confirmNotification(id)
                if (result is AuthResult.Failure && current()) {
                    updateState { it.copy(centerIssue = issue(result.error.code)) }
                }
            } finally {
                reading.remove(id)
            }
        }
    }

    suspend fun confirmNotification(id: String): AuthResult<NotificationEntry> {
        val result = session.mutateProtected(scopeId) { repository.markRead(id, it) }
        currentCoroutineContext().ensureActive()
        if (result is AuthResult.Success && current()) {
            updateState { state -> state.copy(items = state.items.map { if (it.id == id) result.value else it }) }
            refreshUnreadCount()
        }
        return result
    }

    fun onViewportSettled(position: Position) {
        locationDebounce?.cancel()
        pendingLocation = null
        if (!canSendLocation() || lastLocation == position) return
        locationDebounce = viewModelScope.launch {
            delay(500)
            if (!canSendLocation()) return@launch
            pendingLocation = position
            writeLocation()
        }
    }

    private fun writeLocation() {
        if (locationWrite?.isActive == true) return
        locationWrite = viewModelScope.launch {
            while (canSendLocation()) {
                val position = pendingLocation ?: break
                pendingLocation = null
                if (position == lastLocation) continue
                val result = session.mutateProtected(scopeId) { repository.setLocation(position.latitude, position.longitude, it) }
                if (result is AuthResult.Success && canSendLocation()) lastLocation = position
            }
        }
    }

    private fun canSendLocation() = current() && viewState.value.isOnline &&
        viewState.value.settings?.let { it.extraPushEnabled || it.extraInAppEnabled } == true

    private fun current() = session.state.value == SessionStatus.Active(scopeId)

    private fun clear() {
        settingsSaveGeneration++
        settingsJob?.cancel()
        centerJob?.cancel()
        unreadJob?.cancel()
        unreadJob = null
        unreadInvalidated = false
        locationDebounce?.cancel()
        locationWrite?.cancel()
        pendingLocation = null
        lastLocation = null
        centerInvalidated = false
        updateState { NotificationViewState() }
    }

    /** Coalesce signals and discard a snapshot invalidated while its request was in flight. */
    private fun refreshUnreadCount() {
        if (!current() || !viewState.value.isOnline) return
        unreadInvalidated = true
        if (unreadJob?.isActive == true) return
        unreadJob = viewModelScope.launch {
            do {
                unreadInvalidated = false
                val result = session.readProtected(scopeId, repository::unreadCount)
                currentCoroutineContext().ensureActive()
                if (!current()) return@launch
                if (!unreadInvalidated) updateState { it.copy(
                    unreadCount = (result as? AuthResult.Success)?.value,
                ) }
            } while (unreadInvalidated && current() && viewState.value.isOnline)
        }
    }

    private fun loadSettings() {
        if (!current() || settingsJob?.isActive == true) return
        if (!viewState.value.isOnline) {
            updateState { it.copy(isSettingsLoading = false, settingsIssue = NotificationIssue.Offline) }
            return
        }
        updateState { it.copy(isSettingsLoading = true) }
        settingsJob = viewModelScope.launch { readSettings() }
    }

    private suspend fun readSettings(conflict: Boolean = false) {
        val result = session.readProtected(scopeId) { repository.settings(it) }
        currentCoroutineContext().ensureActive()
        if (!current()) return
        when (result) {
            is AuthResult.Success -> {
                applySettings(result.value, preserveDraft = !conflict)
                updateState { state -> state.copy(
                    isSettingsLoading = false,
                    settingsIssue = when {
                        conflict -> NotificationIssue.Conflict
                        !state.isOnline -> NotificationIssue.Offline
                        else -> null
                    },
                ) }
            }
            is AuthResult.Failure -> updateState { it.copy(
                isSettingsLoading = false,
                settingsIssue = if (conflict) NotificationIssue.Conflict else issue(result.error.code),
            ) }
        }
    }

    private fun applySettings(settings: NotificationSettings, preserveDraft: Boolean = false) {
        updateState { state -> state.copy(
            settings = settings,
            draftSettings = if (preserveDraft && state.hasSettingsChanges) state.draftSettings else settings,
        ) }
        if (!settings.extraPushEnabled && !settings.extraInAppEnabled) {
            locationDebounce?.cancel()
            pendingLocation = null
            lastLocation = null
        }
    }

    private fun onChange(channel: NotificationChannel, enabled: Boolean) {
        val state = viewState.value
        val old = state.draftSettings ?: state.settings ?: return
        if (!current() || !state.isOnline || settingsJob?.isActive == true || state.isSettingsSaved) return
        val proposed = when (channel) {
            NotificationChannel.RemindersPush -> old.copy(remindersPushEnabled = enabled)
            NotificationChannel.PersonalPush -> old.copy(personalPushEnabled = enabled)
            NotificationChannel.NearbyPush -> old.copy(extraPushEnabled = enabled)
            NotificationChannel.NearbyInApp -> old.copy(extraInAppEnabled = enabled)
        }
        if (proposed == old) return
        updateState { it.copy(draftSettings = proposed, settingsIssue = null) }
    }

    private fun onSave() {
        val state = viewState.value
        val proposed = state.draftSettings ?: state.settings ?: return
        if (!current() || !state.isOnline || settingsJob?.isActive == true || state.isSettingsSaved) return
        val generation = settingsSaveGeneration
        val channel = when {
            proposed.remindersPushEnabled != state.settings?.remindersPushEnabled -> NotificationChannel.RemindersPush
            proposed.personalPushEnabled != state.settings?.personalPushEnabled -> NotificationChannel.PersonalPush
            proposed.extraPushEnabled != state.settings?.extraPushEnabled -> NotificationChannel.NearbyPush
            else -> NotificationChannel.NearbyInApp
        }
        updateState { it.copy(saving = channel, settingsIssue = null) }
        settingsJob = viewModelScope.launch {
            try {
                val result = session.mutateProtected(scopeId) { repository.update(proposed, it) }
                currentCoroutineContext().ensureActive()
                if (!current()) return@launch
                when (result) {
                    is AuthResult.Success -> when (val write = result.value) {
                        is NotificationSettingsWrite.Saved -> {
                            applySettings(write.value)
                            updateState { savedState -> savedState.copy(
                                isSettingsSaved = generation == settingsSaveGeneration,
                                settingsIssue = NotificationIssue.Offline.takeUnless { savedState.isOnline },
                            ) }
                        }
                        is NotificationSettingsWrite.Conflict -> {
                            write.current?.let { applySettings(it) }
                            readSettings(conflict = true)
                        }
                    }
                    is AuthResult.Failure -> updateState { it.copy(settingsIssue = issue(result.error.code)) }
                }
            } finally {
                if (current()) updateState { it.copy(saving = null) }
            }
        }
    }

    private fun loadCenter(cursor: String? = null) {
        if (!current() || centerJob?.isActive == true) return
        if (!viewState.value.isOnline) {
            updateState { it.copy(isCenterLoading = false, centerIssue = NotificationIssue.Offline) }
            return
        }
        centerJob = viewModelScope.launch {
            var pageCursor = cursor
            do {
                centerInvalidated = false
                readCenter(pageCursor)
                pageCursor = null
            } while (centerInvalidated && current() && centerVisible && viewState.value.isOnline)
        }
    }

    private suspend fun readCenter(cursor: String?) {
        updateState { it.copy(isCenterLoading = cursor == null, isLoadingMore = cursor != null, centerIssue = null) }
        val result = session.readProtected(scopeId) { repository.list(cursor, it) }
        currentCoroutineContext().ensureActive()
        if (!current()) return
        updateState { state ->
            val loaded = state.copy(isCenterLoading = false, isLoadingMore = false)
            when (result) {
                is AuthResult.Success -> {
                    val currentItems = state.items.associateBy(NotificationEntry::id)
                    val page = result.value.items.map { entry ->
                        currentItems[entry.id]?.takeIf { it.readAt != null && entry.readAt == null } ?: entry
                    }
                    val olderPage = page.associateBy(NotificationEntry::id)
                    loaded.copy(
                        items = if (cursor == null) page.distinctBy(NotificationEntry::id) else
                            (state.items.map { olderPage[it.id] ?: it } + page).distinctBy(NotificationEntry::id),
                        nextCursor = result.value.nextCursor,
                        centerIssue = NotificationIssue.Offline.takeUnless { state.isOnline },
                    )
                }
                is AuthResult.Failure -> if (cursor != null && result.error.code == AuthErrorCode.InvalidField) {
                    loaded.copy(nextCursor = null, centerIssue = NotificationIssue.InvalidCursor)
                } else loaded.copy(centerIssue = issue(result.error.code))
            }
        }
    }

    private fun onOpen(id: String) {
        if (!current() || !viewState.value.isOnline) return
        val entry = viewState.value.items.firstOrNull { it.id == id } ?: return
        markRead(id)
        val target = entry.target
        if (target == null) {
            updateState { it.copy(centerIssue = NotificationIssue.TargetUnavailable) }
            return
        }
        viewModelScope.launch { if (current()) sendAction(NotificationAction.Open(target)) }
    }

    private fun issue(error: AuthErrorCode): NotificationIssue =
        if (error == AuthErrorCode.Network) NotificationIssue.Offline else NotificationIssue.Unavailable
}
