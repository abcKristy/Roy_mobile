package com.example.roy.presentation.core

import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import kotlin.time.Instant

internal actual fun formatLocalDateTime(instant: Instant): String =
    DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
        .withLocale(Locale.forLanguageTag("ru-RU"))
        .format(instant.atLocalZone())

internal actual fun formatLocalTime(instant: Instant): String =
    DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)
        .withLocale(Locale.forLanguageTag("ru-RU"))
        .format(instant.atLocalZone())

private fun Instant.atLocalZone() =
    java.time.Instant.ofEpochSecond(epochSeconds, nanosecondsOfSecond.toLong()).atZone(ZoneId.systemDefault())
