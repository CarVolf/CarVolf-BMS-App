package com.carvolf.carvolfbms.app.modules.workshop

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.BottomAppBar
import com.carvolf.carvolfbms.app.design.components.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import com.carvolf.carvolfbms.app.design.components.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import com.carvolf.carvolfbms.app.design.components.AppScreen
import com.carvolf.carvolfbms.app.design.components.IconText
import com.carvolf.carvolfbms.app.design.components.KeyValueRow
import com.carvolf.carvolfbms.app.design.components.Meter
import com.carvolf.carvolfbms.app.design.components.PageSection
import com.carvolf.carvolfbms.app.design.components.ScreenColumn
import com.carvolf.carvolfbms.app.design.components.ScreenTopBar
import com.carvolf.carvolfbms.app.design.components.SectionCard
import com.carvolf.carvolfbms.app.design.components.StatCard
import com.carvolf.carvolfbms.app.design.components.StatGrid
import com.carvolf.carvolfbms.app.design.components.Timeline
import com.carvolf.carvolfbms.app.design.components.TimelineEntry
import com.carvolf.carvolfbms.app.design.theme.Spacing
import com.carvolf.carvolfbms.app.design.theme.Tone
import com.carvolf.carvolfbms.app.modules.LocalModuleNav
import com.carvolf.carvolfbms.app.modules.Module
import com.carvolf.carvolfbms.app.modules.ScreenDef
import com.carvolf.carvolfbms.app.ui.StatusBadge
import com.carvolf.carvolfbms.app.ui.localStatusGroup
import com.carvolf.carvolfbms.app.ui.tone

// Design: CRM Reference / "11 — Workshop Monitor (Mobile)". Sample data until the bays API exists.
val WorkshopModule = Module(
    "11", "Workshop Monitor", Icons.Outlined.Build,
    listOf(
        ScreenDef("11.1", "Workshop Monitor") { WorkshopMonitorScreen() },
        ScreenDef("11.2", "Vehicle Bay Status") { VehicleBayStatusScreen() },
    ),
)

// Not in the web's status.ts yet: add it there, then move it to Statuses.
private val BayStatus = localStatusGroup(
    "occupied" to ("Occupied" tone Tone.Info),
    "available" to ("Available" tone Tone.Success),
    "maintenance" to ("Maintenance" tone Tone.Warning),
)

// Not in the web's status.ts yet: add it there, then move it to Statuses.
private val PartOrderStatus = localStatusGroup(
    "received" to ("Received" tone Tone.Success),
    "ordered" to ("Ordered" tone Tone.Warning),
)

/* ---------- 11.1 Workshop Monitor ---------- */

/** [status] is a key of [BayStatus]; occupied bays carry a work order, the others a note. */
private data class Bay(
    val name: String, val status: String, val wo: String? = null,
    val vehicle: String = "", val technician: String = "", val progress: Int = 0, val note: String = "",
)

private val bays = listOf(
    Bay("Bay 1", "occupied", "WO-2024-011", "Kia Seltos", "Vikram Singh", 65),
    Bay("Bay 2", "occupied", "WO-2024-012", "Honda City", "Amit Sharma", 40),
    Bay("Bay 3", "available", note = "Ready to assign customer check-in vehicle"),
    Bay("Bay 4", "maintenance", note = "Under regular hydraulic valve maintenance"),
    Bay("Bay 5", "occupied", "WO-2024-015", "BMW 3 Series", "Sameer Khan", 90),
    Bay("Bay 6", "available", note = "Ready to assign customer check-in vehicle"),
)

@Composable
private fun WorkshopMonitorScreen() {
    val nav = LocalModuleNav.current
    AppScreen(topBar = { ScreenTopBar("Workshop Monitor", onBack = nav::back, subtitle = "Live bay space and turnaround tracking") }) {
        ScreenColumn {
            StatGrid(content = listOf(
                { m -> StatCard("Total Bays", "6", m, icon = Icons.Outlined.GridView) },
                { m -> StatCard("Occupied", "3", m, icon = Icons.Outlined.DirectionsCar) },
                { m -> StatCard("Available", "2", m, icon = Icons.Outlined.CheckCircle) },
            ))
            PageSection("Live Bay Workspace") {
                bays.forEach { bay ->
                    SectionCard(title = bay.name, headerAction = { StatusBadge(BayStatus, bay.status, Modifier.padding(end = Spacing.sm)) }, onClick = { nav.open("11.2") }) {
                        if (bay.wo != null) {
                            KeyValueRow("Work Order", bay.wo, mono = true)
                            KeyValueRow("Vehicle", bay.vehicle)
                            KeyValueRow("Technician", bay.technician)
                            Meter("Turnaround Completion", "${bay.progress}%", bay.progress / 100f)
                        } else {
                            IconText(Icons.Outlined.Info, bay.note)
                        }
                    }
                }
            }
        }
    }
}

/* ---------- 11.2 Vehicle Bay Status ---------- */

private val jobSteps = listOf(
    TimelineEntry("Check-In Diagnostics Done", "10:00 am", Tone.Success),
    TimelineEntry("Brake Pad Replacement", "11:15 am", Tone.Success),
    TimelineEntry("Engine Tuning & Oil Filter", "In progress", Tone.Info),
    TimelineEntry("Final Wash & QC Checklist", "Pending", Tone.Neutral),
)

private val partsOrdered = listOf("Mobil 1 Synthetic Engine Oil" to "received", "Bosch Air Filter Element" to "ordered")

@Composable
private fun VehicleBayStatusScreen() {
    val nav = LocalModuleNav.current
    AppScreen(
        topBar = { ScreenTopBar("Bay 2 Status", onBack = nav::back, subtitle = "Live workspace tracking") },
        bottomBar = {
            BottomAppBar {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(onClick = { nav.open("10.2") }, modifier = Modifier.weight(1f)) { Text("View Work Order") }
                    Button(onClick = {}, modifier = Modifier.weight(1f)) { Text("Update Job Progress") }
                }
            }
        },
    ) {
        ScreenColumn {
            SectionCard(title = "Active Job", headerAction = { StatusBadge(BayStatus, "occupied", Modifier.padding(end = Spacing.sm)) }) {
                KeyValueRow("Work Order", "WO-0142", mono = true)
                KeyValueRow("Vehicle Model", "Honda City (Petrol)")
                KeyValueRow("Reg Number", "MH-12-CD-5678", mono = true)
                KeyValueRow("Assigned Engineer", "Amit Sharma")
            }
            SectionCard(title = "Job Timeline") {
                Timeline(jobSteps)
            }
            SectionCard(title = "Parts Ordered", contentPadding = false) {
                partsOrdered.forEachIndexed { i, (part, status) ->
                    if (i > 0) HorizontalDivider()
                    ListItem(
                        headlineContent = {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                                Text(part, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                StatusBadge(PartOrderStatus, status)
                            }
                        },
                    )
                }
            }
        }
    }
}
