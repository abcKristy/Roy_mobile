package com.example.roy.presentation.auth.success

import kotlin.time.Instant

internal expect fun formatAgendaTime(instant: Instant, now: Instant, todayLabel: String, tomorrowLabel: String): String
