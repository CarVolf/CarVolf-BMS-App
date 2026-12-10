package com.carvolf.carvolfbms.app.modules.crm

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.carvolf.carvolfbms.app.ghostm.GmIcons
import com.carvolf.carvolfbms.app.ghostm.GmTheme
import com.carvolf.carvolfbms.app.ghostm.components.AvatarSize
import com.carvolf.carvolfbms.app.ghostm.components.ButtonSize
import com.carvolf.carvolfbms.app.ghostm.components.GmActionBar
import com.carvolf.carvolfbms.app.ghostm.components.GmAvatar
import com.carvolf.carvolfbms.app.ghostm.components.GmButton
import com.carvolf.carvolfbms.app.ghostm.components.GmCard
import com.carvolf.carvolfbms.app.ghostm.components.GmDivider
import com.carvolf.carvolfbms.app.ghostm.components.GmIconButton
import com.carvolf.carvolfbms.app.ghostm.components.GmIconTile
import com.carvolf.carvolfbms.app.ghostm.components.GmKeyValue
import com.carvolf.carvolfbms.app.ghostm.components.GmListRow
import com.carvolf.carvolfbms.app.ghostm.components.GmPage
import com.carvolf.carvolfbms.app.ghostm.components.GmPageColumn
import com.carvolf.carvolfbms.app.ghostm.components.GmSection
import com.carvolf.carvolfbms.app.ghostm.components.GmStatCard
import com.carvolf.carvolfbms.app.ghostm.components.GmStatGrid
import com.carvolf.carvolfbms.app.ghostm.components.GmTab
import com.carvolf.carvolfbms.app.ghostm.components.GmTabs
import com.carvolf.carvolfbms.app.ghostm.components.GmTopBar
import com.carvolf.carvolfbms.app.ghostm.components.TabStyle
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

// Design: CRM Reference / "18 — CRM & Engagement (Mobile)". Sample data mirrors the design copy.
val CrmModule = Module(
    "18", "CRM & Engagement", GmIcons.Megaphone,
    listOf(
        ScreenDef("18.1", "Service Reminders") { ServiceRemindersScreen() },
        ScreenDef("18.2", "Loyalty & Referral") { LoyaltyReferralScreen() },
        ScreenDef("18.3", "Campaign Management") { CampaignManagementScreen() },
    ),
)

// Not in the web's status.ts yet: add it there, then move it to Statuses.
private val CampaignStatus = localStatusGroup(
    "active" to ("Active" tone Tone.Success),
    "scheduled" to ("Scheduled" tone Tone.Warning),
)

/** Header actions in this section: notifications and the signed-in user's avatar. */
@Composable
private fun RowScope.HeaderActions() {
    GmIconButton(GmIcons.Bell, "Notifications", onClick = {})
    GmAvatar("A", size = AvatarSize.Medium, modifier = Modifier.padding(end = GmSpacing.sm))
}

/* ---------- 18.1 Service Reminders ---------- */

private data class Reminder(val name: String, val vehicle: String, val status: String, val service: String, val due: String)

private val reminders = listOf(
    Reminder("Rahul Sharma", "Hyundai Creta · MH-12-CD-5678", "expired", "Brake Pad Replacement", "15 Apr 2024"),
    Reminder("Amit Sharma", "Maruti Swift · MH-02-AB-1234", "due", "General Oil Service", "20 May 2024"),
)

@Composable
private fun ServiceRemindersScreen() {
    val nav = LocalModuleNav.current
    var tab by rememberSaveable { mutableIntStateOf(0) }
    GmPage(topBar = {
        GmTopBar("Reminders & Warranty", onBack = nav::back, subtitle = "Service milestones & warranty policies", actions = { HeaderActions() })
    }) {
        GmPageColumn {
            GmTabs(listOf(GmTab("Reminders"), GmTab("Warranty Tracker")), tab, { tab = it }, style = TabStyle.Segmented)
            // The design stacks both sections under "Reminders"; "Warranty Tracker" narrows to warranties.
            if (tab == 0) {
                GmCard(title = "Upcoming Reminders", description = "3 reminders", contentPadding = false) {
                    reminders.forEachIndexed { i, r ->
                        if (i > 0) GmDivider()
                        GmListRow(
                            r.name,
                            description = r.vehicle,
                            meta = "${r.service} · Due ${r.due}",
                            metaIsError = r.status == "expired",
                            leading = { GmAvatar(r.name, size = AvatarSize.Large) },
                            titleTrailing = { StatusBadge(Statuses.reminderStatus, r.status) },
                        )
                    }
                }
            }
            GmSection("Active Warranties", description = "2 warranties") {
                GmCard(
                    title = "BMW 3 Series",
                    headerAction = { StatusBadge(Statuses.activeState, "active", Modifier.padding(end = GmSpacing.sm)) },
                ) {
                    GmKeyValue("Warranty Type", "Extended Powertrain")
                    GmKeyValue("Expiry Date", "28 Oct 2026")
                }
            }
        }
    }
}

/* ---------- 18.2 Loyalty & Referral ---------- */

private data class Referrer(val rank: String, val name: String, val detail: String, val points: String)

private val referrers = listOf(
    Referrer("#1", "Sufiyan Jin", "8 Referrals · Code: SUF966", "500 Pts"),
    Referrer("#2", "Priya Nair", "5 Referrals · Code: PRIY12", "300 Pts"),
)

@Composable
private fun LoyaltyReferralScreen() {
    val nav = LocalModuleNav.current
    val colors = GmTheme.colors
    GmPage(topBar = {
        GmTopBar("Loyalty & Referrals", onBack = nav::back, subtitle = "Rewards tiers and word-of-mouth growth", actions = { HeaderActions() })
    }) {
        GmPageColumn {
            GmStatGrid(content = listOf(
                { m -> GmStatCard("Points Issued", "45,200 Pts", m, hint = "+22.1% MoM", hintTone = Tone.Success, icon = GmIcons.Star) },
                { m -> GmStatCard("Referral Revenue", "₹2.85L", m, hint = "+15.3% MoM", hintTone = Tone.Success, icon = GmIcons.IndianRupee) },
            ))
            GmCard(title = "Top Referrers Leaderboard", contentPadding = false) {
                referrers.forEachIndexed { i, r ->
                    if (i > 0) GmDivider()
                    GmListRow(
                        r.name,
                        description = r.detail,
                        leading = {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.md)) {
                                Text(r.rank, style = GmType.label, color = colors.textPrimary)
                                GmAvatar(r.name, size = AvatarSize.Large)
                            }
                        },
                        trailing = {
                            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(GmSpacing.xs)) {
                                Text(r.points, style = GmType.numeric, color = colors.textPrimary)
                                Text("Earned", style = GmType.bodySmall, color = colors.textMuted)
                            }
                        },
                    )
                }
            }
            GmSection("Active Loyalty Promos") {
                GmCard(
                    title = "Double Points Weekend",
                    description = "Earn 2x points on all general service bookings from Friday to Sunday.",
                    headerAction = { StatusBadge(Statuses.activeState, "active", Modifier.padding(end = GmSpacing.sm)) },
                ) {
                    Text("Expires in 3 days", style = GmType.bodySmall, color = colors.textMuted)
                }
            }
        }
    }
}

/* ---------- 18.3 Campaign Management ---------- */

private data class Campaign(
    val channel: String, val name: String, val status: String,
    val audience: String, val statLabel: String, val statValue: String,
)

private val campaigns = listOf(
    Campaign("Email", "Diwali Fest Offer", "active", "1,200 clients", "Open / Click Rate", "94% / 18.2%"),
    Campaign("SMS", "Winter AC Check", "active", "850 clients", "Delivered", "99.1%"),
    Campaign("WhatsApp", "Monsoon Brake Promo", "scheduled", "3,400 clients", "Send Date", "12 Jun"),
)

private fun channelIcon(channel: String) = when (channel) {
    "Email" -> GmIcons.Mail
    "SMS" -> GmIcons.MessageSquareText
    else -> GmIcons.MessageCircle
}

@Composable
private fun CampaignManagementScreen() {
    val nav = LocalModuleNav.current
    GmPage(
        topBar = {
            GmTopBar("Marketing Campaigns", onBack = nav::back, subtitle = "Launch and track multi-channel outreach", actions = { HeaderActions() })
        },
        // No "create campaign" screen exists in the design; the button has no destination yet.
        bottomBar = {
            GmActionBar {
                GmButton("Create Campaign", onClick = {}, size = ButtonSize.Large, leadingIcon = GmIcons.Plus, modifier = Modifier.weight(1f))
            }
        },
    ) {
        GmPageColumn {
            GmStatGrid(content = listOf(
                { m -> GmStatCard("Total Reach", "62,500 Users", m, icon = GmIcons.Users) },
                { m -> GmStatCard("Avg. Conversion Rate", "8.5%", m, icon = GmIcons.TrendingUp) },
            ))
            GmCard(title = "Campaign Performance", description = "3 campaigns", contentPadding = false) {
                campaigns.forEachIndexed { i, cp ->
                    if (i > 0) GmDivider()
                    GmListRow(
                        cp.name,
                        description = "${cp.channel} · ${cp.audience}",
                        meta = "${cp.statLabel}: ${cp.statValue}",
                        leading = { GmIconTile(channelIcon(cp.channel)) },
                        titleTrailing = { StatusBadge(CampaignStatus, cp.status) },
                    )
                }
            }
        }
    }
}
