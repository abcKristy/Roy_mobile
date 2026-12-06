package com.example.roy.presentation.shell

import com.example.roy.presentation.navigation.MainTab

internal sealed class AppRootViewAction {
    data class OpenTab(val tab: MainTab) : AppRootViewAction()
}
