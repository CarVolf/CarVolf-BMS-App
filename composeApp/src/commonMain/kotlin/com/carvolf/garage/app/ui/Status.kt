package com.carvolf.garage.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/* Labels and tag colours from the web's src/config/status.ts; colour always comes with the label. */

enum class TagColor { Neutral, Info, Warning, Pending, Success, Error }

private val WORK_ORDER = mapOf(
    "received" to ("Received" to TagColor.Neutral),
    "in_progress" to ("In Progress" to TagColor.Info),
    "awaiting_parts" to ("Awaiting Parts" to TagColor.Warning),
    "paused" to ("Paused" to TagColor.Neutral),
    "awaiting_qc" to ("Awaiting QC" to TagColor.Pending),
    "completed" to ("Completed" to TagColor.Success),
    "delivered" to ("Delivered" to TagColor.Neutral),
    "rwr" to ("RWR" to TagColor.Error),
    "cancelled" to ("Cancelled" to TagColor.Neutral),
)

private val PART = mapOf(
    "available" to ("Available" to TagColor.Success),
    "reserved" to ("Reserved" to TagColor.Info),
    "issued" to ("Issued" to TagColor.Success),
    "pending" to ("Pending" to TagColor.Warning),
)

fun workOrderLabel(status: String) = WORK_ORDER[status]?.first ?: status

@Composable
fun WorkOrderTag(status: String) {
    val (label, color) = WORK_ORDER[status] ?: (status to TagColor.Neutral)
    Tag(label, color)
}

@Composable
fun PartTag(availability: String) {
    val (label, color) = PART[availability] ?: (availability to TagColor.Neutral)
    Tag(label, color)
}

@Composable
fun Tag(label: String, color: TagColor) {
    val (fg, bg) = tagColors(color, isSystemInDarkTheme())
    Surface(color = bg, contentColor = fg, shape = MaterialTheme.shapes.small, border = BorderStroke(1.dp, fg.copy(alpha = 0.25f))) {
        Text(label, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
    }
}

private fun tagColors(color: TagColor, dark: Boolean): Pair<Color, Color> = when (color) {
    TagColor.Neutral -> if (dark) Color(0xFFD4D4D8) to Color(0xFF27272A) else Color(0xFF3F3F46) to Color(0xFFF4F4F5)
    TagColor.Info -> if (dark) Color(0xFF93C5FD) to Color(0xFF172554) else Color(0xFF1D4ED8) to Color(0xFFEFF6FF)
    TagColor.Warning -> if (dark) Color(0xFFFCD34D) to Color(0xFF422006) else Color(0xFFB45309) to Color(0xFFFFFBEB)
    TagColor.Pending -> if (dark) Color(0xFFC4B5FD) to Color(0xFF2E1065) else Color(0xFF6D28D9) to Color(0xFFF5F3FF)
    TagColor.Success -> if (dark) Color(0xFF86EFAC) to Color(0xFF052E16) else Color(0xFF15803D) to Color(0xFFF0FDF4)
    TagColor.Error -> if (dark) Color(0xFFFCA5A5) to Color(0xFF450A0A) else Color(0xFFB91C1C) to Color(0xFFFEF2F2)
}
