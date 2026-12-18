package com.carvolf.carvolfbms.app.modules.inspections

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.carvolf.carvolfbms.app.ghostm.GmIcons
import com.carvolf.carvolfbms.app.ghostm.GmTheme
import com.carvolf.carvolfbms.app.ghostm.components.ButtonSize
import com.carvolf.carvolfbms.app.ghostm.components.ButtonVariant
import com.carvolf.carvolfbms.app.ghostm.components.GmActionBar
import com.carvolf.carvolfbms.app.ghostm.components.GmButton
import com.carvolf.carvolfbms.app.ghostm.components.GmCard
import com.carvolf.carvolfbms.app.ghostm.components.GmDateField
import com.carvolf.carvolfbms.app.ghostm.components.GmDivider
import com.carvolf.carvolfbms.app.ghostm.components.GmFab
import com.carvolf.carvolfbms.app.ghostm.components.GmFormSheet
import com.carvolf.carvolfbms.app.ghostm.components.GmFieldGroup
import com.carvolf.carvolfbms.app.ghostm.components.GmIconText
import com.carvolf.carvolfbms.app.ghostm.components.GmInset
import com.carvolf.carvolfbms.app.ghostm.components.GmListRow
import com.carvolf.carvolfbms.app.ghostm.components.GmOption
import com.carvolf.carvolfbms.app.ghostm.components.GmPage
import com.carvolf.carvolfbms.app.ghostm.components.GmPageColumn
import com.carvolf.carvolfbms.app.ghostm.components.GmProgressBar
import com.carvolf.carvolfbms.app.ghostm.components.GmSearchField
import com.carvolf.carvolfbms.app.ghostm.components.GmSection
import com.carvolf.carvolfbms.app.ghostm.components.GmSelectField
import com.carvolf.carvolfbms.app.ghostm.components.GmStatCard
import com.carvolf.carvolfbms.app.ghostm.components.GmStatGrid
import com.carvolf.carvolfbms.app.ghostm.components.GmTab
import com.carvolf.carvolfbms.app.ghostm.components.GmTabs
import com.carvolf.carvolfbms.app.ghostm.components.GmTextField
import com.carvolf.carvolfbms.app.ghostm.components.GmTopBar
import com.carvolf.carvolfbms.app.ghostm.components.TabStyle
import com.carvolf.carvolfbms.app.ghostm.tokens.GmLayout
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
import kotlinx.datetime.LocalDate

// Design: CRM Reference / "08 — Inspections (Mobile)". Sample data until the inspections API exists.
val InspectionsModule = Module(
    "08", "Inspections", GmIcons.ClipboardCheck,
    listOf(
        ScreenDef("08.1", "Inspection Dashboard") { InspectionDashboardScreen() },
        ScreenDef("08.2", "Inspection Checklist") { InspectionChecklistScreen() },
        ScreenDef("08.3", "Inspection Report") { InspectionReportScreen() },
        ScreenDef("08.4", "Inspection Create Form") { InspectionDashboardScreen(startCreating = true) },
    ),
)

// Not in the web's status.ts yet: add it there, then move it to Statuses.
private val EvaluationStatus = localStatusGroup(
    "pending" to ("Pending" tone Tone.Info),
    "in_progress" to ("In Progress" tone Tone.Warning),
)

// Not in the web's status.ts yet: add it there, then move it to Statuses.
private val InspectionPriority = localStatusGroup(
    "urgent" to ("Urgent" tone Tone.Error),
    "high" to ("High" tone Tone.Warning),
    "normal" to ("Normal" tone Tone.Info),
    "low" to ("Low" tone Tone.Neutral),
)

/* ---------- 08.1 Inspection Dashboard ---------- */

private data class Evaluation(
    val cvid: String, val status: String, val vehicle: String, val plate: String,
    val customer: String, val type: String, val priority: String,
)

private val evaluations = listOf(
    Evaluation("CVID-I8219", "in_progress", "Hyundai Creta", "MH-12-CD-5678", "Sarah Khan", "Pre-Service", "urgent"),
    Evaluation("CVID-I8220", "pending", "Maruti Swift", "MH-02-AB-1234", "Rajesh Singh", "Quality Check", "normal"),
)

@Composable
private fun InspectionDashboardScreen(startCreating: Boolean = false) {
    val nav = LocalModuleNav.current
    val search = rememberTextFieldState()
    var creating by rememberSaveable { mutableStateOf(startCreating) }
    if (creating) InspectionCreateSheet(onDismiss = { creating = false }, onStart = { creating = false; nav.open("08.2") })
    GmPage(floatingActionButton = { GmFab("New inspection", onClick = { creating = true }) }, topBar = {
        GmTopBar("Inspections", onBack = nav::back, subtitle = "Auto-evaluation and vehicle health records")
    }) {
        GmPageColumn(fabClearance = true) {
            GmStatGrid(content = listOf(
                { m -> GmStatCard("Pending", "08", m, hint = "Need Allocation", hintTone = Tone.Warning) },
                { m -> GmStatCard("In Progress", "03", m, hint = "Active on floor", hintTone = Tone.Info) },
                { m -> GmStatCard("Completed", "12", m, hint = "Submit today", hintTone = Tone.Success) },
            ))
            GmSearchField(search, "Search by CVID, customer or vehicle")
            GmCard(title = "Active Evaluations", contentPadding = false) {
                evaluations.forEachIndexed { i, e ->
                    if (i > 0) GmDivider()
                    GmListRow(
                        e.vehicle,
                        description = "${e.plate} · Customer: ${e.customer}",
                        meta = "${e.cvid} · Type: ${e.type}",
                        titleTrailing = {
                            Row(horizontalArrangement = Arrangement.spacedBy(GmSpacing.xs)) {
                                StatusBadge(EvaluationStatus, e.status)
                                StatusBadge(InspectionPriority, e.priority)
                            }
                        },
                        trailing = { GmButton("View", onClick = { nav.open("08.3") }, variant = ButtonVariant.Outline, size = ButtonSize.Small) },
                        onClick = { nav.open("08.2") },
                    )
                }
            }
        }
    }
}

/* ---------- 08.2 Inspection Checklist ---------- */

private data class CheckItem(val title: String, val note: String, val result: String, val photos: Int)

// Results use the web's inspection result group: ok (was "Good"), attention (was "Minor"), issue (was "Major").
private val checkItems = listOf(
    CheckItem("Front Bumper Condition", "No scratches or paint loss.", "ok", 1),
    CheckItem("Left Body Panel Damage", "Minor scratch near wheel arch.", "attention", 1),
    CheckItem("Roof & Windshield", "Multiple small hail dents.", "issue", 1),
)

private val CHECK_SECTIONS = listOf("Exterior", "Tyres & Wheels", "Brakes", "Engine & Mechanical", "Suspension & Steering").map { GmTab(it) }

@Composable
private fun InspectionChecklistScreen() {
    val nav = LocalModuleNav.current
    val colors = GmTheme.colors
    var section by rememberSaveable { mutableIntStateOf(0) }
    GmPage(
        topBar = { GmTopBar("Checklist", onBack = nav::back, subtitle = "Hyundai Creta · MH-12-CD-5678") },
        bottomBar = {
            GmActionBar { GmButton("Complete & Submit Checklist", onClick = { nav.open("08.3") }, size = ButtonSize.Large, modifier = Modifier.weight(1f)) }
        },
    ) {
        GmPageColumn {
            Column(verticalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Overall Progress", style = GmType.body, color = colors.textMuted, modifier = Modifier.weight(1f))
                    Text("9 of 42 completed (21%)", style = GmType.label, color = colors.textPrimary)
                }
                GmProgressBar(9f / 42f, contentDescription = "9 of 42 checks completed, 21%")
            }
            GmTabs(CHECK_SECTIONS, section, { section = it })
            checkItems.forEach { item ->
                GmCard(title = item.title, headerAction = { StatusBadge(Statuses.inspectionResult, item.result) }) {
                    GmInset { Text(item.note, style = GmType.body, color = colors.textSecondary) }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        GmIconText(GmIcons.Camera, "Photos attached (${item.photos})", Modifier.weight(1f))
                        GmButton("Edit Details", onClick = {}, variant = ButtonVariant.Link, size = ButtonSize.Small)
                    }
                }
            }
        }
    }
}

/* ---------- 08.3 Inspection Report ---------- */

private data class Defect(val title: String, val detail: String, val severity: String)

// Severity uses the web's severity group: critical, and warning (was "Moderate").
private val defects = listOf(
    Defect("Front Brake Pads", "Wear level exceeded safety limits. Immediate replacement required.", "critical"),
    Defect("Engine Coolant Low", "Coolant is below minimum level marker.", "warning"),
    Defect("Front Suspension Leakage", "Front left hydraulic strut has a prominent oil leakage.", "critical"),
)

@Composable
private fun InspectionReportScreen() {
    val nav = LocalModuleNav.current
    val colors = GmTheme.colors
    GmPage(
        topBar = { GmTopBar("Evaluation Report", onBack = nav::back, subtitle = "CVID-INS-2024-0234") },
        bottomBar = {
            GmActionBar {
                GmButton("Share Report", onClick = {}, variant = ButtonVariant.Outline, size = ButtonSize.Large, modifier = Modifier.weight(1f))
                GmButton("Create Estimate", onClick = { nav.open("09.3") }, size = ButtonSize.Large, modifier = Modifier.weight(1f))
            }
        },
    ) {
        GmPageColumn {
            GmCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.lg)) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(GmSpacing.xs)) {
                        Text("Hyundai Creta", style = GmType.h3, color = colors.textPrimary)
                        Text("MH-12-CD-5678 · Suresh Kumar (Inspector)", style = GmType.bodySmall, color = colors.textMuted)
                    }
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(GmSpacing.xs)) {
                        Text("7.2 / 10", style = GmType.h3, color = colors.successText)
                        Text("Health Score", style = GmType.bodySmall, color = colors.textMuted)
                    }
                }
            }
            GmStatGrid(content = listOf(
                { m -> GmStatCard("Total Checked", "32", m) },
                { m -> GmStatCard("Issues Logged", "04", m, icon = GmIcons.TriangleAlert) },
                { m -> GmStatCard("Critical Flaws", "02", m, icon = GmIcons.CircleAlert) },
            ))
            GmSection("Detailed Defect Log") {
                GmCard(contentPadding = false) {
                    defects.forEachIndexed { i, d ->
                        if (i > 0) GmDivider()
                        GmListRow(d.title, description = d.detail, titleTrailing = { StatusBadge(Statuses.severityTag, d.severity) })
                    }
                }
            }
        }
    }
}

/* ---------- 08.4 Inspection Create Form ---------- */

private val VEHICLES = listOf(
    "Vikram Singh · Mahindra Thar (DL-01-AB-1234)", "Sarah Khan · Hyundai Creta (MH-12-CD-5678)", "Rajesh Singh · Maruti Swift (MH-02-AB-1234)",
).map { GmOption(it, it) }
private val TYPES = listOf("Full 42-Point Audit", "Pre-Service", "Quality Check", "Pre-Delivery").map { GmOption(it, it) }
private val INSPECTORS = listOf("Arjun Sharma (Lead Quality Evaluator)", "Suresh Kumar (Inspector)", "Rohan Patil (Technician)").map { GmOption(it, it) }
private val TEMPLATES = listOf("Standard Pre-Service", "Full 42-Point", "Body & Paint").map { GmOption(it, it) }
private val PRIORITIES = InspectionPriority.keys.map { GmOption(it, InspectionPriority.label(it)) }
private val TIMES = listOf("9:30 am", "11:30 am", "2:00 pm", "4:30 pm").map { GmOption(it, it) }

@Composable
private fun InspectionCreateSheet(onDismiss: () -> Unit, onStart: () -> Unit) {
    val notes = rememberTextFieldState()
    var vehicle by rememberSaveable { mutableStateOf<String?>(null) }
    var type by rememberSaveable { mutableStateOf<String?>(null) }
    var inspector by rememberSaveable { mutableStateOf<String?>(null) }
    var priority by rememberSaveable { mutableStateOf<String?>("urgent") }
    var template by rememberSaveable { mutableStateOf<String?>(null) }
    var date by remember { mutableStateOf<LocalDate?>(LocalDate(2026, 8, 26)) }
    var time by rememberSaveable { mutableStateOf<String?>("11:30 am") }
    GmFormSheet(
        "New Inspection",
        onDismiss = onDismiss,
        subtitle = "Allocate template and service personnel",
        unsaved = if (vehicle != null || type != null || inspector != null || notes.text.isNotBlank()) "inspection" else null,
        actions = { GmButton("Start Inspection", onClick = onStart, size = ButtonSize.Large, modifier = Modifier.weight(1f)) },
    ) {
        GmPageColumn(maxWidth = GmLayout.formMaxWidth) {
            GmFieldGroup {
                GmSelectField(VEHICLES, vehicle, { vehicle = it }, label = "Customer & Vehicle")
                GmSelectField(TYPES, type, { type = it }, label = "Inspection Type")
                GmSelectField(INSPECTORS, inspector, { inspector = it }, label = "Assign Inspector")
                GmSelectField(PRIORITIES, priority, { priority = it }, label = "Priority Level")
                GmSelectField(TEMPLATES, template, { template = it }, label = "Checklist Template")
                GmDateField(date, { date = it }, label = "Scheduled Date")
                GmSelectField(TIMES, time, { time = it }, label = "Scheduled Time")
                GmTextField(notes, "Summary Notes", placeholder = "Check customer reported steering vibrations above 80 km/h", lines = 4)
            }
        }
    }
}
