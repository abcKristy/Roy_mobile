package com.example.roy.presentation.about

import com.example.roy.domain.auth.PrivacyPolicy

internal enum class AboutLink { Contact, Privacy, Terms, OpenFreeMap, OpenMapTiles, OpenStreetMap }

internal sealed class AboutViewEvent {
    data object OnBack : AboutViewEvent()
    data class OnLinkClicked(val link: AboutLink) : AboutViewEvent()
    data class OnPolicyChanged(val policy: PrivacyPolicy?, val isRefreshing: Boolean) : AboutViewEvent()
    data object OnRefreshPolicy : AboutViewEvent()
    data object OnOpenFailed : AboutViewEvent()
}
