package com.example.roy.presentation.navigation

import com.example.roy.domain.legal.LegalDocumentLoader
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.toRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.dialog
import com.example.roy.presentation.theme.RoyTheme

private val tabRoutes = mapOf(
    MainTab.Profile to RoyRoute.Profile,
    MainTab.Map to RoyRoute.Map,
    MainTab.Chats to RoyRoute.Chats,
)

internal fun NavDestination?.mainTab(): MainTab = tabRoutes.entries.firstOrNull { (_, route) ->
    this?.hasRoute(route::class) == true
}?.key ?: MainTab.Map

internal fun NavHostController.openTab(tab: MainTab) {
    if (currentDestination?.hasRoute(RoyRoute.PointDetails::class) == true && tab == MainTab.Map) {
        popBackStack()
        return
    }
    if (currentDestination?.hasRoute(tabRoutes.getValue(tab)::class) == true) return
    navigate(tabRoutes.getValue(tab)) {
        launchSingleTop = true
        restoreState = true
        popUpTo(graph.findStartDestination().id) { saveState = true }
    }
}

@Composable
internal fun RoyNavHost(
    navController: NavHostController,
    legalDocuments: LegalDocumentLoader,
    profile: @Composable () -> Unit,
    map: @Composable () -> Unit,
    mapFilters: @Composable () -> Unit,
    pointDetails: @Composable (RoyRoute.PointDetails) -> Unit,
    topicChat: @Composable (RoyRoute.TopicChat) -> Unit,
    protectedAuth: @Composable (Long) -> Unit,
    protectedTarget: @Composable () -> Unit,
    chats: @Composable () -> Unit,
    notifications: @Composable (RoyRoute.Notifications) -> Unit = {},
) {
    val latestProfile by rememberUpdatedState(profile)
    val latestMap by rememberUpdatedState(map)
    val latestMapFilters by rememberUpdatedState(mapFilters)
    val latestPointDetails by rememberUpdatedState(pointDetails)
    val latestTopicChat by rememberUpdatedState(topicChat)
    val latestAuth by rememberUpdatedState(protectedAuth)
    val latestTarget by rememberUpdatedState(protectedTarget)
    val latestChats by rememberUpdatedState(chats)
    val latestNotifications by rememberUpdatedState(notifications)
    NavHost(navController = navController, startDestination = RoyRoute.Map, modifier = Modifier.fillMaxSize()) {
        legalDocumentDestination(navController, legalDocuments)
        composable<RoyRoute.Map> { latestMap() }
        dialog<RoyRoute.MapFilters>(
            dialogProperties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            val radius = RoyTheme.dimensions.radii.large
            Box(
                Modifier.fillMaxSize().imePadding()
                    .pointerInput(navController) { detectTapGestures {
                        if (navController.currentDestination?.hasRoute<RoyRoute.MapFilters>() == true) {
                            navController.popBackStack()
                        }
                    } },
                contentAlignment = Alignment.BottomCenter,
            ) {
                Box(
                    Modifier.widthIn(max = 560.dp).fillMaxWidth().fillMaxHeight(0.86f)
                        .clip(RoundedCornerShape(topStart = radius, topEnd = radius))
                        .pointerInput(Unit) { detectTapGestures { } },
                ) { latestMapFilters() }
            }
        }
        composable<RoyRoute.PointDetails> { entry ->
            latestPointDetails(entry.toRoute<RoyRoute.PointDetails>())
        }
        composable<RoyRoute.TopicChat> { latestTopicChat(it.toRoute<RoyRoute.TopicChat>()) }
        composable<RoyRoute.ProtectedAuth> { latestAuth(it.toRoute<RoyRoute.ProtectedAuth>().flowId) }
        dialog<RoyRoute.ProtectedTarget>(
            dialogProperties = DialogProperties(
                dismissOnBackPress = false,
                dismissOnClickOutside = false,
                usePlatformDefaultWidth = false,
            ),
        ) {
            val radius = RoyTheme.dimensions.radii.dialog
            Box(Modifier.fillMaxSize().navigationBarsPadding(), contentAlignment = Alignment.BottomCenter) {
                Box(
                    Modifier.widthIn(max = 560.dp).fillMaxWidth().fillMaxHeight(0.94f)
                        .clip(RoundedCornerShape(topStart = radius, topEnd = radius)),
                ) {
                    latestTarget()
                }
            }
        }
        composable<RoyRoute.Profile> { latestProfile() }
        composable<RoyRoute.Chats> { latestChats() }
        composable<RoyRoute.Notifications> { latestNotifications(it.toRoute<RoyRoute.Notifications>()) }
    }
}
