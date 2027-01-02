package com.example.roy.data.chat

import com.example.roy.data.auth.AuthHttpResponse
import com.example.roy.data.auth.AuthHttpTransport
import com.example.roy.domain.auth.AuthErrorCode
import com.example.roy.domain.auth.AuthResult
import com.example.roy.domain.chat.ChatReportReply
import com.example.roy.domain.chat.ChatSendReply
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class ChatMutationRemoteDataSourceTest {
    @Test
    fun mutationErrorsPreserveFieldAndModerationMeaningAcrossStatuses() = runTest {
        val chatId = "aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa"
        val targetId = "bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbbb"
        val key = "cccccccc-cccc-4ccc-8ccc-cccccccccccc"
        var response = AuthHttpResponse(422, error("INVALID_FIELD"))
        val transport = AuthHttpTransport { response }
        val chat = ChatWriteRemoteDataSource("http://127.0.0.1:8080", transport)

        assertEquals(AuthResult.Success(ChatSendReply.InvalidText), chat.send(chatId, "", key, "access"))
        response = AuthHttpResponse(400, error("INVALID_FIELD", """{"field":"text"}"""))
        assertEquals(AuthResult.Success(ChatSendReply.InvalidText), chat.send(chatId, "", key, "access"))
        response = AuthHttpResponse(400, error("INVALID_FIELD", """{"field":"Idempotency-Key"}"""))
        assertIs<AuthResult.Failure>(chat.send(chatId, "text", key, "access"))
        response = AuthHttpResponse(400, error("MESSAGE_REJECTED_PATTERN", """{"category":"phone_or_url_or_profanity"}"""))
        assertEquals(AuthResult.Success(ChatSendReply.Rejected("phone_or_url_or_profanity")), chat.send(chatId, "text", key, "access"))

        response = AuthHttpResponse(400, error("INVALID_FIELD", """{"field":"reasonText"}"""))
        assertEquals(AuthResult.Success(ChatReportReply.InvalidReason), chat.report(chatId, targetId, "", key, "access"))
        response = AuthHttpResponse(400, error("INVALID_FIELD", """{"field":"targetUserId"}"""))
        assertIs<AuthResult.Failure>(chat.report(chatId, targetId, "reason", key, "access"))

        response = AuthHttpResponse(400, error("INVALID_FIELD", """{"field":"lastReadMessageSeq"}"""))
        val list = ChatListRemoteDataSource("http://127.0.0.1:8080", transport)
        assertEquals(AuthErrorCode.InvalidField, assertIs<AuthResult.Failure>(list.advance(chatId, 10, "access")).error.code)
    }

    private fun error(code: String, details: String = "null") =
        """{"error":{"code":"$code","details":$details}}"""
}
