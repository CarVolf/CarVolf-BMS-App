package com.carvolf.carvolfbms.app.modules.qc

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.rememberTextFieldState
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
import com.carvolf.carvolfbms.app.ghostm.components.ButtonSize
import com.carvolf.carvolfbms.app.ghostm.components.ButtonVariant
import com.carvolf.carvolfbms.app.ghostm.components.DigitsOnly
import com.carvolf.carvolfbms.app.ghostm.components.FieldKind
import com.carvolf.carvolfbms.app.ghostm.components.GmActionBar
import com.carvolf.carvolfbms.app.ghostm.components.GmAlert
import com.carvolf.carvolfbms.app.ghostm.components.GmButton
import com.carvolf.carvolfbms.app.ghostm.components.GmCard
import com.carvolf.carvolfbms.app.ghostm.components.GmCheckbox
import com.carvolf.carvolfbms.app.ghostm.components.GmDivider
import com.carvolf.carvolfbms.app.ghostm.components.GmIconTile
import com.carvolf.carvolfbms.app.ghostm.components.GmInset
import com.carvolf.carvolfbms.app.ghostm.components.GmKeyValue
import com.carvolf.carvolfbms.app.ghostm.components.GmListRow
import com.carvolf.carvolfbms.app.ghostm.components.GmPage
import com.carvolf.carvolfbms.app.ghostm.components.GmPageColumn
import com.carvolf.carvolfbms.app.ghostm.components.GmPlate
import com.carvolf.carvolfbms.app.ghostm.components.GmSection
import com.carvolf.carvolfbms.app.ghostm.components.GmStatCard
import com.carvolf.carvolfbms.app.ghostm.components.GmStatGrid
import com.carvolf.carvolfbms.app.ghostm.components.GmTab
import com.carvolf.carvolfbms.app.ghostm.components.GmTabs
import com.carvolf.carvolfbms.app.ghostm.components.GmTextField
import com.carvolf.carvolfbms.app.ghostm.components.GmTopBar
import com.carvolf.carvolfbms.app.ghostm.components.TabStyle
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

// Design: CRM Reference / "12 — Quality Control & Delivery (Mobile)". Sample data until the QC API exists.
val QualityControlModule = Module(
    "12", "Quality Control & Delivery", GmIcons.ShieldCheck,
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
    Text(text.uppercase(), style = GmType.overline, color = GmTheme.colors.textMuted)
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
    GmPage(topBar = { GmTopBar("Additional Repair Approvals", onBack = nav::back, subtitle = "Live workshop customer approvals") }) {
        GmPageColumn {
            GmAlert("2 pending requests", title = "Awaiting Client Confirmation", tone = Tone.Warning)
            repairRequests.forEach { RepairRequestCard(it) }
        }
    }
}

@Composable
private fun RepairRequestCard(r: RepairRequest) {
    val colors = GmTheme.colors
    // Key of Statuses.approvalStatus: pending until the customer approves or declines.
    var decision by rememberSaveable(r.plate) { mutableStateOf("pending") }
    GmCard(
        title = r.vehicle,
        headerAction = {
            Row(Modifier.padding(end = GmSpacing.md), horizontalArrangement = Arrangement.spacedBy(GmSpacing.xs)) {
                if (r.urgent && decision == "pending") StatusBadge(Statuses.priorityTag, "high")
                StatusBadge(Statuses.approvalStatus, decision)
            }
        },
        footer = if (decision == "pending") ({
            GmButton("Decline", onClick = { decision = "rejected" }, variant = ButtonVariant.Ghost)
            GmButton("Approve", onClick = { decision = "approved" }, variant = ButtonVariant.Outline, leadingIcon = GmIcons.Check)
        }) else null,
    ) {
        GmPlate(r.plate)
        GmDivider()
        Overline("Additional Defect Found")
        Text(r.defect, style = GmType.body, color = colors.textPrimary)
        GmKeyValue("Estimated Cost", r.cost, numeric = true)
        GmKeyValue("Requested By", r.requestedBy)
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
    GmPage(topBar = { GmTopBar("Quality Control", onBack = nav::back, subtitle = "Inspection and checklist center") }) {
        GmPageColumn {
            GmStatGrid(content = listOf(
                { m -> GmStatCard("Pending QC", "12", m, icon = GmIcons.ClipboardCheck) },
                { m -> GmStatCard("Passed Today", "5", m, icon = GmIcons.CircleCheck) },
                { m -> GmStatCard("Failed / Rework", "3", m, icon = GmIcons.TriangleAlert, onClick = { nav.open("12.4") }) },
                { m -> GmStatCard("Avg Accuracy", "94%", m, icon = GmIcons.Gauge) },
            ))
            GmSection("Inspection Waiting Queue") {
                qcQueue.forEach { item ->
                    GmCard(
                        title = item.vehicle,
                        headerAction = { StatusBadge(QcQueueStatus, item.status, Modifier.padding(end = GmSpacing.md)) },
                        footer = { GmButton("Start Inspection", onClick = { nav.open("12.3") }, variant = ButtonVariant.Outline) },
                    ) {
                        GmPlate(item.plate)
                        GmKeyValue("Job Completed", item.job)
                        GmKeyValue("QC Inspector", item.inspector)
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
    val colors = GmTheme.colors
    GmPage(
        topBar = { GmTopBar("QC Checklist", onBack = nav::back, subtitle = "Honda City · MH-12-CD-5678") },
        bottomBar = { GmActionBar { GmButton("Submit QC Report", onClick = { nav.open("12.4") }, size = ButtonSize.Large, modifier = Modifier.weight(1f)) } },
    ) {
        GmPageColumn {
            GmCard(compact = true) {
                Column(verticalArrangement = Arrangement.spacedBy(GmSpacing.xs)) {
                    Text("Anjali Gupta (Owner)", style = GmType.h4, color = colors.textPrimary)
                    Text("Service: Periodic Maintenance + Brake Overhaul", style = GmType.bodySmall, color = colors.textMuted)
                }
            }
            GmSection("Inspection Checklist") {
                GmCard(contentPadding = false) {
                    checklistItems.forEachIndexed { i, (name, initialPass) ->
                        if (i > 0) GmDivider()
                        ChecklistRow(name, initialPass)
                    }
                }
            }
            GmCard(title = "Evidence & Notes") {
                GmListRow(
                    "brake_pads_old.jpg",
                    description = "Uploaded",
                    leading = { GmIconTile(GmIcons.CircleCheck, tone = Tone.Success) },
                )
                GmButton("Upload Photo", onClick = {}, variant = ButtonVariant.Outline, leadingIcon = GmIcons.Camera, fullWidth = true)
            }
        }
    }
}

private val PASS_FAIL = listOf(GmTab("Pass"), GmTab("Fail"))

/** One checklist item: its result as a badge, and a Pass / Fail switch. */
@Composable
private fun ChecklistRow(name: String, initialPass: Boolean) {
    val colors = GmTheme.colors
    var pass by rememberSaveable(name) { mutableStateOf(initialPass) }
    Column(
        Modifier.padding(horizontal = GmSpacing.rowHorizontal, vertical = GmSpacing.rowVertical),
        verticalArrangement = Arrangement.spacedBy(GmSpacing.sm),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
            Text(name, style = GmType.label, color = colors.textPrimary, modifier = Modifier.weight(1f))
            StatusBadge(Statuses.qcResult, if (pass) "pass" else "fail")
        }
        GmTabs(PASS_FAIL, if (pass) 0 else 1, { pass = it == 0 }, style = TabStyle.Segmented)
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
    val colors = GmTheme.colors
    GmPage(topBar = { GmTopBar("Rework Queue", onBack = nav::back, subtitle = "Failed QC quality checklists") }) {
        GmPageColumn {
            GmAlert("2 jobs pending recertification", title = "Current Active Reworks", tone = Tone.Warning)
            reworks.forEach { r ->
                GmCard(
                    title = r.vehicle,
                    headerAction = { StatusBadge(ReworkStatus, r.status, Modifier.padding(end = GmSpacing.md)) },
                    footer = { GmButton("Re-inspect Vehicle", onClick = { nav.open("12.3") }, variant = ButtonVariant.Outline) },
                ) {
                    GmPlate(r.plate)
                    GmDivider()
                    Overline("QC Failure Description")
                    Text(r.failure, style = GmType.body, color = colors.textPrimary)
                    GmKeyValue("Assigned Tech", r.tech)
                    GmKeyValue("Rework Deadline", r.deadline)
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
    GmPage(topBar = { GmTopBar("Vehicle Delivery Queue", onBack = nav::back, subtitle = "Ready for client handover") }) {
        GmPageColumn {
            GmAlert("2 vehicles awaiting customer", title = "Ready for Gate Pass", tone = Tone.Success)
            deliveries.forEach { d ->
                GmCard(
                    title = d.vehicle,
                    headerAction = { StatusBadge(DeliverySlotStatus, d.status, Modifier.padding(end = GmSpacing.md)) },
                    footer = { GmButton("Start Handover", onClick = { nav.open("12.6") }, variant = ButtonVariant.Outline) },
                ) {
                    GmPlate(d.plate)
                    GmDivider()
                    GmKeyValue("Customer Name", d.customer)
                    GmKeyValue("Completed Jobs", d.jobs)
                    GmKeyValue("Delivery Slot", d.slot)
                    GmKeyValue("Total Invoice Amt", d.amount, numeric = true)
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
    val colors = GmTheme.colors
    val otp = rememberTextFieldState("420916")
    GmPage(
        topBar = { GmTopBar("Vehicle Handover", onBack = nav::back, subtitle = "Gate release and customer handover") },
        bottomBar = { GmActionBar { GmButton("Confirm & Release Vehicle", onClick = nav::back, size = ButtonSize.Large, modifier = Modifier.weight(1f)) } },
    ) {
        GmPageColumn {
            GmCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.md)) {
                    Text("Hyundai Creta", style = GmType.h4, color = colors.textPrimary, modifier = Modifier.weight(1f))
                    GmPlate("MH-12-CD-5678")
                }
                GmKeyValue("Customer", "Anjali Gupta")
                GmKeyValue("Total", "₹13,222", numeric = true, trailing = { StatusBadge(Statuses.invoiceStatus, "paid") })
            }
            GmCard(title = "Pre-Delivery Verification Checklist") {
                handoverChecks.forEach { label ->
                    var checked by rememberSaveable(label) { mutableStateOf(true) }
                    GmCheckbox(checked, { checked = it }, label)
                }
            }
            GmCard(title = "Handover Photographic Evidence") {
                Row(horizontalArrangement = Arrangement.spacedBy(GmSpacing.md)) {
                    GmButton("Front View", onClick = {}, variant = ButtonVariant.Outline, leadingIcon = GmIcons.Camera, modifier = Modifier.weight(1f))
                    GmButton("Rear View", onClick = {}, variant = ButtonVariant.Outline, leadingIcon = GmIcons.Camera, modifier = Modifier.weight(1f))
                }
            }
            GmCard(title = "Customer Digital Confirmation Signature") {
                // Signature pad placeholder until the capture flow exists.
                GmInset {
                    Text("Anjali Gupta (Digitally Signed)", style = GmType.body, color = colors.textMuted,
                        modifier = Modifier.padding(vertical = GmSpacing.xxl).align(Alignment.CenterHorizontally))
                }
            }
            GmCard(title = "Verify OTP for Security Gatepass") {
                GmTextField(otp, "Gate Pass OTP", placeholder = "6-digit code", kind = FieldKind.Number,
                    inputTransformation = DigitsOnly(max = 6), required = true)
            }
        }
    }
}
