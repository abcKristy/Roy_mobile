package com.example.roy.data.auth

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.update

internal enum class RecoveryMessage { Request, ProfileOverview, NearbyMeetings, Offline }

/** Keeps a failed call attached to its original coroutine and request, including any idempotency key. */
internal class RecoveringHttpTransport(val background: AuthHttpTransport) : AuthHttpTransport {
    private val pending = MutableStateFlow<List<Failure>>(emptyList())
    val failures = pending.asStateFlow()

    internal class Failure(val message: RecoveryMessage, val retry: CompletableDeferred<Unit> = CompletableDeferred())

    /** Release the waiting calls together when a screen loads multiple resources in parallel. */
    fun retry(): Boolean {
        val failures = pending.getAndUpdate { emptyList() }
        failures.forEach { it.retry.complete(Unit) }
        return failures.isNotEmpty()
    }

    override suspend fun execute(request: AuthHttpRequest): AuthHttpResponse? {
        val path = request.url.substringBefore('?').substringAfter("/api/v1/", "")
        if (path.isEmpty() || path in backgroundPaths || path.endsWith("/read-cursor") ||
            (path.startsWith("users/") && path.endsWith("/avatar"))
        ) return background.execute(request)

        val message = when (path) {
            "me/overview" -> RecoveryMessage.ProfileOverview
            "meetings/nearby" -> RecoveryMessage.NearbyMeetings
            else -> RecoveryMessage.Request
        }
        var response = background.execute(request)
        while (response == null || response.status == 500) {
            val failure = Failure(if (response == null) RecoveryMessage.Offline else message)
            pending.update { it + failure }
            try {
                failure.retry.await()
            } finally {
                pending.update { it - failure }
            }

            // The account may already be gone. Verify the result instead of submitting another deletion.
            if (path == "me/deletion") {
                val verification = execute(AuthHttpRequest(
                    AuthHttpMethod.Get, request.url.removeSuffix("/deletion"), null, request.accessToken,
                ))
                return if (verification?.status == 401) verification else response
            }
            response = background.execute(request)
        }
        return response
    }

    private companion object {
        val backgroundPaths = setOf("me/notification-location", "me/notifications/unread-count")
    }
}
