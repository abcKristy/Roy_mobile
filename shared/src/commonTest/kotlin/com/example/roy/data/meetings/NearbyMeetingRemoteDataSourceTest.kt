package com.example.roy.data.meetings

import com.example.roy.data.auth.AuthHttpMethod
import com.example.roy.data.auth.AuthHttpResponse
import com.example.roy.data.auth.AuthHttpTransport
import com.example.roy.domain.auth.AuthErrorCode
import com.example.roy.domain.auth.AuthResult
import com.example.roy.domain.map.Position
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class NearbyMeetingRemoteDataSourceTest {
    @Test
    fun requestsBoundedNearbyDiscoveryAndKeepsServerOrderAndActualFields() = runTest {
        val repository = NearbyMeetingRemoteDataSource("https://roy.test", AuthHttpTransport { request ->
            assertEquals(AuthHttpMethod.Get, request.method)
            assertEquals("https://roy.test/api/v1/meetings/nearby?lat=55.75&lon=37.61&radiusMeters=1000&limit=5", request.url)
            assertEquals("fixture", request.accessToken)
            AuthHttpResponse(200, page())
        })
        val result = assertIs<AuthResult.Success<com.example.roy.domain.meetings.NearbyMeetingPage>>(
            repository.nearby(Position(55.75, 37.61), "fixture"),
        ).value
        assertEquals("Футбол 5×5", result.items.single().topicLabel)
        assertEquals(8, result.items.single().goingCount)
        assertEquals(420.4, result.items.single().distanceMeters)
        assertEquals("2030-06-01T15:30:00Z", result.items.single().startsAt.toString())
        assertTrue(result.hasMore)
    }

    @Test
    fun emptyResponseIsSuccessfulAndDoesNotBecomeAnError() = runTest {
        val repository = NearbyMeetingRemoteDataSource("https://roy.test", AuthHttpTransport {
            AuthHttpResponse(200, """{"items":[],"hasMore":false}""")
        })
        val result = assertIs<AuthResult.Success<com.example.roy.domain.meetings.NearbyMeetingPage>>(
            repository.nearby(Position(0.0, 0.0), "fixture"),
        ).value
        assertTrue(result.items.isEmpty())
    }

    @Test
    fun preservesExpiredSessionForCoordinatedRefreshAndSafeNetworkFailure() = runTest {
        for ((response, code) in listOf(
            AuthHttpResponse(401, """{"error":{"code":"SESSION_EXPIRED"}}""") to AuthErrorCode.SessionExpired,
            AuthHttpResponse(503, "") to AuthErrorCode.ServiceUnavailable,
            null to AuthErrorCode.Network,
        )) {
            val repository = NearbyMeetingRemoteDataSource("https://roy.test", AuthHttpTransport { response })
            assertEquals(code, assertIs<AuthResult.Failure>(repository.nearby(Position(0.0, 0.0), "fixture")).error.code)
        }
    }

    @Test
    fun rejectsMalformedCountsDistanceIdentityAndIntervalsInsteadOfDisplayingThem() = runTest {
        for (body in listOf(
            page().replace("420.4", "-1"),
            page().replace("420.4", "1001"),
            page().replace("\"goingCount\":8", "\"goingCount\":-1"),
            page().replace("2030-06-01T16:30:00Z", "2030-06-01T14:30:00Z"),
            page().replace("11111111-1111-1111-1111-111111111111", "invalid"),
        )) {
            val repository = NearbyMeetingRemoteDataSource("https://roy.test", AuthHttpTransport { AuthHttpResponse(200, body) })
            assertEquals(AuthErrorCode.UnexpectedResponse,
                assertIs<AuthResult.Failure>(repository.nearby(Position(0.0, 0.0), "fixture")).error.code)
        }
    }

    private fun page() = """{"items":[{
        "proposalId":"11111111-1111-1111-1111-111111111111",
        "pointId":"22222222-2222-2222-2222-222222222222",
        "topicId":"33333333-3333-3333-3333-333333333333",
        "chatId":"44444444-4444-4444-4444-444444444444",
        "topicLabel":"Футбол 5×5","startsAt":"2030-06-01T15:30:00Z","endsAt":"2030-06-01T16:30:00Z",
        "goingCount":8,"distanceMeters":420.4}],"hasMore":true}"""
}
