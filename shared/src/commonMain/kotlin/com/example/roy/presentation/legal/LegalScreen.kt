package com.example.roy.presentation.legal

import androidx.compose.runtime.Composable
import com.example.roy.presentation.components.overlays.FullscreenDialogSystemBars
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.platform.LocalUriHandler
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.roy.presentation.core.CollectMviActions
import com.example.roy.presentation.theme.AppTheme
import com.example.roy.domain.legal.LegalDocumentLoader
import kotlinx.coroutines.CancellationException
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.legal_back
import roy.shared.generated.resources.legal_draft_link
import roy.shared.generated.resources.legal_load_error
import roy.shared.generated.resources.legal_loading
import roy.shared.generated.resources.legal_open_error
import roy.shared.generated.resources.legal_privacy_title
import roy.shared.generated.resources.legal_published_link
import roy.shared.generated.resources.legal_published_version
import roy.shared.generated.resources.legal_retry
import roy.shared.generated.resources.legal_terms_title

@Composable
@OptIn(ExperimentalComposeUiApi::class)
internal fun LegalScreen(
    section: LegalSection,
    documents: LegalDocumentLoader,
    publishedUrl: String,
    publishedVersion: String,
    onBack: () -> Unit,
    onOpenTerms: () -> Unit,
) {
    FullscreenDialogSystemBars(isDark = AppTheme.isDark)
    val model = viewModel(key = "legal/$section/$publishedVersion/$publishedUrl") {
        LegalViewModel(section, publishedUrl, publishedVersion) {
            documents.load(publishedUrl, publishedVersion)
        }
    }
    val state by model.viewState.collectAsStateWithLifecycle()
    val eventHandler = remember(model) { model::handleEvent }
    val uriHandler = LocalUriHandler.current
    BackHandler { eventHandler(LegalViewEvent.OnBack) }
    CollectMviActions(model.viewAction) { action ->
        when (action) {
            LegalViewAction.Back -> onBack()
            LegalViewAction.OpenTerms -> onOpenTerms()
            is LegalViewAction.OpenPublished -> {
                try {
                    uriHandler.openUri(action.url)
                } catch (cancel: CancellationException) {
                    throw cancel
                } catch (_: Exception) {
                    eventHandler(LegalViewEvent.OnPublishedOpenFailed)
                }
            }
        }
    }
    LegalView(state, legalCopy(section, publishedVersion), eventHandler)
}

@Composable
internal fun legalCopy(section: LegalSection, publishedVersion: String): LegalCopy = LegalCopy(
    title = stringResource(if (section == LegalSection.Privacy) Res.string.legal_privacy_title else Res.string.legal_terms_title),
    backLabel = stringResource(Res.string.legal_back),
    publishedLink = stringResource(Res.string.legal_published_link),
    publishedVersion = stringResource(Res.string.legal_published_version, publishedVersion),
    draftLink = stringResource(Res.string.legal_draft_link),
    loading = stringResource(Res.string.legal_loading),
    loadError = stringResource(Res.string.legal_load_error),
    openError = stringResource(Res.string.legal_open_error),
    retry = stringResource(Res.string.legal_retry),
)
