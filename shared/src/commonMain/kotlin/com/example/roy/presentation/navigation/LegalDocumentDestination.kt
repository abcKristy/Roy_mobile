package com.example.roy.presentation.navigation

import com.example.roy.domain.legal.LegalDocumentLoader
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.DialogProperties
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.dialog
import androidx.navigation.toRoute
import com.example.roy.presentation.legal.LegalScreen
import com.example.roy.presentation.legal.LegalSection

/** Floating destination keeps the registration form (including its in-memory password) composed. */
internal fun NavGraphBuilder.legalDocumentDestination(nav: NavHostController, documents: LegalDocumentLoader) {
    dialog<RoyRoute.LegalDocument>(
        dialogProperties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
            dismissOnClickOutside = false,
        ),
    ) { entry ->
        val route = entry.toRoute<RoyRoute.LegalDocument>()
        Box(Modifier.fillMaxSize()) {
            LegalScreen(
                section = if (route.isTerms) LegalSection.Terms else LegalSection.Privacy,
                documents = documents,
                publishedUrl = route.url,
                publishedVersion = route.version,
                onBack = { if (nav.currentBackStackEntry == entry) nav.popBackStack() },
                onOpenTerms = {
                    if (nav.currentBackStackEntry == entry && !route.isTerms) {
                        nav.navigate(route.copy(isTerms = true))
                    }
                },
            )
        }
    }
}
