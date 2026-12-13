package com.example.roy.presentation.components.feedback

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import com.example.roy.presentation.theme.AppTheme

enum class LoadingMode { Inline, Fullscreen }

@Composable
fun LoadingState(
    mode: LoadingMode,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    // Keep pending distinct from empty content without visible progress or animation.
    val layout = when (mode) {
        LoadingMode.Inline -> Modifier.fillMaxWidth().heightIn(min = AppTheme.dimensions.spacing.medium)
        LoadingMode.Fullscreen -> Modifier.fillMaxSize().background(AppTheme.colors.background)
    }
    Box(modifier.then(layout).clearAndSetSemantics {
        this.contentDescription = contentDescription
        progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate
    })
}
