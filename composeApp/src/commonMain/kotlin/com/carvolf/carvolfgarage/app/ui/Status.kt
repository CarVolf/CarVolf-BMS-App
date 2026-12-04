package com.carvolf.carvolfgarage.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.carvolf.carvolfgarage.app.designsystem.components.CvStatusBadge
import com.carvolf.carvolfgarage.app.designsystem.tokens.Tone

/*
 * Domain status → label and tone, copied from the web's src/config/status.ts so a status reads and looks
 * the same in both apps. Add new statuses here, never inline in a screen.
 */

private val WORK_ORDER = mapOf(
    "received" to ("Received" to Tone.Neutral),
    "in_progress" to ("In Progress" to Tone.Info),
    "awaiting_parts" to ("Awaiting Parts" to Tone.Warning),
    "paused" to ("Paused" to Tone.Neutral),
    "awaiting_qc" to ("Awaiting QC" to Tone.Pending),
    "completed" to ("Completed" to Tone.Success),
    "delivered" to ("Delivered" to Tone.Neutral),
    "rwr" to ("RWR" to Tone.Error),
    "cancelled" to ("Cancelled" to Tone.Neutral),
)

private val PART = mapOf(
    "available" to ("Available" to Tone.Success),
    "reserved" to ("Reserved" to Tone.Info),
    "issued" to ("Issued" to Tone.Success),
    "pending" to ("Pending" to Tone.Warning),
)

private fun String.humanised() = replace('_', ' ').split(' ').joinToString(" ") { w -> w.replaceFirstChar { it.uppercase() } }

fun workOrderLabel(status: String) = WORK_ORDER[status]?.first ?: status.humanised()

@Composable
fun WorkOrderBadge(status: String, modifier: Modifier = Modifier) {
    val (label, tone) = WORK_ORDER[status] ?: (status.humanised() to Tone.Neutral)
    CvStatusBadge(label, tone, modifier)
}

@Composable
fun PartBadge(availability: String, modifier: Modifier = Modifier) {
    val (label, tone) = PART[availability] ?: (availability.humanised() to Tone.Neutral)
    CvStatusBadge(label, tone, modifier)
}
