package com.example.roy.data.legal

import com.example.roy.data.auth.AuthHttpMethod
import com.example.roy.data.auth.AuthHttpRequest
import com.example.roy.data.auth.AuthHttpTransport
import com.example.roy.domain.legal.LegalDocumentLoader
import com.example.roy.domain.legal.LegalDocumentUnavailable
import kotlin.io.encoding.Base64

internal class LegalDocumentRemoteDataSource(
    private val origin: String,
    private val transport: AuthHttpTransport,
) : LegalDocumentLoader {
    override suspend fun load(url: String, version: String): String {
        val documentOrigin = url.removeSuffix(PATH)
        if (!url.endsWith(PATH) || (documentOrigin != origin.trimEnd('/') &&
                !HTTPS_ORIGIN.matches(documentOrigin)) || version.isBlank() || version.length > 512) {
            throw LegalDocumentUnavailable()
        }
        val tag = "\"${Base64.UrlSafe.encode(version.encodeToByteArray())}\""
        val response = transport.execute(AuthHttpRequest(
            method = AuthHttpMethod.Get,
            url = url,
            body = null,
            accessToken = null,
            maxResponseBytes = MAX_DOCUMENT_BYTES,
            headers = mapOf("Accept" to "text/markdown, text/plain", "If-Match" to tag),
            isBinaryResponseExpected = true,
        )) ?: throw LegalDocumentUnavailable()
        val bytes = response.binaryBody ?: throw LegalDocumentUnavailable()
        val type = response.contentType?.substringBefore(';')?.trim()?.lowercase()
        if (response.status != 200 || response.etag != tag ||
            type !in setOf("text/markdown", "text/plain") || bytes.size > MAX_DOCUMENT_BYTES) {
            throw LegalDocumentUnavailable()
        }
        return bytes.decodeToString(throwOnInvalidSequence = true).also {
            if (it.isBlank()) throw LegalDocumentUnavailable()
        }
    }

    private companion object {
        const val PATH = "/api/v1/legal/privacy/document"
        const val MAX_DOCUMENT_BYTES = 1024 * 1024
        val HTTPS_ORIGIN = Regex("""https://[A-Za-z0-9.-]+(?::[0-9]{1,5})?""")
    }
}
