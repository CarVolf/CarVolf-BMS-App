package com.carvolf.carvolfbms.app.modules.branches

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.carvolf.carvolfbms.app.ghostm.GmIcons
import com.carvolf.carvolfbms.app.ghostm.GmTheme
import com.carvolf.carvolfbms.app.ghostm.components.AvatarSize
import com.carvolf.carvolfbms.app.ghostm.components.ButtonSize
import com.carvolf.carvolfbms.app.ghostm.components.ButtonVariant
import com.carvolf.carvolfbms.app.ghostm.components.GmActionBar
import com.carvolf.carvolfbms.app.ghostm.components.GmAvatar
import com.carvolf.carvolfbms.app.ghostm.components.GmBarChart
import com.carvolf.carvolfbms.app.ghostm.components.GmButton
import com.carvolf.carvolfbms.app.ghostm.components.GmCard
import com.carvolf.carvolfbms.app.ghostm.components.GmDivider
import com.carvolf.carvolfbms.app.ghostm.components.GmEmptyState
import com.carvolf.carvolfbms.app.ghostm.components.GmIconButton
import com.carvolf.carvolfbms.app.ghostm.components.GmIconTile
import com.carvolf.carvolfbms.app.ghostm.components.GmKeyValue
import com.carvolf.carvolfbms.app.ghostm.components.GmLegend
import com.carvolf.carvolfbms.app.ghostm.components.GmListRow
import com.carvolf.carvolfbms.app.ghostm.components.GmPage
import com.carvolf.carvolfbms.app.ghostm.components.GmPageColumn
import com.carvolf.carvolfbms.app.ghostm.components.GmSearchField
import com.carvolf.carvolfbms.app.ghostm.components.GmSection
import com.carvolf.carvolfbms.app.ghostm.components.GmStatCard
import com.carvolf.carvolfbms.app.ghostm.components.GmStatGrid
import com.carvolf.carvolfbms.app.ghostm.components.GmStatusBadge
import com.carvolf.carvolfbms.app.ghostm.components.GmTopBar
import com.carvolf.carvolfbms.app.ghostm.components.series
import com.carvolf.carvolfbms.app.ghostm.tokens.GmRadius
import com.carvolf.carvolfbms.app.ghostm.tokens.GmSpacing
import com.carvolf.carvolfbms.app.ghostm.tokens.GmType
import com.carvolf.carvolfbms.app.ghostm.tokens.Tone
import com.carvolf.carvolfbms.app.modules.LocalModuleNav
import com.carvolf.carvolfbms.app.modules.Module
import com.carvolf.carvolfbms.app.modules.ScreenDef
import com.carvolf.carvolfbms.app.ui.StatusBadge
import com.carvolf.carvolfbms.app.ui.Statuses

// Design: CRM Reference / "20 — Branch Operations (Mobile)". Sample data until the branches API exists.
val BranchesModule = Module(
    "20", "Branch Operations", GmIcons.Store,
    listOf(
        ScreenDef("20.1", "Branch List") { BranchListScreen() },
        ScreenDef("20.2", "Branch Details") { BranchDetailsScreen() },
        ScreenDef("20.3", "Branch Performance") { BranchPerformanceScreen() },
    ),
)

/* ---------- 20.1 Branch List ---------- */

private data class Branch(
    val name: String,
    val area: String,
    val manager: String,
    val revenue: String,
    val staff: Int,
    val activeJobs: Int,
)

private val branches = listOf(
    Branch("Jaipur Workshop", "Adarsh Nagar, Jaipur", "Sufiyan Jin", "₹22.8L", 32, 24),
    Branch("Mumbai Hub", "Andheri West, Mumbai", "Rajesh Koothra", "₹18.4L", 28, 14),
    Branch("Pune East", "Shivaji Nagar, Pune", "Anjali Gupta", "₹15.8L", 20, 16),
)

@Composable
private fun BranchListScreen() {
    val nav = LocalModuleNav.current
    val colors = GmTheme.colors
    val search = rememberTextFieldState()
    GmPage(topBar = {
        GmTopBar("Branches", onBack = nav::back, subtitle = "Garage network operations", actions = {
            GmIconButton(GmIcons.SlidersHorizontal, "Filters", onClick = {})
        })
    }) {
        // Search stays put; below it either the scrolling list or, full height, the empty state.
        Column(Modifier.fillMaxSize()) {
            GmSearchField(search, "Search branch name", Modifier.padding(start = GmSpacing.page, end = GmSpacing.page, top = GmSpacing.page))
            val query = search.text.toString().trim()
            val shown = branches.filter { query.isEmpty() || it.name.contains(query, ignoreCase = true) }
            if (shown.isEmpty()) {
                GmEmptyState("No branches match this search.", title = "No Branches")
            } else GmPageColumn {
                GmCard(contentPadding = false) {
                    shown.forEachIndexed { i, b ->
                        if (i > 0) GmDivider()
                        GmListRow(
                            b.name,
                            description = "${b.area} · Manager: ${b.manager}",
                            meta = "${b.staff} Staff · ${b.activeJobs} Active Jobs",
                            titleTrailing = { StatusBadge(Statuses.activeState, "active") },
                            trailing = {
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(b.revenue, style = GmType.numeric, color = colors.textPrimary)
                                    Text("This Month", style = GmType.bodySmall, color = colors.textMuted)
                                }
                            },
                            showChevron = true,
                            onClick = { nav.open("20.2") },
                        )
                    }
                }
            }
        }
    }
}

/* ---------- 20.2 Branch Details ---------- */

@Composable
private fun BranchDetailsScreen() {
    val nav = LocalModuleNav.current
    val colors = GmTheme.colors
    GmPage(
        topBar = {
            GmTopBar("Jaipur Garage", onBack = nav::back, subtitle = "Branch Hub Code: CVG-006", actions = {
                GmIconButton(GmIcons.ChartLine, "Branch performance", onClick = { nav.open("20.3") })
            })
        },
        bottomBar = {
            GmActionBar {
                GmButton("Edit Branch", onClick = {}, variant = ButtonVariant.Outline, size = ButtonSize.Large, modifier = Modifier.weight(1f))
                GmButton("Manage Staff", onClick = {}, size = ButtonSize.Large, modifier = Modifier.weight(1f))
            }
        },
    ) {
        GmPageColumn {
            GmCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("CVG-006", style = GmType.code, color = colors.textSecondary, modifier = Modifier.weight(1f))
                    StatusBadge(Statuses.activeState, "active")
                }
                Text("CarVolf - Jaipur", style = GmType.h3, color = colors.textPrimary)
                Text("B10, M. D. Road, Adarsh Nagar, Jaipur 302004", style = GmType.body, color = colors.textMuted)
                // Map placeholder until a map view exists.
                Box(
                    Modifier.fillMaxWidth().height(GmSpacing.huge * 2).background(colors.primarySubtle, GmRadius.controlShape)
                        .semantics { contentDescription = "Branch location map" },
                    contentAlignment = Alignment.Center,
                ) { GmIconTile(GmIcons.MapPin) }
            }
            GmCard(title = "Operating Hours") {
                GmKeyValue("Monday - Saturday", "9:00 am - 8:00 pm")
                GmKeyValue("Sunday", "Closed")
            }
            GmCard(
                title = "Management & Staff",
                headerAction = { GmButton("View All (32)", onClick = {}, variant = ButtonVariant.Ghost, size = ButtonSize.Small) },
            ) {
                GmListRow(
                    "Sufiyan Jin", description = "Branch Manager (Jaipur Hub)",
                    leading = { GmAvatar("Sufiyan Jin", size = AvatarSize.Large) },
                )
            }
            GmSection("Facility Capacity") {
                GmStatGrid(content = listOf(
                    { m -> GmStatCard("Total Servicing Area", "8 Bays", m) },
                    { m -> GmStatCard("Water Bay Stations", "2 Washing", m) },
                ))
            }
        }
    }
}

/* ---------- 20.3 Branch Performance ---------- */

private val categories = listOf(
    "General Service" to "35%",
    "AC & Electrical Repair" to "30%",
    "Brake and Mechanical" to "25%",
)

@Composable
private fun BranchPerformanceScreen() {
    val nav = LocalModuleNav.current
    val colors = GmTheme.colors
    GmPage(topBar = { GmTopBar("Jaipur Performance", onBack = nav::back, subtitle = "Real-time operational dashboard") }) {
        GmPageColumn {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Comparing performance of:", style = GmType.label, color = colors.textPrimary, modifier = Modifier.weight(1f))
                GmStatusBadge("This Month", Statuses.markerTone)
            }
            GmStatGrid(content = listOf(
                { m -> GmStatCard("Revenue", "₹22.8 Lakh", m, hint = "+14.2% vs target", hintTone = Tone.Success) },
                { m -> GmStatCard("Jobs Completed", "245 Cars", m, hint = "+8% vs last month", hintTone = Tone.Success) },
                { m -> GmStatCard("CSAT Rating", "4.9 / 5.0", m, hint = "92% Happy Users") },
                { m -> GmStatCard("Avg Turnaround", "3.5 Hours", m, hint = "Optimal Duration") },
            ))
            GmCard(title = "Weekly Revenue Trend") {
                GmBarChart(
                    listOf(45f, 65f, 85f, 55f), listOf("W1", "W2", "W3", "W4"),
                    contentDescription = "Weekly revenue peaked in week 3 at 85, against 45 in week 1, 65 in week 2 and 55 in week 4.",
                    highlight = 2,
                )
            }
            GmCard(title = "Service Category Split") {
                categories.forEachIndexed { i, (label, value) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        GmLegend(label, colors.series(i), modifier = Modifier.weight(1f))
                        Text(value, style = GmType.numeric, color = colors.textPrimary)
                    }
                }
            }
        }
    }
}
