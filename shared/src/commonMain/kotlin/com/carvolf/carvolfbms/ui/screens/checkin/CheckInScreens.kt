package com.carvolf.carvolfbms.ui.screens.checkin

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AssignmentTurnedIn
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Tune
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carvolf.carvolfbms.ui.Cv
import com.carvolf.carvolfbms.ui.design.CvCard
import com.carvolf.carvolfbms.ui.design.CvIconButton
import com.carvolf.carvolfbms.ui.design.CvScreen
import com.carvolf.carvolfbms.ui.design.CvSearchBar
import com.carvolf.carvolfbms.ui.design.HairLine
import com.carvolf.carvolfbms.ui.design.NanoChip
import com.carvolf.carvolfbms.ui.design.PrimaryButton
import com.carvolf.carvolfbms.ui.design.Tone
import com.carvolf.carvolfbms.ui.design.color
import com.carvolf.carvolfbms.ui.nav.LocalNav
import com.carvolf.carvolfbms.ui.nav.Module
import com.carvolf.carvolfbms.ui.nav.ScreenDef

// Design: CRM Reference / "07 — Check-In & Pickup (Mobile)". Mock data mirrors the design copy.
val CheckInModule = Module(
    "07", "Check-In & Pickup", Icons.Outlined.AssignmentTurnedIn,
    listOf(
        ScreenDef("07.1", "Driver Dashboard") { DriverDashboardScreen() },
        ScreenDef("07.2", "Pickup Details & OTP") { PickupDetailsScreen() },
        ScreenDef("07.3", "Check-In Dashboard") { CheckInDashboardScreen() },
    ),
)

/* ---------- shared bits ---------- */

/** Small white metric tile from the 07 frames: label, big number, coloured note (no yellow underline). */
@Composable
private fun MiniStat(label: String, value: String, note: String, noteTone: Tone, modifier: Modifier = Modifier) {
    CvCard(modifier, padding = 14.dp, spacing = 6.dp) {
        Text(label, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = Cv.colors.subText, maxLines = 1)
        Text(value, style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp), color = Cv.colors.text, maxLines = 1)
        Text(note, style = MaterialTheme.typography.labelSmall, color = noteTone.color(), maxLines = 1)
    }
}

/** Compact blue pill button ("Directions", "Assign Bay"). */
@Composable
private fun SmallButton(text: String, onClick: () -> Unit = {}) {
    val c = Cv.colors
    Box(
        Modifier.clip(RoundedCornerShape(6.dp)).background(c.primary).clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
    ) { Text(text, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = c.onPrimary) }
}

/** Upper-case caption over a semibold value. */
@Composable
private fun Field(label: String, value: String, valueColor: Color = Cv.colors.text, valueSize: Int = 14, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal), color = Cv.colors.subText)
        Text(value, style = MaterialTheme.typography.bodyMedium.copy(fontSize = valueSize.sp, fontWeight = FontWeight.SemiBold), color = valueColor)
    }
}

/* ---------- 07.1 Driver Dashboard ---------- */

private data class Assignment(
    val type: String, val typeTone: Tone, val customer: String, val state: String, val stateTone: Tone,
    val vehicle: String, val route: String, val time: String,
)

private val assignments = listOf(
    Assignment("Pickup", Tone.Indigo, "Amit Sharma", "In Transit", Tone.Yellow, "Hyundai Creta • MH-12-CD-5678", "Andheri West to Worli workshop", "10:30 AM"),
    Assignment("Drop-off", Tone.Purple, "Priya Nair", "Scheduled", Tone.Gray, "Kia Seltos • MH-02-AB-1234", "Worli workshop to Bandra", "02:00 PM"),
)

@Composable
fun DriverDashboardScreen() {
    val nav = LocalNav.current
    val c = Cv.colors
    CvScreen(
        "Driver Dashboard", subtitle = "Welcome back, Rajesh (Driver)",
        trailing = { CvIconButton(Icons.Outlined.Notifications, "Notifications") },
        contentPadding = PaddingValues(16.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MiniStat("Pickups", "02", "1 In Transit", Tone.Yellow, Modifier.weight(1f))
            MiniStat("Drop-offs", "01", "0 Completed", Tone.Gray, Modifier.weight(1f))
            MiniStat("Total Done", "04", "+1 today", Tone.Green, Modifier.weight(1f))
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Active Assignments", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = c.text)
            assignments.forEach { a ->
                CvCard(radius = 16.dp, onClick = { nav.open("07.2") }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            NanoChip(a.type, a.typeTone)
                            Text(a.customer, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = c.text, maxLines = 1)
                        }
                        NanoChip(a.state, a.stateTone)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(a.vehicle, style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp, fontWeight = FontWeight.Medium), color = c.text)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Outlined.LocationOn, null, tint = c.subText, modifier = Modifier.size(14.dp))
                            Text(a.route, style = MaterialTheme.typography.bodySmall, color = c.subText, modifier = Modifier.weight(1f))
                        }
                    }
                    HairLine()
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Scheduled: ${a.time}", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = c.primary, modifier = Modifier.weight(1f))
                        SmallButton("Directions")
                    }
                }
            }
        }
    }
}

/* ---------- 07.2 Pickup Details & OTP ---------- */

@Composable
fun PickupDetailsScreen() {
    val nav = LocalNav.current
    val c = Cv.colors
    CvScreen(
        "Pickup Verification", subtitle = "PU-2024-0456",
        contentPadding = PaddingValues(0.dp), spacing = 0.dp,
        footer = { PrimaryButton("Confirm Pickup") { nav.back() } },
    ) {
        // Map preview: the design shows a map image with a distance badge.
        Box(Modifier.fillMaxWidth().height(180.dp).background(c.subText.copy(alpha = 0.15f)).padding(16.dp)) {
            Icon(Icons.Outlined.Map, null, tint = c.subText, modifier = Modifier.size(56.dp).align(Alignment.Center))
            Box(Modifier.align(Alignment.BottomStart).clip(RoundedCornerShape(6.dp)).background(c.text.copy(alpha = 0.8f)).padding(horizontal = 8.dp, vertical = 4.dp)) {
                Text("8.2 km (22 mins)", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = c.surface)
            }
        }
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            CvCard {
                Text("Client & Vehicle Details", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = c.text)
                Row {
                    Field("CUSTOMER", "Anjali Gupta", modifier = Modifier.weight(1f))
                    Field("PHONE", "+91 98765 43210", c.primary, modifier = Modifier.weight(1f))
                }
                HairLine()
                Row {
                    Field("VEHICLE", "Maruti Swift (White)", modifier = Modifier.weight(1f))
                    Field("REGISTRATION", "MH-02-AB-1234", modifier = Modifier.weight(1f))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TaskTile(Icons.Outlined.CameraAlt, Tone.Blue, "Capture Photos", "4 of 6 taken", Modifier.weight(1f))
                TaskTile(Icons.Outlined.CheckCircle, Tone.Green, "Checklist", "All items green", Modifier.weight(1f))
            }
            CvCard {
                Text("Enter Customer OTP to Confirm Pickup", style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold), color = c.text)
                OtpField(initial = "4209")
            }
        }
    }
}

@Composable
private fun TaskTile(icon: ImageVector, tone: Tone, title: String, note: String, modifier: Modifier = Modifier) {
    CvCard(modifier, spacing = 8.dp, onClick = {}) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(icon, null, tint = tone.color(), modifier = Modifier.size(24.dp))
            Text(title, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = Cv.colors.text)
            Text(note, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Normal), color = Cv.colors.subText)
        }
    }
}

/** Four OTP boxes driven by one numeric text field; the box awaiting input gets the blue focus ring. */
@Composable
private fun OtpField(initial: String, length: Int = 4) {
    val c = Cv.colors
    var code by rememberSaveable { mutableStateOf(initial) }
    BasicTextField(
        value = code,
        onValueChange = { v -> if (v.length <= length && v.all { it.isDigit() }) code = v },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        singleLine = true,
        decorationBox = {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                val active = code.length.coerceAtMost(length - 1)
                for (i in 0 until length) {
                    val focus = i == active && code.length < length
                    Box(
                        Modifier.size(52.dp).clip(RoundedCornerShape(8.dp)).background(c.background)
                            .border(if (focus) 2.dp else 1.dp, if (focus) c.primary else c.stroke, RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(code.getOrNull(i)?.toString() ?: "", style = MaterialTheme.typography.titleLarge, color = c.text)
                    }
                }
            }
        },
    )
}

/* ---------- 07.3 Check-In Dashboard ---------- */

private data class QueueItem(val pos: Int, val vehicle: String, val priority: String, val tone: Tone, val customer: String, val reg: String, val note: String)

private val queue = listOf(
    QueueItem(1, "Hyundai Creta", "Urgent", Tone.Red, "Amit Kumar", "MH-12-CD-5678", "Arrived at 09:30 AM • First Free Service"),
    QueueItem(2, "Maruti Swift", "Waiting", Tone.Indigo, "Rajesh Singh", "MH-02-AB-1234", "Arrived at 10:05 AM • General Maintenance"),
    QueueItem(3, "Kia Seltos", "Waiting", Tone.Indigo, "Priya Nair", "MH-03-EF-9012", "Arrived at 10:45 AM • Engine Tuning"),
)

@Composable
fun CheckInDashboardScreen() {
    val c = Cv.colors
    CvScreen(
        "Vehicle Check-In", subtitle = "Monitor active bays and check-in queue",
        trailing = { CvIconButton(Icons.Outlined.Tune, "Filters") },
        contentPadding = PaddingValues(16.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MiniStat("Waiting Queue", "08", "Avg wait: 18m", Tone.Yellow, Modifier.weight(1f))
            MiniStat("Bays Occupied", "3/6", "50% utilization", Tone.Green, Modifier.weight(1f))
        }
        CvSearchBar("Search registration, customer...")
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Pending Check-In Queue", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = c.text)
            queue.forEach { q ->
                CvCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(Modifier.size(24.dp).clip(CircleShape).background(c.background), contentAlignment = Alignment.Center) {
                                Text("${q.pos}", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = c.text)
                            }
                            Text(q.vehicle, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = c.text, maxLines = 1)
                        }
                        NanoChip(q.priority, q.tone)
                    }
                    Row {
                        Field("CUSTOMER", q.customer, valueSize = 13, modifier = Modifier.weight(1f))
                        Field("REGISTRATION", q.reg, valueSize = 13, modifier = Modifier.weight(1f))
                    }
                    HairLine()
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(q.note, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal), color = c.subText, modifier = Modifier.weight(1f))
                        SmallButton("Assign Bay")
                    }
                }
            }
        }
    }
}
