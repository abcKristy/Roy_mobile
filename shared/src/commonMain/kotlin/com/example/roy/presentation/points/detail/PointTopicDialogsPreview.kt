package com.example.roy.presentation.points.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.roy.presentation.components.preview.RoyPreviewSurface
import com.example.roy.presentation.theme.RoyTheme

@Preview(widthDp = 412)
@Composable
private fun CustomTopicLightPreview() = TopicDialogPreview(false, false)

@Preview(widthDp = 412)
@Composable
private fun CustomTopicDarkPreview() = TopicDialogPreview(true, false)

@Preview(widthDp = 412)
@Composable
private fun TopicLeaveLightPreview() = TopicDialogPreview(false, true)

@Preview(widthDp = 412)
@Composable
private fun TopicLeaveDarkPreview() = TopicDialogPreview(true, true)

@Preview(widthDp = 320, fontScale = 2f)
@Composable
private fun CustomTopicLargeTextPreview() = TopicDialogPreview(false, false)

@Preview(widthDp = 320, fontScale = 2f)
@Composable
private fun TopicLeaveLargeTextPreview() = TopicDialogPreview(false, true)

@Composable
private fun TopicDialogPreview(isDark: Boolean, isLeave: Boolean) {
    RoyPreviewSurface(darkTheme = isDark) {
        val state = PointDetailState(isLoading = false, isOnline = true)
        Column(
            Modifier.padding(RoyTheme.dimensions.spacing.comfortable).fillMaxWidth()
                .background(RoyTheme.colors.surfaceElevated, RoundedCornerShape(RoyTheme.dimensions.radii.dialog))
                .verticalScroll(rememberScrollState()).padding(RoyTheme.dimensions.spacing.large),
            verticalArrangement = Arrangement.spacedBy(RoyTheme.dimensions.spacing.compact),
        ) {
            if (isLeave) PointLeaveConfirmationContent(state, pointDetailStrings(state)) {}
            else PointCustomTopicContent(state, pointDetailStrings(state)) {}
        }
    }
}
