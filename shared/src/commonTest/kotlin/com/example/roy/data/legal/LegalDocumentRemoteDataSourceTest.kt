package com.example.roy.data.legal

import com.example.roy.data.auth.AuthHttpRequest
import com.example.roy.data.auth.AuthHttpResponse
import com.example.roy.data.auth.AuthHttpTransport
import kotlin.io.encoding.Base64
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class LegalDocumentRemoteDataSourceTest {
    private val origin = "http://127.0.0.1:18080"
    private val url = "$origin/api/v1/legal/privacy/document"
    private val version = "draft-2026-11-29.1"
    private val tag = "\"${Base64.UrlSafe.encode(version.encodeToByteArray())}\""

    @Test
    fun readsExactCompleteUtf8BytesWithoutAuthAndBindsRequestedVersion() = runTest {
        val document = "# Условия и политика\r\n\r\n" + "Полный абзац.\n".repeat(10000) + "Последнее приложение.\n"
        var request: AuthHttpRequest? = null
        val source = LegalDocumentRemoteDataSource(origin, AuthHttpTransport {
            request = it
            AuthHttpResponse(200, "", binaryBody = document.encodeToByteArray(), contentType = "text/markdown; charset=UTF-8", etag = tag)
        })
        assertEquals(document, source.load(url, version))
        assertEquals(url, request?.url)
        assertEquals(tag, request?.headers?.get("If-Match"))
        assertNull(request?.accessToken)
        assertTrue(requireNotNull(request).maxResponseBytes > 65536)
    }

    @Test
    fun rejectsChangedVersionMissingTagInvalidUtf8HtmlAndEmptyWithoutFallback() = runTest {
        val valid = "Серверный документ".encodeToByteArray()
        val responses = listOf(
            AuthHttpResponse(412, ""),
            AuthHttpResponse(200, "", binaryBody = valid, contentType = "text/markdown", etag = "\"other\""),
            AuthHttpResponse(200, "", binaryBody = valid, contentType = "text/markdown"),
            AuthHttpResponse(200, "", binaryBody = byteArrayOf(0xc3.toByte(), 0x28), contentType = "text/plain", etag = tag),
            AuthHttpResponse(200, "", binaryBody = valid, contentType = "text/html", etag = tag),
            AuthHttpResponse(200, "", binaryBody = byteArrayOf(), contentType = "text/markdown", etag = tag),
            null,
        )
        responses.forEach { response ->
            val source = LegalDocumentRemoteDataSource(origin, AuthHttpTransport { response })
            assertFails { source.load(url, version) }
        }
    }

    @Test
    fun rejectsUnexpectedUrlsBeforeNetwork() = runTest {
        val source = LegalDocumentRemoteDataSource(origin, AuthHttpTransport { error("Must not request invalid URL") })
        listOf("file:///policy", "http://other.test/api/v1/legal/privacy/document", "$url?other=1").forEach {
            assertFails { source.load(it, version) }
        }
    }
}
