package com.carvolf.carvolfbms.app.modules.vehicles

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import com.carvolf.carvolfbms.app.ghostm.GmIcons
import com.carvolf.carvolfbms.app.ghostm.GmTheme
import com.carvolf.carvolfbms.app.ghostm.components.AvatarSize
import com.carvolf.carvolfbms.app.ghostm.components.ButtonSize
import com.carvolf.carvolfbms.app.ghostm.components.ButtonVariant
import com.carvolf.carvolfbms.app.ghostm.components.FieldKind
import com.carvolf.carvolfbms.app.ghostm.components.GmActionBar
import com.carvolf.carvolfbms.app.ghostm.components.GmAvatar
import com.carvolf.carvolfbms.app.ghostm.components.GmButton
import com.carvolf.carvolfbms.app.ghostm.components.GmCard
import com.carvolf.carvolfbms.app.ghostm.components.GmDivider
import com.carvolf.carvolfbms.app.ghostm.components.GmEmptyState
import com.carvolf.carvolfbms.app.ghostm.components.GmFab
import com.carvolf.carvolfbms.app.ghostm.components.GmFormSheet
import com.carvolf.carvolfbms.app.ghostm.components.GmFieldGroup
import com.carvolf.carvolfbms.app.ghostm.components.GmFilterChip
import com.carvolf.carvolfbms.app.ghostm.components.GmIconButton
import com.carvolf.carvolfbms.app.ghostm.components.GmKeyValue
import com.carvolf.carvolfbms.app.ghostm.components.GmListRow
import com.carvolf.carvolfbms.app.ghostm.components.GmOption
import com.carvolf.carvolfbms.app.ghostm.components.GmPage
import com.carvolf.carvolfbms.app.ghostm.components.GmPageColumn
import com.carvolf.carvolfbms.app.ghostm.components.GmSearchField
import com.carvolf.carvolfbms.app.ghostm.components.GmSelectField
import com.carvolf.carvolfbms.app.ghostm.components.GmStatCard
import com.carvolf.carvolfbms.app.ghostm.components.GmStatGrid
import com.carvolf.carvolfbms.app.ghostm.components.GmTextField
import com.carvolf.carvolfbms.app.ghostm.components.GmTopBar
import com.carvolf.carvolfbms.app.ghostm.components.GmVehicleCard
import com.carvolf.carvolfbms.app.ghostm.components.GmVehicleRowCard
import com.carvolf.carvolfbms.app.ghostm.components.UpperCase
import com.carvolf.carvolfbms.app.ghostm.tokens.GmLayout
import com.carvolf.carvolfbms.app.ghostm.tokens.GmSpacing
import com.carvolf.carvolfbms.app.modules.LocalModuleNav
import com.carvolf.carvolfbms.app.modules.Module
import com.carvolf.carvolfbms.app.modules.ScreenDef
import com.carvolf.carvolfbms.app.modules.backAction
import com.carvolf.carvolfbms.app.resources.Res
import com.carvolf.carvolfbms.app.resources.sample_vehicle
import com.carvolf.carvolfbms.app.ui.StatusBadge
import com.carvolf.carvolfbms.app.ui.Statuses
import com.carvolf.carvolfbms.app.ui.formatNumber
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

// Design: CRM Reference / "05 — Vehicle Management (Mobile)". Sample data for the demo; signed in, the Vehicles tab
// shows app/vehicles (VehiclesScreen, VehicleScreen) from /api/v1/vehicles.
val VehiclesModule = Module(
    "05", "Vehicle Management", GmIcons.Car,
    listOf(
        ScreenDef("05.1", "Vehicle List") { VehicleListScreen() },
        ScreenDef("05.2", "Vehicle Details") { VehicleDetailsScreen() },
        ScreenDef("05.3", "Add Vehicle") { VehicleListScreen(startAdding = true) },
    ),
)

/** [status] is a key of Statuses.vehicleStatus; [photo] is null where the sample has no picture of that car. */
private data class Vehicle(
    val model: String, val plate: String, val owner: String, val status: String,
    val year: Int, val fuel: String, val mileageKm: Int, val lastService: String,
    val photo: DrawableResource? = null,
)

private val vehicles = listOf(
    Vehicle("Volkswagen Polo GT", "RJ14-UF-0666", "Sufiyan Saifi", "active", 2020, "Diesel", 67897, "16 Jul 2025", Res.drawable.sample_vehicle),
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
private fun VehicleListScreen(startAdding: Boolean = false) {
    val nav = LocalModuleNav.current
    val search = rememberTextFieldState()
    var filter by rememberSaveable { mutableStateOf<String?>(null) }
    var adding by rememberSaveable { mutableStateOf(startAdding) }
    if (adding) AddVehicleSheet(onDismiss = { adding = false })
    GmPage(floatingActionButton = { GmFab("Add vehicle", onClick = { adding = true }) }, topBar = {
        GmTopBar("Vehicles", onBack = nav.backAction, actions = {
            GmIconButton(GmIcons.SlidersHorizontal, "Filters", onClick = {})
        })
    }) {
        // Search and filters stay put; below them either the scrolling list or, full height, the empty state.
        // (GmEmptyState is a full-size LazyColumn: never put it inside GmPageColumn's scroll.)
        Column(Modifier.fillMaxSize()) {
            Column(Modifier.padding(start = GmSpacing.page, end = GmSpacing.page, top = GmSpacing.page), verticalArrangement = Arrangement.spacedBy(GmSpacing.md)) {
                GmSearchField(search, "Search vehicles")
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                    GmFilterChip("All", selected = filter == null, onClick = { filter = null }, count = vehicles.size)
                    VEHICLE_FILTERS.forEach { key ->
                        GmFilterChip(Statuses.vehicleStatus.label(key), selected = filter == key, onClick = { filter = key }, count = vehicles.count { it.status == key })
                    }
                }
            }
            val query = search.text.toString().trim()
            val shown = vehicles.filter {
                (filter == null || it.status == filter) &&
                    (query.isEmpty() || it.model.contains(query, ignoreCase = true) || it.plate.contains(query, ignoreCase = true))
            }
            if (shown.isEmpty()) {
                GmEmptyState("No vehicles match this search or filter.", title = "No Vehicles", icon = GmIcons.Car)
            } else GmPageColumn(fabClearance = true) {
                shown.forEach { v ->
                    GmVehicleRowCard(
                        v.model, v.plate,
                        owner = v.owner,
                        makeYear = v.year.toString(),
                        fuel = v.fuel,
                        image = v.photo?.let { painterResource(it) },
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
    val colors = GmTheme.colors
    GmPage(
        topBar = { GmTopBar("Vehicle Details", onBack = nav::back) },
        bottomBar = {
            GmActionBar {
                GmButton("Edit Vehicle", onClick = {}, variant = ButtonVariant.Outline, size = ButtonSize.Large, modifier = Modifier.weight(1f))
                GmButton("Book Service", onClick = { nav.open("06.1") }, size = ButtonSize.Large, modifier = Modifier.weight(1f))
            }
        },
    ) {
        GmPageColumn {
            val v = vehicles.first()
            GmVehicleCard(
                v.model, v.plate,
                makeYear = v.year.toString(),
                facts = v.facts(),
                status = { StatusBadge(Statuses.vehicleStatus, v.status) },
                image = v.photo?.let { painterResource(it) },
            )
            GmCard(title = "Engine Specification") {
                GmKeyValue("Engine", "3.8L-V6 Twin Turbo Diesel")
                GmDivider()
                GmKeyValue("Transmission", "5 Speed Manual")
                GmDivider()
                GmKeyValue("Fuel Type", v.fuel)
            }
            GmCard(title = "Owner Details", contentPadding = false) {
                GmListRow(
                    v.owner,
                    description = "+91 98230 12345",
                    leading = { GmAvatar(v.owner, size = AvatarSize.Medium) },
                )
            }
            GmStatGrid(content = listOf(
                { m -> GmStatCard("Last Service", v.lastService, m, icon = GmIcons.Calendar) },
                { m -> GmStatCard("Total Visits", "12", m, icon = GmIcons.History) },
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
private val MODELS = VARIANTS.keys.map { GmOption(it, it) }
private val MAKE_YEARS = (2026 downTo 2010).map { GmOption(it, it.toString()) }
private val FUELS = listOf("Petrol", "Diesel", "CNG", "Electric", "Hybrid").map { GmOption(it, it) }
// The design asks for a range rather than an exact odometer reading.
private val MILEAGE_RANGES = listOf("0 – 10,000", "10,000 – 30,000", "30,000 – 60,000", "60,000 – 1,00,000", "Over 1,00,000").map { GmOption(it, it) }
private val OWNERS = listOf("Sufiyan Jin", "Anjali Gupta", "Amit Sharma", "Rahul Verma", "Priya Nair").map { GmOption(it, it) }

@Composable
private fun AddVehicleSheet(onDismiss: () -> Unit) {
    val vin = rememberTextFieldState()
    val registration = rememberTextFieldState()
    var owner by rememberSaveable { mutableStateOf<String?>(null) }
    var model by rememberSaveable { mutableStateOf<String?>(null) }
    var variant by rememberSaveable { mutableStateOf<String?>(null) }
    var year by rememberSaveable { mutableStateOf<Int?>(null) }
    var fuel by rememberSaveable { mutableStateOf<String?>(null) }
    var mileage by rememberSaveable { mutableStateOf<String?>(null) }
    val variants = VARIANTS[model].orEmpty().map { GmOption(it, it) }
    val entered = vin.text.isNotBlank() || registration.text.isNotBlank() || owner != null || model != null
    GmFormSheet(
        "Add Vehicle",
        onDismiss = onDismiss,
        unsaved = if (entered) "vehicle" else null,
        actions = { GmButton("Save Vehicle", onClick = onDismiss, size = ButtonSize.Large, modifier = Modifier.weight(1f)) },
    ) {
        GmPageColumn(maxWidth = GmLayout.formMaxWidth) {
            GmFieldGroup {
                GmTextField(vin, "VIN / Chassis Number", placeholder = "Enter VIN or scan the QR code", kind = FieldKind.Code,
                    inputTransformation = UpperCase,
                    // The camera flow isn't built yet, so the scan button has no destination.
                    trailing = { GmIconButton(GmIcons.ScanLine, "Scan VIN QR code", onClick = {}, variant = ButtonVariant.Ghost) })
                GmSelectField(OWNERS, owner, { owner = it }, label = "Owner Name", placeholder = "Select owner", required = true)
                GmTextField(registration, "Registration No", placeholder = "e.g. RJ14-UF-0666", kind = FieldKind.Code,
                    inputTransformation = UpperCase, required = true)
                Row(horizontalArrangement = Arrangement.spacedBy(GmSpacing.md)) {
                    GmSelectField(MODELS, model, { if (it != model) variant = null; model = it }, label = "Model",
                        placeholder = "Select model", required = true, modifier = Modifier.weight(1f))
                    GmSelectField(variants, variant, { variant = it }, label = "Variant", placeholder = "Select variant",
                        enabled = model != null, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(GmSpacing.md)) {
                    GmSelectField(MAKE_YEARS, year, { year = it }, label = "Make Year", placeholder = "Select year", modifier = Modifier.weight(1f))
                    GmSelectField(FUELS, fuel, { fuel = it }, label = "Fuel Type", placeholder = "Select fuel type", modifier = Modifier.weight(1f))
                }
                GmSelectField(MILEAGE_RANGES, mileage, { mileage = it }, label = "Current Mileage (km)", placeholder = "Select kms range")
            }
        }
    }
}
