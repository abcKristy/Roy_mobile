package com.example.roy.data.auth

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class RecoveringHttpTransportTest {
    @Test
    fun retryReplaysTheOriginalRequestOnlyAfterTheUserActs() = runTest {
        val calls = mutableListOf<AuthHttpRequest>()
        val transport = RecoveringHttpTransport {
            calls.add(it)
            AuthHttpResponse(if (calls.size == 1) 500 else 201, "")
        }
        val request = AuthHttpRequest(
            AuthHttpMethod.Post, "$BASE/points", "point", "token",
            headers = mapOf("Idempotency-Key" to "create-point"),
        )
        val result = async { transport.execute(request) }
        runCurrent()

        assertFalse(result.isCompleted)
        assertEquals(RecoveryMessage.Request, transport.failures.value.single().message)
        assertTrue(transport.retry())
        assertEquals(201, result.await()?.status)
        assertEquals(2, calls.size)
        assertSame(request, calls[1])
        assertTrue(transport.failures.value.isEmpty())
    }

    @Test
    fun retryRestartsAllFailedLoadsAndKeepsHttpClientErrorsInTheirForms() = runTest {
        val attempts = mutableMapOf<String, Int>()
        val transport = RecoveringHttpTransport {
            val count = attempts.getOrElse(it.url) { 0 } + 1
            attempts[it.url] = count
            when {
                it.url.endsWith("/me") -> AuthHttpResponse(401, "")
                count == 1 -> null
                else -> AuthHttpResponse(200, "")
            }
        }
        val profile = async { transport.execute(get("me/overview")) }
        val nearby = async { transport.execute(get("meetings/nearby")) }
        runCurrent()

        assertEquals(401, transport.execute(get("me"))?.status)
        assertEquals(listOf(RecoveryMessage.Offline, RecoveryMessage.Offline), transport.failures.value.map { it.message })
        assertTrue(transport.retry())
        assertEquals(200, profile.await()?.status)
        assertEquals(200, nearby.await()?.status)
        assertFalse(transport.retry())
    }

    @Test
    fun cancellationDropsTheRetryAndBackgroundCounterDoesNotBlockTheScreen() = runTest {
        val transport = RecoveringHttpTransport { AuthHttpResponse(500, "") }
        assertEquals(500, transport.execute(get("me/notifications/unread-count"))?.status)
        assertTrue(transport.failures.value.isEmpty())

        val load = async { transport.execute(get("me/overview?lat=42")) }
        runCurrent()
        assertEquals(RecoveryMessage.ProfileOverview, transport.failures.value.single().message)
        load.cancelAndJoin()
        assertFalse(transport.retry())
    }

    @Test
    fun retryChecksTheAccountAfterAnUncertainDeletion() = runTest {
        val calls = mutableListOf<AuthHttpMethod>()
        val transport = RecoveringHttpTransport {
            calls.add(it.method)
            AuthHttpResponse(if (it.method == AuthHttpMethod.Post) 500 else 401, "")
        }
        val result = async {
            transport.execute(AuthHttpRequest(AuthHttpMethod.Post, "$BASE/me/deletion", "confirm", "token"))
        }
        runCurrent()

        assertTrue(transport.retry())
        assertEquals(401, result.await()?.status)
        assertEquals(listOf(AuthHttpMethod.Post, AuthHttpMethod.Get), calls)
    }

    private fun get(path: String) = AuthHttpRequest(AuthHttpMethod.Get, "$BASE/$path", null, "token")

    private companion object {
        const val BASE = "http://127.0.0.1/api/v1"
    }
}
