package com.example.roy.presentation.profile

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.Lifecycle
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle

@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun ProfileScreen(
    model: ProfileViewModel,
    onOpenPolicy: (String, String) -> Unit,
    onOpenNotifications: () -> Unit = {},
    onOpenNotificationSettings: () -> Unit = {},
    page: ProfilePage = ProfilePage.Overview,
    onOpenSettings: () -> Unit = {},
    onOpenSection: (ProfileSettingsSection) -> Unit = {},
    onOpenAbout: () -> Unit = {},
    onBack: () -> Unit = {},
    unreadNotificationCount: Long? = null,
) {
    val viewState by model.viewState.collectAsStateWithLifecycle()
    val eventHandler = remember(model) { model::handleEvent }
    val pickImage = rememberProfileImagePicker { eventHandler(ProfileViewEvent.OnAvatarPicked(it)) }
    BackHandler(enabled = page != ProfilePage.Overview && viewState.dialog == null && !viewState.isFavoritesEditorOpen) {
        eventHandler(ProfileViewEvent.OnSettingsDismissed)
    }
    LaunchedEffect(model, page) {
        eventHandler(ProfileViewEvent.OnPageEntered(page))
        if (model.viewState.value.user == null) eventHandler(ProfileViewEvent.OnLoad)
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        eventHandler(ProfileViewEvent.OnRefreshPolicy)
        eventHandler(ProfileViewEvent.OnResumed)
    }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val actionHandler by rememberUpdatedState<(ProfileViewAction) -> Unit> { action ->
        when (action) {
            ProfileViewAction.OpenSettings -> onOpenSettings()
            is ProfileViewAction.OpenSection -> onOpenSection(action.section)
            ProfileViewAction.OpenAbout -> onOpenAbout()
            ProfileViewAction.GoBack -> onBack()
            ProfileViewAction.OpenImagePicker -> pickImage()
            ProfileViewAction.OpenNotifications -> onOpenNotifications()
            ProfileViewAction.OpenNotificationSettings -> onOpenNotificationSettings()
            is ProfileViewAction.OpenPublishedPolicy -> {
                viewState.policy?.takeIf { it.url == action.url }?.let {
                    onOpenPolicy(it.url, it.version)
                }
            }
        }
    }
    // A session model is shared across destinations; only the resumed destination consumes its effects.
    LaunchedEffect(model, lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            model.viewAction.collect { actionHandler(it) }
        }
    }
    ProfileView(viewState, eventHandler, page = page, unreadNotificationCount = unreadNotificationCount)
    viewState.dialog?.let { ProfileConfirmation(viewState, it, eventHandler) }
    if (viewState.isFavoritesEditorOpen && viewState.dialog == null) ProfileFavoritesDialog(viewState, eventHandler)
}
