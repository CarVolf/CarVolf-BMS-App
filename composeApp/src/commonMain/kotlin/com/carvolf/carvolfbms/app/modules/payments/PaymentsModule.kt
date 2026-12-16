package com.carvolf.carvolfbms.app.modules.payments

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carvolf.carvolfbms.app.ui.Remote
import com.carvolf.carvolfbms.app.ui.RemotePage
import com.carvolf.carvolfbms.shared.format.formatDate
import com.carvolf.carvolfbms.app.ui.formatDateTime
import com.carvolf.carvolfbms.shared.format.formatMonthShort
import com.carvolf.carvolfbms.app.ui.formatNumber
import com.carvolf.carvolfbms.shared.format.formatOneDecimal
import com.carvolf.carvolfbms.shared.format.plural
import com.carvolf.carvolfbms.shared.api.AgeBucket
import com.carvolf.carvolfbms.shared.api.AgeingBucket
import com.carvolf.carvolfbms.shared.api.AmountCount
import com.carvolf.carvolfbms.shared.api.DateRange
import com.carvolf.carvolfbms.shared.api.MethodAmount
import com.carvolf.carvolfbms.shared.api.MonthAmount
import com.carvolf.carvolfbms.shared.api.OutstandingPage
import com.carvolf.carvolfbms.shared.api.OutstandingRow
import com.carvolf.carvolfbms.shared.api.PaymentsOverview
import com.carvolf.carvolfbms.shared.api.PaymentsPeriod
import com.carvolf.carvolfbms.shared.api.ReceiptRow
import com.carvolf.carvolfbms.shared.format.formatRupees
import com.carvolf.carvolfbms.shared.format.lakh
import org.koin.compose.viewmodel.koinViewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CurrencyRupee
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import com.carvolf.carvolfbms.app.design.components.ButtonWithIconPadding
import com.carvolf.carvolfbms.app.design.components.OutlinedButton
import androidx.compose.material3.Text
import com.carvolf.carvolfbms.app.design.components.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import com.carvolf.carvolfbms.app.design.components.AppScreen
import com.carvolf.carvolfbms.app.design.components.AppTabs
import com.carvolf.carvolfbms.app.design.components.BarChart
import com.carvolf.carvolfbms.app.design.components.Option
import com.carvolf.carvolfbms.app.design.components.ScreenTopBar
import com.carvolf.carvolfbms.app.design.components.SectionCard
import com.carvolf.carvolfbms.app.design.components.SelectField
import com.carvolf.carvolfbms.app.design.components.StatCard
import com.carvolf.carvolfbms.app.design.components.StatGrid
import com.carvolf.carvolfbms.app.design.components.TabItem
import com.carvolf.carvolfbms.app.design.theme.IconSize
import com.carvolf.carvolfbms.app.design.theme.Spacing
import com.carvolf.carvolfbms.app.design.theme.tabular
import com.carvolf.carvolfbms.app.modules.LocalModuleNav
import com.carvolf.carvolfbms.app.modules.Module
import com.carvolf.carvolfbms.app.modules.ModuleNav
import com.carvolf.carvolfbms.app.modules.ScreenDef
import com.carvolf.carvolfbms.app.modules.backAction
import com.carvolf.carvolfbms.app.modules.linkTo

// Design: the web's Payments & Outstanding (/payments, /payments/outstanding) on a phone: the same tabs, cards and
// wording, with the web's tables as rows. The Invoices tab waits for the billing module, as the web hides a tab the
// person can't open. Reads GET /api/v1/payments and /payments/outstanding when signed in; sample data in the demo.
val PaymentsModule = Module(
    "15", "Payments", Icons.Outlined.Payments,
    listOf(
        ScreenDef("15.1", "Payments") { PaymentsScreen(initialTab = 0) },
        ScreenDef("15.2", "Outstandings") { PaymentsScreen(initialTab = 1) },
    ),
)

private const val TITLE = "Payments & Outstanding"

/** Payment methods as the web labels them. */
private val METHOD_LABELS = mapOf("cash" to "Cash", "upi" to "UPI", "card" to "Card", "bank_transfer" to "Bank Transfer", "cheque" to "Cheque")
private fun methodLabel(key: String) = METHOD_LABELS[key] ?: key.replace('_', ' ').replaceFirstChar { it.uppercase() }

/** Both tabs in one screen, so switching keeps the header; [initialTab] lets 15.2 open on Outstandings. */
@Composable
private fun PaymentsScreen(initialTab: Int) {
    val nav = LocalModuleNav.current
    var tab by rememberSaveable { mutableIntStateOf(initialTab) }
    AppScreen(topBar = {
        Column {
            ScreenTopBar(
                TITLE,
                subtitle = if (tab == 0) "Money received, by period and method." else "Unpaid invoices by age.",
                onBack = nav.backAction,
            )
            AppTabs(listOf(TabItem("Payments"), TabItem("Outstandings")), tab, { tab = it })
        }
    }) {
        if (nav.live) {
            val viewModel: PaymentsViewModel = koinViewModel()
            if (tab == 0) {
                val period by viewModel.period.collectAsStateWithLifecycle()
                val payments by viewModel.payments.collectAsStateWithLifecycle()
                PaymentsTab(period, viewModel::selectPeriod, payments, onRetry = viewModel::refreshPayments, onRefresh = viewModel::refreshPayments)
            } else {
                val age by viewModel.age.collectAsStateWithLifecycle()
                val outstanding by viewModel.outstanding.collectAsStateWithLifecycle()
                OutstandingsTab(nav, age, viewModel::selectAge, outstanding, onRetry = viewModel::refreshOutstanding, onRefresh = viewModel::refreshOutstanding)
            }
        } else if (tab == 0) {
            var period by rememberSaveable { mutableStateOf(PaymentsPeriod.Month) }
            PaymentsTab(period, { period = it }, Remote.of(samplePayments), onRetry = {})
        } else {
            var age by rememberSaveable { mutableStateOf<AgeBucket?>(null) }
            val page = sampleOutstanding.copy(rows = sampleOutstanding.rows.filter { age == null || it.bucket == age!!.key })
            OutstandingsTab(nav, age, { age = it }, Remote.of(page), onRetry = {})
        }
    }
}

/* ---------- Payments: money received ---------- */

@Composable
private fun PaymentsTab(
    period: PaymentsPeriod,
    onPeriod: (PaymentsPeriod) -> Unit,
    payments: Remote<PaymentsOverview>,
    onRetry: () -> Unit,
    onRefresh: (() -> Unit)? = null,
) {
    val colorScheme = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    RemotePage(payments, onRetry = onRetry, onRefresh = onRefresh) { p ->
        StatGrid(content = listOf(
            { m -> StatCard("Total Collected", formatRupees(p.collected.value), m, hint = "${period.label} · ${plural(p.collected.n, "receipt")}") },
            { m -> StatCard("Today", formatRupees(p.today.value), m, hint = plural(p.today.n, "receipt")) },
            { m -> StatCard("Collection Rate", p.rate?.let { "${formatOneDecimal(it)}%" } ?: "—", m, hint = "Paid share of ${formatRupees(p.issuedValue)} issued") },
            { m -> StatCard("Pending Dues", formatRupees(p.pending.value), m, hint = plural(p.pending.n, "invoice")) },
        ))
        SelectField(PaymentsPeriod.entries.map { Option(it, it.label) }, period, onPeriod, label = null)

        if (p.trend.isNotEmpty()) SectionCard(title = "Collected by Month") {
            val top = p.trend.maxBy { it.value }
            BarChart(
                values = p.trend.map { lakh(it.value) },
                labels = p.trend.map { formatMonthShort(it.month) },
                contentDescription = "Collected by month: highest ${formatRupees(top.value)} in ${formatMonthShort(top.month)}, " +
                    "${formatRupees(p.trend.last().value)} in ${formatMonthShort(p.trend.last().month)}",
            )
        }

        SectionCard(title = "By Method") {
            val total = p.methods.sumOf { it.value }
            if (p.methods.isEmpty()) Text("No payments received ${period.label.lowercase()}.", style = typography.bodyMedium, color = colorScheme.onSurfaceVariant)
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                p.methods.forEach { m ->
                    val share = if (total > 0) m.value.toFloat() / total else 0f
                    val percent = kotlin.math.round(share * 100).toInt()
                    Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text("${methodLabel(m.method)} · ${plural(m.n, "receipt")}", style = typography.bodySmall, color = colorScheme.onSurface, modifier = Modifier.weight(1f))
                            Text("${formatRupees(m.value)} · $percent%", style = typography.bodySmall.tabular(), color = colorScheme.onSurface)
                        }
                        val description = "${methodLabel(m.method)}: $percent% of collections"
                        LinearProgressIndicator(
                            progress = { share },
                            modifier = Modifier.fillMaxWidth().semantics { contentDescription = description },
                        )
                    }
                }
            }
        }

        SectionCard(title = "Recent Transactions", contentPadding = false) {
            if (p.recent.isEmpty()) {
                Text(
                    "No payments yet.", style = typography.bodyMedium, color = colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.sm),
                )
            }
            p.recent.forEachIndexed { i, r ->
                if (i > 0) HorizontalDivider()
                ListItem(
                    headlineContent = { Text(r.customerName, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    supportingContent = {
                        Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                            Text(
                                listOfNotNull(r.receiptNumber, r.invoices.joinToString(", ").ifBlank { null }).joinToString(" · "),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                listOfNotNull(methodLabel(r.method), formatDateTime(r.receivedAt)).joinToString(" · "),
                                style = typography.bodySmall,
                                color = colorScheme.onSurfaceVariant,
                                maxLines = 2,
                            )
                        }
                    },
                    trailingContent = { Text(formatRupees(r.amount), style = typography.bodyMedium.tabular(), color = colorScheme.onSurface) },
                )
            }
        }
    }
}

/* ---------- Outstandings: unpaid invoices by age ---------- */

@Composable
private fun OutstandingsTab(
    nav: ModuleNav,
    age: AgeBucket?,
    onAge: (AgeBucket?) -> Unit,
    outstanding: Remote<OutstandingPage>,
    onRetry: () -> Unit,
    onRefresh: (() -> Unit)? = null,
) {
    val colorScheme = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val ageSelect: @Composable () -> Unit = {
        SelectField(
            listOf(Option<AgeBucket?>(null, "Ageing: All")) + AgeBucket.entries.map { Option<AgeBucket?>(it, it.label) },
            age,
            onAge,
            label = null,
        )
    }
    RemotePage(outstanding, onRetry = onRetry, onRefresh = onRefresh, header = { if (outstanding.data == null) ageSelect() }) { page ->
        val buckets = page.ageing.associateBy { it.bucket }
        StatGrid(content = AgeBucket.entries.map { b ->
            { m: Modifier ->
                val v = buckets[b.key]
                StatCard(
                    b.label,
                    formatRupees(v?.value ?: 0),
                    m,
                    hint = plural(v?.n ?: 0, "invoice") + if (b == AgeBucket.Upto30) ", incl. not yet due" else " past due",
                )
            }
        })
        ageSelect()

        // Inline, not EmptyState: that one is a full-height list and can't sit in this scrolling page.
        if (page.rows.isEmpty()) {
            SectionCard {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    Icon(Icons.Outlined.AccountBalanceWallet, contentDescription = null, tint = colorScheme.onSurfaceVariant, modifier = Modifier.size(IconSize.lg))
                    Text(if (age == null) "Nothing outstanding" else "Nothing in ${age.label}", style = typography.labelLarge, color = colorScheme.onSurface)
                    Text(
                        if (age == null) "Every issued invoice at this branch is paid." else "Choose another age, or Ageing: All.",
                        style = typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else page.rows.forEach { d ->
            val collect = nav.linkTo("14.2")
            val overdue = d.daysOverdue > 0
            // The row brings its own 16dp inset, so the card adds none around it.
            SectionCard(
                compact = true,
                onClick = collect,
                contentPadding = false,
                footer = {
                    Spacer(Modifier.weight(1f))
                    if (collect != null) {
                        OutlinedButton(onClick = collect, contentPadding = ButtonWithIconPadding) {
                            Icon(Icons.Outlined.CurrencyRupee, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
                            Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                            Text("Collect")
                        }
                    }
                    TextButton(onClick = {}, enabled = false, contentPadding = ButtonDefaults.TextButtonWithIconContentPadding) {
                        Icon(Icons.Outlined.NotificationsActive, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
                        Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                        Text("Remind")
                    }
                },
            ) {
                val due = d.dueDate?.let { " · Due ${formatDate(it)}" } ?: ""
                val description = listOfNotNull(d.vehicle, d.registrationNo).joinToString(" · ").ifBlank { null }
                val meta = listOfNotNull(d.number).joinToString("") + (if (d.number != null) " · " else "") +
                    (if (overdue) "${plural(d.daysOverdue, "day")} overdue$due" else "Not due$due") +
                    if (d.payLater) " · Pay Later" else ""
                ListItem(
                    headlineContent = { Text(d.customerName, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    supportingContent = {
                        Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                            if (description != null) Text(description, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                meta,
                                style = typography.bodySmall,
                                color = if (overdue) colorScheme.error else colorScheme.onSurfaceVariant,
                                maxLines = 2,
                            )
                        }
                    },
                    trailingContent = { Text(formatRupees(d.due), style = typography.bodyMedium.tabular(), color = colorScheme.onSurface) },
                )
            }
        }
        if (page.total > page.rows.size) {
            Text("Showing ${page.rows.size} of ${formatNumber(page.total)}, oldest due first. The web lists them all.", style = typography.bodySmall, color = colorScheme.onSurfaceVariant)
        }

        Text(
            "WhatsApp reminders arrive in a later release. Ageing counts days past each invoice's due date.",
            style = typography.bodySmall,
            color = colorScheme.onSurfaceVariant,
        )
    }
}

/* ---------- The demo's numbers, shaped as the API answers (paise) ---------- */

private val samplePayments = PaymentsOverview(
    period = "month",
    range = DateRange("2026-12-01", "2027-01-01"),
    collected = AmountCount(82_000_000, 112),
    today = AmountCount(1_322_200, 1),
    rate = 66.0,
    issuedValue = 124_500_000,
    pending = AmountCount(42_500_000, 21),
    trend = listOf(
        MonthAmount("2026-07", 81_000_000), MonthAmount("2026-08", 94_000_000), MonthAmount("2026-09", 88_000_000),
        MonthAmount("2026-10", 110_000_000), MonthAmount("2026-11", 102_000_000), MonthAmount("2026-12", 82_000_000),
    ),
    methods = listOf(
        MethodAmount("upi", 49_200_000, 64), MethodAmount("cash", 16_400_000, 31),
        MethodAmount("card", 11_500_000, 14), MethodAmount("bank_transfer", 4_900_000, 3),
    ),
    recent = listOf(
        ReceiptRow("r1", "RCP-2026-0142", "upi", 1_322_200, "2026-12-08T05:12:00Z", "Rahul Sharma", listOf("INV-2026-0311")),
        ReceiptRow("r2", "RCP-2026-0141", "cash", 489_000, "2026-12-07T12:45:00Z", "Amit Sharma", listOf("INV-2026-0309")),
        ReceiptRow("r3", "RCP-2026-0140", "card", 2_185_000, "2026-12-07T07:33:00Z", "Priya Nair", listOf("INV-2026-0301", "INV-2026-0304")),
    ),
)

private val sampleOutstanding = OutstandingPage(
    rows = listOf(
        OutstandingRow("o1", "INV-2026-0256", "Rahul Sharma", "BMW M5", "RJ14-UF-9666", "2026-10-08", 61, "61-90", 1_245_000, 0, 1_245_000),
        OutstandingRow("o2", "INV-2026-0298", "Amit Verma", "Hyundai Creta", "MH02-BK-4521", "2026-11-07", 31, "31-60", 1_850_000, 0, 1_850_000, payLater = true),
        OutstandingRow("o3", "INV-2026-0307", "Priya Nair", "Maruti Swift", null, "2026-12-14", 0, "0-30", 845_000, 0, 845_000),
    ),
    total = 3,
    ageing = listOf(
        AgeingBucket("0-30", 13_200_000, 9), AgeingBucket("31-60", 14_850_000, 6),
        AgeingBucket("61-90", 9_620_000, 4), AgeingBucket("90+", 4_830_000, 2),
    ),
)
