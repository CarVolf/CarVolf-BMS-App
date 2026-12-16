package com.carvolf.carvolfbms.app.modules.ai

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ShowChart
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CurrencyRupee
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.WarningAmber
import com.carvolf.carvolfbms.app.design.components.ButtonWithIconPadding
import com.carvolf.carvolfbms.app.design.components.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import com.carvolf.carvolfbms.app.design.components.OutlinedButton
import androidx.compose.material3.Text
import com.carvolf.carvolfbms.app.design.components.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.carvolf.carvolfbms.app.design.components.AppScreen
import com.carvolf.carvolfbms.app.design.components.BarChart
import com.carvolf.carvolfbms.app.design.components.IconText
import com.carvolf.carvolfbms.app.design.components.IconTile
import com.carvolf.carvolfbms.app.design.components.InlineAlert
import com.carvolf.carvolfbms.app.design.components.KeyValueRow
import com.carvolf.carvolfbms.app.design.components.NumberPlate
import com.carvolf.carvolfbms.app.design.components.Option
import com.carvolf.carvolfbms.app.design.components.PageSection
import com.carvolf.carvolfbms.app.design.components.ProgressRing
import com.carvolf.carvolfbms.app.design.components.ScreenColumn
import com.carvolf.carvolfbms.app.design.components.ScreenTopBar
import com.carvolf.carvolfbms.app.design.components.SectionCard
import com.carvolf.carvolfbms.app.design.components.SelectField
import com.carvolf.carvolfbms.app.design.components.StatCard
import com.carvolf.carvolfbms.app.design.components.StatGrid
import com.carvolf.carvolfbms.app.design.components.StatusBadge as ToneStatusBadge
import com.carvolf.carvolfbms.app.design.theme.Spacing
import com.carvolf.carvolfbms.app.design.theme.Tone
import com.carvolf.carvolfbms.app.design.theme.carVolf
import com.carvolf.carvolfbms.app.design.theme.tabular
import com.carvolf.carvolfbms.app.modules.LocalModuleNav
import com.carvolf.carvolfbms.app.modules.Module
import com.carvolf.carvolfbms.app.modules.ScreenDef
import com.carvolf.carvolfbms.app.ui.StatusBadge
import com.carvolf.carvolfbms.app.ui.Statuses
import com.carvolf.carvolfbms.app.ui.localStatusGroup
import com.carvolf.carvolfbms.app.ui.tone

// Design: CRM Reference / "25 — AI & Automation (Mobile)". Sample data until the AI services exist.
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
    AppScreen(topBar = { ScreenTopBar(title, onBack = onBack, actions = actions) }) {
        ScreenColumn {
            Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
    Insight("Critical Anomaly", Icons.Outlined.WarningAmber, Tone.Error, "Just now", "Predicted front brake pad replacement needed within 1,200 km — Honda City (MH-02-AB-1234)", "Confidence: 96%", "review", "25.2"),
    Insight("Optimization", Icons.Outlined.AutoAwesome, Tone.Success, "12m ago", "Auto-scheduled 4 low-priority service appointments for tomorrow's open morning slot", "Confidence: 92%", "applied", "25.6"),
    Insight("Cost Directive", Icons.Outlined.CurrencyRupee, Tone.Warning, "1h ago", "Flagged unusual labor time (4.2 hrs vs 1.8 hrs standard) on clutch plate overhaul estimate", "Confidence: 88%", "flagged", "25.3"),
)

@Composable
private fun AiDashboardScreen() {
    val nav = LocalModuleNav.current
    AiScreen(
        "AI Operations Hub", "Enterprise machine learning models & automated workshop actions", onBack = null,
        actions = { IconButton(onClick = { nav.open("25.5") }) { Icon(Icons.Outlined.Notifications, contentDescription = "Smart alerts") } },
    ) {
        StatGrid(content = listOf(
            { m -> StatCard("Active Monitors", "1,247", m, hint = "Stable", icon = Icons.Outlined.Memory) },
            { m -> StatCard("Predictions Generated", "56", m, hint = "+12%", hintTone = Tone.Success, icon = Icons.AutoMirrored.Outlined.ShowChart) },
            { m -> StatCard("Prevented Breakdowns", "12", m, hint = "-30% Downtime", hintTone = Tone.Success, icon = Icons.Outlined.VerifiedUser) },
        ))
        SectionCard(title = "Smart Recommendation", headerAction = { StatusBadge(ImpactLevel, "high", Modifier.padding(end = Spacing.sm)) }, onClick = { nav.open("25.6") }) {
            Text(
                "Workshop revenue is projected to rise by 14.2% next month. Tight suspension parts inventory is detected — reorder cycle recommended.",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface,
            )
        }
        PageSection("Live Insights Feed") {
            insights.forEach { i ->
                SectionCard(onClick = { nav.open(i.target) }) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        IconTile(i.icon, tone = i.tone, size = 32.dp)
                        Text(i.kind, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                        Text(i.time, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(i.text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(i.confidence, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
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
    AiScreen("Predictive Diagnostics", "Telematics and history-based breakdown prediction analytics", onBack = nav::back) {
        SectionCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                ProgressRing(0.669f, contentDescription = "66.9% diagnostics accuracy", label = "66.9%")
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    Text("Diagnostics Accuracy", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    Text("High confidence telemetry models aligned across 1.2k monitored vehicles.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        PageSection("Vehicles Requiring Prompt Attention") {
            predictions.forEach { p ->
                SectionCard(
                    title = p.vehicle,
                    headerAction = { StatusBadge(RiskLevel, p.risk, Modifier.padding(end = Spacing.sm)) },
                    footer = { OutlinedButton(onClick = { nav.open("25.3") }) { Text("Get Estimate") } },
                ) {
                    NumberPlate(p.plate)
                    KeyValueRow("Predicted Issue", p.issue)
                    KeyValueRow("Confidence Rate", p.confidence, numeric = true)
                    KeyValueRow("Estimated Cost", p.cost, numeric = true)
                }
            }
        }
    }
}

/* ---------- 25.3 AI Cost Estimation ---------- */

private val ESTIMATE_VEHICLES = listOf(
    "Honda City (MH-02-AB-1234)", "Maruti Swift (MH-04-CD-5678)", "BMW 3 Series (MH-12-EF-9012)", "Hyundai i20 (MH-43-XY-3456)",
).map { Option(it, it) }
private val ESTIMATE_SERVICES = listOf(
    "Front Brake Pad Replacement", "Clutch Plate Overhaul", "Suspension Bushing Replacement", "Transmission Fluid Flush",
).map { Option(it, it) }

@Composable
private fun AiCostEstimationScreen() {
    val nav = LocalModuleNav.current
    var vehicle by rememberSaveable { mutableStateOf<String?>(null) }
    var service by rememberSaveable { mutableStateOf<String?>(null) }
    AiScreen("AI Cost Estimation", "Generative cost suite based on garage feedback loops", onBack = nav::back) {
        SectionCard(title = "Configure Estimate") {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.field)) {
                SelectField(ESTIMATE_VEHICLES, vehicle, { vehicle = it }, label = "Select Vehicle")
                SelectField(ESTIMATE_SERVICES, service, { service = it }, label = "Service")
            }
            Button(onClick = {}, modifier = Modifier.fillMaxWidth(), contentPadding = ButtonWithIconPadding) {
                Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
                Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                Text("Generate AI Estimate")
            }
        }
        SectionCard(title = "AI Generated Estimate Breakdown", headerAction = { ToneStatusBadge("Optimized", Statuses.markerTone, Modifier.padding(end = Spacing.sm)) }) {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
                Text("₹4,500", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
                Text("Estimated Total", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            KeyValueRow("Spare Parts Cost", "₹3,200", numeric = true)
            KeyValueRow("Estimated Labor (1.8 Hrs)", "₹1,300", numeric = true)
            HorizontalDivider()
            KeyValueRow("Historical Manual Price", "₹5,100 (Avg)", numeric = true)
            InlineAlert("AI saves ₹600 by optimizing active bay scheduling", tone = Tone.Success)
        }
        OutlinedButton(onClick = { nav.open("25.4") }, modifier = Modifier.fillMaxWidth()) { Text("View Recommended Parts") }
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
    AiScreen("AI Parts Suggestion", "Machine learning optimization of spare parts compatibility & stock", onBack = nav::back) {
        SectionCard(title = "Honda City Diagnostics Job", compact = true) {
            KeyValueRow("Work Order", "WO-2024-0142", mono = true)
        }
        PageSection("AI-Recommended Spare Parts Queue") {
            partRecs.forEach { p ->
                val inStock = p.stock != "out_of_stock"
                SectionCard(
                    title = p.name,
                    description = p.note,
                    headerAction = { StatusBadge(PartFit, p.fit, Modifier.padding(end = Spacing.sm)) },
                    footer = {
                        if (inStock) {
                            OutlinedButton(onClick = {}, contentPadding = ButtonWithIconPadding) {
                                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
                                Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                                Text("Add to Job Card")
                            }
                        } else {
                            TextButton(onClick = {}) { Text("Request Procurement") }
                        }
                    },
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        StatusBadge(Statuses.stockStatus, p.stock)
                        if (p.left != null) Text("${p.left} left", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    KeyValueRow("Price", p.price, numeric = true)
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
        "Critical Failure Anomaly", Icons.Outlined.WarningAmber, "critical", "Bay 3 Equipment Wear Risk",
        "Estimated hydraulic pump failure within 48 hours based on pressure telemetry cycles.", "Schedule Repair",
    ),
    SmartAlert(
        "Optimization Block", Icons.Outlined.Info, "warning", "Unusual Estimate Labor Cycle",
        "Flagged abnormal 5.5 hours clutch plate replacement for standard 2.2 hour job profile.", "Review Estimate",
    ),
    SmartAlert(
        "Inventory Running Tight", Icons.AutoMirrored.Outlined.ShowChart, "info", "Spare Paint Stock Limit",
        "Predictive burn rate triggers early reorder threshold to secure bulk vendor discount.", "Reorder Now",
    ),
)

@Composable
private fun SmartAlertsScreen() {
    val nav = LocalModuleNav.current
    var filter by rememberSaveable { mutableStateOf<String?>(null) }
    AiScreen("AI Smart Alerts", "Automated event notifications, anomalies, and active workshop triggers", onBack = nav::back) {
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            FilterChip(selected = filter == null, onClick = { filter = null }, label = { Text("All Alerts (${smartAlerts.size})") })
            listOf("critical", "warning", "info").forEach { key ->
                FilterChip(
                    selected = filter == key,
                    onClick = { filter = key },
                    label = { Text("${Statuses.severityTag.label(key)} (${smartAlerts.count { it.severity == key }})") },
                )
            }
        }
        smartAlerts.filter { filter == null || it.severity == filter }.forEach { a ->
            SectionCard(
                title = a.title,
                headerAction = { StatusBadge(Statuses.severityTag, a.severity, Modifier.padding(end = Spacing.sm)) },
                footer = {
                    TextButton(onClick = {}) { Text("Dismiss") }
                    OutlinedButton(onClick = {}) { Text(a.action) }
                },
            ) {
                IconText(a.icon, a.category)
                Text(a.body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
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
    AiScreen("AI Business Insights", "Generative business forecasting & prescriptive directives", onBack = nav::back) {
        SectionCard(
            title = "Monthly Revenue Forecast",
            headerAction = { Text("+14.2%", style = MaterialTheme.typography.bodyMedium.tabular(), color = MaterialTheme.carVolf.successText, modifier = Modifier.padding(end = Spacing.sm)) },
        ) {
            BarChart(
                listOf(40f, 56f, 70f, 92f), listOf("W1", "W2", "W3", "W4 (AI)"),
                contentDescription = "Weekly revenue forecast: week 1 40, week 2 56, week 3 70, week 4 AI forecast 92, up 14.2%",
                highlight = 3,
            )
        }
        PageSection("Prescriptive AI Directives") {
            directives.forEach { d ->
                SectionCard(
                    title = d.title,
                    description = d.priority,
                    headerAction = { StatusBadge(ImpactLevel, d.impact, Modifier.padding(end = Spacing.sm)) },
                    footer = { OutlinedButton(onClick = {}) { Text(d.action) } },
                ) {
                    Text(d.body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}
