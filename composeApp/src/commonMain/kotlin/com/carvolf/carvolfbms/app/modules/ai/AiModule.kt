package com.carvolf.carvolfbms.app.modules.ai

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.carvolf.carvolfbms.app.ghostm.GmIcons
import com.carvolf.carvolfbms.app.ghostm.GmTheme
import com.carvolf.carvolfbms.app.ghostm.components.ButtonSize
import com.carvolf.carvolfbms.app.ghostm.components.ButtonVariant
import com.carvolf.carvolfbms.app.ghostm.components.GmAlert
import com.carvolf.carvolfbms.app.ghostm.components.GmBarChart
import com.carvolf.carvolfbms.app.ghostm.components.GmButton
import com.carvolf.carvolfbms.app.ghostm.components.GmCard
import com.carvolf.carvolfbms.app.ghostm.components.GmDivider
import com.carvolf.carvolfbms.app.ghostm.components.GmFieldGroup
import com.carvolf.carvolfbms.app.ghostm.components.GmFilterChip
import com.carvolf.carvolfbms.app.ghostm.components.GmIconButton
import com.carvolf.carvolfbms.app.ghostm.components.GmIconText
import com.carvolf.carvolfbms.app.ghostm.components.GmIconTile
import com.carvolf.carvolfbms.app.ghostm.components.GmKeyValue
import com.carvolf.carvolfbms.app.ghostm.components.GmOption
import com.carvolf.carvolfbms.app.ghostm.components.GmPage
import com.carvolf.carvolfbms.app.ghostm.components.GmPageColumn
import com.carvolf.carvolfbms.app.ghostm.components.GmPlate
import com.carvolf.carvolfbms.app.ghostm.components.GmProgressRing
import com.carvolf.carvolfbms.app.ghostm.components.GmSection
import com.carvolf.carvolfbms.app.ghostm.components.GmSelectField
import com.carvolf.carvolfbms.app.ghostm.components.GmStatCard
import com.carvolf.carvolfbms.app.ghostm.components.GmStatGrid
import com.carvolf.carvolfbms.app.ghostm.components.GmStatusBadge
import com.carvolf.carvolfbms.app.ghostm.components.GmTopBar
import com.carvolf.carvolfbms.app.ghostm.tokens.GmControlSize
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

// Design: CRM Reference / "25 — AI & Automation (Mobile)". Sample data until the AI services exist.
val AiModule = Module(
    "25", "AI & Automation", GmIcons.Brain,
    listOf(
        ScreenDef("25.1", "AI Dashboard") { AiDashboardScreen() },
        ScreenDef("25.2", "Predictive Maintenance") { PredictiveMaintenanceScreen() },
        ScreenDef("25.3", "AI Cost Estimation") { AiCostEstimationScreen() },
        ScreenDef("25.4", "Parts Recommendation") { PartsRecommendationScreen() },
        ScreenDef("25.5", "Smart Alerts") { SmartAlertsScreen() },
        ScreenDef("25.6", "Business Insights") { BusinessInsightsScreen() },
    ),
)

// Not in the web's status.ts yet: add it there, then move it to Statuses.
private val InsightState = localStatusGroup(
    "review" to ("Review" tone Tone.Neutral),
    "applied" to ("Applied" tone Tone.Neutral),
    "flagged" to ("Flagged" tone Tone.Neutral),
)

// Not in the web's status.ts yet: add it there, then move it to Statuses.
private val ImpactLevel = localStatusGroup(
    "high" to ("High Impact" tone Tone.Success),
    "medium" to ("Medium" tone Tone.Warning),
)

// Not in the web's status.ts yet: add it there, then move it to Statuses.
private val RiskLevel = localStatusGroup(
    "high" to ("High Risk" tone Tone.Error),
    "medium" to ("Medium" tone Tone.Warning),
    "low" to ("Low" tone Tone.Neutral),
)

// Not in the web's status.ts yet: add it there, then move it to Statuses.
private val PartFit = localStatusGroup(
    "best_match" to ("98% Match" tone Tone.Success),
    "upgrade" to ("Upgrade" tone Tone.Success),
    "wear_risk" to ("Wear Risk" tone Tone.Error),
)

/** AI screen frame: the top bar, then the screen's one-line description above its content. */
@Composable
private fun AiScreen(
    title: String, description: String, onBack: (() -> Unit)?,
    actions: @Composable RowScope.() -> Unit = {}, content: @Composable ColumnScope.() -> Unit,
) {
    GmPage(topBar = { GmTopBar(title, onBack = onBack, actions = actions) }) {
        GmPageColumn {
            Text(description, style = GmType.body, color = GmTheme.colors.textMuted)
            content()
        }
    }
}

/* ---------- 25.1 AI Dashboard ---------- */

private data class Insight(
    val kind: String, val icon: ImageVector, val tone: Tone, val time: String, val text: String,
    val confidence: String, val state: String, val target: String,
)

private val insights = listOf(
    Insight("Critical Anomaly", GmIcons.TriangleAlert, Tone.Error, "Just now", "Predicted front brake pad replacement needed within 1,200 km — Honda City (MH-02-AB-1234)", "Confidence: 96%", "review", "25.2"),
    Insight("Optimization", GmIcons.Sparkles, Tone.Success, "12m ago", "Auto-scheduled 4 low-priority service appointments for tomorrow's open morning slot", "Confidence: 92%", "applied", "25.6"),
    Insight("Cost Directive", GmIcons.IndianRupee, Tone.Warning, "1h ago", "Flagged unusual labor time (4.2 hrs vs 1.8 hrs standard) on clutch plate overhaul estimate", "Confidence: 88%", "flagged", "25.3"),
)

@Composable
private fun AiDashboardScreen() {
    val nav = LocalModuleNav.current
    val colors = GmTheme.colors
    AiScreen(
        "AI Operations Hub", "Enterprise machine learning models & automated workshop actions", onBack = null,
        actions = { GmIconButton(GmIcons.Bell, "Smart alerts", onClick = { nav.open("25.5") }) },
    ) {
        GmStatGrid(content = listOf(
            { m -> GmStatCard("Active Monitors", "1,247", m, hint = "Stable", icon = GmIcons.Cpu) },
            { m -> GmStatCard("Predictions Generated", "56", m, hint = "+12%", hintTone = Tone.Success, icon = GmIcons.ChartLine) },
            { m -> GmStatCard("Prevented Breakdowns", "12", m, hint = "-30% Downtime", hintTone = Tone.Success, icon = GmIcons.ShieldCheck) },
        ))
        GmCard(title = "Smart Recommendation", headerAction = { StatusBadge(ImpactLevel, "high", Modifier.padding(end = GmSpacing.sm)) }, onClick = { nav.open("25.6") }) {
            Text(
                "Workshop revenue is projected to rise by 14.2% next month. Tight suspension parts inventory is detected — reorder cycle recommended.",
                style = GmType.body, color = colors.textPrimary,
            )
        }
        GmSection("Live Insights Feed") {
            insights.forEach { i ->
                GmCard(onClick = { nav.open(i.target) }) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                        GmIconTile(i.icon, tone = i.tone, size = GmControlSize.sm)
                        Text(i.kind, style = GmType.label, color = colors.textPrimary, modifier = Modifier.weight(1f))
                        Text(i.time, style = GmType.bodySmall, color = colors.textMuted)
                    }
                    Text(i.text, style = GmType.body, color = colors.textSecondary)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(i.confidence, style = GmType.bodySmall, color = colors.textMuted, modifier = Modifier.weight(1f))
                        StatusBadge(InsightState, i.state)
                    }
                }
            }
        }
    }
}

/* ---------- 25.2 Predictive Maintenance ---------- */

private data class Prediction(val vehicle: String, val plate: String, val issue: String, val confidence: String, val cost: String, val risk: String)

private val predictions = listOf(
    Prediction("Honda City", "MH-02-AB-1234", "Front Brake Pads Wear", "96%", "₹4,500", "high"),
    Prediction("Maruti Swift", "MH-04-CD-5678", "Clutch Overhaul Warning", "88%", "₹12,800", "medium"),
    Prediction("BMW 3 Series", "MH-12-EF-9012", "Transmission Heat Spikes", "74%", "₹45,000", "high"),
    Prediction("Hyundai i20", "MH-43-XY-3456", "Suspension Bushing Play", "68%", "₹6,200", "low"),
)

@Composable
private fun PredictiveMaintenanceScreen() {
    val nav = LocalModuleNav.current
    val colors = GmTheme.colors
    AiScreen("Predictive Diagnostics", "Telematics and history-based breakdown prediction analytics", onBack = nav::back) {
        GmCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.lg)) {
                GmProgressRing(0.669f, contentDescription = "66.9% diagnostics accuracy", label = "66.9%")
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(GmSpacing.xs)) {
                    Text("Diagnostics Accuracy", style = GmType.h4, color = colors.textPrimary)
                    Text("High confidence telemetry models aligned across 1.2k monitored vehicles.", style = GmType.body, color = colors.textMuted)
                }
            }
        }
        GmSection("Vehicles Requiring Prompt Attention") {
            predictions.forEach { p ->
                GmCard(
                    title = p.vehicle,
                    headerAction = { StatusBadge(RiskLevel, p.risk, Modifier.padding(end = GmSpacing.sm)) },
                    footer = { GmButton("Get Estimate", onClick = { nav.open("25.3") }, variant = ButtonVariant.Outline) },
                ) {
                    GmPlate(p.plate)
                    GmKeyValue("Predicted Issue", p.issue)
                    GmKeyValue("Confidence Rate", p.confidence, numeric = true)
                    GmKeyValue("Estimated Cost", p.cost, numeric = true)
                }
            }
        }
    }
}

/* ---------- 25.3 AI Cost Estimation ---------- */

private val ESTIMATE_VEHICLES = listOf(
    "Honda City (MH-02-AB-1234)", "Maruti Swift (MH-04-CD-5678)", "BMW 3 Series (MH-12-EF-9012)", "Hyundai i20 (MH-43-XY-3456)",
).map { GmOption(it, it) }
private val ESTIMATE_SERVICES = listOf(
    "Front Brake Pad Replacement", "Clutch Plate Overhaul", "Suspension Bushing Replacement", "Transmission Fluid Flush",
).map { GmOption(it, it) }

@Composable
private fun AiCostEstimationScreen() {
    val nav = LocalModuleNav.current
    val colors = GmTheme.colors
    var vehicle by rememberSaveable { mutableStateOf<String?>(null) }
    var service by rememberSaveable { mutableStateOf<String?>(null) }
    AiScreen("AI Cost Estimation", "Generative cost suite based on garage feedback loops", onBack = nav::back) {
        GmCard(title = "Configure Estimate") {
            GmFieldGroup {
                GmSelectField(ESTIMATE_VEHICLES, vehicle, { vehicle = it }, label = "Select Vehicle")
                GmSelectField(ESTIMATE_SERVICES, service, { service = it }, label = "Service")
            }
            GmButton("Generate AI Estimate", onClick = {}, size = ButtonSize.Large, leadingIcon = GmIcons.Sparkles, fullWidth = true)
        }
        GmCard(title = "AI Generated Estimate Breakdown", headerAction = { GmStatusBadge("Optimized", Statuses.markerTone, Modifier.padding(end = GmSpacing.sm)) }) {
            Column(verticalArrangement = Arrangement.spacedBy(GmSpacing.xxs)) {
                Text("₹4,500", style = GmType.h1, color = colors.textPrimary)
                Text("Estimated Total", style = GmType.bodySmall, color = colors.textMuted)
            }
            GmKeyValue("Spare Parts Cost", "₹3,200", numeric = true)
            GmKeyValue("Estimated Labor (1.8 Hrs)", "₹1,300", numeric = true)
            GmDivider()
            GmKeyValue("Historical Manual Price", "₹5,100 (Avg)", numeric = true)
            GmAlert("AI saves ₹600 by optimizing active bay scheduling", tone = Tone.Success)
        }
        GmButton("View Recommended Parts", onClick = { nav.open("25.4") }, variant = ButtonVariant.Outline, fullWidth = true)
    }
}

/* ---------- 25.4 Parts Recommendation ---------- */

/** [fit] is a key of [PartFit], [stock] of Statuses.stockStatus; [left] is the count when stock is low. */
private data class PartRec(val name: String, val note: String, val fit: String, val stock: String, val left: Int?, val price: String)

private val partRecs = listOf(
    PartRec("Semi-Met Front Brake Pads", "OEM Compatible - Honda", "best_match", "in_stock", null, "₹2,400"),
    PartRec("Premium Ceramic Pads", "Carbon Fiber upgrade", "upgrade", "low_stock", 2, "₹4,100"),
    PartRec("Standard Organic Rotor Disc", "Slight wear risk detected", "wear_risk", "out_of_stock", null, "₹3,800"),
)

@Composable
private fun PartsRecommendationScreen() {
    val nav = LocalModuleNav.current
    val colors = GmTheme.colors
    AiScreen("AI Parts Suggestion", "Machine learning optimization of spare parts compatibility & stock", onBack = nav::back) {
        GmCard(title = "Honda City Diagnostics Job", compact = true) {
            GmKeyValue("Work Order", "WO-2024-0142", mono = true)
        }
        GmSection("AI-Recommended Spare Parts Queue") {
            partRecs.forEach { p ->
                val inStock = p.stock != "out_of_stock"
                GmCard(
                    title = p.name,
                    description = p.note,
                    headerAction = { StatusBadge(PartFit, p.fit, Modifier.padding(end = GmSpacing.sm)) },
                    footer = {
                        if (inStock) GmButton("Add to Job Card", onClick = {}, variant = ButtonVariant.Outline, leadingIcon = GmIcons.Plus)
                        else GmButton("Request Procurement", onClick = {}, variant = ButtonVariant.Ghost)
                    },
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                        StatusBadge(Statuses.stockStatus, p.stock)
                        if (p.left != null) Text("${p.left} left", style = GmType.bodySmall, color = colors.textMuted)
                    }
                    GmKeyValue("Price", p.price, numeric = true)
                }
            }
        }
    }
}

/* ---------- 25.5 Smart Alerts ---------- */

/** [severity] is a key of Statuses.severityTag. */
private data class SmartAlert(val category: String, val icon: ImageVector, val severity: String, val title: String, val body: String, val action: String)

private val smartAlerts = listOf(
    SmartAlert(
        "Critical Failure Anomaly", GmIcons.TriangleAlert, "critical", "Bay 3 Equipment Wear Risk",
        "Estimated hydraulic pump failure within 48 hours based on pressure telemetry cycles.", "Schedule Repair",
    ),
    SmartAlert(
        "Optimization Block", GmIcons.Info, "warning", "Unusual Estimate Labor Cycle",
        "Flagged abnormal 5.5 hours clutch plate replacement for standard 2.2 hour job profile.", "Review Estimate",
    ),
    SmartAlert(
        "Inventory Running Tight", GmIcons.ChartLine, "info", "Spare Paint Stock Limit",
        "Predictive burn rate triggers early reorder threshold to secure bulk vendor discount.", "Reorder Now",
    ),
)

@Composable
private fun SmartAlertsScreen() {
    val nav = LocalModuleNav.current
    val colors = GmTheme.colors
    var filter by rememberSaveable { mutableStateOf<String?>(null) }
    AiScreen("AI Smart Alerts", "Automated event notifications, anomalies, and active workshop triggers", onBack = nav::back) {
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
            GmFilterChip("All Alerts", selected = filter == null, onClick = { filter = null }, count = smartAlerts.size)
            listOf("critical", "warning", "info").forEach { key ->
                GmFilterChip(Statuses.severityTag.label(key), selected = filter == key, onClick = { filter = key }, count = smartAlerts.count { it.severity == key })
            }
        }
        smartAlerts.filter { filter == null || it.severity == filter }.forEach { a ->
            GmCard(
                title = a.title,
                headerAction = { StatusBadge(Statuses.severityTag, a.severity, Modifier.padding(end = GmSpacing.sm)) },
                footer = {
                    GmButton("Dismiss", onClick = {}, variant = ButtonVariant.Ghost)
                    GmButton(a.action, onClick = {}, variant = ButtonVariant.Outline)
                },
            ) {
                GmIconText(a.icon, a.category)
                Text(a.body, style = GmType.body, color = colors.textSecondary)
            }
        }
    }
}

/* ---------- 25.6 Business Insights ---------- */

private data class Directive(val priority: String, val impact: String, val title: String, val body: String, val action: String)

private val directives = listOf(
    Directive(
        "Priority #1", "high", "Target Paint and Body Detailing",
        "Heavy seasonal dust storms will trigger a 24% spike in minor detailing requests this month.", "Launch Campaign",
    ),
    Directive(
        "Priority #2", "medium", "Optimize Clutch Plate Spares",
        "Clutch spare usage is trending 15% higher than local warehouse stock buffers. Order now.", "Create Purchase Order",
    ),
)

@Composable
private fun BusinessInsightsScreen() {
    val nav = LocalModuleNav.current
    val colors = GmTheme.colors
    AiScreen("AI Business Insights", "Generative business forecasting & prescriptive directives", onBack = nav::back) {
        GmCard(
            title = "Monthly Revenue Forecast",
            headerAction = { Text("+14.2%", style = GmType.numeric, color = colors.successText, modifier = Modifier.padding(end = GmSpacing.sm)) },
        ) {
            GmBarChart(
                listOf(40f, 56f, 70f, 92f), listOf("W1", "W2", "W3", "W4 (AI)"),
                contentDescription = "Weekly revenue forecast: week 1 40, week 2 56, week 3 70, week 4 AI forecast 92, up 14.2%",
                highlight = 3,
            )
        }
        GmSection("Prescriptive AI Directives") {
            directives.forEach { d ->
                GmCard(
                    title = d.title,
                    description = d.priority,
                    headerAction = { StatusBadge(ImpactLevel, d.impact, Modifier.padding(end = GmSpacing.sm)) },
                    footer = { GmButton(d.action, onClick = {}, variant = ButtonVariant.Outline) },
                ) {
                    Text(d.body, style = GmType.body, color = colors.textSecondary)
                }
            }
        }
    }
}
