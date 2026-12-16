package com.carvolf.carvolfbms.app.modules.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carvolf.carvolfbms.app.ui.Remote
import com.carvolf.carvolfbms.app.ui.RemotePage
import com.carvolf.carvolfbms.app.ui.Statuses
import com.carvolf.carvolfbms.shared.format.formatAgo
import com.carvolf.carvolfbms.shared.format.formatDate
import com.carvolf.carvolfbms.shared.format.formatMonthShort
import com.carvolf.carvolfbms.app.ui.formatNumber
import com.carvolf.carvolfbms.shared.format.formatOneDecimal
import com.carvolf.carvolfbms.shared.format.plural
import com.carvolf.carvolfbms.shared.api.ActivityRow
import com.carvolf.carvolfbms.shared.api.BranchRef
import com.carvolf.carvolfbms.shared.api.DateRange
import com.carvolf.carvolfbms.shared.api.EngineerRow
import com.carvolf.carvolfbms.shared.api.Headline
import com.carvolf.carvolfbms.shared.api.MonthRevenue
import com.carvolf.carvolfbms.shared.api.Overview
import com.carvolf.carvolfbms.shared.api.OverviewPeriod
import com.carvolf.carvolfbms.shared.api.PendingInvoice
import com.carvolf.carvolfbms.shared.api.RatingSummary
import com.carvolf.carvolfbms.shared.api.StageCount
import com.carvolf.carvolfbms.shared.format.formatRupees
import com.carvolf.carvolfbms.shared.format.formatRework
import com.carvolf.carvolfbms.shared.format.formatTurnaround
import com.carvolf.carvolfbms.shared.format.lakh
import org.koin.compose.viewmodel.koinViewModel
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.NoteAdd
import androidx.compose.material.icons.automirrored.outlined.ShowChart
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import com.carvolf.carvolfbms.app.design.components.ButtonWithIconPadding
import com.carvolf.carvolfbms.app.design.components.OutlinedButton
import androidx.compose.material3.Surface
import com.carvolf.carvolfbms.app.design.components.TextButton
import com.carvolf.carvolfbms.app.design.components.AppScreen
import com.carvolf.carvolfbms.app.design.components.AppTabs
import com.carvolf.carvolfbms.app.design.components.Avatar
import com.carvolf.carvolfbms.app.design.components.AvatarSize
import com.carvolf.carvolfbms.app.design.components.BarChart
import com.carvolf.carvolfbms.app.design.components.ChartSegment
import com.carvolf.carvolfbms.app.design.components.DonutChart
import com.carvolf.carvolfbms.app.design.components.KeyValueRow
import com.carvolf.carvolfbms.app.design.components.Meter
import com.carvolf.carvolfbms.app.design.components.Option
import com.carvolf.carvolfbms.app.design.components.PageSection
import com.carvolf.carvolfbms.app.design.components.ProgressRing
import com.carvolf.carvolfbms.app.design.components.ScreenColumn
import com.carvolf.carvolfbms.app.design.components.ScreenTopBar
import com.carvolf.carvolfbms.app.design.components.SectionCard
import com.carvolf.carvolfbms.app.design.components.SelectField
import com.carvolf.carvolfbms.app.design.components.StatCard
import com.carvolf.carvolfbms.app.design.components.StatGrid
import com.carvolf.carvolfbms.app.design.components.TabItem
import com.carvolf.carvolfbms.app.design.theme.IconSize
import com.carvolf.carvolfbms.app.design.theme.Spacing
import com.carvolf.carvolfbms.app.design.theme.carVolf
import com.carvolf.carvolfbms.app.design.theme.tabular
import com.carvolf.carvolfbms.app.modules.LocalModuleNav
import com.carvolf.carvolfbms.app.modules.linkTo
import com.carvolf.carvolfbms.app.modules.Module
import com.carvolf.carvolfbms.app.modules.ScreenDef

// Design: the web's Overview (/overview) on a phone; 02.2 and 02.3 from CRM Reference / "02 — Dashboard (Mobile)".
// 02.1 reads GET /api/v1/overview when signed in (sample data in the demo); 02.2 and 02.3 are still sample data.
val DashboardModule = Module(
    "02", "Dashboard", Icons.AutoMirrored.Outlined.ShowChart,
    listOf(
        ScreenDef("02.1", "Overview") { DashboardOverviewScreen() },
        ScreenDef("02.2", "Staff Analytics") { StaffAnalyticsScreen() },
        ScreenDef("02.3", "Branch Analytics") { BranchAnalyticsScreen() },
    ),
)

/** Ranked people or branches: rank, avatar, name, a detail line and a star rating. */
private data class Ranked(val name: String, val detail: String, val rating: String)

@Composable
private fun RankedList(title: String, items: List<Ranked>) {
    SectionCard(title = title, contentPadding = false) {
        items.forEachIndexed { i, r ->
            if (i > 0) HorizontalDivider()
            ListItem(
                headlineContent = { Text(r.name) },
                supportingContent = { Text(r.detail) },
                leadingContent = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                        Text("#${i + 1}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Avatar(r.name, size = AvatarSize.Large)
                    }
                },
                trailingContent = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                        Icon(Icons.Outlined.StarOutline, contentDescription = "Rating", tint = MaterialTheme.carVolf.warning, modifier = Modifier.size(IconSize.sm))
                        Text(r.rating, style = MaterialTheme.typography.bodyMedium.tabular(), color = MaterialTheme.colorScheme.onSurface)
                    }
                },
            )
        }
    }
}

/* ---------- 02.1 Overview, as the web's /overview ---------- */

/** The web's Quick Operations, each shown only when its screen is open to this person. */
private val quickOperations = listOf(
    Triple("New Check-In", Icons.Outlined.AddCircleOutline, "06.1"),
    Triple("Add Customer & Vehicle", Icons.Outlined.PersonAdd, "04.1"),
    Triple("Create Estimate", Icons.AutoMirrored.Outlined.NoteAdd, "09.3"),
)

/** "issued this month", "issued in the last 7 days"…, as the web's PERIOD_PHRASE. */
private val PERIOD_PHRASE = mapOf(
    OverviewPeriod.Today to "today",
    OverviewPeriod.Yesterday to "yesterday",
    OverviewPeriod.Last7Days to "in the last 7 days",
    OverviewPeriod.Month to "this month",
    OverviewPeriod.LastMonth to "last month",
    OverviewPeriod.Quarter to "this quarter",
    OverviewPeriod.Year to "this financial year",
)

/** Signed in: the branch's real numbers. In the demo: [sampleOverview]. */
@Composable
private fun DashboardOverviewScreen() {
    val nav = LocalModuleNav.current
    if (nav.live) {
        val viewModel: OverviewViewModel = koinViewModel()
        val period by viewModel.period.collectAsStateWithLifecycle()
        val overview by viewModel.overview.collectAsStateWithLifecycle()
        OverviewPage(nav, period, viewModel::select, overview, onRetry = viewModel::refresh, onRefresh = viewModel::refresh)
    } else {
        var period by rememberSaveable { mutableStateOf(OverviewPeriod.Month) }
        OverviewPage(nav, period, { period = it }, Remote.of(sampleOverview(period)), onRetry = {})
    }
}

@Composable
private fun OverviewPage(
    nav: ModuleNav,
    period: OverviewPeriod,
    onPeriod: (OverviewPeriod) -> Unit,
    overview: Remote<Overview>,
    onRetry: () -> Unit,
    onRefresh: (() -> Unit)? = null,
) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    AppScreen(topBar = {
        AppTabs(listOf(TabItem("Overview"), TabItem("Engineer Performance")), tab, { tab = it })
    }) {
        RemotePage(
            overview,
            onRetry = onRetry,
            onRefresh = onRefresh,
            header = { SelectField(OverviewPeriod.entries.map { Option(it, it.label) }, period, onPeriod, label = null) },
        ) { o ->
            if (tab == 0) OverviewTab(nav, o, period) else EngineerPerformanceTab(o.engineers, period)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OverviewTab(nav: ModuleNav, o: Overview, period: OverviewPeriod) {
    val phrase = PERIOD_PHRASE.getValue(period)
    val h = o.headline
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        StatGrid(content = listOf(
            { m -> StatCard("Total Revenue", formatRupees(h.revenue.value), m, hint = "${plural(h.revenue.invoices, "invoice")} issued $phrase") },
            { m -> StatCard("Active Jobs", formatNumber(h.activeJobs.value), m, hint = "${formatNumber(h.activeJobs.awaitingParts)} awaiting parts") },
            { m -> StatCard("Vehicles in Workshop", formatNumber(h.workshop.value), m, hint = "${formatNumber(h.workshop.ready)} ready for delivery") },
            { m -> StatCard("Pending Payments", formatRupees(h.pending.value), m, hint = "${plural(h.pending.invoices, "invoice")} · ${formatNumber(h.pending.overdue)} overdue") },
        ))
        val r = o.rating
        StatCard(
            "Customer Rating",
            r.garage?.let { "${formatOneDecimal(it)} / 5" } ?: "—",
            Modifier.fillMaxWidth(),
            hint = if (r.count == 0) "No ratings $phrase" else "${plural(r.count, "rating")} $phrase" + (r.service?.let { " · Service ${formatOneDecimal(it)}" } ?: ""),
            icon = Icons.Outlined.StarOutline,
        )
    }

    val operations = quickOperations.filter { nav.canOpen(it.third) }
    if (operations.isNotEmpty()) SectionCard(title = "Quick Operations") {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            operations.forEach { (label, icon, id) ->
                OutlinedButton(onClick = { nav.open(id) }, contentPadding = ButtonWithIconPadding) {
                    Icon(icon, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
                    Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                    Text(label)
                }
            }
        }
    }

    if (o.revenue.isNotEmpty()) SectionCard(title = "Revenue Trend · Last 6 Months") {
        val top = o.revenue.maxBy { it.invoiced }
        BarChart(
            values = o.revenue.map { lakh(it.invoiced) },
            labels = o.revenue.map { formatMonthShort(it.month) },
            contentDescription = "Invoiced by month: highest ${formatRupees(top.invoiced)} in ${formatMonthShort(top.month)}, " +
                "${formatRupees(o.revenue.last().invoiced)} in ${formatMonthShort(o.revenue.last().month)}",
        )
    }

    SectionCard(title = "Workshop Status") {
        val stages = o.headline.workshop.byStage.filter { it.n > 0 }
        if (stages.isEmpty()) {
            Text("No vehicles in the workshop.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            val cv = MaterialTheme.carVolf
            val stageColor = mapOf(
                "checked_in" to cv.neutral, "inspection" to cv.info, "estimate" to cv.warning,
                "in_service" to cv.chart1, "quality_check" to cv.pending, "ready_for_delivery" to cv.success,
            )
            DonutChart(
                segments = stages.map { ChartSegment(Statuses.jobStage.label(it.stage), it.n.toFloat(), stageColor[it.stage], formatNumber(it.n)) },
                contentDescription = "Workshop status: ${plural(h.workshop.value, "vehicle")}. " +
                    stages.joinToString(", ") { "${it.n} ${Statuses.jobStage.label(it.stage).lowercase()}" },
                center = formatNumber(h.workshop.value),
            )
            Surface(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.surfaceVariant) {
                Row(Modifier.fillMaxWidth().padding(Spacing.md)) {
                    KeyValueRow("Vehicles in Workshop", formatNumber(h.workshop.value), Modifier.weight(1f), numeric = true)
                    KeyValueRow("Ready for Delivery", formatNumber(h.workshop.ready), Modifier.weight(1f), numeric = true)
                }
            }
        }
    }

    o.pending?.let { pending ->
        SectionCard(
            title = "Pending Payments",
            contentPadding = false,
            headerAction = nav.linkTo("15.2")?.let { viewAll ->
                { TextButton(onClick = viewAll) { Text("View All") } }
            },
        ) {
            if (pending.isEmpty()) InlineNote("Nothing due at this branch.")
            pending.forEachIndexed { i, p ->
                if (i > 0) HorizontalDivider()
                val meta = if (p.daysOverdue > 0) "${plural(p.daysOverdue, "day")} overdue" else p.dueDate?.let { "Due ${formatDate(it)}" }
                ListItem(
                    headlineContent = { Text(p.customerName) },
                    supportingContent = {
                        Column {
                            p.number?.let { Text(it) }
                            if (meta != null) {
                                Text(
                                    meta,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (p.daysOverdue > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    },
                    trailingContent = { Text(formatRupees(p.due), style = MaterialTheme.typography.bodyMedium.tabular(), color = MaterialTheme.colorScheme.onSurface) },
                )
            }
        }
    }

    o.activity?.let { activity ->
        SectionCard(title = "Recent Activity", contentPadding = false) {
            if (activity.isEmpty()) InlineNote("No activity yet.")
            activity.forEachIndexed { i, a ->
                if (i > 0) HorizontalDivider()
                ListItem(
                    headlineContent = { Text(a.summary) },
                    supportingContent = a.actor?.let { actor -> { Text(actor) } },
                    trailingContent = { Text(formatAgo(a.createdAt), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) },
                )
            }
        }
    }
}

/** A one-line message inside a list card (not EmptyState: the page around it scrolls). */
@Composable
private fun InlineNote(text: String) {
    Text(
        text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.sm),
    )
}

@Composable
private fun EngineerPerformanceTab(engineers: List<EngineerRow>, period: OverviewPeriod) {
    SectionCard(contentPadding = false) {
        if (engineers.isEmpty()) InlineNote("No engineers at this branch yet.")
        engineers.sortedByDescending { it.completed }.forEachIndexed { i, e ->
            if (i > 0) HorizontalDivider()
            ListItem(
                headlineContent = { Text(e.name) },
                supportingContent = {
                    Column {
                        Text("Active ${e.active} · Avg. Turnaround ${formatTurnaround(e.turnaroundMinutes)}")
                        Text("Rework Rate ${formatRework(e.qcFails, e.qcAttempts)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                leadingContent = { Avatar(e.name) },
                trailingContent = {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(formatNumber(e.completed), style = MaterialTheme.typography.bodyMedium.tabular(), color = MaterialTheme.colorScheme.onSurface)
                        Text("Jobs Completed", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
            )
        }
    }
    Text(
        "Jobs Completed counts Job Cards completed ${PERIOD_PHRASE.getValue(period)}. Avg. Turnaround runs from work started to " +
            "work marked complete, before QC. Rework Rate is failed QC attempts out of all QC attempts ${PERIOD_PHRASE.getValue(period)}. " +
            "Active is open job cards now.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/** The demo's numbers, shaped as GET /api/v1/overview answers (paise). */
private fun sampleOverview(period: OverviewPeriod) = Overview(
    period = period.key,
    range = DateRange("2026-12-01", "2027-01-01"),
    branch = BranchRef("demo", "Mumbai Workshop"),
    headline = Headline(
        revenue = Headline.Revenue(124_500_000, 86),
        activeJobs = Headline.ActiveJobs(24, 3),
        workshop = Headline.Workshop(16, 4, listOf(StageCount("checked_in", 5), StageCount("estimate", 3), StageCount("in_service", 4), StageCount("ready_for_delivery", 4))),
        pending = Headline.PendingTotals(42_500_000, 21, 6),
    ),
    rating = RatingSummary(4.3, 4.1, 38),
    revenue = listOf(
        MonthRevenue("2026-07", 98_000_000), MonthRevenue("2026-08", 112_000_000), MonthRevenue("2026-09", 104_000_000),
        MonthRevenue("2026-10", 129_000_000), MonthRevenue("2026-11", 117_000_000), MonthRevenue("2026-12", 124_500_000),
    ),
    engineers = listOf(
        EngineerRow("e1", "Sufiyan Jin", 18, 3, 320.0, 18, 1),
        EngineerRow("e2", "Akram Khan", 15, 2, 365.0, 15, 0),
        EngineerRow("e3", "Rohan Patil", 12, 4, 460.0, 12, 1),
        EngineerRow("e4", "Vikram Singh", 8, 1, 415.0, 8, 1),
    ),
    pending = listOf(
        PendingInvoice("i1", "INV-2026-0311", "Rahul Sharma", "2026-11-26", 12, 1_322_200),
        PendingInvoice("i2", "INV-2026-0307", "Priya Nair", "2026-12-14", 0, 845_000),
        PendingInvoice("i3", "INV-2026-0298", "Amit Verma", "2026-11-07", 31, 1_850_000),
    ),
    activity = listOf(
        ActivityRow("a1", "Neha Gupta", "Checked in MH02-BK-4521 for periodic service", "2026-12-08T04:50:00Z"),
        ActivityRow("a2", "Akram Khan", "Job card JC-0418 marked complete", "2026-12-08T04:18:00Z"),
        ActivityRow("a3", "Neha Gupta", "Payment of ₹13,222 received for INV-2026-0311", "2026-12-08T04:00:00Z"),
    ),
)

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
    AppScreen(topBar = { ScreenTopBar("Staff Analytics", onBack = nav::back) }) {
        ScreenColumn {
            PageSection("Staff Efficiency", description = "Active output and diagnostic turnaround ratings") {
                StatGrid(content = listOf(
                    { m -> StatCard("Engineers on Floor", "12 Active", m, icon = Icons.Outlined.Group) },
                    { m -> StatCard("Avg. Completed / Day", "4.2 Jobs", m, icon = Icons.Outlined.Build) },
                    { m -> StatCard("On-Time Turnaround", "89.6%", m, icon = Icons.Outlined.Schedule) },
                ))
            }
            SectionCard(title = "Turnaround Rates by Technician") {
                turnaround.forEach { (name, f) -> Meter(name, "${(f * 100).toInt()}%", f) }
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
    AppScreen(topBar = { ScreenTopBar("Branch Analytics", onBack = nav::back) }) {
        ScreenColumn {
            PageSection("Comparative Performance", description = "Revenue and service output metrics across 5 branches") {
                SectionCard(title = "Monthly Revenue Comparison") {
                    Meter("Jaipur Branch", "₹24.50L", 1f)
                    Meter("Mumbai Branch", "₹18.20L", 0.74f)
                    Meter("Delhi Branch", "₹14.20L", 0.58f)
                }
            }
            SectionCard(title = "Hub Utilization Capacity") {
                Row(Modifier.fillMaxWidth()) {
                    utilization.forEach { (label, f) ->
                        val percent = "${(f * 100).toInt()}%"
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                            ProgressRing(f, contentDescription = "$label $percent", label = percent)
                            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
            RankedList("Performance Index", branches)
        }
    }
}
