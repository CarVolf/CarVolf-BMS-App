package com.carvolf.carvolfbms.app.modules.vehicles

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.BottomAppBar
import com.carvolf.carvolfbms.app.design.components.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import com.carvolf.carvolfbms.app.design.components.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.carvolf.carvolfbms.app.design.components.AppScreen
import com.carvolf.carvolfbms.app.design.components.Avatar
import com.carvolf.carvolfbms.app.design.components.AvatarSize
import com.carvolf.carvolfbms.app.design.components.EmptyState
import com.carvolf.carvolfbms.app.design.components.FieldKind
import com.carvolf.carvolfbms.app.design.components.KeyValueRow
import com.carvolf.carvolfbms.app.design.components.Option
import com.carvolf.carvolfbms.app.design.components.ScreenColumn
import com.carvolf.carvolfbms.app.design.components.ScreenTopBar
import com.carvolf.carvolfbms.app.design.components.SectionCard
import com.carvolf.carvolfbms.app.design.components.SelectField
import com.carvolf.carvolfbms.app.design.components.StatCard
import com.carvolf.carvolfbms.app.design.components.StatGrid
import com.carvolf.carvolfbms.app.design.components.UpperCase
import com.carvolf.carvolfbms.app.design.components.VehicleCard
import com.carvolf.carvolfbms.app.design.theme.Spacing
import com.carvolf.carvolfbms.app.design.theme.Widths
import com.carvolf.carvolfbms.app.modules.LocalModuleNav
import com.carvolf.carvolfbms.app.modules.Module
import com.carvolf.carvolfbms.app.modules.ScreenDef
import com.carvolf.carvolfbms.app.ui.StatusBadge
import com.carvolf.carvolfbms.app.ui.Statuses
import com.carvolf.carvolfbms.app.ui.formatNumber

// Design: CRM Reference / "05 — Vehicle Management (Mobile)". Sample data until the vehicles API exists.
val VehiclesModule = Module(
    "05", "Vehicle Management", Icons.Outlined.DirectionsCar,
    listOf(
        ScreenDef("05.1", "Vehicle List") { VehicleListScreen() },
        ScreenDef("05.2", "Vehicle Details") { VehicleDetailsScreen() },
        ScreenDef("05.3", "Add Vehicle") { AddVehicleScreen() },
    ),
)

/** [status] is a key of Statuses.vehicleStatus. */
private data class Vehicle(
    val model: String, val plate: String, val owner: String, val status: String,
    val year: Int, val fuel: String, val mileageKm: Int, val lastService: String,
)

private val vehicles = listOf(
    Vehicle("Volkswagen Polo GT", "RJ14-UF-0666", "Sufiyan Saifi", "active", 2020, "Diesel", 67897, "16 Jul 2025"),
    Vehicle("Hyundai Creta", "MH-12-CD-5678", "Rahul Sharma", "active", 2022, "Diesel", 32410, "2 Oct 2026"),
    Vehicle("BMW 3 Series", "MH-01-GH-3456", "Priya Nair", "inactive", 2019, "Petrol", 58120, "11 Jan 2026"),
    Vehicle("Toyota Fortuner", "MH-14-IJ-7890", "Anjali Desai", "active", 2021, "Diesel", 81300, "24 Aug 2026"),
    Vehicle("Kia Seltos", "MH-02-AB-1234", "Amit Sharma", "inactive", 2023, "Petrol", 14950, "5 May 2026"),
)

/** Last Service, Fuel Type and Mileage: the facts row of the vehicle card. */
private fun Vehicle.facts() = listOf("Last Service" to lastService, "Fuel Type" to fuel, "Mileage" to "${formatNumber(mileageKm)} km")

/** The list's filter chips: the vehicle statuses these sample vehicles use. */
private val VEHICLE_FILTERS = listOf("active", "inactive")

@Composable
private fun VehicleListScreen() {
    val nav = LocalModuleNav.current
    val search = rememberTextFieldState()
    var filter by rememberSaveable { mutableStateOf<String?>(null) }
    AppScreen(floatingActionButton = {
        FloatingActionButton(onClick = { nav.open("05.3") }) { Icon(Icons.Outlined.Add, contentDescription = "Add vehicle") }
    }, topBar = {
        ScreenTopBar("Vehicles", onBack = nav::back, actions = {
            IconButton(onClick = {}) { Icon(Icons.Outlined.Tune, contentDescription = "Filters") }
        })
    }) {
        // Search and filters stay put; below them either the scrolling list or, full height, the empty state.
        // (EmptyState is a full-size LazyColumn: never put it inside ScreenColumn's scroll.)
        Column(Modifier.fillMaxSize()) {
            Column(Modifier.padding(start = Spacing.screen, end = Spacing.screen, top = Spacing.screen), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                OutlinedTextField(
                    state = search,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search vehicles") },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    trailingIcon = if (search.text.isNotEmpty()) ({ IconButton(onClick = { search.clearText() }) { Icon(Icons.Outlined.Close, contentDescription = "Clear search") } }) else null,
                    keyboardOptions = FieldKind.Search.keyboardOptions,
                    lineLimits = TextFieldLineLimits.SingleLine,
                )
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    FilterChip(selected = filter == null, onClick = { filter = null }, label = { Text("All (${vehicles.size})") })
                    VEHICLE_FILTERS.forEach { key ->
                        FilterChip(
                            selected = filter == key,
                            onClick = { filter = key },
                            label = { Text("${Statuses.vehicleStatus.label(key)} (${vehicles.count { it.status == key }})") },
                        )
                    }
                }
            }
            val query = search.text.toString().trim()
            val shown = vehicles.filter {
                (filter == null || it.status == filter) &&
                    (query.isEmpty() || it.model.contains(query, ignoreCase = true) || it.plate.contains(query, ignoreCase = true))
            }
            if (shown.isEmpty()) {
                EmptyState("No vehicles match this search or filter.", title = "No Vehicles", icon = Icons.Outlined.DirectionsCar)
            } else ScreenColumn(fabClearance = true) {
                shown.forEach { v ->
                    VehicleCard(
                        v.model, v.plate,
                        makeYear = v.year.toString(),
                        facts = v.facts(),
                        status = { StatusBadge(Statuses.vehicleStatus, v.status) },
                        onClick = { nav.open("05.2") },
                    )
                }
            }
        }
    }
}

@Composable
private fun VehicleDetailsScreen() {
    val nav = LocalModuleNav.current
    AppScreen(
        topBar = { ScreenTopBar("Vehicle Details", onBack = nav::back) },
        bottomBar = {
            ActionBar {
                OutlinedButton(onClick = {}, modifier = Modifier.weight(1f)) { Text("Edit Vehicle") }
                Button(onClick = { nav.open("06.1") }, modifier = Modifier.weight(1f)) { Text("Book Service") }
            }
        },
    ) {
        ScreenColumn {
            // Until vehicles have photos, the card shows the car glyph where the design has the picture.
            val v = vehicles.first()
            VehicleCard(v.model, v.plate, makeYear = v.year.toString(), facts = v.facts(), status = { StatusBadge(Statuses.vehicleStatus, v.status) })
            SectionCard(title = "Engine Specification") {
                KeyValueRow("Engine", "3.8L-V6 Twin Turbo Diesel")
                HorizontalDivider()
                KeyValueRow("Transmission", "5 Speed Manual")
                HorizontalDivider()
                KeyValueRow("Fuel Type", v.fuel)
            }
            SectionCard(title = "Owner Details", contentPadding = false) {
                ListItem(
                    headlineContent = { Text(v.owner) },
                    supportingContent = { Text("+91 98230 12345") },
                    leadingContent = { Avatar(v.owner, size = AvatarSize.Medium) },
                )
            }
            StatGrid(content = listOf(
                { m -> StatCard("Last Service", v.lastService, m, icon = Icons.Outlined.CalendarToday) },
                { m -> StatCard("Total Visits", "12", m, icon = Icons.Outlined.History) },
            ))
        }
    }
}

// The design's Model field names the make too ("Hyundai Creta"), so there is no separate Make field; the variants
// follow the chosen model. Sample lists until the Vehicle Master (27) API exists.
private val VARIANTS = mapOf(
    "Hyundai Creta" to listOf("E 1.5 Petrol", "SX 1.5 Diesel", "SX(O) 1.5 Turbo"),
    "Hyundai i20" to listOf("Magna 1.2", "Asta 1.2", "Asta(O) 1.0 Turbo"),
    "Maruti Suzuki Swift" to listOf("LXi", "VXi", "ZXi+"),
    "Tata Nexon" to listOf("Smart", "Creative", "Fearless+"),
    "Volkswagen Polo GT" to listOf("GT TSI 1.0", "GT TSI 1.2"),
    "Volkswagen Virtus" to listOf("Comfortline", "Topline", "GT Plus"),
)
private val MODELS = VARIANTS.keys.map { Option(it, it) }
private val MAKE_YEARS = (2026 downTo 2010).map { Option(it, it.toString()) }
private val FUELS = listOf("Petrol", "Diesel", "CNG", "Electric", "Hybrid").map { Option(it, it) }
// The design asks for a range rather than an exact odometer reading.
private val MILEAGE_RANGES = listOf("0 – 10,000", "10,000 – 30,000", "30,000 – 60,000", "60,000 – 1,00,000", "Over 1,00,000").map { Option(it, it) }
private val OWNERS = listOf("Sufiyan Jin", "Anjali Gupta", "Amit Sharma", "Rahul Verma", "Priya Nair").map { Option(it, it) }

@Composable
private fun AddVehicleScreen() {
    val nav = LocalModuleNav.current
    val vin = rememberTextFieldState()
    val registration = rememberTextFieldState()
    var owner by rememberSaveable { mutableStateOf<String?>(null) }
    var model by rememberSaveable { mutableStateOf<String?>(null) }
    var variant by rememberSaveable { mutableStateOf<String?>(null) }
    var year by rememberSaveable { mutableStateOf<Int?>(null) }
    var fuel by rememberSaveable { mutableStateOf<String?>(null) }
    var mileage by rememberSaveable { mutableStateOf<String?>(null) }
    val variants = VARIANTS[model].orEmpty().map { Option(it, it) }
    AppScreen(
        topBar = { ScreenTopBar("Add Vehicle", onBack = nav::back) },
        bottomBar = { ActionBar { Button(onClick = nav::back, modifier = Modifier.weight(1f)) { Text("Save Vehicle") } } },
    ) {
        ScreenColumn(maxWidth = Widths.form) {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.field)) {
                OutlinedTextField(
                    state = vin,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("VIN / Chassis Number") },
                    placeholder = { Text("Enter VIN or scan the QR code") },
                    // The camera flow isn't built yet, so the scan button has no destination.
                    trailingIcon = { IconButton(onClick = {}) { Icon(Icons.Outlined.QrCodeScanner, contentDescription = "Scan VIN QR code") } },
                    keyboardOptions = FieldKind.Code.keyboardOptions,
                    inputTransformation = UpperCase,
                    lineLimits = TextFieldLineLimits.SingleLine,
                )
                SelectField(OWNERS, owner, { owner = it }, label = "Owner Name", placeholder = "Select owner", required = true)
                OutlinedTextField(
                    state = registration,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Registration No *") },
                    placeholder = { Text("e.g. RJ14-UF-0666") },
                    keyboardOptions = FieldKind.Code.keyboardOptions,
                    inputTransformation = UpperCase,
                    lineLimits = TextFieldLineLimits.SingleLine,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    SelectField(MODELS, model, { if (it != model) variant = null; model = it }, label = "Model",
                        placeholder = "Select model", required = true, modifier = Modifier.weight(1f))
                    SelectField(variants, variant, { variant = it }, label = "Variant", placeholder = "Select variant",
                        enabled = model != null, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    SelectField(MAKE_YEARS, year, { year = it }, label = "Make Year", placeholder = "Select year", modifier = Modifier.weight(1f))
                    SelectField(FUELS, fuel, { fuel = it }, label = "Fuel Type", placeholder = "Select fuel type", modifier = Modifier.weight(1f))
                }
                SelectField(MILEAGE_RANGES, mileage, { mileage = it }, label = "Current Mileage (km)", placeholder = "Select kms range")
            }
        }
    }
}

/** A sticky bar of actions under the screen, above the navigation bar. */
@Composable
private fun ActionBar(content: @Composable RowScope.() -> Unit) {
    BottomAppBar {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalAlignment = Alignment.CenterVertically, content = content)
    }
}
