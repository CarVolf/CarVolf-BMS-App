package com.carvolf.carvolfbms.ui.screens.qc

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carvolf.carvolfbms.ui.Cv
import com.carvolf.carvolfbms.ui.design.Body
import com.carvolf.carvolfbms.ui.design.Caption
import com.carvolf.carvolfbms.ui.design.CardTitle
import com.carvolf.carvolfbms.ui.design.CvCard
import com.carvolf.carvolfbms.ui.design.CvCheck
import com.carvolf.carvolfbms.ui.design.CvScreen
import com.carvolf.carvolfbms.ui.design.HairLine
import com.carvolf.carvolfbms.ui.design.LabelValue
import com.carvolf.carvolfbms.ui.design.NanoChip
import com.carvolf.carvolfbms.ui.design.Tone
import com.carvolf.carvolfbms.ui.design.color
import com.carvolf.carvolfbms.ui.nav.LocalNav
import com.carvolf.carvolfbms.ui.nav.Module
import com.carvolf.carvolfbms.ui.nav.ScreenDef

// Design: CRM Reference / "12 — Quality Control & Delivery (Mobile)". Mock data mirrors the design copy.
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

/* ---------- Private building blocks ---------- */

/** "Button-CVG" (Admin): 40dp, 8dp radius; filled blue when active, pale grey otherwise. */
@Composable
private fun CvgButton(text: String, modifier: Modifier = Modifier, filled: Boolean = true, onClick: () -> Unit = {}) {
    val c = Cv.colors
    Box(
        modifier.fillMaxWidth().height(40.dp).clip(RoundedCornerShape(8.dp)).background(if (filled) c.primary else c.background)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text, style = MaterialTheme.typography.labelLarge, color = if (filled) c.onPrimary else c.text,
            maxLines = 1,
        )
    }
}

/** White card holding a caption on the left and a coloured, bold count on the right. */
@Composable
private fun SummaryBanner(label: String, value: String, tone: Tone) {
    CvCard(padding = 12.dp) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Caption(label, Modifier.weight(1f), maxLines = 2)
            Text(value, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = tone.color(), textAlign = TextAlign.End)
        }
    }
}

/** Card header: vehicle on the left, status chip on the right. */
@Composable
private fun VehicleHeader(vehicle: String, chip: String, tone: Tone) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(vehicle, style = MaterialTheme.typography.titleSmall, color = Cv.colors.text, modifier = Modifier.weight(1f), maxLines = 1)
        NanoChip(chip, tone)
    }
}

/** Small grey uppercase label ("ADDITIONAL DEFECT FOUND"). */
@Composable
private fun Overline(text: String) {
    Text(text, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp), color = Cv.colors.subText)
}

/** Bold section heading in the content flow ("INSPECTION WAITING QUEUE"). */
@Composable
private fun SectionHeading(text: String) {
    Text(text, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = Cv.colors.text)
}

/** "Label: value" with a coloured, optionally larger value (cost lines, deadlines). */
@Composable
private fun MetaLine(label: String, value: String, valueColor: Color, emphasis: Boolean = false) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp), color = Cv.colors.subText)
        Text(
            value,
            style = if (emphasis) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp, fontWeight = FontWeight.Medium),
            color = valueColor,
        )
    }
}

/* ---------- 12.1 Repair Approval ---------- */

private data class RepairRequest(val vehicle: String, val defect: String, val cost: String, val requestedBy: String, val chip: String, val tone: Tone)

private val repairRequests = listOf(
    RepairRequest(
        "Honda City (MH-12-CD-5678)",
        "Front brake pads worn out completely (under 2mm remaining). Requires disc pad replacement.",
        "₹4,850", "Deepak Kumar", "Urgent", Tone.Red,
    ),
    RepairRequest(
        "Maruti Swift (MH-02-AB-1234)",
        "AC cabin filter heavily clogged with dust. Restricting cold airflow.",
        "₹2,850", "Amit Sharma", "Pending", Tone.Yellow,
    ),
)

@Composable
fun RepairApprovalScreen() {
    CvScreen("Additional Repair Approvals", subtitle = "Live Workshop Customer Approvals") {
        SummaryBanner("Awaiting Client Confirmation:", "2 Pending Requests", Tone.Red)
        repairRequests.forEach { RepairRequestCard(it) }
    }
}

@Composable
private fun RepairRequestCard(r: RepairRequest) {
    val c = Cv.colors
    // null = awaiting, true = approved, false = declined
    var decision by rememberSaveable(r.vehicle) { mutableStateOf<Boolean?>(null) }
    CvCard {
        when (decision) {
            null -> VehicleHeader(r.vehicle, r.chip, r.tone)
            true -> VehicleHeader(r.vehicle, "Approved", Tone.Green)
            false -> VehicleHeader(r.vehicle, "Declined", Tone.Gray)
        }
        HairLine()
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Overline("ADDITIONAL DEFECT FOUND")
            Body(r.defect)
            MetaLine("Estimated Cost:", r.cost, c.primary, emphasis = true)
            LabelValue("Requested By:", r.requestedBy)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CvgButton("Approve", Modifier.weight(1f)) { decision = true }
            CvgButton("Decline", Modifier.weight(1f), filled = false) { decision = false }
        }
    }
}

/* ---------- 12.2 QC Dashboard ---------- */

private data class QcItem(val vehicle: String, val job: String, val inspector: String, val chip: String, val tone: Tone)

private val qcQueue = listOf(
    QcItem("Honda City (MH-12-CD-5678)", "Brake Pad Replacement", "Sarah Khan", "Priority", Tone.Red),
    QcItem("Maruti Swift (MH-02-AB-1234)", "Oil Filter Check", "Rajesh Singh", "Waiting", Tone.Indigo),
    QcItem("BMW 3 Series (MH-02-AB-9012)", "Engine Diagnostics", "Rahul Sharma", "Waiting", Tone.Indigo),
)

@Composable
fun QcDashboardScreen() {
    val nav = LocalNav.current
    CvScreen("Quality Control", subtitle = "Inspection and Checklist Center") {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CountTile("PENDING QC", "12", Tone.Gray, Modifier.weight(1f))
                CountTile("PASSED TODAY", "5", Tone.Green, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CountTile("FAILED / REWORK", "3", Tone.Red, Modifier.weight(1f)) { nav.open("12.4") }
                CountTile("AVG ACCURACY", "94%", Tone.Blue, Modifier.weight(1f))
            }
        }
        SectionHeading("INSPECTION WAITING QUEUE")
        qcQueue.forEach { item ->
            CvCard {
                VehicleHeader(item.vehicle, item.chip, item.tone)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    LabelValue("Job Completed:", item.job)
                    LabelValue("QC Inspector:", item.inspector)
                }
                CvgButton("Start Inspection") { nav.open("12.3") }
            }
        }
    }
}

/** Summary tile: grey uppercase label over a large coloured count. Gray tone renders as primary text. */
@Composable
private fun CountTile(label: String, value: String, tone: Tone, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) {
    val c = Cv.colors
    CvCard(modifier, spacing = 4.dp, padding = 12.dp, onClick = onClick) {
        Text(label, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = c.subText, maxLines = 1)
        Text(
            value, style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp),
            color = if (tone == Tone.Gray) c.text else tone.color(), maxLines = 1,
        )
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
fun QcChecklistScreen() {
    val c = Cv.colors
    val nav = LocalNav.current
    CvScreen("QC Checklist", subtitle = "Honda City • MH-12-CD-5678") {
        CvCard(padding = 12.dp, spacing = 4.dp) {
            Body("Anjali Gupta (Owner)", weight = FontWeight.SemiBold)
            Caption("Service: Periodic Maintenance + Brake Overhaul")
        }
        SectionHeading("INSPECTION CHECKLIST")
        checklistItems.forEach { (name, initialPass) -> ChecklistRow(name, initialPass) }
        CvCard {
            CardTitle("Evidence & Notes")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                EvidenceTile(Modifier.weight(1f), Icons.Outlined.CameraAlt, "Upload Photo", c.subText, c.subText, filled = false)
                EvidenceTile(Modifier.weight(1f), Icons.Outlined.Check, "brake_pads_old.jpg", c.green, c.primary, filled = true)
            }
        }
        CvgButton("Submit QC Report") { nav.open("12.4") }
    }
}

@Composable
private fun ChecklistRow(name: String, initialPass: Boolean) {
    val c = Cv.colors
    var pass by rememberSaveable(name) { mutableStateOf(initialPass) }
    CvCard {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Body(name, Modifier.weight(1f), weight = FontWeight.SemiBold, maxLines = 1)
            if (pass) NanoChip("Passed", Tone.Green) else NanoChip("Failed", Tone.Red)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ToggleButton("PASS", pass, c.green, Modifier.weight(1f)) { pass = true }
            ToggleButton("FAIL", !pass, c.red, Modifier.weight(1f)) { pass = false }
        }
    }
}

@Composable
private fun ToggleButton(text: String, on: Boolean, color: Color, modifier: Modifier, onClick: () -> Unit) {
    val c = Cv.colors
    Box(
        modifier.height(32.dp).clip(RoundedCornerShape(8.dp)).background(if (on) color.copy(alpha = 0.08f) else c.background)
            .clickable(role = Role.RadioButton, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold), color = if (on) color else c.text)
    }
}

@Composable
private fun EvidenceTile(modifier: Modifier, icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, iconTint: Color, labelColor: Color, filled: Boolean) {
    val c = Cv.colors
    val shape = RoundedCornerShape(8.dp)
    Column(
        modifier.height(72.dp).clip(shape).background(if (filled) c.surface else c.background)
            .then(if (filled) Modifier.border(1.dp, c.stroke, shape) else Modifier).clickable { },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
    ) {
        Icon(icon, null, tint = iconTint, modifier = Modifier.size(18.dp))
        Caption(label, color = labelColor, maxLines = 1)
    }
}

/* ---------- 12.4 Rework Queue ---------- */

private data class Rework(val vehicle: String, val failure: String, val tech: String, val deadline: String, val chip: String, val tone: Tone)

private val reworks = listOf(
    Rework("Maruti Swift (MH-02-AB-1234)", "Left tail light signal bulb flickering on vibration testing.", "Akram Khan", "Today, 5:00 PM", "Failed", Tone.Red),
    Rework("Hyundai Creta (MH-12-CD-5678)", "Brake pedal feedback spongey under hydraulic pressure check.", "Deepak Kumar", "Today, 6:30 PM", "In Rework", Tone.Yellow),
)

@Composable
fun ReworkQueueScreen() {
    val c = Cv.colors
    val nav = LocalNav.current
    CvScreen("Rework Queue", subtitle = "Failed QC Quality Checklists") {
        SummaryBanner("Current Active Reworks:", "2 Jobs Pending Recertification", Tone.Red)
        reworks.forEach { r ->
            CvCard {
                VehicleHeader(r.vehicle, r.chip, r.tone)
                HairLine()
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Overline("QC FAILURE DESCRIPTION")
                    Body(r.failure)
                    LabelValue("Assigned Tech:", r.tech, c.primary)
                    LabelValue("Rework Deadline:", r.deadline, c.red)
                }
                CvgButton("Re-inspect Vehicle") { nav.open("12.3") }
            }
        }
    }
}

/* ---------- 12.5 Delivery Queue ---------- */

private data class Delivery(val vehicle: String, val customer: String, val jobs: String, val slot: String, val amount: String, val chip: String, val tone: Tone)

private val deliveries = listOf(
    Delivery("Honda City (MH-12-CD-5678)", "Anjali Gupta", "Periodic Service + Brake Overhaul", "4:00 PM - 5:00 PM", "₹13,222", "Ready", Tone.Green),
    Delivery("Maruti Swift (MH-02-AB-1234)", "Rahul Sharma", "Oil Filter Replacement", "5:30 PM - 6:30 PM", "₹4,850", "Scheduled", Tone.Gray),
)

@Composable
fun DeliveryQueueScreen() {
    val c = Cv.colors
    val nav = LocalNav.current
    CvScreen("Vehicle Delivery Queue", subtitle = "Ready for Client Handover") {
        SummaryBanner("Ready for Gate Pass:", "2 Vehicles Awaiting Customer", Tone.Green)
        deliveries.forEach { d ->
            CvCard {
                VehicleHeader(d.vehicle, d.chip, d.tone)
                HairLine()
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LabelValue("Customer Name:", d.customer)
                    LabelValue("Completed Jobs:", d.jobs)
                    LabelValue("Delivery Slot:", d.slot, c.primary)
                    MetaLine("Total Invoice Amt:", d.amount, c.green, emphasis = true)
                }
                CvgButton("Start Handover") { nav.open("12.6") }
            }
        }
    }
}

/* ---------- 12.6 Vehicle Handover ---------- */

@Composable
fun VehicleHandoverScreen() {
    val c = Cv.colors
    val nav = LocalNav.current
    CvScreen("Vehicle Handover", subtitle = "Gate Release and Customer Handover") {
        CvCard(padding = 12.dp, spacing = 4.dp) {
            Body("Hyundai Creta • MH-12-CD-5678", weight = FontWeight.SemiBold)
            Caption("Customer: Anjali Gupta • Total: ₹13,222 (Paid)")
        }
        CvCard {
            CardTitle("Pre-Delivery Verification Checklist")
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                CvCheck("All personal items returned to glovebox", initial = true)
                CvCheck("Premium interior vacuum clean complete", initial = true)
                CvCheck("All diagnostic job card parameters met", initial = true)
                CvCheck("Invoice fully cleared via Google Pay UPI", initial = true)
            }
        }
        CvCard {
            CardTitle("Handover Photographic Evidence")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PhotoSlot("FRONT VIEW", Modifier.weight(1f))
                PhotoSlot("REAR VIEW", Modifier.weight(1f))
            }
        }
        CvCard {
            CardTitle("Customer digital confirmation signature")
            Box(
                Modifier.fillMaxWidth().height(100.dp).clip(RoundedCornerShape(8.dp)).background(c.background),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "Anjali Gupta (Digitally Signed)",
                    style = MaterialTheme.typography.bodySmall.copy(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic),
                    color = c.subText,
                )
            }
        }
        CvCard {
            CardTitle("Verify OTP for Security Gatepass")
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                listOf("4", "2", "0", "9", "1", "6").forEach { d ->
                    Box(
                        Modifier.size(width = 44.dp, height = 50.dp).clip(RoundedCornerShape(12.dp)).background(c.background),
                        contentAlignment = Alignment.Center,
                    ) { Text(d, style = MaterialTheme.typography.titleMedium, color = c.text) }
                }
            }
        }
        CvgButton("Confirm & Release Vehicle") { nav.back() }
    }
}

@Composable
private fun PhotoSlot(label: String, modifier: Modifier) {
    val c = Cv.colors
    Column(
        modifier.height(80.dp).clip(RoundedCornerShape(8.dp)).background(c.background).clickable { },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
    ) {
        Icon(Icons.Outlined.CameraAlt, null, tint = c.subText, modifier = Modifier.size(18.dp))
        Text(label, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = c.subText)
    }
}
