package com.example.roy.domain.auth

internal object MobilePhoneNumber {
    const val Prefix = "+79"
    const val SuffixLength = 9

    private val compactPhone = Regex("""[+]79[0-9]{9}""")

    fun format(compact: String): String? =
        compact.takeIf(compactPhone::matches)?.let {
            "${it.take(2)} ${it.substring(2, 5)} ${it.substring(5, 8)} ${it.substring(8, 10)} ${it.substring(10)}"
        }

    fun display(phone: String): String = format(phone) ?: phone
}
