package com.example.roy.presentation.about

import androidx.lifecycle.viewModelScope
import com.example.roy.domain.auth.PrivacyPolicy
import com.example.roy.presentation.core.BaseViewModel
import kotlinx.coroutines.launch

internal class AboutViewModel(version: String?) : BaseViewModel<AboutViewState, AboutViewEvent, AboutViewAction>(
    AboutViewState(version = version),
) {
    private var policy: PrivacyPolicy? = null

    override fun handleEvent(event: AboutViewEvent) {
        when (event) {
            AboutViewEvent.OnBack -> onBack()
            is AboutViewEvent.OnLinkClicked -> onLinkClicked(event.link)
            is AboutViewEvent.OnPolicyChanged -> onPolicyChanged(event)
            AboutViewEvent.OnRefreshPolicy -> onRefreshPolicy()
            AboutViewEvent.OnOpenFailed -> onOpenFailed()
        }
    }

    private fun onBack() = emit(AboutViewAction.Back)

    private fun onPolicyChanged(event: AboutViewEvent.OnPolicyChanged) {
        policy = event.policy
        updateState { it.copy(isPolicyAvailable = event.policy != null, isPolicyRefreshing = event.isRefreshing) }
    }

    private fun onRefreshPolicy() {
        if (!viewState.value.isPolicyRefreshing) emit(AboutViewAction.RefreshPolicy)
    }

    private fun onOpenFailed() { updateState { it.copy(hasOpenError = true) } }

    private fun onLinkClicked(link: AboutLink) {
        updateState { it.copy(hasOpenError = false) }
        val action = when (link) {
            AboutLink.Contact -> AboutViewAction.OpenUri("mailto:loluta2005@mail.ru")
            AboutLink.OpenFreeMap -> AboutViewAction.OpenUri("https://openfreemap.org/")
            AboutLink.OpenMapTiles -> AboutViewAction.OpenUri("https://openmaptiles.org/")
            AboutLink.OpenStreetMap -> AboutViewAction.OpenUri("https://www.openstreetmap.org/copyright")
            AboutLink.Privacy, AboutLink.Terms -> {
                val published = policy ?: return
                AboutViewAction.OpenLegal(published.url, published.version, link == AboutLink.Terms)
            }
        }
        emit(action)
    }

    private fun emit(action: AboutViewAction) { viewModelScope.launch { sendAction(action) } }
}
