package com.example.roy.presentation.legal

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class LegalViewModelTest {
    private val privacyPart = """
        ## Часть II. Политика обработки персональных данных

        ### 8. Оператор
        Полные сведения об операторе.

        ### 9. Данные и цели
        - Имя и возраст.
        - Геоданные и материалы чатов.

        ### 16. Редакции политики
        Порядок изменения документа.

        ## Приложение. Статус подготовки
        Перечень незавершённых процедур.

        ### Предлагаемый порядок участия законного представителя
        Полная модель согласия представителя.

        ## Приложение. Источники и пределы проверки
        Последний абзац со всеми источниками.
    """.trimIndent()

    private val revision = "Редакция проекта: 29 ноября 2026 года."
    private val fullDocument get() = "# Общий документ\n\n$revision\n\nПроект документа.\n\n" +
        "## Часть I. Условия использования\n\nУсловия сервиса.\n\n$privacyPart"

    @Test
    fun privacyKeepsRevisionCompletePartAndEveryAppendixWithoutTerms() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val model = LegalViewModel(LegalSection.Privacy, "", "v1") { fullDocument }
            runCurrent()
            assertFalse(model.viewState.value.hasLoadError)
            assertFalse(model.viewState.value.isLoading)
            assertEquals("$revision\n\n$privacyPart", model.viewState.value.document)
            assertFalse(model.viewState.value.document.contains("Условия сервиса."))
        } finally { Dispatchers.resetMain() }
    }

    @Test
    fun privacyMissingMarkerShowsErrorAndRetryLoadsCompleteText() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            var source = "# Общий документ\n\nТолько условия"
            val model = LegalViewModel(LegalSection.Privacy, "", "v1") { source }
            runCurrent()
            assertTrue(model.viewState.value.hasLoadError)
            assertEquals("", model.viewState.value.document)
            source = fullDocument
            model.handleEvent(LegalViewEvent.OnRetry)
            runCurrent()
            assertFalse(model.viewState.value.hasLoadError)
            assertEquals("$revision\n\n$privacyPart", model.viewState.value.document)
        } finally { Dispatchers.resetMain() }
    }

    @Test
    fun retryLoadsDocumentAfterReadFailure() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            var attempts = 0
            val model = LegalViewModel(LegalSection.Terms, "https://example.test/policy", "v1") {
                if (++attempts == 1) error("Read failure")
                fullDocument
            }
            runCurrent()
            assertTrue(model.viewState.value.hasLoadError)
            assertFalse(model.viewState.value.isLoading)
            model.handleEvent(LegalViewEvent.OnRetry)
            runCurrent()
            assertFalse(model.viewState.value.hasLoadError)
            assertEquals(fullDocument, model.viewState.value.document)
        } finally { Dispatchers.resetMain() }
    }

    @Test
    fun emptyDocumentShowsRecoverableErrorForBothSections() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            LegalSection.entries.forEach { section ->
                val model = LegalViewModel(section, "", "v1") { " \n " }
                runCurrent()
                assertTrue(model.viewState.value.hasLoadError)
                assertFalse(model.viewState.value.isLoading)
                assertEquals("", model.viewState.value.document)
            }
        } finally { Dispatchers.resetMain() }
    }

    @Test
    fun cancellationIsNotConvertedToReadError() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val model = LegalViewModel(LegalSection.Privacy, "", "v1") {
                throw CancellationException("Reader closed")
            }
            runCurrent()
            assertFalse(model.viewState.value.hasLoadError)
            assertEquals("", model.viewState.value.document)
        } finally { Dispatchers.resetMain() }
    }

    @Test
    fun readingPrivacyPreservesPublishedVersionAndExactOutgoingUrl() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val url = "https://example.test/api/v1/legal/privacy/document"
            val model = LegalViewModel(LegalSection.Privacy, url, "server-version") { fullDocument }
            runCurrent()
            assertEquals("server-version", model.viewState.value.publishedVersion)
            val nextAction = async { model.viewAction.first() }
            model.handleEvent(LegalViewEvent.OnOpenPublished)
            runCurrent()
            assertEquals(url, assertIs<LegalViewAction.OpenPublished>(nextAction.await()).url)
        } finally { Dispatchers.resetMain() }
    }
}
