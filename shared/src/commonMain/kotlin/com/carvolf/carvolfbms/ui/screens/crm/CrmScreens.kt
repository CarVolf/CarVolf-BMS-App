package com.carvolf.carvolfbms.ui.screens.crm

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carvolf.carvolfbms.ui.Cv
import com.carvolf.carvolfbms.ui.design.Avatar
import com.carvolf.carvolfbms.ui.design.Body
import com.carvolf.carvolfbms.ui.design.Caption
import com.carvolf.carvolfbms.ui.design.CardTitle
import com.carvolf.carvolfbms.ui.design.CvCard
import com.carvolf.carvolfbms.ui.design.CvIconButton
import com.carvolf.carvolfbms.ui.design.CvScreen
import com.carvolf.carvolfbms.ui.design.HairLine
import com.carvolf.carvolfbms.ui.design.KeyValueRow
import com.carvolf.carvolfbms.ui.design.NanoChip
import com.carvolf.carvolfbms.ui.design.SegmentedTabs
import com.carvolf.carvolfbms.ui.design.Tone
import com.carvolf.carvolfbms.ui.design.initialsOf
import com.carvolf.carvolfbms.ui.nav.Module
import com.carvolf.carvolfbms.ui.nav.ScreenDef

// Design: CRM Reference / "18 — CRM & Engagement (Mobile)". Mock data mirrors the design copy.
val CrmModule = Module(
    "18", "CRM & Engagement", Icons.Outlined.Campaign,
    listOf(
        ScreenDef("18.1", "Service Reminders") { ServiceRemindersScreen() },
        ScreenDef("18.2", "Loyalty & Referral") { LoyaltyReferralScreen() },
        ScreenDef("18.3", "Campaign Management") { CampaignManagementScreen() },
    ),
)

/* ---------- shared bits ---------- */

/** Header actions in this section: notification bell and the signed-in user's avatar. */
@Composable
private fun HeaderActions() {
    CvIconButton(Icons.Outlined.Notifications, "Notifications")
    Avatar("A", 32.dp)
}

@Composable
private fun SmallLabel(text: String, modifier: Modifier = Modifier, color: Color = Cv.colors.subText) =
    Text(text, style = MaterialTheme.typography.labelSmall, color = color, modifier = modifier, maxLines = 1)

@Composable
private fun Figure(text: String, color: Color = Cv.colors.text, size: Int = 20) =
    Text(text, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold, fontSize = size.sp), color = color, maxLines = 1)

/** Small caps label over a semibold value. */
@Composable
private fun LabelStack(label: String, value: String, valueColor: Color = Cv.colors.text, alignEnd: Boolean = false) {
    Column(horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        SmallLabel(label)
        Text(value, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold, fontSize = 13.sp), color = valueColor, maxLines = 1)
    }
}

/** Section heading with a small count pill ("Upcoming Reminders  3"). */
@Composable
private fun CountTitle(title: String, count: String) {
    val c = Cv.colors
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        CardTitle(title)
        Box(Modifier.clip(CircleShape).background(c.primary.copy(alpha = 0.08f)).padding(horizontal = 8.dp, vertical = 2.dp)) {
            Text(count, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = c.primary)
        }
    }
}

/** Extended floating action button (blue pill with "+" and label). */
@Composable
private fun BoxScope.ExtendedFab(label: String, onClick: () -> Unit = {}) {
    val c = Cv.colors
    Row(
        Modifier.align(Alignment.BottomEnd).padding(24.dp).height(48.dp).clip(RoundedCornerShape(24.dp)).background(c.primary)
            .clickable(role = Role.Button, onClick = onClick).padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(Icons.Outlined.Add, null, tint = c.onPrimary, modifier = Modifier.size(18.dp))
        Text(label, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold), color = c.onPrimary)
    }
}

/* ---------- 18.1 Service Reminders ---------- */

private data class Reminder(
    val name: String, val vehicle: String, val chip: String, val chipTone: Tone,
    val service: String, val due: String, val overdue: Boolean,
)

private val reminders = listOf(
    Reminder("Rahul Sharma", "Hyundai Creta • MH-12-CD-5678", "Overdue", Tone.Red, "Brake Pad Replacement", "15 Apr 2024", true),
    Reminder("Amit Sharma", "Maruti Swift • MH-02-AB-1234", "Due Soon", Tone.Yellow, "General Oil Service", "20 May 2024", false),
)

@Composable
fun ServiceRemindersScreen() {
    val c = Cv.colors
    var tab by rememberSaveable { mutableStateOf(0) }
    CvScreen(
        "Reminders & Warranty", subtitle = "Service milestones & warranty policies",
        trailing = { HeaderActions() }, spacing = 20.dp,
    ) {
        SegmentedTabs(listOf("Reminders", "Warranty Tracker"), tab, { tab = it })
        // The design stacks both sections under the "Reminders" tab; "Warranty Tracker" narrows to warranties.
        if (tab == 0) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                CountTitle("Upcoming Reminders", "3")
                reminders.forEach { r ->
                    CvCard {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Avatar(initialsOf(r.name), 40.dp)
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Body(r.name, weight = FontWeight.SemiBold, maxLines = 1)
                                SmallLabel(r.vehicle)
                            }
                            NanoChip(r.chip, r.chipTone)
                        }
                        HairLine()
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.weight(1f)) { LabelStack("SERVICE DUE", r.service) }
                            LabelStack("DUE DATE", r.due, if (r.overdue) c.red else c.text, alignEnd = true)
                        }
                    }
                }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            CountTitle("Active Warranties", "2")
            CvCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Outlined.DirectionsCar, null, tint = c.primary, modifier = Modifier.size(20.dp))
                    Body("BMW 3 Series", Modifier.weight(1f), weight = FontWeight.SemiBold)
                    NanoChip("Active", Tone.Green)
                }
                HairLine()
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
    Referrer("#1", "Sufiyan Jin", "8 Referrals • Code: SUF966", "500 Pts"),
    Referrer("#2", "Priya Nair", "5 Referrals • Code: PRIY12", "300 Pts"),
)

@Composable
fun LoyaltyReferralScreen() {
    val c = Cv.colors
    CvScreen(
        "Loyalty & Referrals", subtitle = "Rewards tiers and word-of-mouth growth",
        trailing = { HeaderActions() }, spacing = 20.dp,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf(
                Triple("POINTS ISSUED", "45,200 Pts", "+22.1% MoM"),
                Triple("REFERRAL REV", "₹2.85L", "+15.3% MoM"),
            ).forEach { (label, value, delta) ->
                CvCard(Modifier.weight(1f), spacing = 6.dp) {
                    SmallLabel(label)
                    Figure(value, c.primary)
                    SmallLabel(delta, color = c.green)
                }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            CardTitle("Top Referrers Leaderboard")
            referrers.forEach { r ->
                CvCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(r.rank, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = c.primary)
                        Avatar(initialsOf(r.name), 40.dp)
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Body(r.name, weight = FontWeight.SemiBold, maxLines = 1)
                            SmallLabel(r.detail)
                        }
                        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(r.points, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, fontSize = 13.sp), color = c.green)
                            SmallLabel("Earned")
                        }
                    }
                }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            CardTitle("Active Loyalty Promos")
            CvCard(spacing = 8.dp) {
                Body("Double Points Weekend", weight = FontWeight.Bold)
                Caption("Earn 2x points on all general service bookings from Friday to Sunday.")
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NanoChip("Active", Tone.Blue)
                    SmallLabel("Expires in 3 days")
                }
            }
        }
    }
}

/* ---------- 18.3 Campaign Management ---------- */

private data class Campaign(
    val channel: String, val channelTone: Tone, val name: String, val status: String, val statusTone: Tone,
    val audience: String, val statLabel: String, val statValue: String, val statHighlight: Boolean,
)

private val campaigns = listOf(
    Campaign("Email", Tone.Blue, "Diwali Fest Offer", "Active", Tone.Green, "1,200 clients", "OPEN / CLICK RATE", "94% / 18.2%", true),
    Campaign("SMS", Tone.Purple, "Winter AC Check", "Active", Tone.Green, "850 clients", "DELIVERED", "99.1%", false),
    Campaign("WhatsApp", Tone.Gray, "Monsoon Brake Promo", "Scheduled", Tone.Yellow, "3,400 clients", "SEND DATE", "Scheduled (Jun 12)", false),
)

@Composable
fun CampaignManagementScreen() {
    val c = Cv.colors
    Box(Modifier.fillMaxSize()) {
        CvScreen(
            "Marketing Campaigns", subtitle = "Launch and track multi-channel outreach",
            trailing = { HeaderActions() },
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CvCard(Modifier.weight(1f), spacing = 6.dp) {
                    SmallLabel("TOTAL REACH")
                    Figure("62,500 Users", size = 18)
                }
                CvCard(Modifier.weight(1f), spacing = 6.dp) {
                    SmallLabel("AVG CONV. RATE")
                    Figure("8.5%", c.green, size = 18)
                }
            }
            CountTitle("Campaign Performance", "3")
            campaigns.forEach { cp ->
                CvCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NanoChip(cp.channel, cp.channelTone)
                        Body(cp.name, Modifier.weight(1f), weight = FontWeight.Bold, maxLines = 1)
                        NanoChip(cp.status, cp.statusTone)
                    }
                    HairLine()
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.weight(1f)) { LabelStack("TARGET AUDIENCE", cp.audience) }
                        LabelStack(cp.statLabel, cp.statValue, if (cp.statHighlight) c.primary else c.text, alignEnd = true)
                    }
                }
            }
            Spacer(Modifier.height(64.dp)) // clears the FAB
        }
        // No "create campaign" screen exists in the design; the FAB has no destination yet.
        ExtendedFab("Create Campaign")
    }
}
