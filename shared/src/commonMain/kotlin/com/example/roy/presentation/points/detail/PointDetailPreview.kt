package com.example.roy.presentation.points.detail

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.roy.domain.map.Point
import com.example.roy.domain.map.PointTopic
import com.example.roy.domain.map.Position
import com.example.roy.presentation.components.preview.RoyPreviewSurface as RoyTheme
import kotlin.time.Instant

@Preview
@Composable
private fun PointDetailLightPreview() = DetailPreview(isDark = false)

@Preview
@Composable
private fun PointDetailDarkPreview() = DetailPreview(isDark = true)

@Preview(name = "Compact large text", widthDp = 320, heightDp = 640, fontScale = 2f)
@Composable
private fun PointDetailLargeTextPreview() = DetailPreview(isDark = false)

@Composable
private fun DetailPreview(isDark: Boolean, isGone: Boolean = false, isCatalogue: Boolean = false) {
    val created = Instant.parse("2026-11-15T00:00:00Z")
    val state = PointDetailState(
        point = Point(
            id = "point",
            position = Position(55.76, 37.62),
            address = "Ленинский проспект, 51",
            addressSource = "manual",
            peopleCount = 11,
            topics = listOf(
                PointTopic("first", "other", "Шахматы и настольные игры во дворе", 8, "first-chat"),
                PointTopic("second", "football", "Футбол", 5, "second-chat"),
            ),
            createdAt = created,
            updatedAt = created,
        ),
        selectedTopicId = "first",
        memberChatIds = setOf("first-chat"),
        isAuthorized = true,
        isMembershipKnown = true,
        isLoading = false,
    )
    RoyTheme(darkTheme = isDark) {
        val previewState = if (isGone) state.copy(point = null, isGone = true) else state
        if (isCatalogue) {
            val catalogueState = previewState.copy(
                isAddSheetOpen = true,
                presetKey = "football",
                presets = listOf(
                    com.example.roy.domain.points.TopicPreset("football", "Футбол"),
                    com.example.roy.domain.points.TopicPreset("volleyball", "Волейбол"),
                    com.example.roy.domain.points.TopicPreset("basketball", "Баскетбол"),
                    com.example.roy.domain.points.TopicPreset("other", "Другая тема"),
                ),
            )
            AddTopicCatalogue(catalogueState, pointDetailStrings(catalogueState)) {}
        } else {
            val strings = pointDetailStrings(previewState)
            PointDetailView(previewState, strings, {}) {
                previewState.point?.let { point ->
                    // Tooling shows the honest offline fallback; native map rendering needs runtime acceptance.
                    PointLocationPreview(point, null, strings.mapDescription, strings.mapLoading, strings.mapUnavailable, onOpenAttribution = {})
                }
            }
        }
    }
}

@Preview
@Composable
private fun RemovedPointLightPreview() = DetailPreview(isDark = false, isGone = true)

@Preview
@Composable
private fun RemovedPointDarkPreview() = DetailPreview(isDark = true, isGone = true)

@Preview
@Composable
private fun TopicCatalogueLightPreview() = DetailPreview(isDark = false, isCatalogue = true)

@Preview
@Composable
private fun TopicCatalogueDarkPreview() = DetailPreview(isDark = true, isCatalogue = true)