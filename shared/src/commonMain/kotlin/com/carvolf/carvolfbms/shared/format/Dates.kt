package com.carvolf.carvolfbms.shared.format

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Instant

/* Dates as the web shows them (packages/utils/src/format.ts), in India time. */

private val IST = TimeZone.of("Asia/Kolkata")
private val MONTHS = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")

private fun LocalDate.text() = "$day ${MONTHS[month.ordinal]} $year"

/** "2026-12-01" → "1 Dec 2026"; the text itself if it isn't a date. */
fun formatDate(isoDate: String): String = runCatching { LocalDate.parse(isoDate.take(10)) }.getOrNull()?.text() ?: isoDate

/** A period sent as [from, to) dates: "1 Dec – 31 Dec 2026", "1 Apr 2026 – 31 Mar 2027", or one date for one day. */
fun formatRange(from: String, toExclusive: String): String {
    val start = runCatching { LocalDate.parse(from) }.getOrNull() ?: return from
    val last = runCatching { LocalDate.parse(toExclusive).minus(1, DateTimeUnit.DAY) }.getOrNull() ?: return from
    if (start == last) return start.text()
    val head = if (start.year == last.year) "${start.day} ${MONTHS[start.month.ordinal]}" else start.text()
    return "$head – ${last.text()}"
}

/** "2027-01" → "Jan". */
fun formatMonthShort(yearMonth: String): String = yearMonth.substringAfter('-').toIntOrNull()?.let { MONTHS.getOrNull(it - 1) } ?: yearMonth

/** "just now", "12 min ago", "3 hr ago", "yesterday", "4 days ago", then the date, as the web's activity list. */
fun formatAgo(iso: String, now: Instant = Clock.System.now()): String {
    val then = runCatching { Instant.parse(iso) }.getOrNull() ?: return iso
    val minutes = (now - then).inWholeMinutes
    return when {
        minutes < 1 -> "just now"
        minutes < 60 -> "$minutes min ago"
        minutes < 24 * 60 -> "${minutes / 60} hr ago"
        minutes < 48 * 60 -> "yesterday"
        minutes < 30 * 24 * 60 -> "${minutes / (24 * 60)} days ago"
        else -> then.toLocalDateTime(IST).date.text()
    }
}

/** When something happened, short: "9:00 am" today, "23 Dec" this year, else "23 Dec 2026". Null if it isn't a time. */
fun formatTimeOrDay(iso: String, now: Instant = Clock.System.now()): String? {
    val t = runCatching { Instant.parse(iso) }.getOrNull()?.toLocalDateTime(IST) ?: return null
    val today = now.toLocalDateTime(IST).date
    return when {
        t.date == today -> "${if (t.hour % 12 == 0) 12 else t.hour % 12}:${t.minute.toString().padStart(2, '0')} ${if (t.hour < 12) "am" else "pm"}"
        t.year == today.year -> "${t.day} ${MONTHS[t.month.ordinal]}"
        else -> t.date.text()
    }
}
