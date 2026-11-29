package com.example.roy.domain.legal

/** Loads the complete server document for the metadata version the user opened. */
internal fun interface LegalDocumentLoader {
    suspend fun load(url: String, version: String): String
}

internal class LegalDocumentUnavailable : Exception()
