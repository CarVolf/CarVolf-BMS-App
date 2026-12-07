package com.carvolf.carvolfbms.ui.screens.reports

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.NorthEast
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carvolf.carvolfbms.ui.Cv
import com.carvolf.carvolfbms.ui.design.Avatar
import com.carvolf.carvolfbms.ui.design.BarChart
import com.carvolf.carvolfbms.ui.design.Body
import com.carvolf.carvolfbms.ui.design.Caption
import com.carvolf.carvolfbms.ui.design.CardTitle
import com.carvolf.carvolfbms.ui.design.CvCard
import com.carvolf.carvolfbms.ui.design.CvScreen
import com.carvolf.carvolfbms.ui.design.DonutProgress
import com.carvolf.carvolfbms.ui.design.HBar
import com.carvolf.carvolfbms.ui.design.KeyValueRow
import com.carvolf.carvolfbms.ui.design.Legend
import com.carvolf.carvolfbms.ui.design.NanoChip
import com.carvolf.carvolfbms.ui.design.PrimaryButton
import com.carvolf.carvolfbms.ui.design.Stat
import com.carvolf.carvolfbms.ui.design.StatGrid
import com.carvolf.carvolfbms.ui.design.Tone
import com.carvolf.carvolfbms.ui.design.initialsOf
import com.carvolf.carvolfbms.ui.nav.Module
import com.carvolf.carvolfbms.ui.nav.ScreenDef

// Design: CRM Reference / "21 — Reports & Analytics (Mobile)". Mock data mirrors the design copy.
val ReportsModule = Module(
    "21", "Reports & Analytics", Icons.Outlined.Assessment,
    listOf(
        ScreenDef("21.1", "Revenue Reports") { RevenueReportsScreen() },
        ScreenDef("21.2", "Workshop Reports") { WorkshopReportsScreen() },
        ScreenDef("21.3", "Customer & Inventory Reports") { CustomerInventoryReportsScreen() },
    ),
)

@Composable
fun RevenueReportsScreen() {
    val c = Cv.colors
    CvScreen("Revenue Reports", subtitle = "Comprehensive financial logs") {
        CvCard(radius = 12.dp, padding = 14.dp) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Outlined.CalendarMonth, null, tint = c.primary, modifier = Modifier.size(18.dp))
                Body("01 Oct 2024 - 31 Oct 2024", Modifier.weight(1f), weight = FontWeight.Bold)
                Icon(Icons.Outlined.KeyboardArrowDown, "Change period", tint = c.subText, modifier = Modifier.size(18.dp))
            }
        }
        CvCard(radius = 16.dp, spacing = 6.dp) {
            Caption("Total Garage Revenue")
            Text("₹52,40,000", style = MaterialTheme.typography.headlineSmall.copy(fontSize = 32.sp, lineHeight = 38.sp), color = c.text)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(Icons.Outlined.NorthEast, null, tint = c.green, modifier = Modifier.size(14.dp))
                Text("+14.8% vs last period", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = c.green)
            }
        }
        CvCard(radius = 16.dp, spacing = 14.dp) {
            CardTitle("Revenue Split")
            HBar("Parts Revenue", "₹26,45,000", 0.50f, c.purple)
            HBar("Labor & Service Charge", "₹25,95,000", 0.49f, c.primary)
        }
        CvCard(radius = 16.dp) {
            CardTitle("Top Services by Revenue")
            KeyValueRow("1. Full Synthetic Oil Change", "₹14,20,000")
            KeyValueRow("2. Brake Pads Replacement", "₹11,50,000")
            KeyValueRow("3. AC Gas Recharge", "₹9,00,000")
        }
        PrimaryButton("Export Financial Report", icon = Icons.Outlined.FileDownload)
    }
}

@Composable
fun WorkshopReportsScreen() {
    val c = Cv.colors
    CvScreen("Workshop Reports", subtitle = "Service quality & bay efficiency") {
        StatGrid(
            listOf(
                Stat("First-Time Fix Rate", "95.4%", "Target: 92%", Tone.Green),
                Stat("Bay Utilization", "78%", "Optimal capacity", Tone.Blue),
            ),
        )
        CvCard(radius = 16.dp) {
            CardTitle("Jobs Status Overview")
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                DonutProgress(0.78f, c.red, 96.dp, "78%")
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Legend("Active Servicing (78%)", c.red)
                    Legend("Idle/Empty Bays (22%)", c.stroke)
                }
            }
        }
        CvCard(radius = 16.dp) {
            CardTitle("Top Technicians (October)")
            TechRow("Vikram Singh", "42 Jobs", "4.9 ★")
            TechRow("Deepak Kumar", "38 Jobs", "4.8 ★")
        }
        CvCard(radius = 16.dp) {
            CardTitle("Consumable Parts Dispatched")
            KeyValueRow("Engine Oil (5W-30 Synthetic)", "142 Litres")
            KeyValueRow("Front Brake Pads (Hyundai)", "48 Units")
        }
    }
}

@Composable
private fun TechRow(name: String, jobs: String, rating: String) {
    val c = Cv.colors
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Avatar(initialsOf(name), 32.dp)
        Body(name, Modifier.weight(1f), weight = FontWeight.Bold)
        Caption(jobs)
        Text(rating, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = c.yellow)
    }
}

@Composable
fun CustomerInventoryReportsScreen() {
    val c = Cv.colors
    CvScreen("Customer & Stock", subtitle = "Audits and retention metrics") {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OverviewItem("2,840", "Total Customers", Modifier.weight(1f))
            OverviewItem("78%", "Retention Rate", Modifier.weight(1f))
            OverviewItem("3 Items", "Low Stock Alerts", Modifier.weight(1f), valueTone = Tone.Red)
        }
        CvCard(radius = 16.dp) {
            CardTitle("New Customers Trend")
            BarChart(listOf(40f, 50f, 48f, 62f, 78f), listOf("Jun", "Jul", "Aug", "Sep", "Oct"), c.primary, highlight = 4, height = 100.dp)
        }
        CvCard(radius = 16.dp) {
            CardTitle("Top Customers (High-Value)")
            CustomerRow("Rahul Sharma", "₹42,500 spend")
            CustomerRow("Aditya Verma", "₹36,200 spend")
        }
        CvCard(radius = 16.dp, spacing = 10.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CardTitle("Critical Stock Alert", Modifier.weight(1f))
                NanoChip("Low", Tone.Red)
            }
            KeyValueRow("Cabin AC Filter (Hyundai)", "6 units left", valueColor = c.red)
            KeyValueRow("Mobil 1 Synthetic Oil (5W-30)", "12 L left", valueColor = c.red)
        }
    }
}

@Composable
private fun OverviewItem(value: String, label: String, modifier: Modifier = Modifier, valueTone: Tone? = null) {
    val c = Cv.colors
    CvCard(modifier, padding = 12.dp, spacing = 2.dp) {
        Text(
            value, style = MaterialTheme.typography.titleMedium, maxLines = 1,
            color = if (valueTone == Tone.Red) c.red else c.text,
        )
        Caption(label, maxLines = 1)
    }
}

@Composable
private fun CustomerRow(name: String, spend: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Avatar(initialsOf(name), 32.dp)
        Body(name, Modifier.weight(1f), weight = FontWeight.SemiBold)
        Body(spend, weight = FontWeight.SemiBold)
    }
}
