package com.carvolf.carvolfbms.shared

import com.carvolf.carvolfbms.shared.format.completion
import com.carvolf.carvolfbms.shared.format.formatDuration
import com.carvolf.carvolfbms.shared.format.formatHours
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

class CompletionTest {
    private val start = "2026-12-11T04:00:00Z"
    private val end = "2026-12-11T08:00:00Z"

    @Test
    fun partWayThrough() {
        val c = completion(start, end, Instant.parse("2026-12-11T05:24:00Z"))!!
        assertEquals(0.35f, c.progress, 0.001f)
        assertEquals(2.hours + 36.minutes, c.remaining)
        assertFalse(c.overdue)
    }

    @Test
    fun beforeTheStartCountsAsNoProgress() {
        val c = completion(start, end, Instant.parse("2026-12-11T03:00:00Z"))!!
        assertEquals(0f, c.progress)
        assertEquals(5.hours, c.remaining)
    }

    @Test
    fun pastTheExpectedTimeIsOverdue() {
        val c = completion(start, end, Instant.parse("2026-12-11T09:10:00Z"))!!
        assertTrue(c.overdue)
        assertEquals(1f, c.progress)
        assertEquals(1.hours + 10.minutes, c.remaining)
    }

    @Test
    fun missingOrBackwardTimesGiveNothing() {
        assertNull(completion(null, end))
        assertNull(completion(start, null))
        assertNull(completion("not a time", end))
        assertNull(completion(end, start))
        assertNull(completion(start, start))
    }

    @Test
    fun durations() {
        assertEquals("0m", formatDuration(20.minutes / 60))
        assertEquals("45m", formatDuration(45.minutes))
        assertEquals("2h 36m", formatDuration(2.hours + 36.minutes))
        assertEquals("3h", formatDuration(3.hours))
        assertEquals("1d 4h", formatDuration(28.hours + 59.minutes))
        assertEquals("2d", formatDuration(48.hours))
    }

    @Test
    fun hoursAsTheJobCardsListShowsThem() {
        assertEquals("2:36", formatHours(2.hours + 36.minutes))
        assertEquals("0:45", formatHours(45.minutes))
        assertEquals("30:05", formatHours(30.hours + 5.minutes + 40.minutes / 60))
        assertEquals("0:00", formatHours(-5.minutes))
    }
}
