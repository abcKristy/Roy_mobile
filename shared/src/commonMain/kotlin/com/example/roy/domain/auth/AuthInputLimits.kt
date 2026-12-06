package com.example.roy.domain.auth

internal object AuthInputLimits {
    const val Password = 16
    const val DisplayName = 80
}

/** Counts API Unicode code points without modifying the input. */
internal fun String.fitsCodePointLimit(maximum: Int): Boolean = inputCodePointCount() <= maximum

/** Restored overlong text remains selectable and can be shortened without allowing further growth. */
internal fun String.canReplaceInput(previous: String, maximum: Int): Boolean {
    if (this == previous) return true
    val proposedLength = inputCodePointCount()
    if (proposedLength <= maximum) return true
    return proposedLength < previous.inputCodePointCount()
}

private fun String.inputCodePointCount(): Int {
    var index = 0
    var count = 0
    while (index < length) {
        val character = this[index++]
        if (character.isHighSurrogate() && getOrNull(index)?.isLowSurrogate() == true) index++
        count++
    }
    return count
}
