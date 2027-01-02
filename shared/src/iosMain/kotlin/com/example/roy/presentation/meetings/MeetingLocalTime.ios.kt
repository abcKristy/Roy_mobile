package com.example.roy.presentation.meetings

import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant
import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSLocale
import platform.Foundation.NSTimeZone
import platform.Foundation.localTimeZone

private val appleEpoch = Instant.parse("2001-01-01T00:00:00Z")

internal actual fun meetingLocalDate(instant: Instant): String =
    formatter("yyyy-MM-dd").stringFromDate(instant.toNSDate())

internal actual fun meetingLocalDateLabel(instant: Instant): String =
    formatter("d MMM yyyy", localeIdentifier = "ru_RU").stringFromDate(instant.toNSDate())

internal actual fun meetingLocalClockTime(instant: Instant): String = formatter("HH:mm").stringFromDate(instant.toNSDate())

private fun Instant.toNSDate() = NSDate(timeIntervalSinceReferenceDate = (this - appleEpoch).inWholeSeconds.toDouble())

internal actual fun meetingLocalFields(instant: Instant): Pair<String, String> {
    val date = (instant + 1.hours).toNSDate()
    return formatter("yyyy-MM-dd").stringFromDate(date) to formatter("HH':00'").stringFromDate(date)
}

internal actual fun parsePlatformMeetingLocalTime(date: String, time: String): Instant? {
    val input = "$date $time"
    val formatter = formatter("yyyy-MM-dd HH:mm")
    val parsed = formatter.dateFromString(input) ?: return null
    if (formatter.stringFromDate(parsed) != input) return null
    return Instant.fromEpochSeconds(appleEpoch.epochSeconds + parsed.timeIntervalSinceReferenceDate.toLong())
}

private fun formatter(pattern: String, localeIdentifier: String = "en_US_POSIX") = NSDateFormatter().apply {
    locale = NSLocale(localeIdentifier = localeIdentifier)
    timeZone = NSTimeZone.localTimeZone
    dateFormat = pattern
    lenient = false
}
