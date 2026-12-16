package com.carvolf.carvolfbms.app.modules.qc

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AssignmentTurnedIn
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.BottomAppBar
import com.carvolf.carvolfbms.app.design.components.ButtonWithIconPadding
import com.carvolf.carvolfbms.app.design.components.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import com.carvolf.carvolfbms.app.design.components.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import com.carvolf.carvolfbms.app.design.components.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.carvolf.carvolfbms.app.design.components.AppScreen
import com.carvolf.carvolfbms.app.design.components.AppTabs
import com.carvolf.carvolfbms.app.design.components.CheckboxRow
import com.carvolf.carvolfbms.app.design.components.DigitsOnly
import com.carvolf.carvolfbms.app.design.components.FieldKind
import com.carvolf.carvolfbms.app.design.components.IconTile
import com.carvolf.carvolfbms.app.design.components.InlineAlert
import com.carvolf.carvolfbms.app.design.components.KeyValueRow
import com.carvolf.carvolfbms.app.design.components.NumberPlate
import com.carvolf.carvolfbms.app.design.components.PageSection
import com.carvolf.carvolfbms.app.design.components.ScreenColumn
import com.carvolf.carvolfbms.app.design.components.ScreenTopBar
import com.carvolf.carvolfbms.app.design.components.SectionCard
import com.carvolf.carvolfbms.app.design.components.StatCard
import com.carvolf.carvolfbms.app.design.components.StatGrid
import com.carvolf.carvolfbms.app.design.components.TabItem
import com.carvolf.carvolfbms.app.design.theme.Spacing
import com.carvolf.carvolfbms.app.design.theme.Tone
import com.carvolf.carvolfbms.app.modules.LocalModuleNav
import com.carvolf.carvolfbms.app.modules.Module
import com.carvolf.carvolfbms.app.modules.ScreenDef
import com.carvolf.carvolfbms.app.ui.StatusBadge
import com.carvolf.carvolfbms.app.ui.Statuses
import com.carvolf.carvolfbms.app.ui.localStatusGroup
import com.carvolf.carvolfbms.app.ui.tone

// Design: CRM Reference / "12 — Quality Control & Delivery (Mobile)". Sample data until the QC API exists.
val QualityControlModule = Module(
    "12", "Quality Control & Delivery", Icons.Outlined.VerifiedUser,
    listOf(
        ScreenDef("12.1", "Repair Approval") { RepairApprovalScreen() },
        ScreenDef("12.2", "QC Dashboard") { QcDashboardScreen() },
        ScreenDef("12.3", "QC Checklist") { QcChecklistScreen() },
        ScreenDef("12.4", "Rework Queue") { ReworkQueueScreen() },
        ScreenDef("12.5", "Delivery Queue") { DeliveryQueueScreen() },
        ScreenDef("12.6", "Vehicle Handover") { VehicleHandoverScreen() },
    ),
)

// Not in the web's status.ts yet: add it there, then move it to Statuses.
private val QcQueueStatus = localStatusGroup(
    "priority" to ("Priority" tone Tone.Error),
    "waiting" to ("Waiting" tone Tone.Neutral),
)

// Not in the web's status.ts yet: add it there, then move it to Statuses.
private val ReworkStatus = localStatusGroup(
    "failed" to ("Failed" tone Tone.Error),
    "in_rework" to ("In Rework" tone Tone.Warning),
)

// Not in the web's status.ts yet: add it there, then move it to Statuses.
private val DeliverySlotStatus = localStatusGroup(
    "ready" to ("Ready" tone Tone.Success),
    "scheduled" to ("Scheduled" tone Tone.Neutral),
)

/** Small upper-case label above a block of text, e.g. "Additional Defect Found". */
@Composable
private fun Overline(text: String) {
    Text(text.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

/* ---------- 12.1 Repair Approval ---------- */

private data class RepairRequest(
    val vehicle: String, val plate: String, val defect: String, val cost: String, val requestedBy: String, val urgent: Boolean,
)

private val repairRequests = listOf(
    RepairRequest(
        "Honda City", "MH-12-CD-5678",
        "Front brake pads worn out completely (under 2mm remaining). Requires disc pad replacement.",
        "₹4,850", "Deepak Kumar", urgent = true,
    ),
    RepairRequest(
        "Maruti Swift", "MH-02-AB-1234",
        "AC cabin filter heavily clogged with dust. Restricting cold airflow.",
        "₹2,850", "Amit Sharma", urgent = false,
    ),
)

@Composable
private fun RepairApprovalScreen() {
    val nav = LocalModuleNav.current
    AppScreen(topBar = { ScreenTopBar("Additional Repair Approvals", onBack = nav::back, subtitle = "Live workshop customer approvals") }) {
        ScreenColumn {
            InlineAlert("2 pending requests", title = "Awaiting Client Confirmation", tone = Tone.Warning)
            repairRequests.forEach { RepairRequestCard(it) }
        }
    }
}

@Composable
private fun RepairRequestCard(r: RepairRequest) {
    // Key of Statuses.approvalStatus: pending until the customer approves or declines.
    var decision by rememberSaveable(r.plate) { mutableStateOf("pending") }
    SectionCard(
        title = r.vehicle,
        headerAction = {
            Row(Modifier.padding(end = Spacing.sm), horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                if (r.urgent && decision == "pending") StatusBadge(Statuses.priorityTag, "high")
                StatusBadge(Statuses.approvalStatus, decision)
            }
        },
        footer = if (decision == "pending") ({
            TextButton(onClick = { decision = "rejected" }) { Text("Decline") }
            OutlinedButton(onClick = { decision = "approved" }, contentPadding = ButtonWithIconPadding) {
                Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
                Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                Text("Approve")
            }
        }) else null,
    ) {
        NumberPlate(r.plate)
        HorizontalDivider()
        Overline("Additional Defect Found")
        Text(r.defect, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
        KeyValueRow("Estimated Cost", r.cost, numeric = true)
        KeyValueRow("Requested By", r.requestedBy)
    }
}

/* ---------- 12.2 QC Dashboard ---------- */

private data class QcItem(val vehicle: String, val plate: String, val job: String, val inspector: String, val status: String)

private val qcQueue = listOf(
    QcItem("Honda City", "MH-12-CD-5678", "Brake Pad Replacement", "Sarah Khan", "priority"),
    QcItem("Maruti Swift", "MH-02-AB-1234", "Oil Filter Check", "Rajesh Singh", "waiting"),
    QcItem("BMW 3 Series", "MH-02-AB-9012", "Engine Diagnostics", "Rahul Sharma", "waiting"),
)

@Composable
private fun QcDashboardScreen() {
    val nav = LocalModuleNav.current
    AppScreen(topBar = { ScreenTopBar("Quality Control", onBack = nav::back, subtitle = "Inspection and checklist center") }) {
        ScreenColumn {
            StatGrid(content = listOf(
                { m -> StatCard("Pending QC", "12", m, icon = Icons.Outlined.AssignmentTurnedIn) },
                { m -> StatCard("Passed Today", "5", m, icon = Icons.Outlined.CheckCircle) },
                { m -> StatCard("Failed / Rework", "3", m, icon = Icons.Outlined.WarningAmber, onClick = { nav.open("12.4") }) },
                { m -> StatCard("Avg Accuracy", "94%", m, icon = Icons.Outlined.Speed) },
            ))
            PageSection("Inspection Waiting Queue") {
                qcQueue.forEach { item ->
                    SectionCard(
                        title = item.vehicle,
                        headerAction = { StatusBadge(QcQueueStatus, item.status, Modifier.padding(end = Spacing.sm)) },
                        footer = { OutlinedButton(onClick = { nav.open("12.3") }) { Text("Start Inspection") } },
                    ) {
                        NumberPlate(item.plate)
                        KeyValueRow("Job Completed", item.job)
                        KeyValueRow("QC Inspector", item.inspector)
                    }
                }
            }
        }
    }
}

/* ---------- 12.3 QC Checklist ---------- */

private val checklistItems = listOf(
    "Engine & Mechanical Systems" to true,
    "Brakes & Suspension Fluid" to true,
    "AC & Climate Control Cooling" to true,
    "Exterior Wash & Vacuum Cleanliness" to true,
    "Electrical Systems & Signal Lights" to false,
)

@Composable
private fun QcChecklistScreen() {
    val nav = LocalModuleNav.current
    AppScreen(
        topBar = { ScreenTopBar("QC Checklist", onBack = nav::back, subtitle = "Honda City · MH-12-CD-5678") },
        bottomBar = { BottomAppBar { Button(onClick = { nav.open("12.4") }, modifier = Modifier.weight(1f)) { Text("Submit QC Report") } } },
    ) {
        ScreenColumn {
            SectionCard(compact = true) {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    Text("Anjali Gupta (Owner)", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    Text("Service: Periodic Maintenance + Brake Overhaul", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            PageSection("Inspection Checklist") {
                SectionCard(contentPadding = false) {
                    checklistItems.forEachIndexed { i, (name, initialPass) ->
                        if (i > 0) HorizontalDivider()
                        ChecklistRow(name, initialPass)
                    }
                }
            }
            SectionCard(title = "Evidence & Notes") {
                ListItem(
                    headlineContent = { Text("brake_pads_old.jpg", maxLines = 1) },
                    supportingContent = { Text("Uploaded", maxLines = 1) },
                    leadingContent = { IconTile(Icons.Outlined.CheckCircle, tone = Tone.Success) },
                )
                OutlinedButton(onClick = {}, modifier = Modifier.fillMaxWidth(), contentPadding = ButtonWithIconPadding) {
                    Icon(Icons.Outlined.PhotoCamera, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
                    Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                    Text("Upload Photo")
                }
            }
        }
    }
}

private val PASS_FAIL = listOf(TabItem("Pass"), TabItem("Fail"))

/** One checklist item: its result as a badge, and a Pass / Fail switch. */
@Composable
private fun ChecklistRow(name: String, initialPass: Boolean) {
    var pass by rememberSaveable(name) { mutableStateOf(initialPass) }
    Column(
        Modifier.padding(horizontal = Spacing.md, vertical = Spacing.sm),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Text(name, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
            StatusBadge(Statuses.qcResult, if (pass) "pass" else "fail")
        }
        AppTabs(PASS_FAIL, if (pass) 0 else 1, { pass = it == 0 }, segmented = true)
    }
}

/* ---------- 12.4 Rework Queue ---------- */

private data class Rework(val vehicle: String, val plate: String, val failure: String, val tech: String, val deadline: String, val status: String)

private val reworks = listOf(
    Rework("Maruti Swift", "MH-02-AB-1234", "Left tail light signal bulb flickering on vibration testing.", "Akram Khan", "Today, 5:00 pm", "failed"),
    Rework("Hyundai Creta", "MH-12-CD-5678", "Brake pedal feedback spongey under hydraulic pressure check.", "Deepak Kumar", "Today, 6:30 pm", "in_rework"),
)

@Composable
private fun ReworkQueueScreen() {
    val nav = LocalModuleNav.current
    AppScreen(topBar = { ScreenTopBar("Rework Queue", onBack = nav::back, subtitle = "Failed QC quality checklists") }) {
        ScreenColumn {
            InlineAlert("2 jobs pending recertification", title = "Current Active Reworks", tone = Tone.Warning)
            reworks.forEach { r ->
                SectionCard(
                    title = r.vehicle,
                    headerAction = { StatusBadge(ReworkStatus, r.status, Modifier.padding(end = Spacing.sm)) },
                    footer = { OutlinedButton(onClick = { nav.open("12.3") }) { Text("Re-inspect Vehicle") } },
                ) {
                    NumberPlate(r.plate)
                    HorizontalDivider()
                    Overline("QC Failure Description")
                    Text(r.failure, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                    KeyValueRow("Assigned Tech", r.tech)
                    KeyValueRow("Rework Deadline", r.deadline)
                }
            }
        }
    }
}

/* ---------- 12.5 Delivery Queue ---------- */

private data class Delivery(
    val vehicle: String, val plate: String, val customer: String, val jobs: String, val slot: String, val amount: String, val status: String,
)

private val deliveries = listOf(
    Delivery("Honda City", "MH-12-CD-5678", "Anjali Gupta", "Periodic Service + Brake Overhaul", "4:00 pm – 5:00 pm", "₹13,222", "ready"),
    Delivery("Maruti Swift", "MH-02-AB-1234", "Rahul Sharma", "Oil Filter Replacement", "5:30 pm – 6:30 pm", "₹4,850", "scheduled"),
)

@Composable
private fun DeliveryQueueScreen() {
    val nav = LocalModuleNav.current
    AppScreen(topBar = { ScreenTopBar("Vehicle Delivery Queue", onBack = nav::back, subtitle = "Ready for client handover") }) {
        ScreenColumn {
            InlineAlert("2 vehicles awaiting customer", title = "Ready for Gate Pass", tone = Tone.Success)
            deliveries.forEach { d ->
                SectionCard(
                    title = d.vehicle,
                    headerAction = { StatusBadge(DeliverySlotStatus, d.status, Modifier.padding(end = Spacing.sm)) },
                    footer = { OutlinedButton(onClick = { nav.open("12.6") }) { Text("Start Handover") } },
                ) {
                    NumberPlate(d.plate)
                    HorizontalDivider()
                    KeyValueRow("Customer Name", d.customer)
                    KeyValueRow("Completed Jobs", d.jobs)
                    KeyValueRow("Delivery Slot", d.slot)
                    KeyValueRow("Total Invoice Amt", d.amount, numeric = true)
                }
            }
        }
    }
}

/* ---------- 12.6 Vehicle Handover ---------- */

private val handoverChecks = listOf(
    "All personal items returned to glovebox",
    "Premium interior vacuum clean complete",
    "All diagnostic job card parameters met",
    "Invoice fully cleared via Google Pay UPI",
)

@Composable
private fun VehicleHandoverScreen() {
    val nav = LocalModuleNav.current
    val otp = rememberTextFieldState("420916")
    AppScreen(
        topBar = { ScreenTopBar("Vehicle Handover", onBack = nav::back, subtitle = "Gate release and customer handover") },
        bottomBar = { BottomAppBar { Button(onClick = nav::back, modifier = Modifier.weight(1f)) { Text("Confirm & Release Vehicle") } } },
    ) {
        ScreenColumn {
            SectionCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    Text("Hyundai Creta", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                    NumberPlate("MH-12-CD-5678")
                }
                KeyValueRow("Customer", "Anjali Gupta")
                KeyValueRow("Total", "₹13,222", numeric = true, trailing = { StatusBadge(Statuses.invoiceStatus, "paid") })
            }
            SectionCard(title = "Pre-Delivery Verification Checklist") {
                handoverChecks.forEach { label ->
                    var checked by rememberSaveable(label) { mutableStateOf(true) }
                    CheckboxRow(checked, { checked = it }, label)
                }
            }
            SectionCard(title = "Handover Photographic Evidence") {
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    OutlinedButton(onClick = {}, modifier = Modifier.weight(1f), contentPadding = ButtonWithIconPadding) {
                        Icon(Icons.Outlined.PhotoCamera, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
                        Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                        Text("Front View")
                    }
                    OutlinedButton(onClick = {}, modifier = Modifier.weight(1f), contentPadding = ButtonWithIconPadding) {
                        Icon(Icons.Outlined.PhotoCamera, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
                        Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                        Text("Rear View")
                    }
                }
            }
            SectionCard(title = "Customer Digital Confirmation Signature") {
                // Signature pad placeholder until the capture flow exists.
                Surface(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.surfaceVariant) {
                    Column(Modifier.fillMaxWidth().padding(Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                        Text("Anjali Gupta (Digitally Signed)", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = Spacing.sm).align(Alignment.CenterHorizontally))
                    }
                }
            }
            SectionCard(title = "Verify OTP for Security Gatepass") {
                OutlinedTextField(
                    state = otp,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Gate Pass OTP *") },
                    placeholder = { Text("6-digit code") },
                    keyboardOptions = FieldKind.Number.keyboardOptions,
                    inputTransformation = DigitsOnly(max = 6),
                    lineLimits = TextFieldLineLimits.SingleLine,
                )
            }
        }
    }
}
