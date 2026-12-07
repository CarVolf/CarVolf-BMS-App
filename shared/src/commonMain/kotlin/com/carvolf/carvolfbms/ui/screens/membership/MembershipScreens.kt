package com.carvolf.carvolfbms.ui.screens.membership

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CardMembership
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.carvolf.carvolfbms.ui.design.BarChart
import com.carvolf.carvolfbms.ui.design.Body
import com.carvolf.carvolfbms.ui.design.Caption
import com.carvolf.carvolfbms.ui.design.CardTitle
import com.carvolf.carvolfbms.ui.design.CvCard
import com.carvolf.carvolfbms.ui.design.CvScreen
import com.carvolf.carvolfbms.ui.design.HairLine
import com.carvolf.carvolfbms.ui.design.NanoChip
import com.carvolf.carvolfbms.ui.design.ProgressBar
import com.carvolf.carvolfbms.ui.design.SecondaryButton
import com.carvolf.carvolfbms.ui.design.Tone
import com.carvolf.carvolfbms.ui.nav.LocalNav
import com.carvolf.carvolfbms.ui.nav.Module
import com.carvolf.carvolfbms.ui.nav.ScreenDef

// Design: CRM Reference / "17 — Membership & Loyalty (Mobile)". Mock data mirrors the design copy.
val MembershipModule = Module(
    "17", "Membership & Loyalty", Icons.Outlined.CardMembership,
    listOf(
        ScreenDef("17.1", "Membership Dashboard") { MembershipDashboardScreen() },
        ScreenDef("17.2", "Membership Plans") { MembershipPlansScreen() },
        ScreenDef("17.3", "Member Details") { MemberDetailsScreen() },
    ),
)

/* ---------- shared bits ---------- */

@Composable
private fun SmallLabel(text: String, modifier: Modifier = Modifier, color: Color = Cv.colors.subText) =
    Text(text, style = MaterialTheme.typography.labelSmall, color = color, modifier = modifier, maxLines = 1)

@Composable
private fun Figure(text: String, color: Color = Cv.colors.text, size: Int = 20) =
    Text(text, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold, fontSize = size.sp), color = color, maxLines = 1)

/** Compact solid blue button (the design's 36dp "Deactivate"). */
@Composable
private fun SmallSolidButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
    val c = Cv.colors
    Box(
        modifier.height(40.dp).clip(RoundedCornerShape(10.dp)).background(c.primary).clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Text(text, style = MaterialTheme.typography.labelLarge, color = c.onPrimary) }
}

/* ---------- 17.1 Membership Dashboard ---------- */

@Composable
fun MembershipDashboardScreen() {
    val c = Cv.colors
    val nav = LocalNav.current
    CvScreen("Membership", subtitle = "Track loyalty contracts & annual tiers", spacing = 20.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            CardTitle("Plan Distribution")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    Triple("Platinum", "195", c.primary),
                    Triple("Gold", "280", c.yellow),
                    Triple("Silver", "120", c.subText),
                    Triple("Basic", "450", c.subText.copy(alpha = 0.6f)),
                ).forEach { (tier, count, col) ->
                    CvCard(Modifier.weight(1f), padding = 12.dp, spacing = 4.dp, onClick = { nav.open("17.2") }) {
                        SmallLabel(tier)
                        Figure(count, col)
                    }
                }
            }
        }
        CvCard(spacing = 6.dp) {
            SmallLabel("Membership Revenue")
            Figure("₹12,40,000", size = 28)
            Caption("+12% vs last month", color = c.green)
        }
        CvCard {
            CardTitle("New Subscribers")
            BarChart(
                values = listOf(13f, 19f, 30f, 20f, 23f, 40f, 57f, 60f, 50f, 63f),
                labels = emptyList(),
                height = 64.dp,
            )
        }
    }
}

/* ---------- 17.2 Membership Plans ---------- */

private data class Plan(val name: String, val price: String, val members: String, val popular: Boolean, val benefits: List<String>)

private val plans = listOf(
    Plan(
        "SILVER", "₹4,999", "120 members", false,
        listOf("25% discount on Labour Charges", "Priority booking window", "Free health check (2x/yr)"),
    ),
    Plan(
        "GOLD", "₹9,999", "280 members", true,
        listOf("50% discount on Labour Charges", "10% discount on Spare Parts", "Priority + Express delivery", "Free health check (4x/yr)"),
    ),
)

@Composable
fun MembershipPlansScreen() {
    val c = Cv.colors
    val nav = LocalNav.current
    CvScreen("Membership Plans", subtitle = "Configure tier values & benefits", spacing = 20.dp) {
        plans.forEach { p ->
            // Plan card opens the member profile (the design's only member-level screen).
            CvCard(radius = 16.dp, onClick = { nav.open("17.3") }) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Figure(p.name, if (p.popular) c.primary else c.text, size = 18)
                    if (p.popular) {
                        Box(Modifier.clip(RoundedCornerShape(4.dp)).background(c.primary).padding(horizontal = 6.dp, vertical = 3.dp)) {
                            Text("POPULAR", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp), color = c.onPrimary)
                        }
                    }
                }
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Figure(p.price, size = 28)
                    Text("/ Year", style = MaterialTheme.typography.bodyMedium, color = c.subText, modifier = Modifier.padding(bottom = 4.dp))
                }
                SmallLabel(p.members)
                HairLine()
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    p.benefits.forEach { b ->
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Outlined.Check, null, tint = c.green, modifier = Modifier.size(16.dp))
                            Caption(b)
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SecondaryButton("Edit", Modifier.weight(1f), height = 40.dp)
                    SmallSolidButton("Deactivate", Modifier.weight(1f))
                }
            }
        }
    }
}

/* ---------- 17.3 Member Details ---------- */

private data class SavingEntry(val title: String, val amount: String, val saved: String, val date: String)

private val savings = listOf(
    SavingEntry("Honda City - Major Service", "₹18,500", "₹3,700 (Platinum 20%)", "12 Oct 2024"),
    SavingEntry("AC Evaporator Repair", "₹12,450", "₹2,490 (Platinum 20%)", "05 Sep 2024"),
)

@Composable
fun MemberDetailsScreen() {
    val c = Cv.colors
    CvScreen("Member Details", subtitle = "Sufiyan Jin • Platinum Tier", spacing = 20.dp) {
        CvCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Avatar("S", 56.dp)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Sufiyan Jin", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = c.text)
                        NanoChip("Platinum", Tone.Blue)
                    }
                    Caption("Joined: 16 Jul 2024 • Renewal: 16 Jul 2025")
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CvCard(Modifier.weight(1f), spacing = 6.dp) {
                SmallLabel("Rewards Balance")
                Figure("2,450 pts", c.primary, size = 18)
            }
            CvCard(Modifier.weight(1f), spacing = 6.dp) {
                SmallLabel("Total Savings")
                Figure("₹22,400", c.green, size = 18)
            }
        }
        CvCard(spacing = 14.dp) {
            CardTitle("Benefit Utilization")
            UtilRow("Labour Discount", "8 / Unlimited", 0.22f)
            UtilRow("Premium Car Wash", "4 / 12 utilized", 0.33f)
        }
        CvCard {
            CardTitle("Service Savings History")
            savings.forEachIndexed { i, s ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Body(s.title, Modifier.weight(1f), weight = FontWeight.Medium, maxLines = 1)
                        Body(s.amount, weight = FontWeight.SemiBold)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SmallLabel(s.saved, Modifier.weight(1f), color = c.green)
                        SmallLabel(s.date)
                    }
                }
                if (i != savings.lastIndex) HairLine()
            }
        }
    }
}

@Composable
private fun UtilRow(label: String, value: String, fraction: Float) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Caption(label, Modifier.weight(1f), color = Cv.colors.text)
            Caption(value)
        }
        ProgressBar(fraction = fraction, color = Cv.colors.primary, height = 6.dp)
    }
}
