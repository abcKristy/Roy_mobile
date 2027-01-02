package com.example.roy.presentation.auth

/** Calendar-only UI value. The existing registration API continues to receive full years. */
internal data class BirthDate(val year: Int, val month: Int, val day: Int) {
    val formatted: String get() = "${day.toString().padStart(2, '0')}.${month.toString().padStart(2, '0')}.$year"
    val digits: String get() = formatted.replace(".", "")
    fun coerceDay(): BirthDate = copy(day = day.coerceIn(1, daysInMonth(year, month)))
    fun ageOn(today: BirthDate): Int = today.year - year -
        if (today.month < month || (today.month == month && today.day < day)) 1 else 0

    companion object {
        const val InputLength = 8
        const val FirstCalendarYear = 1900

        fun parse(input: String): BirthDate? {
            if (input.length != InputLength || input.any { it !in '0'..'9' }) return null
            val day = input.substring(0, 2).toInt()
            val month = input.substring(2, 4).toInt()
            val year = input.substring(4).toInt()
            if (year < FirstCalendarYear || month !in 1..12 || day !in 1..daysInMonth(year, month)) return null
            return BirthDate(year, month, day)
        }

        fun daysInMonth(year: Int, month: Int): Int = when (month) {
            2 -> if (year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)) 29 else 28
            4, 6, 9, 11 -> 30
            else -> 31
        }
    }
}

internal expect fun currentBirthDate(): BirthDate
