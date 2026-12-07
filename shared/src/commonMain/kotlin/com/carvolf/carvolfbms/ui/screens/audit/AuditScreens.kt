package com.carvolf.carvolfbms.ui.screens.audit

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
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.carvolf.carvolfbms.ui.design.Avatar
import com.carvolf.carvolfbms.ui.design.Body
import com.carvolf.carvolfbms.ui.design.Caption
import com.carvolf.carvolfbms.ui.design.CvCard
import com.carvolf.carvolfbms.ui.design.CvScreen
import com.carvolf.carvolfbms.ui.design.HairLine
import com.carvolf.carvolfbms.ui.design.KeyValueRow
import com.carvolf.carvolfbms.ui.design.NanoChip
import com.carvolf.carvolfbms.ui.design.Tone
import com.carvolf.carvolfbms.ui.nav.LocalNav
import com.carvolf.carvolfbms.ui.nav.Module
import com.carvolf.carvolfbms.ui.nav.ScreenDef

// Design: CRM Reference / "23 — Audit Logs (Mobile)". Mock data mirrors the design copy.
val AuditModule = Module(
    "23", "Audit Logs", Icons.Outlined.History,
    listOf(
        ScreenDef("23.1", "User Activity Log") { UserActivityLogScreen() },
        ScreenDef("23.2", "Login History") { LoginHistoryScreen() },
        ScreenDef("23.3", "Change History") { ChangeHistoryScreen() },
    ),
)

/* ---------- Shared bits ---------- */

/** "Button-CVG" Admin variant: 40dp, 6dp radius; filled when [color] is given, else grey outline. */
@Composable
private fun AdminButton(text: String, color: Color? = null, onClick: () -> Unit = {}) {
    val c = Cv.colors
    val shape = RoundedCornerShape(6.dp)
    Box(
        Modifier.height(36.dp).clip(shape)
            .then(if (color != null) Modifier.background(color) else Modifier.background(c.background).border(1.dp, c.stroke, shape))
            .clickable(role = Role.Button, onClick = onClick).padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) { Text(text, style = MaterialTheme.typography.labelLarge, color = if (color != null) Color.White else c.text) }
}

/* ---------- 23.1 User Activity Log ---------- */

private data class AuditEntry(val user: String, val meta: String, val action: String, val actionTone: Tone, val description: String, val target: String)

private val auditEntries = listOf(
    AuditEntry("Rahul Sharma", "9:42 AM • IP: 103.24.12.89", "Update", Tone.Gray, "Updated work order WO-2024-0142", "Honda City"),
    AuditEntry("Amit Sharma", "9:30 AM • IP: 103.24.12.88", "Create", Tone.Gray, "Created draft general estimate", "राहुल शर्मा"),
    AuditEntry("Priya Nair", "9:15 AM • IP: 192.168.1.104", "Delete", Tone.Gray, "Deleted duplicate customer file", "Rahul Sharma"),
    AuditEntry("Sufiyan Jin", "8:55 AM • IP: 192.168.1.6", "Approve", Tone.Gray, "Authorized system settings patch", "Security Module"),
)

@Composable
fun UserActivityLogScreen() {
    val nav = LocalNav.current
    val c = Cv.colors
    CvScreen("Audit Logs") {
        Caption("Track all actions, data creation, modifications, and deletions.")
        HairLine()
        Row(verticalAlignment = Alignment.CenterVertically) {
            Body("All Actions Today", Modifier.weight(1f), weight = FontWeight.Bold)
            AdminButton("Logins") { nav.open("23.2") }
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            auditEntries.forEach { e ->
                CvCard(radius = 16.dp, spacing = 10.dp, onClick = { nav.open("23.3") }) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Avatar(e.user.take(1), 32.dp, Tone.Gray)
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Body(e.user, weight = FontWeight.SemiBold)
                            Caption(e.meta)
                        }
                        NanoChip(e.action, e.actionTone)
                    }
                    HairLine()
                    Body(e.description, weight = FontWeight.Medium)
                    Row(
                        Modifier.clip(RoundedCornerShape(6.dp)).background(c.background).padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text("Target:", style = MaterialTheme.typography.labelSmall, color = c.subText)
                        Text(e.target, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = c.text)
                    }
                }
            }
        }
    }
}

/* ---------- 23.2 Login History ---------- */

private data class LoginSession(val user: String, val role: String, val status: String, val tone: Tone, val time: String, val duration: String, val device: String)

private val loginSessions = listOf(
    LoginSession("Rahul Sharma", "Manager • Mumbai Hub", "Active", Tone.Teal, "09:42 AM", "Active Now", "Chrome / Windows"),
    LoginSession("Anjali Desai", "Receptionist • Mumbai Hub", "Success", Tone.Teal, "09:12 AM", "1h 12m", "Safari / iOS"),
    LoginSession("Nitin Gandhi", "Super Admin • Delhi Ext", "Failed", Tone.Red, "Yesterday, 06:30 PM", "-", "Unknown / Linux"),
    LoginSession("Amit Sharma", "Manager • Mumbai Hub", "Success", Tone.Teal, "Yesterday, 09:30 AM", "8h 15m", "Chrome / Windows"),
)

@Composable
fun LoginHistoryScreen() {
    val c = Cv.colors
    CvScreen("Login History") {
        Caption("Monitor user login sessions, suspicious activity, and failed password attempts.")
        HairLine()
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            loginSessions.forEach { s ->
                CvCard(radius = 16.dp, spacing = 10.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Body(s.user, weight = FontWeight.SemiBold)
                            Caption(s.role)
                        }
                        NanoChip(s.status, s.tone)
                    }
                    HairLine()
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        KeyValueRow("Login Time:", s.time)
                        KeyValueRow("Session Duration:", s.duration, valueColor = if (s.duration == "Active Now") c.green else c.text)
                        KeyValueRow("Device / Browser:", s.device, valueColor = if (s.tone == Tone.Red) c.red else c.text)
                    }
                }
            }
        }
    }
}

/* ---------- 23.3 Change History ---------- */

private data class ChangeEntry(val entity: String, val byline: String, val field: String, val original: String, val modified: String)

private val changes = listOf(
    ChangeEntry("Work Order #1402", "By Vikram Singh • 10m ago", "Status", "In Progress", "Ready for Pickup"),
    ChangeEntry("Rahul Sharma (Client)", "By Anjali Gupta • 45m ago", "Phone", "+91 99999 11111", "+91 98765 43210"),
    ChangeEntry("Invoice #3094", "By Sufiyan Jin • 2h ago", "Amount", "₹14,200", "₹12,450"),
    ChangeEntry("Vehicle MH-02-AB-1234", "By Rohan Patil • 4h ago", "Mechanic", "None", "Akram Khan"),
)

@Composable
fun ChangeHistoryScreen() {
    val c = Cv.colors
    CvScreen("Change History") {
        Caption("Compare original values against database modifications and perform reverts.")
        HairLine()
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            changes.forEach { ch ->
                CvCard(radius = 16.dp, spacing = 12.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Body(ch.entity, weight = FontWeight.SemiBold)
                            Caption(ch.byline)
                        }
                        NanoChip(ch.field, Tone.Indigo)
                    }
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(c.background).padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        DiffValue("ORIGINAL", ch.original, c.red, Modifier.weight(1f), alignEnd = false)
                        Icon(Icons.AutoMirrored.Outlined.ArrowForward, "changed to", tint = c.subText, modifier = Modifier.size(16.dp))
                        DiffValue("MODIFIED", ch.modified, c.green, Modifier.weight(1f), alignEnd = true)
                    }
                    HairLine()
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Outlined.VerifiedUser, null, tint = c.subText, modifier = Modifier.size(14.dp))
                        Caption("State backup secure", Modifier.weight(1f))
                        AdminButton("Revert", c.red)
                    }
                }
            }
        }
    }
}

@Composable
private fun DiffValue(label: String, value: String, color: Color, modifier: Modifier, alignEnd: Boolean) {
    val c = Cv.colors
    Column(modifier, horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp), color = c.subText)
        Text(
            value, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = color,
            textAlign = if (alignEnd) TextAlign.End else TextAlign.Start,
        )
    }
}
