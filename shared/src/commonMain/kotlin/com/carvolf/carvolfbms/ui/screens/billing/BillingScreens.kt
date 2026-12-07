package com.carvolf.carvolfbms.ui.screens.billing

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carvolf.carvolfbms.ui.Cv
import com.carvolf.carvolfbms.ui.design.Body
import com.carvolf.carvolfbms.ui.design.Caption
import com.carvolf.carvolfbms.ui.design.CvCard
import com.carvolf.carvolfbms.ui.design.CvIconButton
import com.carvolf.carvolfbms.ui.design.CvScreen
import com.carvolf.carvolfbms.ui.design.HairLine
import com.carvolf.carvolfbms.ui.design.KeyValueRow
import com.carvolf.carvolfbms.ui.design.NanoChip
import com.carvolf.carvolfbms.ui.design.PrimaryButton
import com.carvolf.carvolfbms.ui.design.SecondaryButton
import com.carvolf.carvolfbms.ui.design.Tone
import com.carvolf.carvolfbms.ui.design.color
import com.carvolf.carvolfbms.ui.design.rememberFilter
import com.carvolf.carvolfbms.ui.nav.LocalNav
import com.carvolf.carvolfbms.ui.nav.Module
import com.carvolf.carvolfbms.ui.nav.ScreenDef

// Design: CRM Reference / "14 — Billing & Invoicing (Mobile)". Mock data mirrors the design copy.
val BillingModule = Module(
    "14", "Billing & Invoicing", Icons.AutoMirrored.Outlined.ReceiptLong,
    listOf(
        ScreenDef("14.1", "Invoice Dashboard") { InvoiceDashboardScreen() },
        ScreenDef("14.2", "Invoice Details") { InvoiceDetailsScreen() },
    ),
)

private enum class InvoiceStatus(val label: String, val tone: Tone) {
    Paid("PAID", Tone.Green), Pending("PENDING", Tone.Orange), Overdue("OVERDUE", Tone.Red)
}

private data class Invoice(val customer: String, val number: String, val date: String, val due: String, val amount: String, val status: InvoiceStatus)

private val invoices = listOf(
    Invoice("Rahul Sharma", "INV-2024-0756", "15 Oct 2024", "15 Oct 2024", "₹13,222", InvoiceStatus.Paid),
    Invoice("Amit Verma", "INV-2024-0755", "14 Oct 2024", "20 Oct 2024", "₹4,890", InvoiceStatus.Pending),
    Invoice("Priya Nair", "INV-2024-0754", "10 Oct 2024", "12 Oct 2024", "₹1,850", InvoiceStatus.Overdue),
)

/* ---------- 14.1 Invoice Dashboard ---------- */

@Composable
fun InvoiceDashboardScreen() {
    val nav = LocalNav.current
    CvScreen("Invoices", trailing = { CvIconButton(Icons.Outlined.Add, "New invoice") }, spacing = 20.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MetricTile("Total Billed", "₹24.50L", "+12% vs last mo", null, Tone.Green, Modifier.weight(1f))
                MetricTile("Total Paid", "₹18.40L", "On track", Tone.Green, Tone.Green, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MetricTile("Outstanding", "₹4.25L", "5 Pending", Tone.Orange, Tone.Orange, Modifier.weight(1f))
                MetricTile("Overdue", "₹1.80L", "Critical action", Tone.Red, Tone.Red, Modifier.weight(1f))
            }
        }
        val tab = rememberFilter(listOf("All", "Paid", "Pending", "Overdue"))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            val shown = if (tab == 0) invoices else invoices.filter { it.status.ordinal == tab - 1 }
            if (shown.isEmpty()) Caption("No invoices in this state.")
            shown.forEach { inv -> InvoiceCard(inv) { nav.open("14.2") } }
        }
    }
}

/** KPI card: grey label, large value (coloured when [valueTone] is set), coloured note. */
@Composable
private fun MetricTile(label: String, value: String, note: String, valueTone: Tone?, noteTone: Tone, modifier: Modifier = Modifier) {
    val c = Cv.colors
    CvCard(modifier, spacing = 6.dp, padding = 16.dp) {
        Caption(label, maxLines = 1)
        Text(value, style = MaterialTheme.typography.titleLarge, color = valueTone?.color() ?: c.text, maxLines = 1)
        Text(note, style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp), color = noteTone.color(), maxLines = 1)
    }
}

@Composable
private fun InvoiceCard(inv: Invoice, onClick: () -> Unit) {
    val c = Cv.colors
    CvCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Body(inv.customer, weight = FontWeight.SemiBold, maxLines = 1)
                Caption("${inv.number} • ${inv.date}", maxLines = 1)
            }
            NanoChip(inv.status.label, inv.status.tone)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Caption("Due Date: ${inv.due}", Modifier.weight(1f))
            Text(inv.amount, style = MaterialTheme.typography.titleSmall, color = c.text)
        }
    }
}

/* ---------- 14.2 Invoice Details ---------- */

private data class LineItem(val name: String, val code: String, val qty: Int, val amount: String)

private val lineItems = listOf(
    LineItem("General Service Labour", "SAC: 998714", 1, "₹1,800"),
    LineItem("Shell Helix Ultra 4L", "HSN: 271019", 1, "₹3,850"),
    LineItem("Brake Pads Set (Front)", "HSN: 870830", 1, "₹2,450"),
)

@Composable
fun InvoiceDetailsScreen() {
    val c = Cv.colors
    CvScreen(
        "Invoice Details",
        trailing = { CvIconButton(Icons.Outlined.Print, "Print invoice") },
        spacing = 20.dp,
        footer = {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SecondaryButton("Download PDF", Modifier.weight(1f), textColor = c.primary)
                PrimaryButton("Send Reminder", Modifier.weight(1f))
            }
        },
    ) {
        CvCard(spacing = 16.dp) {
            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("INV-2024-0756", style = MaterialTheme.typography.titleSmall.copy(fontSize = 16.sp), color = c.text)
                    Caption("Date: 15 Oct 2024 • Job Card: JC-8941", maxLines = 1)
                }
                NanoChip(InvoiceStatus.Paid.label, InvoiceStatus.Paid.tone)
            }
            HairLine()
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PartyBlock("Billed To", "Rahul Sharma", "Google Pay UPI", Modifier.weight(1f))
                PartyBlock("Vehicle", "Honda City i-VTEC", "MH-02-AB-1234", Modifier.weight(1f))
            }
        }
        CvCard {
            Text("ITEMS & LABOUR", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = c.text)
            HairLine()
            lineItems.forEach { item ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Body(item.name, weight = FontWeight.Medium, maxLines = 1)
                        Caption("${item.code} • Qty: ${item.qty}")
                    }
                    Body(item.amount, weight = FontWeight.SemiBold)
                }
            }
            HairLine()
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                KeyValueRow("Subtotal", "₹8,100.00")
                KeyValueRow("GST (18%)", "₹1,458.00")
                ColoredRow("Discount", "-₹500.00", c.red)
                HairLine()
                KeyValueRow("Grand Total", "₹9,058.00", c.primary, bold = true)
            }
        }
    }
}

@Composable
private fun PartyBlock(label: String, value: String, sub: String, modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Caption(label)
        Body(value, weight = FontWeight.SemiBold, maxLines = 1)
        Caption(sub, maxLines = 1)
    }
}

/** Totals row where both the key and value share one colour (the red discount line). */
@Composable
private fun ColoredRow(key: String, value: String, color: Color) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(key, style = MaterialTheme.typography.bodyMedium, color = color, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium), color = color)
    }
}
