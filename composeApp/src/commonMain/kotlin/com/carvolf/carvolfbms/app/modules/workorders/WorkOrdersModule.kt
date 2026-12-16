package com.carvolf.carvolfbms.app.modules.workorders

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.BottomAppBar
import com.carvolf.carvolfbms.app.design.components.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import com.carvolf.carvolfbms.app.design.components.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.carvolf.carvolfbms.app.design.components.AppScreen
import com.carvolf.carvolfbms.app.design.components.Avatar
import com.carvolf.carvolfbms.app.design.components.AvatarSize
import com.carvolf.carvolfbms.app.design.components.CheckboxRow
import com.carvolf.carvolfbms.app.design.components.PageSection
import com.carvolf.carvolfbms.app.design.components.ScreenColumn
import com.carvolf.carvolfbms.app.design.components.ScreenTopBar
import com.carvolf.carvolfbms.app.design.components.SectionCard
import com.carvolf.carvolfbms.app.design.components.ServiceCard
import com.carvolf.carvolfbms.app.design.components.StatCard
import com.carvolf.carvolfbms.app.design.components.StatGrid
import com.carvolf.carvolfbms.app.design.theme.Spacing
import com.carvolf.carvolfbms.app.design.theme.Tone
import com.carvolf.carvolfbms.app.design.theme.tabular
import com.carvolf.carvolfbms.app.modules.LocalModuleNav
import com.carvolf.carvolfbms.app.modules.Module
import com.carvolf.carvolfbms.app.modules.ScreenDef
import com.carvolf.carvolfbms.app.ui.StatusBadge
import com.carvolf.carvolfbms.app.ui.Statuses
import com.carvolf.carvolfbms.app.ui.localStatusGroup
import com.carvolf.carvolfbms.app.ui.tone

// Design: CRM Reference / "10 — Work Orders (Mobile)". Sample data until the work orders API exists.
val WorkOrdersModule = Module(
    "10", "Work Orders", Icons.Outlined.Build,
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


/* ---------- 10.1 Work Order Dashboard ---------- */

// Design: CarVolf-BMS.fig, page "CarVolf-BMS", frame "10.1 — Work Order Dashboard".
private data class WorkOrder(
    val number: String,
    val registration: String,
    val status: String,
    val service: String,
    val owner: String,
    val vehicle: String,
    val advisor: String,
    val technician: String,
    /** Time left as the card shows it, and the share of the promised time used. */
    val remaining: String,
    val progress: Float,
)

// Active jobs only: completed work orders are counted in the stats, not listed.
private val activeJobs = listOf(
    WorkOrder("CVG-JS-816", "RJ14-UF-0666", "in_progress", "Brake Service", "Sufiyan Jin", "Volkswagen Polo - 1.5 TDI", "Rahul Sharma", "Mohseen Khan", "2h 36m", 0.7f),
    WorkOrder("CVG-JS-817", "RJ14-AB-2418", "in_progress", "Deep Cleaning & General Service", "Sameer Khan", "Volkswagen Virtus", "Manish Jain", "Amir Ali", "4h 10m", 0.35f),
    // The design's "On Hold" is the web's "paused" status; its label comes from Status.kt, so it reads "Paused".
    WorkOrder("CVG-JS-818", "RJ14-CD-5302", "paused", "AC Service & Wheel Alignment", "Sapna Yadav", "Hyundai i20", "Umesh Dinda", "Hemant Sharma", "5h 45m", 0.1f),
)

@Composable
private fun WorkOrderDashboardScreen() {
    val nav = LocalModuleNav.current
    AppScreen(topBar = { ScreenTopBar("Work Orders", onBack = nav::back) }) {
        ScreenColumn {
            // The design puts the three counts in one row.
            StatGrid(columns = 3, content = listOf(
                { m -> StatCard(Statuses.workOrderStatus.label("in_progress"), "12", m) },
                { m -> StatCard(Statuses.workOrderStatus.label("completed"), "9", m) },
                { m -> StatCard(Statuses.workOrderStatus.label("paused"), "1", m) },
            ))
            PageSection("Active Jobs") {
                activeJobs.forEach { wo -> WorkOrderCard(wo, onClick = { nav.open("10.2") }) }
            }
        }
    }
}

@Composable
private fun WorkOrderCard(wo: WorkOrder, onClick: () -> Unit) = ServiceCard(
    wo.number, wo.service,
    registration = wo.registration,
    status = { StatusBadge(Statuses.workOrderStatus, wo.status) },
    facts = listOf("Owner" to wo.owner, "Vehicle" to wo.vehicle, "Advisor" to wo.advisor, "Technician" to wo.technician),
    timeValue = wo.remaining,
    progress = wo.progress,
    onClick = onClick,
)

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
    AppScreen(
        topBar = { ScreenTopBar("WO-2024-0342", onBack = nav::back, subtitle = "Hyundai Creta · Bay 2", monoTitle = true) },
        bottomBar = {
            BottomAppBar {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(onClick = {}, modifier = Modifier.weight(1f)) { Text("Log Extra Parts") }
                    Button(onClick = {}, modifier = Modifier.weight(1f)) { Text("Complete Work Order") }
                }
            }
        },
    ) {
        ScreenColumn {
            StatGrid(content = listOf(
                { m -> StatCard("Elapsed Time", "3h 45m", m, icon = Icons.Outlined.Schedule) },
                { m -> StatCard("Est. Remaining", "0h 15m", m, icon = Icons.Outlined.Schedule) },
            ))
            SectionCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    Avatar("Vikram Singh", size = AvatarSize.Large)
                    Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                        Text("Vikram Singh", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text("Assigned Technician · Bay 2", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            SectionCard(title = "Tasks Checklist (50%)") {
                tasks.forEachIndexed { i, t ->
                    if (i > 0) HorizontalDivider()
                    TaskRow(t)
                }
            }
            SectionCard(title = "Allocated Spare Parts", contentPadding = false) {
                listOf("Front Brake Pads Set (OEM)" to "Qty 1", "Fully Synth Engine Oil 4L" to "Qty 1").forEachIndexed { i, (part, qty) ->
                    if (i > 0) HorizontalDivider()
                    ListItem(
                        headlineContent = { Text(part) },
                        trailingContent = { Text(qty, style = MaterialTheme.typography.bodyMedium.tabular(), color = MaterialTheme.colorScheme.onSurface) },
                    )
                }
            }
        }
    }
}

@Composable
private fun TaskRow(t: WoTask) {
    var done by rememberSaveable(t.title) { mutableStateOf(t.done) }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        CheckboxRow(done, { done = it }, t.title, Modifier.weight(1f))
        if (!done && t.status != null) StatusBadge(TaskStatus, t.status)
    }
}
