package com.carvolf.carvolfbms.app.jobs

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Upload
import com.carvolf.carvolfbms.app.design.components.ButtonWithIconPadding
import com.carvolf.carvolfbms.app.design.components.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import com.carvolf.carvolfbms.app.design.components.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import com.carvolf.carvolfbms.app.design.components.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.carvolf.carvolfbms.app.create.BoundTextField
import com.carvolf.carvolfbms.app.create.DecimalOnly
import com.carvolf.carvolfbms.app.create.GST_OPTIONS
import com.carvolf.carvolfbms.app.design.components.CheckboxRow
import com.carvolf.carvolfbms.app.design.components.ErrorState
import com.carvolf.carvolfbms.app.design.components.FieldKind
import com.carvolf.carvolfbms.app.design.components.IconText
import com.carvolf.carvolfbms.app.design.components.InlineAlert
import com.carvolf.carvolfbms.app.design.components.Option
import com.carvolf.carvolfbms.app.design.components.RadioGroup
import com.carvolf.carvolfbms.app.design.components.SelectField
import com.carvolf.carvolfbms.app.design.theme.Spacing
import com.carvolf.carvolfbms.app.design.theme.Tone
import com.carvolf.carvolfbms.app.ui.Remote
import com.carvolf.carvolfbms.app.ui.Statuses
import com.carvolf.carvolfbms.app.ui.formatQuantity
import com.carvolf.carvolfbms.shared.api.AddLineBody
import com.carvolf.carvolfbms.shared.api.CataloguePart
import com.carvolf.carvolfbms.shared.api.CatalogueService
import com.carvolf.carvolfbms.shared.api.INSPECTION_RESULTS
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
    JobSheet("Add Requested Service", onDismiss = onDismiss) {
        sheet.error?.let { InlineAlert(it, tone = Tone.Error) }
        BoundTextField(
            text, { text = it; onTyped("text") }, label = "Requested service", required = true, placeholder = "e.g. AC not cooling",
            helper = "Becomes a task to tick off and is added to Work Requested.", error = sheet.fieldErrors["text"],
        )
        SheetButton("Add Request", onClick = { onAdd(text) }, saving = sheet.saving, enabled = text.trim().length >= 2)
    }
}

/** Add Service: a catalogue service (typed services aren't allowed on a job card) and the parts it brings, ticked. */
@Composable
internal fun ServiceSheet(sheet: SheetState, options: Remote<JobCardLineOptions>, onRetry: () -> Unit, onAdd: (AddLineBody) -> Unit, onTyped: (String) -> Unit, onDismiss: () -> Unit) {
    var serviceId by rememberSaveable { mutableStateOf<String?>(null) }
    JobSheet("Add Service", onDismiss = onDismiss) {
        val loaded = options.data
        when {
            loaded == null && options.loading -> CircularProgressIndicator()
            loaded == null -> ErrorState(options.error ?: "The service catalogue couldn't be loaded.", onRetry = onRetry)
            !loaded.servicesEnabled -> Text("Services aren't turned on for job cards in this garage. Add the work as labour instead.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            serviceId == null -> CatalogueList(
                items = loaded.services.map { PickItem(it.id, it.name, listOfNotNull(it.category, formatRupees(it.unitPrice), it.minutes?.let { m -> "$m min" }).joinToString(" · ")) },
                empty = "No active services in the catalogue. Add the work as labour instead.",
                onPick = { serviceId = it },
            )
            else -> loaded.services.firstOrNull { it.id == serviceId }?.let { service ->
                ServiceForm(service, sheet, onAdd, onTyped, onChange = { serviceId = null })
            }
        }
    }
}

@Composable
private fun ColumnScope.ServiceForm(service: CatalogueService, sheet: SheetState, onAdd: (AddLineBody) -> Unit, onTyped: (String) -> Unit, onChange: () -> Unit) {
    var price by rememberSaveable(service.id) { mutableStateOf(rupeeText(service.unitPrice)) }
    var discount by rememberSaveable(service.id) { mutableStateOf("") }
    // As on the web: every part the service uses starts ticked.
    val ticked = remember(service.id) { mutableStateListOf(*service.parts.map { it.partId }.toTypedArray()) }
    val errors = sheet.fieldErrors
    Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
        sheet.error?.let { InlineAlert(it, tone = Tone.Error) }
        Picked(service.name, service.category, onChange)
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalAlignment = Alignment.Top) {
            BoundTextField(price, { price = it; onTyped("unitPrice") }, label = "Price", id = "${service.id}-p", kind = FieldKind.Decimal, inputTransformation = DecimalOnly, prefix = "₹", required = true, helper = "Before GST", error = errors["unitPrice"], modifier = Modifier.weight(1f))
            BoundTextField(discount, { discount = it; onTyped("discount") }, label = "Discount", id = "${service.id}-d", kind = FieldKind.Decimal, inputTransformation = DecimalOnly, prefix = "₹", optional = true, error = errors["discount"], modifier = Modifier.weight(1f))
        }
        if (service.parts.isNotEmpty()) {
            Text("Parts this service uses", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
            service.parts.forEach { p ->
                CheckboxRow(
                    checked = p.partId in ticked,
                    onCheckedChange = { if (it) ticked.add(p.partId) else ticked.remove(p.partId) },
                    label = p.name,
                    description = listOfNotNull(p.partNumber, "${formatQuantity(p.quantity)} ${p.unit}", "${formatQuantity(p.available)} in stock").joinToString(" · "),
                )
            }
            Text("Ticked parts are reserved from stock now and issued at Work Complete.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    SheetButton(
        "Add Service",
        onClick = {
            val parts = service.parts.filter { it.partId in ticked }.map { ServicePartBody(it.partId, it.quantity) }
            onAdd(AddLineBody.service(service.id, "1", price, discount, parts))
        },
        saving = sheet.saving,
    )
}

/** Add Part: an inventory part, which reserves stock, or an outside part typed by name, which doesn't. */
@Composable
internal fun PartSheet(sheet: SheetState, options: Remote<JobCardLineOptions>, onRetry: () -> Unit, onAdd: (AddLineBody) -> Unit, onTyped: (String) -> Unit, onDismiss: () -> Unit) {
    // "" = outside part, typed by name; null = still choosing.
    var partId by rememberSaveable { mutableStateOf<String?>(null) }
    JobSheet("Add Part", onDismiss = onDismiss) {
        val loaded = options.data
        when {
            loaded == null && options.loading -> CircularProgressIndicator()
            loaded == null -> ErrorState(options.error ?: "The parts catalogue couldn't be loaded.", onRetry = onRetry)
            partId == null -> {
                CatalogueList(
                    items = loaded.parts.map { PickItem(it.id, it.name, partDetail(it)) },
                    empty = "No parts in inventory fit this car. Type an outside part instead.",
                    onPick = { partId = it },
                    modifier = Modifier.weight(1f, fill = false),
                )
                TextButton(onClick = { partId = "" }, modifier = Modifier.fillMaxWidth()) { Text("Type an Outside Part") }
            }
            else -> PartForm(loaded.parts.firstOrNull { it.id == partId }, sheet, onAdd, onTyped, onChange = { partId = null })
        }
    }
}

private fun partDetail(p: CataloguePart) = listOfNotNull(p.partNumber, p.brand, formatRupees(p.unitPrice), "${formatQuantity(p.available)} ${p.unit} in stock").joinToString(" · ")

@Composable
private fun ColumnScope.PartForm(part: CataloguePart?, sheet: SheetState, onAdd: (AddLineBody) -> Unit, onTyped: (String) -> Unit, onChange: () -> Unit) {
    val key = part?.id ?: "outside"
    var description by rememberSaveable(key) { mutableStateOf("") }
    var quantity by rememberSaveable(key) { mutableStateOf("1") }
    var price by rememberSaveable(key) { mutableStateOf(part?.let { rupeeText(it.unitPrice) } ?: "") }
    var discount by rememberSaveable(key) { mutableStateOf("") }
    var taxRate by rememberSaveable(key) { mutableStateOf("1800") }
    val errors = sheet.fieldErrors
    Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
        sheet.error?.let { InlineAlert(it, tone = Tone.Error) }
        if (part != null) {
            Picked(part.name, partDetail(part), onChange)
        } else {
            BoundTextField(
                description, { description = it; onTyped("partId") }, label = "Part name", id = "$key-n", required = true, placeholder = "e.g. Wiper blade",
                helper = "Bought outside: billed on the job card, not taken from stock.", error = errors["partId"] ?: errors["description"],
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalAlignment = Alignment.Top) {
            BoundTextField(quantity, { quantity = it; onTyped("quantity") }, label = "Qty", id = "$key-q", kind = FieldKind.Decimal, inputTransformation = DecimalOnly, required = true, error = errors["quantity"], modifier = Modifier.weight(0.8f))
            BoundTextField(price, { price = it; onTyped("unitPrice") }, label = "Unit price", id = "$key-p", kind = FieldKind.Decimal, inputTransformation = DecimalOnly, prefix = "₹", required = true, error = errors["unitPrice"], modifier = Modifier.weight(1.2f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalAlignment = Alignment.Top) {
            BoundTextField(discount, { discount = it; onTyped("discount") }, label = "Discount", id = "$key-d", kind = FieldKind.Decimal, inputTransformation = DecimalOnly, prefix = "₹", optional = true, error = errors["discount"], modifier = Modifier.weight(1f))
            // An inventory part's GST rate comes from the catalogue.
            if (part == null) SelectField(GST_OPTIONS, taxRate, { taxRate = it }, label = "GST", error = errors["taxRate"], modifier = Modifier.weight(1f))
        }
        if (part != null) Text("Reserved from stock now and issued at Work Complete. Short stock goes on as pending.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    SheetButton(
        "Add Part",
        onClick = {
            onAdd(if (part != null) AddLineBody.inventoryPart(part.id, quantity, price, discount) else AddLineBody.outsidePart(description, quantity, price, discount, taxRate))
        },
        saving = sheet.saving,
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
    JobSheet("Add Charge", onDismiss = onDismiss) {
        sheet.error?.let { InlineAlert(it, tone = Tone.Error) }
        SelectField(listOf(Option("labour", "Labour"), Option("other", "Other charge")), kind, { kind = it }, label = "Type")
        BoundTextField(
            description, { description = it; onTyped("description") }, label = "Description", required = true,
            placeholder = if (kind == "labour") "e.g. Brake fitting" else "e.g. Towing", error = errors["description"],
        )
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalAlignment = Alignment.Top) {
            BoundTextField(price, { price = it; onTyped("unitPrice") }, label = "Amount", kind = FieldKind.Decimal, inputTransformation = DecimalOnly, prefix = "₹", required = true, helper = "For the whole job, before GST", error = errors["unitPrice"], modifier = Modifier.weight(1.2f))
            SelectField(GST_OPTIONS, taxRate, { taxRate = it }, label = "GST", error = errors["taxRate"], modifier = Modifier.weight(1f))
        }
        BoundTextField(discount, { discount = it; onTyped("discount") }, label = "Discount", kind = FieldKind.Decimal, inputTransformation = DecimalOnly, prefix = "₹", optional = true, error = errors["discount"])
        SheetButton("Add Charge", onClick = { onAdd(AddLineBody.charge(kind, description, price, discount, taxRate)) }, saving = sheet.saving)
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
    JobSheet("Add Inspection Point", onDismiss = onDismiss) {
        Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            sheet.error?.let { InlineAlert(it, tone = Tone.Error) }
            BoundTextField(title, { title = it; onTyped("title") }, label = "Part or area checked", required = true, placeholder = "e.g. Front brake pads", error = errors["title"])
            RadioGroup(
                options = INSPECTION_RESULTS.map { Option(it, Statuses.inspectionResult.label(it)) },
                selected = result,
                onSelect = { result = it; onTyped("result") },
                label = "Condition",
                required = true,
                error = errors["result"],
            )
            BoundTextField(note, { note = it; onTyped("note") }, label = "Note", optional = true, lines = 3, error = errors["note"])
            Text("Photo", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
            when {
                !photos.available -> Text(photos.unavailableReason.orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                photos.preparing -> CircularProgressIndicator()
                hasPhoto -> Row(verticalAlignment = Alignment.CenterVertically) {
                    IconText(Icons.Outlined.PhotoCamera, "Photo attached", Modifier.weight(1f))
                    TextButton(onClick = onRemovePhoto) { Text("Remove") }
                }
                else -> Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    OutlinedButton(onClick = photos::takePhoto, modifier = Modifier.weight(1f), contentPadding = ButtonWithIconPadding) {
                        Icon(Icons.Outlined.PhotoCamera, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
                        Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                        Text("Take Photo")
                    }
                    OutlinedButton(onClick = photos::choosePhoto, modifier = Modifier.weight(1f), contentPadding = ButtonWithIconPadding) {
                        Icon(Icons.Outlined.Upload, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
                        Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                        Text("Choose Photo")
                    }
                }
            }
            errors["photo"]?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error) }
        }
        SheetButton(
            "Add Point",
            onClick = { onAdd(title, result.orEmpty(), note) },
            saving = sheet.saving, enabled = !photos.preparing,
        )
    }
}

private data class PickItem(val id: String, val name: String, val detail: String)

@Composable
private fun CatalogueList(items: List<PickItem>, empty: String, onPick: (String) -> Unit, modifier: Modifier = Modifier) {
    val query = rememberTextFieldState()
    OutlinedTextField(
        state = query,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text("Search by name or number") },
        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
        trailingIcon = if (query.text.isNotEmpty()) ({ IconButton(onClick = { query.clearText() }) { Icon(Icons.Outlined.Close, contentDescription = "Clear search") } }) else null,
        keyboardOptions = FieldKind.Search.keyboardOptions,
        lineLimits = TextFieldLineLimits.SingleLine,
    )
    val q = query.text.toString().trim()
    val shown = items.filter { q.isEmpty() || it.name.contains(q, ignoreCase = true) || it.detail.contains(q, ignoreCase = true) }.take(50)
    if (shown.isEmpty()) {
        Text(if (items.isEmpty()) empty else "No match for \"$q\".", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    } else {
        LazyColumn(modifier.fillMaxWidth()) {
            items(shown, key = { it.id }) {
                ListItem(
                    headlineContent = { Text(it.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    supportingContent = { Text(it.detail, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    modifier = Modifier.clickable { onPick(it.id) },
                )
                HorizontalDivider()
            }
        }
    }
}

/** The catalogue item chosen, with a way back to the list. */
@Composable
private fun Picked(name: String, detail: String?, onChange: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
            Text(name, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
            detail?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        TextButton(onClick = onChange) { Text("Change") }
    }
}

/** A job card add form: a full-height [ModalBottomSheet] with the form's title. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun JobSheet(title: String, onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = Spacing.screen).padding(bottom = Spacing.lg).semantics { paneTitle = title },
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
            content()
        }
    }
}

/** A sheet's full-width main action; shows a spinner and stays disabled while [saving]. */
@Composable
private fun SheetButton(text: String, onClick: () -> Unit, saving: Boolean, enabled: Boolean = true) {
    Button(onClick = onClick, enabled = enabled && !saving, modifier = Modifier.fillMaxWidth()) {
        if (saving) {
            CircularProgressIndicator(Modifier.size(ButtonDefaults.IconSize), strokeWidth = 2.dp, color = LocalContentColor.current)
        } else {
            Text(text)
        }
    }
}
