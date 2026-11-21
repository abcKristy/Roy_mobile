package com.example.roy.presentation.notifications

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.roy.domain.notifications.NotificationEntry
import com.example.roy.domain.notifications.NotificationSettings
import com.example.roy.domain.notifications.PushPermission
import com.example.roy.presentation.components.preview.RoyPreviewSurface as RoyTheme
import kotlin.time.Instant

@Preview(name = "Настройки уведомлений — светлая тема")
@Composable
private fun NotificationSettingsPreview() {
    RoyTheme(darkTheme = false) {
        NotificationView(
            NotificationMode.Settings,
            NotificationViewState(NotificationSettings(true, true, false, true, 1), isOnline = true, isSettingsLoading = false),
            PushPermission.NotAsked,
            eventHandler = {},
        )
    }
}

@Preview(name = "Центр уведомлений — тёмная тема")
@Composable
private fun NotificationCenterPreview() {
    val entry = NotificationEntry(
        "preview", "reminder_1h", "Напоминание о встрече", "Бег в городском парке",
        null, Instant.parse("2026-11-15T11:00:00Z"), null,
    )
    RoyTheme(darkTheme = true) {
        NotificationView(
            NotificationMode.Center, NotificationViewState(items = listOf(entry), isOnline = true, isCenterLoading = false),
            PushPermission.Allowed,
            eventHandler = {},
        )
    }
}

@Preview(name = "Notification settings dark")
@Composable
private fun NotificationSettingsPreviewPaired() {
    RoyTheme(darkTheme = true) {
        NotificationView(
            NotificationMode.Settings,
            NotificationViewState(NotificationSettings(true, true, false, true, 1), isOnline = true, isSettingsLoading = false),
            PushPermission.NotAsked,
            eventHandler = {},
        )
    }
}

@Preview(name = "Notification center light")
@Composable
private fun NotificationCenterPreviewPaired() {
    val entry = NotificationEntry(
        "preview", "reminder_1h", "Напоминание о встрече", "Бег в городском парке",
        null, Instant.parse("2026-11-15T11:00:00Z"), null,
    )
    RoyTheme(darkTheme = false) {
        NotificationView(
            NotificationMode.Center, NotificationViewState(items = listOf(entry), isOnline = true, isCenterLoading = false),
            PushPermission.Allowed,
            eventHandler = {},
        )
    }
}

@Preview(name = "Empty notifications light")
@Composable
private fun EmptyNotificationsLightPreview() {
    RoyTheme(darkTheme = false) {
        NotificationView(NotificationMode.Center,
            NotificationViewState(isCenterLoading = false), PushPermission.Allowed, {})
    }
}

@Preview(name = "Empty notifications dark")
@Composable
private fun EmptyNotificationsDarkPreview() {
    RoyTheme(darkTheme = true) {
        NotificationView(NotificationMode.Center,
            NotificationViewState(isCenterLoading = false), PushPermission.Allowed, {})
    }
}

@Preview(name = "Недоступная цель — светлая тема")
@Composable
private fun NotificationTargetUnavailableLightPreview() {
    NotificationTargetUnavailablePreview(darkTheme = false)
}

@Preview(name = "Недоступная цель — компактный, крупный шрифт", widthDp = 320, heightDp = 640, fontScale = 2f)
@Composable
private fun NotificationTargetUnavailableDarkPreview() {
    NotificationTargetUnavailablePreview(darkTheme = true)
}

@Composable
private fun NotificationTargetUnavailablePreview(darkTheme: Boolean) {
    RoyTheme(darkTheme = darkTheme) {
        NotificationView(
            mode = NotificationMode.Center,
            viewState = NotificationViewState(
                items = List(30) { index ->
                    NotificationEntry(
                        "preview-$index", "reminder_1h", "Напоминание о встрече", "Бег в городском парке",
                        null, Instant.parse("2026-11-15T11:00:00Z"), null,
                    )
                },
                isOnline = true,
                isCenterLoading = false,
                centerIssue = NotificationIssue.TargetUnavailable,
            ),
            permission = PushPermission.Allowed,
            eventHandler = {},
        )
    }
}
