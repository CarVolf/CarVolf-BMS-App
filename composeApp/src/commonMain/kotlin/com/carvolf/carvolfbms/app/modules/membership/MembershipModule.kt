package com.carvolf.carvolfbms.app.modules.membership

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CurrencyRupee
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import com.carvolf.carvolfbms.app.design.components.ButtonWithIconPadding
import com.carvolf.carvolfbms.app.design.components.OutlinedButton
import androidx.compose.material3.Text
import com.carvolf.carvolfbms.app.design.components.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import com.carvolf.carvolfbms.app.design.components.AppScreen
import com.carvolf.carvolfbms.app.design.components.Avatar
import com.carvolf.carvolfbms.app.design.components.AvatarSize
import com.carvolf.carvolfbms.app.design.components.BarChart
import com.carvolf.carvolfbms.app.design.components.Meter
import com.carvolf.carvolfbms.app.design.components.PageSection
import com.carvolf.carvolfbms.app.design.components.ScreenColumn
import com.carvolf.carvolfbms.app.design.components.ScreenTopBar
import com.carvolf.carvolfbms.app.design.components.SectionCard
import com.carvolf.carvolfbms.app.design.components.StatCard
import com.carvolf.carvolfbms.app.design.components.StatGrid
import com.carvolf.carvolfbms.app.design.components.StatusBadge as ToneStatusBadge
import com.carvolf.carvolfbms.app.design.theme.IconSize
import com.carvolf.carvolfbms.app.design.theme.Spacing
import com.carvolf.carvolfbms.app.design.theme.carVolf
import com.carvolf.carvolfbms.app.design.theme.tabular
import com.carvolf.carvolfbms.app.modules.LocalModuleNav
import com.carvolf.carvolfbms.app.modules.Module
import com.carvolf.carvolfbms.app.modules.ScreenDef
import com.carvolf.carvolfbms.app.ui.StatusBadge
import com.carvolf.carvolfbms.app.ui.Statuses

// Design: CRM Reference / "17 — Membership & Loyalty (Mobile)". Sample data until the membership API exists.
val MembershipModule = Module(
    "17", "Membership & Loyalty", Icons.Outlined.Badge,
    listOf(
        ScreenDef("17.1", "Membership Dashboard") { MembershipDashboardScreen() },
        ScreenDef("17.2", "Membership Plans") { MembershipPlansScreen() },
        ScreenDef("17.3", "Member Details") { MemberDetailsScreen() },
    ),
)

// A membership tier names a fact about the member, not a state, so it is a marker badge.

/* ---------- 17.1 Membership Dashboard ---------- */

private val tierCounts = listOf("Platinum" to "195", "Gold" to "280", "Silver" to "120", "Basic" to "450")

@Composable
private fun MembershipDashboardScreen() {
    val nav = LocalModuleNav.current
    AppScreen(topBar = { ScreenTopBar("Membership", onBack = nav::back, subtitle = "Track loyalty contracts & annual tiers") }) {
        ScreenColumn {
            PageSection("Plan Distribution") {
                StatGrid(content = tierCounts.map { (tier, count) ->
                    @Composable { m: Modifier -> StatCard(tier, count, m, hint = "Members", onClick = { nav.open("17.2") }) }
                })
            }
            SectionCard {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    Text("Membership Revenue", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("₹12,40,000", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
                    Text("+12% vs last month", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.carVolf.successText)
                }
            }
            SectionCard(title = "New Subscribers") {
                BarChart(
                    values = listOf(13f, 19f, 30f, 20f, 23f, 40f, 57f, 60f, 50f, 63f),
                    labels = emptyList(),
                    contentDescription = "New subscribers over the last ten periods: 13, 19, 30, 20, 23, 40, 57, 60, 50 and 63.",
                )
            }
        }
    }
}

/* ---------- 17.2 Membership Plans ---------- */

private data class Plan(val name: String, val price: String, val members: String, val popular: Boolean, val benefits: List<String>)

private val plans = listOf(
    Plan(
        "Silver", "₹4,999", "120 members", false,
        listOf("25% discount on Labour Charges", "Priority booking window", "Free health check (2x/yr)"),
    ),
    Plan(
        "Gold", "₹9,999", "280 members", true,
        listOf("50% discount on Labour Charges", "10% discount on Spare Parts", "Priority + Express delivery", "Free health check (4x/yr)"),
    ),
)

@Composable
private fun MembershipPlansScreen() {
    val nav = LocalModuleNav.current
    AppScreen(topBar = { ScreenTopBar("Membership Plans", onBack = nav::back, subtitle = "Configure tier values & benefits") }) {
        ScreenColumn {
            plans.forEach { p ->
                // Plan card opens the member profile (the design's only member-level screen).
                SectionCard(
                    onClick = { nav.open("17.3") },
                    footer = {
                        TextButton(onClick = {}) { Text("Deactivate") }
                        OutlinedButton(onClick = {}, contentPadding = ButtonWithIconPadding) {
                            Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
                            Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                            Text("Edit")
                        }
                    },
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        Text(p.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        if (p.popular) StatusBadge(Statuses.planBadge, "popular")
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                            Text(p.price, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
                            Text("/ Year", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(p.members, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    HorizontalDivider()
                    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        p.benefits.forEach { b ->
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                                Icon(Icons.Outlined.Check, contentDescription = null, tint = MaterialTheme.carVolf.successText, modifier = Modifier.size(IconSize.sm))
                                Text(b, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }
            }
        }
    }
}

/* ---------- 17.3 Member Details ---------- */

private data class SavingEntry(val title: String, val amount: String, val saved: String, val date: String)

private val savings = listOf(
    SavingEntry("Honda City - Major Service", "₹18,500", "₹3,700 (Platinum 20%)", "12 Oct 2024"),
    SavingEntry("AC Evaporator Repair", "₹12,450", "₹2,490 (Platinum 20%)", "5 Sep 2024"),
)

@Composable
private fun MemberDetailsScreen() {
    val nav = LocalModuleNav.current
    AppScreen(topBar = { ScreenTopBar("Member Details", onBack = nav::back, subtitle = "Sufiyan Jin · Platinum Tier") }) {
        ScreenColumn {
            SectionCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    Avatar("Sufiyan Jin", size = AvatarSize.Large)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                            Text("Sufiyan Jin", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            ToneStatusBadge("Platinum", Statuses.markerTone)
                        }
                        Text("Joined: 16 Jul 2024 · Renewal: 16 Jul 2025", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            StatGrid(content = listOf(
                { m -> StatCard("Rewards Balance", "2,450 pts", m, icon = Icons.Outlined.StarOutline) },
                { m -> StatCard("Total Savings", "₹22,400", m, icon = Icons.Outlined.CurrencyRupee) },
            ))
            SectionCard(title = "Benefit Utilization") {
                Meter("Labour Discount", "8 / Unlimited", 0.22f)
                Meter("Premium Car Wash", "4 / 12 utilized", 0.33f)
            }
            SectionCard(title = "Service Savings History", contentPadding = false) {
                savings.forEachIndexed { i, s ->
                    if (i > 0) HorizontalDivider()
                    ListItem(
                        headlineContent = { Text(s.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        supportingContent = {
                            Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                                Text("Saved ${s.saved}", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(s.date, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                            }
                        },
                        trailingContent = { Text(s.amount, style = MaterialTheme.typography.bodyMedium.tabular(), color = MaterialTheme.colorScheme.onSurface) },
                    )
                }
            }
        }
    }
}
