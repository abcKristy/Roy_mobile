package com.example.roy.presentation.about

internal data class AboutViewState(
    val version: String? = null,
    val isPolicyAvailable: Boolean = false,
    val isPolicyRefreshing: Boolean = false,
    val hasOpenError: Boolean = false,
)
