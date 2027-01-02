package com.example.roy.presentation.core

import kotlin.time.Instant
import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSDateFormatterMediumStyle
import platform.Foundation.NSDateFormatterNoStyle
import platform.Foundation.NSDateFormatterShortStyle
import platform.Foundation.NSLocale

private val AppleReferenceDate = Instant.parse("2001-01-01T00:00:00Z")

internal actual fun formatLocalDateTime(instant: Instant): String = formatLocal(instant, includeDate = true)

internal actual fun formatLocalTime(instant: Instant): String = formatLocal(instant, includeDate = false)

private fun formatLocal(instant: Instant, includeDate: Boolean): String {
    val referenceSeconds = (instant - AppleReferenceDate).inWholeMilliseconds / 1000.0
    val date = NSDate(timeIntervalSinceReferenceDate = referenceSeconds)
    return NSDateFormatter().apply {
        locale = NSLocale(localeIdentifier = "ru_RU")
        dateStyle = if (includeDate) NSDateFormatterMediumStyle else NSDateFormatterNoStyle
        timeStyle = NSDateFormatterShortStyle
    }.stringFromDate(date)
}
