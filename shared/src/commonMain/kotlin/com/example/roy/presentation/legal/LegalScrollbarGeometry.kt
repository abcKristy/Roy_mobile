package com.example.roy.presentation.legal

import kotlin.math.roundToInt

internal data class LegalScrollbarGeometry(
    val height: Float,
    val top: Float,
    val travel: Float,
    val maximum: Int,
) {
    fun offsetFor(thumbTop: Float): Int =
        if (travel <= 0f) 0 else ((thumbTop / travel).coerceIn(0f, 1f) * maximum).roundToInt().coerceIn(0, maximum)
}

/** Pixel geometry is recalculated from the current viewport, including after font or window resize. */
internal fun legalScrollbarGeometry(
    viewport: Float,
    maximum: Int,
    offset: Int,
    minimumThumb: Float,
): LegalScrollbarGeometry? {
    if (viewport <= 0f || maximum <= 0 || maximum == Int.MAX_VALUE) return null
    // Leave travel even in a viewport smaller than the normal minimum thumb size.
    val height = (viewport * (viewport / (viewport + maximum.toFloat())))
        .coerceIn(minimumThumb.coerceAtMost(viewport / 2f), viewport)
    val travel = viewport - height
    return LegalScrollbarGeometry(height, travel * (offset.toFloat() / maximum).coerceIn(0f, 1f), travel, maximum)
}
