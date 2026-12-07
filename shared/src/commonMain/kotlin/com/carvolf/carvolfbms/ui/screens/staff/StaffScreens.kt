package com.carvolf.carvolfbms.ui.screens.staff

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carvolf.carvolfbms.ui.Cv
import com.carvolf.carvolfbms.ui.design.Avatar
import com.carvolf.carvolfbms.ui.design.Body
import com.carvolf.carvolfbms.ui.design.Caption
import com.carvolf.carvolfbms.ui.design.CardTitle
import com.carvolf.carvolfbms.ui.design.CvCard
import com.carvolf.carvolfbms.ui.design.CvIconButton
import com.carvolf.carvolfbms.ui.design.CvScreen
import com.carvolf.carvolfbms.ui.design.CvSearchBar
import com.carvolf.carvolfbms.ui.design.CvSwitch
import com.carvolf.carvolfbms.ui.design.HairLine
import com.carvolf.carvolfbms.ui.design.NanoChip
import com.carvolf.carvolfbms.ui.design.PrimaryButton
import com.carvolf.carvolfbms.ui.design.Tone
import com.carvolf.carvolfbms.ui.design.color
import com.carvolf.carvolfbms.ui.design.initialsOf
import com.carvolf.carvolfbms.ui.nav.LocalNav
import com.carvolf.carvolfbms.ui.nav.Module
import com.carvolf.carvolfbms.ui.nav.ScreenDef

// Design: CRM Reference / "19 — Staff & HR (Mobile)". Mock data mirrors the design copy.
val StaffModule = Module(
    "19", "Staff & HR", Icons.Outlined.Badge,
    listOf(
        ScreenDef("19.1", "Staff Directory") { StaffDirectoryScreen() },
        ScreenDef("19.2", "Staff Performance") { StaffPerformanceScreen() },
        ScreenDef("19.3", "Roles & Permissions") { RolesPermissionsScreen() },
    ),
)

/* ---------- shared bits ---------- */

@Composable
private fun HeaderActions() {
    CvIconButton(Icons.Outlined.Notifications, "Notifications")
    Avatar("A", 32.dp)
}

@Composable
private fun SmallLabel(text: String, modifier: Modifier = Modifier, color: Color = Cv.colors.subText) =
    Text(text, style = MaterialTheme.typography.labelSmall, color = color, modifier = modifier, maxLines = 1)

@Composable
private fun SmallValue(text: String, color: Color = Cv.colors.text) =
    Text(text, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold, fontSize = 13.sp), color = color, maxLines = 1)

@Composable
private fun CountTitle(title: String, count: String) {
    val c = Cv.colors
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        CardTitle(title)
        Box(Modifier.clip(CircleShape).background(c.primary.copy(alpha = 0.08f)).padding(horizontal = 8.dp, vertical = 2.dp)) {
            Text(count, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = c.primary)
        }
    }
}

@Composable
private fun BoxScope.ExtendedFab(label: String, onClick: () -> Unit = {}) {
    val c = Cv.colors
    Row(
        Modifier.align(Alignment.BottomEnd).padding(24.dp).height(48.dp).clip(RoundedCornerShape(24.dp)).background(c.primary)
            .clickable(role = Role.Button, onClick = onClick).padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(Icons.Outlined.Add, null, tint = c.onPrimary, modifier = Modifier.size(18.dp))
        Text(label, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold), color = c.onPrimary)
    }
}

/* ---------- 19.1 Staff Directory ---------- */

private enum class Duty(val label: String, val tone: Tone) { OnDuty("On Duty", Tone.Green), OnLeave("On Leave", Tone.Yellow) }

private data class StaffMember(val name: String, val role: String, val phone: String, val id: String, val duty: Duty)

private val staff = listOf(
    StaffMember("Sufiyan Jin", "Lead Engineer • Diagnostic Dept", "+91 97856 69666", "ID: CVG-006", Duty.OnDuty),
    StaffMember("Vikram Singh", "Senior Mechanic • Engine Dept", "+91 98765 43212", "ID: CVG-009", Duty.OnDuty),
    StaffMember("Anjali Mehta", "Parts Manager • Back Office", "+91 98765 43214", "ID: CVG-012", Duty.OnLeave),
)

@Composable
fun StaffDirectoryScreen() {
    val nav = LocalNav.current
    var filter by rememberSaveable { mutableStateOf(0) }
    Box(Modifier.fillMaxSize()) {
        CvScreen(
            "Staff Directory", subtitle = "Manage workshop personnel & assignments",
            trailing = { HeaderActions() },
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CvSearchBar("Search technicians...", Modifier.weight(1f))
                CvIconButton(Icons.Outlined.Tune, "Filters")
            }
            // Nano-chip filters (selected = blue, others default/grey) as in the design.
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("All Staff", "On Duty", "On Leave").forEachIndexed { i, label ->
                    Box(Modifier.clip(RoundedCornerShape(4.dp)).clickable(role = Role.Tab) { filter = i }) {
                        NanoChip(label, if (i == filter) Tone.Blue else Tone.Gray)
                    }
                }
            }
            CountTitle("Workshop Personnel", "4")
            val shown = if (filter == 0) staff else staff.filter { it.duty.ordinal == filter - 1 }
            if (shown.isEmpty()) Caption("No staff match this filter.")
            shown.forEach { s ->
                CvCard(onClick = { nav.open("19.2") }) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Avatar(initialsOf(s.name), 44.dp)
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Body(s.name, weight = FontWeight.SemiBold, maxLines = 1)
                            SmallLabel(s.role)
                        }
                        NanoChip(s.duty.label, s.duty.tone)
                    }
                    HairLine()
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Caption(s.phone, Modifier.weight(1f), color = Cv.colors.text)
                        Caption(s.id)
                    }
                }
            }
            Spacer(Modifier.height(64.dp)) // clears the FAB
        }
        // No "add staff" screen exists in the design; the FAB has no destination yet.
        ExtendedFab("Add Staff")
    }
}

/* ---------- 19.2 Staff Performance ---------- */

private data class Perf(val name: String, val efficiency: String, val jobs: String, val rating: String, val revenue: String)

private val performance = listOf(
    Perf("Sufiyan Jin", "Efficiency: 95%", "42 Jobs", "4.9", "₹3.40L"),
    Perf("Vikram Singh", "Efficiency: 90%", "38 Jobs", "4.8", "₹2.90L"),
)

@Composable
fun StaffPerformanceScreen() {
    val c = Cv.colors
    val periods = listOf("July 2026", "June 2026", "May 2026")
    var period by rememberSaveable { mutableStateOf(0) }
    var open by remember { mutableStateOf(false) }
    CvScreen(
        "Staff Performance", subtitle = "Evaluate productivity & turnaround ratings",
        trailing = { HeaderActions() }, spacing = 20.dp,
    ) {
        CvCard(padding = 14.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SmallValue("Time Period: ${periods[period]}")
                Spacer(Modifier.weight(1f))
                Box {
                    Row(
                        Modifier.clickable(role = Role.DropdownList) { open = true }.padding(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        SmallValue("Change", c.primary)
                        Icon(Icons.Filled.KeyboardArrowDown, null, tint = c.primary, modifier = Modifier.size(16.dp))
                    }
                    DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                        periods.forEachIndexed { i, p -> DropdownMenuItem(text = { Text(p) }, onClick = { period = i; open = false }) }
                    }
                }
            }
        }
        CvCard {
            CardTitle("Podium Finishers")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Podium("GOLD #1", "Sufiyan Jin", "94% Score", Tone.Yellow, Modifier.weight(1f))
                Podium("SILVER #2", "Sarah Khan", "91% Score", Tone.Gray, Modifier.weight(1f))
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            CardTitle("Technician Performance")
            performance.forEach { p ->
                CvCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Body(p.name, Modifier.weight(1f), weight = FontWeight.Bold, maxLines = 1)
                        SmallValue(p.efficiency, c.primary)
                    }
                    HairLine()
                    Row {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            SmallLabel("JOBS COMPLETED")
                            SmallValue(p.jobs)
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            SmallLabel("AVG RATING")
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Filled.Star, null, tint = c.yellow, modifier = Modifier.size(14.dp))
                                SmallValue(p.rating)
                            }
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            SmallLabel("REVENUE")
                            SmallValue(p.revenue, c.green)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Podium(rank: String, name: String, score: String, tone: Tone, modifier: Modifier = Modifier) {
    val col = tone.color()
    val shape = RoundedCornerShape(10.dp)
    Column(
        modifier.clip(shape).background(col.copy(alpha = 0.06f)).border(1.dp, col.copy(alpha = 0.25f), shape).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(rank, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = col)
        SmallValue(name)
        SmallLabel(score)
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
fun RolesPermissionsScreen() {
    CvScreen(
        "Roles & Permissions", subtitle = "Access control limits for employee profiles",
        trailing = { HeaderActions() }, spacing = 20.dp,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            CountTitle("System Roles", "3")
            roles.forEach { RoleCard(it) }
        }
        PrimaryButton("Create New Role", icon = Icons.Outlined.Add)
    }
}

@Composable
private fun RoleCard(r: SysRole) {
    val c = Cv.colors
    var enabled by rememberSaveable(r.name) { mutableStateOf(true) }
    CvCard {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(r.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = c.text)
                SmallLabel(r.description)
            }
            CvSwitch(enabled) { enabled = it }
        }
        HairLine()
        if (r.matrix.isNotEmpty()) {
            Column(
                Modifier.clip(RoundedCornerShape(8.dp)).background(c.background).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                r.matrix.forEach { (perm, granted) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Caption(perm, Modifier.weight(1f), color = c.text)
                        Caption(if (granted) "Granted" else "Restricted", color = if (granted) c.green else c.red)
                    }
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Caption(r.members, Modifier.weight(1f))
            Caption(r.scope, color = c.primary)
        }
    }
}
