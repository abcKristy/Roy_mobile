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

@Preview(name = "Центр уведомлений — макет", widthDp = 412, heightDp = 859)
@Composable
private fun NotificationDesignLightPreview() { NotificationDesignPreview(false) }

@Preview(name = "Центр уведомлений — макет, тёмная тема", widthDp = 412, heightDp = 859)
@Composable
private fun NotificationDesignDarkPreview() { NotificationDesignPreview(true) }

@Preview(name = "Категория без уведомлений", widthDp = 320, heightDp = 640, fontScale = 2f)
@Composable
private fun NotificationCategoryEmptyPreview() {
    RoyTheme(darkTheme = false) {
        NotificationCenterView(notificationDesignState().copy(filter = NotificationFilter.Personal,
            items = notificationDesignState().items.filter { it.kind != "chat_message" }), {})
    }
}

@Preview(name = "Уведомления — крупный шрифт", widthDp = 320, heightDp = 640, fontScale = 2f)
@Composable
private fun NotificationDesignLargeTextPreview() { NotificationDesignPreview(false) }

@Composable
private fun NotificationDesignPreview(darkTheme: Boolean) {
    RoyTheme(darkTheme = darkTheme) { NotificationCenterView(notificationDesignState(), {}) }
}

private fun notificationDesignState(): NotificationViewState {
    val now = kotlin.time.Clock.System.now()
    return NotificationViewState(
        items = listOf(
            NotificationEntry("nearby", "nearby_meeting", "Встреча рядом", "Баскетбол вечером · Петровский парк · 180 м",
                null, now - kotlin.time.Duration.parse("5m"), null),
            NotificationEntry("message", "chat_message", "Максим написал", "«Мяч беру» · Футбол 5×5",
                null, now - kotlin.time.Duration.parse("20m"), null),
            NotificationEntry("reminder", "reminder_1h", "До встречи 1 час", "Парк Ходынское поле · Сегодня 18:30",
                null, now - kotlin.time.Duration.parse("1h"), null),
            NotificationEntry("participant", "proposal_ready", "Новый участник", "Лера вступила в чат «Пробежка 5 км»",
                null, now - kotlin.time.Duration.parse("2h"), now),
        ),
        isOnline = true, isCenterLoading = false,
    )
}

@Preview(name = "Каналы уведомлений — светлая тема", widthDp = 412, heightDp = 807)
@Composable
private fun NotificationChannelsLightPreview() { NotificationSettingsDesignPreview(false, false) }

@Preview(name = "Каналы уведомлений — тёмная тема", widthDp = 412, heightDp = 807)
@Composable
private fun NotificationChannelsDarkPreview() { NotificationSettingsDesignPreview(true, false) }

@Preview(name = "Настройки сохранены — светлая тема", widthDp = 412, heightDp = 807)
@Composable
private fun NotificationSavedLightPreview() { NotificationSettingsDesignPreview(false, true) }

@Preview(name = "Настройки сохранены — тёмная тема", widthDp = 412, heightDp = 807)
@Composable
private fun NotificationSavedDarkPreview() { NotificationSettingsDesignPreview(true, true) }

@Composable
private fun NotificationSettingsDesignPreview(darkTheme: Boolean, saved: Boolean) {
    RoyTheme(darkTheme = darkTheme) {
        NotificationView(
            NotificationMode.Settings,
            NotificationViewState(
                settings = NotificationSettings(true, false, true, true, 1),
                isOnline = true,
                isSettingsLoading = false,
                isSettingsSaved = saved,
            ),
            PushPermission.Allowed,
            eventHandler = {},
        )
    }
}
