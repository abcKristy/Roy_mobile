package com.example.roy.presentation.legal

import androidx.compose.foundation.MutatePriority
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.unit.dp
import com.example.roy.presentation.theme.AppTheme
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

/** Owns only the right gutter: gestures never compete with text selection or text scrolling. */
@Composable
internal fun LegalScrollbar(scroll: ScrollState, label: String, modifier: Modifier = Modifier) {
    val trackColor = AppTheme.colors.outline
    val thumbColor = AppTheme.colors.textSecondary
    val scope = rememberCoroutineScope()
    val maximum = scroll.maxValue
    val isScrollable = maximum > 0 && maximum != Int.MAX_VALUE
    Box(
        modifier
            .then(if (isScrollable) Modifier.semantics {
                contentDescription = label
                progressBarRangeInfo = ProgressBarRangeInfo(scroll.value.toFloat(), 0f..maximum.toFloat())
                setProgress { requested ->
                    scope.launch { scroll.scrollTo(requested.toInt().coerceIn(0, scroll.maxValue)) }
                    true
                }
            } else Modifier)
            .pointerInput(scroll) {
                coroutineScope {
                    val gestureScope = this
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val initial = legalScrollbarGeometry(size.height.toFloat(), scroll.maxValue, scroll.value, 48.dp.toPx())
                            ?: return@awaitEachGesture
                        // Preserve the grab point inside the thumb; a track press centers it.
                        val grabFraction = if (down.position.y in initial.top..(initial.top + initial.height)) {
                            (down.position.y - initial.top) / initial.height
                        } else 0.5f
                        val targets = Channel<Int>(Channel.CONFLATED)
                        gestureScope.launch {
                            scroll.scroll(MutatePriority.UserInput) {
                                for (target in targets) scrollBy((target - scroll.value).toFloat())
                            }
                        }
                        fun updateTarget(y: Float) {
                            val geometry = legalScrollbarGeometry(size.height.toFloat(), scroll.maxValue, scroll.value, 48.dp.toPx())
                                ?: return
                            targets.trySend(geometry.offsetFor(y - geometry.height * grabFraction))
                        }
                        down.consume()
                        updateTarget(down.position.y)
                        try {
                            do {
                                val event = awaitPointerEvent()
                                val pointer = event.changes.firstOrNull { it.id == down.id } ?: break
                                updateTarget(pointer.position.y)
                                pointer.consume()
                            } while (pointer.pressed)
                        } finally {
                            // Drain the final target on normal release; cancellation cancels this child too.
                            targets.close()
                        }
                    }
                }
            }
            .drawBehind {
                val geometry = legalScrollbarGeometry(size.height, scroll.maxValue, scroll.value, 48.dp.toPx())
                    ?: return@drawBehind
                val width = 4.dp.toPx().coerceAtMost(size.width)
                val x = (size.width - 8.dp.toPx() - width).coerceAtLeast(0f)
                val radius = CornerRadius(width / 2f, width / 2f)
                drawRoundRect(trackColor, Offset(x, 0f), Size(width, size.height), radius)
                drawRoundRect(thumbColor, Offset(x, geometry.top), Size(width, geometry.height), radius)
            },
    )
}
