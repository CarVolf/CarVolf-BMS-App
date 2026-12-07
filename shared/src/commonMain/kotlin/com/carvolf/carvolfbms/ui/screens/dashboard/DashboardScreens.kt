package com.carvolf.carvolfbms.ui.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.NoteAdd
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.carvolf.carvolfbms.ui.Cv
import com.carvolf.carvolfbms.ui.design.Avatar
import com.carvolf.carvolfbms.ui.design.Body
import com.carvolf.carvolfbms.ui.design.Caption
import com.carvolf.carvolfbms.ui.design.CvCard
import com.carvolf.carvolfbms.ui.design.CvScreen
import com.carvolf.carvolfbms.ui.design.DonutProgress
import com.carvolf.carvolfbms.ui.design.HBar
import com.carvolf.carvolfbms.ui.design.QuickAction
import com.carvolf.carvolfbms.ui.design.SectionTitle
import com.carvolf.carvolfbms.ui.design.Stat
import com.carvolf.carvolfbms.ui.design.StatGrid
import com.carvolf.carvolfbms.ui.design.Tone
import com.carvolf.carvolfbms.ui.design.color
import com.carvolf.carvolfbms.ui.design.initialsOf
import com.carvolf.carvolfbms.ui.nav.LocalNav
import com.carvolf.carvolfbms.ui.nav.LocalSession
import com.carvolf.carvolfbms.ui.nav.Module
import com.carvolf.carvolfbms.ui.nav.ScreenDef

// Design: CRM Reference / "02 — Dashboard (Mobile)". Mock data mirrors the design copy.
val DashboardModule = Module(
    "02", "Dashboard", Icons.Outlined.Insights,
    listOf(
        ScreenDef("02.1", "Dashboard Overview") { DashboardOverviewScreen() },
        ScreenDef("02.2", "Staff Analytics") { StaffAnalyticsScreen() },
        ScreenDef("02.3", "Branch Analytics") { BranchAnalyticsScreen() },
    ),
)

private data class UpcomingVehicle(val model: String, val plate: String, val owner: String, val year: String, val fuel: String, val slot: String)

private val upcoming = listOf(
    UpcomingVehicle("BMW M5 Competition", "RJ14-UF-9666", "Sufiyan Jin", "2023", "Petrol", "10:30 AM"),
    UpcomingVehicle("Volkswagen Polo GT", "RJ14-UF-0666", "Aarav Mehta", "2020", "Diesel", "12:00 PM"),
    UpcomingVehicle("Hyundai Creta", "MH02-BK-4521", "Priya Sharma", "2024", "Petrol", "03:15 PM"),
)

@Composable
fun DashboardOverviewScreen() {
    val s = LocalSession.current
    val nav = LocalNav.current
    val c = Cv.colors
    CvScreen(
        title = s.garage, back = false,
        trailing = { Avatar(initialsOf(s.name), 40.dp) },
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Hello, ${s.name}", style = MaterialTheme.typography.titleLarge, color = c.text)
            Caption("${s.branch} • ${s.role} Panel")
        }
        SectionTitle("Quick Actions")
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            QuickAction("New Booking", Icons.Outlined.AddCircleOutline, c.primary, Modifier.weight(1f)) { nav.open("06.1") }
            QuickAction("Add Customer", Icons.Outlined.PersonAdd, c.green, Modifier.weight(1f)) { nav.open("04.1") }
            QuickAction("Create Estimate", Icons.Outlined.NoteAdd, c.orange, Modifier.weight(1f)) { nav.open("09.3") }
        }
        SectionTitle("Today's Hub Performance", "Analytics") { nav.open("02.2") }
        StatGrid(
            listOf(
                Stat("Total Vehicles", "16", "-2 vs yesterday", Tone.Red),
                Stat("Active Jobs", "24", "4 in progress", Tone.Blue),
                Stat("Pending Approvals", "7 Estimates", "Action required", Tone.Orange),
                Stat("Revenue", "₹12.45L", "+12.5% vs last week", Tone.Green),
            ),
        )
        CvCard(spacing = 12.dp, padding = 12.dp) {
            SectionTitle("Upcoming Vehicle", "View all") { nav.open("06.2") }
            upcoming.forEach { v -> CarCard(v) { nav.open("05.2") } }
        }
    }
}

@Composable
private fun CarCard(v: UpcomingVehicle, onClick: () -> Unit) {
    val c = Cv.colors
    CvCard(radius = 16.dp, padding = 12.dp, onClick = onClick) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(84.dp).clip(RoundedCornerShape(8.dp)).background(c.primary.copy(alpha = 0.08f)), contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.DirectionsCar, null, tint = c.primary, modifier = Modifier.size(40.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Body(v.model, weight = FontWeight.Bold, maxLines = 1)
                Caption(v.plate, color = c.text)
                Caption(v.owner)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Caption(v.year); Caption(v.fuel); Caption("Slot ${v.slot}", color = c.primary)
                }
            }
        }
    }
}

private data class Tech(val name: String, val role: String, val rating: String)

private val topTechs = listOf(
    Tech("Sufiyan Jin", "Lead Engineer", "4.9"),
    Tech("Akram Khan", "Senior Technician", "4.8"),
    Tech("Rohan Patil", "Electrical Specialist", "4.7"),
)

@Composable
fun StaffAnalyticsScreen() {
    CvScreen("Staff Analytics") {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Staff Efficiency", style = MaterialTheme.typography.titleLarge, color = Cv.colors.text)
            Caption("Active output and diagnostic turnaround ratings")
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MiniStat("12 Active", "Engineers on floor", Modifier.weight(1f))
            MiniStat("4.2 Jobs", "Avg completed/day", Modifier.weight(1f))
            MiniStat("89.6%", "On-time turnaround", Modifier.weight(1f))
        }
        CvCard {
            SectionTitle("Turnaround Rates by Technician")
            listOf("Sufiyan Jin" to 0.96f, "Akram Khan" to 0.93f, "Rohan Patil" to 0.91f, "Vikram Singh" to 0.89f, "Aditya Ojha" to 0.84f)
                .forEach { (n, f) -> HBar(n, "${(f * 100).toInt()}%", f) }
        }
        CvCard {
            SectionTitle("Top 3 Performers")
            topTechs.forEachIndexed { i, t -> PerformerRow(i + 1, t) }
        }
    }
}

@Composable
fun BranchAnalyticsScreen() {
    val c = Cv.colors
    CvScreen("Branch Analytics") {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Comparative Performance", style = MaterialTheme.typography.titleLarge, color = c.text)
            Caption("Revenue and service output metrics across 5 branches")
        }
        CvCard {
            SectionTitle("Monthly Revenue Comparison")
            HBar("Jaipur Branch", "₹24.50L", 1f)
            HBar("Mumbai Branch", "₹18.20L", 0.74f, c.green)
            HBar("Delhi Branch", "₹14.20L", 0.58f, c.orange)
        }
        CvCard {
            SectionTitle("Hub Utilization Capacity")
            Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier) {
                listOf(Triple("Bay Space", 0.82f, Tone.Blue), Triple("Staff Duty", 0.91f, Tone.Green), Triple("Retention", 0.76f, Tone.Orange)).forEach { (l, f, t) ->
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        DonutProgress(f, t.color(), 72.dp)
                        Caption(l, color = c.text)
                    }
                }
            }
        }
        CvCard {
            SectionTitle("Performance Index")
            listOf(Tech("Jaipur Branch", "Rajesh Kumar, Manager", "4.9"), Tech("Mumbai Branch", "Neha Gupta, Manager", "4.7"), Tech("Delhi Branch", "Arjun Rao, Manager", "4.5"))
                .forEachIndexed { i, t -> PerformerRow(i + 1, t) }
        }
    }
}

@Composable
private fun MiniStat(value: String, label: String, modifier: Modifier) {
    CvCard(modifier, padding = 12.dp, spacing = 4.dp) {
        Text(value, style = MaterialTheme.typography.titleSmall, color = Cv.colors.primary, maxLines = 1)
        Caption(label, maxLines = 2)
    }
}

@Composable
private fun PerformerRow(rank: Int, t: Tech) {
    val c = Cv.colors
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("#$rank", style = MaterialTheme.typography.labelLarge, color = c.subText)
        Avatar(initialsOf(t.name), 40.dp)
        Column(Modifier.weight(1f)) {
            Body(t.name, weight = FontWeight.SemiBold)
            Caption("Role: ${t.role}")
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(Icons.Filled.Star, null, tint = c.yellow, modifier = Modifier.size(16.dp))
            Body(t.rating, weight = FontWeight.SemiBold)
        }
    }
}
