package com.carvolf.carvolfbms.app.modules.workshop

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.carvolf.carvolfbms.app.ghostm.GmIcons
import com.carvolf.carvolfbms.app.ghostm.components.ButtonSize
import com.carvolf.carvolfbms.app.ghostm.components.ButtonVariant
import com.carvolf.carvolfbms.app.ghostm.components.GmActionBar
import com.carvolf.carvolfbms.app.ghostm.components.GmButton
import com.carvolf.carvolfbms.app.ghostm.components.GmCard
import com.carvolf.carvolfbms.app.ghostm.components.GmDivider
import com.carvolf.carvolfbms.app.ghostm.components.GmIconText
import com.carvolf.carvolfbms.app.ghostm.components.GmKeyValue
import com.carvolf.carvolfbms.app.ghostm.components.GmListRow
import com.carvolf.carvolfbms.app.ghostm.components.GmMeter
import com.carvolf.carvolfbms.app.ghostm.components.GmPage
import com.carvolf.carvolfbms.app.ghostm.components.GmPageColumn
import com.carvolf.carvolfbms.app.ghostm.components.GmSection
import com.carvolf.carvolfbms.app.ghostm.components.GmStatCard
import com.carvolf.carvolfbms.app.ghostm.components.GmStatGrid
import com.carvolf.carvolfbms.app.ghostm.components.GmTimeline
import com.carvolf.carvolfbms.app.ghostm.components.GmTimelineEntry
import com.carvolf.carvolfbms.app.ghostm.components.GmTopBar
import com.carvolf.carvolfbms.app.ghostm.tokens.GmSpacing
import com.carvolf.carvolfbms.app.ghostm.tokens.Tone
import com.carvolf.carvolfbms.app.modules.LocalModuleNav
import com.carvolf.carvolfbms.app.modules.Module
import com.carvolf.carvolfbms.app.modules.ScreenDef
import com.carvolf.carvolfbms.app.ui.StatusBadge
import com.carvolf.carvolfbms.app.ui.localStatusGroup
import com.carvolf.carvolfbms.app.ui.tone

// Design: CRM Reference / "11 — Workshop Monitor (Mobile)". Sample data until the bays API exists.
val WorkshopModule = Module(
    "11", "Workshop Monitor", GmIcons.Wrench,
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
    GmPage(topBar = { GmTopBar("Workshop Monitor", onBack = nav::back, subtitle = "Live bay space and turnaround tracking") }) {
        GmPageColumn {
            GmStatGrid(content = listOf(
                { m -> GmStatCard("Total Bays", "6", m, icon = GmIcons.LayoutGrid) },
                { m -> GmStatCard("Occupied", "3", m, icon = GmIcons.Car) },
                { m -> GmStatCard("Available", "2", m, icon = GmIcons.CircleCheck) },
            ))
            GmSection("Live Bay Workspace") {
                bays.forEach { bay ->
                    GmCard(title = bay.name, headerAction = { StatusBadge(BayStatus, bay.status, Modifier.padding(end = GmSpacing.md)) }, onClick = { nav.open("11.2") }) {
                        if (bay.wo != null) {
                            GmKeyValue("Work Order", bay.wo, mono = true)
                            GmKeyValue("Vehicle", bay.vehicle)
                            GmKeyValue("Technician", bay.technician)
                            GmMeter("Turnaround Completion", "${bay.progress}%", bay.progress / 100f)
                        } else {
                            GmIconText(GmIcons.Info, bay.note)
                        }
                    }
                }
            }
        }
    }
}

/* ---------- 11.2 Vehicle Bay Status ---------- */

private val jobSteps = listOf(
    GmTimelineEntry("Check-In Diagnostics Done", "10:00 am", Tone.Success),
    GmTimelineEntry("Brake Pad Replacement", "11:15 am", Tone.Success),
    GmTimelineEntry("Engine Tuning & Oil Filter", "In progress", Tone.Info),
    GmTimelineEntry("Final Wash & QC Checklist", "Pending", Tone.Neutral),
)

private val partsOrdered = listOf("Mobil 1 Synthetic Engine Oil" to "received", "Bosch Air Filter Element" to "ordered")

@Composable
private fun VehicleBayStatusScreen() {
    val nav = LocalModuleNav.current
    GmPage(
        topBar = { GmTopBar("Bay 2 Status", onBack = nav::back, subtitle = "Live workspace tracking") },
        bottomBar = {
            GmActionBar {
                GmButton("View Work Order", onClick = { nav.open("10.2") }, variant = ButtonVariant.Outline, size = ButtonSize.Large, modifier = Modifier.weight(1f))
                GmButton("Update Job Progress", onClick = {}, size = ButtonSize.Large, modifier = Modifier.weight(1f))
            }
        },
    ) {
        GmPageColumn {
            GmCard(title = "Active Job", headerAction = { StatusBadge(BayStatus, "occupied", Modifier.padding(end = GmSpacing.md)) }) {
                GmKeyValue("Work Order", "WO-0142", mono = true)
                GmKeyValue("Vehicle Model", "Honda City (Petrol)")
                GmKeyValue("Reg Number", "MH-12-CD-5678", mono = true)
                GmKeyValue("Assigned Engineer", "Amit Sharma")
            }
            GmCard(title = "Job Timeline") {
                GmTimeline(jobSteps)
            }
            GmCard(title = "Parts Ordered", contentPadding = false) {
                partsOrdered.forEachIndexed { i, (part, status) ->
                    if (i > 0) GmDivider()
                    GmListRow(part, titleTrailing = { StatusBadge(PartOrderStatus, status) })
                }
            }
        }
    }
}
