package com.carvolf.carvolfbms.app.modules.vehiclemaster

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import com.carvolf.carvolfbms.app.ghostm.GmIcons
import com.carvolf.carvolfbms.app.ghostm.GmTheme
import com.carvolf.carvolfbms.app.ghostm.components.ButtonSize
import com.carvolf.carvolfbms.app.ghostm.components.ButtonVariant
import com.carvolf.carvolfbms.app.ghostm.components.FieldSize
import com.carvolf.carvolfbms.app.ghostm.components.GmButton
import com.carvolf.carvolfbms.app.ghostm.components.GmCard
import com.carvolf.carvolfbms.app.ghostm.components.GmDivider
import com.carvolf.carvolfbms.app.ghostm.components.GmIconButton
import com.carvolf.carvolfbms.app.ghostm.components.GmIconTile
import com.carvolf.carvolfbms.app.ghostm.components.GmListRow
import com.carvolf.carvolfbms.app.ghostm.components.GmOption
import com.carvolf.carvolfbms.app.ghostm.components.GmPage
import com.carvolf.carvolfbms.app.ghostm.components.GmPageColumn
import com.carvolf.carvolfbms.app.ghostm.components.GmSelectField
import com.carvolf.carvolfbms.app.ghostm.components.GmStatusBadge
import com.carvolf.carvolfbms.app.ghostm.components.GmTab
import com.carvolf.carvolfbms.app.ghostm.components.GmTabs
import com.carvolf.carvolfbms.app.ghostm.components.GmTopBar
import com.carvolf.carvolfbms.app.ghostm.tokens.GmSpacing
import com.carvolf.carvolfbms.app.ghostm.tokens.GmType
import com.carvolf.carvolfbms.app.modules.LocalModuleNav
import com.carvolf.carvolfbms.app.modules.Module
import com.carvolf.carvolfbms.app.modules.ScreenDef
import com.carvolf.carvolfbms.app.ui.Statuses

// Design: CRM Reference / "27 — Vehicle Master (Mobile)". Sample data until the vehicle master API exists.
val VehicleMasterModule = Module(
    "27", "Vehicle Master", GmIcons.Car,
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
private fun ManufacturersScreen() {
    val nav = LocalModuleNav.current
    val colors = GmTheme.colors
    MasterPage("OEM Database", selectedTab = 0) {
        GmCard(title = "OEM Records (${oems.size})", contentPadding = false) {
            oems.forEachIndexed { i, o ->
                if (i > 0) GmDivider()
                GmListRow(
                    o.name,
                    description = "HQ: ${o.hq}",
                    meta = "${o.models} Models",
                    leading = { GmIconTile(GmIcons.Building) },
                    trailing = {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.xs)) {
                            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(GmSpacing.xxs)) {
                                Text("Linked", style = GmType.bodySmall, color = colors.textMuted)
                                Text("${o.linked}", style = GmType.numeric, color = colors.textPrimary)
                            }
                            GmIconButton(GmIcons.Pencil, "Edit ${o.name}", onClick = {})
                        }
                    },
                    onClick = { nav.open("27.2") },
                )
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

private val MANUFACTURERS = listOf("Honda", "Hyundai", "Tata Motors", "Suzuki").map { GmOption(it, it) }

@Composable
private fun ModelsScreen() {
    val nav = LocalModuleNav.current
    var oem by rememberSaveable { mutableStateOf("Honda") }
    MasterPage("OEM Models", selectedTab = 1) {
        // The design's filter reads "Honda" while listing all four models; the list is shown unfiltered.
        GmSelectField(MANUFACTURERS, oem, { oem = it }, label = "Manufacturer", size = FieldSize.Medium)
        GmCard(title = "Linked Models List", contentPadding = false) {
            models.forEachIndexed { i, m ->
                if (i > 0) GmDivider()
                SpecRow(
                    title = m.name, subtitle = "Manufacturer: ${m.oem}", tag = m.body,
                    specs = listOf("Generation Range" to m.years, "Variants Linked" to "${m.variants} active", "Available Fuels" to m.fuels),
                    onClick = { nav.open("27.3") },
                )
            }
        }
    }
}

/* ---------- 27.3 Variants ---------- */

private data class Variant(val name: String, val model: String, val fuel: String, val engine: String, val transmission: String)

private val variants = listOf(
    Variant("1.5L Turbo CVT Oriel", "Honda Civic", "Petrol", "1498cc, 4-Cyl Turbo", "CVT Auto"),
    Variant("1.5L i-VTEC VX", "Honda City", "Petrol", "1497cc, i-VTEC", "5-Speed Manual"),
    Variant("1.5L CRDi SX Plus", "Hyundai Creta", "Diesel", "1493cc, CRDi Diesel", "6-Speed Automatic"),
)

private val MODELS = listOf("All Civic", "All City", "All Creta", "All Nexon").map { GmOption(it, it) }

@Composable
private fun VariantsScreen() {
    var model by rememberSaveable { mutableStateOf("All Civic") }
    MasterPage("Model Variants", selectedTab = 2) {
        GmSelectField(MODELS, model, { model = it }, label = "Model", size = FieldSize.Medium)
        GmCard(title = "Sub-Variants Specs", contentPadding = false) {
            variants.forEachIndexed { i, v ->
                if (i > 0) GmDivider()
                SpecRow(
                    title = v.name, subtitle = v.model, tag = v.fuel,
                    specs = listOf("Engine Displacement" to v.engine, "Transmission Unit" to v.transmission),
                ) {
                    GmButton("Edit Specs", onClick = {}, variant = ButtonVariant.Outline, size = ButtonSize.Small, fullWidth = true)
                }
            }
        }
    }
}

/* ---------- Shared private pieces ---------- */

private val tabs = listOf("Manufacturers" to "27.1", "Models" to "27.2", "Variants" to "27.3")

/** "Vehicle Master" subtitle, the Manufacturers / Models / Variants tabs, then the page body. */
@Composable
private fun MasterPage(title: String, selectedTab: Int, content: @Composable ColumnScope.() -> Unit) {
    val nav = LocalModuleNav.current
    GmPage(topBar = { GmTopBar(title, onBack = nav::back, subtitle = "Vehicle Master") }) {
        GmPageColumn {
            GmTabs(tabs.map { GmTab(it.first) }, selectedTab, { i -> if (i != selectedTab) nav.open(tabs[i].second) })
            content()
        }
    }
}

/** A master record: name, its parent, a fact tag (body type, fuel), then label-over-value specs side by side. */
@Composable
private fun SpecRow(
    title: String,
    subtitle: String,
    tag: String,
    specs: List<Pair<String, String>>,
    onClick: (() -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
) {
    val colors = GmTheme.colors
    Column(
        Modifier.fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = GmSpacing.rowHorizontal, vertical = GmSpacing.rowVertical),
        verticalArrangement = Arrangement.spacedBy(GmSpacing.md),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(GmSpacing.xxs)) {
                Text(title, style = GmType.label, color = colors.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, style = GmType.bodySmall, color = colors.textMuted, maxLines = 1)
            }
            GmStatusBadge(tag, Statuses.markerTone)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(GmSpacing.md)) {
            specs.forEach { (label, value) ->
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(GmSpacing.xxs)) {
                    Text(label, style = GmType.bodySmall, color = colors.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(value, style = GmType.label, color = colors.textPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
        }
        footer?.invoke()
    }
}
