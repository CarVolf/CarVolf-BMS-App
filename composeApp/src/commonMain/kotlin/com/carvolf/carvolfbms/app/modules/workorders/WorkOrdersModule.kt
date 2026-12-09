package com.carvolf.carvolfbms.app.modules.workorders

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import com.carvolf.carvolfbms.app.ghostm.GmIcons
import com.carvolf.carvolfbms.app.ghostm.GmTheme
import com.carvolf.carvolfbms.app.ghostm.components.AvatarSize
import com.carvolf.carvolfbms.app.ghostm.components.ButtonSize
import com.carvolf.carvolfbms.app.ghostm.components.ButtonVariant
import com.carvolf.carvolfbms.app.ghostm.components.GmActionBar
import com.carvolf.carvolfbms.app.ghostm.components.GmAvatar
import com.carvolf.carvolfbms.app.ghostm.components.GmButton
import com.carvolf.carvolfbms.app.ghostm.components.GmCard
import com.carvolf.carvolfbms.app.ghostm.components.GmCheckbox
import com.carvolf.carvolfbms.app.ghostm.components.GmDivider
import com.carvolf.carvolfbms.app.ghostm.components.GmListRow
import com.carvolf.carvolfbms.app.ghostm.components.GmPage
import com.carvolf.carvolfbms.app.ghostm.components.GmPageColumn
import com.carvolf.carvolfbms.app.ghostm.components.GmStatusBadge
import com.carvolf.carvolfbms.app.ghostm.components.GmSection
import com.carvolf.carvolfbms.app.ghostm.components.GmStatCard
import com.carvolf.carvolfbms.app.ghostm.components.GmStatGrid
import com.carvolf.carvolfbms.app.ghostm.components.GmTopBar
import com.carvolf.carvolfbms.app.ghostm.tokens.GmRadius
import com.carvolf.carvolfbms.app.ghostm.tokens.GmSpacing
import com.carvolf.carvolfbms.app.ghostm.tokens.GmType
import com.carvolf.carvolfbms.app.ghostm.tokens.Tone
import com.carvolf.carvolfbms.app.modules.LocalModuleNav
import com.carvolf.carvolfbms.app.modules.Module
import com.carvolf.carvolfbms.app.modules.ScreenDef
import com.carvolf.carvolfbms.app.ui.StatusBadge
import com.carvolf.carvolfbms.app.ui.Statuses
import com.carvolf.carvolfbms.app.ui.localStatusGroup
import com.carvolf.carvolfbms.app.ui.tone

// Design: CRM Reference / "10 — Work Orders (Mobile)". Sample data until the work orders API exists.
val WorkOrdersModule = Module(
    "10", "Work Orders", GmIcons.Wrench,
    listOf(
        ScreenDef("10.1", "Work Order Dashboard") { WorkOrderDashboardScreen() },
        ScreenDef("10.2", "Work Order Details") { WorkOrderDetailsScreen() },
    ),
)

// Not in the web's status.ts yet: add it there, then move it to Statuses.
private val TaskStatus = localStatusGroup(
    "in_progress" to ("In Progress" tone Tone.Info),
    "pending" to ("Pending" tone Tone.Neutral),
)

private val AssignmentStatus = localStatusGroup("assigned" to ("Assigned" tone Tone.Success))

/* ---------- 10.1 Work Order Dashboard ---------- */

// Design: CarVolf-BMS.fig, page "CarVolf-BMS", frame "10.1 — Work Order Dashboard".
private data class WorkOrder(
    val time: String,
    val registration: String,
    val status: String,
    val service: String,
    val owner: String,
    val vehicle: String,
    val advisor: String,
    val technician: String,
)

// Active jobs only: completed work orders are counted in the stats, not listed.
private val activeJobs = listOf(
    WorkOrder("9:00 AM", "RJ14-UF-0666", "in_progress", "Brake Service", "Sufiyan Jin", "Volkswagen Polo - 1.5 TDI", "Rahul Sharma", "Mohseen Khan"),
    WorkOrder("10:30 AM", "RJ14-AB-2418", "in_progress", "Deep Cleaning & General Service", "Sameer Khan", "Volkswagen Virtus", "Manish Jain", "Amir Ali"),
    // The design's "On Hold" is the web's "paused" status; its label comes from Status.kt, so it reads "Paused".
    WorkOrder("2:00 PM", "RJ14-CD-5302", "paused", "AC Service & Wheel Alignment", "Sapna Yadav", "Hyundai i20", "Umesh Dinda", "Hemant Sharma"),
)

@Composable
private fun WorkOrderDashboardScreen() {
    val nav = LocalModuleNav.current
    GmPage(topBar = { GmTopBar("Work Orders", onBack = nav::back) }) {
        GmPageColumn {
            // The design puts the three counts in one row.
            GmStatGrid(columns = 3, content = listOf(
                { m -> GmStatCard(Statuses.workOrderStatus.label("in_progress"), "12", m) },
                { m -> GmStatCard(Statuses.workOrderStatus.label("completed"), "9", m) },
                { m -> GmStatCard(Statuses.workOrderStatus.label("paused"), "1", m) },
            ))
            GmSection("Active Jobs") {
                activeJobs.forEach { wo -> WorkOrderCard(wo, onClick = { nav.open("10.2") }) }
            }
        }
    }
}

@Composable
private fun WorkOrderCard(wo: WorkOrder, onClick: () -> Unit) {
    val colors = GmTheme.colors
    GmCard(compact = true, onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm),
        ) {
            Text(wo.time, style = GmType.label, color = colors.infoText, maxLines = 1)
            Box(
                Modifier.background(colors.primarySubtle, GmRadius.xsShape)
                    .padding(horizontal = GmSpacing.inline, vertical = GmSpacing.xxs),
            ) {
                Text(wo.registration, style = GmType.code, color = colors.textLink, maxLines = 1)
            }
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.End) {
                StatusBadge(Statuses.workOrderStatus, wo.status)
            }
        }
        Text(wo.service, style = GmType.h4, color = colors.textPrimary)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm),
        ) {
            InlineJobFact("Owner", wo.owner, Modifier.weight(1f))
            Text("·", style = GmType.bodySmall, color = colors.textMuted)
            InlineJobFact("Vehicle", wo.vehicle, Modifier.weight(1.4f))
        }
        GmDivider()
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm),
        ) {
            InlineJobFact("Advisor", wo.advisor, Modifier.weight(1f), small = true)
            InlineJobFact("Mechanic", wo.technician, Modifier.weight(1f), small = true)
            GmStatusBadge(AssignmentStatus.label("assigned"), AssignmentStatus.tone("assigned"))
        }
    }
}

@Composable
private fun InlineJobFact(label: String, value: String, modifier: Modifier = Modifier, small: Boolean = false) {
    val colors = GmTheme.colors
    val style = if (small) GmType.bodySmall else GmType.body
    Text(
        buildAnnotatedString {
            withStyle(SpanStyle(color = colors.textMuted)) { append("$label: ") }
            withStyle(SpanStyle(color = colors.textPrimary)) { append(value) }
        },
        style = style,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}

/* ---------- 10.2 Work Order Details ---------- */

private data class WoTask(val title: String, val done: Boolean, val status: String? = null)

private val tasks = listOf(
    WoTask("Engine Oil Flush & Change", done = true),
    WoTask("Oil Filter replacement plug check", done = true),
    WoTask("OEM Brake Pad Assembly replacement", done = false, status = "in_progress"),
    WoTask("AC Gas R134a Flush and Refill Pack", done = false, status = "pending"),
)

@Composable
private fun WorkOrderDetailsScreen() {
    val nav = LocalModuleNav.current
    val colors = GmTheme.colors
    GmPage(
        topBar = { GmTopBar("WO-2024-0342", onBack = nav::back, subtitle = "Hyundai Creta · Bay 2", monoTitle = true) },
        bottomBar = {
            GmActionBar {
                GmButton("Log Extra Parts", onClick = {}, variant = ButtonVariant.Outline, size = ButtonSize.Large, modifier = Modifier.weight(1f))
                GmButton("Complete Work Order", onClick = {}, size = ButtonSize.Large, modifier = Modifier.weight(1f))
            }
        },
    ) {
        GmPageColumn {
            GmStatGrid(content = listOf(
                { m -> GmStatCard("Elapsed Time", "3h 45m", m, icon = GmIcons.Clock) },
                { m -> GmStatCard("Est. Remaining", "0h 15m", m, icon = GmIcons.Clock) },
            ))
            GmCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.md)) {
                    GmAvatar("Vikram Singh", size = AvatarSize.Large)
                    Column(verticalArrangement = Arrangement.spacedBy(GmSpacing.xs)) {
                        Text("Vikram Singh", style = GmType.h4, color = colors.textPrimary)
                        Text("Assigned Technician · Bay 2", style = GmType.bodySmall, color = colors.textMuted)
                    }
                }
            }
            GmCard(title = "Tasks Checklist (50%)") {
                tasks.forEachIndexed { i, t ->
                    if (i > 0) GmDivider()
                    TaskRow(t)
                }
            }
            GmCard(title = "Allocated Spare Parts", contentPadding = false) {
                listOf("Front Brake Pads Set (OEM)" to "Qty 1", "Fully Synth Engine Oil 4L" to "Qty 1").forEachIndexed { i, (part, qty) ->
                    if (i > 0) GmDivider()
                    GmListRow(part, titleStyle = GmType.body, trailing = { Text(qty, style = GmType.numeric, color = colors.textSecondary) })
                }
            }
        }
    }
}

@Composable
private fun TaskRow(t: WoTask) {
    var done by rememberSaveable(t.title) { mutableStateOf(t.done) }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
        GmCheckbox(done, { done = it }, t.title, Modifier.weight(1f))
        if (!done && t.status != null) StatusBadge(TaskStatus, t.status)
    }
}
