package com.example.roy.presentation.meetings

import kotlin.time.Instant

internal expect fun meetingLocalFields(instant: Instant): Pair<String, String>
internal expect fun meetingLocalDate(instant: Instant): String
internal expect fun meetingLocalDateLabel(instant: Instant): String
internal expect fun meetingLocalClockTime(instant: Instant): String
internal expect fun parsePlatformMeetingLocalTime(date: String, time: String): Instant?

private val meetingDateFormat = Regex("[0-9]{4}-[0-9]{2}-[0-9]{2}")
private val meetingTimeFormat = Regex("[0-9]{2}:[0-9]{2}")

internal fun isMeetingCalendarDate(date: String): Boolean {
    if (!meetingDateFormat.matches(date)) return false
    val year = date.substring(0, 4).toInt()
    val month = date.substring(5, 7).toInt()
    val day = date.substring(8, 10).toInt()
    if (year == 0 || month !in 1..12) return false
    val daysInMonth = when (month) {
        4, 6, 9, 11 -> 30
        2 -> if (year % 400 == 0 || year % 4 == 0 && year % 100 != 0) 29 else 28
        else -> 31
    }
    return day in 1..daysInMonth
}

internal fun isMeetingClockTime(time: String): Boolean =
    meetingTimeFormat.matches(time) && time.substring(0, 2).toInt() in 0..23 && time.substring(3).toInt() in 0..59

internal fun parseMeetingLocalTime(date: String, time: String): Instant? =
    if (meetingDateFormat.matches(date) && meetingTimeFormat.matches(time)) parsePlatformMeetingLocalTime(date, time)
    else null
