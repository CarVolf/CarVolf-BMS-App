package com.carvolf.carvolfbms.app.ui

import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

/* Dates and numbers as the web shows them (src/lib/format.ts): "2 Jan 2027, 3:30 pm", "45,210 km". India time. */

private val IST = TimeZone.of("Asia/Kolkata")
private val MONTHS = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")

fun formatDateTime(iso: String?): String? {
    val instant = iso?.let { runCatching { Instant.parse(it) }.getOrNull() } ?: return null
    val t = instant.toLocalDateTime(IST)
    val hour = t.hour % 12
    val minute = t.minute.toString().padStart(2, '0')
    return "${t.day} ${MONTHS[t.month.ordinal]} ${t.year}, ${if (hour == 0) 12 else hour}:$minute ${if (t.hour < 12) "am" else "pm"}"
}

/** The time of an ISO instant in India time: "9:05 am". */
fun formatTime(iso: String?): String? = formatDateTime(iso)?.substringAfter(", ")

/** The day of an ISO instant in India time: "2 Jan 2027". A UTC date would show the day before for an early-morning visit. */
fun formatDay(iso: String?): String? {
    val instant = iso?.let { runCatching { Instant.parse(it) }.getOrNull() } ?: return null
    val t = instant.toLocalDateTime(IST)
    return "${t.day} ${MONTHS[t.month.ordinal]} ${t.year}"
}

/** Indian grouping: 1,23,456. */
fun formatNumber(value: Int): String {
    val digits = value.toString()
    if (digits.length <= 3) return digits
    val head = digits.dropLast(3)
    val grouped = head.reversed().chunked(2).joinToString(",").reversed()
    return "$grouped,${digits.takeLast(3)}"
}

/** Minutes as the web's formatDuration: "45 min", "2 hr 10 min", "3 d 4 hr". */
fun formatDuration(minutes: Int): String {
    val hours = minutes / 60
    return when {
        minutes < 60 -> "$minutes min"
        hours < 24 -> if (minutes % 60 == 0) "$hours hr" else "$hours hr ${minutes % 60} min"
        hours % 24 == 0 -> "${hours / 24} d"
        else -> "${hours / 24} d ${hours % 24} hr"
    }
}

/** "1.000" → "1", "2.500" → "2.5": quantities arrive as numeric strings. */
fun formatQuantity(value: String): String = if ('.' in value) value.trimEnd('0').trimEnd('.') else value

