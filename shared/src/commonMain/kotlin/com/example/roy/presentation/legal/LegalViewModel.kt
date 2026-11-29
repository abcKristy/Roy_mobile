package com.example.roy.presentation.legal

import androidx.compose.runtime.Immutable
import androidx.lifecycle.viewModelScope
import com.example.roy.presentation.core.BaseViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

internal enum class LegalSection { Privacy, Terms }

@Immutable
internal data class LegalViewState(
    val section: LegalSection,
    val publishedVersion: String,
    val isPublishedAvailable: Boolean,
    val isLoading: Boolean = false,
    val hasLoadError: Boolean = false,
    val hasOpenError: Boolean = false,
    val document: String = "",
)

internal sealed class LegalViewEvent {
    data object OnBack : LegalViewEvent()
    data object OnOpenPublished : LegalViewEvent()
    data object OnOpenTerms : LegalViewEvent()
    data object OnRetry : LegalViewEvent()
    data object OnPublishedOpenFailed : LegalViewEvent()
}

internal sealed class LegalViewAction {
    data object Back : LegalViewAction()
    data class OpenPublished(val url: String) : LegalViewAction()
    data object OpenTerms : LegalViewAction()
}

internal class LegalViewModel(
    section: LegalSection,
    private val publishedUrl: String,
    publishedVersion: String,
    private val loadDocumentText: suspend () -> String,
) : BaseViewModel<LegalViewState, LegalViewEvent, LegalViewAction>(
    LegalViewState(section, publishedVersion, publishedUrl.isNotBlank()),
) {
    init {
        loadDocument()
    }

    override fun handleEvent(event: LegalViewEvent) {
        when (event) {
            LegalViewEvent.OnBack -> onBack()
            LegalViewEvent.OnOpenPublished -> onOpenPublished()
            LegalViewEvent.OnOpenTerms -> onOpenTerms()
            LegalViewEvent.OnRetry -> onRetry()
            LegalViewEvent.OnPublishedOpenFailed -> onPublishedOpenFailed()
        }
    }

    private fun onBack() {
        viewModelScope.launch { sendAction(LegalViewAction.Back) }
    }

    private fun onOpenPublished() {
        if (!viewState.value.isPublishedAvailable) return
        updateState { it.copy(hasOpenError = false) }
        viewModelScope.launch { sendAction(LegalViewAction.OpenPublished(publishedUrl)) }
    }

    private fun onOpenTerms() {
        viewModelScope.launch { sendAction(LegalViewAction.OpenTerms) }
    }

    private fun onRetry() {
        loadDocument()
    }

    private fun onPublishedOpenFailed() {
        updateState { it.copy(hasOpenError = true) }
    }

    private fun loadDocument() {
        if (viewState.value.isLoading) return
        updateState { it.copy(isLoading = true, hasLoadError = false) }
        viewModelScope.launch {
            try {
                val document = loadDocumentText().also { require(it.isNotBlank()) { "Legal document is empty" } }
                updateState { it.copy(document = document, isLoading = false) }
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (_: Exception) {
                updateState { it.copy(isLoading = false, hasLoadError = true) }
            }
        }
    }
}
