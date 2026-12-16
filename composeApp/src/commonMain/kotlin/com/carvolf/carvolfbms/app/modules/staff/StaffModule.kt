package com.carvolf.carvolfbms.app.modules.staff

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.BottomAppBar
import com.carvolf.carvolfbms.app.design.components.ButtonWithIconPadding
import com.carvolf.carvolfbms.app.design.components.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import com.carvolf.carvolfbms.app.design.components.AppScreen
import com.carvolf.carvolfbms.app.design.components.Avatar
import com.carvolf.carvolfbms.app.design.components.AvatarSize
import com.carvolf.carvolfbms.app.design.components.EmptyState
import com.carvolf.carvolfbms.app.design.components.FieldKind
import com.carvolf.carvolfbms.app.design.components.KeyValueRow
import com.carvolf.carvolfbms.app.design.components.Option
import com.carvolf.carvolfbms.app.design.components.PageSection
import com.carvolf.carvolfbms.app.design.components.ScreenColumn
import com.carvolf.carvolfbms.app.design.components.ScreenTopBar
import com.carvolf.carvolfbms.app.design.components.SectionCard
import com.carvolf.carvolfbms.app.design.components.SelectField
import com.carvolf.carvolfbms.app.design.components.StatusBadge as ToneBadge
import com.carvolf.carvolfbms.app.design.components.SwitchRow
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

// Design: CRM Reference / "19 — Staff & HR (Mobile)". Sample data until the staff API exists.
val StaffModule = Module(
    "19", "Staff & HR", Icons.Outlined.Badge,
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
    AppScreen(
        topBar = {
            ScreenTopBar("Staff Directory", onBack = nav::back, subtitle = "Manage workshop personnel and assignments", actions = {
                IconButton(onClick = {}) { Icon(Icons.Outlined.Tune, contentDescription = "Filters") }
                IconButton(onClick = {}) { Icon(Icons.Outlined.Notifications, contentDescription = "Notifications") }
            })
        },
        // No "add staff" screen exists in the design yet; the button has no destination.
        bottomBar = { ActionBar { AddButton("Add Staff", onClick = {}, modifier = Modifier.weight(1f)) } },
    ) {
        // Search and filters stay put; below them either the scrolling list or, full height, the empty state.
        Column(Modifier.fillMaxSize()) {
            Column(Modifier.padding(start = Spacing.screen, end = Spacing.screen, top = Spacing.screen), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                OutlinedTextField(
                    state = search,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search technicians") },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    trailingIcon = if (search.text.isNotEmpty()) ({ IconButton(onClick = { search.clearText() }) { Icon(Icons.Outlined.Close, contentDescription = "Clear search") } }) else null,
                    keyboardOptions = FieldKind.Search.keyboardOptions,
                    lineLimits = TextFieldLineLimits.SingleLine,
                )
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    FilterChip(selected = filter == null, onClick = { filter = null }, label = { Text("All Staff (${staff.size})") })
                    DUTY_KEYS.forEach { key ->
                        FilterChip(
                            selected = filter == key,
                            onClick = { filter = key },
                            label = { Text("${Statuses.attendanceDay.label(key)} (${staff.count { it.duty == key }})") },
                        )
                    }
                }
            }
            val query = search.text.toString().trim()
            val shown = staff.filter { (filter == null || it.duty == filter) && (query.isEmpty() || it.name.contains(query, ignoreCase = true)) }
            if (shown.isEmpty()) {
                EmptyState("No staff match this search or filter.", title = "No Staff")
            } else ScreenColumn {
                SectionCard(title = "Workshop Personnel", description = "4 members", contentPadding = false) {
                    shown.forEachIndexed { i, s ->
                        if (i > 0) HorizontalDivider()
                        ListItem(
                            headlineContent = {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                                    Text(s.name, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                    StatusBadge(Statuses.attendanceDay, s.duty)
                                }
                            },
                            supportingContent = {
                                Column {
                                    Text(s.role, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${s.phone} · ID ${s.id}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                                }
                            },
                            leadingContent = { Avatar(s.name, size = AvatarSize.Large) },
                            trailingContent = { Icon(Icons.Outlined.ChevronRight, contentDescription = null) },
                            modifier = Modifier.clickable { nav.open("19.2") },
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

private val PERIODS = listOf("July 2026", "June 2026", "May 2026").map { Option(it, it) }

@Composable
private fun StaffPerformanceScreen() {
    val nav = LocalModuleNav.current
    var period by rememberSaveable { mutableStateOf("July 2026") }
    AppScreen(topBar = {
        ScreenTopBar("Staff Performance", onBack = nav::back, subtitle = "Evaluate productivity and turnaround ratings", actions = {
            IconButton(onClick = {}) { Icon(Icons.Outlined.Notifications, contentDescription = "Notifications") }
        })
    }) {
        ScreenColumn {
            SelectField(PERIODS, period, { period = it }, label = "Time Period")
            SectionCard(title = "Podium Finishers", contentPadding = false) {
                ListItem(
                    headlineContent = { Text("Sufiyan Jin") },
                    supportingContent = { Text("94% Score") },
                    leadingContent = { Avatar("Sufiyan Jin", size = AvatarSize.Large) },
                    trailingContent = { ToneBadge("Gold #1", Statuses.markerTone) },
                )
                HorizontalDivider()
                ListItem(
                    headlineContent = { Text("Sarah Khan") },
                    supportingContent = { Text("91% Score") },
                    leadingContent = { Avatar("Sarah Khan", size = AvatarSize.Large) },
                    trailingContent = { ToneBadge("Silver #2", Statuses.markerTone) },
                )
            }
            PageSection("Technician Performance") {
                performance.forEach { p ->
                    SectionCard(title = p.name, description = p.efficiency) {
                        KeyValueRow("Jobs Completed", p.jobs, numeric = true)
                        KeyValueRow("Avg Rating", p.rating, numeric = true, trailing = {
                            Icon(Icons.Outlined.StarOutline, contentDescription = null, tint = MaterialTheme.carVolf.warning, modifier = Modifier.size(IconSize.sm))
                        })
                        KeyValueRow("Revenue", p.revenue, numeric = true)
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
    AppScreen(
        topBar = {
            ScreenTopBar("Roles & Permissions", onBack = nav::back, subtitle = "Access control limits for employee profiles", actions = {
                IconButton(onClick = {}) { Icon(Icons.Outlined.Notifications, contentDescription = "Notifications") }
            })
        },
        bottomBar = { ActionBar { AddButton("Create New Role", onClick = {}, modifier = Modifier.weight(1f)) } },
    ) {
        ScreenColumn {
            PageSection("System Roles", description = "3 roles") {
                roles.forEach { RoleCard(it) }
            }
        }
    }
}

@Composable
private fun RoleCard(r: SysRole) {
    var enabled by rememberSaveable(r.name) { mutableStateOf(true) }
    SectionCard(title = r.name, description = r.description) {
        SwitchRow(enabled, { enabled = it }, label = "Role Enabled")
        if (r.matrix.isNotEmpty()) {
            Column(
                Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.small).padding(Spacing.md),
                verticalArrangement = Arrangement.spacedBy(Spacing.xs),
            ) {
                r.matrix.forEach { (perm, granted) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(perm, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                        StatusBadge(PermissionStatus, if (granted) "granted" else "restricted")
                    }
                }
            }
        }
        HorizontalDivider()
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(r.members, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
            Text(r.scope, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

/** The screen's main action, with a plus icon. */
@Composable
private fun AddButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(onClick = onClick, modifier = modifier, contentPadding = ButtonWithIconPadding) {
        Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
        Spacer(Modifier.size(ButtonDefaults.IconSpacing))
        Text(text)
    }
}

/** A sticky bar of actions under the screen, above the navigation bar. */
@Composable
private fun ActionBar(content: @Composable RowScope.() -> Unit) {
    BottomAppBar {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalAlignment = Alignment.CenterVertically, content = content)
    }
}
