package com.carvolf.carvolfbms.ui.screens.vehicles

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carvolf.carvolfbms.ui.Cv
import com.carvolf.carvolfbms.ui.design.Caption
import com.carvolf.carvolfbms.ui.design.CardTitle
import com.carvolf.carvolfbms.ui.design.CvCard
import com.carvolf.carvolfbms.ui.design.CvDropdown
import com.carvolf.carvolfbms.ui.design.CvIconButton
import com.carvolf.carvolfbms.ui.design.CvScreen
import com.carvolf.carvolfbms.ui.design.CvSearchBar
import com.carvolf.carvolfbms.ui.design.CvTextField
import com.carvolf.carvolfbms.ui.design.HairLine
import com.carvolf.carvolfbms.ui.design.IconBadge
import com.carvolf.carvolfbms.ui.design.NanoChip
import com.carvolf.carvolfbms.ui.design.PrimaryButton
import com.carvolf.carvolfbms.ui.design.SecondaryButton
import com.carvolf.carvolfbms.ui.design.Tone
import com.carvolf.carvolfbms.ui.design.rememberFilter
import com.carvolf.carvolfbms.ui.nav.LocalNav
import com.carvolf.carvolfbms.ui.nav.Module
import com.carvolf.carvolfbms.ui.nav.ScreenDef

// Design: CRM Reference / "05 — Vehicle Management (Mobile)". Mock data mirrors the design copy.
val VehiclesModule = Module(
    "05", "Vehicle Management", Icons.Outlined.DirectionsCar,
    listOf(
        ScreenDef("05.1", "Vehicle List") { VehicleListScreen() },
        ScreenDef("05.2", "Vehicle Details") { VehicleDetailsScreen() },
        ScreenDef("05.3", "Add Vehicle") { AddVehicleScreen() },
    ),
)

private data class Vehicle(val model: String, val plate: String, val owner: String, val active: Boolean)

private val vehicles = listOf(
    Vehicle("Volkswagen Polo GT", "RJ14-UF-0666", "Sufiyan Saifi", true),
    Vehicle("Hyundai Creta", "MH-12-CD-5678", "Rahul Sharma", true),
    Vehicle("BMW 3 Series", "MH-01-GH-3456", "Priya Nair", false),
    Vehicle("Toyota Fortuner", "MH-14-IJ-7890", "Anjali Desai", true),
    Vehicle("Kia Seltos", "MH-02-AB-1234", "Amit Sharma", false),
)

@Composable
fun VehicleListScreen() {
    val nav = LocalNav.current
    val c = Cv.colors
    Box(Modifier.fillMaxSize()) {
        CvScreen("Vehicles", trailing = { CvIconButton(Icons.Outlined.Tune, "Filters") }, contentPadding = PaddingValues(16.dp), spacing = 12.dp) {
            CvSearchBar("Search vehicles...")
            val tab = rememberFilter(listOf("All", "Active", "Inactive"), selectedColor = Cv.colors.brand, selectedTextColor = Cv.colors.onBrand)
            val shown = when (tab) {
                1 -> vehicles.filter { it.active }
                2 -> vehicles.filter { !it.active }
                else -> vehicles
            }
            if (shown.isEmpty()) Caption("No vehicles here yet.")
            shown.forEach { v ->
                CvCard(radius = 16.dp, onClick = { nav.open("05.2") }) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        IconBadge(Icons.Outlined.DirectionsCar, Tone.Blue, 64.dp)
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(v.model, style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold), color = c.text, modifier = Modifier.weight(1f), maxLines = 1)
                                NanoChip(if (v.active) "Active" else "Inactive", if (v.active) Tone.Green else Tone.Gray)
                            }
                            Text(v.plate, style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp, fontWeight = FontWeight.Medium), color = c.primary)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Outlined.Person, null, tint = c.subText, modifier = Modifier.size(14.dp))
                                Caption("Owner: ${v.owner}", maxLines = 1)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(64.dp)) // clears the FAB
        }
        Box(
            Modifier.align(Alignment.BottomEnd).padding(24.dp).size(56.dp)
                .shadow(16.dp, CircleShape, ambientColor = c.primary, spotColor = c.primary).clip(CircleShape).background(c.primary)
                .clickable(role = Role.Button, onClickLabel = "Add vehicle") { nav.open("05.3") },
            contentAlignment = Alignment.Center,
        ) { Icon(Icons.Outlined.Add, "Add vehicle", tint = c.onPrimary, modifier = Modifier.size(24.dp)) }
    }
}

@Composable
fun VehicleDetailsScreen() {
    val nav = LocalNav.current
    val c = Cv.colors
    CvScreen("Vehicle Details", contentPadding = PaddingValues(16.dp), footer = {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SecondaryButton("Edit Vehicle", Modifier.weight(1f), height = 46.dp)
            PrimaryButton("Book Service", Modifier.weight(1f).height(46.dp)) { nav.open("06.1") }
        }
    }) {
        // Vehicle-Banner: the design uses a photo; shown here as a tinted banner with a car glyph.
        Box(
            Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(20.dp)).background(c.primary.copy(alpha = 0.08f)),
            contentAlignment = Alignment.Center,
        ) { Icon(Icons.Outlined.DirectionsCar, null, tint = c.primary, modifier = Modifier.size(96.dp)) }
        Row(Modifier.padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Volkswagen Polo GT", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold), color = c.text)
                Text("Model Year: 2020", style = MaterialTheme.typography.labelLarge, color = c.subText)
            }
            NanoChip("ACTIVE", Tone.Green)
        }
        CvCard(padding = 8.dp, spacing = 8.dp) {
            Text("Engine Specification", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold), color = c.text, modifier = Modifier.padding(start = 12.dp, top = 8.dp))
            Column {
                SpecRow("Engine", "3.8L-V6 Twin Turbo Diesel")
                HairLine()
                SpecRow("Transmission", "5 Speed Manual")
                HairLine()
                SpecRow("Fuel Type", "Diesel")
            }
        }
        CvCard(radius = 16.dp) {
            CardTitle("Owner Details")
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.size(40.dp).clip(CircleShape).background(c.primary.copy(alpha = 0.08f)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.Person, null, tint = c.primary, modifier = Modifier.size(20.dp))
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Sufiyan Saifi", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = c.text)
                    Caption("+91 98230 12345")
                }
            }
        }
        CvCard(radius = 16.dp) {
            CardTitle("Service Statistics")
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                StatBlock("LAST SERVICE", "16 July 2026", c.text, Modifier.weight(1f))
                StatBlock("TOTAL VISITS", "12 Times", c.primary, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun SpecRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium), color = Cv.colors.text, modifier = Modifier.weight(0.4f))
        Text(value, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium), color = Cv.colors.text, modifier = Modifier.weight(0.6f))
    }
}

@Composable
private fun StatBlock(label: String, value: String, valueColor: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = Cv.colors.subText)
        Text(value, style = MaterialTheme.typography.titleSmall, color = valueColor)
    }
}

@Composable
fun AddVehicleScreen() {
    val nav = LocalNav.current
    CvScreen("Add Vehicle", contentPadding = PaddingValues(16.dp), footer = {
        PrimaryButton("Save Vehicle") { nav.back() }
    }) {
        CvCard(radius = 16.dp, padding = 20.dp, spacing = 16.dp) {
            CvTextField("Registration Number *", "e.g. MH-12-CD-5678")
            CvDropdown("Make *", listOf("Hyundai", "Maruti Suzuki", "Tata", "Kia", "Toyota", "Volkswagen", "BMW"))
            CvDropdown("Model *", listOf("Creta", "Swift", "Nexon", "Seltos", "Fortuner", "Polo GT", "3 Series"))
            CvTextField("VIN / Chassis Number", "Enter 17-character VIN")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CvDropdown("Fuel Type", listOf("Petrol", "Diesel", "CNG", "Electric", "Hybrid"), Modifier.weight(1f))
                CvDropdown("Transmission", listOf("Manual", "Automatic", "AMT", "CVT", "DCT"), Modifier.weight(1f))
            }
            CvTextField("Model Year *", "e.g. 2024", keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
            CvDropdown("Owner *", listOf("Sufiyan Saifi", "Anjali Gupta", "Amit Sharma", "Rahul Verma", "Priya Nair"))
        }
    }
}
