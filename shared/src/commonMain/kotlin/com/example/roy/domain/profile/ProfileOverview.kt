package com.example.roy.domain.profile

import kotlin.time.Instant

internal data class ProfileSport(val key: String, val label: String)

internal data class ProfileNearbyGroups(val count: Long, val sports: List<ProfileSport>)

internal data class ProfileNextMeeting(val startsAt: Instant, val address: String)

/** Server-calculated profile activity; null nearbyGroups means no authorized location was supplied. */
internal data class ProfileOverview(
    val favoriteSports: List<ProfileSport>,
    val availableSports: List<ProfileSport>,
    val meetingCount: Long,
    val recentMeetingCount: Long,
    val nearbyGroups: ProfileNearbyGroups?,
    val nextMeeting: ProfileNextMeeting?,
)
