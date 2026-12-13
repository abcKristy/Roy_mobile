package com.example.roy.presentation.about

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.roy.presentation.components.AppScreenHeader
import com.example.roy.presentation.components.SecondaryButton
import com.example.roy.presentation.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.startup_logo

internal data class AboutCopy(
    val title: String,
    val back: String,
    val version: String,
    val versionUnavailable: String,
    val contact: String,
    val privacy: String,
    val terms: String,
    val mapData: String,
    val osmCredit: String,
    val retryPolicy: String,
    val openError: String,
)

@Composable
internal fun AboutView(state: AboutViewState, copy: AboutCopy, eventHandler: (AboutViewEvent) -> Unit) {
    val spacing = AppTheme.dimensions.spacing
    Column(
        Modifier.fillMaxSize().background(AppTheme.colors.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.comfortable)
            .padding(top = spacing.medium, bottom = spacing.comfortable),
        verticalArrangement = Arrangement.spacedBy(spacing.small),
    ) {
        AppScreenHeader(
            title = copy.title,
            onBack = { eventHandler(AboutViewEvent.OnBack) },
            backLabel = copy.back,
        )
        Image(
            painterResource(Res.drawable.startup_logo), null,
            Modifier.size(112.dp).align(Alignment.CenterHorizontally),
        )
        AboutInformationRow(copy.version, state.version ?: copy.versionUnavailable)
        AboutLinkRow(copy.contact, "loluta2005@mail.ru", AboutLink.Contact, eventHandler)
        AboutLinkRow(copy.privacy, null, AboutLink.Privacy, eventHandler, state.isPolicyAvailable)
        AboutLinkRow(copy.terms, null, AboutLink.Terms, eventHandler, state.isPolicyAvailable)
        if (!state.isPolicyAvailable) {
            SecondaryButton(copy.retryPolicy, { eventHandler(AboutViewEvent.OnRefreshPolicy) },
                isEnabled = !state.isPolicyRefreshing)
        }
        BasicText(copy.mapData, Modifier.padding(top = spacing.medium).semantics { heading() },
            style = AppTheme.typography.headingSmall.copy(color = AppTheme.colors.textPrimary))
        AboutLinkRow("OpenFreeMap", "openfreemap.org", AboutLink.OpenFreeMap, eventHandler)
        AboutLinkRow("OpenMapTiles", "openmaptiles.org", AboutLink.OpenMapTiles, eventHandler)
        AboutLinkRow("OpenStreetMap", copy.osmCredit, AboutLink.OpenStreetMap, eventHandler)
        if (state.hasOpenError) BasicText(copy.openError, Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            style = AppTheme.typography.body.copy(color = AppTheme.colors.textSecondary))
    }
}

@Composable
private fun AboutLinkRow(
    title: String,
    detail: String?,
    link: AboutLink,
    eventHandler: (AboutViewEvent) -> Unit,
    isEnabled: Boolean = true,
) {
    AboutInformationRow(title, detail, Modifier.clickable(enabled = isEnabled, role = Role.Button) {
        eventHandler(AboutViewEvent.OnLinkClicked(link))
    }, isEnabled)
}

@Composable
private fun AboutInformationRow(title: String, detail: String?, modifier: Modifier = Modifier, isEnabled: Boolean = true) {
    Column(modifier.fillMaxWidth().heightIn(min = AppTheme.dimensions.minimumTouchTarget)
        .semantics(mergeDescendants = true) {}.padding(vertical = AppTheme.dimensions.spacing.small),
        verticalArrangement = Arrangement.spacedBy(AppTheme.dimensions.spacing.extraSmall),
    ) {
        BasicText(title, style = AppTheme.typography.body.copy(
            color = if (isEnabled) AppTheme.colors.textPrimary else AppTheme.colors.textDisabled))
        if (detail != null) BasicText(detail,
            style = AppTheme.typography.bodySmall.copy(color = AppTheme.colors.textSecondary))
    }
}
