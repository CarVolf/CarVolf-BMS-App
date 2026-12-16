package com.carvolf.carvolfbms.app.modules.reports

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.NorthEast
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.WarningAmber
import com.carvolf.carvolfbms.app.design.components.ButtonWithIconPadding
import com.carvolf.carvolfbms.app.design.components.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.carvolf.carvolfbms.app.design.components.AppScreen
import com.carvolf.carvolfbms.app.design.components.Avatar
import com.carvolf.carvolfbms.app.design.components.AvatarSize
import com.carvolf.carvolfbms.app.design.components.BarChart
import com.carvolf.carvolfbms.app.design.components.ChartLegend
import com.carvolf.carvolfbms.app.design.components.IconText
import com.carvolf.carvolfbms.app.design.components.IconTile
import com.carvolf.carvolfbms.app.design.components.Meter
import com.carvolf.carvolfbms.app.design.components.ProgressRing
import com.carvolf.carvolfbms.app.design.components.ScreenColumn
import com.carvolf.carvolfbms.app.design.components.ScreenTopBar
import com.carvolf.carvolfbms.app.design.components.SectionCard
import com.carvolf.carvolfbms.app.design.components.StatCard
import com.carvolf.carvolfbms.app.design.components.StatGrid
import com.carvolf.carvolfbms.app.design.components.series
import com.carvolf.carvolfbms.app.design.theme.IconSize
import com.carvolf.carvolfbms.app.design.theme.Spacing
import com.carvolf.carvolfbms.app.design.theme.Tone
import com.carvolf.carvolfbms.app.design.theme.carVolf
import com.carvolf.carvolfbms.app.design.theme.tabular
import com.carvolf.carvolfbms.app.modules.LocalModuleNav
import com.carvolf.carvolfbms.app.modules.Module
import com.carvolf.carvolfbms.app.modules.ScreenDef
import com.carvolf.carvolfbms.app.ui.StatusBadge
import com.carvolf.carvolfbms.app.ui.Statuses

// Design: CRM Reference / "21 — Reports & Analytics (Mobile)". Sample data until the reports API exists.
val ReportsModule = Module(
    "21", "Reports & Analytics", Icons.Outlined.BarChart,
    listOf(
        ScreenDef("21.1", "Revenue Reports") { RevenueReportsScreen() },
        ScreenDef("21.2", "Workshop Reports") { WorkshopReportsScreen() },
        ScreenDef("21.3", "Customer & Inventory Reports") { CustomerInventoryReportsScreen() },
    ),
)

/* ---------- 21.1 Revenue Reports ---------- */

@Composable
private fun RevenueReportsScreen() {
    val nav = LocalModuleNav.current
    AppScreen(topBar = { ScreenTopBar("Revenue Reports", onBack = nav::back, subtitle = "Comprehensive financial logs") }) {
        ScreenColumn {
            SectionCard(contentPadding = false) {
                ListItem(
                    headlineContent = { Text("1 Oct 2024 – 31 Oct 2024") },
                    supportingContent = { Text("Report Period") },
                    leadingContent = { IconTile(Icons.Outlined.CalendarMonth) },
                    trailingContent = { Icon(Icons.Outlined.ExpandMore, "Change period", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(IconSize.sm)) },
                    modifier = Modifier.clickable {},
                )
            }
            StatCard("Total Garage Revenue", "₹52,40,000", hint = "+14.8% vs last period", hintTone = Tone.Success, icon = Icons.Outlined.NorthEast)
            SectionCard(title = "Revenue Split") {
                Meter("Parts Revenue", "₹26,45,000", 0.50f)
                Meter("Labor & Service Charge", "₹25,95,000", 0.49f)
            }
            SectionCard(title = "Top Services by Revenue", contentPadding = false) {
                listOf(
                    "1. Full Synthetic Oil Change" to "₹14,20,000",
                    "2. Brake Pads Replacement" to "₹11,50,000",
                    "3. AC Gas Recharge" to "₹9,00,000",
                ).forEachIndexed { i, (service, amount) ->
                    if (i > 0) HorizontalDivider()
                    ListItem(
                        headlineContent = { Text(service, style = MaterialTheme.typography.bodyMedium) },
                        trailingContent = { Text(amount, style = MaterialTheme.typography.bodyMedium.tabular(), color = MaterialTheme.colorScheme.onSurface) },
                    )
                }
            }
            Button(onClick = {}, modifier = Modifier.fillMaxWidth(), contentPadding = ButtonWithIconPadding) {
                Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
                Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                Text("Export Financial Report")
            }
        }
    }
}

/* ---------- 21.2 Workshop Reports ---------- */

@Composable
private fun WorkshopReportsScreen() {
    val nav = LocalModuleNav.current
    AppScreen(topBar = { ScreenTopBar("Workshop Reports", onBack = nav::back, subtitle = "Service quality & bay efficiency") }) {
        ScreenColumn {
            StatGrid(content = listOf(
                { m -> StatCard("First-Time Fix Rate", "95.4%", m, hint = "Target: 92%", hintTone = Tone.Success) },
                { m -> StatCard("Bay Utilization", "78%", m, hint = "Optimal capacity", hintTone = Tone.Info) },
            ))
            SectionCard(title = "Jobs Status Overview") {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.lg)) {
                    ProgressRing(0.78f, contentDescription = "78% of bays actively servicing, 22% idle or empty", label = "78%")
                    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        ChartLegend("Active Servicing", MaterialTheme.carVolf.series(0), "78%")
                        ChartLegend("Idle/Empty Bays", MaterialTheme.colorScheme.surfaceVariant, "22%")
                    }
                }
            }
            SectionCard(title = "Top Technicians (October)", contentPadding = false) {
                listOf(Triple("Vikram Singh", "42 Jobs", "4.9"), Triple("Deepak Kumar", "38 Jobs", "4.8")).forEachIndexed { i, (name, jobs, rating) ->
                    if (i > 0) HorizontalDivider()
                    ListItem(
                        headlineContent = { Text(name) },
                        supportingContent = { Text(jobs) },
                        leadingContent = { Avatar(name, size = AvatarSize.Medium) },
                        trailingContent = { IconText(Icons.Outlined.StarOutline, "$rating rating") },
                    )
                }
            }
            SectionCard(title = "Consumable Parts Dispatched", contentPadding = false) {
                listOf("Engine Oil (5W-30 Synthetic)" to "142 Litres", "Front Brake Pads (Hyundai)" to "48 Units").forEachIndexed { i, (part, qty) ->
                    if (i > 0) HorizontalDivider()
                    ListItem(
                        headlineContent = { Text(part, style = MaterialTheme.typography.bodyMedium) },
                        trailingContent = { Text(qty, style = MaterialTheme.typography.bodyMedium.tabular(), color = MaterialTheme.colorScheme.onSurface) },
                    )
                }
            }
        }
    }
}

/* ---------- 21.3 Customer & Inventory Reports ---------- */

@Composable
private fun CustomerInventoryReportsScreen() {
    val nav = LocalModuleNav.current
    AppScreen(topBar = { ScreenTopBar("Customer & Stock", onBack = nav::back, subtitle = "Audits and retention metrics") }) {
        ScreenColumn {
            StatGrid(content = listOf(
                { m -> StatCard("Total Customers", "2,840", m) },
                { m -> StatCard("Retention Rate", "78%", m) },
                { m -> StatCard("Low Stock Alerts", "3 Items", m, icon = Icons.Outlined.WarningAmber) },
            ))
            SectionCard(title = "New Customers Trend") {
                BarChart(
                    listOf(40f, 50f, 48f, 62f, 78f), listOf("Jun", "Jul", "Aug", "Sep", "Oct"),
                    contentDescription = "New customers per month, June to October: 40, 50, 48, 62 and 78",
                    highlight = 4,
                )
            }
            SectionCard(title = "Top Customers (High-Value)", contentPadding = false) {
                listOf("Rahul Sharma" to "₹42,500 spend", "Aditya Verma" to "₹36,200 spend").forEachIndexed { i, (name, spend) ->
                    if (i > 0) HorizontalDivider()
                    ListItem(
                        headlineContent = { Text(name) },
                        leadingContent = { Avatar(name, size = AvatarSize.Medium) },
                        trailingContent = { Text(spend, style = MaterialTheme.typography.bodyMedium.tabular(), color = MaterialTheme.colorScheme.onSurface) },
                    )
                }
            }
            SectionCard(
                title = "Critical Stock Alert",
                contentPadding = false,
                headerAction = { StatusBadge(Statuses.stockStatus, "low_stock") },
            ) {
                listOf("Cabin AC Filter (Hyundai)" to "6 units left", "Mobil 1 Synthetic Oil (5W-30)" to "12 L left").forEachIndexed { i, (part, left) ->
                    if (i > 0) HorizontalDivider()
                    ListItem(
                        headlineContent = { Text(part, style = MaterialTheme.typography.bodyMedium) },
                        trailingContent = { Text(left, style = MaterialTheme.typography.bodyMedium.tabular(), color = MaterialTheme.colorScheme.error) },
                    )
                }
            }
        }
    }
}
