package com.example.roy.presentation.profile

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.roy.domain.auth.AuthUser
import com.example.roy.domain.profile.ProfileProblem
import com.example.roy.presentation.components.preview.AppPreviewSurface
import kotlin.time.Instant

private val sessionPreviewUser = AuthUser("preview-session", "Анна", null, "+7 999 123-45-67", 24, null, Instant.DISTANT_PAST)

@Preview(name = "Logout confirmation light")
@Composable
private fun ProfileLogoutLightPreview() = ProfileLogoutPreview(false)

@Preview(name = "Logout confirmation dark")
@Composable
private fun ProfileLogoutDarkPreview() = ProfileLogoutPreview(true)

@Composable
private fun ProfileLogoutPreview(darkTheme: Boolean) {
    AppPreviewSurface(darkTheme = darkTheme) {
        ProfileLogoutConfirmationDialog(ProfileViewState(user = sessionPreviewUser, dialog = ProfileDialog.Logout), {})
    }
}

@Preview(name = "Deletion confirmation light")
@Composable
private fun ProfileDeletionLightPreview() = ProfileDeletionPreview(false)

@Preview(name = "Deletion confirmation dark")
@Composable
private fun ProfileDeletionDarkPreview() = ProfileDeletionPreview(true)

@Composable
private fun ProfileDeletionPreview(darkTheme: Boolean) {
    AppPreviewSurface(darkTheme = darkTheme) {
        ProfileDeletionConfirmationDialog(ProfileViewState(user = sessionPreviewUser, dialog = ProfileDialog.Deletion), {})
    }
}

@Preview(name = "Offline logout compact", widthDp = 320, heightDp = 640, fontScale = 2f)
@Composable
private fun ProfileOfflineLogoutPreview() {
    AppPreviewSurface(darkTheme = false) {
        ProfileLogoutConfirmationDialog(
            ProfileViewState(user = sessionPreviewUser, dialog = ProfileDialog.Logout, isOnline = false), {},
        )
    }
}

@Preview(name = "Deletion uncertain compact", widthDp = 320, heightDp = 640, fontScale = 2f)
@Composable
private fun ProfileUncertainDeletionPreview() {
    AppPreviewSurface(darkTheme = true) {
        ProfileDeletionConfirmationDialog(
            ProfileViewState(user = sessionPreviewUser, dialog = ProfileDialog.Deletion, isDeletionUncertain = true,
                error = ProfileProblem.DeletionUncertain), {},
        )
    }
}
