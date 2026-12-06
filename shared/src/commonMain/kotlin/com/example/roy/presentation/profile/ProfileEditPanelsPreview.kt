package com.example.roy.presentation.profile

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.roy.domain.auth.AuthUser
import com.example.roy.domain.profile.ProfileProblem
import com.example.roy.presentation.components.preview.AppPreviewSurface
import kotlin.time.Instant

private val editorPreviewUser = AuthUser(
    "profile-editor-preview", "Анна Александровна Тихонова", null, "+7 999 123-45-67", 24, null, Instant.DISTANT_PAST,
)
private val editorPreviewState = ProfileViewState(
    user = editorPreviewUser, nameDraft = editorPreviewUser.displayName, hasAvatar = true,
)

@Preview(name = "Identity panel light", widthDp = 412, heightDp = 807)
@Composable
private fun IdentityPanelLightPreview() = EditorPanelPreview(false, ProfileEditor.Identity)

@Preview(name = "Identity panel dark", widthDp = 412, heightDp = 807)
@Composable
private fun IdentityPanelDarkPreview() = EditorPanelPreview(true, ProfileEditor.Identity)

@Preview(name = "Password panel light", widthDp = 412, heightDp = 807)
@Composable
private fun PasswordPanelLightPreview() = EditorPanelPreview(false, ProfileEditor.Password)

@Preview(name = "Password panel dark", widthDp = 412, heightDp = 807)
@Composable
private fun PasswordPanelDarkPreview() = EditorPanelPreview(true, ProfileEditor.Password)

@Preview(name = "Avatar removal light", widthDp = 412, heightDp = 807)
@Composable
private fun AvatarRemovalLightPreview() = AvatarRemovalPreview(false)

@Preview(name = "Avatar removal dark", widthDp = 412, heightDp = 807)
@Composable
private fun AvatarRemovalDarkPreview() = AvatarRemovalPreview(true)

@Preview(name = "Identity invalid compact", widthDp = 320, heightDp = 640, fontScale = 1.5f)
@Composable
private fun IdentityInvalidCompactPreview() = EditorPanelPreview(false, ProfileEditor.Identity,
    editorPreviewState.copy(nameDraft = "", error = ProfileProblem.InvalidName, failedOperation = ProfileOperation.Name))

@Preview(name = "Password rejected dark", widthDp = 412, heightDp = 807)
@Composable
private fun PasswordRejectedPreview() = EditorPanelPreview(true, ProfileEditor.Password,
    editorPreviewState.copy(currentPassword = "synthetic", newPassword = "synthetic-new",
        error = ProfileProblem.InvalidCurrentPassword, failedOperation = ProfileOperation.Password))

@Preview(name = "Identity offline dark", widthDp = 412, heightDp = 807)
@Composable
private fun IdentityOfflinePreview() = EditorPanelPreview(true, ProfileEditor.Identity,
    editorPreviewState.copy(isOnline = false, isCached = true))

@Preview(name = "Password submitting light", widthDp = 412, heightDp = 807)
@Composable
private fun PasswordSubmittingPreview() = EditorPanelPreview(false, ProfileEditor.Password,
    editorPreviewState.copy(currentPassword = "synthetic", newPassword = "synthetic-new", operation = ProfileOperation.Password))

@Preview(name = "Avatar removal error dark", widthDp = 412, heightDp = 807)
@Composable
private fun AvatarRemovalErrorPreview() = AvatarRemovalPreview(true,
    editorPreviewState.copy(error = ProfileProblem.Network, failedOperation = ProfileOperation.Avatar))

@Preview(name = "Avatar removal submitting light", widthDp = 412, heightDp = 807)
@Composable
private fun AvatarRemovalSubmittingPreview() = AvatarRemovalPreview(false,
    editorPreviewState.copy(operation = ProfileOperation.Avatar))

@Composable
private fun EditorPanelPreview(darkTheme: Boolean, editor: ProfileEditor, state: ProfileViewState = editorPreviewState) {
    AppPreviewSurface(darkTheme = darkTheme) { ProfileEditorDialog(state.copy(editor = editor), editor, {}) }
}

@Composable
private fun AvatarRemovalPreview(darkTheme: Boolean, state: ProfileViewState = editorPreviewState) {
    AppPreviewSurface(darkTheme = darkTheme) {
        ProfileAvatarRemovalPanel(state.copy(dialog = ProfileDialog.AvatarRemoval), {})
    }
}
