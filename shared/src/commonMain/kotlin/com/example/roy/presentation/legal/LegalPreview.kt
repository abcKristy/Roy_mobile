package com.example.roy.presentation.legal

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.roy.presentation.theme.AppTheme

@Preview(name = "Privacy light")
@Composable
internal fun LegalPrivacyLightPreview() {
    LegalPreviewContent(LegalSection.Privacy, false)
}

@Preview(name = "Privacy dark", fontScale = 2f)
@Composable
internal fun LegalPrivacyDarkPreview() {
    LegalPreviewContent(LegalSection.Privacy, true)
}

@Preview(name = "Terms light")
@Composable
internal fun LegalTermsLightPreview() {
    LegalPreviewContent(LegalSection.Terms, false)
}

@Preview(name = "Terms dark")
@Composable
internal fun LegalTermsDarkPreview() {
    LegalPreviewContent(LegalSection.Terms, true)
}

@Composable
private fun LegalPreviewContent(section: LegalSection, dark: Boolean) {
    AppTheme(darkTheme = dark) {
        LegalView(
            viewState = LegalViewState(
                section = section,
                publishedVersion = "preview",
                isPublishedAvailable = true,
                document = if (section == LegalSection.Privacy) {
                    "Редакция проекта: 29 ноября 2026 года.\n\n## Часть II. Политика обработки персональных данных\n\n### Оператор и область действия\n\nПолный текст политики.\n\n## Приложение. Статус подготовки\n\nУсловия участия законного представителя."
                } else {
                    "Редакция проекта: 29 ноября 2026 года.\n\n## Часть I. Условия использования\n\nПолный текст условий.\n\n## Часть II. Политика обработки персональных данных\n\nПолный текст политики."
                },
            ),
            copy = legalCopy(section, "preview"),
            eventHandler = {},
        )
    }
}

@Preview(name = "Long privacy light")
@Composable
internal fun LegalLongPrivacyLightPreview() = LegalLongContentPreview(false)

@Preview(name = "Long privacy dark", fontScale = 2f)
@Composable
internal fun LegalLongPrivacyDarkPreview() = LegalLongContentPreview(true)

@Composable
private fun LegalLongContentPreview(dark: Boolean) {
    AppTheme(darkTheme = dark) {
        LegalView(
            viewState = LegalViewState(
                section = LegalSection.Privacy,
                publishedVersion = "preview",
                isPublishedAvailable = true,
                document = List(40) { "## Раздел ${it + 1}\n\nТекст политики доступен для чтения и выделения." }.joinToString("\n\n"),
            ),
            copy = legalCopy(LegalSection.Privacy, "preview"),
            eventHandler = {},
        )
    }
}
