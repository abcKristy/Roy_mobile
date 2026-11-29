package com.example.roy.presentation.auth.success

import kotlin.time.Instant
import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarUnitDay
import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSLocale

private val appleEpoch = Instant.parse("2001-01-01T00:00:00Z")

internal actual fun formatAgendaTime(instant: Instant, now: Instant, todayLabel: String, tomorrowLabel: String): String {
    val date = NSDate(timeIntervalSinceReferenceDate = (instant - appleEpoch).inWholeSeconds.toDouble())
    val current = NSDate(timeIntervalSinceReferenceDate = (now - appleEpoch).inWholeSeconds.toDouble())
    val calendar = NSCalendar.currentCalendar
    val start = calendar.startOfDayForDate(current)
    val target = calendar.startOfDayForDate(date)
    val days = calendar.components(NSCalendarUnitDay, fromDate = start, toDate = target, options = 0u).day
    val formatter = NSDateFormatter().apply { locale = NSLocale(localeIdentifier = "ru_RU"); dateFormat = "yyyy" }
    val sameYear = formatter.stringFromDate(current) == formatter.stringFromDate(date)
    val day = when (days) {
        0L -> todayLabel
        1L -> tomorrowLabel
        else -> {
            formatter.dateFormat = if (sameYear) "d MMM" else "d MMM yyyy"
            formatter.stringFromDate(date)
        }
    }
    formatter.dateFormat = "HH:mm"
    return "$day, ${formatter.stringFromDate(date)}"
}
