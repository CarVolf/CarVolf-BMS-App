package com.carvolf.carvolfbms.ui.screens.workorders

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.CheckBoxOutlineBlank
import androidx.compose.material.icons.outlined.Person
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carvolf.carvolfbms.ui.Cv
import com.carvolf.carvolfbms.ui.design.Body
import com.carvolf.carvolfbms.ui.design.Caption
import com.carvolf.carvolfbms.ui.design.CardTitle
import com.carvolf.carvolfbms.ui.design.CvCard
import com.carvolf.carvolfbms.ui.design.CvScreen
import com.carvolf.carvolfbms.ui.design.HairLine
import com.carvolf.carvolfbms.ui.design.IconBadge
import com.carvolf.carvolfbms.ui.design.NanoChip
import com.carvolf.carvolfbms.ui.design.PrimaryButton
import com.carvolf.carvolfbms.ui.design.ProgressBar
import com.carvolf.carvolfbms.ui.design.SecondaryButton
import com.carvolf.carvolfbms.ui.design.Tone
import com.carvolf.carvolfbms.ui.design.color
import com.carvolf.carvolfbms.ui.nav.LocalNav
import com.carvolf.carvolfbms.ui.nav.Module
import com.carvolf.carvolfbms.ui.nav.ScreenDef

// Design: CRM Reference / "10 — Work Orders (Mobile)". Mock data mirrors the design copy.
val WorkOrdersModule = Module(
    "10", "Work Orders", Icons.Outlined.Build,
    listOf(
        ScreenDef("10.1", "Work Order Dashboard") { WorkOrderDashboardScreen() },
        ScreenDef("10.2", "Work Order Details") { WorkOrderDetailsScreen() },
    ),
)

/* ---------- 10.1 Work Order Dashboard ---------- */

private data class WorkOrder(val id: String, val status: String, val tone: Tone, val customer: String, val vehicle: String, val technician: String, val progress: Int)

private val workOrders = listOf(
    WorkOrder("WO-2024-0342", "In Progress", Tone.Yellow, "Anjali Gupta", "Hyundai Creta", "Vikram Singh", 40),
    WorkOrder("WO-2024-0343", "Completed", Tone.Green, "Sarah Khan", "Maruti Swift", "Rohan Patil", 100),
    WorkOrder("WO-2024-0344", "On Hold", Tone.Red, "Rajesh Singh", "BMW 3 Series", "Sameer Khan", 10),
)

@Composable
fun WorkOrderDashboardScreen() {
    val nav = LocalNav.current
    val c = Cv.colors
    CvScreen("Work Orders", subtitle = "Live tracking of workshop floor") {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StateTile("In Progress", "12", Tone.Yellow, Modifier.weight(1f))
            StateTile("Completed", "8", Tone.Green, Modifier.weight(1f))
            StateTile("On Hold", "3", Tone.Red, Modifier.weight(1f))
        }
        workOrders.forEach { wo ->
            CvCard(onClick = { nav.open("10.2") }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(wo.id, style = MaterialTheme.typography.titleSmall, color = c.primary, modifier = Modifier.weight(1f))
                    NanoChip(wo.status, wo.tone)
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Body("${wo.customer} • ${wo.vehicle}", weight = FontWeight.SemiBold, maxLines = 1)
                    Caption("Technician: ${wo.technician}")
                }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row {
                        SmallText("Completion Progress", c.subText, Modifier.weight(1f))
                        SmallText("${wo.progress}%", c.text, weight = FontWeight.SemiBold)
                    }
                    ProgressBar(wo.progress / 100f, if (wo.progress >= 100) c.green else c.primary, height = 6.dp)
                }
            }
        }
    }
}

@Composable
private fun SmallText(text: String, color: Color, modifier: Modifier = Modifier, weight: FontWeight = FontWeight.Normal) =
    Text(text, style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, fontWeight = weight), color = color, modifier = modifier, maxLines = 1)

/** 3-up stat tile with the design's tinted "Active State" pill. */
@Composable
private fun StateTile(label: String, value: String, tone: Tone, modifier: Modifier) {
    val c = Cv.colors
    CvCard(modifier, padding = 12.dp, spacing = 6.dp) {
        Text(label, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 10.sp), color = c.subText, maxLines = 1)
        Text(value, style = MaterialTheme.typography.titleMedium, color = c.text, maxLines = 1)
        Box(Modifier.clip(RoundedCornerShape(4.dp)).background(tone.color().copy(alpha = 0.10f)).padding(horizontal = 6.dp, vertical = 2.dp)) {
            Text("Active State", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 10.sp), color = tone.color(), maxLines = 1)
        }
    }
}

/* ---------- 10.2 Work Order Details ---------- */

private data class WoTask(val title: String, val done: Boolean, val status: String? = null, val tone: Tone = Tone.Gray)

private val tasks = listOf(
    WoTask("Engine Oil Flush & Change", done = true),
    WoTask("Oil Filter replacement plug check", done = true),
    WoTask("OEM Brake Pad Assembly replacement", done = false, status = "In Progress", tone = Tone.Yellow),
    WoTask("AC Gas R134a Flush and Refill Pack", done = false, status = "Pending", tone = Tone.Gray),
)

@Composable
fun WorkOrderDetailsScreen() {
    val c = Cv.colors
    CvScreen(
        "WO-2024-0342", subtitle = "Hyundai Creta • Bay 2",
        footer = {
            PrimaryButton("Complete Work Order", color = c.green)
            SecondaryButton("Log Extra Parts")
        },
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TimeTile("ELAPSED TIME", "3h 45m", c.primary, Modifier.weight(1f))
            TimeTile("EST. REMAINING", "0h 15m", c.yellow, Modifier.weight(1f))
        }
        CvCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                IconBadge(Icons.Outlined.Person, Tone.Blue, 44.dp)
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Body("Vikram Singh", weight = FontWeight.Bold)
                    Caption("Assigned Technician • Bay 2")
                }
            }
        }
        CvCard {
            CardTitle("Tasks Checklist (50%)")
            tasks.forEachIndexed { i, t ->
                if (i > 0) HairLine()
                TaskRow(t)
            }
        }
        CvCard {
            CardTitle("Allocated Spare Parts")
            listOf("Front Brake Pads Set (OEM)" to "Qty 1", "Fully Synth Engine Oil 4L" to "Qty 1").forEachIndexed { i, (part, qty) ->
                if (i > 0) HairLine()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(part, style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp), color = c.text, modifier = Modifier.weight(1f))
                    Text(qty, style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold), color = c.subText)
                }
            }
        }
    }
}

@Composable
private fun TaskRow(t: WoTask) {
    val c = Cv.colors
    var done by rememberSaveable(t.title) { mutableStateOf(t.done) }
    Row(
        Modifier.clickable(role = Role.Checkbox) { done = !done }.padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            if (done) Icons.Outlined.CheckBox else Icons.Outlined.CheckBoxOutlineBlank, null,
            tint = if (done) c.green else c.subText, modifier = Modifier.size(20.dp),
        )
        Text(
            t.title,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp, textDecoration = if (done) TextDecoration.LineThrough else null),
            color = if (done) c.subText else c.text, modifier = Modifier.weight(1f),
        )
        if (!done && t.status != null) NanoChip(t.status, t.tone)
    }
}

@Composable
private fun TimeTile(label: String, value: String, valueColor: Color, modifier: Modifier) {
    CvCard(modifier, padding = 14.dp, spacing = 4.dp) {
        Text(label, style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = Cv.colors.subText, maxLines = 1)
        Text(value, style = MaterialTheme.typography.titleMedium, color = valueColor, maxLines = 1)
    }
}
