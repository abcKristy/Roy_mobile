package com.example.roy.presentation.about

internal sealed class AboutViewAction {
    data object Back : AboutViewAction()
    data object RefreshPolicy : AboutViewAction()
    data class OpenUri(val uri: String) : AboutViewAction()
    data class OpenLegal(val url: String, val version: String, val isTerms: Boolean) : AboutViewAction()
}
