package com.carvolf.carvolfbms.app.modules.reports

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.carvolf.carvolfbms.app.ghostm.GmIcons
import com.carvolf.carvolfbms.app.ghostm.GmTheme
import com.carvolf.carvolfbms.app.ghostm.components.AvatarSize
import com.carvolf.carvolfbms.app.ghostm.components.ButtonSize
import com.carvolf.carvolfbms.app.ghostm.components.GmAvatar
import com.carvolf.carvolfbms.app.ghostm.components.GmBarChart
import com.carvolf.carvolfbms.app.ghostm.components.GmButton
import com.carvolf.carvolfbms.app.ghostm.components.GmCard
import com.carvolf.carvolfbms.app.ghostm.components.GmDivider
import com.carvolf.carvolfbms.app.ghostm.components.GmIconText
import com.carvolf.carvolfbms.app.ghostm.components.GmIconTile
import com.carvolf.carvolfbms.app.ghostm.components.GmLegend
import com.carvolf.carvolfbms.app.ghostm.components.GmListRow
import com.carvolf.carvolfbms.app.ghostm.components.GmMeter
import com.carvolf.carvolfbms.app.ghostm.components.GmPage
import com.carvolf.carvolfbms.app.ghostm.components.GmPageColumn
import com.carvolf.carvolfbms.app.ghostm.components.GmProgressRing
import com.carvolf.carvolfbms.app.ghostm.components.GmStatCard
import com.carvolf.carvolfbms.app.ghostm.components.GmStatGrid
import com.carvolf.carvolfbms.app.ghostm.components.GmTopBar
import com.carvolf.carvolfbms.app.ghostm.components.series
import com.carvolf.carvolfbms.app.ghostm.tokens.GmIconSize
import com.carvolf.carvolfbms.app.ghostm.tokens.GmSpacing
import com.carvolf.carvolfbms.app.ghostm.tokens.GmType
import com.carvolf.carvolfbms.app.ghostm.tokens.Tone
import com.carvolf.carvolfbms.app.modules.LocalModuleNav
import com.carvolf.carvolfbms.app.modules.Module
import com.carvolf.carvolfbms.app.modules.ScreenDef
import com.carvolf.carvolfbms.app.ui.StatusBadge
import com.carvolf.carvolfbms.app.ui.Statuses

// Design: CRM Reference / "21 — Reports & Analytics (Mobile)". Sample data until the reports API exists.
val ReportsModule = Module(
    "21", "Reports & Analytics", GmIcons.ChartColumn,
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
    val colors = GmTheme.colors
    GmPage(topBar = { GmTopBar("Revenue Reports", onBack = nav::back, subtitle = "Comprehensive financial logs") }) {
        GmPageColumn {
            GmCard(contentPadding = false) {
                GmListRow(
                    "1 Oct 2024 – 31 Oct 2024",
                    description = "Report Period",
                    leading = { GmIconTile(GmIcons.CalendarDays) },
                    trailing = { Icon(GmIcons.ChevronDown, "Change period", tint = colors.textMuted, modifier = Modifier.size(GmIconSize.sm)) },
                    onClick = {},
                )
            }
            GmStatCard("Total Garage Revenue", "₹52,40,000", hint = "+14.8% vs last period", hintTone = Tone.Success, icon = GmIcons.ArrowUpRight)
            GmCard(title = "Revenue Split") {
                GmMeter("Parts Revenue", "₹26,45,000", 0.50f)
                GmMeter("Labor & Service Charge", "₹25,95,000", 0.49f)
            }
            GmCard(title = "Top Services by Revenue", contentPadding = false) {
                listOf(
                    "1. Full Synthetic Oil Change" to "₹14,20,000",
                    "2. Brake Pads Replacement" to "₹11,50,000",
                    "3. AC Gas Recharge" to "₹9,00,000",
                ).forEachIndexed { i, (service, amount) ->
                    if (i > 0) GmDivider()
                    GmListRow(service, titleStyle = GmType.body, trailing = { Text(amount, style = GmType.numeric, color = colors.textPrimary) })
                }
            }
            GmButton("Export Financial Report", onClick = {}, size = ButtonSize.Large, leadingIcon = GmIcons.Download, fullWidth = true)
        }
    }
}

/* ---------- 21.2 Workshop Reports ---------- */

@Composable
private fun WorkshopReportsScreen() {
    val nav = LocalModuleNav.current
    val colors = GmTheme.colors
    GmPage(topBar = { GmTopBar("Workshop Reports", onBack = nav::back, subtitle = "Service quality & bay efficiency") }) {
        GmPageColumn {
            GmStatGrid(content = listOf(
                { m -> GmStatCard("First-Time Fix Rate", "95.4%", m, hint = "Target: 92%", hintTone = Tone.Success) },
                { m -> GmStatCard("Bay Utilization", "78%", m, hint = "Optimal capacity", hintTone = Tone.Info) },
            ))
            GmCard(title = "Jobs Status Overview") {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.xl)) {
                    GmProgressRing(0.78f, contentDescription = "78% of bays actively servicing, 22% idle or empty", label = "78%")
                    Column(verticalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                        GmLegend("Active Servicing", colors.series(0), "78%")
                        GmLegend("Idle/Empty Bays", colors.muted, "22%")
                    }
                }
            }
            GmCard(title = "Top Technicians (October)", contentPadding = false) {
                listOf(Triple("Vikram Singh", "42 Jobs", "4.9"), Triple("Deepak Kumar", "38 Jobs", "4.8")).forEachIndexed { i, (name, jobs, rating) ->
                    if (i > 0) GmDivider()
                    GmListRow(
                        name,
                        description = jobs,
                        leading = { GmAvatar(name, size = AvatarSize.Medium) },
                        trailing = { GmIconText(GmIcons.Star, "$rating rating") },
                    )
                }
            }
            GmCard(title = "Consumable Parts Dispatched", contentPadding = false) {
                listOf("Engine Oil (5W-30 Synthetic)" to "142 Litres", "Front Brake Pads (Hyundai)" to "48 Units").forEachIndexed { i, (part, qty) ->
                    if (i > 0) GmDivider()
                    GmListRow(part, titleStyle = GmType.body, trailing = { Text(qty, style = GmType.numeric, color = colors.textPrimary) })
                }
            }
        }
    }
}

/* ---------- 21.3 Customer & Inventory Reports ---------- */

@Composable
private fun CustomerInventoryReportsScreen() {
    val nav = LocalModuleNav.current
    val colors = GmTheme.colors
    GmPage(topBar = { GmTopBar("Customer & Stock", onBack = nav::back, subtitle = "Audits and retention metrics") }) {
        GmPageColumn {
            GmStatGrid(content = listOf(
                { m -> GmStatCard("Total Customers", "2,840", m) },
                { m -> GmStatCard("Retention Rate", "78%", m) },
                { m -> GmStatCard("Low Stock Alerts", "3 Items", m, icon = GmIcons.TriangleAlert) },
            ))
            GmCard(title = "New Customers Trend") {
                GmBarChart(
                    listOf(40f, 50f, 48f, 62f, 78f), listOf("Jun", "Jul", "Aug", "Sep", "Oct"),
                    contentDescription = "New customers per month, June to October: 40, 50, 48, 62 and 78",
                    highlight = 4,
                )
            }
            GmCard(title = "Top Customers (High-Value)", contentPadding = false) {
                listOf("Rahul Sharma" to "₹42,500 spend", "Aditya Verma" to "₹36,200 spend").forEachIndexed { i, (name, spend) ->
                    if (i > 0) GmDivider()
                    GmListRow(
                        name,
                        leading = { GmAvatar(name, size = AvatarSize.Medium) },
                        trailing = { Text(spend, style = GmType.numeric, color = colors.textPrimary) },
                    )
                }
            }
            GmCard(
                title = "Critical Stock Alert",
                contentPadding = false,
                headerAction = { StatusBadge(Statuses.stockStatus, "low_stock") },
            ) {
                listOf("Cabin AC Filter (Hyundai)" to "6 units left", "Mobil 1 Synthetic Oil (5W-30)" to "12 L left").forEachIndexed { i, (part, left) ->
                    if (i > 0) GmDivider()
                    GmListRow(part, titleStyle = GmType.body, trailing = { Text(left, style = GmType.numeric, color = colors.errorText) })
                }
            }
        }
    }
}
