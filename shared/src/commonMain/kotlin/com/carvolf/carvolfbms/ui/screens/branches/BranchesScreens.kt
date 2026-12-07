package com.carvolf.carvolfbms.ui.screens.branches

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Store
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.carvolf.carvolfbms.ui.Cv
import com.carvolf.carvolfbms.ui.design.Avatar
import com.carvolf.carvolfbms.ui.design.BarChart
import com.carvolf.carvolfbms.ui.design.Body
import com.carvolf.carvolfbms.ui.design.Caption
import com.carvolf.carvolfbms.ui.design.CardTitle
import com.carvolf.carvolfbms.ui.design.CvCard
import com.carvolf.carvolfbms.ui.design.CvIconButton
import com.carvolf.carvolfbms.ui.design.CvScreen
import com.carvolf.carvolfbms.ui.design.CvSearchBar
import com.carvolf.carvolfbms.ui.design.HairLine
import com.carvolf.carvolfbms.ui.design.KeyValueRow
import com.carvolf.carvolfbms.ui.design.NanoChip
import com.carvolf.carvolfbms.ui.design.PrimaryButton
import com.carvolf.carvolfbms.ui.design.SecondaryButton
import com.carvolf.carvolfbms.ui.design.SectionTitle
import com.carvolf.carvolfbms.ui.design.Stat
import com.carvolf.carvolfbms.ui.design.StatGrid
import com.carvolf.carvolfbms.ui.design.Tone
import com.carvolf.carvolfbms.ui.design.initialsOf
import com.carvolf.carvolfbms.ui.nav.LocalNav
import com.carvolf.carvolfbms.ui.nav.Module
import com.carvolf.carvolfbms.ui.nav.ScreenDef

// Design: CRM Reference / "20 — Branch Operations (Mobile)". Mock data mirrors the design copy.
val BranchesModule = Module(
    "20", "Branch Operations", Icons.Outlined.Store,
    listOf(
        ScreenDef("20.1", "Branch List") { BranchListScreen() },
        ScreenDef("20.2", "Branch Details") { BranchDetailsScreen() },
        ScreenDef("20.3", "Branch Performance") { BranchPerformanceScreen() },
    ),
)

private data class Branch(
    val name: String,
    val area: String,
    val manager: String,
    val revenue: String,
    val staff: Int,
    val activeJobs: Int,
)

private val branches = listOf(
    Branch("Jaipur Workshop", "Adarsh Nagar, Jaipur", "Sufiyan Jin", "₹22.8L", 32, 24),
    Branch("Mumbai Hub", "Andheri West, Mumbai", "Rajesh Koothra", "₹18.4L", 28, 14),
    Branch("Pune East", "Shivaji Nagar, Pune", "Anjali Gupta", "₹15.8L", 20, 16),
)

@Composable
fun BranchListScreen() {
    val nav = LocalNav.current
    val c = Cv.colors
    CvScreen("Branches", subtitle = "Garage network operations", contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CvSearchBar("Search branch name...", Modifier.weight(1f))
            CvIconButton(Icons.Outlined.Tune, "Filters")
        }
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            branches.forEach { b ->
                CvCard(radius = 16.dp, onClick = { nav.open("20.2") }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(b.name, style = MaterialTheme.typography.titleSmall, color = c.text)
                            Caption(b.area)
                        }
                        NanoChip("Active", Tone.Teal)
                    }
                    HairLine()
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Avatar(initialsOf(b.manager), 36.dp)
                            Column {
                                Body(b.manager, weight = FontWeight.Bold)
                                Caption("Branch Manager")
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(b.revenue, style = MaterialTheme.typography.titleSmall, color = c.text)
                            Caption("This Month")
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatPill("${b.staff} Staff")
                        StatPill("${b.activeJobs} Active Jobs")
                    }
                }
            }
        }
    }
}

/** Grey pill with a small stat ("32 Staff"). */
@Composable
private fun StatPill(text: String) {
    val c = Cv.colors
    Box(Modifier.clip(RoundedCornerShape(8.dp)).background(c.background).padding(horizontal = 10.dp, vertical = 6.dp)) {
        Text(text, style = MaterialTheme.typography.labelMedium, color = c.text)
    }
}

@Composable
fun BranchDetailsScreen() {
    val nav = LocalNav.current
    val c = Cv.colors
    CvScreen(
        "Jaipur Garage", subtitle = "Branch Hub Code: CVG-006",
        trailing = { CvIconButton(Icons.Outlined.Insights, "Branch performance") { nav.open("20.3") } },
    ) {
        CvCard(radius = 16.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                NanoChip("CVG-006", Tone.Blue)
                Box(Modifier.weight(1f))
                NanoChip("Active", Tone.Teal)
            }
            Text("CarVolf - Jaipur", style = MaterialTheme.typography.titleMedium, color = c.text)
            Caption("B10, M. D. Road, Adarsh Nagar, Jaipur 302004")
            MapSnippet()
        }
        CvCard(radius = 16.dp) {
            CardTitle("Operating Hours")
            KeyValueRow("Monday - Saturday", "09:00 AM - 08:00 PM")
            KeyValueRow("Sunday", "Closed", valueColor = c.red)
        }
        CvCard(radius = 16.dp) {
            SectionTitle("Management & Staff", action = "View All (32)")
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Avatar(initialsOf("Sufiyan Jin"), 40.dp)
                Column {
                    Body("Sufiyan Jin", weight = FontWeight.SemiBold)
                    Caption("Branch Manager (Jaipur Hub)")
                }
            }
        }
        CvCard(radius = 16.dp) {
            CardTitle("Facility Capacity")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FacilityItem("8 Bays", "Total Servicing Area", Modifier.weight(1f))
                FacilityItem("2 Washing", "Water Bay Stations", Modifier.weight(1f))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SecondaryButton("Edit Branch", Modifier.weight(1f))
            PrimaryButton("Manage Staff", Modifier.weight(1f))
        }
    }
}

/** Placeholder map tile with a centred pin (the design's "Map-Snippet"). */
@Composable
private fun MapSnippet() {
    val c = Cv.colors
    Box(
        Modifier.fillMaxWidth().height(100.dp).clip(RoundedCornerShape(12.dp)).background(c.primary.copy(alpha = 0.08f)),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(36.dp).clip(CircleShape).background(c.surface), contentAlignment = Alignment.Center) {
            Icon(Icons.Outlined.Place, "Branch location", tint = c.primary, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun FacilityItem(value: String, label: String, modifier: Modifier = Modifier) {
    val c = Cv.colors
    Column(
        modifier.clip(RoundedCornerShape(12.dp)).background(c.background).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(value, style = MaterialTheme.typography.titleSmall, color = c.text)
        Caption(label)
    }
}

@Composable
fun BranchPerformanceScreen() {
    val c = Cv.colors
    CvScreen("Jaipur Performance", subtitle = "Real-time operational dashboard") {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Body("Comparing performance of:", Modifier.weight(1f), weight = FontWeight.Bold)
            Box(Modifier.clip(RoundedCornerShape(8.dp)).background(c.indigo.copy(alpha = 0.08f)).padding(horizontal = 12.dp, vertical = 6.dp)) {
                Text("This Month", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = c.indigo)
            }
        }
        StatGrid(
            listOf(
                Stat("Revenue", "₹22.8 Lakh", "+14.2% vs target", Tone.Green),
                Stat("Jobs Completed", "245 Cars", "+8% vs last month", Tone.Green),
                Stat("CSAT Rating", "4.9 / 5.0", "92% Happy Users", Tone.Blue),
                Stat("Avg Turnaround", "3.5 Hours", "Optimal Duration", Tone.Gray),
            ),
        )
        CvCard(radius = 16.dp) {
            CardTitle("Weekly Revenue Trend")
            BarChart(listOf(45f, 65f, 85f, 55f), listOf("W1", "W2", "W3", "W4"), c.primary, highlight = 2, height = 100.dp)
        }
        CvCard(radius = 16.dp) {
            CardTitle("Service Category Split")
            CategoryRow("General Service", "35%", c.primary)
            CategoryRow("AC & Electrical Repair", "30%", c.purple)
            CategoryRow("Brake and Mechanical", "25%", c.green)
        }
    }
}

@Composable
private fun CategoryRow(label: String, value: String, dot: Color) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(dot))
        Body(label, Modifier.weight(1f))
        Body(value, weight = FontWeight.Bold)
    }
}
