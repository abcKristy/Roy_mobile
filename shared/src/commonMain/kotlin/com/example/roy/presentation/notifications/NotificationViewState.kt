package com.example.roy.presentation.notifications

import com.example.roy.domain.notifications.NotificationChannel
import com.example.roy.domain.notifications.NotificationEntry
import com.example.roy.domain.notifications.NotificationSettings

internal data class NotificationViewState(
    val settings: NotificationSettings? = null,
    val unreadCount: Long? = null,
    val items: List<NotificationEntry> = emptyList(),
    val filter: NotificationFilter = NotificationFilter.All,
    val nextCursor: String? = null,
    val isOnline: Boolean = false,
    val isSettingsLoading: Boolean = true,
    val isCenterLoading: Boolean = true,
    val isLoadingMore: Boolean = false,
    val saving: NotificationChannel? = null,
    val settingsIssue: NotificationIssue? = null,
    val centerIssue: NotificationIssue? = null,
    val isPermissionBannerDismissed: Boolean = false,
    val draftSettings: NotificationSettings? = null,
    val isSettingsSaved: Boolean = false,
) {
    val hasSettingsChanges: Boolean
        get() = settings != null && draftSettings?.copy(revision = settings.revision)?.let { it != settings } == true

    val visibleItems: List<NotificationEntry>
        get() = if (filter == NotificationFilter.All) items else items.filter { it.category() == filter }
}

internal enum class NotificationFilter { All, Reminders, Personal, Additional }

internal fun NotificationEntry.category(): NotificationFilter = when (kind) {
    "nearby_meeting", "reminder_1h" -> NotificationFilter.Reminders
    "chat_message" -> NotificationFilter.Personal
    else -> NotificationFilter.Additional
}
