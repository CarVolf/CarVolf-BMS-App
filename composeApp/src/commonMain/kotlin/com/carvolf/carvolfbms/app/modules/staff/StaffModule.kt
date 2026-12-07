package com.carvolf.carvolfbms.app.modules.staff

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Icon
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
import com.carvolf.carvolfbms.app.ghostm.components.AvatarSize
import com.carvolf.carvolfbms.app.ghostm.components.ButtonSize
import com.carvolf.carvolfbms.app.ghostm.components.GmActionBar
import com.carvolf.carvolfbms.app.ghostm.components.GmAvatar
import com.carvolf.carvolfbms.app.ghostm.components.GmButton
import com.carvolf.carvolfbms.app.ghostm.components.GmCard
import com.carvolf.carvolfbms.app.ghostm.components.GmDivider
import com.carvolf.carvolfbms.app.ghostm.components.GmEmptyState
import com.carvolf.carvolfbms.app.ghostm.components.GmFilterChip
import com.carvolf.carvolfbms.app.ghostm.components.GmIconButton
import com.carvolf.carvolfbms.app.ghostm.components.GmInset
import com.carvolf.carvolfbms.app.ghostm.components.GmKeyValue
import com.carvolf.carvolfbms.app.ghostm.components.GmListRow
import com.carvolf.carvolfbms.app.ghostm.components.GmOption
import com.carvolf.carvolfbms.app.ghostm.components.GmPage
import com.carvolf.carvolfbms.app.ghostm.components.GmPageColumn
import com.carvolf.carvolfbms.app.ghostm.components.GmSearchField
import com.carvolf.carvolfbms.app.ghostm.components.GmSection
import com.carvolf.carvolfbms.app.ghostm.components.GmSelectField
import com.carvolf.carvolfbms.app.ghostm.components.GmStatusBadge
import com.carvolf.carvolfbms.app.ghostm.components.GmSwitch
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

// Design: CRM Reference / "19 — Staff & HR (Mobile)". Sample data until the staff API exists.
val StaffModule = Module(
    "19", "Staff & HR", GmIcons.IdCard,
    listOf(
        ScreenDef("19.1", "Staff Directory") { StaffDirectoryScreen() },
        ScreenDef("19.2", "Staff Performance") { StaffPerformanceScreen() },
        ScreenDef("19.3", "Roles & Permissions") { RolesPermissionsScreen() },
    ),
)

// Not in the web's status.ts yet: add it there, then move it to Statuses.
private val PermissionStatus = localStatusGroup(
    "granted" to ("Granted" tone Tone.Success),
    "restricted" to ("Restricted" tone Tone.Error),
)

/* ---------- 19.1 Staff Directory ---------- */

// Duty uses the web's attendance group: "present" (shown as Present) and "leave" (On Leave).
private val DUTY_KEYS = listOf("present", "leave")

private data class StaffMember(val name: String, val role: String, val phone: String, val id: String, val duty: String)

private val staff = listOf(
    StaffMember("Sufiyan Jin", "Lead Engineer · Diagnostic Dept", "+91 97856 69666", "CVG-006", "present"),
    StaffMember("Vikram Singh", "Senior Mechanic · Engine Dept", "+91 98765 43212", "CVG-009", "present"),
    StaffMember("Anjali Mehta", "Parts Manager · Back Office", "+91 98765 43214", "CVG-012", "leave"),
)

@Composable
private fun StaffDirectoryScreen() {
    val nav = LocalModuleNav.current
    val search = rememberTextFieldState()
    var filter by rememberSaveable { mutableStateOf<String?>(null) }
    GmPage(
        topBar = {
            GmTopBar("Staff Directory", onBack = nav::back, subtitle = "Manage workshop personnel and assignments", actions = {
                GmIconButton(GmIcons.SlidersHorizontal, "Filters", onClick = {})
                GmIconButton(GmIcons.Bell, "Notifications", onClick = {})
            })
        },
        // No "add staff" screen exists in the design yet; the button has no destination.
        bottomBar = { GmActionBar { GmButton("Add Staff", onClick = {}, size = ButtonSize.Large, leadingIcon = GmIcons.Plus, modifier = Modifier.weight(1f)) } },
    ) {
        // Search and filters stay put; below them either the scrolling list or, full height, the empty state.
        Column(Modifier.fillMaxSize()) {
            Column(Modifier.padding(start = GmSpacing.page, end = GmSpacing.page, top = GmSpacing.page), verticalArrangement = Arrangement.spacedBy(GmSpacing.md)) {
                GmSearchField(search, "Search technicians")
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                    GmFilterChip("All Staff", selected = filter == null, onClick = { filter = null }, count = staff.size)
                    DUTY_KEYS.forEach { key ->
                        GmFilterChip(Statuses.attendanceDay.label(key), selected = filter == key, onClick = { filter = key }, count = staff.count { it.duty == key })
                    }
                }
            }
            val query = search.text.toString().trim()
            val shown = staff.filter { (filter == null || it.duty == filter) && (query.isEmpty() || it.name.contains(query, ignoreCase = true)) }
            if (shown.isEmpty()) {
                GmEmptyState("No staff match this search or filter.", title = "No Staff")
            } else GmPageColumn {
                GmCard(title = "Workshop Personnel", description = "4 members", contentPadding = false) {
                    shown.forEachIndexed { i, s ->
                        if (i > 0) GmDivider()
                        GmListRow(
                            s.name,
                            description = s.role,
                            meta = "${s.phone} · ID ${s.id}",
                            leading = { GmAvatar(s.name, size = AvatarSize.Large) },
                            titleTrailing = { StatusBadge(Statuses.attendanceDay, s.duty) },
                            showChevron = true,
                            onClick = { nav.open("19.2") },
                        )
                    }
                }
            }
        }
    }
}

/* ---------- 19.2 Staff Performance ---------- */

private data class Perf(val name: String, val efficiency: String, val jobs: String, val rating: String, val revenue: String)

private val performance = listOf(
    Perf("Sufiyan Jin", "Efficiency: 95%", "42 Jobs", "4.9", "₹3.40L"),
    Perf("Vikram Singh", "Efficiency: 90%", "38 Jobs", "4.8", "₹2.90L"),
)

private val PERIODS = listOf("July 2026", "June 2026", "May 2026").map { GmOption(it, it) }

@Composable
private fun StaffPerformanceScreen() {
    val nav = LocalModuleNav.current
    val colors = GmTheme.colors
    var period by rememberSaveable { mutableStateOf("July 2026") }
    GmPage(topBar = {
        GmTopBar("Staff Performance", onBack = nav::back, subtitle = "Evaluate productivity and turnaround ratings", actions = {
            GmIconButton(GmIcons.Bell, "Notifications", onClick = {})
        })
    }) {
        GmPageColumn {
            GmSelectField(PERIODS, period, { period = it }, label = "Time Period")
            GmCard(title = "Podium Finishers", contentPadding = false) {
                GmListRow(
                    "Sufiyan Jin", description = "94% Score",
                    leading = { GmAvatar("Sufiyan Jin", size = AvatarSize.Large) },
                    trailing = { GmStatusBadge("Gold #1", Statuses.markerTone) },
                )
                GmDivider()
                GmListRow(
                    "Sarah Khan", description = "91% Score",
                    leading = { GmAvatar("Sarah Khan", size = AvatarSize.Large) },
                    trailing = { GmStatusBadge("Silver #2", Statuses.markerTone) },
                )
            }
            GmSection("Technician Performance") {
                performance.forEach { p ->
                    GmCard(title = p.name, description = p.efficiency) {
                        GmKeyValue("Jobs Completed", p.jobs, numeric = true)
                        GmKeyValue("Avg Rating", p.rating, numeric = true, trailing = {
                            Icon(GmIcons.Star, contentDescription = null, tint = colors.warning, modifier = Modifier.size(GmIconSize.sm))
                        })
                        GmKeyValue("Revenue", p.revenue, numeric = true)
                    }
                }
            }
        }
    }
}

/* ---------- 19.3 Roles & Permissions ---------- */

private data class SysRole(
    val name: String, val description: String, val members: String, val scope: String,
    val matrix: List<Pair<String, Boolean>> = emptyList(),
)

private val roles = listOf(
    SysRole("Super Admin", "Full system read/write access", "2 members assigned", "All Permissions"),
    SysRole(
        "Lead Engineer", "Manage jobs, diagnostic approvals", "7 members assigned", "14/18 Permissions",
        listOf("Job Assignment" to true, "Diagnostic Override" to true, "Financial Billing" to false),
    ),
)

@Composable
private fun RolesPermissionsScreen() {
    val nav = LocalModuleNav.current
    GmPage(
        topBar = {
            GmTopBar("Roles & Permissions", onBack = nav::back, subtitle = "Access control limits for employee profiles", actions = {
                GmIconButton(GmIcons.Bell, "Notifications", onClick = {})
            })
        },
        bottomBar = { GmActionBar { GmButton("Create New Role", onClick = {}, size = ButtonSize.Large, leadingIcon = GmIcons.Plus, modifier = Modifier.weight(1f)) } },
    ) {
        GmPageColumn {
            GmSection("System Roles", description = "3 roles") {
                roles.forEach { RoleCard(it) }
            }
        }
    }
}

@Composable
private fun RoleCard(r: SysRole) {
    val colors = GmTheme.colors
    var enabled by rememberSaveable(r.name) { mutableStateOf(true) }
    GmCard(title = r.name, description = r.description) {
        GmSwitch(enabled, { enabled = it }, label = "Role Enabled")
        if (r.matrix.isNotEmpty()) {
            GmInset {
                r.matrix.forEach { (perm, granted) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(perm, style = GmType.body, color = colors.textPrimary, modifier = Modifier.weight(1f))
                        StatusBadge(PermissionStatus, if (granted) "granted" else "restricted")
                    }
                }
            }
        }
        GmDivider()
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(r.members, style = GmType.bodySmall, color = colors.textMuted, modifier = Modifier.weight(1f))
            Text(r.scope, style = GmType.label, color = colors.textPrimary)
        }
    }
}
