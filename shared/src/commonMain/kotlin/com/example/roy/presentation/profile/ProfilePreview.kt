package com.example.roy.presentation.profile

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.roy.domain.auth.AuthUser
import com.example.roy.domain.profile.ProfileOverview
import com.example.roy.domain.profile.ProfileSport
import com.example.roy.domain.profile.ProfileNearbyGroups
import com.example.roy.domain.profile.ProfileNextMeeting
import com.example.roy.domain.profile.ProfileProblem
import com.example.roy.presentation.components.preview.AppPreviewSurface as AppTheme
import kotlin.time.Instant

private val previewUser = AuthUser("preview", "Анна", null, "+79991234567", 24, null, Instant.DISTANT_PAST)
private val previewSports = listOf(
    ProfileSport("football", "Футбол"), ProfileSport("running", "Бег"),
    ProfileSport("basketball", "Баскетбол"), ProfileSport("volleyball", "Волейбол"),
)
private val previewOverview = ProfileOverview(
    favoriteSports = previewSports,
    availableSports = previewSports,
    meetingCount = 12,
    recentMeetingCount = 3,
    nearbyGroups = ProfileNearbyGroups(4, previewSports),
    nextMeeting = ProfileNextMeeting(Instant.parse("2026-11-29T15:30:00Z"), "Парк Ходынское поле"),
)
private val previewState = ProfileViewState(user = previewUser, nameDraft = previewUser.displayName, overview = previewOverview)

@Preview(name = "Profile compact light", widthDp = 320, heightDp = 640, fontScale = 2f)
@Composable
private fun ProfileCompactLightPreview() = ProfileCompactPreview(false)

@Preview(name = "Profile compact dark", widthDp = 320, heightDp = 640, fontScale = 2f)
@Composable
private fun ProfileCompactDarkPreview() = ProfileCompactPreview(true)

@Composable
private fun ProfileCompactPreview(darkTheme: Boolean) {
    val user = AuthUser("preview", "Анна Александровна Тихонова", null, "+79991234567", 25, null, Instant.DISTANT_PAST)
    AppTheme(darkTheme = darkTheme) {
        ProfileView(previewState.copy(user = user, nameDraft = user.displayName, overview = previewOverview.copy(
            nextMeeting = ProfileNextMeeting(Instant.parse("2026-12-20T15:30:00Z"),
                "Парк Ходынское поле, спортивная площадка у центрального входа"),
        )), {}, unreadNotificationCount = 100L)
    }
}

@Preview(name = "Profile light", widthDp = 412, heightDp = 807)
@Composable
private fun ProfileLightPreview() {
    AppTheme(darkTheme = false) {
        ProfileView(previewState, {}, unreadNotificationCount = 0L)
    }
}

@Preview(name = "Profile dark", widthDp = 412, heightDp = 807)
@Composable
private fun ProfileDarkPreview() {
    AppTheme(darkTheme = true) {
        ProfileView(previewState, {}, unreadNotificationCount = 0L)
    }
}

@Preview(name = "Edit profile light")
@Composable
private fun ProfileEditorLightPreview() {
    AppTheme(darkTheme = false) {
        ProfileEditorDialog(
            ProfileViewState(user = previewUser, nameDraft = previewUser.displayName, editor = ProfileEditor.Identity),
            ProfileEditor.Identity, {},
        )
    }
}

@Preview(name = "Password editor dark")
@Composable
private fun ProfilePasswordDarkPreview() {
    AppTheme(darkTheme = true) {
        ProfileEditorDialog(
            ProfileViewState(user = previewUser, editor = ProfileEditor.Password),
            ProfileEditor.Password, {},
        )
    }
}

@Preview(name = "Edit profile dark")
@Composable
private fun ProfileEditorDarkPreview() {
    AppTheme(darkTheme = true) {
        ProfileEditorDialog(
            ProfileViewState(user = previewUser, nameDraft = previewUser.displayName, editor = ProfileEditor.Identity),
            ProfileEditor.Identity, {},
        )
    }
}

@Preview(name = "Password editor light")
@Composable
private fun ProfilePasswordLightPreview() {
    AppTheme(darkTheme = false) {
        ProfileEditorDialog(
            ProfileViewState(user = previewUser, editor = ProfileEditor.Password),
            ProfileEditor.Password, {},
        )
    }
}


@Preview(name = "Profile empty light", widthDp = 412, heightDp = 807)
@Composable
private fun ProfileEmptyLightPreview() = ProfileStatePreview(false, previewState.copy(
    overview = previewOverview.copy(favoriteSports = emptyList(), meetingCount = 0, recentMeetingCount = 0,
        nearbyGroups = ProfileNearbyGroups(0, emptyList()), nextMeeting = null),
))

@Preview(name = "Profile empty dark", widthDp = 412, heightDp = 807)
@Composable
private fun ProfileEmptyDarkPreview() = ProfileStatePreview(true, previewState.copy(
    overview = previewOverview.copy(favoriteSports = emptyList(), meetingCount = 0, recentMeetingCount = 0,
        nearbyGroups = null, nextMeeting = null),
))

@Preview(name = "Profile loading light", widthDp = 412, heightDp = 807)
@Composable
private fun ProfileLoadingLightPreview() = ProfileStatePreview(false, previewState.copy(overview = null, isOverviewLoading = true))

@Preview(name = "Profile loading dark", widthDp = 412, heightDp = 807)
@Composable
private fun ProfileLoadingDarkPreview() = ProfileStatePreview(true, previewState.copy(overview = null, isOverviewLoading = true))

@Preview(name = "Profile error light", widthDp = 412, heightDp = 807)
@Composable
private fun ProfileErrorLightPreview() = ProfileStatePreview(false, previewState.copy(overview = null, overviewError = ProfileProblem.Network))

@Preview(name = "Profile error dark", widthDp = 412, heightDp = 807)
@Composable
private fun ProfileErrorDarkPreview() = ProfileStatePreview(true, previewState.copy(overview = null, overviewError = ProfileProblem.Network))

@Preview(name = "Profile settings light", widthDp = 412, heightDp = 807)
@Composable
private fun ProfileSettingsLightPreview() = ProfileStatePreview(false, previewState, ProfilePage.Settings)

@Preview(name = "Profile settings dark", widthDp = 412, heightDp = 807)
@Composable
private fun ProfileSettingsDarkPreview() = ProfileStatePreview(true, previewState, ProfilePage.Settings)

@Preview(name = "Favorite sports light", widthDp = 412, heightDp = 807)
@Composable
private fun ProfileFavoritesLightPreview() = ProfileFavoritesPreview(false)

@Preview(name = "Favorite sports dark", widthDp = 412, heightDp = 807)
@Composable
private fun ProfileFavoritesDarkPreview() = ProfileFavoritesPreview(true)

@Composable
private fun ProfileFavoritesPreview(darkTheme: Boolean) {
    AppTheme(darkTheme = darkTheme) {
        ProfileFavoritesDialog(previewState.copy(isFavoritesEditorOpen = true,
            favoriteSportKeysDraft = setOf("football", "basketball")), {})
    }
}

@Composable
private fun ProfileStatePreview(darkTheme: Boolean, state: ProfileViewState, page: ProfilePage = ProfilePage.Overview) {
    AppTheme(darkTheme = darkTheme) { ProfileView(state, {}, page = page) }
}

@Preview(name = "Profile settings offline light", widthDp = 412, heightDp = 807)
@Composable
private fun ProfileSettingsOfflineLightPreview() = ProfileStatePreview(false,
    previewState.copy(isOnline = false, isCached = true), ProfilePage.Settings)

@Preview(name = "Profile settings account dark", widthDp = 412, heightDp = 807)
@Composable
private fun ProfileSettingsAccountDarkPreview() = ProfileStatePreview(true,
    previewState, ProfilePage.Account)

@Preview(name = "Profile settings offline dark", widthDp = 412, heightDp = 807)
@Composable
private fun ProfileSettingsOfflineDarkPreview() = ProfileStatePreview(true,
    previewState.copy(isOnline = false, isCached = true), ProfilePage.Settings)

@Preview(name = "Profile settings account light", widthDp = 412, heightDp = 807)
@Composable
private fun ProfileSettingsAccountLightPreview() = ProfileStatePreview(false,
    previewState, ProfilePage.Account)

@Preview(name = "Profile identity destination light", widthDp = 412, heightDp = 807)
@Composable
private fun ProfileIdentityDestinationLightPreview() = ProfileStatePreview(false, previewState, ProfilePage.Identity)

@Preview(name = "Profile identity destination dark", widthDp = 412, heightDp = 807)
@Composable
private fun ProfileIdentityDestinationDarkPreview() = ProfileStatePreview(true, previewState, ProfilePage.Identity)

@Preview(name = "Profile security destination light", widthDp = 412, heightDp = 807)
@Composable
private fun ProfileSecurityDestinationLightPreview() = ProfileStatePreview(false, previewState, ProfilePage.Security)

@Preview(name = "Profile security destination dark", widthDp = 412, heightDp = 807)
@Composable
private fun ProfileSecurityDestinationDarkPreview() = ProfileStatePreview(true, previewState, ProfilePage.Security)

@Preview(name = "Profile notifications destination light", widthDp = 412, heightDp = 807)
@Composable
private fun ProfileNotificationsDestinationLightPreview() = ProfileStatePreview(false, previewState, ProfilePage.Notifications)

@Preview(name = "Profile notifications destination dark", widthDp = 412, heightDp = 807)
@Composable
private fun ProfileNotificationsDestinationDarkPreview() = ProfileStatePreview(true, previewState, ProfilePage.Notifications)

@Preview(name = "Profile unread 1 light", widthDp = 412, heightDp = 807)
@Composable
private fun ProfileUnreadOneLightPreview() = ProfileNotificationCountPreview(false, 1L)

@Preview(name = "Profile unread 1 dark", widthDp = 412, heightDp = 807)
@Composable
private fun ProfileUnreadOneDarkPreview() = ProfileNotificationCountPreview(true, 1L)

@Preview(name = "Profile unread 99 light", widthDp = 412, heightDp = 807)
@Composable
private fun ProfileUnreadNinetyNineLightPreview() = ProfileNotificationCountPreview(false, 99L)

@Preview(name = "Profile unread 99 dark", widthDp = 412, heightDp = 807)
@Composable
private fun ProfileUnreadNinetyNineDarkPreview() = ProfileNotificationCountPreview(true, 99L)

@Preview(name = "Profile unread 99+ light", widthDp = 412, heightDp = 807)
@Composable
private fun ProfileUnreadOverflowLightPreview() = ProfileNotificationCountPreview(false, 100L)

@Preview(name = "Profile unread 99+ dark", widthDp = 412, heightDp = 807)
@Composable
private fun ProfileUnreadOverflowDarkPreview() = ProfileNotificationCountPreview(true, 100L)

@Preview(name = "Profile unread unknown light", widthDp = 412, heightDp = 807)
@Composable
private fun ProfileUnreadUnknownLightPreview() = ProfileNotificationCountPreview(false, null)

@Preview(name = "Profile unread unknown dark", widthDp = 412, heightDp = 807)
@Composable
private fun ProfileUnreadUnknownDarkPreview() = ProfileNotificationCountPreview(true, null)

@Preview(name = "Profile unread offline light", widthDp = 412, heightDp = 807)
@Composable
private fun ProfileUnreadOfflineLightPreview() = ProfileNotificationCountPreview(false, null, false)

@Preview(name = "Profile unread offline dark", widthDp = 412, heightDp = 807)
@Composable
private fun ProfileUnreadOfflineDarkPreview() = ProfileNotificationCountPreview(true, null, false)

@Composable
private fun ProfileNotificationCountPreview(darkTheme: Boolean, unreadCount: Long?, isOnline: Boolean = true) {
    AppTheme(darkTheme = darkTheme) {
        ProfileView(previewState.copy(isOnline = isOnline), {}, unreadNotificationCount = unreadCount)
    }
}

@Preview(name = "Profile narrow light", widthDp = 280, heightDp = 640)
@Composable
private fun ProfileNarrowLightPreview() = ProfileStatePreview(false, previewState)

@Preview(name = "Profile narrow dark", widthDp = 280, heightDp = 640)
@Composable
private fun ProfileNarrowDarkPreview() = ProfileStatePreview(true, previewState)

@Preview(name = "Profile offline cache light", widthDp = 412, heightDp = 807)
@Composable
private fun ProfileOverviewOfflineLightPreview() = ProfileStatePreview(false,
    previewState.copy(isOnline = false, isCached = true, overviewError = ProfileProblem.Network))

@Preview(name = "Profile offline cache dark", widthDp = 412, heightDp = 807)
@Composable
private fun ProfileOverviewOfflineDarkPreview() = ProfileStatePreview(true,
    previewState.copy(isOnline = false, isCached = true, overviewError = ProfileProblem.Network))

@Preview(name = "Profile location denied light", widthDp = 412, heightDp = 807)
@Composable
private fun ProfileLocationDeniedLightPreview() = ProfileStatePreview(false,
    previewState.copy(overview = previewOverview.copy(nearbyGroups = null),
        locationProblem = com.example.roy.domain.location.DeviceLocationResult.Denied))

@Preview(name = "Profile location denied dark", widthDp = 412, heightDp = 807)
@Composable
private fun ProfileLocationDeniedDarkPreview() = ProfileStatePreview(true,
    previewState.copy(overview = previewOverview.copy(nearbyGroups = null),
        locationProblem = com.example.roy.domain.location.DeviceLocationResult.Denied))
