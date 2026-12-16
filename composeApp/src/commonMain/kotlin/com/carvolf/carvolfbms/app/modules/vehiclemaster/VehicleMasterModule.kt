package com.carvolf.carvolfbms.app.modules.vehiclemaster

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Business
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import com.carvolf.carvolfbms.app.design.components.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import com.carvolf.carvolfbms.app.design.components.AppScreen
import com.carvolf.carvolfbms.app.design.components.AppTabs
import com.carvolf.carvolfbms.app.design.components.IconTile
import com.carvolf.carvolfbms.app.design.components.Option
import com.carvolf.carvolfbms.app.design.components.ScreenColumn
import com.carvolf.carvolfbms.app.design.components.ScreenTopBar
import com.carvolf.carvolfbms.app.design.components.SectionCard
import com.carvolf.carvolfbms.app.design.components.SelectField
import com.carvolf.carvolfbms.app.design.components.StatusBadge
import com.carvolf.carvolfbms.app.design.components.TabItem
import com.carvolf.carvolfbms.app.design.theme.Spacing
import com.carvolf.carvolfbms.app.design.theme.tabular
import com.carvolf.carvolfbms.app.modules.LocalModuleNav
import com.carvolf.carvolfbms.app.modules.Module
import com.carvolf.carvolfbms.app.modules.ScreenDef
import com.carvolf.carvolfbms.app.ui.Statuses

// Design: CRM Reference / "27 — Vehicle Master (Mobile)". Sample data until the vehicle master API exists.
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
private fun ManufacturersScreen() {
    val nav = LocalModuleNav.current
    MasterPage("OEM Database", selectedTab = 0) {
        SectionCard(title = "OEM Records (${oems.size})", contentPadding = false) {
            oems.forEachIndexed { i, o ->
                if (i > 0) HorizontalDivider()
                ListItem(
                    headlineContent = { Text(o.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    supportingContent = {
                        Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                            Text("HQ: ${o.hq}", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${o.models} Models", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                        }
                    },
                    leadingContent = { IconTile(Icons.Outlined.Business) },
                    trailingContent = {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
                                Text("Linked", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${o.linked}", style = MaterialTheme.typography.bodyMedium.tabular(), color = MaterialTheme.colorScheme.onSurface)
                            }
                            IconButton(onClick = {}) { Icon(Icons.Outlined.Edit, contentDescription = "Edit ${o.name}") }
                        }
                    },
                    modifier = Modifier.clickable(onClick = { nav.open("27.2") }),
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

private val MANUFACTURERS = listOf("Honda", "Hyundai", "Tata Motors", "Suzuki").map { Option(it, it) }

@Composable
private fun ModelsScreen() {
    val nav = LocalModuleNav.current
    var oem by rememberSaveable { mutableStateOf("Honda") }
    MasterPage("OEM Models", selectedTab = 1) {
        // The design's filter reads "Honda" while listing all four models; the list is shown unfiltered.
        SelectField(MANUFACTURERS, oem, { oem = it }, label = "Manufacturer")
        SectionCard(title = "Linked Models List", contentPadding = false) {
            models.forEachIndexed { i, m ->
                if (i > 0) HorizontalDivider()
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

private val MODELS = listOf("All Civic", "All City", "All Creta", "All Nexon").map { Option(it, it) }

@Composable
private fun VariantsScreen() {
    var model by rememberSaveable { mutableStateOf("All Civic") }
    MasterPage("Model Variants", selectedTab = 2) {
        SelectField(MODELS, model, { model = it }, label = "Model")
        SectionCard(title = "Sub-Variants Specs", contentPadding = false) {
            variants.forEachIndexed { i, v ->
                if (i > 0) HorizontalDivider()
                SpecRow(
                    title = v.name, subtitle = v.model, tag = v.fuel,
                    specs = listOf("Engine Displacement" to v.engine, "Transmission Unit" to v.transmission),
                ) {
                    OutlinedButton(onClick = {}, modifier = Modifier.fillMaxWidth()) { Text("Edit Specs") }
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
    AppScreen(topBar = { ScreenTopBar(title, onBack = nav::back, subtitle = "Vehicle Master") }) {
        ScreenColumn {
            AppTabs(tabs.map { TabItem(it.first) }, selectedTab, { i -> if (i != selectedTab) nav.open(tabs[i].second) })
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
    val colorScheme = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    Column(
        Modifier.fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = Spacing.md, vertical = Spacing.sm),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
                Text(title, style = typography.labelLarge, color = colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, style = typography.bodySmall, color = colorScheme.onSurfaceVariant, maxLines = 1)
            }
            StatusBadge(tag, Statuses.markerTone)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            specs.forEach { (label, value) ->
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
                    Text(label, style = typography.bodySmall, color = colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(value, style = typography.labelLarge, color = colorScheme.onSurface, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
        }
        footer?.invoke()
    }
}
