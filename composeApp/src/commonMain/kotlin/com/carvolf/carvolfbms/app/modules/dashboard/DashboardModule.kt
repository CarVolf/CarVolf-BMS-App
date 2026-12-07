package com.carvolf.carvolfbms.app.modules.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.carvolf.carvolfbms.app.ghostm.GmIcons
import com.carvolf.carvolfbms.app.ghostm.GmTheme
import com.carvolf.carvolfbms.app.ghostm.components.AvatarSize
import com.carvolf.carvolfbms.app.ghostm.components.ButtonSize
import com.carvolf.carvolfbms.app.ghostm.components.ButtonVariant
import com.carvolf.carvolfbms.app.ghostm.components.GmAvatar
import com.carvolf.carvolfbms.app.ghostm.components.GmButton
import com.carvolf.carvolfbms.app.ghostm.components.GmCard
import com.carvolf.carvolfbms.app.ghostm.components.GmDivider
import com.carvolf.carvolfbms.app.ghostm.components.GmIconTile
import com.carvolf.carvolfbms.app.ghostm.components.GmListRow
import com.carvolf.carvolfbms.app.ghostm.components.GmMeter
import com.carvolf.carvolfbms.app.ghostm.components.GmPage
import com.carvolf.carvolfbms.app.ghostm.components.GmPageColumn
import com.carvolf.carvolfbms.app.ghostm.components.GmPlate
import com.carvolf.carvolfbms.app.ghostm.components.GmProgressRing
import com.carvolf.carvolfbms.app.ghostm.components.GmSection
import com.carvolf.carvolfbms.app.ghostm.components.GmStatCard
import com.carvolf.carvolfbms.app.ghostm.components.GmStatGrid
import com.carvolf.carvolfbms.app.ghostm.components.GmTopBar
import com.carvolf.carvolfbms.app.ghostm.tokens.GmIconSize
import com.carvolf.carvolfbms.app.ghostm.tokens.GmSpacing
import com.carvolf.carvolfbms.app.ghostm.tokens.GmType
import com.carvolf.carvolfbms.app.ghostm.tokens.Tone
import com.carvolf.carvolfbms.app.modules.LocalModuleNav
import com.carvolf.carvolfbms.app.modules.Module
import com.carvolf.carvolfbms.app.modules.ScreenDef

// Design: CRM Reference / "02 — Dashboard (Mobile)". Sample data mirrors the design copy.
val DashboardModule = Module(
    "02", "Dashboard", GmIcons.ChartLine,
    listOf(
        ScreenDef("02.1", "Dashboard Overview") { DashboardOverviewScreen() },
        ScreenDef("02.2", "Staff Analytics") { StaffAnalyticsScreen() },
        ScreenDef("02.3", "Branch Analytics") { BranchAnalyticsScreen() },
    ),
)

// The signed-in user, as the old sample session had it, until module screens read the real session.
private const val USER_NAME = "Sufiyan"
private const val GARAGE = "CarVolf Garage"
private const val BRANCH = "Mumbai Workshop"
private const val ROLE = "Admin"

/** A page section heading with one text action on the right ("Analytics", "View All"). */
@Composable
private fun SectionHeader(title: String, action: String, onAction: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = GmType.h4, color = GmTheme.colors.textPrimary, modifier = Modifier.weight(1f).semantics { heading() })
        GmButton(action, onClick = onAction, variant = ButtonVariant.Ghost, size = ButtonSize.Small)
    }
}

/** Ranked people or branches: rank, avatar, name, a detail line and a star rating. */
private data class Ranked(val name: String, val detail: String, val rating: String)

@Composable
private fun RankedList(title: String, items: List<Ranked>) {
    val colors = GmTheme.colors
    GmCard(title = title, contentPadding = false) {
        items.forEachIndexed { i, r ->
            if (i > 0) GmDivider()
            GmListRow(
                r.name,
                description = r.detail,
                leading = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.md)) {
                        Text("#${i + 1}", style = GmType.label, color = colors.textMuted)
                        GmAvatar(r.name, size = AvatarSize.Large)
                    }
                },
                trailing = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.xs)) {
                        Icon(GmIcons.Star, contentDescription = "Rating", tint = colors.warning, modifier = Modifier.size(GmIconSize.sm))
                        Text(r.rating, style = GmType.numeric, color = colors.textPrimary)
                    }
                },
            )
        }
    }
}

/* ---------- 02.1 Dashboard Overview ---------- */

private data class UpcomingVehicle(val model: String, val plate: String, val owner: String, val year: String, val fuel: String, val slot: String)

private val upcoming = listOf(
    UpcomingVehicle("BMW M5 Competition", "RJ14-UF-9666", "Sufiyan Jin", "2023", "Petrol", "10:30 am"),
    UpcomingVehicle("Volkswagen Polo GT", "RJ14-UF-0666", "Aarav Mehta", "2020", "Diesel", "12:00 pm"),
    UpcomingVehicle("Hyundai Creta", "MH02-BK-4521", "Priya Sharma", "2024", "Petrol", "3:15 pm"),
)

@Composable
private fun DashboardOverviewScreen() {
    val nav = LocalModuleNav.current
    val colors = GmTheme.colors
    GmPage(topBar = {
        GmTopBar(GARAGE, actions = { GmAvatar(USER_NAME, size = AvatarSize.Large, modifier = Modifier.padding(end = GmSpacing.sm)) })
    }) {
        GmPageColumn {
            Column(verticalArrangement = Arrangement.spacedBy(GmSpacing.xs)) {
                Text("Hello, $USER_NAME", style = GmType.h2, color = colors.textPrimary)
                Text("$BRANCH · $ROLE Panel", style = GmType.bodySmall, color = colors.textMuted)
            }
            GmSection("Quick Actions") {
                Row(horizontalArrangement = Arrangement.spacedBy(GmSpacing.md)) {
                    QuickAction("New Booking", GmIcons.CirclePlus, Modifier.weight(1f)) { nav.open("06.1") }
                    QuickAction("Add Customer", GmIcons.UserPlus, Modifier.weight(1f)) { nav.open("04.1") }
                    QuickAction("Create Estimate", GmIcons.FilePlus, Modifier.weight(1f)) { nav.open("09.3") }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(GmSpacing.md)) {
                SectionHeader("Today's Hub Performance", "Analytics") { nav.open("02.2") }
                GmStatGrid(content = listOf(
                    { m -> GmStatCard("Total Vehicles", "16", m, hint = "-2 vs yesterday", hintTone = Tone.Error, icon = GmIcons.Car) },
                    { m -> GmStatCard("Active Jobs", "24", m, hint = "4 in progress", icon = GmIcons.Wrench) },
                    { m -> GmStatCard("Pending Approvals", "7 Estimates", m, hint = "Action required", hintTone = Tone.Warning, icon = GmIcons.FileText) },
                    { m -> GmStatCard("Revenue", "₹12.45L", m, hint = "+12.5% vs last week", hintTone = Tone.Success, icon = GmIcons.IndianRupee) },
                ))
            }
            GmCard(
                title = "Upcoming Vehicles",
                contentPadding = false,
                headerAction = { GmButton("View All", onClick = { nav.open("06.2") }, variant = ButtonVariant.Ghost, size = ButtonSize.Small) },
            ) {
                upcoming.forEachIndexed { i, v ->
                    if (i > 0) GmDivider()
                    GmListRow(
                        v.model,
                        description = "${v.owner} · ${v.year} · ${v.fuel}",
                        meta = "Slot ${v.slot}",
                        leading = { GmIconTile(GmIcons.Car) },
                        trailing = { GmPlate(v.plate) },
                        onClick = { nav.open("05.2") },
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickAction(label: String, icon: ImageVector, modifier: Modifier, onClick: () -> Unit) {
    GmCard(modifier, compact = true, onClick = onClick) {
        GmIconTile(icon)
        Text(label, style = GmType.label, color = GmTheme.colors.textPrimary)
    }
}

/* ---------- 02.2 Staff Analytics ---------- */

private val turnaround = listOf("Sufiyan Jin" to 0.96f, "Akram Khan" to 0.93f, "Rohan Patil" to 0.91f, "Vikram Singh" to 0.89f, "Aditya Ojha" to 0.84f)

private val topTechs = listOf(
    Ranked("Sufiyan Jin", "Role: Lead Engineer", "4.9"),
    Ranked("Akram Khan", "Role: Senior Technician", "4.8"),
    Ranked("Rohan Patil", "Role: Electrical Specialist", "4.7"),
)

@Composable
private fun StaffAnalyticsScreen() {
    val nav = LocalModuleNav.current
    GmPage(topBar = { GmTopBar("Staff Analytics", onBack = nav::back) }) {
        GmPageColumn {
            GmSection("Staff Efficiency", description = "Active output and diagnostic turnaround ratings") {
                GmStatGrid(content = listOf(
                    { m -> GmStatCard("Engineers on Floor", "12 Active", m, icon = GmIcons.Users) },
                    { m -> GmStatCard("Avg. Completed / Day", "4.2 Jobs", m, icon = GmIcons.Wrench) },
                    { m -> GmStatCard("On-Time Turnaround", "89.6%", m, icon = GmIcons.Clock) },
                ))
            }
            GmCard(title = "Turnaround Rates by Technician") {
                turnaround.forEach { (name, f) -> GmMeter(name, "${(f * 100).toInt()}%", f) }
            }
            RankedList("Top 3 Performers", topTechs)
        }
    }
}

/* ---------- 02.3 Branch Analytics ---------- */

private val utilization = listOf("Bay Space" to 0.82f, "Staff Duty" to 0.91f, "Retention" to 0.76f)

private val branches = listOf(
    Ranked("Jaipur Branch", "Rajesh Kumar, Manager", "4.9"),
    Ranked("Mumbai Branch", "Neha Gupta, Manager", "4.7"),
    Ranked("Delhi Branch", "Arjun Rao, Manager", "4.5"),
)

@Composable
private fun BranchAnalyticsScreen() {
    val nav = LocalModuleNav.current
    val colors = GmTheme.colors
    GmPage(topBar = { GmTopBar("Branch Analytics", onBack = nav::back) }) {
        GmPageColumn {
            GmSection("Comparative Performance", description = "Revenue and service output metrics across 5 branches") {
                GmCard(title = "Monthly Revenue Comparison") {
                    GmMeter("Jaipur Branch", "₹24.50L", 1f)
                    GmMeter("Mumbai Branch", "₹18.20L", 0.74f)
                    GmMeter("Delhi Branch", "₹14.20L", 0.58f)
                }
            }
            GmCard(title = "Hub Utilization Capacity") {
                Row(Modifier.fillMaxWidth()) {
                    utilization.forEach { (label, f) ->
                        val percent = "${(f * 100).toInt()}%"
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                            GmProgressRing(f, contentDescription = "$label $percent", label = percent)
                            Text(label, style = GmType.bodySmall, color = colors.textPrimary)
                        }
                    }
                }
            }
            RankedList("Performance Index", branches)
        }
    }
}
