package com.carvolf.carvolfbms.ui.screens.inspections

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carvolf.carvolfbms.ui.Cv
import com.carvolf.carvolfbms.ui.design.Body
import com.carvolf.carvolfbms.ui.design.Caption
import com.carvolf.carvolfbms.ui.design.CvCard
import com.carvolf.carvolfbms.ui.design.CvDropdown
import com.carvolf.carvolfbms.ui.design.CvIconButton
import com.carvolf.carvolfbms.ui.design.CvScreen
import com.carvolf.carvolfbms.ui.design.CvSearchBar
import com.carvolf.carvolfbms.ui.design.CvTextField
import com.carvolf.carvolfbms.ui.design.HairLine
import com.carvolf.carvolfbms.ui.design.NanoChip
import com.carvolf.carvolfbms.ui.design.PrimaryButton
import com.carvolf.carvolfbms.ui.design.ProgressBar
import com.carvolf.carvolfbms.ui.design.SecondaryButton
import com.carvolf.carvolfbms.ui.design.SectionTitle
import com.carvolf.carvolfbms.ui.design.Tone
import com.carvolf.carvolfbms.ui.design.color
import com.carvolf.carvolfbms.ui.design.rememberFilter
import com.carvolf.carvolfbms.ui.nav.LocalNav
import com.carvolf.carvolfbms.ui.nav.Module
import com.carvolf.carvolfbms.ui.nav.ScreenDef

// Design: CRM Reference / "08 — Inspections (Mobile)". Mock data mirrors the design copy.
val InspectionsModule = Module(
    "08", "Inspections", Icons.Outlined.FactCheck,
    listOf(
        ScreenDef("08.1", "Inspection Dashboard") { InspectionDashboardScreen() },
        ScreenDef("08.2", "Inspection Checklist") { InspectionChecklistScreen() },
        ScreenDef("08.3", "Inspection Report") { InspectionReportScreen() },
        ScreenDef("08.4", "Inspection Create Form") { InspectionCreateScreen() },
    ),
)

/* ---------- 08.1 Inspection Dashboard ---------- */

private data class Evaluation(
    val cvid: String, val status: String, val statusTone: Tone, val vehicle: String, val plate: String,
    val customer: String, val type: String, val urgent: Boolean,
)

private val evaluations = listOf(
    Evaluation("CVID-I8219", "In Progress", Tone.Yellow, "Hyundai Creta", "MH-12-CD-5678", "Sarah Khan", "Pre-Service", urgent = true),
    Evaluation("CVID-I8220", "Pending", Tone.Blue, "Maruti Swift", "MH-02-AB-1234", "Rajesh Singh", "Quality Check", urgent = false),
)

@Composable
fun InspectionDashboardScreen() {
    val nav = LocalNav.current
    val c = Cv.colors
    CvScreen(
        "Inspections", subtitle = "Auto-evaluation & vehicle health records",
        trailing = { CvIconButton(Icons.Outlined.Add, "New inspection") { nav.open("08.4") } },
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CountTile("Pending", "08", "Need Allocation", c.orange, Modifier.weight(1f))
            CountTile("In Progress", "03", "Active on floor", c.primary, Modifier.weight(1f))
            CountTile("Completed", "12", "Submit today", c.green, Modifier.weight(1f))
        }
        CvSearchBar("Search by CVID, customer or vehicle...")
        SectionTitle("Active Evaluations")
        evaluations.forEach { e ->
            CvCard(onClick = { nav.open("08.2") }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(e.cvid, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = c.primary, modifier = Modifier.weight(1f))
                    NanoChip(e.status, e.statusTone)
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Body(e.vehicle, weight = FontWeight.Bold)
                    Caption("${e.plate} • Customer: ${e.customer}", maxLines = 1)
                }
                HairLine()
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Caption("Type: ${e.type}", Modifier.weight(1f))
                    Text(
                        if (e.urgent) "Urgent" else "Normal",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = if (e.urgent) c.red else c.text,
                    )
                    SmallOutlineButton("View") { nav.open("08.3") }
                }
            }
        }
    }
}

/** 3-up tile: grey label, big number, coloured caption. */
@Composable
private fun CountTile(label: String, value: String, caption: String, captionColor: Color, modifier: Modifier) {
    val c = Cv.colors
    CvCard(modifier, padding = 14.dp, spacing = 6.dp) {
        Text(label, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 11.sp), color = c.subText, maxLines = 1)
        Text(value, style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp), color = c.text, maxLines = 1)
        Text(caption, style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp), color = captionColor, maxLines = 1)
    }
}

@Composable
private fun SmallOutlineButton(text: String, onClick: () -> Unit) {
    val c = Cv.colors
    val shape = RoundedCornerShape(6.dp)
    Box(
        Modifier.clip(shape).background(c.background).border(1.dp, c.stroke, shape).clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) { Text(text, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = c.text) }
}

/* ---------- 08.2 Inspection Checklist ---------- */

private data class CheckItem(val title: String, val note: String, val status: String, val tone: Tone, val photos: Int)

private val checkItems = listOf(
    CheckItem("Front Bumper Condition", "No scratches or paint loss.", "Good", Tone.Green, 1),
    CheckItem("Left Body Panel Damage", "Minor scratch near wheel arch.", "Minor", Tone.Yellow, 1),
    CheckItem("Roof & Windshield", "Multiple small hail dents.", "Major", Tone.Red, 1),
)

@Composable
fun InspectionChecklistScreen() {
    val nav = LocalNav.current
    val c = Cv.colors
    CvScreen(
        "Checklist", subtitle = "Hyundai Creta • MH-12-CD-5678",
        footer = { PrimaryButton("Complete & Submit Checklist") { nav.open("08.3") } },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Overall Progress", style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp), color = c.subText, modifier = Modifier.weight(1f))
                Text("9 of 42 completed (21%)", style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold), color = c.primary)
            }
            ProgressBar(9f / 42f, c.primary, height = 8.dp)
        }
        rememberFilter(listOf("Exterior", "Tyres & Wheels", "Brakes", "Engine & Mechanical", "Suspension & Steering"))
        checkItems.forEach { item ->
            CvCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Body(item.title, Modifier.weight(1f), weight = FontWeight.Bold)
                    NanoChip(item.status, item.tone)
                }
                Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).background(c.background).padding(10.dp)) {
                    Caption(item.note)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Outlined.PhotoCamera, null, tint = c.subText, modifier = Modifier.size(16.dp))
                    Caption("Photos attached (${item.photos})", Modifier.weight(1f))
                    Text(
                        "Edit details", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 11.sp), color = c.primary,
                        modifier = Modifier.clickable { },
                    )
                }
            }
        }
    }
}

/* ---------- 08.3 Inspection Report ---------- */

private data class Defect(val title: String, val detail: String, val severity: String, val tone: Tone)

private val defects = listOf(
    Defect("Front Brake Pads", "Wear level exceeded safety limits. Immediate replacement required.", "Critical", Tone.Red),
    Defect("Engine Coolant Low", "Coolant is below minimum level marker.", "Moderate", Tone.Yellow),
    Defect("Front suspension Leakage", "Front left hydraulic strut has a prominent oil leakage.", "Critical", Tone.Red),
)

@Composable
fun InspectionReportScreen() {
    val nav = LocalNav.current
    val c = Cv.colors
    CvScreen(
        "Evaluation Report", subtitle = "CVID-INS-2024-0234",
        footer = {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SecondaryButton("Share Report", Modifier.weight(1f), height = 46.dp)
                PrimaryButton("Create Estimate", Modifier.weight(1f)) { nav.open("09.3") }
            }
        },
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Hyundai Creta", style = MaterialTheme.typography.titleSmall.copy(fontSize = 16.sp), color = c.text)
                Caption("MH-12-CD-5678 • Suresh Kumar (Inspector)")
            }
            Box(Modifier.clip(RoundedCornerShape(8.dp)).background(c.green.copy(alpha = 0.10f)).padding(horizontal = 12.dp, vertical = 8.dp)) {
                Text("7.2 / 10", style = MaterialTheme.typography.titleSmall.copy(fontSize = 16.sp), color = c.green)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ReportTile("32", "Total Checked", c.text, Modifier.weight(1f))
            ReportTile("04", "Issues Logged", c.orange, Modifier.weight(1f))
            ReportTile("02", "Critical Flaws", c.red, Modifier.weight(1f))
        }
        SectionTitle("Detailed Defect Log")
        defects.forEach { d ->
            CvCard(spacing = 8.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Body(d.title, Modifier.weight(1f), weight = FontWeight.Bold)
                    NanoChip(d.severity, d.tone)
                }
                Caption(d.detail)
            }
        }
    }
}

@Composable
private fun ReportTile(value: String, label: String, valueColor: Color, modifier: Modifier) {
    CvCard(modifier, radius = 10.dp, padding = 12.dp, spacing = 4.dp) {
        Text(value, style = MaterialTheme.typography.titleMedium, color = valueColor, maxLines = 1)
        Text(label, style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = Cv.colors.subText, maxLines = 1)
    }
}

/* ---------- 08.4 Inspection Create Form ---------- */

@Composable
fun InspectionCreateScreen() {
    val nav = LocalNav.current
    val c = Cv.colors
    CvScreen(
        "New Inspection", subtitle = "Allocate template & service personnel",
        footer = { PrimaryButton("Start Inspection") { nav.open("08.2") } },
    ) {
        CvDropdown(
            "Select Customer & Vehicle",
            listOf("Vikram Singh • Mahindra Thar (DL-01-AB-1234)", "Sarah Khan • Hyundai Creta (MH-12-CD-5678)", "Rajesh Singh • Maruti Swift (MH-02-AB-1234)"),
        )
        CvDropdown("Inspection Type", listOf("Full 42-Point Audit", "Pre-Service", "Quality Check", "Pre-Delivery"))
        CvDropdown("Assign Inspector", listOf("Arjun Sharma (Lead Quality Evaluator)", "Suresh Kumar (Inspector)", "Rohan Patil (Technician)"))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Priority Level", style = MaterialTheme.typography.labelLarge, color = c.text)
                PriorityBox()
            }
            CvDropdown("Checklist Template", listOf("Standard Pre-Service", "Full 42-Point", "Body & Paint"), Modifier.weight(1f))
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Scheduled Date & Time", style = MaterialTheme.typography.labelLarge, color = c.text)
            ValueBox("26 Aug 2026 • 11:30 AM") {
                Icon(Icons.Outlined.CalendarToday, null, tint = c.subText, modifier = Modifier.size(16.dp))
            }
        }
        CvTextField("Summary Notes", "Check customer reported steering vibrations above 80 km/h...", lines = 4)
    }
}

/** Priority picker: the selected level is shown in its colour (Urgent = red), like the design. */
@Composable
private fun PriorityBox() {
    val c = Cv.colors
    val levels = listOf("Urgent" to Tone.Red, "High" to Tone.Orange, "Normal" to Tone.Blue, "Low" to Tone.Gray)
    var index by rememberSaveable { mutableStateOf(0) }
    var open by remember { mutableStateOf(false) }
    Box {
        ValueBox(levels[index].first, levels[index].second.color(), onClick = { open = true }) {
            Icon(Icons.Filled.KeyboardArrowDown, null, tint = c.subText, modifier = Modifier.size(18.dp))
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            levels.forEachIndexed { i, (l, _) -> DropdownMenuItem(text = { Text(l) }, onClick = { index = i; open = false }) }
        }
    }
}

/** Read-only input-style box with a trailing icon (date picker row, priority picker). */
@Composable
private fun ValueBox(text: String, textColor: Color = Cv.colors.text, onClick: () -> Unit = {}, trailing: @Composable () -> Unit) {
    val c = Cv.colors
    val shape = RoundedCornerShape(12.dp)
    Row(
        Modifier.fillMaxWidth().height(46.dp).clip(shape).background(c.surface).border(1.dp, c.stroke, shape).clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = if (textColor == c.text) FontWeight.Normal else FontWeight.SemiBold),
            color = textColor, modifier = Modifier.weight(1f), maxLines = 1,
        )
        trailing()
    }
}
