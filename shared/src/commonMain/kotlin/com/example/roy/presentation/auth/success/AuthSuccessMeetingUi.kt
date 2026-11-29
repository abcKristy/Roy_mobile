package com.example.roy.presentation.auth.success

import androidx.compose.runtime.Immutable

/** Presentation-ready labels; dates, counts and distances are resolved by Screen. */
@Immutable
internal data class AuthSuccessMeetingUi(
    val title: String,
    val time: String,
    val details: String? = null,
)
