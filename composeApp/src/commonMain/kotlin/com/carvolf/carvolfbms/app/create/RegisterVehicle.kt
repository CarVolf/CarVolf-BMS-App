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
import com.carvolf.carvolfbms.shared.api.ExistingVehicle
import com.carvolf.carvolfbms.shared.api.Locations
import com.carvolf.carvolfbms.shared.create.sharesMobile

/** The web's preferred channels, in its order. */
private val CHANNELS = listOf(GmOption("whatsapp", "WhatsApp"), GmOption("phone", "Phone"), GmOption("email", "Email"), GmOption("sms", "SMS"))
/** What the server puts before a vehicle field's name in its errors. */
private const val VEHICLE = "vehicle."
private val TYPES = listOf(GmOption("individual", "Individual"), GmOption("business", "Business"))

/**
 * Register Vehicle, as the web's form: the vehicle (brand, model and variant from the Vehicle Master, or typed by hand),
 * then its owner, an existing customer or a new one. For Add Vehicle and for New Job Card's Find Vehicle. The server
 * checks every field and the rights (vehicles/create, customers/create). [onUseExisting] takes the vehicle that already
 * has the registration.
 */
@Composable
internal fun RegisterVehicleForm(
    state: RegisterState,
    options: Remote<CustomerVehicleOptions>,
    canFindCustomer: Boolean,
    canCreateCustomer: Boolean,
    registrar: VehicleRegistrar,
    useExistingLabel: String,
    onUseExisting: (ExistingVehicle) -> Unit,
) {
    val loaded = options.data
    when {
        loaded == null && options.loading -> GmLoadingState()
        loaded == null -> GmErrorState(options.error ?: "Register Vehicle couldn't be opened.", onRetry = registrar::loadOptions)
        else -> Form(state, loaded, canFindCustomer, canCreateCustomer, registrar, useExistingLabel, onUseExisting)
    }
}

@Composable
private fun Form(
    r: RegisterState,
    options: CustomerVehicleOptions,
    canFindCustomer: Boolean,
    canCreateCustomer: Boolean,
    registrar: VehicleRegistrar,
    useExistingLabel: String,
    onUseExisting: (ExistingVehicle) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(GmSpacing.section)) {
        r.error?.let { GmAlert(it, tone = Tone.Error) }
        r.existing?.let { x ->
            GmAlert("${x.registrationNo} is already in your garage (${x.make} ${x.model}${x.ownerName.takeIf { it.isNotBlank() }?.let { ", owned by $it" }.orEmpty()}).", tone = Tone.Warning)
            GmButton(useExistingLabel, onClick = { onUseExisting(x) }, variant = ButtonVariant.Outline)
        }
        r.duplicates?.let { list ->
            GmAlert("This mobile number is already used by ${if (list.size == 1) "a customer" else "${list.size} customers"}. Use one of them, or add a new customer anyway.", tone = Tone.Warning)
            GmCard(contentPadding = false) {
                list.forEachIndexed { i, c ->
                    if (i > 0) GmDivider()
                    GmListRow(title = c.name, description = c.code, meta = "Use", onClick = { registrar.useDuplicate(c) })
                }
            }
            GmButton("Add as New Customer", onClick = { registrar.register(allowDuplicatePhone = true) }, variant = ButtonVariant.Outline)
        }

        GmSection("Vehicle Information") {
            val errors = r.fieldErrors.filterKeys { it.startsWith(VEHICLE) }.mapKeys { (key, _) -> key.removePrefix(VEHICLE) }
            VehicleFields(r.form.vehicle, errors, options.master, editing = false, edit = registrar::editVehicle)
        }

        GmSection("Owner Details", description = "Who owns the vehicle. Search an existing customer, or enter a new one.") {
            Owner(r, options.locations, canFindCustomer, canCreateCustomer, registrar)
        }
    }
}

@Composable
private fun Owner(state: RegisterState, locations: Locations, canFindCustomer: Boolean, canCreateCustomer: Boolean, registrar: VehicleRegistrar) {
    val f = state.form
    val e = state.fieldErrors
    val colors = GmTheme.colors
    val owner = f.owner
    when {
        owner != null -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(GmSpacing.xs)) {
                Text(owner.name, style = GmType.bodyLarge, color = colors.textPrimary)
                Text(listOf(owner.code, formatMobile(owner.phone)).filter { it.isNotBlank() }.joinToString(" · "), style = GmType.caption, color = colors.textMuted)
                Text("The vehicle is added to this customer.", style = GmType.caption, color = colors.textMuted)
            }
            GmButton("Change", onClick = { registrar.chooseOwner(null) }, variant = ButtonVariant.Ghost)
        }
        f.newCustomer -> Column(verticalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
            NewCustomer(f, e, locations, registrar)
            if (canFindCustomer) GmButton("Search an Existing Customer", onClick = { registrar.chooseOwner(null) }, variant = ButtonVariant.Ghost)
        }
        else -> Column(verticalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
            if (canFindCustomer) OwnerSearch(state, registrar)
            e["owner"]?.let { Text(it, style = GmType.caption, color = colors.errorText) }
            if (canCreateCustomer) GmButton("New Customer", onClick = registrar::startNewCustomer, variant = ButtonVariant.Outline)
            else Text("Adding a customer needs the Customers create right. Search for one already in the garage.", style = GmType.caption, color = colors.textMuted)
        }
    }
}

@Composable
private fun OwnerSearch(state: RegisterState, registrar: VehicleRegistrar) {
    val query = rememberTextFieldState(state.ownerQuery)
    LaunchedEffect(query) { snapshotFlow { query.text.toString() }.collect(registrar::searchOwners) }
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
                    GmListRow(title = c.name, description = listOf(c.code, formatMobile(c.phone)).filter { it.isNotBlank() }.joinToString(" · "), onClick = { registrar.chooseOwner(c) })
                }
            }
        }
    }
}

@Composable
private fun NewCustomer(f: RegisterForm, e: Map<String, String>, locations: Locations, registrar: VehicleRegistrar) {
    GmFieldGroup {
        GmRadioGroup(TYPES, f.type, { v -> registrar.edit { it.copy(type = v) } }, label = "Customer Type")
        BoundTextField(f.name, { v -> registrar.edit { it.copy(name = v) } }, label = "Customer Name", id = "c-name", kind = FieldKind.Name, placeholder = "Full name", required = true, error = e["customer.name"])
        if (f.type == "business") {
            BoundTextField(f.companyName, { v -> registrar.edit { it.copy(companyName = v) } }, label = "Company Name", id = "c-company", placeholder = "Shree Logistics Pvt Ltd", required = true, error = e["customer.companyName"])
            BoundTextField(f.gstin, { v -> registrar.edit { it.copy(gstin = v) } }, label = "GSTIN", id = "c-gstin", kind = FieldKind.Code, optional = true, helper = "Printed on their tax invoices.", error = e["customer.gstin"])
        }
        BoundTextField(
            f.phone, { v -> registrar.edit { it.copy(phone = v) } }, label = "Phone Number", id = "c-phone", kind = FieldKind.Phone,
            inputTransformation = DigitsOnly(10), prefix = "+91", placeholder = "10-digit mobile number", required = true, error = e["customer.phone"],
        )
        GmCheckbox(f.whatsappSame, { v -> registrar.edit { it.copy(whatsappSame = v) } }, label = "WhatsApp number is the same as the phone number")
        if (!f.whatsappSame) {
            BoundTextField(
                f.whatsapp, { v -> registrar.edit { it.copy(whatsapp = v) } }, label = "WhatsApp Number", id = "c-wa", kind = FieldKind.Phone,
                inputTransformation = DigitsOnly(10), prefix = "+91", placeholder = "Enter WhatsApp number", required = true, error = e["customer.whatsapp"],
            )
        }
        BoundTextField(f.email, { v -> registrar.edit { it.copy(email = v) } }, label = "Email", id = "c-email", kind = FieldKind.Email, placeholder = "name@email.com", optional = true, error = e["customer.email"])
        GmSelectField(CHANNELS, f.channel, { v -> registrar.edit { it.copy(channel = v) } }, label = "Preferred Communication", error = e["customer.preferredChannel"])
        BoundTextField(f.address, { v -> registrar.edit { it.copy(address = v) } }, label = "Address", id = "c-address", placeholder = "House no., street, area", optional = true, error = e["customer.addressLine1"])
        LocationFields(f, e, locations, registrar)
        BoundTextField(
            f.pincode, { v -> registrar.edit { it.copy(pincode = v) } }, label = "PIN Code", id = "c-pin", kind = FieldKind.Number,
            inputTransformation = DigitsOnly(6), placeholder = "Enter PIN code", required = true, error = e["customer.pincode"],
        )
    }
}

/** State, then the cities of that state. */
@Composable
private fun LocationFields(f: RegisterForm, e: Map<String, String>, locations: Locations, registrar: VehicleRegistrar) {
    GmSearchSelectField(
        locations.states.map { GmOption(it.id, it.name) }, f.stateId, { v -> registrar.edit { it.copy(stateId = v, cityId = null) } },
        label = "State", placeholder = "Select state", searchPlaceholder = "Search state", required = true, error = e["customer.stateId"],
    )
    GmSearchSelectField(
        locations.cities.filter { it.stateId == f.stateId }.map { GmOption(it.id, it.name) }, f.cityId, { v -> registrar.edit { it.copy(cityId = v) } },
        label = "City", placeholder = if (f.stateId == null) "Select the state first" else "Select city", searchPlaceholder = "Search city",
        required = true, enabled = f.stateId != null, error = e["customer.cityId"],
    )
}
