package com.carvolf.carvolfbms.shared.format

import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Instant

/**
 * How far a job is through its promised time: [progress] is the share of the time from start to the expected
 * delivery that has passed (0..1), [remaining] what is left. Past the expected time the job is [overdue],
 * [progress] stays at 1 and [remaining] is how long ago it was due.
 */
data class Completion(val progress: Float, val remaining: Duration, val overdue: Boolean)

/** Null unless both times parse and the expected delivery comes after the start. */
fun completion(startedAt: String?, expectedAt: String?, now: Instant = Clock.System.now()): Completion? {
    val start = startedAt?.let { runCatching { Instant.parse(it) }.getOrNull() } ?: return null
    val end = expectedAt?.let { runCatching { Instant.parse(it) }.getOrNull() } ?: return null
    val total = end - start
    if (!total.isPositive()) return null
    if (now >= end) return Completion(1f, now - end, overdue = true)
    val elapsed = (now - start).coerceAtLeast(Duration.ZERO)
    return Completion((elapsed / total).toFloat().coerceIn(0f, 1f), end - now, overdue = false)
}

/** "45m", "2h 36m", "3h", "1d 4h": rounded down to the minute. */
fun formatDuration(duration: Duration): String {
    val minutes = duration.inWholeMinutes.coerceAtLeast(0)
    val days = minutes / (24 * 60)
    val hours = minutes / 60 % 24
    val mins = minutes % 60
    return when {
        days > 0 -> if (hours > 0) "${days}d ${hours}h" else "${days}d"
        hours > 0 -> if (mins > 0) "${hours}h ${mins}m" else "${hours}h"
        else -> "${mins}m"
    }
}

/** "2:36", "0:45", "30:05": whole hours and minutes, rounded down to the minute, for "… Hours". */
fun formatHours(duration: Duration): String {
    val minutes = duration.inWholeMinutes.coerceAtLeast(0)
    return "${minutes / 60}:${(minutes % 60).toString().padStart(2, '0')}"
}
