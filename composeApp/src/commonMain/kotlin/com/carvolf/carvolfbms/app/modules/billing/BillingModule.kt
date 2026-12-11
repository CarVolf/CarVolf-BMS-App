package com.carvolf.carvolfbms.app.modules.billing

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import com.carvolf.carvolfbms.app.ghostm.GmIcons
import com.carvolf.carvolfbms.app.ghostm.GmTheme
import com.carvolf.carvolfbms.app.ghostm.components.ButtonSize
import com.carvolf.carvolfbms.app.ghostm.components.ButtonVariant
import com.carvolf.carvolfbms.app.ghostm.components.CellAlign
import com.carvolf.carvolfbms.app.ghostm.components.GmActionBar
import com.carvolf.carvolfbms.app.ghostm.components.GmButton
import com.carvolf.carvolfbms.app.ghostm.components.GmCard
import com.carvolf.carvolfbms.app.ghostm.components.GmColumn
import com.carvolf.carvolfbms.app.ghostm.components.GmDivider
import com.carvolf.carvolfbms.app.ghostm.components.GmFab
import com.carvolf.carvolfbms.app.ghostm.components.GmFilterChip
import com.carvolf.carvolfbms.app.ghostm.components.GmIconButton
import com.carvolf.carvolfbms.app.ghostm.components.GmKeyValue
import com.carvolf.carvolfbms.app.ghostm.components.GmListRow
import com.carvolf.carvolfbms.app.ghostm.components.GmPage
import com.carvolf.carvolfbms.app.ghostm.components.GmPageColumn
import com.carvolf.carvolfbms.app.ghostm.components.GmStatCard
import com.carvolf.carvolfbms.app.ghostm.components.GmStatGrid
import com.carvolf.carvolfbms.app.ghostm.components.GmTable
import com.carvolf.carvolfbms.app.ghostm.components.GmTopBar
import com.carvolf.carvolfbms.app.ghostm.tokens.GmSpacing
import com.carvolf.carvolfbms.app.ghostm.tokens.GmType
import com.carvolf.carvolfbms.app.ghostm.tokens.Tone
import com.carvolf.carvolfbms.app.modules.LocalModuleNav
import com.carvolf.carvolfbms.app.modules.Module
import com.carvolf.carvolfbms.app.modules.ScreenDef
import com.carvolf.carvolfbms.app.ui.StatusBadge
import com.carvolf.carvolfbms.app.ui.Statuses

// Design: CRM Reference / "14 — Billing & Invoicing (Mobile)". Sample data until the billing API exists.
val BillingModule = Module(
    "14", "Billing & Invoicing", GmIcons.Receipt,
    listOf(
        ScreenDef("14.1", "Invoice Dashboard") { InvoiceDashboardScreen() },
        ScreenDef("14.2", "Invoice Details") { InvoiceDetailsScreen() },
    ),
)

// Statuses use the web's invoice group: paid, unpaid (the design's "Pending"), overdue.
private val FILTER_KEYS = listOf("paid", "unpaid", "overdue")

private data class Invoice(val customer: String, val number: String, val date: String, val due: String, val amount: String, val status: String)

private val invoices = listOf(
    Invoice("Rahul Sharma", "INV-2024-0756", "15 Oct 2024", "15 Oct 2024", "₹13,222", "paid"),
    Invoice("Amit Verma", "INV-2024-0755", "14 Oct 2024", "20 Oct 2024", "₹4,890", "unpaid"),
    Invoice("Priya Nair", "INV-2024-0754", "10 Oct 2024", "12 Oct 2024", "₹1,850", "overdue"),
)

/* ---------- 14.1 Invoice Dashboard ---------- */

@Composable
private fun InvoiceDashboardScreen() {
    val nav = LocalModuleNav.current
    val colors = GmTheme.colors
    var filter by rememberSaveable { mutableStateOf<String?>(null) }
    GmPage(floatingActionButton = { GmFab("New invoice", onClick = {}) }, topBar = {
        GmTopBar("Invoices", onBack = nav::back)
    }) {
        GmPageColumn(fabClearance = true) {
            GmStatGrid(content = listOf(
                { m -> GmStatCard("Total Billed", "₹24.50L", m, hint = "+12% vs last month", hintTone = Tone.Success) },
                { m -> GmStatCard("Total Paid", "₹18.40L", m, hint = "On track", hintTone = Tone.Success) },
                { m -> GmStatCard("Outstanding", "₹4.25L", m, hint = "5 Pending", hintTone = Tone.Warning) },
                { m -> GmStatCard("Overdue", "₹1.80L", m, hint = "Critical action", hintIsError = true) },
            ))
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                GmFilterChip("All", selected = filter == null, onClick = { filter = null }, count = invoices.size)
                FILTER_KEYS.forEach { key ->
                    GmFilterChip(Statuses.invoiceStatus.label(key), selected = filter == key, onClick = { filter = key }, count = invoices.count { it.status == key })
                }
            }
            val shown = invoices.filter { filter == null || it.status == filter }
            GmCard(contentPadding = false) {
                // The list sits below the figures in one scroll, so an empty filter is a line in the card,
                // not GmEmptyState (a full-height lazy list that can't sit in GmPageColumn).
                if (shown.isEmpty()) GmListRow("No invoices in this state.", titleStyle = GmType.body)
                shown.forEachIndexed { i, inv ->
                    if (i > 0) GmDivider()
                    GmListRow(
                        inv.customer,
                        description = "${inv.number} · ${inv.date}",
                        meta = "Due Date: ${inv.due}",
                        titleTrailing = { StatusBadge(Statuses.invoiceStatus, inv.status) },
                        trailing = { Text(inv.amount, style = GmType.numeric, color = colors.textPrimary) },
                        onClick = { nav.open("14.2") },
                    )
                }
            }
        }
    }
}

/* ---------- 14.2 Invoice Details ---------- */

private data class LineItem(val name: String, val code: String, val qty: String, val amount: String)

private val lineItems = listOf(
    LineItem("General Service Labour", "SAC 998714", "1", "₹1,800"),
    LineItem("Shell Helix Ultra 4L", "HSN 271019", "1", "₹3,850"),
    LineItem("Brake Pads Set (Front)", "HSN 870830", "1", "₹2,450"),
)

@Composable
private fun InvoiceDetailsScreen() {
    val nav = LocalModuleNav.current
    val colors = GmTheme.colors
    GmPage(
        topBar = {
            GmTopBar("Invoice Details", onBack = nav::back, actions = {
                GmIconButton(GmIcons.Printer, "Print invoice", onClick = {})
            })
        },
        bottomBar = {
            GmActionBar {
                GmButton("Download PDF", onClick = {}, variant = ButtonVariant.Outline, size = ButtonSize.Large, leadingIcon = GmIcons.Download, modifier = Modifier.weight(1f))
                GmButton("Send Reminder", onClick = {}, size = ButtonSize.Large, modifier = Modifier.weight(1f))
            }
        },
    ) {
        GmPageColumn {
            GmCard {
                Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(GmSpacing.xs)) {
                        Text("INV-2024-0756", style = GmType.codeLarge, color = colors.textPrimary)
                        Text("Date: 15 Oct 2024 · Job Card: JC-8941", style = GmType.bodySmall, color = colors.textMuted)
                    }
                    StatusBadge(Statuses.invoiceStatus, "paid")
                }
                GmDivider()
                GmKeyValue("Billed To", "Rahul Sharma")
                GmKeyValue("Paid Via", "Google Pay UPI")
                GmKeyValue("Vehicle", "Honda City i-VTEC")
                GmKeyValue("Registration", "MH-02-AB-1234", mono = true)
            }
            GmCard(title = "Items & Labour", contentPadding = false) {
                GmTable(
                    items = lineItems,
                    columns = listOf(
                        GmColumn("Item", 1.6f, text = { it.name }),
                        GmColumn("SAC / HSN", 1.1f, text = { it.code }, mono = true),
                        GmColumn("Qty", 0.6f, CellAlign.End, text = { it.qty }, numeric = true),
                        GmColumn("Amount", 1f, CellAlign.End, text = { it.amount }, numeric = true),
                    ),
                    key = { it.code },
                    // On phones each line reads as the old row: name, code and quantity, amount on the right.
                    compactRow = { item ->
                        GmListRow(
                            item.name, description = "${item.code} · Qty: ${item.qty}",
                            trailing = { Text(item.amount, style = GmType.numeric, color = colors.textPrimary) },
                        )
                    },
                )
            }
            GmCard(title = "Summary") {
                TotalRow("Subtotal", "₹8,100.00")
                TotalRow("GST (18%)", "₹1,458.00")
                TotalRow("Discount", "-₹500.00")
                GmDivider()
                TotalRow("Grand Total", "₹9,058.00", style = GmType.label)
            }
        }
    }
}

/** A totals line: label left, amount right-aligned in tabular figures. */
@Composable
private fun TotalRow(label: String, value: String, style: TextStyle? = null) {
    val colors = GmTheme.colors
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = style ?: GmType.body, color = if (style == null) colors.textMuted else colors.textPrimary, modifier = Modifier.weight(1f))
        Text(value, style = style ?: GmType.numeric, color = colors.textPrimary)
    }
}
