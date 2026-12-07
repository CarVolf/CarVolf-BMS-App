package com.carvolf.carvolfbms.ui.screens.leads

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.carvolf.carvolfbms.ui.Cv
import com.carvolf.carvolfbms.ui.design.Avatar
import com.carvolf.carvolfbms.ui.design.Body
import com.carvolf.carvolfbms.ui.design.ButtonPair
import com.carvolf.carvolfbms.ui.design.Caption
import com.carvolf.carvolfbms.ui.design.CardTitle
import com.carvolf.carvolfbms.ui.design.CvCard
import com.carvolf.carvolfbms.ui.design.CvDropdown
import com.carvolf.carvolfbms.ui.design.CvIconButton
import com.carvolf.carvolfbms.ui.design.CvScreen
import com.carvolf.carvolfbms.ui.design.CvSearchBar
import com.carvolf.carvolfbms.ui.design.CvTextField
import com.carvolf.carvolfbms.ui.design.DonutProgress
import com.carvolf.carvolfbms.ui.design.HairLine
import com.carvolf.carvolfbms.ui.design.LabelValue
import com.carvolf.carvolfbms.ui.design.NanoChip
import com.carvolf.carvolfbms.ui.design.PrimaryButton
import com.carvolf.carvolfbms.ui.design.SecondaryButton
import com.carvolf.carvolfbms.ui.design.TimelineItem
import com.carvolf.carvolfbms.ui.design.Tone
import com.carvolf.carvolfbms.ui.design.initialsOf
import com.carvolf.carvolfbms.ui.design.rememberFilter
import com.carvolf.carvolfbms.ui.nav.LocalNav
import com.carvolf.carvolfbms.ui.nav.Module
import com.carvolf.carvolfbms.ui.nav.ScreenDef

// Design: CRM Reference / "03 — Leads Management (Mobile)".
val LeadsModule = Module(
    "03", "Leads Management", Icons.Outlined.TrendingUp,
    listOf(
        ScreenDef("03.1", "Lead List") { LeadListScreen() },
        ScreenDef("03.2", "Lead Details") { LeadDetailsScreen() },
        ScreenDef("03.3", "Add New Lead") { AddLeadScreen() },
    ),
)

private enum class LeadStatus(val label: String, val tone: Tone) {
    New("New", Tone.Blue), Contacted("Contacted", Tone.Yellow), Qualified("Qualified", Tone.Purple), Converted("Converted", Tone.Green)
}

private data class Lead(val name: String, val source: String, val phone: String, val time: String, val status: LeadStatus)

private val leads = listOf(
    Lead("Rahul Deshmukh", "Website", "+91 98230 14452", "Today, 10:15 AM", LeadStatus.New),
    Lead("Siddharth Roy", "Google Ads", "+91 97110 56214", "Yesterday", LeadStatus.Contacted),
    Lead("Priya Sharma", "Referral", "+91 95400 98110", "12 July 2026", LeadStatus.Qualified),
    Lead("Vikram Malhotra", "Walk-in", "+91 99870 33421", "10 July 2026", LeadStatus.Converted),
)

@Composable
fun LeadListScreen() {
    val nav = LocalNav.current
    CvScreen("Leads", trailing = {
        CvIconButton(Icons.Outlined.Add, "Add lead") { nav.open("03.3") }
        CvIconButton(Icons.Outlined.Tune, "Filters")
    }) {
        CvSearchBar("Search leads...")
        val tab = rememberFilter(listOf("All", "New", "Contacted", "Qualified", "Converted"))
        val shown = if (tab == 0) leads else leads.filter { it.status.ordinal == tab - 1 }
        if (shown.isEmpty()) Caption("No leads in this stage.")
        shown.forEach { lead ->
            CvCard(onClick = { nav.open("03.2") }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(lead.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Cv.colors.text, modifier = Modifier.weight(1f))
                    NanoChip(lead.status.label, lead.status.tone)
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    LabelValue("Source:", lead.source)
                    LabelValue("Phone:", lead.phone)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Caption(lead.time, Modifier.weight(1f))
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Cv.colors.subText, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
fun LeadDetailsScreen() {
    val c = Cv.colors
    CvScreen("Lead Details", footer = {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SecondaryButton("Call Client", Modifier.weight(1f), Icons.Outlined.Phone, c.primary, height = 44.dp)
            SecondaryButton("Email Client", Modifier.weight(1f), Icons.Outlined.Email, c.primary, height = 44.dp)
        }
        PrimaryButton("Convert to Customer")
    }) {
        CvCard(radius = 16.dp) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Avatar(initialsOf("Sushant Jain"), 56.dp)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Sushant Jain", style = MaterialTheme.typography.titleLarge, color = c.text)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NanoChip("Qualified", Tone.Purple)
                        Caption("via Web Inquiry")
                    }
                }
            }
            HairLine()
            IconLine(Icons.Outlined.Phone, "+91 97856 69999")
            IconLine(Icons.Outlined.Email, "sushant.jain@gmail.com")
        }
        CvCard {
            CardTitle("Vehicle Interest")
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(Icons.Outlined.DirectionsCar, null, tint = c.primary, modifier = Modifier.size(22.dp))
                Column {
                    Body("Hyundai Creta", weight = FontWeight.SemiBold)
                    Caption("Model Year: 2024")
                }
            }
            HairLine()
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                DonutProgress(0.669f, c.primary, 80.dp, "66.9%")
                Caption("Conversion probability, based on website engagement and advisor interactions.", Modifier.weight(1f))
            }
        }
        CvCard {
            CardTitle("Timeline Activity")
            Column {
                TimelineItem("First call log (Qualified)", "Today, 11:15 AM • by Priya Patel", Tone.Green)
                TimelineItem("Lead created from website", "10 July 2026, 02:30 PM", Tone.Blue, last = true)
            }
        }
    }
}

@Composable
private fun IconLine(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(icon, null, tint = Cv.colors.subText, modifier = Modifier.size(18.dp))
        Body(text)
    }
}

@Composable
fun AddLeadScreen() {
    val nav = LocalNav.current
    CvScreen("Add New Lead", footer = { ButtonPair("Cancel", "Save Lead", onSecondary = { nav.back() }) }) {
        CvTextField("Customer Name *", "Enter client's full name")
        CvTextField("Phone Number *", "Enter 10-digit mobile number", prefix = "+91", keyboardType = KeyboardType.Phone)
        CvTextField("Email Address", "Enter email address", keyboardType = KeyboardType.Email)
        CvDropdown("Lead Source", listOf("Website Inquiry", "Google Ads", "Referral", "Walk-in", "Social Media"))
        CvDropdown("Vehicle Interest", listOf("Hyundai Creta (2024)", "Maruti Swift (2023)", "Tata Nexon (2024)", "Honda City (2022)"))
        CvTextField("Notes / Special Instructions", "Type additional background details here...", lines = 4)
    }
}
