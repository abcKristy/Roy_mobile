package com.example.roy.presentation.core

import kotlin.time.Instant

internal expect fun formatLocalDateTime(instant: Instant): String
internal expect fun formatLocalTime(instant: Instant): String
