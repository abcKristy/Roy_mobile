package com.example.roy.presentation.profile

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ProfileNotificationBadgeTest {
    @Test
    fun zeroAndUnknownCountsDoNotInventUnreadNotifications() {
        assertNull(profileNotificationBadge(null))
        assertNull(profileNotificationBadge(0L))
        assertNull(profileNotificationBadge(-1L))
        assertNull(profileNotificationBadge(Long.MIN_VALUE))
    }

    @Test
    fun countsWithinBadgeRangeRemainExact() {
        assertEquals("1", profileNotificationBadge(1L))
        assertEquals("99", profileNotificationBadge(99L))
    }

    @Test
    fun largerCountsAreCappedWithoutNarrowingLongToInt() {
        assertEquals("99+", profileNotificationBadge(100L))
        assertEquals("99+", profileNotificationBadge(Int.MAX_VALUE.toLong() + 1L))
        assertEquals("99+", profileNotificationBadge(Long.MAX_VALUE))
    }
}
