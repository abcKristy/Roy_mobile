package com.example.roy.presentation.filters

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.roy.domain.points.TopicPreset
import com.example.roy.presentation.components.preview.AppPreviewSurface as AppTheme

@Preview(name = "Default light", widthDp = 412, heightDp = 740)
@Composable
private fun MapFilterLightPreview() = FilterPreview(dark = false)

@Preview(name = "Default dark", widthDp = 412, heightDp = 740)
@Composable
private fun MapFilterDarkPreview() = FilterPreview(dark = true)

@Preview(name = "Selected sport", widthDp = 412, heightDp = 740)
@Composable
private fun MapFilterSelectedPreview() = FilterPreview(dark = false, topic = "football")

@Preview(name = "Selected people", widthDp = 412, heightDp = 740)
@Composable
private fun MapFilterPeoplePreview() = FilterPreview(dark = false, topic = "football", min = "6", max = "20")

@Preview(name = "Compact large text", widthDp = 320, heightDp = 640, fontScale = 2f)
@Composable
private fun MapFilterLargeTextPreview() = FilterPreview(dark = false)

@Composable
private fun FilterPreview(dark: Boolean, topic: String? = null, min: String = "0", max: String = "50") {
    AppTheme(darkTheme = dark) {
        MapFilterView(
            MapFilterViewState(
                topicKey = topic, customLabel = "", peopleMin = min, peopleMax = max,
                presets = listOf(
                    TopicPreset("football", "Футбол"), TopicPreset("basketball", "Баскетбол"),
                    TopicPreset("running", "Пробежка"), TopicPreset("volleyball", "Волейбол"),
                ), isLoadingPresets = false,
            ),
            eventHandler = {},
        )
    }
}
