package com.example.roy.presentation.auth.success

import com.example.roy.domain.map.Position
import com.example.roy.domain.meetings.NearbyMeeting

internal data class AuthSuccessMeetingContext(val center: Position, val isUsingMapCenter: Boolean)

internal data class AuthSuccessViewState(
    val meetingContext: AuthSuccessMeetingContext? = null,
    val displayName: String? = null,
    val hasContinued: Boolean = false,
    val hasAnimationFinished: Boolean = false,
    val meetings: List<NearbyMeeting> = emptyList(),
    val isLoadingMeetings: Boolean = false,
    val hasMeetingsError: Boolean = false,
    val hasMoreMeetings: Boolean = false,
)
