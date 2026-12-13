package com.example.roy.presentation.components.indicators

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics

// Compatibility for callers retaining pending layout; progress is accessibility-only.
@Suppress("UNUSED_PARAMETER")
@Composable
internal fun AppLoadingIndicator(color: Color, modifier: Modifier) {
    Box(modifier.semantics { progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate })
}
