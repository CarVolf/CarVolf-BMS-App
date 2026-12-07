package com.carvolf.carvolfbms.ui.screens.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Schedule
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
import androidx.compose.ui.unit.dp
import com.carvolf.carvolfbms.ui.Cv
import com.carvolf.carvolfbms.ui.design.Body
import com.carvolf.carvolfbms.ui.design.Caption
import com.carvolf.carvolfbms.ui.design.CvCard
import com.carvolf.carvolfbms.ui.design.CvScreen
import com.carvolf.carvolfbms.ui.design.HairLine
import com.carvolf.carvolfbms.ui.design.NanoChip
import com.carvolf.carvolfbms.ui.design.Tone
import com.carvolf.carvolfbms.ui.design.color
import com.carvolf.carvolfbms.ui.nav.LocalNav
import com.carvolf.carvolfbms.ui.nav.Module
import com.carvolf.carvolfbms.ui.nav.ScreenDef

// Design: CRM Reference / "22 — Notification Center (Mobile)". Mock data mirrors the design copy.
val NotificationsModule = Module(
    "22", "Notification Center", Icons.Outlined.Notifications,
    listOf(
        ScreenDef("22.1", "Notification Center") { NotificationCenterScreen() },
        ScreenDef("22.2", "Communication Logs") { CommunicationLogsScreen() },
        ScreenDef("22.3", "System Alerts") { SystemAlertsScreen() },
    ),
)

/* ---------- Shared bits ---------- */

/**
 * Row of Nano Chips used as tabs in this module's designs: the selected chip takes its tone,
 * the rest are grey ("Default" variant).
 */
@Composable
private fun ChipTabs(options: List<String>, selected: Int, onSelect: (Int) -> Unit, tones: List<Tone>? = null) {
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEachIndexed { i, label ->
            val tone = when {
                tones != null -> tones[i]
                i == selected -> Tone.Indigo
                else -> Tone.Gray
            }
            Box(
                Modifier.clip(RoundedCornerShape(4.dp))
                    .then(if (tones != null && i == selected) Modifier.background(tone.color().copy(alpha = 0.08f)) else Modifier)
                    .clickable(role = Role.Tab) { onSelect(i) },
            ) { NanoChip(label, tone) }
        }
    }
}

/** Small filled action button ("Button-CVG" Admin variant, 40dp, 6dp radius). */
@Composable
private fun SmallActionButton(text: String, color: Color, onClick: () -> Unit = {}) {
    Box(
        Modifier.height(36.dp).clip(RoundedCornerShape(6.dp)).background(color)
            .clickable(role = Role.Button, onClick = onClick).padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) { Text(text, style = MaterialTheme.typography.labelLarge, color = Color.White) }
}

/* ---------- 22.1 Notification Center ---------- */

private enum class NotifKind { Workshop, Payment, System, Appointment }

private data class Notif(
    val title: String,
    val body: String,
    val time: String,
    val icon: ImageVector,
    val tone: Tone?,
    val unread: Boolean,
    val kind: NotifKind,
)

private val notifications = listOf(
    Notif("Bay 3: Diagnostics Done", "Honda City MH-02-AB-1234 is ready for customer approval.", "10m ago", Icons.Outlined.Build, Tone.Blue, true, NotifKind.Workshop),
    Notif("Payment Received", "Rahul Sharma approved and paid ₹12,450 for Invoice #8921.", "45m ago", Icons.Outlined.Check, Tone.Green, true, NotifKind.Payment),
    Notif("API Outage Warning", "WhatsApp gateway latency spiked over 2.4s momentarily.", "2h ago", Icons.Outlined.Schedule, null, false, NotifKind.System),
    Notif("New Appointment Booked", "Maruti Swift scheduled for general servicing tomorrow 10am.", "4h ago", Icons.Outlined.CalendarMonth, null, false, NotifKind.Appointment),
    Notif("Database Backup Success", "Automated nightly DB snapshot successfully saved to S3.", "12h ago", Icons.Outlined.Check, null, false, NotifKind.System),
)

@Composable
fun NotificationCenterScreen() {
    val nav = LocalNav.current
    val c = Cv.colors
    var allRead by rememberSaveable { mutableStateOf(false) }
    var tab by rememberSaveable { mutableStateOf(0) }
    CvScreen("Notifications") {
        Caption("Track real-time workshop activities and critical system alerts.")
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(
                Modifier.weight(1f).clip(RoundedCornerShape(8.dp)).clickable(role = Role.Button) { allRead = true }.padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(Icons.Outlined.Check, null, tint = c.primary, modifier = Modifier.size(16.dp))
                Text("Mark all as read", style = MaterialTheme.typography.labelLarge, color = c.primary)
            }
            if (!allRead) CountBadge("10")
        }
        HairLine()
        ChipTabs(listOf("All", "Unread", "Workshop", "System"), tab, { tab = it })
        val shown = notifications.filter {
            when (tab) {
                1 -> it.unread && !allRead
                2 -> it.kind == NotifKind.Workshop || it.kind == NotifKind.Appointment
                3 -> it.kind == NotifKind.System
                else -> true
            }
        }
        if (shown.isEmpty()) Caption("You're all caught up.")
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            shown.forEach { n ->
                NotificationCard(n, unread = n.unread && !allRead) {
                    nav.open(if (n.kind == NotifKind.System) "22.3" else "22.2")
                }
            }
        }
    }
}

@Composable
private fun CountBadge(text: String) {
    val c = Cv.colors
    Box(Modifier.clip(CircleShape).background(c.red).padding(horizontal = 10.dp, vertical = 2.dp)) {
        Text(text, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
    }
}

@Composable
private fun NotificationCard(n: Notif, unread: Boolean, onClick: () -> Unit) {
    val c = Cv.colors
    CvCard(radius = 16.dp, onClick = onClick) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            val tint = n.tone?.color() ?: c.subText
            Box(
                Modifier.size(34.dp).clip(CircleShape).background(if (n.tone != null) tint.copy(alpha = 0.10f) else c.background),
                contentAlignment = Alignment.Center,
            ) { Icon(n.icon, null, tint = tint, modifier = Modifier.size(16.dp)) }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Body(n.title, Modifier.weight(1f), weight = FontWeight.SemiBold, maxLines = 1)
                    Caption(n.time)
                }
                Caption(n.body)
            }
            Box(Modifier.padding(top = 4.dp).size(8.dp).clip(CircleShape).background(if (unread) c.red else Color.Transparent))
        }
    }
}

/* ---------- 22.2 Communication Logs ---------- */

private data class CommLog(
    val recipient: String,
    val contact: String,
    val channel: String,
    val channelTone: Tone,
    val message: String,
    val inbound: Boolean,
    val time: String,
    val status: String,
    val statusTone: Tone,
)

private val commLogs = listOf(
    CommLog("Rahul Sharma", "+91 98765 43210", "WhatsApp", Tone.Teal, "Your vehicle MH-02-AB-1234 is ready for pickup...", false, "10:30 AM", "Delivered", Tone.Teal),
    CommLog("Anjali Gupta", "anjali.g@gmail.com", "Email", Tone.Indigo, "Estimate details for work order WO-2024-0142...", false, "10:15 AM", "Failed", Tone.Red),
    CommLog("Rahul Sharma", "rahul.sharma@gmail.com", "Email", Tone.Indigo, "Invoice generated successfully for recent garage visit...", false, "09:45 AM", "Sent", Tone.Indigo),
    CommLog("Shubham Patil", "+91 98123 45678", "SMS", Tone.Teal, "Welcome to CarVolf membership club! Secure OTP...", false, "09:12 AM", "Delivered", Tone.Teal),
    CommLog("Akram Khan (Staff)", "Mechanic floor dispatch", "In-App", Tone.Purple, "Assigned Work Order WO-2024-0139 to your deck.", true, "Yesterday", "Read", Tone.Teal),
    CommLog("Sameer Khan", "+91 90019 88888", "Call", Tone.Yellow, "Inbound phone call regarding paint touch-up pricing...", true, "Yesterday", "Logged", Tone.Teal),
)

@Composable
fun CommunicationLogsScreen() {
    val c = Cv.colors
    var tab by rememberSaveable { mutableStateOf(0) }
    CvScreen("Communication Logs") {
        Caption("Audit log of all outbound notifications and client messages.")
        HairLine()
        ChipTabs(listOf("All", "WhatsApp", "SMS", "Email"), tab, { tab = it })
        val shown = when (tab) {
            1 -> commLogs.filter { it.channel == "WhatsApp" }
            2 -> commLogs.filter { it.channel == "SMS" }
            3 -> commLogs.filter { it.channel == "Email" }
            else -> commLogs
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            shown.forEach { log ->
                CvCard(radius = 16.dp, spacing = 10.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Body(log.recipient, weight = FontWeight.SemiBold)
                            Caption(log.contact)
                        }
                        NanoChip(log.channel, log.channelTone)
                    }
                    Body(log.message, color = c.subText, maxLines = 2)
                    HairLine()
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(
                                if (log.inbound) Icons.AutoMirrored.Outlined.ArrowBack else Icons.AutoMirrored.Outlined.ArrowForward,
                                null, tint = c.subText, modifier = Modifier.size(14.dp),
                            )
                            Text(
                                if (log.inbound) "Inbound" else "Outbound",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = c.subText,
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Caption(log.time)
                            NanoChip(log.status, log.statusTone)
                        }
                    }
                }
            }
        }
    }
}

/* ---------- 22.3 System Alerts ---------- */

private enum class Severity(val label: String, val tone: Tone) { Critical("Critical", Tone.Red), Warning("Warning", Tone.Yellow), Info("Info", Tone.Indigo) }

private data class SystemAlert(val title: String, val system: String, val severity: Severity, val body: String, val time: String, val action: String)

private val systemAlerts = listOf(
    SystemAlert("Server backup failed", "Database Core", Severity.Critical, "Automated nightly database snapshot failed. Critical retention error.", "10m ago", "Retry"),
    SystemAlert("SMS gateway balance low", "Sms Gateway", Severity.Warning, "Wallet balance dropped below ₹250. ~125 SMS left before block.", "1h ago", "Top Up"),
    SystemAlert("Webhook response timeout", "API Gateway", Severity.Warning, "WhatsApp API hooks taking >2.4s to acknowledge delivery events.", "3h ago", "Inspect"),
    SystemAlert("Core System Update available", "Engine Update", Severity.Info, "Version v2.4.1 patch is prepared. Features performance tuning.", "Yesterday", "Update"),
)

@Composable
fun SystemAlertsScreen() {
    val c = Cv.colors
    var tab by rememberSaveable { mutableStateOf(-1) }
    CvScreen("System Alerts") {
        Caption("Monitor active gateway anomalies and database storage health.")
        HairLine()
        ChipTabs(Severity.entries.map { it.label }, tab, { tab = if (tab == it) -1 else it }, Severity.entries.map { it.tone })
        val shown = if (tab < 0) systemAlerts else systemAlerts.filter { it.severity.ordinal == tab }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            shown.forEach { a ->
                CvCard(radius = 16.dp, spacing = 10.dp) {
                    Row(verticalAlignment = Alignment.Top) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Body(a.title, weight = FontWeight.SemiBold)
                            Caption(a.system)
                        }
                        NanoChip(a.severity.label, a.severity.tone)
                    }
                    Caption(a.body, color = c.text)
                    HairLine()
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Caption(a.time, Modifier.weight(1f))
                        SmallActionButton(a.action, c.primary)
                    }
                }
            }
        }
    }
}
