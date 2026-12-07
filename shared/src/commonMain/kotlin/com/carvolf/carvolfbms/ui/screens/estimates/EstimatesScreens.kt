package com.carvolf.carvolfbms.ui.screens.estimates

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.RequestQuote
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carvolf.carvolfbms.ui.Cv
import com.carvolf.carvolfbms.ui.design.Body
import com.carvolf.carvolfbms.ui.design.Caption
import com.carvolf.carvolfbms.ui.design.CardTitle
import com.carvolf.carvolfbms.ui.design.CvCard
import com.carvolf.carvolfbms.ui.design.CvDropdown
import com.carvolf.carvolfbms.ui.design.CvIconButton
import com.carvolf.carvolfbms.ui.design.CvScreen
import com.carvolf.carvolfbms.ui.design.CvSearchBar
import com.carvolf.carvolfbms.ui.design.CvTextField
import com.carvolf.carvolfbms.ui.design.HairLine
import com.carvolf.carvolfbms.ui.design.KeyValueRow
import com.carvolf.carvolfbms.ui.design.NanoChip
import com.carvolf.carvolfbms.ui.design.PrimaryButton
import com.carvolf.carvolfbms.ui.design.SecondaryButton
import com.carvolf.carvolfbms.ui.design.SectionTitle
import com.carvolf.carvolfbms.ui.design.Tone
import com.carvolf.carvolfbms.ui.design.color
import com.carvolf.carvolfbms.ui.nav.LocalNav
import com.carvolf.carvolfbms.ui.nav.Module
import com.carvolf.carvolfbms.ui.nav.ScreenDef

// Design: CRM Reference / "09 — Estimates (Mobile)". Mock data mirrors the design copy.
val EstimatesModule = Module(
    "09", "Estimates", Icons.Outlined.RequestQuote,
    listOf(
        ScreenDef("09.1", "Estimate Dashboard") { EstimateDashboardScreen() },
        ScreenDef("09.2", "Estimate Details") { EstimateDetailsScreen() },
        ScreenDef("09.3", "Estimate Create Form") { EstimateCreateScreen() },
    ),
)

/* ---------- 09.1 Estimate Dashboard ---------- */

private data class Estimate(val id: String, val status: String, val tone: Tone, val customer: String, val vehicle: String, val date: String, val total: String)

private val estimates = listOf(
    Estimate("EST-2024-0189", "Sent", Tone.Blue, "Anjali Gupta", "Hyundai Creta", "15 Oct 2024", "₹13,222"),
    Estimate("EST-2024-0190", "Approved", Tone.Green, "Vikram Singh", "BMW M5", "10 Oct 2024", "₹24,047"),
    Estimate("EST-2024-0191", "Declined", Tone.Red, "Rajesh Singh", "Maruti Swift", "09 Oct 2024", "₹6,500"),
)

@Composable
fun EstimateDashboardScreen() {
    val nav = LocalNav.current
    val c = Cv.colors
    // The design's floating "+" button sits in the header here (CvScreen has no FAB slot).
    CvScreen(
        "Estimates", subtitle = "Manage and track customer quotes",
        trailing = { CvIconButton(Icons.Outlined.Add, "New estimate", c.primary) { nav.open("09.3") } },
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CvSearchBar("Search estimates...", Modifier.weight(1f))
            CvIconButton(Icons.Outlined.Tune, "Filters")
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StateTile("Pending", "12", Tone.Yellow, Modifier.weight(1f))
            StateTile("Approved", "38", Tone.Green, Modifier.weight(1f))
            StateTile("Total Val", "₹14.2L", Tone.Blue, Modifier.weight(1f))
        }
        SectionTitle("All Estimates")
        estimates.forEach { e ->
            CvCard(onClick = { nav.open("09.2") }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(e.id, style = MaterialTheme.typography.titleSmall, color = c.primary, modifier = Modifier.weight(1f))
                    NanoChip(e.status, e.tone)
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Body(e.customer, weight = FontWeight.SemiBold)
                    Caption("${e.vehicle} • ${e.date}")
                }
                HairLine()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Caption("Estimated Total", Modifier.weight(1f))
                    Text(e.total, style = MaterialTheme.typography.titleSmall.copy(fontSize = 16.sp), color = c.text)
                }
            }
        }
    }
}

/** 3-up stat tile with the design's tinted "Active State" pill. */
@Composable
private fun StateTile(label: String, value: String, tone: Tone, modifier: Modifier) {
    val c = Cv.colors
    CvCard(modifier, padding = 12.dp, spacing = 6.dp) {
        Text(label, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 10.sp), color = c.subText, maxLines = 1)
        Text(value, style = MaterialTheme.typography.titleMedium, color = c.text, maxLines = 1)
        Box(Modifier.clip(RoundedCornerShape(4.dp)).background(tone.color().copy(alpha = 0.10f)).padding(horizontal = 6.dp, vertical = 2.dp)) {
            Text("Active State", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 10.sp), color = tone.color(), maxLines = 1)
        }
    }
}

/* ---------- 09.2 Estimate Details ---------- */

private data class LineItem(val name: String, val kind: String, val amount: String)

private val lineItems = listOf(
    LineItem("Periodic Service Labour", "Labour", "₹2,400"),
    LineItem("Front Brake Pads Set (OEM)", "Parts", "₹3,200"),
    LineItem("Engine Oil 5W-30 (Fully Synth)", "Parts", "₹2,800"),
)

@Composable
fun EstimateDetailsScreen() {
    val nav = LocalNav.current
    val c = Cv.colors
    CvScreen(
        "EST-2024-0189", subtitle = "Hyundai Creta • Anjali Gupta",
        footer = {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SecondaryButton("Edit Estimate", Modifier.weight(1f)) { nav.open("09.3") }
                PrimaryButton("Convert to WO", Modifier.weight(1f)) { nav.open("10.2") }
            }
        },
    ) {
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(c.yellow.copy(alpha = 0.10f)).padding(14.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(Icons.Outlined.Schedule, null, tint = c.yellow, modifier = Modifier.size(22.dp))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Body("Awaiting Customer Approval", weight = FontWeight.Bold)
                Caption("Sent on 15 Oct, 2024 at 11:20 AM")
            }
        }
        CvCard {
            CardTitle("Customer & Vehicle")
            Row { InfoCell("OWNER", "Anjali Gupta", Modifier.weight(1f)); InfoCell("PHONE", "+91 98765 43210", Modifier.weight(1f)) }
            Row { InfoCell("MODEL", "Hyundai Creta 1.5", Modifier.weight(1f)); InfoCell("REG NO", "MH-12-CD-5678", Modifier.weight(1f)) }
        }
        CvCard {
            CardTitle("Estimate Line Items")
            lineItems.forEachIndexed { i, item ->
                if (i > 0) HairLine()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(item.name, style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold), color = c.text)
                        Text(item.kind, style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = c.subText)
                    }
                    Body(item.amount, weight = FontWeight.Bold)
                }
            }
        }
        CvCard(spacing = 10.dp) {
            CardTitle("Cost Summary")
            KeyValueRow("Labour Subtotal", "₹4,200")
            KeyValueRow("Parts Subtotal", "₹8,250")
            KeyValueRow("Discount (10%)", "-₹1,245", valueColor = c.red)
            KeyValueRow("GST (18%)", "₹2,017")
            HairLine()
            TotalRow("Grand Total", "₹13,222", 18)
        }
    }
}

@Composable
private fun InfoCell(label: String, value: String, modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = Cv.colors.subText)
        Text(value, style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold), color = Cv.colors.text)
    }
}

@Composable
private fun TotalRow(label: String, value: String, valueSize: Int) {
    val c = Cv.colors
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.titleSmall, color = c.text, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.titleLarge.copy(fontSize = valueSize.sp, fontWeight = FontWeight.ExtraBold), color = c.primary)
    }
}

/* ---------- 09.3 Estimate Create Form ---------- */

@Composable
fun EstimateCreateScreen() {
    val nav = LocalNav.current
    val c = Cv.colors
    CvScreen(
        "New Estimate", subtitle = "Create a new quote for customer approval",
        footer = {
            PrimaryButton("Send to Customer") { nav.back() }
            SecondaryButton("Save Draft") { nav.back() }
        },
    ) {
        CvDropdown("Select Customer", listOf("Anjali Gupta (+91 98765 43210)", "Vikram Singh (+91 98110 22345)", "Rajesh Singh (+91 99870 33421)"))
        CvDropdown("Select Vehicle", listOf("Hyundai Creta (MH-12-CD-5678)", "Maruti Swift (MH-02-AB-1234)"))
        CvCard {
            CardTitle("Add Service / Part")
            MiniField("ITEM NAME", "Brake Pad Replacement", Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MiniField("RATE (₹)", "3,200", Modifier.weight(1f))
                MiniField("QTY / HOURS", "1", Modifier.weight(1f))
            }
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(c.primary.copy(alpha = 0.08f)).clickable { }.padding(vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) { Text("+ Add Item to List", style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp), color = c.primary) }
        }
        CvTextField("Customer Notes", "Brake pads feel worn down, please check front rotor discs too...", lines = 4)
        CvCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Apply Discount (%)", style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp), color = c.text, modifier = Modifier.weight(1f))
                MiniInput("10%", Modifier.width(72.dp), bold = true)
            }
            HairLine()
            TotalRow("Total Preview", "₹13,222", 20)
        }
    }
}

/** Small caps label over a grey filled input (the design's inline line-item editor). */
@Composable
private fun MiniField(label: String, initial: String, modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = Cv.colors.subText)
        MiniInput(initial, Modifier.fillMaxWidth())
    }
}

@Composable
private fun MiniInput(initial: String, modifier: Modifier, bold: Boolean = false) {
    val c = Cv.colors
    var text by rememberSaveable { mutableStateOf(initial) }
    Box(modifier.height(40.dp).clip(RoundedCornerShape(8.dp)).background(c.background).padding(horizontal = 12.dp), contentAlignment = Alignment.CenterStart) {
        BasicTextField(
            text, { text = it }, singleLine = true,
            textStyle = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp, color = c.text, fontWeight = if (bold) FontWeight.SemiBold else FontWeight.Normal),
            cursorBrush = SolidColor(c.primary), modifier = Modifier.fillMaxWidth(),
        )
    }
}
