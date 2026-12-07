package com.carvolf.carvolfbms.app.modules.payments

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.carvolf.carvolfbms.app.ghostm.GmIcons
import com.carvolf.carvolfbms.app.ghostm.GmTheme
import com.carvolf.carvolfbms.app.ghostm.components.ButtonSize
import com.carvolf.carvolfbms.app.ghostm.components.ButtonVariant
import com.carvolf.carvolfbms.app.ghostm.components.GmButton
import com.carvolf.carvolfbms.app.ghostm.components.GmCard
import com.carvolf.carvolfbms.app.ghostm.components.GmDivider
import com.carvolf.carvolfbms.app.ghostm.components.GmIconButton
import com.carvolf.carvolfbms.app.ghostm.components.GmListRow
import com.carvolf.carvolfbms.app.ghostm.components.GmPage
import com.carvolf.carvolfbms.app.ghostm.components.GmPageColumn
import com.carvolf.carvolfbms.app.ghostm.components.GmStatCard
import com.carvolf.carvolfbms.app.ghostm.components.GmStatGrid
import com.carvolf.carvolfbms.app.ghostm.components.GmTopBar
import com.carvolf.carvolfbms.app.ghostm.tokens.GmSpacing
import com.carvolf.carvolfbms.app.ghostm.tokens.GmType
import com.carvolf.carvolfbms.app.ghostm.tokens.Tone
import com.carvolf.carvolfbms.app.modules.LocalModuleNav
import com.carvolf.carvolfbms.app.modules.Module
import com.carvolf.carvolfbms.app.modules.ScreenDef
import com.carvolf.carvolfbms.app.ui.StatusBadge
import com.carvolf.carvolfbms.app.ui.Statuses
import com.carvolf.carvolfbms.app.ui.localStatusGroup
import com.carvolf.carvolfbms.app.ui.tone

// Design: CRM Reference / "15 — Payments (Mobile)". Sample data until the payments API exists.
val PaymentsModule = Module(
    "15", "Payments", GmIcons.Banknote,
    listOf(
        ScreenDef("15.1", "Payment Dashboard") { PaymentDashboardScreen() },
        ScreenDef("15.2", "Outstanding Payments") { OutstandingPaymentsScreen() },
    ),
)

// Not in the web's status.ts yet: add it there, then move it to Statuses.
private val TransactionStatus = localStatusGroup(
    "success" to ("Success" tone Tone.Success),
    "failed" to ("Failed" tone Tone.Error),
)

/* ---------- 15.1 Payment Dashboard ---------- */

private data class Txn(val customer: String, val id: String, val method: String, val date: String, val amount: String, val status: String)

private val transactions = listOf(
    Txn("Rahul Sharma", "TXN-82910482", "Google Pay UPI", "15 Oct 2024", "₹13,222", "success"),
    Txn("Amit Sharma", "TXN-82910481", "Cash payment", "15 Oct 2024", "₹4,890", "success"),
    Txn("Priya Nair", "TXN-82910480", "Mastercard Card", "14 Oct 2024", "₹1,850", "failed"),
)

@Composable
private fun PaymentDashboardScreen() {
    val nav = LocalModuleNav.current
    val colors = GmTheme.colors
    GmPage(topBar = {
        GmTopBar("Payments", onBack = nav::back, actions = {
            GmIconButton(GmIcons.Plus, "Record payment", onClick = {})
        })
    }) {
        GmPageColumn {
            GmStatGrid(content = listOf(
                { m -> GmStatCard("Today", "₹85,400", m, hint = "UPI / Cash") },
                { m -> GmStatCard("This Month", "₹18.40L", m, hint = "Stable", hintTone = Tone.Success) },
                { m -> GmStatCard("Outstanding", "₹4.25L", m, hint = "Action needed", hintIsError = true, onClick = { nav.open("15.2") }) },
            ))
            GmCard(
                title = "Recent Transactions",
                contentPadding = false,
                headerAction = { GmButton("Outstanding", onClick = { nav.open("15.2") }, variant = ButtonVariant.Ghost, size = ButtonSize.Small) },
            ) {
                transactions.forEachIndexed { i, t ->
                    if (i > 0) GmDivider()
                    GmListRow(
                        t.customer,
                        description = "${t.id} · ${t.method}",
                        meta = t.date,
                        titleTrailing = { StatusBadge(TransactionStatus, t.status) },
                        trailing = { Text(t.amount, style = GmType.numeric, color = colors.textPrimary) },
                        onClick = { nav.open("14.2") },
                    )
                }
            }
        }
    }
}

/* ---------- 15.2 Outstanding Payments ---------- */

private data class Outstanding(val customer: String, val invoice: String, val due: String, val daysOverdue: Int, val lastReminder: String)

private val outstanding = listOf(
    Outstanding("Rahul Sharma", "INV-2024-0756", "₹12,450", 61, "Last Reminder: 2 days ago"),
    Outstanding("Amit Verma", "INV-2024-0755", "₹18,500", 22, "Last Reminder: Today"),
    Outstanding("Priya Nair", "INV-2024-0754", "₹24,200", 60, "Last Reminder: 5 days ago"),
)

@Composable
private fun OutstandingPaymentsScreen() {
    val nav = LocalModuleNav.current
    val colors = GmTheme.colors
    GmPage(topBar = {
        GmTopBar("Outstanding", onBack = nav::back, actions = {
            GmIconButton(GmIcons.SlidersHorizontal, "Sort and filter", onClick = {})
        })
    }) {
        GmPageColumn {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Sorted by: Days Overdue", style = GmType.bodySmall, color = colors.textMuted, modifier = Modifier.weight(1f))
                GmButton("Filter", onClick = {}, variant = ButtonVariant.Ghost, size = ButtonSize.Small, trailingIcon = GmIcons.ChevronDown)
            }
            outstanding.forEach { o ->
                // A card per invoice (not a list row): each has its own Call and Remind actions.
                GmCard(
                    compact = true,
                    onClick = { nav.open("14.2") },
                    footer = {
                        Text(o.lastReminder, style = GmType.bodySmall, color = colors.textMuted, maxLines = 1, modifier = Modifier.weight(1f))
                        GmButton("Call", onClick = {}, variant = ButtonVariant.Ghost, size = ButtonSize.Small, leadingIcon = GmIcons.Phone)
                        GmButton("Remind", onClick = {}, variant = ButtonVariant.Outline, size = ButtonSize.Small, leadingIcon = GmIcons.Bell)
                    },
                ) {
                    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(GmSpacing.xs)) {
                            Text(o.customer, style = GmType.label, color = colors.textPrimary, maxLines = 1)
                            Text("${o.invoice} · Due: ${o.due}", style = GmType.bodySmall, color = colors.textMuted, maxLines = 1)
                        }
                        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(GmSpacing.xs)) {
                            StatusBadge(Statuses.invoiceStatus, "overdue")
                            Text("${o.daysOverdue} Days Overdue", style = GmType.bodySmall, color = colors.textSecondary)
                        }
                    }
                }
            }
        }
    }
}
