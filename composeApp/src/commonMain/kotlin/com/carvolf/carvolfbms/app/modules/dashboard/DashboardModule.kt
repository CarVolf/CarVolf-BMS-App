package com.carvolf.carvolfbms.app.modules.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.carvolf.carvolfbms.app.ghostm.components.GmBarChart
import com.carvolf.carvolfbms.app.ghostm.components.GmChartSegment
import com.carvolf.carvolfbms.app.ghostm.components.GmDonutChart
import com.carvolf.carvolfbms.app.ghostm.components.GmInset
import com.carvolf.carvolfbms.app.ghostm.components.GmKeyValue
import com.carvolf.carvolfbms.app.ghostm.components.GmOption
import com.carvolf.carvolfbms.app.ghostm.components.GmSelectField
import com.carvolf.carvolfbms.app.ghostm.components.GmTab
import com.carvolf.carvolfbms.app.ghostm.components.GmTabs
import com.carvolf.carvolfbms.app.modules.ModuleNav
import com.carvolf.carvolfbms.app.modules.backAction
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
import com.carvolf.carvolfbms.app.modules.linkTo
import com.carvolf.carvolfbms.app.modules.Module
import com.carvolf.carvolfbms.app.modules.ScreenDef

// Design: the web's Overview (/overview) on a phone; 02.2 and 02.3 from CRM Reference / "02 — Dashboard (Mobile)".
// Sample data until the dashboard API exists.
val DashboardModule = Module(
    "02", "Dashboard", GmIcons.ChartLine,
    listOf(
        ScreenDef("02.1", "Overview") { DashboardOverviewScreen() },
        ScreenDef("02.2", "Staff Analytics") { StaffAnalyticsScreen() },
        ScreenDef("02.3", "Branch Analytics") { BranchAnalyticsScreen() },
    ),
)

// The branch the sample data is for, until the screen reads the real session.
private const val BRANCH = "Mumbai Workshop"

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

/* ---------- 02.1 Overview, as the web's /overview ---------- */

private val PERIODS = listOf(
    "Today" to "8 Dec 2026",
    "Yesterday" to "7 Dec 2026",
    "Last 7 Days" to "2 Dec – 8 Dec 2026",
    "This Month" to "1 Dec – 31 Dec 2026",
    "Last Month" to "1 Nov – 30 Nov 2026",
    "This Quarter" to "1 Oct – 31 Dec 2026",
    "This Financial Year" to "1 Apr 2026 – 31 Mar 2027",
)

/** The web's Quick Operations, each shown only when its screen is open to this person. */
private val quickOperations = listOf(
    Triple("New Check-In", GmIcons.CirclePlus, "06.1"),
    Triple("Add Customer & Vehicle", GmIcons.UserPlus, "04.1"),
    Triple("Create Estimate", GmIcons.FilePlus, "09.3"),
)

private val revenueTrend = listOf("Jul" to 9.8f, "Aug" to 11.2f, "Sep" to 10.4f, "Oct" to 12.9f, "Nov" to 11.7f, "Dec" to 12.45f)

private data class PendingInvoice(val invoice: String, val customer: String, val overdue: String, val overdueIsLate: Boolean, val due: String)

private val pendingInvoices = listOf(
    PendingInvoice("INV-2026-0311", "Rahul Sharma", "12 days", true, "₹13,222"),
    PendingInvoice("INV-2026-0307", "Priya Nair", "Due 14 Dec 2026", false, "₹8,450"),
    PendingInvoice("INV-2026-0298", "Amit Verma", "31 days", true, "₹18,500"),
)

private data class Activity(val summary: String, val actor: String, val time: String)

private val activity = listOf(
    Activity("Checked in MH02-BK-4521 for periodic service", "Neha Gupta", "10 min ago"),
    Activity("Job card JC-0418 marked complete", "Akram Khan", "42 min ago"),
    Activity("Payment of ₹13,222 received for INV-2026-0311", "Neha Gupta", "1 h ago"),
    Activity("Estimate EST-0207 approved by customer", "Sufiyan", "3 h ago"),
)

private data class Engineer(val name: String, val completed: Int, val active: Int, val turnaround: String, val rework: String)

private val engineers = listOf(
    Engineer("Sufiyan Jin", 18, 3, "5h 20m", "5.6% (1/18)"),
    Engineer("Akram Khan", 15, 2, "6h 05m", "0% (0/15)"),
    Engineer("Rohan Patil", 12, 4, "7h 40m", "8.3% (1/12)"),
    Engineer("Vikram Singh", 8, 1, "6h 55m", "12.5% (1/8)"),
)

@Composable
private fun DashboardOverviewScreen() {
    val nav = LocalModuleNav.current
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var period by rememberSaveable { mutableStateOf("This Month") }
    val range = PERIODS.first { it.first == period }.second
    GmPage(topBar = {
        Column {
            GmTopBar("Overview", subtitle = "$BRANCH · $period, $range", onBack = nav.backAction, divider = false)
            GmTabs(listOf(GmTab("Overview"), GmTab("Engineer Performance")), tab, { tab = it })
        }
    }) {
        GmPageColumn {
            GmSelectField(PERIODS.map { GmOption(it.first, it.first) }, period, { period = it }, label = null)
            if (tab == 0) OverviewTab(nav, period) else EngineerPerformanceTab(period)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OverviewTab(nav: ModuleNav, period: String) {
    val colors = GmTheme.colors
    val periodLabel = period.lowercase()
    Column(verticalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
        GmStatGrid(content = listOf(
            { m -> GmStatCard("Total Revenue", "₹12,45,000", m, hint = "86 invoices issued $periodLabel") },
            { m -> GmStatCard("Active Jobs", "24", m, hint = "3 awaiting parts") },
            { m -> GmStatCard("Vehicles in Workshop", "16", m, hint = "4 ready for delivery") },
            { m -> GmStatCard("Pending Payments", "₹4,25,000", m, hint = "21 invoices · 6 overdue") },
        ))
        GmStatCard("Customer Rating", "4.3 / 5", Modifier.fillMaxWidth(), hint = "38 ratings $periodLabel · Service 4.1", icon = GmIcons.Star)
    }

    val operations = quickOperations.filter { nav.canOpen(it.third) }
    if (operations.isNotEmpty()) GmCard(title = "Quick Operations") {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm), verticalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
            operations.forEach { (label, icon, id) ->
                GmButton(label, onClick = { nav.open(id) }, variant = ButtonVariant.Outline, size = ButtonSize.Small, leadingIcon = icon)
            }
        }
    }

    GmCard(title = "Revenue Trend · Last 6 Months") {
        GmBarChart(
            values = revenueTrend.map { it.second },
            labels = revenueTrend.map { it.first },
            contentDescription = "Invoiced by month, July to December: highest ₹12.9 lakh in October, ₹12.45 lakh this month",
        )
    }

    GmCard(title = "Workshop Status") {
        Column(verticalArrangement = Arrangement.spacedBy(GmSpacing.lg)) {
            GmDonutChart(
                segments = listOf(
                    GmChartSegment("Checked In", 5f, colors.neutral, "5"),
                    GmChartSegment("Waiting", 3f, colors.warning, "3"),
                    GmChartSegment("In Progress", 12f, colors.chart1, "12"),
                    GmChartSegment("Ready for Delivery", 4f, colors.success, "4"),
                ),
                contentDescription = "Workshop status: 24 jobs. 5 checked in, 3 waiting, 12 in progress, 4 ready for delivery",
                center = "24",
            )
            GmInset {
                Row(Modifier.fillMaxWidth()) {
                    GmKeyValue("Vehicles in Workshop", "16", Modifier.weight(1f), numeric = true)
                    GmKeyValue("Ready for Delivery", "4", Modifier.weight(1f), numeric = true)
                }
            }
        }
    }

    GmCard(
        title = "Pending Payments",
        contentPadding = false,
        headerAction = nav.linkTo("15.2")?.let { viewAll ->
            { GmButton("View All", onClick = viewAll, variant = ButtonVariant.Ghost, size = ButtonSize.Small) }
        },
    ) {
        pendingInvoices.forEachIndexed { i, p ->
            if (i > 0) GmDivider()
            GmListRow(
                p.customer,
                description = p.invoice,
                meta = p.overdue,
                metaIsError = p.overdueIsLate,
                trailing = { Text(p.due, style = GmType.numeric, color = colors.textPrimary) },
                onClick = nav.linkTo("14.2"),
            )
        }
    }

    GmCard(title = "Recent Activity", contentPadding = false) {
        activity.forEachIndexed { i, a ->
            if (i > 0) GmDivider()
            GmListRow(a.summary, description = a.actor, trailing = { Text(a.time, style = GmType.bodySmall, color = colors.textMuted) })
        }
    }
}

@Composable
private fun EngineerPerformanceTab(period: String) {
    val colors = GmTheme.colors
    GmCard(contentPadding = false) {
        engineers.sortedByDescending { it.completed }.forEachIndexed { i, e ->
            if (i > 0) GmDivider()
            GmListRow(
                e.name,
                description = "Active ${e.active} · Avg. Turnaround ${e.turnaround}",
                meta = "Rework Rate ${e.rework}",
                leading = { GmAvatar(e.name) },
                trailing = {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(e.completed.toString(), style = GmType.numeric, color = colors.textPrimary)
                        Text("Jobs Completed", style = GmType.bodySmall, color = colors.textMuted)
                    }
                },
            )
        }
    }
    Text(
        "Jobs Completed counts Job Cards completed ${period.lowercase()}. Avg. Turnaround runs from work started to work " +
            "marked complete, before QC. Rework Rate is the share of completed Job Cards sent back by QC.",
        style = GmType.bodySmall,
        color = colors.textMuted,
    )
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
