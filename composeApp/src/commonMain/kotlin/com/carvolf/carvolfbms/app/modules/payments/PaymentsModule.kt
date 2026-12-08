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
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.carvolf.carvolfbms.app.ghostm.GmIcons
import com.carvolf.carvolfbms.app.ghostm.GmTheme
import com.carvolf.carvolfbms.app.ghostm.components.ButtonSize
import com.carvolf.carvolfbms.app.ghostm.components.ButtonVariant
import com.carvolf.carvolfbms.app.ghostm.components.GmBarChart
import com.carvolf.carvolfbms.app.ghostm.components.GmButton
import com.carvolf.carvolfbms.app.ghostm.components.GmCard
import com.carvolf.carvolfbms.app.ghostm.components.GmDivider
import com.carvolf.carvolfbms.app.ghostm.components.GmListRow
import com.carvolf.carvolfbms.app.ghostm.components.GmOption
import com.carvolf.carvolfbms.app.ghostm.components.GmPage
import com.carvolf.carvolfbms.app.ghostm.components.GmPageColumn
import com.carvolf.carvolfbms.app.ghostm.components.GmProgressBar
import com.carvolf.carvolfbms.app.ghostm.components.GmSelectField
import com.carvolf.carvolfbms.app.ghostm.components.GmStatCard
import com.carvolf.carvolfbms.app.ghostm.components.GmStatGrid
import com.carvolf.carvolfbms.app.ghostm.components.GmTab
import com.carvolf.carvolfbms.app.ghostm.components.GmTabs
import com.carvolf.carvolfbms.app.ghostm.components.GmTopBar
import com.carvolf.carvolfbms.app.ghostm.tokens.GmIconSize
import com.carvolf.carvolfbms.app.ghostm.tokens.GmSpacing
import com.carvolf.carvolfbms.app.ghostm.tokens.GmType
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
    "15", "Payments", GmIcons.Banknote,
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
    GmPage(topBar = {
        Column {
            GmTopBar(
                TITLE,
                subtitle = if (tab == 0) "Money received, by period and method." else "Unpaid invoices by age.",
                onBack = nav.backAction,
                divider = false,
            )
            GmTabs(listOf(GmTab("Payments"), GmTab("Outstandings")), tab, { tab = it })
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
    val colors = GmTheme.colors
    RemotePage(payments, onRetry = onRetry, onRefresh = onRefresh) { p ->
        GmStatGrid(content = listOf(
            { m -> GmStatCard("Total Collected", formatRupees(p.collected.value), m, hint = "${period.label} · ${plural(p.collected.n, "receipt")}") },
            { m -> GmStatCard("Today", formatRupees(p.today.value), m, hint = plural(p.today.n, "receipt")) },
            { m -> GmStatCard("Collection Rate", p.rate?.let { "${formatOneDecimal(it)}%" } ?: "—", m, hint = "Paid share of ${formatRupees(p.issuedValue)} issued") },
            { m -> GmStatCard("Pending Dues", formatRupees(p.pending.value), m, hint = plural(p.pending.n, "invoice")) },
        ))
        GmSelectField(PaymentsPeriod.entries.map { GmOption(it, it.label) }, period, onPeriod, label = null)

        if (p.trend.isNotEmpty()) GmCard(title = "Collected by Month") {
            val top = p.trend.maxBy { it.value }
            GmBarChart(
                values = p.trend.map { lakh(it.value) },
                labels = p.trend.map { formatMonthShort(it.month) },
                contentDescription = "Collected by month: highest ${formatRupees(top.value)} in ${formatMonthShort(top.month)}, " +
                    "${formatRupees(p.trend.last().value)} in ${formatMonthShort(p.trend.last().month)}",
            )
        }

        GmCard(title = "By Method") {
            val total = p.methods.sumOf { it.value }
            if (p.methods.isEmpty()) Text("No payments received ${period.label.lowercase()}.", style = GmType.body, color = colors.textMuted)
            Column(verticalArrangement = Arrangement.spacedBy(GmSpacing.md)) {
                p.methods.forEach { m ->
                    val share = if (total > 0) m.value.toFloat() / total else 0f
                    val percent = kotlin.math.round(share * 100).toInt()
                    Column(verticalArrangement = Arrangement.spacedBy(GmSpacing.xs)) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text("${methodLabel(m.method)} · ${plural(m.n, "receipt")}", style = GmType.bodySmall, color = colors.textSecondary, modifier = Modifier.weight(1f))
                            Text("${formatRupees(m.value)} · $percent%", style = GmType.bodySmall.copy(fontFeatureSettings = "tnum"), color = colors.textPrimary)
                        }
                        GmProgressBar(share, contentDescription = "${methodLabel(m.method)}: $percent% of collections")
                    }
                }
            }
        }

        GmCard(title = "Recent Transactions", contentPadding = false) {
            if (p.recent.isEmpty()) {
                Text(
                    "No payments yet.", style = GmType.body, color = colors.textMuted,
                    modifier = Modifier.padding(horizontal = GmSpacing.rowHorizontal, vertical = GmSpacing.rowVertical),
                )
            }
            p.recent.forEachIndexed { i, r ->
                if (i > 0) GmDivider()
                GmListRow(
                    r.customerName,
                    description = listOfNotNull(r.receiptNumber, r.invoices.joinToString(", ").ifBlank { null }).joinToString(" · "),
                    meta = listOfNotNull(methodLabel(r.method), formatDateTime(r.receivedAt)).joinToString(" · "),
                    trailing = { Text(formatRupees(r.amount), style = GmType.numeric, color = colors.textPrimary) },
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
    val colors = GmTheme.colors
    val ageSelect: @Composable () -> Unit = {
        GmSelectField(
            listOf(GmOption<AgeBucket?>(null, "Ageing: All")) + AgeBucket.entries.map { GmOption<AgeBucket?>(it, it.label) },
            age,
            onAge,
            label = null,
        )
    }
    RemotePage(outstanding, onRetry = onRetry, onRefresh = onRefresh, header = { if (outstanding.data == null) ageSelect() }) { page ->
        val buckets = page.ageing.associateBy { it.bucket }
        GmStatGrid(content = AgeBucket.entries.map { b ->
            { m: Modifier ->
                val v = buckets[b.key]
                GmStatCard(
                    b.label,
                    formatRupees(v?.value ?: 0),
                    m,
                    hint = plural(v?.n ?: 0, "invoice") + if (b == AgeBucket.Upto30) ", incl. not yet due" else " past due",
                )
            }
        })
        ageSelect()

        // Inline, not GmEmptyState: that one is a full-height list and can't sit in this scrolling page.
        if (page.rows.isEmpty()) {
            GmCard {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                    Icon(GmIcons.Wallet, contentDescription = null, tint = colors.textMuted, modifier = Modifier.size(GmIconSize.xl))
                    Text(if (age == null) "Nothing outstanding" else "Nothing in ${age.label}", style = GmType.label, color = colors.textPrimary)
                    Text(
                        if (age == null) "Every issued invoice at this branch is paid." else "Choose another age, or Ageing: All.",
                        style = GmType.bodySmall,
                        color = colors.textMuted,
                    )
                }
            }
        } else page.rows.forEach { d ->
            val collect = nav.linkTo("14.2")
            val overdue = d.daysOverdue > 0
            GmCard(
                compact = true,
                onClick = collect,
                footer = {
                    Spacer(Modifier.weight(1f))
                    if (collect != null) GmButton("Collect", onClick = collect, variant = ButtonVariant.Outline, size = ButtonSize.Small, leadingIcon = GmIcons.IndianRupee)
                    GmButton("Remind", onClick = {}, variant = ButtonVariant.Ghost, size = ButtonSize.Small, leadingIcon = GmIcons.BellRing, enabled = false)
                },
            ) {
                val due = d.dueDate?.let { " · Due ${formatDate(it)}" } ?: ""
                GmListRow(
                    d.customerName,
                    description = listOfNotNull(d.vehicle, d.registrationNo).joinToString(" · ").ifBlank { null },
                    meta = listOfNotNull(d.number).joinToString("") + (if (d.number != null) " · " else "") +
                        (if (overdue) "${plural(d.daysOverdue, "day")} overdue$due" else "Not due$due") +
                        if (d.payLater) " · Pay Later" else "",
                    metaIsError = overdue,
                    trailing = { Text(formatRupees(d.due), style = GmType.numeric, color = colors.textPrimary) },
                )
            }
        }
        if (page.total > page.rows.size) {
            Text("Showing ${page.rows.size} of ${formatNumber(page.total)}, oldest due first. The web lists them all.", style = GmType.bodySmall, color = colors.textMuted)
        }

        Text(
            "WhatsApp reminders arrive in a later release. Ageing counts days past each invoice's due date.",
            style = GmType.bodySmall,
            color = colors.textMuted,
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
