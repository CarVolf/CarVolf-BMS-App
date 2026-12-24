package com.carvolf.carvolfbms.shared

import com.carvolf.carvolfbms.shared.format.formatAgo
import com.carvolf.carvolfbms.shared.format.formatDate
import com.carvolf.carvolfbms.shared.format.formatMonthShort
import com.carvolf.carvolfbms.shared.format.formatOneDecimal
import com.carvolf.carvolfbms.shared.format.formatRange
import com.carvolf.carvolfbms.shared.format.formatRework
import com.carvolf.carvolfbms.shared.format.formatTimeOrDay
import com.carvolf.carvolfbms.shared.format.formatTurnaround
import com.carvolf.carvolfbms.shared.format.plural
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Instant

class FormatTest {
    @Test
    fun rangesEndTheDayBeforeTo() {
        assertEquals("1 Dec – 31 Dec 2026", formatRange("2026-12-01", "2027-01-01"))
        assertEquals("1 Apr 2026 – 31 Mar 2027", formatRange("2026-04-01", "2027-04-01"))
        assertEquals("8 Dec 2026", formatRange("2026-12-08", "2026-12-09"))
        assertEquals("garbage", formatRange("garbage", "2026-12-09"))
    }

    @Test
    fun datesAndMonths() {
        assertEquals("1 Dec 2026", formatDate("2026-12-01"))
        assertEquals("1 Dec 2026", formatDate("2026-12-01T10:00:00Z"))
        assertEquals("Jan", formatMonthShort("2027-01"))
        assertEquals("2027-13", formatMonthShort("2027-13"))
    }

    @Test
    fun agoCountsFromNow() {
        val now = Instant.parse("2027-01-15T10:00:00Z")
        assertEquals("just now", formatAgo("2027-01-15T09:59:40Z", now))
        assertEquals("12 min ago", formatAgo("2027-01-15T09:48:00Z", now))
        assertEquals("3 hr ago", formatAgo("2027-01-15T07:00:00Z", now))
        assertEquals("yesterday", formatAgo("2027-01-14T08:00:00Z", now))
        assertEquals("4 days ago", formatAgo("2027-01-11T10:00:00Z", now))
        assertEquals("1 Nov 2026", formatAgo("2026-11-01T06:00:00Z", now))
    }

    @Test
    fun aTimeTodayAndADayBefore() {
        // 00:30 on 15 Jan in India, still 14 Jan in UTC.
        val now = Instant.parse("2027-01-14T19:00:00Z")
        assertEquals("12:05 am", formatTimeOrDay("2027-01-14T18:35:00Z", now))
        assertEquals("14 Jan", formatTimeOrDay("2027-01-14T03:30:00Z", now))
        assertEquals("31 Dec 2026", formatTimeOrDay("2026-12-31T06:00:00Z", now))
        val noon = Instant.parse("2027-01-15T12:00:00Z")
        assertEquals("9:00 am", formatTimeOrDay("2027-01-15T03:30:00Z", noon))
        assertEquals("12:00 pm", formatTimeOrDay("2027-01-15T06:30:00Z", noon))
        assertNull(formatTimeOrDay("not a time", noon))
    }

    @Test
    fun numbersAsTheWebShowsThem() {
        assertEquals("4.3", formatOneDecimal(4.25))
        assertEquals("66.0", formatOneDecimal(66.0))
        assertEquals("1 invoice", plural(1, "invoice"))
        assertEquals("1,204 receipts", plural(1204, "receipt"))
        assertEquals("5h 20m", formatTurnaround(320.0))
        assertEquals("45m", formatTurnaround(44.6))
        assertEquals("—", formatTurnaround(null))
        assertEquals("5.6% (1/18)", formatRework(1, 18))
        assertEquals("—", formatRework(0, 0))
    }
}
