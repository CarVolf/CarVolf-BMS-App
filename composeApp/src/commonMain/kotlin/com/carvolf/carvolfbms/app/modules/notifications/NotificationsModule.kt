package com.carvolf.carvolfbms.app.modules.notifications

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.carvolf.carvolfbms.app.ghostm.GmIcons
import com.carvolf.carvolfbms.app.ghostm.GmTheme
import com.carvolf.carvolfbms.app.ghostm.components.ButtonSize
import com.carvolf.carvolfbms.app.ghostm.components.ButtonVariant
import com.carvolf.carvolfbms.app.ghostm.components.GmButton
import com.carvolf.carvolfbms.app.ghostm.components.GmCard
import com.carvolf.carvolfbms.app.ghostm.components.GmDivider
import com.carvolf.carvolfbms.app.ghostm.components.GmEmptyState
import com.carvolf.carvolfbms.app.ghostm.components.GmFilterChip
import com.carvolf.carvolfbms.app.ghostm.components.GmIconTile
import com.carvolf.carvolfbms.app.ghostm.components.GmListRow
import com.carvolf.carvolfbms.app.ghostm.components.GmPage
import com.carvolf.carvolfbms.app.ghostm.components.GmPageColumn
import com.carvolf.carvolfbms.app.ghostm.components.GmTopBar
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

// Design: CRM Reference / "22 — Notification Center (Mobile)". Sample data mirrors the design copy.
val NotificationsModule = Module(
    "22", "Notification Center", GmIcons.Bell,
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
    Notif("Bay 3: Diagnostics Done", "Honda City MH-02-AB-1234 is ready for customer approval.", "10m ago", GmIcons.Wrench, null, true, NotifKind.Workshop),
    Notif("Payment Received", "Rahul Sharma approved and paid ₹12,450 for Invoice #8921.", "45m ago", GmIcons.Check, Tone.Success, true, NotifKind.Payment),
    Notif("API Outage Warning", "WhatsApp gateway latency spiked over 2.4s momentarily.", "2h ago", GmIcons.Clock, Tone.Warning, false, NotifKind.System),
    Notif("New Appointment Booked", "Maruti Swift scheduled for general servicing tomorrow 10 am.", "4h ago", GmIcons.CalendarDays, null, false, NotifKind.Appointment),
    Notif("Database Backup Success", "Automated nightly DB snapshot successfully saved to S3.", "12h ago", GmIcons.Check, null, false, NotifKind.System),
)

private val NOTIF_TABS = listOf("All", "Unread", "Workshop", "System")

@Composable
private fun NotificationCenterScreen() {
    val nav = LocalModuleNav.current
    val colors = GmTheme.colors
    var allRead by rememberSaveable { mutableStateOf(false) }
    var tab by rememberSaveable { mutableStateOf(0) }
    fun isUnread(n: Notif) = n.unread && !allRead
    fun matches(n: Notif, t: Int) = when (t) {
        1 -> isUnread(n)
        2 -> n.kind == NotifKind.Workshop || n.kind == NotifKind.Appointment
        3 -> n.kind == NotifKind.System
        else -> true
    }
    GmPage(topBar = { GmTopBar("Notifications", onBack = nav::back) }) {
        // Header and filters stay put; below them the scrolling list or, full height, the empty state.
        Column(Modifier.fillMaxSize()) {
            Column(Modifier.padding(start = GmSpacing.page, end = GmSpacing.page, top = GmSpacing.page), verticalArrangement = Arrangement.spacedBy(GmSpacing.md)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                    Text(
                        "Track real-time workshop activities and critical system alerts.",
                        style = GmType.bodySmall, color = colors.textMuted, modifier = Modifier.weight(1f),
                    )
                    GmButton("Mark All as Read", onClick = { allRead = true }, variant = ButtonVariant.Ghost, size = ButtonSize.Small,
                        leadingIcon = GmIcons.Check, enabled = !allRead)
                }
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                    NOTIF_TABS.forEachIndexed { i, label ->
                        GmFilterChip(label, selected = tab == i, onClick = { tab = i }, count = notifications.count { matches(it, i) })
                    }
                }
            }
            val shown = notifications.filter { matches(it, tab) }
            if (shown.isEmpty()) {
                GmEmptyState("You're all caught up.", title = "No Notifications", icon = GmIcons.Bell)
            } else GmPageColumn {
                GmCard(contentPadding = false) {
                    shown.forEachIndexed { i, n ->
                        if (i > 0) GmDivider()
                        GmListRow(
                            n.title,
                            meta = n.body,
                            leading = { GmIconTile(n.icon, tone = n.tone) },
                            titleTrailing = {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                                    if (isUnread(n)) StatusBadge(ReadState, "unread")
                                    Text(n.time, style = GmType.bodySmall, color = colors.textMuted)
                                }
                            },
                            showChevron = true,
                            onClick = { nav.open(if (n.kind == NotifKind.System) "22.3" else "22.2") },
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
    "WhatsApp" -> GmIcons.MessageCircle
    "SMS" -> GmIcons.MessageSquareText
    "Email" -> GmIcons.Mail
    "Call" -> GmIcons.Phone
    else -> GmIcons.Bell
}

private val CHANNEL_TABS = listOf("All", "WhatsApp", "SMS", "Email")

@Composable
private fun CommunicationLogsScreen() {
    val nav = LocalModuleNav.current
    val colors = GmTheme.colors
    var tab by rememberSaveable { mutableStateOf(0) }
    GmPage(topBar = { GmTopBar("Communication Logs", onBack = nav::back) }) {
        GmPageColumn {
            Text("Audit log of all outbound notifications and client messages.", style = GmType.bodySmall, color = colors.textMuted)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                CHANNEL_TABS.forEachIndexed { i, label ->
                    GmFilterChip(label, selected = tab == i, onClick = { tab = i },
                        count = if (i == 0) commLogs.size else commLogs.count { it.channel == label })
                }
            }
            val shown = if (tab == 0) commLogs else commLogs.filter { it.channel == CHANNEL_TABS[tab] }
            GmCard(contentPadding = false) {
                shown.forEachIndexed { i, log ->
                    if (i > 0) GmDivider()
                    GmListRow(
                        log.recipient,
                        description = log.message,
                        meta = "${log.channel} · ${if (log.inbound) "Inbound" else "Outbound"} · ${log.contact} · ${log.time}",
                        leading = { GmIconTile(channelIcon(log.channel)) },
                        titleTrailing = { StatusBadge(MessageStatus, log.status) },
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
    val colors = GmTheme.colors
    var severity by rememberSaveable { mutableStateOf<String?>(null) }
    val severities = listOf("critical", "warning", "info")
    GmPage(topBar = { GmTopBar("System Alerts", onBack = nav::back) }) {
        GmPageColumn {
            Text("Monitor active gateway anomalies and database storage health.", style = GmType.bodySmall, color = colors.textMuted)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                GmFilterChip("All", selected = severity == null, onClick = { severity = null }, count = systemAlerts.size)
                severities.forEach { key ->
                    GmFilterChip(Statuses.severityTag.label(key), selected = severity == key, onClick = { severity = key },
                        count = systemAlerts.count { it.severity == key })
                }
            }
            systemAlerts.filter { severity == null || it.severity == severity }.forEach { a ->
                // One card per alert: each carries its own action, which a list row has no room for.
                GmCard(
                    title = a.title,
                    description = a.system,
                    headerAction = { StatusBadge(Statuses.severityTag, a.severity, Modifier.padding(end = GmSpacing.md)) },
                    footer = {
                        Text(a.time, style = GmType.bodySmall, color = colors.textMuted, modifier = Modifier.weight(1f))
                        GmButton(a.action, onClick = {}, variant = ButtonVariant.Outline, size = ButtonSize.Small)
                    },
                ) {
                    Text(a.body, style = GmType.body, color = colors.textPrimary)
                }
            }
        }
    }
}
