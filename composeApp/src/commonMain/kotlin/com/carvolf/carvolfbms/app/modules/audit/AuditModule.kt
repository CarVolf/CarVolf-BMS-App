package com.carvolf.carvolfbms.app.modules.audit

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import com.carvolf.carvolfbms.app.design.components.ButtonWithIconPadding
import com.carvolf.carvolfbms.app.design.components.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import com.carvolf.carvolfbms.app.design.components.TextButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.carvolf.carvolfbms.app.design.components.AppScreen
import com.carvolf.carvolfbms.app.design.components.Avatar
import com.carvolf.carvolfbms.app.design.components.AvatarSize
import com.carvolf.carvolfbms.app.design.components.ConfirmDialog
import com.carvolf.carvolfbms.app.design.components.IconText
import com.carvolf.carvolfbms.app.design.components.KeyValueRow
import com.carvolf.carvolfbms.app.design.components.ScreenColumn
import com.carvolf.carvolfbms.app.design.components.ScreenTopBar
import com.carvolf.carvolfbms.app.design.components.SectionCard
import com.carvolf.carvolfbms.app.design.components.StatusBadge
import com.carvolf.carvolfbms.app.design.theme.IconSize
import com.carvolf.carvolfbms.app.design.theme.Spacing
import com.carvolf.carvolfbms.app.design.theme.Tone
import com.carvolf.carvolfbms.app.design.theme.carVolf
import com.carvolf.carvolfbms.app.modules.LocalModuleNav
import com.carvolf.carvolfbms.app.modules.Module
import com.carvolf.carvolfbms.app.modules.ScreenDef
import com.carvolf.carvolfbms.app.ui.StatusBadge
import com.carvolf.carvolfbms.app.ui.Statuses
import com.carvolf.carvolfbms.app.ui.localStatusGroup
import com.carvolf.carvolfbms.app.ui.tone

// Design: CRM Reference / "23 — Audit Logs (Mobile)". Sample data until the audit API exists.
val AuditModule = Module(
    "23", "Audit Logs", Icons.Outlined.History,
    listOf(
        ScreenDef("23.1", "User Activity Log") { UserActivityLogScreen() },
        ScreenDef("23.2", "Login History") { LoginHistoryScreen() },
        ScreenDef("23.3", "Change History") { ChangeHistoryScreen() },
    ),
)

// Not in the web's status.ts yet: add it there, then move it to Statuses.
private val LoginResult = localStatusGroup(
    "active" to ("Active" tone Tone.Info),
    "success" to ("Success" tone Tone.Success),
    "failed" to ("Failed" tone Tone.Error),
)

/** The page's one-line explanation, above its cards. */
@Composable
private fun Intro(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

/* ---------- 23.1 User Activity Log ---------- */

/** [action] is a verb naming what was done (a fact, so a marker badge, not a status). */
private data class AuditEntry(val user: String, val time: String, val ip: String, val action: String, val description: String, val target: String)

private val auditEntries = listOf(
    AuditEntry("Rahul Sharma", "9:42 am", "103.24.12.89", "Update", "Updated work order WO-2024-0142", "Honda City"),
    AuditEntry("Amit Sharma", "9:30 am", "103.24.12.88", "Create", "Created draft general estimate", "राहुल शर्मा"),
    AuditEntry("Priya Nair", "9:15 am", "192.168.1.104", "Delete", "Deleted duplicate customer file", "Rahul Sharma"),
    AuditEntry("Sufiyan Jin", "8:55 am", "192.168.1.6", "Approve", "Authorized system settings patch", "Security Module"),
)

@Composable
private fun UserActivityLogScreen() {
    val nav = LocalModuleNav.current
    AppScreen(topBar = { ScreenTopBar("Audit Logs", onBack = nav::back) }) {
        ScreenColumn {
            Intro("Track all actions, data creation, modifications, and deletions.")
            SectionCard(
                title = "All Actions Today",
                contentPadding = false,
                headerAction = { TextButton(onClick = { nav.open("23.2") }) { Text("Logins") } },
            ) {
                auditEntries.forEachIndexed { i, e ->
                    if (i > 0) HorizontalDivider()
                    ListItem(
                        headlineContent = {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                                Text(e.user, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                StatusBadge(e.action, Statuses.markerTone)
                            }
                        },
                        supportingContent = {
                            Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                                Text(e.description, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    "${e.time} · IP: ${e.ip} · Target: ${e.target}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                )
                            }
                        },
                        leadingContent = { Avatar(e.user, size = AvatarSize.Medium) },
                        trailingContent = { Icon(Icons.Outlined.ChevronRight, contentDescription = null) },
                        modifier = Modifier.clickable(onClick = { nav.open("23.3") }),
                    )
                }
            }
        }
    }
}

/* ---------- 23.2 Login History ---------- */

private data class LoginSession(val user: String, val role: String, val result: String, val time: String, val duration: String, val device: String)

private val loginSessions = listOf(
    LoginSession("Rahul Sharma", "Manager · Mumbai Hub", "active", "9:42 am", "Active Now", "Chrome / Windows"),
    LoginSession("Anjali Desai", "Receptionist · Mumbai Hub", "success", "9:12 am", "1h 12m", "Safari / iOS"),
    LoginSession("Nitin Gandhi", "Super Admin · Delhi Ext", "failed", "Yesterday, 6:30 pm", "–", "Unknown / Linux"),
    LoginSession("Amit Sharma", "Manager · Mumbai Hub", "success", "Yesterday, 9:30 am", "8h 15m", "Chrome / Windows"),
)

@Composable
private fun LoginHistoryScreen() {
    val nav = LocalModuleNav.current
    AppScreen(topBar = { ScreenTopBar("Login History", onBack = nav::back) }) {
        ScreenColumn {
            Intro("Monitor user login sessions, suspicious activity, and failed password attempts.")
            loginSessions.forEach { s ->
                SectionCard(title = s.user, description = s.role, headerAction = { StatusBadge(LoginResult, s.result, Modifier.padding(end = Spacing.sm)) }) {
                    KeyValueRow("Login Time", s.time)
                    KeyValueRow("Session Duration", s.duration)
                    KeyValueRow("Device / Browser", s.device)
                }
            }
        }
    }
}

/* ---------- 23.3 Change History ---------- */

private data class ChangeEntry(val entity: String, val by: String, val ago: String, val field: String, val original: String, val modified: String)

private val changes = listOf(
    ChangeEntry("Work Order #1402", "Vikram Singh", "10m ago", "Status", "In Progress", "Ready for Pickup"),
    ChangeEntry("Rahul Sharma (Client)", "Anjali Gupta", "45m ago", "Phone", "+91 99999 11111", "+91 98765 43210"),
    ChangeEntry("Invoice #3094", "Sufiyan Jin", "2h ago", "Amount", "₹14,200", "₹12,450"),
    ChangeEntry("Vehicle MH-02-AB-1234", "Rohan Patil", "4h ago", "Mechanic", "None", "Akram Khan"),
)

@Composable
private fun ChangeHistoryScreen() {
    val nav = LocalModuleNav.current
    AppScreen(topBar = { ScreenTopBar("Change History", onBack = nav::back) }) {
        ScreenColumn {
            Intro("Compare original values against database modifications and perform reverts.")
            changes.forEach { ch ->
                var confirmRevert by rememberSaveable(ch.entity, ch.field) { mutableStateOf(false) }
                SectionCard(
                    title = ch.entity,
                    description = "By ${ch.by} · ${ch.ago}",
                    headerAction = { StatusBadge(ch.field, Statuses.markerTone, Modifier.padding(end = Spacing.sm)) },
                    footer = {
                        IconText(Icons.Outlined.VerifiedUser, "State backup secure", Modifier.weight(1f))
                        OutlinedButton(onClick = { confirmRevert = true }, contentPadding = ButtonWithIconPadding) {
                            Icon(Icons.Outlined.History, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
                            Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                            Text("Revert")
                        }
                    },
                ) {
                    // A tonal inset panel around the before/after values.
                    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = MaterialTheme.shapes.small) {
                        Column(Modifier.fillMaxWidth().padding(Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                                DiffValue("Original", ch.original, MaterialTheme.colorScheme.error, Modifier.weight(1f), alignEnd = false)
                                Icon(
                                    Icons.AutoMirrored.Outlined.ArrowForward,
                                    contentDescription = "changed to",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(IconSize.sm),
                                )
                                DiffValue("Modified", ch.modified, MaterialTheme.carVolf.successText, Modifier.weight(1f), alignEnd = true)
                            }
                        }
                    }
                }
                if (confirmRevert) {
                    ConfirmDialog(
                        title = "Revert ${ch.field}?",
                        description = "${ch.entity} goes back to \"${ch.original}\". The current value is kept in the change history.",
                        confirmLabel = "Revert",
                        destructive = true,
                        onConfirm = { confirmRevert = false },
                        onDismiss = { confirmRevert = false },
                    )
                }
            }
        }
    }
}

/** One side of a change: its label ("Original" / "Modified") carries the meaning, the colour repeats it. */
@Composable
private fun DiffValue(label: String, value: String, color: Color, modifier: Modifier, alignEnd: Boolean) {
    Column(modifier, horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start, verticalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
        Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.labelLarge, color = color, textAlign = if (alignEnd) TextAlign.End else TextAlign.Start)
    }
}
