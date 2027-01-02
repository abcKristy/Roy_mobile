package com.example.roy.presentation.profile

import com.example.roy.domain.auth.AuthInputLimits
import com.example.roy.domain.auth.AuthUser
import com.example.roy.domain.auth.PrivacyPolicy
import com.example.roy.domain.profile.ProfileAvatar
import com.example.roy.domain.profile.ProfileProblem
import com.example.roy.domain.profile.ProfileOverview
import com.example.roy.domain.location.DeviceLocationResult

internal enum class ProfileEditor { Identity, Password }
internal enum class ProfileSettingsSection { Identity, Account, Security }
internal enum class ProfilePage { Overview, Settings, Identity, Account, Security }

internal data class ProfileViewState(
    val overview: ProfileOverview? = null,
    val isOverviewLoading: Boolean = false,
    val overviewError: ProfileProblem? = null,
    val isFavoritesEditorOpen: Boolean = false,
    val favoriteSportKeysDraft: Set<String> = emptySet(),
    val isFavoritesSaving: Boolean = false,
    val favoritesError: ProfileProblem? = null,
    val isLocating: Boolean = false,
    val isLocationAllowed: Boolean = false,
    val locationProblem: DeviceLocationResult? = null,
    val user: AuthUser? = null,
    val editor: ProfileEditor? = null,
    val nameDraft: String = "",
    val currentPassword: String = "",
    val newPassword: String = "",
    val deletionPassword: String = "",
    val avatar: ProfileAvatar.Image? = null,
    val policy: PrivacyPolicy? = null,
    val isPolicyRefreshing: Boolean = false,
    val operation: ProfileOperation? = null,
    val dialog: ProfileDialog? = null,
    val error: ProfileProblem? = null,
    val failedOperation: ProfileOperation? = null,
    val notice: ProfileNotice? = null,
    val isPickerPending: Boolean = false,
    val isOnline: Boolean = true,
    val hasAvatar: Boolean = false,
    val isDeletionUncertain: Boolean = false,
    val isCached: Boolean = false,
) {
    val canEditFavorites get() = canSubmit && overview != null && !isFavoritesSaving && !isOverviewLoading && !isLocating
    val canSaveFavorites get() = canEditFavorites && favoriteSportKeysDraft != overview?.favoriteSports?.map { it.key }?.toSet()
    val canEdit get() = user != null && operation == null && !isPickerPending && !isDeletionUncertain && !isFavoritesSaving
    val canSubmit get() = canEdit && isOnline && !isCached
    val canSaveName get() = canSubmit && nameDraft.trim() != user?.displayName && nameDraft.trim().validSize(1..AuthInputLimits.DisplayName)
    val isNameInvalid get() = user != null && nameDraft != user.displayName && !nameDraft.trim().validSize(1..AuthInputLimits.DisplayName)
    val canChangePassword get() = canSubmit && currentPassword.validSize(1..AuthInputLimits.Password) && newPassword.validSize(8..AuthInputLimits.Password)
    val canDelete get() = canSubmit && deletionPassword.validSize(1..AuthInputLimits.Password)

    override fun toString() = "ProfileViewState(redacted)"
}
