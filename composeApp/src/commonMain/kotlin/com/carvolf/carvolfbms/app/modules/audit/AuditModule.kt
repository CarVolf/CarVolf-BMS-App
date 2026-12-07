package com.carvolf.carvolfbms.app.modules.audit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import com.carvolf.carvolfbms.app.ghostm.GmIcons
import com.carvolf.carvolfbms.app.ghostm.GmTheme
import com.carvolf.carvolfbms.app.ghostm.components.AvatarSize
import com.carvolf.carvolfbms.app.ghostm.components.ButtonSize
import com.carvolf.carvolfbms.app.ghostm.components.ButtonVariant
import com.carvolf.carvolfbms.app.ghostm.components.GmAvatar
import com.carvolf.carvolfbms.app.ghostm.components.GmButton
import com.carvolf.carvolfbms.app.ghostm.components.GmCard
import com.carvolf.carvolfbms.app.ghostm.components.GmConfirmDialog
import com.carvolf.carvolfbms.app.ghostm.components.GmDivider
import com.carvolf.carvolfbms.app.ghostm.components.GmIconText
import com.carvolf.carvolfbms.app.ghostm.components.GmInset
import com.carvolf.carvolfbms.app.ghostm.components.GmKeyValue
import com.carvolf.carvolfbms.app.ghostm.components.GmListRow
import com.carvolf.carvolfbms.app.ghostm.components.GmPage
import com.carvolf.carvolfbms.app.ghostm.components.GmPageColumn
import com.carvolf.carvolfbms.app.ghostm.components.GmStatusBadge
import com.carvolf.carvolfbms.app.ghostm.components.GmTopBar
import com.carvolf.carvolfbms.app.ghostm.tokens.GmIconSize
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

// Design: CRM Reference / "23 — Audit Logs (Mobile)". Sample data until the audit API exists.
val AuditModule = Module(
    "23", "Audit Logs", GmIcons.History,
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
    Text(text, style = GmType.body, color = GmTheme.colors.textMuted)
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
    GmPage(topBar = { GmTopBar("Audit Logs", onBack = nav::back) }) {
        GmPageColumn {
            Intro("Track all actions, data creation, modifications, and deletions.")
            GmCard(
                title = "All Actions Today",
                contentPadding = false,
                headerAction = { GmButton("Logins", onClick = { nav.open("23.2") }, variant = ButtonVariant.Ghost, size = ButtonSize.Small) },
            ) {
                auditEntries.forEachIndexed { i, e ->
                    if (i > 0) GmDivider()
                    GmListRow(
                        e.user,
                        description = e.description,
                        meta = "${e.time} · IP: ${e.ip} · Target: ${e.target}",
                        leading = { GmAvatar(e.user, size = AvatarSize.Medium) },
                        titleTrailing = { GmStatusBadge(e.action, Statuses.markerTone) },
                        showChevron = true,
                        onClick = { nav.open("23.3") },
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
    GmPage(topBar = { GmTopBar("Login History", onBack = nav::back) }) {
        GmPageColumn {
            Intro("Monitor user login sessions, suspicious activity, and failed password attempts.")
            loginSessions.forEach { s ->
                GmCard(title = s.user, description = s.role, headerAction = { StatusBadge(LoginResult, s.result, Modifier.padding(end = GmSpacing.md)) }) {
                    GmKeyValue("Login Time", s.time)
                    GmKeyValue("Session Duration", s.duration)
                    GmKeyValue("Device / Browser", s.device)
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
    val colors = GmTheme.colors
    GmPage(topBar = { GmTopBar("Change History", onBack = nav::back) }) {
        GmPageColumn {
            Intro("Compare original values against database modifications and perform reverts.")
            changes.forEach { ch ->
                var confirmRevert by rememberSaveable(ch.entity, ch.field) { mutableStateOf(false) }
                GmCard(
                    title = ch.entity,
                    description = "By ${ch.by} · ${ch.ago}",
                    headerAction = { GmStatusBadge(ch.field, Statuses.markerTone, Modifier.padding(end = GmSpacing.md)) },
                    footer = {
                        GmIconText(GmIcons.ShieldCheck, "State backup secure", Modifier.weight(1f))
                        GmButton("Revert", onClick = { confirmRevert = true }, variant = ButtonVariant.Outline, size = ButtonSize.Small, leadingIcon = GmIcons.History)
                    },
                ) {
                    GmInset {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.lg)) {
                            DiffValue("Original", ch.original, colors.errorText, Modifier.weight(1f), alignEnd = false)
                            Icon(GmIcons.ArrowRight, contentDescription = "changed to", tint = colors.textMuted, modifier = Modifier.size(GmIconSize.sm))
                            DiffValue("Modified", ch.modified, colors.successText, Modifier.weight(1f), alignEnd = true)
                        }
                    }
                }
                if (confirmRevert) {
                    GmConfirmDialog(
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
    Column(modifier, horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start, verticalArrangement = Arrangement.spacedBy(GmSpacing.xxs)) {
        Text(label.uppercase(), style = GmType.overline, color = GmTheme.colors.textMuted)
        Text(value, style = GmType.label, color = color, textAlign = if (alignEnd) TextAlign.End else TextAlign.Start)
    }
}
