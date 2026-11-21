package com.example.roy.presentation.filters

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.roy.domain.points.TopicPreset
import com.example.roy.presentation.components.preview.RoyPreviewSurface as RoyTheme

@Preview
@Composable
private fun MapFilterLightPreview() = FilterPreview(dark = false)

@Preview
@Composable
private fun MapFilterDarkPreview() = FilterPreview(dark = true)

@Preview(name = "Compact large text", widthDp = 320, heightDp = 640, fontScale = 2f)
@Composable
private fun MapFilterLargeTextPreview() = FilterPreview(dark = false)

@Composable
private fun FilterPreview(dark: Boolean) {
    RoyTheme(darkTheme = dark) {
        MapFilterView(
            MapFilterViewState(
                topicKey = "football", customLabel = "", peopleMin = "0", peopleMax = "50",
                presets = listOf(
                    TopicPreset("football", "Футбол"), TopicPreset("basketball", "Баскетбол"),
                    TopicPreset("running", "Совместная пробежка по набережной"), TopicPreset("other", "Другое"),
                ), isLoadingPresets = false,
            ),
            eventHandler = {},
        )
    }
}
