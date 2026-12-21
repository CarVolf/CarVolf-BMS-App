package com.carvolf.carvolfbms.app.create

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.carvolf.carvolfbms.app.gatepass.formatMobile
import com.carvolf.carvolfbms.app.ghostm.GmTheme
import com.carvolf.carvolfbms.app.ghostm.components.ButtonVariant
import com.carvolf.carvolfbms.app.ghostm.components.DigitsOnly
import com.carvolf.carvolfbms.app.ghostm.components.FieldKind
import com.carvolf.carvolfbms.app.ghostm.components.GmAlert
import com.carvolf.carvolfbms.app.ghostm.components.GmButton
import com.carvolf.carvolfbms.app.ghostm.components.GmCard
import com.carvolf.carvolfbms.app.ghostm.components.GmCheckbox
import com.carvolf.carvolfbms.app.ghostm.components.GmDivider
import com.carvolf.carvolfbms.app.ghostm.components.GmErrorState
import com.carvolf.carvolfbms.app.ghostm.components.GmFieldGroup
import com.carvolf.carvolfbms.app.ghostm.components.GmListRow
import com.carvolf.carvolfbms.app.ghostm.components.GmLoadingState
import com.carvolf.carvolfbms.app.ghostm.components.GmOption
import com.carvolf.carvolfbms.app.ghostm.components.GmRadioGroup
import com.carvolf.carvolfbms.app.ghostm.components.GmSearchField
import com.carvolf.carvolfbms.app.ghostm.components.GmSearchSelectField
import com.carvolf.carvolfbms.app.ghostm.components.GmSection
import com.carvolf.carvolfbms.app.ghostm.components.GmSelectField
import com.carvolf.carvolfbms.app.ghostm.components.GmSpinner
import com.carvolf.carvolfbms.app.ghostm.tokens.GmSpacing
import com.carvolf.carvolfbms.app.ghostm.tokens.GmType
import com.carvolf.carvolfbms.app.ghostm.tokens.Tone
import com.carvolf.carvolfbms.app.ui.Remote
import com.carvolf.carvolfbms.shared.api.CustomerVehicleOptions
import com.carvolf.carvolfbms.shared.api.Locations
import com.carvolf.carvolfbms.shared.create.sharesMobile

/** The web's preferred channels, in its order. */
private val CHANNELS = listOf(GmOption("whatsapp", "WhatsApp"), GmOption("phone", "Phone"), GmOption("email", "Email"), GmOption("sms", "SMS"))
private val TYPES = listOf(GmOption("individual", "Individual"), GmOption("business", "Business"))

/**
 * Register Vehicle inside New Job Card, as the web's form under Find Vehicle: the vehicle (brand, model and variant
 * from the Vehicle Master, or typed by hand), then its owner, an existing customer or a new one. Saving picks the
 * new vehicle for the job card. The server checks every field and the rights (vehicles/create, customers/create).
 */
@Composable
internal fun RegisterVehicleForm(
    state: JobCardCreateState,
    options: Remote<CustomerVehicleOptions>,
    canFindCustomer: Boolean,
    canCreateCustomer: Boolean,
    viewModel: CreateJobCardViewModel,
) {
    val loaded = options.data
    when {
        loaded == null && options.loading -> GmLoadingState()
        loaded == null -> GmErrorState(options.error ?: "Register Vehicle couldn't be opened.", onRetry = viewModel::loadRegisterOptions)
        else -> Form(state, loaded, canFindCustomer, canCreateCustomer, viewModel)
    }
}

@Composable
private fun Form(state: JobCardCreateState, options: CustomerVehicleOptions, canFindCustomer: Boolean, canCreateCustomer: Boolean, viewModel: CreateJobCardViewModel) {
    val r = state.register
    val f = r.form
    val e = r.fieldErrors
    val master = options.master
    Column(verticalArrangement = Arrangement.spacedBy(GmSpacing.section)) {
        r.error?.let { GmAlert(it, tone = Tone.Error) }
        r.existing?.let { x ->
            GmAlert("${x.registrationNo} is already in your garage (${x.make} ${x.model}${x.ownerName.takeIf { it.isNotBlank() }?.let { ", owned by $it" }.orEmpty()}).", tone = Tone.Warning)
            GmButton("Use This Vehicle", onClick = viewModel::useExisting, variant = ButtonVariant.Outline)
        }
        r.duplicates?.let { list ->
            GmAlert("This mobile number is already used by ${if (list.size == 1) "a customer" else "${list.size} customers"}. Use one of them, or add a new customer anyway.", tone = Tone.Warning)
            GmCard(contentPadding = false) {
                list.forEachIndexed { i, c ->
                    if (i > 0) GmDivider()
                    GmListRow(title = c.name, description = c.code, meta = "Use", onClick = { viewModel.useDuplicate(c) })
                }
            }
            GmButton("Add as New Customer", onClick = { viewModel.register(allowDuplicatePhone = true) }, variant = ButtonVariant.Outline)
        }

        GmSection("Vehicle Information") {
            GmFieldGroup {
                BoundTextField(
                    f.registrationNo, { v -> viewModel.editRegister { it.copy(registrationNo = v) } }, label = "Registration Number", id = "reg-no",
                    kind = FieldKind.Code, placeholder = "e.g. RJ14-UF-9666", required = true, error = e["vehicle.registrationNo"],
                )
                if (!f.manual) {
                    GmSearchSelectField(
                        master.makes.map { GmOption(it.id, it.name) }, f.makeId, viewModel::pickMake,
                        label = "Brand / Make", placeholder = "Select brand", searchPlaceholder = "Search brand", required = true, error = e["vehicle.make"],
                    )
                    GmSearchSelectField(
                        master.models.filter { it.makeId == f.makeId }.map { GmOption(it.id, it.name) }, f.modelId, viewModel::pickModel,
                        label = "Model", placeholder = if (f.makeId == null) "Select the brand first" else "Select model", searchPlaceholder = "Search model",
                        required = true, enabled = f.makeId != null, error = e["vehicle.model"],
                    )
                    val variants = master.variants.filter { it.modelId == f.modelId }
                    if (variants.isNotEmpty()) {
                        GmSearchSelectField(
                            variants.map { GmOption(it.id, it.name) }, f.variantId, viewModel::pickVariant,
                            label = "Variant", placeholder = "Select variant", searchPlaceholder = "Search variant",
                            helper = "Fills the fuel and transmission.", error = e["vehicle.variant"],
                        )
                    }
                } else {
                    BoundTextField(f.make, { v -> viewModel.editRegister { it.copy(make = v) } }, label = "Brand Name", id = "make", placeholder = "e.g. Force Motors", required = true, error = e["vehicle.make"])
                    BoundTextField(f.model, { v -> viewModel.editRegister { it.copy(model = v) } }, label = "Model Name", id = "model", placeholder = "e.g. Gurkha", required = true, error = e["vehicle.model"])
                    BoundTextField(f.variant, { v -> viewModel.editRegister { it.copy(variant = v) } }, label = "Variant", id = "variant", placeholder = "e.g. VXi AMT", optional = true, error = e["vehicle.variant"])
                }
                GmCheckbox(
                    f.manual, { v -> viewModel.editRegister { it.copy(manual = v, makeId = null, modelId = null, variantId = null, make = "", model = "", variant = "") } },
                    label = "Not in the list: enter the brand and model myself",
                )
                GmSelectField(
                    master.fuels.filter { it.active }.map { GmOption(it.code, it.name) }, f.fuel.ifEmpty { null }, { v -> viewModel.editRegister { it.copy(fuel = v) } },
                    label = "Fuel Type", required = true, error = e["vehicle.fuel"],
                )
                GmSelectField(
                    listOf(GmOption("", "Not set")) + master.transmissions.filter { it.active }.map { GmOption(it.code, it.name) },
                    f.transmission, { v -> viewModel.editRegister { it.copy(transmission = v) } }, label = "Transmission", error = e["vehicle.transmission"],
                )
                BoundTextField(
                    f.odometer, { v -> viewModel.editRegister { it.copy(odometer = v) } }, label = "Odometer", id = "reg-odo", kind = FieldKind.Number,
                    inputTransformation = DigitsOnly(7), placeholder = "e.g. 42500", suffix = "km", required = true, helper = "Current reading.", error = e["vehicle.odometerKm"],
                )
                BoundTextField(f.colour, { v -> viewModel.editRegister { it.copy(colour = v) } }, label = "Colour", id = "colour", placeholder = "e.g. Silver", optional = true, error = e["vehicle.colour"])
                BoundTextField(
                    f.year, { v -> viewModel.editRegister { it.copy(year = v) } }, label = "Year", id = "year", kind = FieldKind.Number,
                    inputTransformation = DigitsOnly(4), placeholder = "e.g. 2022", optional = true, error = e["vehicle.year"],
                )
                BoundTextField(f.vin, { v -> viewModel.editRegister { it.copy(vin = v) } }, label = "VIN", id = "vin", kind = FieldKind.Code, placeholder = "17-character chassis number", optional = true, error = e["vehicle.vin"])
                BoundTextField(f.engineNo, { v -> viewModel.editRegister { it.copy(engineNo = v) } }, label = "Engine Number", id = "engine", kind = FieldKind.Code, optional = true, error = e["vehicle.engineNo"])
            }
        }

        GmSection("Owner Details", description = "Who owns the vehicle. Search an existing customer, or enter a new one.") {
            Owner(state, options.locations, canFindCustomer, canCreateCustomer, viewModel)
        }
    }
}

@Composable
private fun Owner(state: JobCardCreateState, locations: Locations, canFindCustomer: Boolean, canCreateCustomer: Boolean, viewModel: CreateJobCardViewModel) {
    val f = state.register.form
    val e = state.register.fieldErrors
    val colors = GmTheme.colors
    val owner = f.owner
    when {
        owner != null -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(GmSpacing.xs)) {
                Text(owner.name, style = GmType.bodyLarge, color = colors.textPrimary)
                Text(listOf(owner.code, formatMobile(owner.phone)).filter { it.isNotBlank() }.joinToString(" · "), style = GmType.caption, color = colors.textMuted)
                Text("The vehicle is added to this customer.", style = GmType.caption, color = colors.textMuted)
            }
            GmButton("Change", onClick = { viewModel.chooseOwner(null) }, variant = ButtonVariant.Ghost)
        }
        f.newCustomer -> Column(verticalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
            NewCustomer(f, e, locations, viewModel)
            if (canFindCustomer) GmButton("Search an Existing Customer", onClick = { viewModel.chooseOwner(null) }, variant = ButtonVariant.Ghost)
        }
        else -> Column(verticalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
            if (canFindCustomer) OwnerSearch(state, viewModel)
            e["owner"]?.let { Text(it, style = GmType.caption, color = colors.errorText) }
            if (canCreateCustomer) GmButton("New Customer", onClick = viewModel::startNewCustomer, variant = ButtonVariant.Outline)
            else Text("Adding a customer needs the Customers create right. Search for one already in the garage.", style = GmType.caption, color = colors.textMuted)
        }
    }
}

@Composable
private fun OwnerSearch(state: JobCardCreateState, viewModel: CreateJobCardViewModel) {
    val query = rememberTextFieldState(state.ownerQuery)
    LaunchedEffect(query) { snapshotFlow { query.text.toString() }.collect(viewModel::searchOwners) }
    val colors = GmTheme.colors
    Text("Find Customer", style = GmType.label, color = colors.textPrimary)
    GmSearchField(query, placeholder = "98290 12345 or Ravi Sharma")
    Text("Mobile number or name. Customers sharing a number are all listed: check the name before choosing.", style = GmType.caption, color = colors.textMuted)
    val results = state.ownerResults
    when {
        state.ownerSearching -> GmSpinner()
        state.ownerSearchError != null -> GmAlert(state.ownerSearchError, tone = Tone.Error)
        results == null -> Unit
        results.isEmpty() -> Text("No customer matches. Use New Customer.", style = GmType.body, color = colors.textMuted)
        else -> {
            if (sharesMobile(results)) GmAlert("Several customers share this mobile number. Choose the right person by name and customer ID.", tone = Tone.Warning)
            GmCard(contentPadding = false) {
                results.forEachIndexed { i, c ->
                    if (i > 0) GmDivider()
                    GmListRow(title = c.name, description = listOf(c.code, formatMobile(c.phone)).filter { it.isNotBlank() }.joinToString(" · "), onClick = { viewModel.chooseOwner(c) })
                }
            }
        }
    }
}

@Composable
private fun NewCustomer(f: RegisterForm, e: Map<String, String>, locations: Locations, viewModel: CreateJobCardViewModel) {
    GmFieldGroup {
        GmRadioGroup(TYPES, f.type, { v -> viewModel.editRegister { it.copy(type = v) } }, label = "Customer Type")
        BoundTextField(f.name, { v -> viewModel.editRegister { it.copy(name = v) } }, label = "Customer Name", id = "c-name", kind = FieldKind.Name, placeholder = "Full name", required = true, error = e["customer.name"])
        if (f.type == "business") {
            BoundTextField(f.companyName, { v -> viewModel.editRegister { it.copy(companyName = v) } }, label = "Company Name", id = "c-company", placeholder = "Shree Logistics Pvt Ltd", required = true, error = e["customer.companyName"])
            BoundTextField(f.gstin, { v -> viewModel.editRegister { it.copy(gstin = v) } }, label = "GSTIN", id = "c-gstin", kind = FieldKind.Code, optional = true, helper = "Printed on their tax invoices.", error = e["customer.gstin"])
        }
        BoundTextField(
            f.phone, { v -> viewModel.editRegister { it.copy(phone = v) } }, label = "Phone Number", id = "c-phone", kind = FieldKind.Phone,
            inputTransformation = DigitsOnly(10), prefix = "+91", placeholder = "10-digit mobile number", required = true, error = e["customer.phone"],
        )
        GmCheckbox(f.whatsappSame, { v -> viewModel.editRegister { it.copy(whatsappSame = v) } }, label = "WhatsApp number is the same as the phone number")
        if (!f.whatsappSame) {
            BoundTextField(
                f.whatsapp, { v -> viewModel.editRegister { it.copy(whatsapp = v) } }, label = "WhatsApp Number", id = "c-wa", kind = FieldKind.Phone,
                inputTransformation = DigitsOnly(10), prefix = "+91", placeholder = "Enter WhatsApp number", required = true, error = e["customer.whatsapp"],
            )
        }
        BoundTextField(f.email, { v -> viewModel.editRegister { it.copy(email = v) } }, label = "Email", id = "c-email", kind = FieldKind.Email, placeholder = "name@email.com", optional = true, error = e["customer.email"])
        GmSelectField(CHANNELS, f.channel, { v -> viewModel.editRegister { it.copy(channel = v) } }, label = "Preferred Communication", error = e["customer.preferredChannel"])
        BoundTextField(f.address, { v -> viewModel.editRegister { it.copy(address = v) } }, label = "Address", id = "c-address", placeholder = "House no., street, area", optional = true, error = e["customer.addressLine1"])
        LocationFields(f, e, locations, viewModel)
        BoundTextField(
            f.pincode, { v -> viewModel.editRegister { it.copy(pincode = v) } }, label = "PIN Code", id = "c-pin", kind = FieldKind.Number,
            inputTransformation = DigitsOnly(6), placeholder = "Enter PIN code", required = true, error = e["customer.pincode"],
        )
    }
}

/** State, then the cities of that state. */
@Composable
private fun LocationFields(f: RegisterForm, e: Map<String, String>, locations: Locations, viewModel: CreateJobCardViewModel) {
    GmSearchSelectField(
        locations.states.map { GmOption(it.id, it.name) }, f.stateId, { v -> viewModel.editRegister { it.copy(stateId = v, cityId = null) } },
        label = "State", placeholder = "Select state", searchPlaceholder = "Search state", required = true, error = e["customer.stateId"],
    )
    GmSearchSelectField(
        locations.cities.filter { it.stateId == f.stateId }.map { GmOption(it.id, it.name) }, f.cityId, { v -> viewModel.editRegister { it.copy(cityId = v) } },
        label = "City", placeholder = if (f.stateId == null) "Select the state first" else "Select city", searchPlaceholder = "Search city",
        required = true, enabled = f.stateId != null, error = e["customer.cityId"],
    )
}
