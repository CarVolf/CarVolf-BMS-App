package com.carvolf.carvolfbms.ui.screens.ai

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.carvolf.carvolfbms.ui.Cv
import com.carvolf.carvolfbms.ui.design.BarChart
import com.carvolf.carvolfbms.ui.design.Body
import com.carvolf.carvolfbms.ui.design.BottomSpace
import com.carvolf.carvolfbms.ui.design.Caption
import com.carvolf.carvolfbms.ui.design.CvCard
import com.carvolf.carvolfbms.ui.design.CvDropdown
import com.carvolf.carvolfbms.ui.design.CvScreen
import com.carvolf.carvolfbms.ui.design.DonutProgress
import com.carvolf.carvolfbms.ui.design.HairLine
import com.carvolf.carvolfbms.ui.design.IconBadge
import com.carvolf.carvolfbms.ui.design.KeyValueRow
import com.carvolf.carvolfbms.ui.design.NanoChip
import com.carvolf.carvolfbms.ui.design.PrimaryButton
import com.carvolf.carvolfbms.ui.design.SecondaryButton
import com.carvolf.carvolfbms.ui.design.SectionTitle
import com.carvolf.carvolfbms.ui.design.Tone
import com.carvolf.carvolfbms.ui.design.color
import com.carvolf.carvolfbms.ui.design.rememberFilter
import com.carvolf.carvolfbms.ui.nav.LocalNav
import com.carvolf.carvolfbms.ui.nav.Module
import com.carvolf.carvolfbms.ui.nav.ScreenDef

// Design: CRM Reference / "25 — AI & Automation (Mobile)". Mock data mirrors the design copy.
val AiModule = Module(
    "25", "AI & Automation", Icons.Outlined.Psychology,
    listOf(
        ScreenDef("25.1", "AI Dashboard") { AiDashboardScreen() },
        ScreenDef("25.2", "Predictive Maintenance") { PredictiveMaintenanceScreen() },
        ScreenDef("25.3", "AI Cost Estimation") { AiCostEstimationScreen() },
        ScreenDef("25.4", "Parts Recommendation") { PartsRecommendationScreen() },
        ScreenDef("25.5", "Smart Alerts") { SmartAlertsScreen() },
        ScreenDef("25.6", "Business Insights") { BusinessInsightsScreen() },
    ),
)

/* ---------- Private building blocks ---------- */

/** AI screen frame: header with the blue cpu badge, the long description as the first body line. */
@Composable
private fun AiScreen(title: String, description: String, content: @Composable () -> Unit) {
    CvScreen(title, trailing = { IconBadge(Icons.Outlined.Memory, Tone.Blue, 32.dp) }) {
        Caption(description)
        content()
        BottomSpace()
    }
}

@Composable
private fun CardHeading(text: String, modifier: Modifier = Modifier, color: Color = Cv.colors.text) =
    Text(text, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = color, modifier = modifier)

@Composable
private fun Dot(color: Color) = Box(Modifier.size(8.dp).clip(CircleShape).background(color))

/* ---------- 25.1 AI Dashboard ---------- */

private data class Insight(val kind: String, val time: String, val text: String, val confidence: String, val tone: Tone, val status: String, val target: String)

private val insights = listOf(
    Insight("Critical Anomaly", "Just now", "Predicted front brake pad replacement needed within 1,200 km — Honda City (MH-02-AB-1234)", "Confidence: 96%", Tone.Red, "Review", "25.2"),
    Insight("Optimization", "12m ago", "Auto-scheduled 4 low-priority service appointments for tomorrow's open morning slot", "Confidence: 92%", Tone.Green, "Applied", "25.6"),
    Insight("Cost Directive", "1h ago", "Flagged unusual labor time (4.2 hrs vs 1.8 hrs standard) on clutch plate overhaul estimate", "Confidence: 88%", Tone.Orange, "Flagged", "25.3"),
)

@Composable
fun AiDashboardScreen() {
    val c = Cv.colors
    val nav = LocalNav.current
    CvScreen("AI Operations Hub", back = false, trailing = { IconBadge(Icons.Outlined.Memory, Tone.Blue, 32.dp) }) {
        Caption("Enterprise machine learning models & automated workshop actions")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AiStat("Active Monitors", "1,247", "Stable", Modifier.weight(1f))
            AiStat("Predictions Generated", "56", "+12%", Modifier.weight(1f))
            AiStat("Prevented Breakdowns", "12", "-30% Downtime", Modifier.weight(1f))
        }
        CvCard(radius = 16.dp, color = c.primary.copy(alpha = 0.06f), border = c.primary.copy(alpha = 0.2f), onClick = { nav.open("25.6") }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Outlined.AutoAwesome, null, tint = c.primary, modifier = Modifier.size(18.dp))
                    CardHeading("Smart Recommendation", color = c.primary)
                }
                NanoChip("High Impact", Tone.Red)
            }
            Body("Workshop revenue is projected to rise by 14.2% next month. Tight suspension parts inventory is detected — reorder cycle recommended.")
        }
        SectionTitle("Live Insights Feed", "Alerts") { nav.open("25.5") }
        insights.forEach { i ->
            CvCard(radius = 16.dp, onClick = { nav.open(i.target) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Dot(i.tone.color())
                        CardHeading(i.kind)
                    }
                    Caption(i.time)
                }
                Body(i.text, color = c.subText)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Caption(i.confidence, Modifier.weight(1f))
                    NanoChip(i.status, Tone.Gray)
                }
            }
        }
        BottomSpace()
    }
}

@Composable
private fun AiStat(label: String, value: String, delta: String, modifier: Modifier) {
    val c = Cv.colors
    CvCard(modifier, padding = 12.dp, spacing = 4.dp) {
        Caption(label, maxLines = 2)
        Text(value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = c.text, maxLines = 1)
        Text(delta, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = c.green, maxLines = 1)
    }
}

/* ---------- 25.2 Predictive Maintenance ---------- */

private data class Prediction(val vehicle: String, val issue: String, val confidence: String, val cost: String, val risk: String, val tone: Tone)

private val predictions = listOf(
    Prediction("Honda City (MH-02-AB-1234)", "Front Brake Pads Wear", "96%", "₹4,500", "High Risk", Tone.Red),
    Prediction("Maruti Swift (MH-04-CD-5678)", "Clutch Overhaul Warning", "88%", "₹12,800", "Medium", Tone.Yellow),
    Prediction("BMW 3 Series (MH-12-EF-9012)", "Transmission Heat Spikes", "74%", "₹45,000", "High Risk", Tone.Red),
    Prediction("Hyundai i20 (MH-43-XY-3456)", "Suspension Bushing Play", "68%", "₹6,200", "Low", Tone.Gray),
)

@Composable
fun PredictiveMaintenanceScreen() {
    val c = Cv.colors
    val nav = LocalNav.current
    AiScreen("Predictive Diagnostics", "Telematics and history-based breakdown prediction analytics") {
        CvCard(radius = 16.dp) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                DonutProgress(0.669f, c.red, 80.dp, "66.9%")
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    CardHeading("Diagnostics Accuracy")
                    Caption("High confidence telemetry models aligned across 1.2k monitored vehicles.")
                }
            }
        }
        SectionTitle("Vehicles Requiring Prompt Attention")
        predictions.forEach { p ->
            CvCard(radius = 16.dp) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CardHeading(p.vehicle, Modifier.weight(1f))
                    NanoChip(p.risk, p.tone)
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Body("Predicted Issue: ${p.issue}", color = c.subText)
                    Caption("Confidence Rate: ${p.confidence}")
                }
                HairLine()
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(p.cost, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = c.primary, modifier = Modifier.weight(1f))
                    PrimaryButton("Get Estimate", Modifier.weight(1f)) { nav.open("25.3") }
                }
            }
        }
    }
}

/* ---------- 25.3 AI Cost Estimation ---------- */

@Composable
fun AiCostEstimationScreen() {
    val c = Cv.colors
    val nav = LocalNav.current
    AiScreen("AI Cost Estimation", "Generative cost suite based on garage feedback loops") {
        CvCard(radius = 16.dp) {
            CardHeading("Configure Estimate")
            CvDropdown(
                "Select Vehicle",
                listOf("Honda City (MH-02-AB-1234)", "Maruti Swift (MH-04-CD-5678)", "BMW 3 Series (MH-12-EF-9012)", "Hyundai i20 (MH-43-XY-3456)"),
            )
            CvDropdown(
                "Service",
                listOf("Front Brake Pad Replacement", "Clutch Plate Overhaul", "Suspension Bushing Replacement", "Transmission Fluid Flush"),
            )
            PrimaryButton("Generate AI Estimate", icon = Icons.Outlined.AutoAwesome)
        }
        CvCard(radius = 16.dp) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CardHeading("AI Generated Estimate Breakdown", Modifier.weight(1f))
                NanoChip("Optimized", Tone.Green)
            }
            Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                Text("₹4,500", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold), color = c.primary)
                Caption("Estimated Total", color = c.primary)
            }
            KeyValueRow("Spare Parts Cost", "₹3,200")
            KeyValueRow("Estimated Labor (1.8 Hrs)", "₹1,300")
            HairLine()
            KeyValueRow("Historical Manual Price", "₹5,100 (Avg)", valueColor = c.orange)
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(c.green.copy(alpha = 0.10f)).padding(12.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Outlined.AutoAwesome, null, tint = c.green, modifier = Modifier.size(16.dp))
                Text("AI saves ₹600 by optimizing active bay scheduling", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = c.green)
            }
        }
        SecondaryButton("View Recommended Parts", textColor = c.primary) { nav.open("25.4") }
    }
}

/* ---------- 25.4 Parts Recommendation ---------- */

private data class PartRec(val name: String, val note: String, val match: String, val matchTone: Tone, val stock: String, val inStock: Boolean, val price: String)

private val partRecs = listOf(
    PartRec("Semi-Met Front Brake Pads", "OEM Compatible - Honda", "98% Match", Tone.Green, "In Stock", true, "₹2,400"),
    PartRec("Premium Ceramic Pads", "Carbon Fiber upgrade", "Upgrade", Tone.Green, "2 Left", true, "₹4,100"),
    PartRec("Standard Organic Rotor Disc", "Slight wear risk detected", "Wear Risk", Tone.Red, "Out of Stock", false, "₹3,800"),
)

@Composable
fun PartsRecommendationScreen() {
    val c = Cv.colors
    AiScreen("AI Parts Suggestion", "Machine learning optimization of spare parts compatibility & stock") {
        CvCard(radius = 16.dp, padding = 12.dp) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Outlined.LocalShipping, null, tint = c.primary, modifier = Modifier.size(18.dp))
                Body("Honda City Diagnostics Job", Modifier.weight(1f), weight = FontWeight.Bold)
                NanoChip("WO-2024-0142", Tone.Gray)
            }
        }
        SectionTitle("AI-Recommended Spare Parts Queue")
        partRecs.forEach { p ->
            CvCard(radius = 16.dp) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CardHeading(p.name, Modifier.weight(1f))
                    NanoChip(p.match, p.matchTone)
                }
                Caption(p.note)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        p.stock, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (p.inStock) c.green else c.red, modifier = Modifier.weight(1f),
                    )
                    Body(p.price, weight = FontWeight.SemiBold)
                }
                HairLine()
                if (p.inStock) PrimaryButton("Add to Job Card")
                else SecondaryButton("Request Procurement", textColor = c.subText)
            }
        }
    }
}

/* ---------- 25.5 Smart Alerts ---------- */

private data class SmartAlert(val category: String, val icon: ImageVector, val severity: String, val tone: Tone, val title: String, val body: String, val action: String)

private val smartAlerts = listOf(
    SmartAlert(
        "Critical Failure Anomaly", Icons.Outlined.Warning, "Critical", Tone.Red, "Bay 3 Equipment Wear Risk",
        "Estimated hydraulic pump failure within 48 hours based on pressure telemetry cycles.", "Schedule Repair",
    ),
    SmartAlert(
        "Optimization Block", Icons.Outlined.Info, "Warning", Tone.Yellow, "Unusual Estimate Labor Cycle",
        "Flagged abnormal 5.5 hours clutch plate replacement for standard 2.2 hour job profile.", "Review Estimate",
    ),
    SmartAlert(
        "Inventory Running Tight", Icons.Outlined.ShowChart, "Info", Tone.Indigo, "Spare Paint Stock Limit",
        "Predictive burn rate triggers early reorder threshold to secure bulk vendor discount.", "Reorder Now",
    ),
)

@Composable
fun SmartAlertsScreen() {
    val c = Cv.colors
    AiScreen("AI Smart Alerts", "Automated event notifications, anomalies, and active workshop triggers") {
        val tab = rememberFilter(listOf("All Alerts", "Critical", "Warnings", "Info"))
        val shown = when (tab) {
            1 -> smartAlerts.filter { it.tone == Tone.Red }
            2 -> smartAlerts.filter { it.tone == Tone.Yellow }
            3 -> smartAlerts.filter { it.tone == Tone.Indigo }
            else -> smartAlerts
        }
        shown.forEach { a ->
            CvCard(radius = 16.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(a.icon, null, tint = a.tone.color(), modifier = Modifier.size(16.dp))
                        Caption(a.category, maxLines = 1)
                    }
                    NanoChip(a.severity, a.tone)
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    CardHeading(a.title)
                    Body(a.body, color = c.subText)
                }
                HairLine()
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SecondaryButton("Dismiss", Modifier.weight(1f), height = 44.dp)
                    PrimaryButton(a.action, Modifier.weight(1f))
                }
            }
        }
    }
}

/* ---------- 25.6 Business Insights ---------- */

private data class Directive(val priority: String, val impact: String, val tone: Tone, val title: String, val body: String, val action: String)

private val directives = listOf(
    Directive(
        "Priority #1", "High Impact", Tone.Green, "Target Paint and Body Detailing",
        "Heavy seasonal dust storms will trigger a 24% spike in minor detailing requests this month.", "Launch Campaign",
    ),
    Directive(
        "Priority #2", "Medium", Tone.Yellow, "Optimize Clutch Plate Spares",
        "Clutch spare usage is trending 15% higher than local warehouse stock buffers. Order now.", "Create Purchase Order",
    ),
)

@Composable
fun BusinessInsightsScreen() {
    val c = Cv.colors
    AiScreen("AI Business Insights", "Generative business forecasting & prescriptive directives") {
        CvCard(radius = 16.dp) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CardHeading("Monthly Revenue Forecast", Modifier.weight(1f))
                NanoChip("+14.2%", Tone.Green)
            }
            BarChart(listOf(40f, 56f, 70f, 92f), listOf("W1", "W2", "W3", "W4 (AI)"), c.primary, highlight = 3, height = 100.dp)
        }
        SectionTitle("Prescriptive AI Directives")
        directives.forEach { d ->
            CvCard(radius = 16.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Body(d.priority, Modifier.weight(1f), color = c.primary, weight = FontWeight.SemiBold)
                    NanoChip(d.impact, d.tone)
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    CardHeading(d.title)
                    Body(d.body, color = c.subText)
                }
                HairLine()
                PrimaryButton(d.action)
            }
        }
    }
}
