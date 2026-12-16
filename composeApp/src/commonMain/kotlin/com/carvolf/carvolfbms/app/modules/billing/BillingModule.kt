package com.carvolf.carvolfbms.app.modules.billing

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material3.BottomAppBar
import com.carvolf.carvolfbms.app.design.components.ButtonWithIconPadding
import com.carvolf.carvolfbms.app.design.components.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import com.carvolf.carvolfbms.app.design.components.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import com.carvolf.carvolfbms.app.design.components.AppScreen
import com.carvolf.carvolfbms.app.design.components.CellAlign
import com.carvolf.carvolfbms.app.design.components.DataTable
import com.carvolf.carvolfbms.app.design.components.KeyValueRow
import com.carvolf.carvolfbms.app.design.components.ScreenColumn
import com.carvolf.carvolfbms.app.design.components.ScreenTopBar
import com.carvolf.carvolfbms.app.design.components.SectionCard
import com.carvolf.carvolfbms.app.design.components.StatCard
import com.carvolf.carvolfbms.app.design.components.StatGrid
import com.carvolf.carvolfbms.app.design.components.TableColumn
import com.carvolf.carvolfbms.app.design.theme.Spacing
import com.carvolf.carvolfbms.app.design.theme.Tone
import com.carvolf.carvolfbms.app.design.theme.mono
import com.carvolf.carvolfbms.app.design.theme.tabular
import com.carvolf.carvolfbms.app.modules.LocalModuleNav
import com.carvolf.carvolfbms.app.modules.Module
import com.carvolf.carvolfbms.app.modules.ScreenDef
import com.carvolf.carvolfbms.app.ui.StatusBadge
import com.carvolf.carvolfbms.app.ui.Statuses

// Design: CRM Reference / "14 — Billing & Invoicing (Mobile)". Sample data until the billing API exists.
val BillingModule = Module(
    "14", "Billing & Invoicing", Icons.Outlined.Receipt,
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
    var filter by rememberSaveable { mutableStateOf<String?>(null) }
    AppScreen(floatingActionButton = { FloatingActionButton(onClick = {}) { Icon(Icons.Outlined.Add, contentDescription = "New invoice") } }, topBar = {
        ScreenTopBar("Invoices", onBack = nav::back)
    }) {
        ScreenColumn(fabClearance = true) {
            StatGrid(content = listOf(
                { m -> StatCard("Total Billed", "₹24.50L", m, hint = "+12% vs last month", hintTone = Tone.Success) },
                { m -> StatCard("Total Paid", "₹18.40L", m, hint = "On track", hintTone = Tone.Success) },
                { m -> StatCard("Outstanding", "₹4.25L", m, hint = "5 Pending", hintTone = Tone.Warning) },
                { m -> StatCard("Overdue", "₹1.80L", m, hint = "Critical action", hintIsError = true) },
            ))
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                FilterChip(selected = filter == null, onClick = { filter = null }, label = { Text("All (${invoices.size})") })
                FILTER_KEYS.forEach { key ->
                    FilterChip(
                        selected = filter == key,
                        onClick = { filter = key },
                        label = { Text("${Statuses.invoiceStatus.label(key)} (${invoices.count { it.status == key }})") },
                    )
                }
            }
            val shown = invoices.filter { filter == null || it.status == filter }
            SectionCard(contentPadding = false) {
                // The list sits below the figures in one scroll, so an empty filter is a line in the card,
                // not EmptyState (a full-height block that can't sit in ScreenColumn).
                if (shown.isEmpty()) ListItem(headlineContent = { Text("No invoices in this state.", style = MaterialTheme.typography.bodyMedium) })
                shown.forEachIndexed { i, inv ->
                    if (i > 0) HorizontalDivider()
                    ListItem(
                        headlineContent = {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                                Text(inv.customer, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                StatusBadge(Statuses.invoiceStatus, inv.status)
                            }
                        },
                        supportingContent = {
                            Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                                Text("${inv.number} · ${inv.date}", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("Due Date: ${inv.due}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                            }
                        },
                        trailingContent = { Text(inv.amount, style = MaterialTheme.typography.bodyMedium.tabular(), color = MaterialTheme.colorScheme.onSurface) },
                        modifier = Modifier.clickable(onClick = { nav.open("14.2") }),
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
    AppScreen(
        topBar = {
            ScreenTopBar("Invoice Details", onBack = nav::back, actions = {
                IconButton(onClick = {}) { Icon(Icons.Outlined.Print, contentDescription = "Print invoice") }
            })
        },
        bottomBar = {
            BottomAppBar {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(onClick = {}, modifier = Modifier.weight(1f), contentPadding = ButtonWithIconPadding) {
                        Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
                        Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                        Text("Download PDF")
                    }
                    Button(onClick = {}, modifier = Modifier.weight(1f)) { Text("Send Reminder") }
                }
            }
        },
    ) {
        ScreenColumn {
            SectionCard {
                Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                        Text("INV-2024-0756", style = MaterialTheme.typography.titleMedium.mono(), color = MaterialTheme.colorScheme.onSurface)
                        Text("Date: 15 Oct 2024 · Job Card: JC-8941", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    StatusBadge(Statuses.invoiceStatus, "paid")
                }
                HorizontalDivider()
                KeyValueRow("Billed To", "Rahul Sharma")
                KeyValueRow("Paid Via", "Google Pay UPI")
                KeyValueRow("Vehicle", "Honda City i-VTEC")
                KeyValueRow("Registration", "MH-02-AB-1234", mono = true)
            }
            SectionCard(title = "Items & Labour", contentPadding = false) {
                DataTable(
                    items = lineItems,
                    columns = listOf(
                        TableColumn("Item", 1.6f, text = { it.name }),
                        TableColumn("SAC / HSN", 1.1f, text = { it.code }, mono = true),
                        TableColumn("Qty", 0.6f, CellAlign.End, text = { it.qty }, numeric = true),
                        TableColumn("Amount", 1f, CellAlign.End, text = { it.amount }, numeric = true),
                    ),
                    key = { it.code },
                    // On phones each line reads as the old row: name, code and quantity, amount on the right.
                    compactRow = { item ->
                        ListItem(
                            headlineContent = { Text(item.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            supportingContent = { Text("${item.code} · Qty: ${item.qty}", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            trailingContent = { Text(item.amount, style = MaterialTheme.typography.bodyMedium.tabular(), color = MaterialTheme.colorScheme.onSurface) },
                        )
                    },
                )
            }
            SectionCard(title = "Summary") {
                TotalRow("Subtotal", "₹8,100.00")
                TotalRow("GST (18%)", "₹1,458.00")
                TotalRow("Discount", "-₹500.00")
                HorizontalDivider()
                TotalRow("Grand Total", "₹9,058.00", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

/** A totals line: label left, amount right-aligned in tabular figures. */
@Composable
private fun TotalRow(label: String, value: String, style: TextStyle? = null) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            label,
            style = style ?: MaterialTheme.typography.bodyMedium,
            color = if (style == null) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        Text(value, style = style ?: MaterialTheme.typography.bodyMedium.tabular(), color = MaterialTheme.colorScheme.onSurface)
    }
}
