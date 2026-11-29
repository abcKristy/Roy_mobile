package com.example.roy.data.meetings

import com.example.roy.data.auth.AuthHttpMethod
import com.example.roy.data.auth.AuthHttpRequest
import com.example.roy.data.auth.AuthHttpTransport
import com.example.roy.data.auth.AuthJson
import com.example.roy.data.auth.ErrorEnvelopeDto
import com.example.roy.domain.auth.AuthError
import com.example.roy.domain.auth.AuthErrorCode
import com.example.roy.domain.auth.AuthResult
import com.example.roy.domain.map.Position
import com.example.roy.domain.meetings.NearbyMeeting
import com.example.roy.domain.meetings.NearbyMeetingPage
import com.example.roy.domain.meetings.NearbyMeetingRepository
import kotlinx.serialization.Serializable
import kotlin.time.Instant

internal class NearbyMeetingRemoteDataSource(
    origin: String,
    private val transport: AuthHttpTransport,
) : NearbyMeetingRepository {
    private val base = origin.trimEnd('/')

    override suspend fun nearby(center: Position, token: String): AuthResult<NearbyMeetingPage> {
        val response = transport.execute(AuthHttpRequest(
            AuthHttpMethod.Get,
            "$base/api/v1/meetings/nearby?lat=${center.latitude}&lon=${center.longitude}&radiusMeters=1000&limit=5",
            body = null,
            accessToken = token,
        )) ?: return failure(AuthErrorCode.Network)
        if (response.status != 200) {
            val code = try {
                AuthJson.decodeFromString<ErrorEnvelopeDto>(response.body).error.code
            } catch (_: IllegalArgumentException) { null }
            return failure(when {
                response.status == 401 && code == "SESSION_EXPIRED" -> AuthErrorCode.SessionExpired
                response.status == 401 && code == "AUTH_REQUIRED" -> AuthErrorCode.AuthRequired
                response.status == 429 -> AuthErrorCode.RateLimited
                response.status in 500..599 -> AuthErrorCode.ServiceUnavailable
                else -> AuthErrorCode.UnexpectedResponse
            })
        }
        return try {
            val page = AuthJson.decodeFromString<NearbyPageDto>(response.body)
            require(page.items.size <= 5)
            require(page.items.map { it.proposalId }.distinct().size == page.items.size)
            val meetings = page.items.map { it.toDomain() }
            require(meetings.zipWithNext().all { (a, b) -> a.distanceMeters <= b.distanceMeters })
            AuthResult.Success(NearbyMeetingPage(meetings, page.hasMore))
        } catch (_: IllegalArgumentException) {
            failure(AuthErrorCode.UnexpectedResponse)
        }
    }
}

@Serializable
private data class NearbyPageDto(val items: List<NearbyMeetingDto>, val hasMore: Boolean)

@Serializable
private data class NearbyMeetingDto(
    val proposalId: String,
    val pointId: String,
    val topicId: String,
    val chatId: String,
    val topicLabel: String,
    val startsAt: String,
    val endsAt: String,
    val goingCount: Int,
    val distanceMeters: Double,
) {
    fun toDomain(): NearbyMeeting {
        require(listOf(proposalId, pointId, topicId, chatId).all { UUID.matches(it) })
        require(topicLabel.isNotBlank() && goingCount >= 0)
        require(distanceMeters.isFinite() && distanceMeters in 0.0..1000.0)
        val start = Instant.parse(startsAt)
        val end = Instant.parse(endsAt)
        require(start < end)
        return NearbyMeeting(proposalId, pointId, topicId, chatId, topicLabel, start, end, goingCount, distanceMeters)
    }
}

private val UUID = Regex("[0-9a-fA-F]{8}(-[0-9a-fA-F]{4}){3}-[0-9a-fA-F]{12}")
private fun failure(code: AuthErrorCode) = AuthResult.Failure(AuthError(code))
