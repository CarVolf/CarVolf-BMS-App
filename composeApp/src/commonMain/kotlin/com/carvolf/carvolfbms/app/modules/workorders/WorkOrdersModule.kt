package com.carvolf.carvolfbms.app.modules.workorders

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.carvolf.carvolfbms.app.ghostm.components.GmMeter
import com.carvolf.carvolfbms.app.ghostm.components.GmPage
import com.carvolf.carvolfbms.app.ghostm.components.GmPageColumn
import com.carvolf.carvolfbms.app.ghostm.components.GmStatCard
import com.carvolf.carvolfbms.app.ghostm.components.GmStatGrid
import com.carvolf.carvolfbms.app.ghostm.components.GmTopBar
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

/* ---------- 10.1 Work Order Dashboard ---------- */

private data class WorkOrder(val id: String, val status: String, val customer: String, val vehicle: String, val technician: String, val progress: Int)

// "On Hold" in the design is the web's "paused" work-order status.
private val workOrders = listOf(
    WorkOrder("WO-2024-0342", "in_progress", "Anjali Gupta", "Hyundai Creta", "Vikram Singh", 40),
    WorkOrder("WO-2024-0343", "completed", "Sarah Khan", "Maruti Swift", "Rohan Patil", 100),
    WorkOrder("WO-2024-0344", "paused", "Rajesh Singh", "BMW 3 Series", "Sameer Khan", 10),
)

@Composable
private fun WorkOrderDashboardScreen() {
    val nav = LocalModuleNav.current
    val colors = GmTheme.colors
    GmPage(topBar = { GmTopBar("Work Orders", onBack = nav::back, subtitle = "Live tracking of workshop floor") }) {
        GmPageColumn {
            GmStatGrid(content = listOf(
                { m -> GmStatCard(Statuses.workOrderStatus.label("in_progress"), "12", m) },
                { m -> GmStatCard(Statuses.workOrderStatus.label("completed"), "8", m) },
                { m -> GmStatCard(Statuses.workOrderStatus.label("paused"), "3", m) },
            ))
            workOrders.forEach { wo ->
                // A card per work order (not a list row): each carries a progress meter.
                GmCard(compact = true, onClick = { nav.open("10.2") }) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                        Text(wo.id, style = GmType.code, color = colors.textPrimary, modifier = Modifier.weight(1f))
                        StatusBadge(Statuses.workOrderStatus, wo.status)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(GmSpacing.xs)) {
                        Text("${wo.customer} · ${wo.vehicle}", style = GmType.label, color = colors.textPrimary, maxLines = 1)
                        Text("Technician: ${wo.technician}", style = GmType.bodySmall, color = colors.textMuted)
                    }
                    GmMeter("Completion Progress", "${wo.progress}%", wo.progress / 100f, tone = if (wo.progress >= 100) Tone.Success else null)
                }
            }
        }
    }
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
