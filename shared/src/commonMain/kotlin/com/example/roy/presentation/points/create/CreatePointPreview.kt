package com.example.roy.presentation.points.create

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.roy.domain.map.Position
import com.example.roy.domain.points.CreatePointDraft
import com.example.roy.domain.points.PointAddressSource
import com.example.roy.domain.points.PointTopicInput
import com.example.roy.domain.points.TopicPreset
import com.example.roy.presentation.components.preview.AppPreviewSurface as AppTheme

@Preview(name = "Create point light")
@Composable
internal fun CreatePointLightPreview() = PreviewCreatePoint(darkTheme = false)

@Preview(name = "Create point dark")
@Composable
internal fun CreatePointDarkPreview() = PreviewCreatePoint(darkTheme = true)

@Preview(name = "Review point light")
@Composable
private fun CreatePointReviewLightPreview() = PreviewCreatePoint(false, CreatePointStep.Review)

@Preview(name = "Review point dark")
@Composable
private fun CreatePointReviewDarkPreview() = PreviewCreatePoint(true, CreatePointStep.Review)

@Preview(name = "Publishing point light")
@Composable
private fun CreatePointPublishingLightPreview() = PreviewCreatePoint(false, CreatePointStep.Review, isSubmitting = true)

@Preview(name = "Publishing point dark")
@Composable
private fun CreatePointPublishingDarkPreview() = PreviewCreatePoint(true, CreatePointStep.Review, isSubmitting = true)

@Preview(name = "Uncertain point light")
@Composable
private fun CreatePointErrorLightPreview() = PreviewCreatePoint(false, CreatePointStep.Review, hasUncertainAttempt = true)

@Preview(name = "Uncertain point dark")
@Composable
private fun CreatePointErrorDarkPreview() = PreviewCreatePoint(true, CreatePointStep.Review, hasUncertainAttempt = true)

@Preview(name = "Compact large text", widthDp = 320, heightDp = 640, fontScale = 2f)
@Composable
private fun CreatePointLargeTextPreview() = PreviewCreatePoint(darkTheme = false)

@Composable
private fun PreviewCreatePoint(
    darkTheme: Boolean,
    step: CreatePointStep = CreatePointStep.Topics,
    isSubmitting: Boolean = false,
    hasUncertainAttempt: Boolean = false,
) {
    AppTheme(darkTheme = darkTheme) {
        val state = CreatePointViewState(
            draft = CreatePointDraft(
                Position(55.7512, 37.6184),
                PointTopicInput("football"),
                "Площадь Революции, 2",
                PointAddressSource.Manual,
            ),
            step = step,
            isSubmitting = isSubmitting,
            hasUncertainAttempt = hasUncertainAttempt,
            issue = if (hasUncertainAttempt) CreatePointIssue.Connection else null,
            presets = listOf(TopicPreset("football", "Футбол"), TopicPreset("volleyball", "Волейбол")),
            isLoadingPresets = false,
            isLoadingContext = false,
            suggestionStatus = AddressSuggestionStatus.None,
            canPublish = !isSubmitting,
        )
        CreatePointView(state, resolveCreatePointText(state)) {}
    }
}
