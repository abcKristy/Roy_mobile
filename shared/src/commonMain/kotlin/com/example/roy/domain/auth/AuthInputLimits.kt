package com.example.roy.domain.auth

internal object AuthInputLimits {
    const val Password = 16
    const val DisplayName = 80
}

/** Counts API Unicode code points without modifying the input. */
internal fun String.fitsCodePointLimit(maximum: Int): Boolean {
    var index = 0
    var count = 0
    while (index < length) {
        val character = this[index++]
        if (character.isHighSurrogate() && getOrNull(index)?.isLowSurrogate() == true) index++
        if (++count > maximum) return false
    }
    return true
}
