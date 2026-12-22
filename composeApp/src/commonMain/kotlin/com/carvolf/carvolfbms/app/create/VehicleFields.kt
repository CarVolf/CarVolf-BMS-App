package com.carvolf.carvolfbms.app.create

import androidx.compose.runtime.Composable
import com.carvolf.carvolfbms.app.ghostm.components.DigitsOnly
import com.carvolf.carvolfbms.app.ghostm.components.FieldKind
import com.carvolf.carvolfbms.app.ghostm.components.GmCheckbox
import com.carvolf.carvolfbms.app.ghostm.components.GmFieldGroup
import com.carvolf.carvolfbms.app.ghostm.components.GmOption
import com.carvolf.carvolfbms.app.ghostm.components.GmSearchSelectField
import com.carvolf.carvolfbms.app.ghostm.components.GmSelectField
import com.carvolf.carvolfbms.shared.api.MasterOption
import com.carvolf.carvolfbms.shared.api.VehicleMaster
import com.carvolf.carvolfbms.shared.create.VehicleForm

/**
 * The vehicle's own fields, for adding and editing: registration, brand, model and variant (from the Vehicle Master,
 * or typed by hand), fuel, odometer and numbers. [errors] are keyed by the server's field names ("make"). Fuel and
 * odometer are required for a new vehicle only, as on the server ([editing] false).
 */
@Composable
internal fun VehicleFields(f: VehicleForm, errors: Map<String, String>, master: VehicleMaster, editing: Boolean, edit: ((VehicleForm) -> VehicleForm) -> Unit) {
    GmFieldGroup {
        BoundTextField(
            f.registrationNo, { v -> edit { it.copy(registrationNo = v) } }, label = "Registration Number", id = "reg-no",
            kind = FieldKind.Code, placeholder = "e.g. RJ14-UF-9666", required = true, error = errors["registrationNo"],
        )
        if (!f.manual) {
            GmSearchSelectField(
                master.makes.map { GmOption(it.id, it.name) }, f.makeId, { id -> edit { it.withMake(id) } },
                label = "Brand / Make", placeholder = "Select brand", searchPlaceholder = "Search brand", required = true, error = errors["make"],
            )
            GmSearchSelectField(
                master.models.filter { it.makeId == f.makeId }.map { GmOption(it.id, it.name) }, f.modelId, { id -> edit { it.withModel(id) } },
                label = "Model", placeholder = if (f.makeId == null) "Select the brand first" else "Select model", searchPlaceholder = "Search model",
                required = true, enabled = f.makeId != null, error = errors["model"],
            )
            val variants = master.variants.filter { it.modelId == f.modelId }
            if (variants.isNotEmpty()) {
                GmSearchSelectField(
                    variants.map { GmOption(it.id, it.name) }, f.variantId, { id -> edit { it.withVariant(id, master) } },
                    label = "Variant", placeholder = "Select variant", searchPlaceholder = "Search variant",
                    helper = "Fills the fuel and transmission.", error = errors["variant"],
                )
            }
        } else {
            BoundTextField(f.make, { v -> edit { it.copy(make = v) } }, label = "Brand Name", id = "make", placeholder = "e.g. Force Motors", required = true, error = errors["make"])
            BoundTextField(f.model, { v -> edit { it.copy(model = v) } }, label = "Model Name", id = "model", placeholder = "e.g. Gurkha", required = true, error = errors["model"])
            BoundTextField(f.variant, { v -> edit { it.copy(variant = v) } }, label = "Variant", id = "variant", placeholder = "e.g. VXi AMT", optional = true, error = errors["variant"])
        }
        GmCheckbox(f.manual, { v -> edit { it.withManual(v) } }, label = "Not in the list: enter the brand and model myself")
        GmSelectField(
            master.fuels.offered(f.fuel), f.fuel.ifEmpty { null }, { v -> edit { it.copy(fuel = v) } },
            label = "Fuel Type", required = !editing, error = errors["fuel"],
        )
        GmSelectField(
            listOf(GmOption("", "Not set")) + master.transmissions.offered(f.transmission),
            f.transmission, { v -> edit { it.copy(transmission = v) } }, label = "Transmission", error = errors["transmission"],
        )
        BoundTextField(
            f.odometer, { v -> edit { it.copy(odometer = v) } }, label = "Odometer", id = "reg-odo", kind = FieldKind.Number,
            inputTransformation = DigitsOnly(7), placeholder = "e.g. 42500", suffix = "km", required = !editing, optional = editing,
            helper = "Current reading.", error = errors["odometerKm"],
        )
        BoundTextField(f.colour, { v -> edit { it.copy(colour = v) } }, label = "Colour", id = "colour", placeholder = "e.g. Silver", optional = true, error = errors["colour"])
        BoundTextField(
            f.year, { v -> edit { it.copy(year = v) } }, label = "Year", id = "year", kind = FieldKind.Number,
            inputTransformation = DigitsOnly(4), placeholder = "e.g. 2022", optional = true, error = errors["year"],
        )
        BoundTextField(f.vin, { v -> edit { it.copy(vin = v) } }, label = "VIN", id = "vin", kind = FieldKind.Code, placeholder = "17-character chassis number", optional = true, error = errors["vin"])
        BoundTextField(f.engineNo, { v -> edit { it.copy(engineNo = v) } }, label = "Engine Number", id = "engine", kind = FieldKind.Code, optional = true, error = errors["engineNo"])
    }
}

/** The active options, and the vehicle's [current] one even if it has been switched off since, as the web. */
private fun List<MasterOption>.offered(current: String) = filter { it.active || it.code == current }.map { GmOption(it.code, it.name) }
