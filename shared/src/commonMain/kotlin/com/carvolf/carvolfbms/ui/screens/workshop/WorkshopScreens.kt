package com.carvolf.carvolfbms.ui.screens.workshop

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CarRepair
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carvolf.carvolfbms.ui.Cv
import com.carvolf.carvolfbms.ui.design.Caption
import com.carvolf.carvolfbms.ui.design.CardTitle
import com.carvolf.carvolfbms.ui.design.CvCard
import com.carvolf.carvolfbms.ui.design.CvScreen
import com.carvolf.carvolfbms.ui.design.HairLine
import com.carvolf.carvolfbms.ui.design.NanoChip
import com.carvolf.carvolfbms.ui.design.PrimaryButton
import com.carvolf.carvolfbms.ui.design.ProgressBar
import com.carvolf.carvolfbms.ui.design.SecondaryButton
import com.carvolf.carvolfbms.ui.design.Tone
import com.carvolf.carvolfbms.ui.nav.LocalNav
import com.carvolf.carvolfbms.ui.nav.Module
import com.carvolf.carvolfbms.ui.nav.ScreenDef

// Design: CRM Reference / "11 — Workshop Monitor (Mobile)". Mock data mirrors the design copy.
val WorkshopModule = Module(
    "11", "Workshop Monitor", Icons.Outlined.CarRepair,
    listOf(
        ScreenDef("11.1", "Workshop Monitor") { WorkshopMonitorScreen() },
        ScreenDef("11.2", "Vehicle Bay Status") { VehicleBayStatusScreen() },
    ),
)

/* ---------- 11.1 Workshop Monitor ---------- */

private enum class BayState(val label: String, val tone: Tone) {
    Occupied("Occupied", Tone.Indigo), Available("Available", Tone.Green), Maintenance("Maintenance", Tone.Yellow)
}

private data class Bay(
    val name: String, val state: BayState, val wo: String = "--",
    val vehicle: String = "", val technician: String = "", val progress: Int = 0, val note: String = "",
)

private val bays = listOf(
    Bay("Bay 1", BayState.Occupied, "WO-2024-011", "Kia Seltos", "Vikram Singh", 65),
    Bay("Bay 2", BayState.Occupied, "WO-2024-012", "Honda City", "Amit Sharma", 40),
    Bay("Bay 3", BayState.Available, note = "Ready to assign customer check-in vehicle"),
    Bay("Bay 4", BayState.Maintenance, note = "Under regular hydraulic valve maintenance"),
    Bay("Bay 5", BayState.Occupied, "WO-2024-015", "BMW 3 Series", "Sameer Khan", 90),
    Bay("Bay 6", BayState.Available, note = "Ready to assign customer check-in vehicle"),
)

@Composable
fun WorkshopMonitorScreen() {
    val nav = LocalNav.current
    val c = Cv.colors
    CvScreen(
        "Workshop Monitor", subtitle = "Live bay space and turnaround tracking",
        trailing = { CountBadge("10") },
    ) {
        CvCard(padding = 16.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SummaryItem("TOTAL BAYS", "6", c.text, Modifier.weight(1f))
                Box(Modifier.width(1.dp).height(40.dp).background(c.stroke))
                SummaryItem("OCCUPIED", "3", c.primary, Modifier.weight(1f))
                Box(Modifier.width(1.dp).height(40.dp).background(c.stroke))
                SummaryItem("AVAILABLE", "2", c.green, Modifier.weight(1f))
            }
        }
        Text("LIVE BAY WORKSPACE", style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.sp), color = c.text)
        bays.forEach { bay ->
            CvCard(onClick = { nav.open("11.2") }) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(bay.name, style = MaterialTheme.typography.titleSmall.copy(fontSize = 16.sp), color = c.text)
                    NanoChip(bay.state.label, bay.state.tone)
                    Box(Modifier.weight(1f))
                    Caption(bay.wo, maxLines = 1)
                }
                if (bay.state == BayState.Occupied) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        DetailRow("Vehicle:", bay.vehicle, FontWeight.SemiBold)
                        DetailRow("Technician:", bay.technician, FontWeight.Normal)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row {
                            Text("Turnaround Completion", style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = c.subText, modifier = Modifier.weight(1f))
                            Text("${bay.progress}%", style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, fontWeight = FontWeight.SemiBold), color = c.primary)
                        }
                        ProgressBar(bay.progress / 100f, c.primary, height = 6.dp)
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.Info, null, tint = c.subText, modifier = Modifier.size(16.dp))
                        Text(bay.note, style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp), color = c.subText)
                    }
                }
            }
        }
    }
}

@Composable
private fun CountBadge(text: String) {
    Box(Modifier.size(24.dp).clip(CircleShape).background(Cv.colors.red), contentAlignment = Alignment.Center) {
        Text(text, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp), color = Color.White)
    }
}

@Composable
private fun SummaryItem(label: String, value: String, valueColor: Color, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = Cv.colors.subText, textAlign = TextAlign.Center, maxLines = 1)
        Text(value, style = MaterialTheme.typography.titleLarge, color = valueColor)
    }
}

@Composable
private fun DetailRow(label: String, value: String, weight: FontWeight, valueColor: Color = Cv.colors.text) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp), color = Cv.colors.subText, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp, fontWeight = weight), color = valueColor)
    }
}

/* ---------- 11.2 Vehicle Bay Status ---------- */

private enum class StepState { Done, Active, Pending }

private data class JobStep(val title: String, val time: String, val state: StepState)

private val jobSteps = listOf(
    JobStep("Check-In Diagnostics Done", "10:00 AM", StepState.Done),
    JobStep("Brake Pad Replacement", "11:15 AM", StepState.Done),
    JobStep("Engine Tuning & Oil Filter", "In Progress", StepState.Active),
    JobStep("Final Wash & QC Checklist", "Pending", StepState.Pending),
)

@Composable
fun VehicleBayStatusScreen() {
    val nav = LocalNav.current
    val c = Cv.colors
    CvScreen("Bay 2 Status", subtitle = "Live Workspace Tracking") {
        CvCard(radius = 16.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Active Job (WO-0142)", style = MaterialTheme.typography.titleMedium, color = c.text, modifier = Modifier.weight(1f))
                NanoChip("Occupied", Tone.Indigo)
            }
            HairLine()
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                DetailRow("Vehicle model:", "Honda City (Petrol)", FontWeight.SemiBold)
                DetailRow("Reg Number:", "MH-12-CD-5678", FontWeight.Normal)
                DetailRow("Assigned Engineer:", "Amit Sharma", FontWeight.SemiBold, c.primary)
            }
        }
        CvCard {
            CardTitle("Job Timeline")
            Column {
                jobSteps.forEachIndexed { i, s -> TimelineStep(s, last = i == jobSteps.lastIndex) }
            }
        }
        CvCard {
            CardTitle("Parts Ordered")
            listOf(Triple("Mobil 1 Synthetic Engine Oil", "Received", Tone.Green), Triple("Bosch Air Filter Element", "Ordered", Tone.Yellow))
                .forEachIndexed { i, (part, status, tone) ->
                    if (i > 0) HairLine()
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(part, style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp), color = c.text, modifier = Modifier.weight(1f))
                        NanoChip(status, tone)
                    }
                }
        }
        // The design's two "Button-CVG" instances keep their default "Button" label; these are chosen actions.
        PrimaryButton("Update Job Progress")
        SecondaryButton("View Work Order") { nav.open("10.2") }
    }
}

@Composable
private fun TimelineStep(step: JobStep, last: Boolean) {
    val c = Cv.colors
    val dot = when (step.state) { StepState.Done -> c.green; StepState.Active -> c.primary; StepState.Pending -> c.stroke }
    val titleColor = when (step.state) { StepState.Done -> c.text; StepState.Active -> c.primary; StepState.Pending -> c.subText }
    val subColor = if (step.state == StepState.Active) c.primary else c.subText
    val active = step.state == StepState.Active
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 3.dp)) {
            Box(Modifier.size(12.dp).clip(CircleShape).background(dot))
            if (!last) Box(Modifier.width(2.dp).height(30.dp).background(c.stroke))
        }
        Column(Modifier.weight(1f).padding(bottom = if (last) 0.dp else 8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(step.title, style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp, fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal), color = titleColor)
            Text(step.time, style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal), color = subColor)
        }
    }
}
