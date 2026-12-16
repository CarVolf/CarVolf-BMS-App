package com.carvolf.carvolfbms.app.modules.notifications

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import com.carvolf.carvolfbms.app.design.components.OutlinedButton
import androidx.compose.material3.Text
import com.carvolf.carvolfbms.app.design.components.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import com.carvolf.carvolfbms.app.design.components.AppScreen
import com.carvolf.carvolfbms.app.design.components.EmptyState
import com.carvolf.carvolfbms.app.design.components.IconTile
import com.carvolf.carvolfbms.app.design.components.ScreenColumn
import com.carvolf.carvolfbms.app.design.components.ScreenTopBar
import com.carvolf.carvolfbms.app.design.components.SectionCard
import com.carvolf.carvolfbms.app.design.theme.Spacing
import com.carvolf.carvolfbms.app.design.theme.Tone
import com.carvolf.carvolfbms.app.modules.LocalModuleNav
import com.carvolf.carvolfbms.app.modules.Module
import com.carvolf.carvolfbms.app.modules.ScreenDef
import com.carvolf.carvolfbms.app.ui.StatusBadge
import com.carvolf.carvolfbms.app.ui.Statuses
import com.carvolf.carvolfbms.app.ui.localStatusGroup
import com.carvolf.carvolfbms.app.ui.tone

// Design: CRM Reference / "22 — Notification Center (Mobile)". Sample data mirrors the design copy.
val NotificationsModule = Module(
    "22", "Notification Center", Icons.Outlined.Notifications,
    listOf(
        ScreenDef("22.1", "Notification Center") { NotificationCenterScreen() },
        ScreenDef("22.2", "Communication Logs") { CommunicationLogsScreen() },
        ScreenDef("22.3", "System Alerts") { SystemAlertsScreen() },
    ),
)

// Not in the web's status.ts yet: add it there, then move it to Statuses.
private val ReadState = localStatusGroup(
    "unread" to ("Unread" tone Tone.Info),
    "read" to ("Read" tone Tone.Neutral),
)

// Not in the web's status.ts yet: add it there, then move it to Statuses.
private val MessageStatus = localStatusGroup(
    "sent" to ("Sent" tone Tone.Info),
    "delivered" to ("Delivered" tone Tone.Success),
    "read" to ("Read" tone Tone.Success),
    "logged" to ("Logged" tone Tone.Neutral),
    "failed" to ("Failed" tone Tone.Error),
)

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
    Notif("Bay 3: Diagnostics Done", "Honda City MH-02-AB-1234 is ready for customer approval.", "10m ago", Icons.Outlined.Build, null, true, NotifKind.Workshop),
    Notif("Payment Received", "Rahul Sharma approved and paid ₹12,450 for Invoice #8921.", "45m ago", Icons.Outlined.Check, Tone.Success, true, NotifKind.Payment),
    Notif("API Outage Warning", "WhatsApp gateway latency spiked over 2.4s momentarily.", "2h ago", Icons.Outlined.Schedule, Tone.Warning, false, NotifKind.System),
    Notif("New Appointment Booked", "Maruti Swift scheduled for general servicing tomorrow 10 am.", "4h ago", Icons.Outlined.CalendarMonth, null, false, NotifKind.Appointment),
    Notif("Database Backup Success", "Automated nightly DB snapshot successfully saved to S3.", "12h ago", Icons.Outlined.Check, null, false, NotifKind.System),
)

private val NOTIF_TABS = listOf("All", "Unread", "Workshop", "System")

@Composable
private fun NotificationCenterScreen() {
    val nav = LocalModuleNav.current
    var allRead by rememberSaveable { mutableStateOf(false) }
    var tab by rememberSaveable { mutableStateOf(0) }
    fun isUnread(n: Notif) = n.unread && !allRead
    fun matches(n: Notif, t: Int) = when (t) {
        1 -> isUnread(n)
        2 -> n.kind == NotifKind.Workshop || n.kind == NotifKind.Appointment
        3 -> n.kind == NotifKind.System
        else -> true
    }
    AppScreen(topBar = { ScreenTopBar("Notifications", onBack = nav::back) }) {
        // Header and filters stay put; below them the scrolling list or, full height, the empty state.
        Column(Modifier.fillMaxSize()) {
            Column(Modifier.padding(start = Spacing.screen, end = Spacing.screen, top = Spacing.screen), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    Text(
                        "Track real-time workshop activities and critical system alerts.",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = { allRead = true }, enabled = !allRead, contentPadding = ButtonDefaults.TextButtonWithIconContentPadding) {
                        Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
                        Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                        Text("Mark All as Read")
                    }
                }
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    NOTIF_TABS.forEachIndexed { i, label ->
                        FilterChip(selected = tab == i, onClick = { tab = i }, label = { Text("$label (${notifications.count { matches(it, i) }})") })
                    }
                }
            }
            val shown = notifications.filter { matches(it, tab) }
            if (shown.isEmpty()) {
                EmptyState("You're all caught up.", title = "No Notifications", icon = Icons.Outlined.Notifications)
            } else ScreenColumn {
                SectionCard(contentPadding = false) {
                    shown.forEachIndexed { i, n ->
                        if (i > 0) HorizontalDivider()
                        ListItem(
                            headlineContent = {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                                    Text(n.title, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                    if (isUnread(n)) StatusBadge(ReadState, "unread")
                                    Text(n.time, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            },
                            supportingContent = { Text(n.body, style = MaterialTheme.typography.bodySmall, maxLines = 2) },
                            leadingContent = { IconTile(n.icon, tone = n.tone) },
                            trailingContent = { Icon(Icons.Outlined.ChevronRight, contentDescription = null) },
                            modifier = Modifier.clickable { nav.open(if (n.kind == NotifKind.System) "22.3" else "22.2") },
                        )
                    }
                }
            }
        }
    }
}

/* ---------- 22.2 Communication Logs ---------- */

private data class CommLog(
    val recipient: String,
    val contact: String,
    val channel: String,
    val message: String,
    val inbound: Boolean,
    val time: String,
    val status: String,
)

private val commLogs = listOf(
    CommLog("Rahul Sharma", "+91 98765 43210", "WhatsApp", "Your vehicle MH-02-AB-1234 is ready for pickup...", false, "10:30 am", "delivered"),
    CommLog("Anjali Gupta", "anjali.g@gmail.com", "Email", "Estimate details for work order WO-2024-0142...", false, "10:15 am", "failed"),
    CommLog("Rahul Sharma", "rahul.sharma@gmail.com", "Email", "Invoice generated successfully for recent garage visit...", false, "9:45 am", "sent"),
    CommLog("Shubham Patil", "+91 98123 45678", "SMS", "Welcome to CarVolf membership club! Secure OTP...", false, "9:12 am", "delivered"),
    CommLog("Akram Khan (Staff)", "Mechanic floor dispatch", "In-App", "Assigned Work Order WO-2024-0139 to your deck.", true, "Yesterday", "read"),
    CommLog("Sameer Khan", "+91 90019 88888", "Call", "Inbound phone call regarding paint touch-up pricing...", true, "Yesterday", "logged"),
)

private fun channelIcon(channel: String) = when (channel) {
    "WhatsApp" -> Icons.Outlined.ChatBubbleOutline
    "SMS" -> Icons.AutoMirrored.Outlined.Chat
    "Email" -> Icons.Outlined.Email
    "Call" -> Icons.Outlined.Phone
    else -> Icons.Outlined.Notifications
}

private val CHANNEL_TABS = listOf("All", "WhatsApp", "SMS", "Email")

@Composable
private fun CommunicationLogsScreen() {
    val nav = LocalModuleNav.current
    var tab by rememberSaveable { mutableStateOf(0) }
    AppScreen(topBar = { ScreenTopBar("Communication Logs", onBack = nav::back) }) {
        ScreenColumn {
            Text("Audit log of all outbound notifications and client messages.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                CHANNEL_TABS.forEachIndexed { i, label ->
                    val count = if (i == 0) commLogs.size else commLogs.count { it.channel == label }
                    FilterChip(selected = tab == i, onClick = { tab = i }, label = { Text("$label ($count)") })
                }
            }
            val shown = if (tab == 0) commLogs else commLogs.filter { it.channel == CHANNEL_TABS[tab] }
            SectionCard(contentPadding = false) {
                shown.forEachIndexed { i, log ->
                    if (i > 0) HorizontalDivider()
                    ListItem(
                        headlineContent = {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                                Text(log.recipient, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                StatusBadge(MessageStatus, log.status)
                            }
                        },
                        supportingContent = {
                            Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                                Text(log.message, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    "${log.channel} · ${if (log.inbound) "Inbound" else "Outbound"} · ${log.contact} · ${log.time}",
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 2,
                                )
                            }
                        },
                        leadingContent = { IconTile(channelIcon(log.channel)) },
                    )
                }
            }
        }
    }
}

/* ---------- 22.3 System Alerts ---------- */

private data class SystemAlert(val title: String, val system: String, val severity: String, val body: String, val time: String, val action: String)

private val systemAlerts = listOf(
    SystemAlert("Server Backup Failed", "Database Core", "critical", "Automated nightly database snapshot failed. Critical retention error.", "10m ago", "Retry"),
    SystemAlert("SMS Gateway Balance Low", "SMS Gateway", "warning", "Wallet balance dropped below ₹250. ~125 SMS left before block.", "1h ago", "Top Up"),
    SystemAlert("Webhook Response Timeout", "API Gateway", "warning", "WhatsApp API hooks taking >2.4s to acknowledge delivery events.", "3h ago", "Inspect"),
    SystemAlert("Core System Update Available", "Engine Update", "info", "Version v2.4.1 patch is prepared. Features performance tuning.", "Yesterday", "Update"),
)

@Composable
private fun SystemAlertsScreen() {
    val nav = LocalModuleNav.current
    var severity by rememberSaveable { mutableStateOf<String?>(null) }
    val severities = listOf("critical", "warning", "info")
    AppScreen(topBar = { ScreenTopBar("System Alerts", onBack = nav::back) }) {
        ScreenColumn {
            Text("Monitor active gateway anomalies and database storage health.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                FilterChip(selected = severity == null, onClick = { severity = null }, label = { Text("All (${systemAlerts.size})") })
                severities.forEach { key ->
                    val count = systemAlerts.count { it.severity == key }
                    FilterChip(selected = severity == key, onClick = { severity = key }, label = { Text("${Statuses.severityTag.label(key)} ($count)") })
                }
            }
            systemAlerts.filter { severity == null || it.severity == severity }.forEach { a ->
                // One card per alert: each carries its own action, which a list row has no room for.
                SectionCard(
                    title = a.title,
                    description = a.system,
                    headerAction = { StatusBadge(Statuses.severityTag, a.severity, Modifier.padding(end = Spacing.sm)) },
                    footer = {
                        Text(a.time, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                        OutlinedButton(onClick = {}) { Text(a.action) }
                    },
                ) {
                    Text(a.body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}
