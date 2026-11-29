package com.example.roy.domain.meetings

import com.example.roy.domain.auth.AuthResult
import com.example.roy.domain.map.Position
import kotlin.time.Instant

/** Public discovery summaries only; membership-protected meeting details stay in MeetingRepository. */
internal data class NearbyMeeting(
    val proposalId: String,
    val pointId: String,
    val topicId: String,
    val chatId: String,
    val topicLabel: String,
    val startsAt: Instant,
    val endsAt: Instant,
    val goingCount: Int,
    val distanceMeters: Double,
)

internal data class NearbyMeetingPage(val items: List<NearbyMeeting>, val hasMore: Boolean)

internal fun interface NearbyMeetingRepository {
    suspend fun nearby(center: Position, token: String): AuthResult<NearbyMeetingPage>
}
