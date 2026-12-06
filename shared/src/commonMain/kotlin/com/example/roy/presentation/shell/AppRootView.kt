package com.example.roy.presentation.shell

import androidx.compose.runtime.Composable
import com.example.roy.presentation.navigation.MainTabs

@Composable
internal fun AppRootView(viewState: AppRootViewState, eventHandler: (AppRootViewEvent) -> Unit) {
    MainTabs(
        selectedTab = viewState.selectedTab,
        onTabSelected = { tab -> eventHandler(AppRootViewEvent.OnTabSelected(tab)) },
    )
}
