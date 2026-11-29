package com.example.roy.presentation.auth

import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSLocale

internal actual fun currentBirthDate(): BirthDate {
    val parts = NSDateFormatter().apply {
        locale = NSLocale(localeIdentifier = "en_US_POSIX")
        dateFormat = "yyyy-MM-dd"
    }.stringFromDate(NSDate()).split('-').map(String::toInt)
    return BirthDate(parts[0], parts[1], parts[2])
}
