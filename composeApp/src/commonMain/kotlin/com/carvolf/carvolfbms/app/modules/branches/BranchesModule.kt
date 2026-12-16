package com.carvolf.carvolfbms.app.modules.branches

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ShowChart
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Store
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.BottomAppBar
import com.carvolf.carvolfbms.app.design.components.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import com.carvolf.carvolfbms.app.design.components.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import com.carvolf.carvolfbms.app.design.components.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import com.carvolf.carvolfbms.app.design.components.AppScreen
import com.carvolf.carvolfbms.app.design.components.Avatar
import com.carvolf.carvolfbms.app.design.components.AvatarSize
import com.carvolf.carvolfbms.app.design.components.BarChart
import com.carvolf.carvolfbms.app.design.components.ChartLegend
import com.carvolf.carvolfbms.app.design.components.EmptyState
import com.carvolf.carvolfbms.app.design.components.FieldKind
import com.carvolf.carvolfbms.app.design.components.IconTile
import com.carvolf.carvolfbms.app.design.components.KeyValueRow
import com.carvolf.carvolfbms.app.design.components.PageSection
import com.carvolf.carvolfbms.app.design.components.ScreenColumn
import com.carvolf.carvolfbms.app.design.components.ScreenTopBar
import com.carvolf.carvolfbms.app.design.components.SectionCard
import com.carvolf.carvolfbms.app.design.components.StatCard
import com.carvolf.carvolfbms.app.design.components.StatGrid
import com.carvolf.carvolfbms.app.design.components.StatusBadge as ToneBadge
import com.carvolf.carvolfbms.app.design.components.series
import com.carvolf.carvolfbms.app.design.theme.Spacing
import com.carvolf.carvolfbms.app.design.theme.Tone
import com.carvolf.carvolfbms.app.design.theme.carVolf
import com.carvolf.carvolfbms.app.design.theme.mono
import com.carvolf.carvolfbms.app.design.theme.tabular
import com.carvolf.carvolfbms.app.modules.LocalModuleNav
import com.carvolf.carvolfbms.app.modules.Module
import com.carvolf.carvolfbms.app.modules.ScreenDef
import com.carvolf.carvolfbms.app.ui.StatusBadge
import com.carvolf.carvolfbms.app.ui.Statuses

// Design: CRM Reference / "20 — Branch Operations (Mobile)". Sample data until the branches API exists.
val BranchesModule = Module(
    "20", "Branch Operations", Icons.Outlined.Store,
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
    val search = rememberTextFieldState()
    AppScreen(topBar = {
        ScreenTopBar("Branches", onBack = nav::back, subtitle = "Garage network operations", actions = {
            IconButton(onClick = {}) { Icon(Icons.Outlined.Tune, contentDescription = "Filters") }
        })
    }) {
        // Search stays put; below it either the scrolling list or, full height, the empty state.
        Column(Modifier.fillMaxSize()) {
            OutlinedTextField(
                state = search,
                modifier = Modifier.padding(start = Spacing.screen, end = Spacing.screen, top = Spacing.screen).fillMaxWidth(),
                placeholder = { Text("Search branch name") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                trailingIcon = if (search.text.isNotEmpty()) ({ IconButton(onClick = { search.clearText() }) { Icon(Icons.Outlined.Close, contentDescription = "Clear search") } }) else null,
                keyboardOptions = FieldKind.Search.keyboardOptions,
                lineLimits = TextFieldLineLimits.SingleLine,
            )
            val query = search.text.toString().trim()
            val shown = branches.filter { query.isEmpty() || it.name.contains(query, ignoreCase = true) }
            if (shown.isEmpty()) {
                EmptyState("No branches match this search.", title = "No Branches")
            } else ScreenColumn {
                SectionCard(contentPadding = false) {
                    shown.forEachIndexed { i, b ->
                        if (i > 0) HorizontalDivider()
                        ListItem(
                            headlineContent = {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                                    Text(b.name, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                    StatusBadge(Statuses.activeState, "active")
                                }
                            },
                            supportingContent = {
                                Column {
                                    Text("${b.area} · Manager: ${b.manager}", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        "${b.staff} Staff · ${b.activeJobs} Active Jobs",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                    )
                                }
                            },
                            trailingContent = {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(b.revenue, style = MaterialTheme.typography.bodyMedium.tabular(), color = MaterialTheme.colorScheme.onSurface)
                                        Text("This Month", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Icon(Icons.Outlined.ChevronRight, contentDescription = null)
                                }
                            },
                            modifier = Modifier.clickable { nav.open("20.2") },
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
    AppScreen(
        topBar = {
            ScreenTopBar("Jaipur Garage", onBack = nav::back, subtitle = "Branch Hub Code: CVG-006", actions = {
                IconButton(onClick = { nav.open("20.3") }) { Icon(Icons.AutoMirrored.Outlined.ShowChart, contentDescription = "Branch performance") }
            })
        },
        bottomBar = {
            ActionBar {
                OutlinedButton(onClick = {}, modifier = Modifier.weight(1f)) { Text("Edit Branch") }
                Button(onClick = {}, modifier = Modifier.weight(1f)) { Text("Manage Staff") }
            }
        },
    ) {
        ScreenColumn {
            SectionCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("CVG-006", style = MaterialTheme.typography.bodyMedium.mono(), color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                    StatusBadge(Statuses.activeState, "active")
                }
                Text("CarVolf - Jaipur", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Text("B10, M. D. Road, Adarsh Nagar, Jaipur 302004", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                // Map placeholder until a map view exists.
                Box(
                    Modifier.fillMaxWidth().height(Spacing.xxl * 2).background(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.shapes.small)
                        .semantics { contentDescription = "Branch location map" },
                    contentAlignment = Alignment.Center,
                ) { IconTile(Icons.Outlined.Place) }
            }
            SectionCard(title = "Operating Hours") {
                KeyValueRow("Monday - Saturday", "9:00 am - 8:00 pm")
                KeyValueRow("Sunday", "Closed")
            }
            SectionCard(
                title = "Management & Staff",
                headerAction = { TextButton(onClick = {}) { Text("View All (32)") } },
            ) {
                ListItem(
                    headlineContent = { Text("Sufiyan Jin") },
                    supportingContent = { Text("Branch Manager (Jaipur Hub)") },
                    leadingContent = { Avatar("Sufiyan Jin", size = AvatarSize.Large) },
                )
            }
            PageSection("Facility Capacity") {
                StatGrid(content = listOf(
                    { m -> StatCard("Total Servicing Area", "8 Bays", m) },
                    { m -> StatCard("Water Bay Stations", "2 Washing", m) },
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
    AppScreen(topBar = { ScreenTopBar("Jaipur Performance", onBack = nav::back, subtitle = "Real-time operational dashboard") }) {
        ScreenColumn {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Comparing performance of:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                ToneBadge("This Month", Statuses.markerTone)
            }
            StatGrid(content = listOf(
                { m -> StatCard("Revenue", "₹22.8 Lakh", m, hint = "+14.2% vs target", hintTone = Tone.Success) },
                { m -> StatCard("Jobs Completed", "245 Cars", m, hint = "+8% vs last month", hintTone = Tone.Success) },
                { m -> StatCard("CSAT Rating", "4.9 / 5.0", m, hint = "92% Happy Users") },
                { m -> StatCard("Avg Turnaround", "3.5 Hours", m, hint = "Optimal Duration") },
            ))
            SectionCard(title = "Weekly Revenue Trend") {
                BarChart(
                    listOf(45f, 65f, 85f, 55f), listOf("W1", "W2", "W3", "W4"),
                    contentDescription = "Weekly revenue peaked in week 3 at 85, against 45 in week 1, 65 in week 2 and 55 in week 4.",
                    highlight = 2,
                )
            }
            SectionCard(title = "Service Category Split") {
                categories.forEachIndexed { i, (label, value) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ChartLegend(label, MaterialTheme.carVolf.series(i), modifier = Modifier.weight(1f))
                        Text(value, style = MaterialTheme.typography.bodyMedium.tabular(), color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }
    }
}

/** A sticky bar of actions under the screen, above the navigation bar. */
@Composable
private fun ActionBar(content: @Composable RowScope.() -> Unit) {
    BottomAppBar {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalAlignment = Alignment.CenterVertically, content = content)
    }
}
