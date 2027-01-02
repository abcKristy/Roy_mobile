package com.example.roy.presentation.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.core.tween
import com.example.roy.domain.legal.LegalDocumentLoader
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.toRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.dialog
import com.example.roy.presentation.components.overlays.fullscreenDialogProperties
import com.example.roy.presentation.theme.AppTheme

private val tabRoutes = mapOf(
    MainTab.Profile to AppRoute.Profile,
    MainTab.Map to AppRoute.Map,
    MainTab.Chats to AppRoute.Chats,
)

internal fun NavDestination?.mainTab(): MainTab = tabRoutes.entries.firstOrNull { (_, route) ->
    this?.hasRoute(route::class) == true
}?.key ?: MainTab.Map

internal fun NavHostController.openTab(tab: MainTab) {
    if (currentDestination?.hasRoute(AppRoute.PointDetails::class) == true && tab == MainTab.Map) {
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

private const val MapChatSlideDurationMillis = 220

private fun AnimatedContentTransitionScope<NavBackStackEntry>.mapChatSlideDirection(): SlideDirection? {
    val from = initialState.destination
    val to = targetState.destination
    return when {
        from.hasRoute<AppRoute.Map>() && to.hasRoute<AppRoute.Chats>() -> SlideDirection.Start
        from.hasRoute<AppRoute.Chats>() && to.hasRoute<AppRoute.Map>() -> SlideDirection.End
        else -> null
    }
}

private fun AnimatedContentTransitionScope<NavBackStackEntry>.enterMapChatTab() =
    mapChatSlideDirection()?.let { slideIntoContainer(it, tween(MapChatSlideDurationMillis)) }

private fun AnimatedContentTransitionScope<NavBackStackEntry>.exitMapChatTab() =
    mapChatSlideDirection()?.let { slideOutOfContainer(it, tween(MapChatSlideDurationMillis)) }

@Composable
internal fun AppNavHost(
    navController: NavHostController,
    legalDocuments: LegalDocumentLoader,
    profile: @Composable () -> Unit,
    settings: @Composable () -> Unit,
    settingsSection: @Composable (AppRoute.SettingsSection) -> Unit,
    about: @Composable () -> Unit,
    map: @Composable () -> Unit,
    mapFilters: @Composable () -> Unit,
    pointDetails: @Composable (AppRoute.PointDetails) -> Unit,
    topicChat: @Composable (AppRoute.TopicChat) -> Unit,
    protectedAuth: @Composable (Long) -> Unit,
    protectedTarget: @Composable () -> Unit,
    chats: @Composable () -> Unit,
    notifications: @Composable (AppRoute.Notifications) -> Unit = {},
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
    NavHost(navController = navController, startDestination = AppRoute.Map, modifier = Modifier.fillMaxSize()) {
        legalDocumentDestination(navController, legalDocuments)
        composable<AppRoute.Map>(
            enterTransition = { enterMapChatTab() },
            exitTransition = { exitMapChatTab() },
        ) { latestMap() }
        dialog<AppRoute.MapFilters>(
            dialogProperties = fullscreenDialogProperties(),
        ) {
            val radius = AppTheme.dimensions.radii.large
            Box(
                Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                    .pointerInput(navController) { detectTapGestures {
                        if (navController.currentDestination?.hasRoute<AppRoute.MapFilters>() == true) {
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
        composable<AppRoute.PointDetails> { entry ->
            latestPointDetails(entry.toRoute<AppRoute.PointDetails>())
        }
        composable<AppRoute.TopicChat> { latestTopicChat(it.toRoute<AppRoute.TopicChat>()) }
        composable<AppRoute.ProtectedAuth> { latestAuth(it.toRoute<AppRoute.ProtectedAuth>().flowId) }
        dialog<AppRoute.ProtectedTarget>(
            dialogProperties = fullscreenDialogProperties(dismissOnBackPress = false),
        ) { latestTarget() }
        composable<AppRoute.Profile> { latestProfile() }
        composable<AppRoute.Settings> { settings() }
        composable<AppRoute.SettingsSection> { settingsSection(it.toRoute<AppRoute.SettingsSection>()) }
        composable<AppRoute.About> { about() }
        composable<AppRoute.Chats>(
            enterTransition = { enterMapChatTab() },
            exitTransition = { exitMapChatTab() },
        ) { latestChats() }
        composable<AppRoute.Notifications> { latestNotifications(it.toRoute<AppRoute.Notifications>()) }
    }
}

@Composable
internal fun ProtectedTargetPanel(
    onScrimClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val latestScrimClick by rememberUpdatedState(onScrimClick)
    val radius = AppTheme.dimensions.radii.dialog
    Box(
        Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)),
        contentAlignment = Alignment.BottomCenter,
    ) {
        if (onScrimClick != null) {
            Box(Modifier.matchParentSize().pointerInput(Unit) {
                detectTapGestures { latestScrimClick?.invoke() }
            })
        }
        Box(
            Modifier.widthIn(max = 560.dp).fillMaxWidth().fillMaxHeight(0.94f)
                .clip(RoundedCornerShape(topStart = radius, topEnd = radius))
                .background(AppTheme.colors.background)
                .then(if (onScrimClick != null) Modifier.pointerInput(Unit) { detectTapGestures {} } else Modifier)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom)),
        ) { content() }
    }
}
