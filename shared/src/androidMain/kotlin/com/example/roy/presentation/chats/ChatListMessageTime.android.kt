package com.example.roy.presentation.chats

import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import kotlin.time.Instant

internal actual fun formatChatListMessageTime(instant: Instant, now: Instant): String {
    val zone = ZoneId.systemDefault()
    val message = java.time.Instant.ofEpochSecond(instant.epochSeconds, instant.nanosecondsOfSecond.toLong()).atZone(zone)
    val today = java.time.Instant.ofEpochSecond(now.epochSeconds).atZone(zone).toLocalDate()
    val formatter = if (message.toLocalDate() == today) DateTimeFormatter.ofPattern("HH:mm")
        else DateTimeFormatter.ofLocalizedDate(FormatStyle.SHORT)
    return formatter.withLocale(Locale.forLanguageTag("ru-RU")).format(message)
}
