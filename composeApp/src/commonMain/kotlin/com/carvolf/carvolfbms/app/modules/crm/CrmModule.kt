package com.carvolf.carvolfbms.app.modules.crm

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.CurrencyRupee
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.BottomAppBar
import com.carvolf.carvolfbms.app.design.components.ButtonWithIconPadding
import com.carvolf.carvolfbms.app.design.components.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import com.carvolf.carvolfbms.app.design.components.AppScreen
import com.carvolf.carvolfbms.app.design.components.AppTabs
import com.carvolf.carvolfbms.app.design.components.Avatar
import com.carvolf.carvolfbms.app.design.components.AvatarSize
import com.carvolf.carvolfbms.app.design.components.IconTile
import com.carvolf.carvolfbms.app.design.components.KeyValueRow
import com.carvolf.carvolfbms.app.design.components.PageSection
import com.carvolf.carvolfbms.app.design.components.ScreenColumn
import com.carvolf.carvolfbms.app.design.components.ScreenTopBar
import com.carvolf.carvolfbms.app.design.components.SectionCard
import com.carvolf.carvolfbms.app.design.components.StatCard
import com.carvolf.carvolfbms.app.design.components.StatGrid
import com.carvolf.carvolfbms.app.design.components.TabItem
import com.carvolf.carvolfbms.app.design.theme.Spacing
import com.carvolf.carvolfbms.app.design.theme.Tone
import com.carvolf.carvolfbms.app.design.theme.tabular
import com.carvolf.carvolfbms.app.modules.LocalModuleNav
import com.carvolf.carvolfbms.app.modules.Module
import com.carvolf.carvolfbms.app.modules.ScreenDef
import com.carvolf.carvolfbms.app.ui.StatusBadge
import com.carvolf.carvolfbms.app.ui.Statuses
import com.carvolf.carvolfbms.app.ui.localStatusGroup
import com.carvolf.carvolfbms.app.ui.tone

// Design: CRM Reference / "18 — CRM & Engagement (Mobile)". Sample data mirrors the design copy.
val CrmModule = Module(
    "18", "CRM & Engagement", Icons.Outlined.Campaign,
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
    IconButton(onClick = {}) { Icon(Icons.Outlined.Notifications, contentDescription = "Notifications") }
    Avatar("A", size = AvatarSize.Medium, modifier = Modifier.padding(end = Spacing.sm))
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
    AppScreen(topBar = {
        ScreenTopBar("Reminders & Warranty", onBack = nav::back, subtitle = "Service milestones & warranty policies", actions = { HeaderActions() })
    }) {
        ScreenColumn {
            AppTabs(listOf(TabItem("Reminders"), TabItem("Warranty Tracker")), tab, { tab = it }, segmented = true)
            // The design stacks both sections under "Reminders"; "Warranty Tracker" narrows to warranties.
            if (tab == 0) {
                SectionCard(title = "Upcoming Reminders", description = "3 reminders", contentPadding = false) {
                    reminders.forEachIndexed { i, r ->
                        if (i > 0) HorizontalDivider()
                        ListItem(
                            headlineContent = { TitleWithBadge(r.name) { StatusBadge(Statuses.reminderStatus, r.status) } },
                            supportingContent = { DescriptionAndMeta(r.vehicle, "${r.service} · Due ${r.due}", metaIsError = r.status == "expired") },
                            leadingContent = { Avatar(r.name, size = AvatarSize.Large) },
                        )
                    }
                }
            }
            PageSection("Active Warranties", description = "2 warranties") {
                SectionCard(
                    title = "BMW 3 Series",
                    headerAction = { StatusBadge(Statuses.activeState, "active", Modifier.padding(end = Spacing.sm)) },
                ) {
                    KeyValueRow("Warranty Type", "Extended Powertrain")
                    KeyValueRow("Expiry Date", "28 Oct 2026")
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
    AppScreen(topBar = {
        ScreenTopBar("Loyalty & Referrals", onBack = nav::back, subtitle = "Rewards tiers and word-of-mouth growth", actions = { HeaderActions() })
    }) {
        ScreenColumn {
            StatGrid(content = listOf(
                { m -> StatCard("Points Issued", "45,200 Pts", m, hint = "+22.1% MoM", hintTone = Tone.Success, icon = Icons.Outlined.StarOutline) },
                { m -> StatCard("Referral Revenue", "₹2.85L", m, hint = "+15.3% MoM", hintTone = Tone.Success, icon = Icons.Outlined.CurrencyRupee) },
            ))
            SectionCard(title = "Top Referrers Leaderboard", contentPadding = false) {
                referrers.forEachIndexed { i, r ->
                    if (i > 0) HorizontalDivider()
                    ListItem(
                        headlineContent = { Text(r.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        supportingContent = { Text(r.detail, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        leadingContent = {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                                Text(r.rank, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                                Avatar(r.name, size = AvatarSize.Large)
                            }
                        },
                        trailingContent = {
                            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                                Text(r.points, style = MaterialTheme.typography.bodyMedium.tabular(), color = MaterialTheme.colorScheme.onSurface)
                                Text("Earned", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        },
                    )
                }
            }
            PageSection("Active Loyalty Promos") {
                SectionCard(
                    title = "Double Points Weekend",
                    description = "Earn 2x points on all general service bookings from Friday to Sunday.",
                    headerAction = { StatusBadge(Statuses.activeState, "active", Modifier.padding(end = Spacing.sm)) },
                ) {
                    Text("Expires in 3 days", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
    "Email" -> Icons.Outlined.Email
    "SMS" -> Icons.AutoMirrored.Outlined.Chat
    else -> Icons.Outlined.ChatBubbleOutline
}

@Composable
private fun CampaignManagementScreen() {
    val nav = LocalModuleNav.current
    AppScreen(
        topBar = {
            ScreenTopBar("Marketing Campaigns", onBack = nav::back, subtitle = "Launch and track multi-channel outreach", actions = { HeaderActions() })
        },
        // No "create campaign" screen exists in the design; the button has no destination yet.
        bottomBar = {
            BottomAppBar {
                Button(onClick = {}, modifier = Modifier.weight(1f), contentPadding = ButtonWithIconPadding) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
                    Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                    Text("Create Campaign")
                }
            }
        },
    ) {
        ScreenColumn {
            StatGrid(content = listOf(
                { m -> StatCard("Total Reach", "62,500 Users", m, icon = Icons.Outlined.Group) },
                { m -> StatCard("Avg. Conversion Rate", "8.5%", m, icon = Icons.AutoMirrored.Outlined.TrendingUp) },
            ))
            SectionCard(title = "Campaign Performance", description = "3 campaigns", contentPadding = false) {
                campaigns.forEachIndexed { i, cp ->
                    if (i > 0) HorizontalDivider()
                    ListItem(
                        headlineContent = { TitleWithBadge(cp.name) { StatusBadge(CampaignStatus, cp.status) } },
                        supportingContent = { DescriptionAndMeta("${cp.channel} · ${cp.audience}", "${cp.statLabel}: ${cp.statValue}") },
                        leadingContent = { IconTile(channelIcon(cp.channel)) },
                    )
                }
            }
        }
    }
}

/** A list row's title with a status badge after it; the title takes the free width and pushes the badge to the end. */
@Composable
private fun TitleWithBadge(title: String, badge: @Composable () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
        badge()
    }
}

/** A list row's description line and, under it, its meta line (in the error colour when [metaIsError]). */
@Composable
private fun DescriptionAndMeta(description: String, meta: String, metaIsError: Boolean = false) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        Text(description, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(
            meta,
            style = MaterialTheme.typography.bodySmall,
            color = if (metaIsError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
        )
    }
}
