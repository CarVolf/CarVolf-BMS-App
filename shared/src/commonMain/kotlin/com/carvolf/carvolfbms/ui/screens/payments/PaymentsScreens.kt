package com.carvolf.carvolfbms.ui.screens.payments

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carvolf.carvolfbms.ui.Cv
import com.carvolf.carvolfbms.ui.design.Body
import com.carvolf.carvolfbms.ui.design.Caption
import com.carvolf.carvolfbms.ui.design.CvCard
import com.carvolf.carvolfbms.ui.design.CvIconButton
import com.carvolf.carvolfbms.ui.design.CvScreen
import com.carvolf.carvolfbms.ui.design.NanoChip
import com.carvolf.carvolfbms.ui.design.SectionTitle
import com.carvolf.carvolfbms.ui.design.Tone
import com.carvolf.carvolfbms.ui.design.color
import com.carvolf.carvolfbms.ui.nav.LocalNav
import com.carvolf.carvolfbms.ui.nav.Module
import com.carvolf.carvolfbms.ui.nav.ScreenDef

// Design: CRM Reference / "15 — Payments (Mobile)". Mock data mirrors the design copy.
val PaymentsModule = Module(
    "15", "Payments", Icons.Outlined.Payments,
    listOf(
        ScreenDef("15.1", "Payment Dashboard") { PaymentDashboardScreen() },
        ScreenDef("15.2", "Outstanding Payments") { OutstandingPaymentsScreen() },
    ),
)

/* ---------- 15.1 Payment Dashboard ---------- */

private data class Txn(val customer: String, val id: String, val method: String, val date: String, val amount: String, val success: Boolean)

private val transactions = listOf(
    Txn("Rahul Sharma", "TXN-82910482", "Google Pay UPI", "15 Oct 2024", "₹13,222", true),
    Txn("Amit Sharma", "TXN-82910481", "Cash payment", "15 Oct 2024", "₹4,890", true),
    Txn("Priya Nair", "TXN-82910480", "Mastercard Card", "14 Oct 2024", "₹1,850", false),
)

@Composable
fun PaymentDashboardScreen() {
    val nav = LocalNav.current
    CvScreen("Payments", trailing = { CvIconButton(Icons.Outlined.Add, "Record payment") }, spacing = 20.dp) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SummaryTile("Today", "₹85,400", "UPI / Cash", null, Tone.Green, Modifier.weight(1f))
            SummaryTile("This Month", "₹18.40L", "Stable", Tone.Green, Tone.Green, Modifier.weight(1f))
            SummaryTile("Outstanding", "₹4.25L", "Action needed", Tone.Red, Tone.Red, Modifier.weight(1f)) { nav.open("15.2") }
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SectionTitle("Recent Transactions", "Outstanding") { nav.open("15.2") }
            transactions.forEach { t ->
                CvCard(onClick = { nav.open("14.2") }) {
                    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Body(t.customer, weight = FontWeight.SemiBold, maxLines = 1)
                            Caption("${t.id} • ${t.method}", maxLines = 1)
                        }
                        if (t.success) NanoChip("Success", Tone.Green) else NanoChip("Failed", Tone.Red)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Caption(t.date, Modifier.weight(1f))
                        Text(t.amount, style = MaterialTheme.typography.titleSmall, color = Cv.colors.text)
                    }
                }
            }
        }
    }
}

/** Summary card: grey label, large value (coloured when [valueTone] is set), coloured note. */
@Composable
private fun SummaryTile(label: String, value: String, note: String, valueTone: Tone?, noteTone: Tone, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) {
    val c = Cv.colors
    CvCard(modifier, spacing = 4.dp, padding = 12.dp, onClick = onClick) {
        Caption(label, maxLines = 1)
        Text(value, style = MaterialTheme.typography.titleMedium.copy(fontSize = 19.sp), color = valueTone?.color() ?: c.text, maxLines = 1)
        Text(note, style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp), color = noteTone.color(), maxLines = 1)
    }
}

/* ---------- 15.2 Outstanding Payments ---------- */

private data class Outstanding(val customer: String, val invoice: String, val due: String, val overdue: String, val tone: Tone, val lastReminder: String)

private val outstanding = listOf(
    Outstanding("Rahul Sharma", "INV-2024-0756", "₹12,450", "61 Days Overdue", Tone.Red, "Last Reminder: 2 days ago"),
    Outstanding("Amit Verma", "INV-2024-0755", "₹18,500", "22 Days Overdue", Tone.Orange, "Last Reminder: Today"),
    Outstanding("Priya Nair", "INV-2024-0754", "₹24,200", "60 Days Overdue", Tone.Red, "Last Reminder: 5 days ago"),
)

@Composable
fun OutstandingPaymentsScreen() {
    val c = Cv.colors
    val nav = LocalNav.current
    CvScreen("Outstanding", trailing = { CvIconButton(Icons.Outlined.Tune, "Sort and filter") }, spacing = 20.dp) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Caption("Sorted by: Days Overdue", Modifier.weight(1f))
            Row(
                Modifier.clip(RoundedCornerShape(6.dp)).clickable(role = Role.DropdownList) { }.padding(4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text("Filter", style = MaterialTheme.typography.labelLarge, color = c.primary)
                Icon(Icons.Outlined.KeyboardArrowDown, null, tint = c.primary, modifier = Modifier.size(16.dp))
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            outstanding.forEach { o ->
                CvCard(onClick = { nav.open("14.2") }) {
                    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Body(o.customer, weight = FontWeight.SemiBold, maxLines = 1)
                            Caption("${o.invoice} • Due: ${o.due}", maxLines = 1)
                        }
                        Text(o.overdue, style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp), color = o.tone.color())
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Caption(o.lastReminder, Modifier.weight(1f), maxLines = 1)
                        SmallButton("Call", filled = false)
                        SmallButton("Remind", filled = true)
                    }
                }
            }
        }
    }
}

/** Compact 27dp action button used on outstanding rows ("Call" grey, "Remind" blue). */
@Composable
private fun SmallButton(text: String, filled: Boolean, onClick: () -> Unit = {}) {
    val c = Cv.colors
    Box(
        Modifier.height(27.dp).clip(RoundedCornerShape(8.dp)).background(if (filled) c.primary else c.background)
            .clickable(role = Role.Button, onClick = onClick).padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = if (filled) c.onPrimary else c.text)
    }
}
