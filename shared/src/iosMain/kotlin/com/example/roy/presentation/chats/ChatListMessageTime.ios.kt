package com.example.roy.presentation.chats

import kotlin.time.Instant
import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSDateFormatterShortStyle
import platform.Foundation.NSLocale
import platform.Foundation.NSTimeZone
import platform.Foundation.localTimeZone

private val chatListAppleEpoch = Instant.parse("2001-01-01T00:00:00Z")

internal actual fun formatChatListMessageTime(instant: Instant, now: Instant): String {
    fun date(value: Instant) = NSDate(timeIntervalSinceReferenceDate = (value - chatListAppleEpoch).inWholeMilliseconds / 1000.0)
    val formatter = NSDateFormatter().apply {
        locale = NSLocale(localeIdentifier = "ru_RU")
        timeZone = NSTimeZone.localTimeZone
        dateFormat = "yyyy-MM-dd"
    }
    val messageDate = date(instant)
    val isToday = formatter.stringFromDate(messageDate) == formatter.stringFromDate(date(now))
    if (isToday) formatter.dateFormat = "HH:mm" else formatter.dateStyle = NSDateFormatterShortStyle
    return formatter.stringFromDate(messageDate)
}
