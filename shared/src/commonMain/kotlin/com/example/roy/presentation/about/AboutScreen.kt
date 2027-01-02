package com.example.roy.presentation.about

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.platform.LocalUriHandler
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.roy.domain.auth.PrivacyPolicy
import com.example.roy.presentation.core.CollectMviActions
import kotlinx.coroutines.CancellationException
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.about_back
import roy.shared.generated.resources.about_contact
import roy.shared.generated.resources.about_documents
import roy.shared.generated.resources.about_map_data
import roy.shared.generated.resources.about_open_error
import roy.shared.generated.resources.about_osm_credit
import roy.shared.generated.resources.about_policy_retry
import roy.shared.generated.resources.about_privacy
import roy.shared.generated.resources.about_terms
import roy.shared.generated.resources.about_version_unavailable
import roy.shared.generated.resources.app_name
import roy.shared.generated.resources.profile_settings_about

@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun AboutScreen(
    appVersion: String?,
    policy: PrivacyPolicy?,
    isPolicyRefreshing: Boolean,
    onRefreshPolicy: () -> Unit,
    onBack: () -> Unit,
    onOpenLegal: (String, String, Boolean) -> Unit,
) {
    val model = viewModel { AboutViewModel(appVersion) }
    val state by model.viewState.collectAsStateWithLifecycle()
    val eventHandler = remember(model) { model::handleEvent }
    val uriHandler = LocalUriHandler.current
    LaunchedEffect(Unit) {
        if (policy == null && !isPolicyRefreshing) onRefreshPolicy()
    }
    LaunchedEffect(policy, isPolicyRefreshing) {
        eventHandler(AboutViewEvent.OnPolicyChanged(policy, isPolicyRefreshing))
    }
    BackHandler { eventHandler(AboutViewEvent.OnBack) }
    CollectMviActions(model.viewAction) { action ->
        when (action) {
            AboutViewAction.Back -> onBack()
            AboutViewAction.RefreshPolicy -> onRefreshPolicy()
            is AboutViewAction.OpenLegal -> onOpenLegal(action.url, action.version, action.isTerms)
            is AboutViewAction.OpenUri -> try {
                uriHandler.openUri(action.uri)
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (_: Exception) {
                eventHandler(AboutViewEvent.OnOpenFailed)
            }
        }
    }
    AboutView(state, aboutCopy(), eventHandler)
}

@Composable
internal fun aboutCopy() = AboutCopy(
    title = stringResource(Res.string.profile_settings_about),
    back = stringResource(Res.string.about_back),
    appName = stringResource(Res.string.app_name),
    versionUnavailable = stringResource(Res.string.about_version_unavailable),
    contact = stringResource(Res.string.about_contact),
    documents = stringResource(Res.string.about_documents),
    privacy = stringResource(Res.string.about_privacy),
    terms = stringResource(Res.string.about_terms),
    mapData = stringResource(Res.string.about_map_data),
    osmCredit = stringResource(Res.string.about_osm_credit),
    retryPolicy = stringResource(Res.string.about_policy_retry),
    openError = stringResource(Res.string.about_open_error),
)
