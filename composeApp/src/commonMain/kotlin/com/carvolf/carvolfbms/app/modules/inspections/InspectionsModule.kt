package com.carvolf.carvolfbms.app.modules.inspections

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AssignmentTurnedIn
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.BottomAppBar
import com.carvolf.carvolfbms.app.design.components.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import com.carvolf.carvolfbms.app.design.components.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import com.carvolf.carvolfbms.app.design.components.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.carvolf.carvolfbms.app.design.components.AppScreen
import com.carvolf.carvolfbms.app.design.components.AppTabs
import com.carvolf.carvolfbms.app.design.components.DateField
import com.carvolf.carvolfbms.app.design.components.FieldKind
import com.carvolf.carvolfbms.app.design.components.IconText
import com.carvolf.carvolfbms.app.design.components.Option
import com.carvolf.carvolfbms.app.design.components.PageSection
import com.carvolf.carvolfbms.app.design.components.ScreenColumn
import com.carvolf.carvolfbms.app.design.components.ScreenTopBar
import com.carvolf.carvolfbms.app.design.components.SectionCard
import com.carvolf.carvolfbms.app.design.components.SelectField
import com.carvolf.carvolfbms.app.design.components.StatCard
import com.carvolf.carvolfbms.app.design.components.StatGrid
import com.carvolf.carvolfbms.app.design.components.TabItem
import com.carvolf.carvolfbms.app.design.theme.Spacing
import com.carvolf.carvolfbms.app.design.theme.Tone
import com.carvolf.carvolfbms.app.design.theme.Widths
import com.carvolf.carvolfbms.app.design.theme.carVolf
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
    "08", "Inspections", Icons.Outlined.AssignmentTurnedIn,
    listOf(
        ScreenDef("08.1", "Inspection Dashboard") { InspectionDashboardScreen() },
        ScreenDef("08.2", "Inspection Checklist") { InspectionChecklistScreen() },
        ScreenDef("08.3", "Inspection Report") { InspectionReportScreen() },
        ScreenDef("08.4", "Inspection Create Form") { InspectionCreateScreen() },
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
private fun InspectionDashboardScreen() {
    val nav = LocalModuleNav.current
    val search = rememberTextFieldState()
    AppScreen(floatingActionButton = {
        FloatingActionButton(onClick = { nav.open("08.4") }) { Icon(Icons.Outlined.Add, contentDescription = "New inspection") }
    }, topBar = {
        ScreenTopBar("Inspections", onBack = nav::back, subtitle = "Auto-evaluation and vehicle health records")
    }) {
        ScreenColumn(fabClearance = true) {
            StatGrid(content = listOf(
                { m -> StatCard("Pending", "08", m, hint = "Need Allocation", hintTone = Tone.Warning) },
                { m -> StatCard("In Progress", "03", m, hint = "Active on floor", hintTone = Tone.Info) },
                { m -> StatCard("Completed", "12", m, hint = "Submit today", hintTone = Tone.Success) },
            ))
            OutlinedTextField(
                state = search,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search by CVID, customer or vehicle") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                trailingIcon = if (search.text.isNotEmpty()) ({ IconButton(onClick = { search.clearText() }) { Icon(Icons.Outlined.Close, "Clear search") } }) else null,
                keyboardOptions = FieldKind.Search.keyboardOptions,
                lineLimits = TextFieldLineLimits.SingleLine,
            )
            SectionCard(title = "Active Evaluations", contentPadding = false) {
                evaluations.forEachIndexed { i, e ->
                    if (i > 0) HorizontalDivider()
                    ListItem(
                        headlineContent = {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                                Text(e.vehicle, modifier = Modifier.weight(1f))
                                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                                    StatusBadge(EvaluationStatus, e.status)
                                    StatusBadge(InspectionPriority, e.priority)
                                }
                            }
                        },
                        supportingContent = {
                            Column {
                                Text("${e.plate} · Customer: ${e.customer}")
                                Text("${e.cvid} · Type: ${e.type}", style = MaterialTheme.typography.bodySmall)
                            }
                        },
                        trailingContent = { OutlinedButton(onClick = { nav.open("08.3") }) { Text("View") } },
                        modifier = Modifier.clickable(onClick = { nav.open("08.2") }),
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

private val CHECK_SECTIONS = listOf("Exterior", "Tyres & Wheels", "Brakes", "Engine & Mechanical", "Suspension & Steering").map { TabItem(it) }

@Composable
private fun InspectionChecklistScreen() {
    val nav = LocalModuleNav.current
    var section by rememberSaveable { mutableIntStateOf(0) }
    AppScreen(
        topBar = { ScreenTopBar("Checklist", onBack = nav::back, subtitle = "Hyundai Creta · MH-12-CD-5678") },
        bottomBar = {
            BottomAppBar {
                Button(onClick = { nav.open("08.3") }, modifier = Modifier.weight(1f)) { Text("Complete & Submit Checklist") }
            }
        },
    ) {
        ScreenColumn {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Overall Progress", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                    Text("9 of 42 completed (21%)", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                }
                LinearProgressIndicator(progress = { 9f / 42f }, modifier = Modifier.fillMaxWidth().semantics { contentDescription = "9 of 42 checks completed, 21%" })
            }
            AppTabs(CHECK_SECTIONS, section, { section = it })
            checkItems.forEach { item ->
                SectionCard(title = item.title, headerAction = { StatusBadge(Statuses.inspectionResult, item.result) }) {
                    Surface(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.surfaceVariant) {
                        Text(item.note, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(Spacing.md))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconText(Icons.Outlined.PhotoCamera, "Photos attached (${item.photos})", Modifier.weight(1f))
                        TextButton(onClick = {}) { Text("Edit Details") }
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
    AppScreen(
        topBar = { ScreenTopBar("Evaluation Report", onBack = nav::back, subtitle = "CVID-INS-2024-0234") },
        bottomBar = {
            BottomAppBar {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(onClick = {}, modifier = Modifier.weight(1f)) { Text("Share Report") }
                    Button(onClick = { nav.open("09.3") }, modifier = Modifier.weight(1f)) { Text("Create Estimate") }
                }
            }
        },
    ) {
        ScreenColumn {
            SectionCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                        Text("Hyundai Creta", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text("MH-12-CD-5678 · Suresh Kumar (Inspector)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                        Text("7.2 / 10", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.carVolf.successText)
                        Text("Health Score", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            StatGrid(content = listOf(
                { m -> StatCard("Total Checked", "32", m) },
                { m -> StatCard("Issues Logged", "04", m, icon = Icons.Outlined.WarningAmber) },
                { m -> StatCard("Critical Flaws", "02", m, icon = Icons.Outlined.ErrorOutline) },
            ))
            PageSection("Detailed Defect Log") {
                SectionCard(contentPadding = false) {
                    defects.forEachIndexed { i, d ->
                        if (i > 0) HorizontalDivider()
                        ListItem(
                            headlineContent = {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                                    Text(d.title, modifier = Modifier.weight(1f))
                                    StatusBadge(Statuses.severityTag, d.severity)
                                }
                            },
                            supportingContent = { Text(d.detail) },
                        )
                    }
                }
            }
        }
    }
}

/* ---------- 08.4 Inspection Create Form ---------- */

private val VEHICLES = listOf(
    "Vikram Singh · Mahindra Thar (DL-01-AB-1234)", "Sarah Khan · Hyundai Creta (MH-12-CD-5678)", "Rajesh Singh · Maruti Swift (MH-02-AB-1234)",
).map { Option(it, it) }
private val TYPES = listOf("Full 42-Point Audit", "Pre-Service", "Quality Check", "Pre-Delivery").map { Option(it, it) }
private val INSPECTORS = listOf("Arjun Sharma (Lead Quality Evaluator)", "Suresh Kumar (Inspector)", "Rohan Patil (Technician)").map { Option(it, it) }
private val TEMPLATES = listOf("Standard Pre-Service", "Full 42-Point", "Body & Paint").map { Option(it, it) }
private val PRIORITIES = InspectionPriority.keys.map { Option(it, InspectionPriority.label(it)) }
private val TIMES = listOf("9:30 am", "11:30 am", "2:00 pm", "4:30 pm").map { Option(it, it) }

@Composable
private fun InspectionCreateScreen() {
    val nav = LocalModuleNav.current
    val notes = rememberTextFieldState()
    var vehicle by rememberSaveable { mutableStateOf<String?>(null) }
    var type by rememberSaveable { mutableStateOf<String?>(null) }
    var inspector by rememberSaveable { mutableStateOf<String?>(null) }
    var priority by rememberSaveable { mutableStateOf<String?>("urgent") }
    var template by rememberSaveable { mutableStateOf<String?>(null) }
    var date by remember { mutableStateOf<LocalDate?>(LocalDate(2026, 8, 26)) }
    var time by rememberSaveable { mutableStateOf<String?>("11:30 am") }
    AppScreen(
        topBar = { ScreenTopBar("New Inspection", onBack = nav::back, subtitle = "Allocate template and service personnel") },
        bottomBar = {
            BottomAppBar {
                Button(onClick = { nav.open("08.2") }, modifier = Modifier.weight(1f)) { Text("Start Inspection") }
            }
        },
    ) {
        ScreenColumn(maxWidth = Widths.form) {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.field)) {
                SelectField(VEHICLES, vehicle, { vehicle = it }, label = "Customer & Vehicle")
                SelectField(TYPES, type, { type = it }, label = "Inspection Type")
                SelectField(INSPECTORS, inspector, { inspector = it }, label = "Assign Inspector")
                SelectField(PRIORITIES, priority, { priority = it }, label = "Priority Level")
                SelectField(TEMPLATES, template, { template = it }, label = "Checklist Template")
                DateField(date, { date = it }, label = "Scheduled Date")
                SelectField(TIMES, time, { time = it }, label = "Scheduled Time")
                OutlinedTextField(
                    state = notes,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Summary Notes") },
                    placeholder = { Text("Check customer reported steering vibrations above 80 km/h") },
                    keyboardOptions = FieldKind.Text.keyboardOptions,
                    lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 4),
                )
            }
        }
    }
}
