package com.carvolf.carvolfbms.app.jobs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.carvolf.carvolfbms.app.create.AllParts
import com.carvolf.carvolfbms.app.create.BoundTextField
import com.carvolf.carvolfbms.app.create.DecimalOnly
import com.carvolf.carvolfbms.app.create.GST_OPTIONS
import com.carvolf.carvolfbms.app.create.PartSearch
import com.carvolf.carvolfbms.app.create.partDetail
import com.carvolf.carvolfbms.app.create.stockLabel
import com.carvolf.carvolfbms.app.ghostm.GmIcons
import com.carvolf.carvolfbms.app.ghostm.GmTheme
import com.carvolf.carvolfbms.app.ghostm.components.ButtonSize
import com.carvolf.carvolfbms.app.ghostm.components.ButtonVariant
import com.carvolf.carvolfbms.app.ghostm.components.FieldKind
import com.carvolf.carvolfbms.app.ghostm.components.GmAlert
import com.carvolf.carvolfbms.app.ghostm.components.GmBottomSheet
import com.carvolf.carvolfbms.app.ghostm.components.GmButton
import com.carvolf.carvolfbms.app.ghostm.components.GmCheckbox
import com.carvolf.carvolfbms.app.ghostm.components.GmDivider
import com.carvolf.carvolfbms.app.ghostm.components.GmErrorState
import com.carvolf.carvolfbms.app.ghostm.components.GmIconText
import com.carvolf.carvolfbms.app.ghostm.components.GmListRow
import com.carvolf.carvolfbms.app.ghostm.components.GmOption
import com.carvolf.carvolfbms.app.ghostm.components.GmRadioGroup
import com.carvolf.carvolfbms.app.ghostm.components.GmSearchField
import com.carvolf.carvolfbms.app.ghostm.components.GmSelectField
import com.carvolf.carvolfbms.app.ghostm.components.GmSpinner
import com.carvolf.carvolfbms.app.ghostm.tokens.GmSpacing
import com.carvolf.carvolfbms.app.ghostm.tokens.GmType
import com.carvolf.carvolfbms.app.ghostm.tokens.Tone
import com.carvolf.carvolfbms.app.ui.Remote
import com.carvolf.carvolfbms.app.ui.Statuses
import com.carvolf.carvolfbms.app.ui.formatQuantity
import com.carvolf.carvolfbms.shared.api.AddLineBody
import com.carvolf.carvolfbms.shared.api.CataloguePart
import com.carvolf.carvolfbms.shared.api.CatalogueService
import com.carvolf.carvolfbms.shared.api.EngineerOptions
import com.carvolf.carvolfbms.shared.api.INSPECTION_RESULTS
import com.carvolf.carvolfbms.shared.api.JobCardDetail
import com.carvolf.carvolfbms.shared.api.JobCardLineOptions
import com.carvolf.carvolfbms.shared.api.ServicePartBody
import com.carvolf.carvolfbms.shared.api.rupeeText
import com.carvolf.carvolfbms.shared.format.formatRupees

/*
 * The job card's add forms, as the web's Add Request, Add Service, Add Part, Add Labour and Inspection Point. Each is
 * a bottom sheet over the job card; the server checks every field again and its field errors show under the field.
 */

@Composable
internal fun RequestSheet(sheet: SheetState, onAdd: (String) -> Unit, onTyped: (String) -> Unit, onDismiss: () -> Unit) {
    var text by rememberSaveable { mutableStateOf("") }
    GmBottomSheet("Add Requested Service", onDismiss = onDismiss) {
        sheet.error?.let { GmAlert(it, tone = Tone.Error) }
        BoundTextField(
            text, { text = it; onTyped("text") }, label = "Requested service", required = true, placeholder = "e.g. AC not cooling",
            helper = "Becomes a task to tick off and is added to Work Requested.", error = sheet.fieldErrors["text"],
        )
        GmButton("Add Request", onClick = { onAdd(text) }, size = ButtonSize.Large, loading = sheet.saving, enabled = text.trim().length >= 2, fullWidth = true)
    }
}

/** Assign Engineer: one of the garage's active staff, or nobody. The bay and expected delivery are set on the web. */
@Composable
internal fun EngineerSheet(sheet: SheetState, card: JobCardDetail, options: Remote<EngineerOptions>, onRetry: () -> Unit, onAssign: (String) -> Unit, onTyped: (String) -> Unit, onDismiss: () -> Unit) {
    val current = card.engineerStaffId.orEmpty()
    var staffId by rememberSaveable { mutableStateOf(current) }
    GmBottomSheet("Assign Engineer", onDismiss = onDismiss) {
        val loaded = options.data
        when {
            loaded == null && options.loading -> GmSpinner()
            loaded == null -> GmErrorState(options.error ?: "The staff list couldn't be loaded.", onRetry = onRetry)
            else -> {
                sheet.error?.let { GmAlert(it, tone = Tone.Error) }
                // An engineer who has left isn't in the list any more: still show who has the job.
                val gone = if (current.isNotEmpty() && loaded.staff.none { it.id == current }) listOf(GmOption(current, card.engineer.orEmpty(), enabled = false)) else emptyList()
                GmSelectField(
                    listOf(GmOption("", "Not assigned")) + gone + loaded.staff.map { GmOption(it.id, it.name) },
                    staffId, { staffId = it; onTyped("engineerStaffId") }, label = "Engineer", error = sheet.fieldErrors["engineerStaffId"],
                )
                GmButton("Save Engineer", onClick = { onAssign(staffId) }, size = ButtonSize.Large, loading = sheet.saving, enabled = staffId != current, fullWidth = true)
            }
        }
    }
}

/** Add Service: a catalogue service (typed services aren't allowed on a job card) and the parts it brings, ticked. */
@Composable
internal fun ServiceSheet(sheet: SheetState, options: Remote<JobCardLineOptions>, onRetry: () -> Unit, onAdd: (AddLineBody) -> Unit, onTyped: (String) -> Unit, onDismiss: () -> Unit) {
    var serviceId by rememberSaveable { mutableStateOf<String?>(null) }
    GmBottomSheet("Add Service", onDismiss = onDismiss) {
        val loaded = options.data
        when {
            loaded == null && options.loading -> GmSpinner()
            loaded == null -> GmErrorState(options.error ?: "The service catalogue couldn't be loaded.", onRetry = onRetry)
            !loaded.servicesEnabled -> Text("Services aren't turned on for job cards in this garage. Add the work as labour instead.", style = GmType.body, color = GmTheme.colors.textMuted)
            serviceId == null -> CatalogueList(
                items = loaded.services.map { PickItem(it.id, it.name, listOfNotNull(it.category, formatRupees(it.unitPrice), it.minutes?.let { m -> "$m min" }).joinToString(" · ")) },
                empty = "No active services in the catalogue. Add the work as labour instead.",
                onPick = { serviceId = it },
            )
            else -> loaded.services.firstOrNull { it.id == serviceId }?.let { service ->
                ServiceForm(service, loaded.trackQuantity, sheet, onAdd, onTyped, onChange = { serviceId = null })
            }
        }
    }
}

@Composable
private fun ColumnScope.ServiceForm(service: CatalogueService, trackQuantity: Boolean, sheet: SheetState, onAdd: (AddLineBody) -> Unit, onTyped: (String) -> Unit, onChange: () -> Unit) {
    var price by rememberSaveable(service.id) { mutableStateOf(rupeeText(service.unitPrice)) }
    var discount by rememberSaveable(service.id) { mutableStateOf("") }
    // As on the web: every part the service uses starts ticked.
    val ticked = remember(service.id) { mutableStateListOf(*service.parts.map { it.partId }.toTypedArray()) }
    val errors = sheet.fieldErrors
    Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(GmSpacing.md)) {
        sheet.error?.let { GmAlert(it, tone = Tone.Error) }
        Picked(service.name, service.category, onChange)
        Row(horizontalArrangement = Arrangement.spacedBy(GmSpacing.control), verticalAlignment = Alignment.Top) {
            BoundTextField(price, { price = it; onTyped("unitPrice") }, label = "Price", id = "${service.id}-p", kind = FieldKind.Decimal, inputTransformation = DecimalOnly, prefix = "₹", required = true, helper = "Before GST", error = errors["unitPrice"], modifier = Modifier.weight(1f))
            BoundTextField(discount, { discount = it; onTyped("discount") }, label = "Discount", id = "${service.id}-d", kind = FieldKind.Decimal, inputTransformation = DecimalOnly, prefix = "₹", optional = true, error = errors["discount"], modifier = Modifier.weight(1f))
        }
        if (service.parts.isNotEmpty()) {
            Text("Parts this service uses", style = GmType.label, color = GmTheme.colors.textPrimary)
            service.parts.forEach { p ->
                GmCheckbox(
                    checked = p.partId in ticked,
                    onCheckedChange = { if (it) ticked.add(p.partId) else ticked.remove(p.partId) },
                    label = p.name,
                    description = listOfNotNull(p.partNumber, "${formatQuantity(p.quantity)} ${p.unit}", stockLabel(p.available, p.unit, p.isInStock, trackQuantity)).joinToString(" · "),
                )
            }
            Text("Ticked parts are reserved from stock now and issued at Work Complete.", style = GmType.caption, color = GmTheme.colors.textMuted)
        }
    }
    GmButton(
        "Add Service",
        onClick = {
            val parts = service.parts.filter { it.partId in ticked }.map { ServicePartBody(it.partId, it.quantity) }
            onAdd(AddLineBody.service(service.id, "1", price, discount, parts))
        },
        size = ButtonSize.Large, loading = sheet.saving, fullWidth = true,
    )
}

/** Add Part: an inventory part, which reserves stock, or an outside part typed by name, which doesn't. */
@Composable
internal fun PartSheet(
    sheet: SheetState,
    options: Remote<JobCardLineOptions>,
    onRetry: () -> Unit,
    /** Every part, read with [onLoadAll] once Show All Parts is on. */
    all: Remote<JobCardLineOptions>,
    onLoadAll: () -> Unit,
    onAdd: (AddLineBody) -> Unit,
    onTyped: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    // "" = outside part, typed by name; null = still choosing.
    var partId by rememberSaveable { mutableStateOf<String?>(null) }
    // Kept here, not in the search, so Change on a picked part comes back to the same list.
    var showAll by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(showAll) { if (showAll && all.data == null) onLoadAll() }
    GmBottomSheet("Add Part", onDismiss = onDismiss) {
        val loaded = options.data
        when {
            loaded == null && options.loading -> GmSpinner()
            loaded == null -> GmErrorState(options.error ?: "The parts catalogue couldn't be loaded.", onRetry = onRetry)
            partId == null -> {
                PartSearch(
                    if (showAll) all.data?.parts.orEmpty() else loaded.parts, loaded.trackQuantity,
                    // A list the server didn't cut to the car (an older one, for a brand it doesn't know) already has every part.
                    allParts = if (loaded.filteredByVehicle) AllParts(showAll, { showAll = it }, loading = all.data == null && all.loading, error = all.error.takeIf { all.data == null }, onRetry = onLoadAll) else null,
                    brandNotInMaster = loaded.brandNotInMaster,
                    onPick = { partId = it.id },
                )
                GmButton("Type an Outside Part", onClick = { partId = "" }, variant = ButtonVariant.Ghost, fullWidth = true)
            }
            partId == "" -> PartForm(null, loaded.trackQuantity, sheet, onAdd, onTyped, onChange = { partId = null })
            else -> {
                val part = loaded.parts.firstOrNull { it.id == partId } ?: all.data?.parts?.firstOrNull { it.id == partId }
                if (part != null) PartForm(part, loaded.trackQuantity, sheet, onAdd, onTyped, onChange = { partId = null })
                // Never fall back to the outside-part form: that would bill the part without taking it from stock.
                else GmAlert("This part isn't in the catalogue any more.", tone = Tone.Error, action = { GmButton("Choose Another Part", onClick = { partId = null }, variant = ButtonVariant.Outline, size = ButtonSize.Small) })
            }
        }
    }
}

@Composable
private fun ColumnScope.PartForm(part: CataloguePart?, trackQuantity: Boolean, sheet: SheetState, onAdd: (AddLineBody) -> Unit, onTyped: (String) -> Unit, onChange: () -> Unit) {
    val key = part?.id ?: "outside"
    var description by rememberSaveable(key) { mutableStateOf("") }
    var quantity by rememberSaveable(key) { mutableStateOf("1") }
    var price by rememberSaveable(key) { mutableStateOf(part?.let { rupeeText(it.unitPrice) } ?: "") }
    var discount by rememberSaveable(key) { mutableStateOf("") }
    var taxRate by rememberSaveable(key) { mutableStateOf("1800") }
    val errors = sheet.fieldErrors
    Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(GmSpacing.md)) {
        sheet.error?.let { GmAlert(it, tone = Tone.Error) }
        if (part != null) {
            Picked(part.name, partDetail(part, trackQuantity), onChange)
        } else {
            BoundTextField(
                description, { description = it; onTyped("partId") }, label = "Part name", id = "$key-n", required = true, placeholder = "e.g. Wiper blade",
                helper = "Bought outside: billed on the job card, not taken from stock.", error = errors["partId"] ?: errors["description"],
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(GmSpacing.control), verticalAlignment = Alignment.Top) {
            BoundTextField(quantity, { quantity = it; onTyped("quantity") }, label = "Qty", id = "$key-q", kind = FieldKind.Decimal, inputTransformation = DecimalOnly, required = true, error = errors["quantity"], modifier = Modifier.weight(0.8f))
            BoundTextField(price, { price = it; onTyped("unitPrice") }, label = "Unit price", id = "$key-p", kind = FieldKind.Decimal, inputTransformation = DecimalOnly, prefix = "₹", required = true, error = errors["unitPrice"], modifier = Modifier.weight(1.2f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(GmSpacing.control), verticalAlignment = Alignment.Top) {
            BoundTextField(discount, { discount = it; onTyped("discount") }, label = "Discount", id = "$key-d", kind = FieldKind.Decimal, inputTransformation = DecimalOnly, prefix = "₹", optional = true, error = errors["discount"], modifier = Modifier.weight(1f))
            // An inventory part's GST rate comes from the catalogue.
            if (part == null) GmSelectField(GST_OPTIONS, taxRate, { taxRate = it }, label = "GST", error = errors["taxRate"], modifier = Modifier.weight(1f))
        }
        if (part != null) Text(
            // Short stock can't happen when the garage doesn't count it.
            if (trackQuantity) "Reserved from stock now and issued at Work Complete. Short stock goes on as pending." else "Reserved from stock now and issued at Work Complete.",
            style = GmType.caption, color = GmTheme.colors.textMuted)
    }
    GmButton(
        "Add Part",
        onClick = {
            onAdd(if (part != null) AddLineBody.inventoryPart(part.id, quantity, price, discount) else AddLineBody.outsidePart(description, quantity, price, discount, taxRate))
        },
        size = ButtonSize.Large, loading = sheet.saving, fullWidth = true,
    )
}

/** Add Charge: labour or any other charge (towing, diagnosis): one price for the job, no task, no stock. */
@Composable
internal fun ChargeSheet(sheet: SheetState, onAdd: (AddLineBody) -> Unit, onTyped: (String) -> Unit, onDismiss: () -> Unit) {
    var kind by rememberSaveable { mutableStateOf("labour") }
    var description by rememberSaveable { mutableStateOf("") }
    var price by rememberSaveable { mutableStateOf("") }
    var discount by rememberSaveable { mutableStateOf("") }
    var taxRate by rememberSaveable { mutableStateOf("1800") }
    val errors = sheet.fieldErrors
    GmBottomSheet("Add Charge", onDismiss = onDismiss) {
        sheet.error?.let { GmAlert(it, tone = Tone.Error) }
        GmSelectField(listOf(GmOption("labour", "Labour"), GmOption("other", "Other charge")), kind, { kind = it }, label = "Type")
        BoundTextField(
            description, { description = it; onTyped("description") }, label = "Description", required = true,
            placeholder = if (kind == "labour") "e.g. Brake fitting" else "e.g. Towing", error = errors["description"],
        )
        Row(horizontalArrangement = Arrangement.spacedBy(GmSpacing.control), verticalAlignment = Alignment.Top) {
            BoundTextField(price, { price = it; onTyped("unitPrice") }, label = "Amount", kind = FieldKind.Decimal, inputTransformation = DecimalOnly, prefix = "₹", required = true, helper = "For the whole job, before GST", error = errors["unitPrice"], modifier = Modifier.weight(1.2f))
            GmSelectField(GST_OPTIONS, taxRate, { taxRate = it }, label = "GST", error = errors["taxRate"], modifier = Modifier.weight(1f))
        }
        BoundTextField(discount, { discount = it; onTyped("discount") }, label = "Discount", kind = FieldKind.Decimal, inputTransformation = DecimalOnly, prefix = "₹", optional = true, error = errors["discount"])
        GmButton("Add Charge", onClick = { onAdd(AddLineBody.charge(kind, description, price, discount, taxRate)) }, size = ButtonSize.Large, loading = sheet.saving, fullWidth = true)
    }
}

/** Add Inspection Point: the part or area checked, its condition, a note and an optional photo. */
@Composable
internal fun InspectionPointSheet(
    sheet: SheetState,
    hasPhoto: Boolean,
    photos: PhotoPicker,
    onRemovePhoto: () -> Unit,
    onAdd: (title: String, result: String, note: String) -> Unit,
    onTyped: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var title by rememberSaveable { mutableStateOf("") }
    var result by rememberSaveable { mutableStateOf<String?>(null) }
    var note by rememberSaveable { mutableStateOf("") }
    val errors = sheet.fieldErrors
    GmBottomSheet("Add Inspection Point", onDismiss = onDismiss) {
        Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(GmSpacing.md)) {
            sheet.error?.let { GmAlert(it, tone = Tone.Error) }
            BoundTextField(title, { title = it; onTyped("title") }, label = "Part or area checked", required = true, placeholder = "e.g. Front brake pads", error = errors["title"])
            GmRadioGroup(
                options = INSPECTION_RESULTS.map { GmOption(it, Statuses.inspectionResult.label(it)) },
                selected = result,
                onSelect = { result = it; onTyped("result") },
                label = "Condition",
                required = true,
                error = errors["result"],
            )
            BoundTextField(note, { note = it; onTyped("note") }, label = "Note", optional = true, lines = 3, error = errors["note"])
            Text("Photo", style = GmType.label, color = GmTheme.colors.textPrimary)
            when {
                !photos.available -> Text(photos.unavailableReason.orEmpty(), style = GmType.caption, color = GmTheme.colors.textMuted)
                photos.preparing -> GmSpinner()
                hasPhoto -> Row(verticalAlignment = Alignment.CenterVertically) {
                    GmIconText(GmIcons.Camera, "Photo attached", Modifier.weight(1f))
                    GmButton("Remove", onClick = onRemovePhoto, variant = ButtonVariant.Ghost, size = ButtonSize.Small)
                }
                else -> Row(horizontalArrangement = Arrangement.spacedBy(GmSpacing.control)) {
                    GmButton("Take Photo", onClick = photos::takePhoto, variant = ButtonVariant.Outline, leadingIcon = GmIcons.Camera, modifier = Modifier.weight(1f))
                    GmButton("Choose Photo", onClick = photos::choosePhoto, variant = ButtonVariant.Outline, leadingIcon = GmIcons.Upload, modifier = Modifier.weight(1f))
                }
            }
            errors["photo"]?.let { Text(it, style = GmType.caption, color = GmTheme.colors.errorText) }
        }
        GmButton(
            "Add Point",
            onClick = { onAdd(title, result.orEmpty(), note) },
            size = ButtonSize.Large, loading = sheet.saving, enabled = !photos.preparing, fullWidth = true,
        )
    }
}

private data class PickItem(val id: String, val name: String, val detail: String)

@Composable
private fun CatalogueList(items: List<PickItem>, empty: String, onPick: (String) -> Unit, modifier: Modifier = Modifier) {
    val query = rememberTextFieldState()
    GmSearchField(query, placeholder = "Search by name or number")
    val q = query.text.toString().trim()
    val shown = items.filter { q.isEmpty() || it.name.contains(q, ignoreCase = true) || it.detail.contains(q, ignoreCase = true) }.take(50)
    if (shown.isEmpty()) {
        Text(if (items.isEmpty()) empty else "No match for \"$q\".", style = GmType.body, color = GmTheme.colors.textMuted)
    } else {
        LazyColumn(modifier.fillMaxWidth()) {
            items(shown, key = { it.id }) {
                GmListRow(title = it.name, description = it.detail, onClick = { onPick(it.id) })
                GmDivider()
            }
        }
    }
}

/** The catalogue item chosen, with a way back to the list. */
@Composable
private fun Picked(name: String, detail: String?, onChange: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(GmSpacing.xxs)) {
            Text(name, style = GmType.bodyLarge, color = GmTheme.colors.textPrimary)
            detail?.let { Text(it, style = GmType.bodySmall, color = GmTheme.colors.textMuted) }
        }
        GmButton("Change", onClick = onChange, variant = ButtonVariant.Ghost, size = ButtonSize.Small)
    }
}
