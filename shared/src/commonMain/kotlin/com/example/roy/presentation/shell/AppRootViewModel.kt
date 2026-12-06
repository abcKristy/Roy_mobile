package com.example.roy.presentation.shell

import androidx.lifecycle.viewModelScope
import com.example.roy.domain.auth.AuthErrorCode
import com.example.roy.domain.auth.AuthResult
import com.example.roy.domain.auth.SessionCoordinator
import com.example.roy.presentation.core.BaseViewModel
import com.example.roy.presentation.navigation.MainTab
import kotlinx.coroutines.launch

internal data class AppRootOperations(
    val isLoggingOut: Boolean = false,
    val logoutError: AuthErrorCode? = null,
)

internal class AppRootViewModel(private val session: SessionCoordinator) :
    BaseViewModel<AppRootOperations, AppRootViewEvent, AppRootViewAction>(AppRootOperations()) {
    override fun handleEvent(event: AppRootViewEvent) {
        when (event) {
            is AppRootViewEvent.OnTabSelected -> onTabSelected(event.tab)
            AppRootViewEvent.OnLogout -> onLogout()
        }
    }

    private fun onTabSelected(tab: MainTab) {
        viewModelScope.launch { sendAction(AppRootViewAction.OpenTab(tab)) }
    }

    private fun onLogout() {
        if (viewState.value.isLoggingOut) return
        updateState { AppRootOperations(isLoggingOut = true) }
        viewModelScope.launch {
            val result = session.logout()
            val error = (result as? AuthResult.Failure)?.error?.code
            updateState { AppRootOperations(logoutError = error) }
        }
    }
}
