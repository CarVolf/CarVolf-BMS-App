package com.carvolf.carvolfbms.app.modules.membership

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
import com.carvolf.carvolfbms.app.ghostm.components.ButtonVariant
import com.carvolf.carvolfbms.app.ghostm.components.GmAvatar
import com.carvolf.carvolfbms.app.ghostm.components.GmBarChart
import com.carvolf.carvolfbms.app.ghostm.components.GmButton
import com.carvolf.carvolfbms.app.ghostm.components.GmCard
import com.carvolf.carvolfbms.app.ghostm.components.GmDivider
import com.carvolf.carvolfbms.app.ghostm.components.GmListRow
import com.carvolf.carvolfbms.app.ghostm.components.GmMeter
import com.carvolf.carvolfbms.app.ghostm.components.GmPage
import com.carvolf.carvolfbms.app.ghostm.components.GmPageColumn
import com.carvolf.carvolfbms.app.ghostm.components.GmSection
import com.carvolf.carvolfbms.app.ghostm.components.GmStatCard
import com.carvolf.carvolfbms.app.ghostm.components.GmStatGrid
import com.carvolf.carvolfbms.app.ghostm.components.GmStatusBadge
import com.carvolf.carvolfbms.app.ghostm.components.GmTopBar
import com.carvolf.carvolfbms.app.ghostm.tokens.GmIconSize
import com.carvolf.carvolfbms.app.ghostm.tokens.GmSpacing
import com.carvolf.carvolfbms.app.ghostm.tokens.GmType
import com.carvolf.carvolfbms.app.modules.LocalModuleNav
import com.carvolf.carvolfbms.app.modules.Module
import com.carvolf.carvolfbms.app.modules.ScreenDef
import com.carvolf.carvolfbms.app.ui.StatusBadge
import com.carvolf.carvolfbms.app.ui.Statuses

// Design: CRM Reference / "17 — Membership & Loyalty (Mobile)". Sample data until the membership API exists.
val MembershipModule = Module(
    "17", "Membership & Loyalty", GmIcons.IdCard,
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
    val colors = GmTheme.colors
    GmPage(topBar = { GmTopBar("Membership", onBack = nav::back, subtitle = "Track loyalty contracts & annual tiers") }) {
        GmPageColumn {
            GmSection("Plan Distribution") {
                GmStatGrid(content = tierCounts.map { (tier, count) ->
                    @Composable { m: Modifier -> GmStatCard(tier, count, m, hint = "Members", onClick = { nav.open("17.2") }) }
                })
            }
            GmCard {
                Column(verticalArrangement = Arrangement.spacedBy(GmSpacing.xs)) {
                    Text("Membership Revenue", style = GmType.body, color = colors.textMuted)
                    Text("₹12,40,000", style = GmType.display, color = colors.textPrimary)
                    Text("+12% vs last month", style = GmType.bodySmall, color = colors.successText)
                }
            }
            GmCard(title = "New Subscribers") {
                GmBarChart(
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
    val colors = GmTheme.colors
    GmPage(topBar = { GmTopBar("Membership Plans", onBack = nav::back, subtitle = "Configure tier values & benefits") }) {
        GmPageColumn {
            plans.forEach { p ->
                // Plan card opens the member profile (the design's only member-level screen).
                GmCard(
                    onClick = { nav.open("17.3") },
                    footer = {
                        GmButton("Deactivate", onClick = {}, variant = ButtonVariant.Ghost, size = ButtonSize.Small)
                        GmButton("Edit", onClick = {}, variant = ButtonVariant.Outline, size = ButtonSize.Small, leadingIcon = GmIcons.Pencil)
                    },
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                        Text(p.name, style = GmType.h4, color = colors.textPrimary)
                        if (p.popular) StatusBadge(Statuses.planBadge, "popular")
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(GmSpacing.xs)) {
                        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(GmSpacing.inline)) {
                            Text(p.price, style = GmType.h1, color = colors.textPrimary)
                            Text("/ Year", style = GmType.body, color = colors.textMuted)
                        }
                        Text(p.members, style = GmType.bodySmall, color = colors.textMuted)
                    }
                    GmDivider()
                    Column(verticalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                        p.benefits.forEach { b ->
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                                Icon(GmIcons.Check, contentDescription = null, tint = colors.successText, modifier = Modifier.size(GmIconSize.sm))
                                Text(b, style = GmType.body, color = colors.textPrimary)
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
    val colors = GmTheme.colors
    GmPage(topBar = { GmTopBar("Member Details", onBack = nav::back, subtitle = "Sufiyan Jin · Platinum Tier") }) {
        GmPageColumn {
            GmCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.lg)) {
                    GmAvatar("Sufiyan Jin", size = AvatarSize.Large)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(GmSpacing.xs)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                            Text("Sufiyan Jin", style = GmType.h3, color = colors.textPrimary)
                            GmStatusBadge("Platinum", Statuses.markerTone)
                        }
                        Text("Joined: 16 Jul 2024 · Renewal: 16 Jul 2025", style = GmType.bodySmall, color = colors.textMuted)
                    }
                }
            }
            GmStatGrid(content = listOf(
                { m -> GmStatCard("Rewards Balance", "2,450 pts", m, icon = GmIcons.Star) },
                { m -> GmStatCard("Total Savings", "₹22,400", m, icon = GmIcons.IndianRupee) },
            ))
            GmCard(title = "Benefit Utilization") {
                GmMeter("Labour Discount", "8 / Unlimited", 0.22f)
                GmMeter("Premium Car Wash", "4 / 12 utilized", 0.33f)
            }
            GmCard(title = "Service Savings History", contentPadding = false) {
                savings.forEachIndexed { i, s ->
                    if (i > 0) GmDivider()
                    GmListRow(
                        s.title,
                        description = "Saved ${s.saved}",
                        meta = s.date,
                        trailing = { Text(s.amount, style = GmType.numeric, color = colors.textPrimary) },
                    )
                }
            }
        }
    }
}
