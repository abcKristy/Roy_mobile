package com.example.roy.presentation.meetings

import java.time.DateTimeException
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.time.Instant

internal actual fun meetingLocalDate(instant: Instant): String =
    instant.inDeviceZone().toLocalDate().toString()

private val meetingDateLabelFormat = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.forLanguageTag("ru-RU"))

internal actual fun meetingLocalDateLabel(instant: Instant): String = meetingDateLabelFormat.format(instant.inDeviceZone())

internal actual fun meetingLocalClockTime(instant: Instant): String =
    instant.inDeviceZone().toLocalTime().toString().take(5)

private fun Instant.inDeviceZone() =
    java.time.Instant.ofEpochSecond(epochSeconds).atZone(ZoneId.systemDefault())

internal actual fun meetingLocalFields(instant: Instant): Pair<String, String> {
    val zone = ZoneId.systemDefault()
    var candidate = java.time.Instant.ofEpochSecond(instant.epochSeconds)
        .atZone(zone).plusHours(1).withMinute(0).withSecond(0)
    while (!candidate.toLocalDateTime().atZone(zone).toInstant().isAfter(java.time.Instant.ofEpochSecond(instant.epochSeconds))) {
        candidate = candidate.plusHours(1)
    }
    return candidate.toLocalDate().toString() to candidate.toLocalTime().toString()
}

internal actual fun parsePlatformMeetingLocalTime(date: String, time: String): Instant? = try {
    val local = LocalDateTime.of(LocalDate.parse(date), LocalTime.parse(time))
    val offset = ZoneId.systemDefault().rules.getValidOffsets(local).firstOrNull()
    offset?.let { Instant.fromEpochSeconds(local.toEpochSecond(it)) }
} catch (_: DateTimeException) {
    null
}
