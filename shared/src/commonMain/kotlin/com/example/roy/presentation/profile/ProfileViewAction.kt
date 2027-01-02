package com.example.roy.presentation.profile

import com.example.roy.domain.profile.ProfileNearbyPoint


internal sealed class ProfileViewAction {
    data object OpenSettings : ProfileViewAction()
    data class OpenSection(val section: ProfileSettingsSection) : ProfileViewAction()
    data class OpenNearbyGroups(val points: List<ProfileNearbyPoint>) : ProfileViewAction()
    data object OpenAbout : ProfileViewAction()
    data object GoBack : ProfileViewAction()
    data object OpenNotifications : ProfileViewAction()
    data object OpenNotificationSettings : ProfileViewAction()
    data class OpenImagePicker(val source: ProfileImageSource) : ProfileViewAction()
}
