package com.example.roy.presentation.profile

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.roy.domain.auth.AuthUser
import com.example.roy.presentation.components.preview.RoyPreviewSurface as RoyTheme
import kotlin.time.Instant

private val previewUser = AuthUser("preview", "Анна Тихонова", null, "+447700900200", 25, null, Instant.DISTANT_PAST)

@Preview(name = "Profile compact light", widthDp = 320, heightDp = 640, fontScale = 2f)
@Composable
private fun ProfileCompactLightPreview() = ProfileCompactPreview(false)

@Preview(name = "Profile compact dark", widthDp = 320, heightDp = 640, fontScale = 2f)
@Composable
private fun ProfileCompactDarkPreview() = ProfileCompactPreview(true)

@Composable
private fun ProfileCompactPreview(darkTheme: Boolean) {
    val user = AuthUser("preview", "Анна Александровна Тихонова", null, "+447700900200", 25, null, Instant.DISTANT_PAST)
    RoyTheme(darkTheme = darkTheme) {
        ProfileView(ProfileViewState(user = user, nameDraft = user.displayName), {})
    }
}

@Preview(name = "Profile light")
@Composable
private fun ProfileLightPreview() {
    RoyTheme(darkTheme = false) {
        ProfileView(ProfileViewState(user = previewUser, nameDraft = previewUser.displayName), {})
    }
}

@Preview(name = "Profile dark")
@Composable
private fun ProfileDarkPreview() {
    RoyTheme(darkTheme = true) {
        ProfileView(ProfileViewState(user = previewUser, nameDraft = previewUser.displayName, isOnline = false), {})
    }
}

@Preview(name = "Edit profile light")
@Composable
private fun ProfileEditorLightPreview() {
    RoyTheme(darkTheme = false) {
        ProfileEditorDialog(
            ProfileViewState(user = previewUser, nameDraft = previewUser.displayName, editor = ProfileEditor.Identity),
            ProfileEditor.Identity, {},
        )
    }
}

@Preview(name = "Password editor dark")
@Composable
private fun ProfilePasswordDarkPreview() {
    RoyTheme(darkTheme = true) {
        ProfileEditorDialog(
            ProfileViewState(user = previewUser, editor = ProfileEditor.Password),
            ProfileEditor.Password, {},
        )
    }
}

@Preview(name = "Edit profile dark")
@Composable
private fun ProfileEditorDarkPreview() {
    RoyTheme(darkTheme = true) {
        ProfileEditorDialog(
            ProfileViewState(user = previewUser, nameDraft = previewUser.displayName, editor = ProfileEditor.Identity),
            ProfileEditor.Identity, {},
        )
    }
}

@Preview(name = "Password editor light")
@Composable
private fun ProfilePasswordLightPreview() {
    RoyTheme(darkTheme = false) {
        ProfileEditorDialog(
            ProfileViewState(user = previewUser, editor = ProfileEditor.Password),
            ProfileEditor.Password, {},
        )
    }
}
