package com.carvolf.carvolfbms.ui.screens.customers

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.carvolf.carvolfbms.ui.design.CvDropdown
import com.carvolf.carvolfbms.ui.design.CvIconButton
import com.carvolf.carvolfbms.ui.design.CvScreen
import com.carvolf.carvolfbms.ui.design.CvSearchBar
import com.carvolf.carvolfbms.ui.design.HairLine
import com.carvolf.carvolfbms.ui.design.NanoChip
import com.carvolf.carvolfbms.ui.design.PrimaryButton
import com.carvolf.carvolfbms.ui.design.SecondaryButton
import com.carvolf.carvolfbms.ui.design.Tone
import com.carvolf.carvolfbms.ui.design.initialsOf
import com.carvolf.carvolfbms.ui.design.rememberFilter
import com.carvolf.carvolfbms.ui.nav.LocalNav
import com.carvolf.carvolfbms.ui.nav.Module
import com.carvolf.carvolfbms.ui.nav.ScreenDef

// Design: CRM Reference / "04 — Customer Management (Mobile)". Mock data mirrors the design copy.
val CustomersModule = Module(
    "04", "Customer Management", Icons.Outlined.People,
    listOf(
        ScreenDef("04.1", "Customer Directory") { CustomerDirectoryScreen() },
        ScreenDef("04.2", "Customer Profile") { CustomerProfileScreen() },
        ScreenDef("04.3", "Service History") { ServiceHistoryScreen() },
    ),
)

// The design's tier chips are "Label" placeholders in Red / Yellow / Default variants.
private enum class Tier(val label: String, val tone: Tone) { Vip("VIP", Tone.Red), Gold("Gold", Tone.Yellow), Standard("Standard", Tone.Gray) }

private data class Customer(
    val name: String, val phone: String, val vehicles: Int, val lastVisit: String, val tier: Tier, val active: Boolean,
)

private val customers = listOf(
    Customer("Anjali Gupta", "+91 98334 11223", 2, "15 July 2026", Tier.Vip, true),
    Customer("Amit Sharma", "+91 97110 56789", 1, "10 July 2026", Tier.Gold, true),
    Customer("Rahul Verma", "+91 98230 12345", 1, "08 July 2026", Tier.Vip, true),
    Customer("Rajesh Patel", "+91 99980 43210", 3, "02 July 2026", Tier.Standard, false),
    Customer("Priya Nair", "+91 95400 98765", 2, "28 June 2026", Tier.Gold, false),
)

@Composable
fun CustomerDirectoryScreen() {
    val nav = LocalNav.current
    val c = Cv.colors
    Box(Modifier.fillMaxSize()) {
        CvScreen("Customers", trailing = { CvIconButton(Icons.Outlined.Tune, "Filters") }, spacing = 12.dp) {
            CvSearchBar("Search customers by name or phone...")
            val tab = rememberFilter(listOf("All", "Active", "Inactive"))
            val shown = when (tab) {
                1 -> customers.filter { it.active }
                2 -> customers.filter { !it.active }
                else -> customers
            }
            if (shown.isEmpty()) Caption("No customers here yet.")
            shown.forEach { cu ->
                CvCard(radius = 16.dp, onClick = { nav.open("04.2") }) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Avatar(initialsOf(cu.name), 48.dp)
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(cu.name, style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp, fontWeight = FontWeight.SemiBold), color = c.text, maxLines = 1)
                                NanoChip(cu.tier.label, cu.tier.tone)
                            }
                            Caption(cu.phone)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                VehicleBadge(if (cu.vehicles == 1) "1 Vehicle" else "${cu.vehicles} Vehicles")
                                Caption("Last visit: ${cu.lastVisit}", maxLines = 1)
                            }
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = c.subText, modifier = Modifier.size(20.dp))
                    }
                }
            }
            Spacer(Modifier.height(64.dp)) // clears the FAB
        }
        // No "Add Customer" screen exists in the design; the FAB is shown but has no destination yet.
        Fab(Icons.Outlined.Add, "Add customer", Modifier.align(Alignment.BottomEnd).padding(24.dp)) {}
    }
}

@Composable
private fun VehicleBadge(text: String) {
    val c = Cv.colors
    Box(Modifier.clip(RoundedCornerShape(4.dp)).background(c.primary.copy(alpha = 0.08f)).padding(horizontal = 6.dp, vertical = 2.dp)) {
        Text(text, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = c.primary)
    }
}

@Composable
private fun Fab(icon: ImageVector, description: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val c = Cv.colors
    Box(
        modifier.size(56.dp).shadow(12.dp, CircleShape, ambientColor = c.primary, spotColor = c.primary).clip(CircleShape).background(c.primary)
            .clickable(role = Role.Button, onClickLabel = description, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, description, tint = c.onPrimary, modifier = Modifier.size(24.dp)) }
}

@Composable
fun CustomerProfileScreen() {
    val nav = LocalNav.current
    val c = Cv.colors
    CvScreen("Customer Profile", contentPadding = androidx.compose.foundation.layout.PaddingValues(24.dp), spacing = 20.dp) {
        CvCard(radius = 16.dp, padding = 20.dp, spacing = 16.dp) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Avatar(initialsOf("Anjali Gupta"), 56.dp)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Anjali Gupta", style = MaterialTheme.typography.titleLarge, color = c.text)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NanoChip("VIP", Tone.Red)
                        Caption("Client since 2021")
                    }
                }
            }
            HairLine()
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                DetailRow(Icons.Outlined.Phone, "+91 98334 11223")
                DetailRow(Icons.Outlined.Email, "anjali.gupta@outlook.com")
                DetailRow(Icons.Outlined.LocationOn, "Flat 502, Sky High Towers, Powai, Mumbai - 400076")
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            CardTitle("Vehicles Owned (2)")
            OwnedVehicle("Hyundai Creta", "MH-12-CD-5678", "1.5L CRDi Diesel • 2022") { nav.open("05.2") }
            OwnedVehicle("Maruti Swift", "MH-03-EF-9012", "1.2L DualJet Petrol • 2019") { nav.open("05.2") }
        }
        CvCard(onClick = { nav.open("04.3") }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CardTitle("Engagement Summary", Modifier.weight(1f))
                Text("Service History", style = MaterialTheme.typography.labelLarge, color = c.primary)
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = c.primary, modifier = Modifier.size(16.dp))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                SummaryItem("Total Spent", "₹48,900", Modifier.weight(1f))
                SummaryItem("Visits Count", "6 Services", Modifier.weight(1f))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SecondaryButton("Call", Modifier.weight(1f), Icons.Outlined.Phone, c.primary, height = 46.dp)
            SecondaryButton("Message", Modifier.weight(1f), Icons.AutoMirrored.Outlined.Chat, c.primary, height = 46.dp)
            PrimaryButton("Edit Profile", Modifier.weight(1f).height(46.dp))
        }
    }
}

@Composable
private fun DetailRow(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Icon(icon, null, tint = Cv.colors.subText, modifier = Modifier.size(18.dp))
        Body(text, Modifier.weight(1f))
    }
}

@Composable
private fun OwnedVehicle(model: String, plate: String, spec: String, onClick: () -> Unit) {
    val c = Cv.colors
    CvCard(spacing = 8.dp, onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.DirectionsCar, null, tint = c.primary, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text(model, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = c.text, modifier = Modifier.weight(1f), maxLines = 1)
            Text(plate, style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold), color = c.primary)
        }
        Caption(spec)
    }
}

@Composable
private fun SummaryItem(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Caption(label)
        Text(value, style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp, fontWeight = FontWeight.SemiBold), color = Cv.colors.text)
    }
}

private enum class ServiceStatus(val label: String, val tone: Tone) { InProgress("In Progress", Tone.Indigo), Completed("Completed", Tone.Green) }

private data class ServiceRecord(
    val id: String, val date: String, val title: String, val vehicle: String, val advisor: String, val amount: String, val status: ServiceStatus,
)

private val history = listOf(
    ServiceRecord("CVS-8219", "15 Oct 2026", "Periodic Service (Major)", "Hyundai Creta", "Rahul Sharma", "₹8,500", ServiceStatus.InProgress),
    ServiceRecord("CVS-8212", "24 Jun 2026", "Brake Pad Replacement", "Hyundai Creta", "Sarah Khan", "₹4,200", ServiceStatus.Completed),
    ServiceRecord("CVS-8004", "12 Jan 2026", "AC Gas Refill & Clean", "Maruti Swift", "Rohan Patil", "₹3,100", ServiceStatus.Completed),
    ServiceRecord("CVS-7890", "04 Nov 2025", "Wheel Alignment", "Maruti Swift", "Aditya Ojha", "₹1,850", ServiceStatus.Completed),
)

@Composable
fun ServiceHistoryScreen() {
    val c = Cv.colors
    CvScreen("Service History", spacing = 12.dp) {
        CvCard(spacing = 12.dp) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Anjali Gupta", style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp, fontWeight = FontWeight.SemiBold), color = c.text)
                Box(Modifier.width(1.dp).height(16.dp).background(c.stroke))
                Body("Total: ${history.size} Records", color = c.subText)
            }
            CvDropdown(null, listOf("All Time", "Last 3 Months", "Last 6 Months", "Last 12 Months"))
        }
        history.forEach { r ->
            CvCard(spacing = 12.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(r.id, style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp), color = c.primary, modifier = Modifier.weight(1f))
                    Text(r.date, style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp), color = c.subText)
                }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(r.title, style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp, fontWeight = FontWeight.SemiBold), color = c.text)
                    Text("${r.vehicle}  •  Advisor: ${r.advisor}", style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp), color = c.subText)
                }
                HairLine()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(r.amount, style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold), color = c.text, modifier = Modifier.weight(1f))
                    NanoChip(r.status.label, r.status.tone)
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.Filled.KeyboardArrowDown, null, tint = c.subText, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
