package com.carvolf.carvolfbms.app.modules.payments

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.input.rememberTextFieldState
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
import com.carvolf.carvolfbms.app.ghostm.components.GmSearchField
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
// person can't open. Sample data until the payments API exists.
val PaymentsModule = Module(
    "15", "Payments", GmIcons.Banknote,
    listOf(
        ScreenDef("15.1", "Payments") { PaymentsScreen(initialTab = 0) },
        ScreenDef("15.2", "Outstandings") { PaymentsScreen(initialTab = 1) },
    ),
)

private const val TITLE = "Payments & Outstanding"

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
        if (tab == 0) PaymentsTab() else OutstandingsTab(nav)
    }
}

/* ---------- Payments: money received ---------- */

private val PERIODS = listOf("This Month", "Last Month", "This Financial Year")

private val collectedByMonth = listOf("Jul" to 8.1f, "Aug" to 9.4f, "Sep" to 8.8f, "Oct" to 11.0f, "Nov" to 10.2f, "Dec" to 8.2f)

private data class MethodShare(val method: String, val receipts: Int, val amount: String, val share: Float)

private val byMethod = listOf(
    MethodShare("UPI", 64, "₹4,92,000", 0.60f),
    MethodShare("Cash", 31, "₹1,64,000", 0.20f),
    MethodShare("Card", 14, "₹1,15,000", 0.14f),
    MethodShare("Bank Transfer", 3, "₹49,000", 0.06f),
)

private data class Receipt(val receipt: String, val customer: String, val invoices: String, val method: String, val reference: String?, val received: String, val amount: String)

private val receipts = listOf(
    Receipt("RCP-2026-0142", "Rahul Sharma", "INV-2026-0311", "UPI", "UTR 6021 8841 2290", "8 Dec 2026, 10:42 am", "₹13,222"),
    Receipt("RCP-2026-0141", "Amit Sharma", "INV-2026-0309", "Cash", null, "7 Dec 2026, 6:15 pm", "₹4,890"),
    Receipt("RCP-2026-0140", "Priya Nair", "INV-2026-0301, INV-2026-0304", "Card", "Visa ending 4417", "7 Dec 2026, 1:03 pm", "₹21,850"),
)

@Composable
private fun PaymentsTab() {
    val colors = GmTheme.colors
    var period by rememberSaveable { mutableStateOf(PERIODS.first()) }
    GmPageColumn {
        GmStatGrid(content = listOf(
            { m -> GmStatCard("Total Collected", "₹8,20,000", m, hint = "$period · 112 receipts") },
            { m -> GmStatCard("Today", "₹13,222", m, hint = "1 receipt") },
            { m -> GmStatCard("Collection Rate", "66%", m, hint = "Paid share of ₹12,45,000 issued this month") },
            { m -> GmStatCard("Pending Dues", "₹4,25,000", m, hint = "21 invoices") },
        ))
        GmSelectField(PERIODS.map { GmOption(it, it) }, period, { period = it }, label = null)

        GmCard(title = "Collected by Month") {
            GmBarChart(
                values = collectedByMonth.map { it.second },
                labels = collectedByMonth.map { it.first },
                contentDescription = "Collected by month, July to December: highest ₹11 lakh in October, ₹8.2 lakh this month",
            )
        }

        GmCard(title = "By Method") {
            Column(verticalArrangement = Arrangement.spacedBy(GmSpacing.md)) {
                byMethod.forEach { m ->
                    Column(verticalArrangement = Arrangement.spacedBy(GmSpacing.xs)) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text("${m.method} · ${m.receipts} receipts", style = GmType.bodySmall, color = colors.textSecondary, modifier = Modifier.weight(1f))
                            Text("${m.amount} · ${(m.share * 100).toInt()}%", style = GmType.bodySmall.copy(fontFeatureSettings = "tnum"), color = colors.textPrimary)
                        }
                        GmProgressBar(m.share, contentDescription = "${m.method}: ${(m.share * 100).toInt()}% of collections")
                    }
                }
            }
        }

        GmCard(title = "Recent Transactions", contentPadding = false) {
            receipts.forEachIndexed { i, r ->
                if (i > 0) GmDivider()
                GmListRow(
                    r.customer,
                    description = "${r.receipt} · ${r.invoices}",
                    meta = listOfNotNull(r.method, r.reference, r.received).joinToString(" · "),
                    trailing = { Text(r.amount, style = GmType.numeric, color = colors.textPrimary) },
                )
            }
        }
    }
}

/* ---------- Outstandings: unpaid invoices by age ---------- */

private val AGEING = listOf("All", "0–30 Days", "31–60 Days", "61–90 Days", "90+ Days")

private data class Due(val customer: String, val vehicle: String, val invoice: String, val due: String, val daysOverdue: Int?, val payLater: Boolean, val amount: String) {
    val ageing: String get() = when (val d = daysOverdue ?: 0) {
        in 0..30 -> AGEING[1]
        in 31..60 -> AGEING[2]
        in 61..90 -> AGEING[3]
        else -> if (d > 90) AGEING[4] else AGEING[1]
    }
}

private val dues = listOf(
    Due("Rahul Sharma", "BMW M5 · RJ14-UF-9666", "INV-2026-0256", "8 Oct 2026", 61, false, "₹12,450"),
    Due("Amit Verma", "Hyundai Creta · MH02-BK-4521", "INV-2026-0298", "7 Nov 2026", 31, true, "₹18,500"),
    Due("Priya Nair", "+91 98201 44120", "INV-2026-0307", "14 Dec 2026", null, false, "₹8,450"),
)

@Composable
private fun OutstandingsTab(nav: ModuleNav) {
    val colors = GmTheme.colors
    var ageing by rememberSaveable { mutableStateOf(AGEING.first()) }
    val search = rememberTextFieldState()
    val query = search.text.toString().trim()
    val shown = dues.filter {
        (ageing == AGEING.first() || it.ageing == ageing) &&
            (query.isEmpty() || listOf(it.customer, it.vehicle, it.invoice).any { f -> f.contains(query, ignoreCase = true) })
    }
    GmPageColumn {
        GmStatGrid(content = listOf(
            { m -> GmStatCard("0–30 Days", "₹1,32,000", m, hint = "9 invoices, incl. not yet due") },
            { m -> GmStatCard("31–60 Days", "₹1,48,500", m, hint = "6 invoices past due") },
            { m -> GmStatCard("61–90 Days", "₹96,200", m, hint = "4 invoices past due") },
            { m -> GmStatCard("90+ Days", "₹48,300", m, hint = "2 invoices past due") },
        ))
        GmSelectField(AGEING.map { GmOption(it, if (it == "All") "Ageing: All" else it) }, ageing, { ageing = it }, label = null)
        GmSearchField(search, "Invoice no., customer, mobile or registration")

        // Inline, not GmEmptyState: that one is a full-height list and can't sit in this scrolling page.
        if (shown.isEmpty()) {
            GmCard {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                    Icon(GmIcons.Wallet, contentDescription = null, tint = colors.textMuted, modifier = Modifier.size(GmIconSize.xl))
                    Text(if (dues.isEmpty()) "Nothing outstanding" else "No dues match", style = GmType.label, color = colors.textPrimary)
                    Text(
                        if (dues.isEmpty()) "Every issued invoice at this branch is paid." else "Try another search, or clear the filters.",
                        style = GmType.bodySmall,
                        color = colors.textMuted,
                    )
                }
            }
        } else shown.forEach { d ->
            val collect = nav.linkTo("14.2")
            GmCard(
                compact = true,
                onClick = collect,
                footer = {
                    Spacer(Modifier.weight(1f))
                    if (collect != null) GmButton("Collect", onClick = collect, variant = ButtonVariant.Outline, size = ButtonSize.Small, leadingIcon = GmIcons.IndianRupee)
                    GmButton("Remind", onClick = {}, variant = ButtonVariant.Ghost, size = ButtonSize.Small, leadingIcon = GmIcons.BellRing, enabled = false)
                },
            ) {
                GmListRow(
                    d.customer,
                    description = d.vehicle,
                    meta = "${d.invoice} · " + (if (d.daysOverdue == null) "Not due · Due ${d.due}" else "${d.daysOverdue} days overdue · Due ${d.due}") +
                        if (d.payLater) " · Pay Later" else "",
                    metaIsError = d.daysOverdue != null,
                    trailing = { Text(d.amount, style = GmType.numeric, color = colors.textPrimary) },
                )
            }
        }

        Text(
            "WhatsApp reminders arrive in a later release. Ageing counts days past each invoice's due date.",
            style = GmType.bodySmall,
            color = colors.textMuted,
        )
    }
}
