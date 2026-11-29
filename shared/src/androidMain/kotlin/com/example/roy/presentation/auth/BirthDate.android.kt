package com.example.roy.presentation.auth

internal actual fun currentBirthDate(): BirthDate = java.time.LocalDate.now().let {
    BirthDate(it.year, it.monthValue, it.dayOfMonth)
}
