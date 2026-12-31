package com.carvolf.carvolfbms.shared.format

import kotlinx.datetime.LocalDate

/* Months as "YYYY-MM" and days as "YYYY-MM-DD", the way /api/v1 sends them. */

private val MONTHS = listOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December")
private val WEEKDAYS = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

/** [month] moved by [by] months: "2026-12" and 1 give "2027-01". */
fun shiftMonth(month: String, by: Int): String {
    val (year, number) = month.split("-").map { it.toInt() }
    val total = year * 12 + (number - 1) + by
    return "${total / 12}-${(total % 12 + 1).toString().padStart(2, '0')}"
}

/** "December 2026". */
fun monthLabel(month: String): String {
    val (year, number) = month.split("-").map { it.toInt() }
    return "${MONTHS[number - 1]} $year"
}

/** "Thu, 31 Dec" for "2026-12-31"; the text as it came when it isn't a date. */
fun weekdayLabel(day: String): String {
    val date = runCatching { LocalDate.parse(day) }.getOrNull() ?: return day
    return "${WEEKDAYS[date.dayOfWeek.ordinal]}, ${date.day} ${MONTHS[date.month.ordinal].take(3)}"
}
