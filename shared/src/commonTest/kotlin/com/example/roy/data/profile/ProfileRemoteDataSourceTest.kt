package com.example.roy.data.profile

import com.example.roy.data.auth.AuthHttpMethod
import com.example.roy.data.auth.AuthHttpRequest
import com.example.roy.data.auth.AuthHttpResponse
import com.example.roy.data.auth.AuthHttpTransport
import com.example.roy.domain.auth.AuthResult
import com.example.roy.domain.profile.MAX_PROFILE_AVATAR_BYTES
import com.example.roy.domain.profile.PickImageResult
import com.example.roy.domain.profile.ProfileAvatar
import com.example.roy.domain.profile.ProfileProblem
import com.example.roy.domain.profile.ProfileResult
import com.example.roy.domain.profile.ProfileOverview
import com.example.roy.domain.profile.ProfileSport
import com.example.roy.domain.map.Position
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class ProfileRemoteDataSourceTest {
    @Test
    fun overviewUsesOptionalCoordinatePairAndMapsRealSummary() = runTest {
        val transport = RecordingTransport(AuthHttpResponse(200, """
            {"favoriteSports":[{"key":"running","label":"Бег"}],"availableSports":[{"key":"running","label":"Бег"}],
             "meetingCount":12,"recentMeetingCount":3,"nearbyGroups":{"count":4,"sports":[{"key":"running","label":"Бег"}]},
             "nextMeeting":{"startsAt":"2026-12-01T15:30:00Z","address":"Парк"}}
        """.trimIndent()))
        val source = ProfileRemoteDataSource(ORIGIN, transport)
        val result = source.getOverview(Position(55.7, 37.6), "access")
        val overview = assertIs<ProfileResult.Value<ProfileOverview>>(assertIs<AuthResult.Success<*>>(result).value).value
        assertEquals(12L, overview.meetingCount)
        assertEquals(4L, overview.nearbyGroups?.count)
        assertEquals("Парк", overview.nextMeeting?.address)
        assertEquals("$ORIGIN/api/v1/me/overview?lat=55.7&lon=37.6", transport.requests.single().url)
        source.getOverview(null, "access")
        assertEquals("$ORIGIN/api/v1/me/overview", transport.requests.last().url)
    }

    @Test
    fun favoritesWriteUsesDedicatedPayloadAndCanonicalResponse() = runTest {
        val transport = RecordingTransport(AuthHttpResponse(200, """{"favoriteSports":[{"key":"running","label":"Бег"}]}"""))
        val result = ProfileRemoteDataSource(ORIGIN, transport).saveFavoriteSports(listOf("running"), "access")
        assertEquals(AuthResult.Success(ProfileResult.Value(listOf(ProfileSport("running", "Бег")))), result)
        assertEquals(AuthHttpMethod.Put, transport.requests.single().method)
        assertEquals("$ORIGIN/api/v1/me/favorite-sports", transport.requests.single().url)
        assertEquals("{\"sportKeys\":[\"running\"]}", transport.requests.single().body)
    }

    @Test
    fun malformedSummaryDoesNotBecomeZeroActivity() = runTest {
        val transport = RecordingTransport(AuthHttpResponse(200, """
            {"favoriteSports":[],"availableSports":[],"meetingCount":-1,"recentMeetingCount":0,"nearbyGroups":null,"nextMeeting":null}
        """.trimIndent()))
        assertEquals(AuthResult.Success(ProfileResult.Rejected(ProfileProblem.UnexpectedResponse)),
            ProfileRemoteDataSource(ORIGIN, transport).getOverview(null, "access"))
    }

    @Test
    fun nameWritesOnlyDisplayNameAndUsesCanonicalResponse() = runTest {
        val transport = RecordingTransport(AuthHttpResponse(200, """
            {"id":"$USER_ID","displayName":"Каноническое имя","phone":"+447700900200","ageYears":25,"createdAt":"2026-11-16T00:00:00Z"}
        """.trimIndent()))
        val result = ProfileRemoteDataSource(ORIGIN, transport).updateName("Имя", "access")
        val request = transport.requests.single()
        assertEquals(AuthHttpMethod.Patch, request.method)
        assertEquals("$ORIGIN/api/v1/me", request.url)
        assertEquals("{\"displayName\":\"Имя\"}", request.body)
        val user = assertIs<ProfileResult.Value<com.example.roy.domain.auth.AuthUser>>(assertIs<AuthResult.Success<*>>(result).value).value
        assertEquals("Каноническое имя", user.displayName)
        assertEquals(25, user.ageYears)
    }

    @Test
    fun profileMapsFieldErrorsFromOldAndNewServers() = runTest {
        val transport = RecordingTransport(null)
        val profile = ProfileRemoteDataSource(ORIGIN, transport)
        for (status in listOf(422, 400)) {
            transport.response = AuthHttpResponse(status, """{"error":{"code":"INVALID_FIELD","details":{"field":"displayName"}}}""")
            assertEquals(AuthResult.Success(ProfileResult.Rejected(ProfileProblem.InvalidName)), profile.updateName("", "access"))

            transport.response = AuthHttpResponse(status, """{"error":{"code":"INVALID_FIELD","details":{"field":"currentPassword"}}}""")
            assertEquals(
                AuthResult.Success(ProfileResult.Rejected(ProfileProblem.InvalidCurrentPassword)),
                profile.changePassword("", "replacement", "access"),
            )
        }
    }

    @Test
    fun multipartUploadUsesOneBinaryFilePartAndRejectsOversizedInputBeforeNetwork() = runTest {
        val transport = RecordingTransport(AuthHttpResponse(413, ""))
        val profile = ProfileRemoteDataSource(ORIGIN, transport)
        val image = PickImageResult.Selected(byteArrayOf(-1, -40, -1, 0), "image/jpeg")
        assertEquals(AuthResult.Success(ProfileResult.Rejected(ProfileProblem.TooLarge)), profile.uploadAvatar(image, "access"))
        val request = transport.requests.single()
        val contentType = assertNotNull(request.requestContentType)
        val boundary = contentType.substringAfter("boundary=")
        val bytes = assertNotNull(request.requestBytes)
        val text = bytes.decodeToString()
        assertTrue(text.startsWith("--$boundary\r\nContent-Disposition: form-data; name=\"file\";"))
        assertTrue(text.endsWith("\r\n--$boundary--\r\n"))
        assertTrue(bytes.toList().windowed(image.bytes.size).any { it == image.bytes.toList() })
        val huge = PickImageResult.Selected(ByteArray(MAX_PROFILE_AVATAR_BYTES + 1), "image/png")
        assertEquals(AuthResult.Success(ProfileResult.Rejected(ProfileProblem.TooLarge)), profile.uploadAvatar(huge, "access"))
        assertEquals(1, transport.requests.size)
    }

    @Test
    fun conditionalAvatarReadAndAmbiguousDeletionHaveDistinctTypedResults() = runTest {
        val transport = RecordingTransport(AuthHttpResponse(304, ""))
        val profile = ProfileRemoteDataSource(ORIGIN, transport)
        assertEquals(AuthResult.Success(ProfileResult.Value(ProfileAvatar.Unchanged)), profile.readAvatar(USER_ID, "\"v1\"", "access"))
        assertEquals("\"v1\"", transport.requests.single().headers["If-None-Match"])
        transport.response = null
        assertEquals(
            AuthResult.Success(ProfileResult.Rejected(ProfileProblem.DeletionUncertain)),
            profile.deleteAccount("current", true, "access"),
        )
        assertEquals(2, transport.requests.size)
        assertEquals(AuthHttpMethod.Post, transport.requests.last().method)
    }

    private class RecordingTransport(var response: AuthHttpResponse?) : AuthHttpTransport {
        val requests = mutableListOf<AuthHttpRequest>()
        override suspend fun execute(request: AuthHttpRequest): AuthHttpResponse? {
            requests += request
            return response
        }
    }

    private companion object {
        const val ORIGIN = "http://127.0.0.1:8083"
        const val USER_ID = "75ebc250-29ba-4495-abea-e662559afecc"
    }
}
