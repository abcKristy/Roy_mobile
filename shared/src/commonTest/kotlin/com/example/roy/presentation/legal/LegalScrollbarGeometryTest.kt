package com.example.roy.presentation.legal

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LegalScrollbarGeometryTest {
    @Test
    fun draggingToTrackEndsReachesDocumentEndsAndClampsOvershoot() {
        val bar = legalScrollbarGeometry(600f, 5400, 0, 48f)!!
        assertEquals(0, bar.offsetFor(-500f))
        assertEquals(5400, bar.offsetFor(bar.travel))
        assertEquals(5400, bar.offsetFor(bar.travel + 500f))
        assertEquals(2700, bar.offsetFor(bar.travel / 2f))
    }

    @Test
    fun restoredPositionMapsBackToTheSameContentOffsetAfterResize() {
        for (viewport in listOf(300f, 600f, 1200f)) {
            val bar = legalScrollbarGeometry(viewport, 3600, 1800, 48f)!!
            assertEquals(1800, bar.offsetFor(bar.top))
        }
    }

    @Test
    fun veryLongDocumentKeepsGrabbableThumbAndTinyViewportStillAllowsTravel() {
        val long = legalScrollbarGeometry(600f, 1_000_000, 0, 48f)!!
        assertEquals(48f, long.height)
        val tiny = legalScrollbarGeometry(24f, 1000, 0, 48f)!!
        assertTrue(tiny.travel > 0)
        assertEquals(1000, tiny.offsetFor(tiny.travel))
    }

    @Test
    fun shortOrUnmeasuredContentDoesNotOfferScrollbar() {
        assertNull(legalScrollbarGeometry(600f, 0, 0, 48f))
        assertNull(legalScrollbarGeometry(0f, 600, 0, 48f))
        assertNull(legalScrollbarGeometry(600f, Int.MAX_VALUE, 0, 48f))
    }
}
