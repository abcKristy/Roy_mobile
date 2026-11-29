package com.example.roy.presentation.profile

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.example.roy.presentation.core.CollectMviActions

@Composable
internal fun ProfileScreen(
    model: ProfileViewModel,
    onOpenPolicy: (String, String) -> Unit,
    onOpenNotifications: () -> Unit = {},
    onOpenNotificationSettings: () -> Unit = {},
) {
    val viewState by model.viewState.collectAsStateWithLifecycle()
    val eventHandler = remember(model) { model::handleEvent }
    val pickImage = rememberProfileImagePicker { eventHandler(ProfileViewEvent.OnAvatarPicked(it)) }
    LaunchedEffect(model) { eventHandler(ProfileViewEvent.OnLoad) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { eventHandler(ProfileViewEvent.OnRefreshPolicy) }
    DisposableEffect(model) { onDispose { eventHandler(ProfileViewEvent.OnScreenClosed) } }
    CollectMviActions(model.viewAction) { action ->
        when (action) {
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
    ProfileView(viewState, eventHandler)
    viewState.editor?.takeIf { viewState.dialog == null }?.let { ProfileEditorDialog(viewState, it, eventHandler) }
    viewState.dialog?.let { ProfileConfirmation(viewState, it, eventHandler) }
}
