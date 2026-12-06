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
import com.example.roy.presentation.components.preview.AppPreviewSurface
import com.example.roy.presentation.theme.AppTheme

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
    AppPreviewSurface(darkTheme = isDark) {
        val state = PointDetailState(isLoading = false, isOnline = true)
        Column(
            Modifier.padding(AppTheme.dimensions.spacing.comfortable).fillMaxWidth()
                .background(AppTheme.colors.surfaceElevated, RoundedCornerShape(AppTheme.dimensions.radii.dialog))
                .verticalScroll(rememberScrollState()).padding(AppTheme.dimensions.spacing.large),
            verticalArrangement = Arrangement.spacedBy(AppTheme.dimensions.spacing.compact),
        ) {
            if (isLeave) PointLeaveConfirmationContent(state, pointDetailStrings(state)) {}
            else PointCustomTopicContent(state, pointDetailStrings(state)) {}
        }
    }
}
