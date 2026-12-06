package com.example.roy.presentation.shell

import com.example.roy.presentation.navigation.MainTab

internal sealed class AppRootViewEvent {
    data object OnLogout : AppRootViewEvent()
    data class OnTabSelected(val tab: MainTab) : AppRootViewEvent()
}
