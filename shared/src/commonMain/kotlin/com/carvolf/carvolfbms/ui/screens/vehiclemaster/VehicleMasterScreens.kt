package com.carvolf.carvolfbms.ui.screens.vehiclemaster

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carvolf.carvolfbms.ui.Cv
import com.carvolf.carvolfbms.ui.design.Caption
import com.carvolf.carvolfbms.ui.design.CvCard
import com.carvolf.carvolfbms.ui.design.CvScreen
import com.carvolf.carvolfbms.ui.design.NanoChip
import com.carvolf.carvolfbms.ui.design.Tone
import com.carvolf.carvolfbms.ui.nav.LocalNav
import com.carvolf.carvolfbms.ui.nav.Module
import com.carvolf.carvolfbms.ui.nav.ScreenDef

// Design: CRM Reference / "27 — Vehicle Master (Mobile)".
val VehicleMasterModule = Module(
    "27", "Vehicle Master", Icons.Outlined.DirectionsCar,
    listOf(
        ScreenDef("27.1", "Manufacturers") { ManufacturersScreen() },
        ScreenDef("27.2", "Models") { ModelsScreen() },
        ScreenDef("27.3", "Variants") { VariantsScreen() },
    ),
)

/* ---------- 27.1 Manufacturers ---------- */

private data class Oem(val name: String, val hq: String, val models: Int, val linked: Int)

private val oems = listOf(
    Oem("Honda Motor Co.", "Japan", 14, 340),
    Oem("Hyundai Corp.", "South Korea", 18, 290),
    Oem("Tata Motors", "India", 22, 512),
    Oem("Suzuki India", "Japan / India", 16, 620),
)

@Composable
fun ManufacturersScreen() {
    val nav = LocalNav.current
    val c = Cv.colors
    MasterScreen("OEM Database", selectedTab = 0) {
        Heading("OEM Records (${oems.size})")
        oems.forEach { o ->
            CvCard(padding = 12.dp, onClick = { nav.open("27.2") }) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.size(40.dp).clip(RoundedCornerShape(8.dp)).background(c.background), contentAlignment = Alignment.Center) {
                        Text(o.name.take(1), style = MaterialTheme.typography.titleSmall.copy(fontSize = 16.sp), color = c.subText)
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Headline(o.name)
                        SmallLabel("HQ: ${o.hq} • ${o.models} Models")
                    }
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        SmallLabel("Linked")
                        Text("${o.linked}", style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold), color = c.primary)
                    }
                    Icon(Icons.Outlined.Edit, "Edit ${o.name}", tint = c.subText, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

/* ---------- 27.2 Models ---------- */

private data class VehicleModel(val name: String, val oem: String, val body: String, val years: String, val variants: Int, val fuels: String)

private val models = listOf(
    VehicleModel("Civic", "Honda", "Sedan", "2018 - 2026", 6, "Petrol, Hybrid"),
    VehicleModel("City", "Honda", "Sedan", "2016 - 2026", 4, "Petrol, Diesel"),
    VehicleModel("Creta", "Hyundai", "SUV", "2019 - 2026", 12, "Petrol, Diesel"),
    VehicleModel("Nexon", "Tata Motors", "Compact SUV", "2020 - 2026", 16, "Petrol, EV, Diesel"),
)

@Composable
fun ModelsScreen() {
    val nav = LocalNav.current
    MasterScreen("OEM Models", selectedTab = 1) {
        // The design's filter pill reads "Honda (Filter)" while listing all four models; it is shown unfiltered.
        Row(verticalAlignment = Alignment.CenterVertically) {
            Heading("Linked Models List", Modifier.weight(1f))
            FilterPill(listOf("Honda (Filter)", "Hyundai (Filter)", "Tata Motors (Filter)", "Suzuki (Filter)"))
        }
        models.forEach { m ->
            CvCard(spacing = 10.dp, onClick = { nav.open("27.3") }) {
                TitleChip(m.name, "Manufacturer: ${m.oem}", m.body, Tone.Blue, subtitleSmall = true)
                Row(Modifier.fillMaxWidth()) {
                    Spec("Generation Range", m.years, Modifier.weight(1f))
                    Spec("Variants Linked", "${m.variants} active", Modifier.weight(1f))
                    Spec("Available Fuels", m.fuels, Modifier.weight(1.1f), valueColor = Cv.colors.primary, end = true)
                }
            }
        }
    }
}

/* ---------- 27.3 Variants ---------- */

private data class Variant(val name: String, val model: String, val fuel: String, val fuelTone: Tone, val engine: String, val transmission: String)

private val variants = listOf(
    Variant("1.5L Turbo CVT Oriel", "Honda Civic", "Petrol", Tone.Blue, "1498cc, 4-Cyl Turbo", "CVT Auto"),
    Variant("1.5L i-VTEC VX", "Honda City", "Petrol", Tone.Blue, "1497cc, i-VTEC", "5-Speed Manual"),
    Variant("1.5L CRDi SX Plus", "Hyundai Creta", "Diesel", Tone.Green, "1493cc, CRDi Diesel", "6-Speed Automatic"),
)

@Composable
fun VariantsScreen() {
    val c = Cv.colors
    MasterScreen("Model Variants", selectedTab = 2) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Heading("Sub-Variants Specs", Modifier.weight(1f))
            FilterPill(listOf("All Civic (Filter)", "All City (Filter)", "All Creta (Filter)", "All Nexon (Filter)"))
        }
        variants.forEach { v ->
            CvCard(spacing = 10.dp) {
                TitleChip(v.name, v.model, v.fuel, v.fuelTone)
                Row(Modifier.fillMaxWidth()) {
                    Spec("Engine Displacement", v.engine, Modifier.weight(1f))
                    Spec("Transmission Unit", v.transmission, Modifier.weight(1f), valueColor = c.primary, end = true)
                }
                val shape = RoundedCornerShape(8.dp)
                Box(
                    Modifier.padding(vertical = 4.dp).fillMaxWidth().height(31.dp).clip(shape).border(1.dp, c.stroke, shape)
                        .clickable(role = Role.Button) {},
                    contentAlignment = Alignment.Center,
                ) {
                    Text("Edit Specs", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = c.text)
                }
            }
        }
    }
}

/* ---------- Shared private pieces ---------- */

private val tabs = listOf("Manufacturers" to "27.1", "Models" to "27.2", "Variants" to "27.3")

/** Header ("Vehicle Master" eyebrow) + the Manufacturers / Models / Variants tab strip + body. */
@Composable
private fun MasterScreen(title: String, selectedTab: Int, content: @Composable ColumnScope.() -> Unit) {
    CvScreen(title, subtitle = "Vehicle Master", contentPadding = PaddingValues(0.dp), spacing = 0.dp) {
        MasterTabs(selectedTab)
        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}

@Composable
private fun MasterTabs(selected: Int) {
    val c = Cv.colors
    val nav = LocalNav.current
    Column(Modifier.fillMaxWidth().background(c.surface)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            tabs.forEachIndexed { i, (label, id) ->
                val on = i == selected
                Box(
                    Modifier.weight(1f).clip(RoundedCornerShape(8.dp)).background(if (on) c.primary else c.background)
                        .clickable(role = Role.Tab) { if (!on) nav.open(id) }.padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(label, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = if (on) c.onPrimary else c.subText, maxLines = 1)
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(c.stroke))
    }
}

/** Small white bordered dropdown pill ("Honda (Filter)"). */
@Composable
private fun FilterPill(options: List<String>) {
    val c = Cv.colors
    var index by rememberSaveable { mutableStateOf(0) }
    var open by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(6.dp)
    Box {
        Row(
            Modifier.clip(shape).background(c.surface).border(1.dp, c.stroke, shape)
                .clickable(role = Role.DropdownList) { open = true }.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(options[index], style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal), color = c.text)
            Icon(Icons.Filled.KeyboardArrowDown, null, tint = c.text, modifier = Modifier.size(12.dp))
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            options.forEachIndexed { i, o -> DropdownMenuItem(text = { Text(o) }, onClick = { index = i; open = false }) }
        }
    }
}

@Composable
private fun Heading(text: String, modifier: Modifier = Modifier) =
    Text(text, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = Cv.colors.text, modifier = modifier)

@Composable
private fun Headline(text: String) =
    Text(text, style = MaterialTheme.typography.titleSmall, color = Cv.colors.text, maxLines = 1, overflow = TextOverflow.Ellipsis)

@Composable
private fun SmallLabel(text: String, modifier: Modifier = Modifier, size: Int = 11) =
    Text(text, style = MaterialTheme.typography.labelSmall.copy(fontSize = size.sp, fontWeight = FontWeight.Normal), color = Cv.colors.subText, modifier = modifier, maxLines = 1)

@Composable
private fun TitleChip(title: String, subtitle: String, chip: String, tone: Tone, subtitleSmall: Boolean = false) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Headline(title)
            if (subtitleSmall) SmallLabel(subtitle) else Caption(subtitle, maxLines = 1)
        }
        NanoChip(chip, tone)
    }
}

/** 10sp grey label over a 12sp semibold value. */
@Composable
private fun Spec(label: String, value: String, modifier: Modifier = Modifier, valueColor: Color = Cv.colors.text, end: Boolean = false) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(2.dp), horizontalAlignment = if (end) Alignment.End else Alignment.Start) {
        SmallLabel(label, size = 10)
        Text(value, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = valueColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
