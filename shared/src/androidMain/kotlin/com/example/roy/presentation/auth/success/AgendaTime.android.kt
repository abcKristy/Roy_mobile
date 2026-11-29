package com.example.roy.presentation.auth.success

import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.time.Instant

internal actual fun formatAgendaTime(instant: Instant, now: Instant, todayLabel: String, tomorrowLabel: String): String {
    val zone = ZoneId.systemDefault()
    val local = java.time.Instant.ofEpochSecond(instant.epochSeconds).atZone(zone)
    val today = java.time.Instant.ofEpochSecond(now.epochSeconds).atZone(zone).toLocalDate()
    val day = when (local.toLocalDate()) {
        today -> todayLabel
        today.plusDays(1) -> tomorrowLabel
        else -> local.format(DateTimeFormatter.ofPattern(
            if (local.year == today.year) "d MMM" else "d MMM yyyy", Locale.forLanguageTag("ru-RU")
        ))
    }
    return "$day, ${local.format(DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT))}"
}
