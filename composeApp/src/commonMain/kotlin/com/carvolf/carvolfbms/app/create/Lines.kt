package com.carvolf.carvolfbms.app.create

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.carvolf.carvolfbms.app.ghostm.GmIcons
import com.carvolf.carvolfbms.app.ghostm.GmTheme
import com.carvolf.carvolfbms.app.ghostm.components.ButtonSize
import com.carvolf.carvolfbms.app.ghostm.components.ButtonVariant
import com.carvolf.carvolfbms.app.ghostm.components.FieldKind
import com.carvolf.carvolfbms.app.ghostm.components.GmAlert
import com.carvolf.carvolfbms.app.ghostm.components.GmBottomSheet
import com.carvolf.carvolfbms.app.ghostm.components.GmButton
import com.carvolf.carvolfbms.app.ghostm.components.GmCard
import com.carvolf.carvolfbms.app.ghostm.components.GmDivider
import com.carvolf.carvolfbms.app.ghostm.components.GmIconButton
import com.carvolf.carvolfbms.app.ghostm.components.GmListRow
import com.carvolf.carvolfbms.app.ghostm.components.GmOption
import com.carvolf.carvolfbms.app.ghostm.components.GmSearchField
import com.carvolf.carvolfbms.app.ghostm.components.GmSelectField
import com.carvolf.carvolfbms.app.ghostm.components.GmSpinner
import com.carvolf.carvolfbms.app.ghostm.tokens.GmSpacing
import com.carvolf.carvolfbms.app.ghostm.tokens.GmType
import com.carvolf.carvolfbms.app.ghostm.tokens.Tone
import com.carvolf.carvolfbms.app.ui.formatQuantity
import com.carvolf.carvolfbms.shared.api.CataloguePart
import com.carvolf.carvolfbms.shared.api.CatalogueService
import com.carvolf.carvolfbms.shared.create.DraftLine
import com.carvolf.carvolfbms.shared.create.LineKind
import com.carvolf.carvolfbms.shared.create.searchParts
import com.carvolf.carvolfbms.shared.format.formatRupees

/** Which kind of line the Add buttons are picking. */
private enum class Picking { Service, Part }

/**
 * The lines of an estimate or counter sale: one card per line, then Add Service, Add Part and Add Charge.
 * Services and parts are picked from the branch's catalogue, or typed by hand. [withQuantity] says which kinds
 * carry a quantity (an estimate's services and charges don't). [errors] are the server's, per line key.
 */
@Composable
internal fun LinesEditor(
    lines: List<DraftLine>,
    services: List<CatalogueService>,
    parts: List<CataloguePart>,
    errors: Map<Long, String>,
    withQuantity: (LineKind) -> Boolean,
    onAddService: (CatalogueService?) -> Unit,
    onAddPart: (CataloguePart?) -> Unit,
    onAddCharge: () -> Unit,
    onChange: (DraftLine) -> Unit,
    onRemove: (Long) -> Unit,
    error: String? = null,
    /** false: the garage doesn't count stock; the part picker says In stock / Out of stock, never a quantity. */
    trackQuantity: Boolean = true,
    /** false: the garage has services switched off for job cards; work goes on as labour. */
    allowServices: Boolean = true,
    /** The lines are for one car, so Add Part offers what fits it, and the rest with Show All Parts; false for a counter sale. */
    forVehicle: Boolean = true,
    /** The car's brand isn't in the Vehicle Master, so Add Part warns that it can't tell which parts fit. */
    brandNotInMaster: Boolean = false,
) {
    var picking by rememberSaveable { mutableStateOf<Picking?>(null) }
    Column(verticalArrangement = Arrangement.spacedBy(GmSpacing.md)) {
        if (lines.isEmpty()) Text(
            "Add the services, parts and charges.",
            style = GmType.body,
            color = if (error != null) GmTheme.colors.errorText else GmTheme.colors.textMuted,
        )
        if (error != null && lines.isNotEmpty()) Text(error, style = GmType.caption, color = GmTheme.colors.errorText)
        lines.forEach { line ->
            LineCard(line, withQuantity(line.kind), errors[line.key], onChange = onChange, onRemove = { onRemove(line.key) })
        }
        Row(horizontalArrangement = Arrangement.spacedBy(GmSpacing.control)) {
            if (allowServices) GmButton("Service", onClick = { picking = Picking.Service }, variant = ButtonVariant.Outline, leadingIcon = GmIcons.Plus, modifier = Modifier.weight(1f))
            GmButton("Part", onClick = { picking = Picking.Part }, variant = ButtonVariant.Outline, leadingIcon = GmIcons.Plus, modifier = Modifier.weight(1f))
            GmButton("Charge", onClick = onAddCharge, variant = ButtonVariant.Outline, leadingIcon = GmIcons.Plus, modifier = Modifier.weight(1f))
        }
    }
    when (picking) {
        Picking.Service -> CataloguePicker(
            title = "Add Service",
            items = services.map { CatalogueItem(it.id, it.name, listOfNotNull(it.category, formatRupees(it.unitPrice)).joinToString(" · ")) },
            typeLabel = "Type a service instead",
            onPick = { id -> picking = null; onAddService(id?.let { services.first { s -> s.id == it } }) },
            onDismiss = { picking = null },
        )
        Picking.Part -> GmBottomSheet("Add Part", onDismiss = { picking = null }) {
            // Off again each time Add Part opens. With no part left out there is nothing more to show, so no switch.
            var showAll by rememberSaveable { mutableStateOf(false) }
            val someDontFit = remember(parts) { parts.any { !it.fitsVehicle } }
            PartSearch(
                parts, trackQuantity,
                allParts = if (forVehicle && someDontFit) AllParts(showAll, onChange = { showAll = it }) else null,
                brandNotInMaster = brandNotInMaster,
                onPick = { picking = null; onAddPart(it) },
            )
            GmButton("Type an outside part instead", onClick = { picking = null; onAddPart(null) }, variant = ButtonVariant.Ghost, fullWidth = true)
        }
        null -> Unit
    }
}

@Composable
private fun LineCard(line: DraftLine, withQuantity: Boolean, error: String?, onChange: (DraftLine) -> Unit, onRemove: () -> Unit) {
    GmCard(
        compact = true,
        title = when (line.kind) {
            LineKind.Service -> if (line.fromCatalogue) "Service" else "Service (typed)"
            LineKind.Part -> if (line.fromCatalogue) "Part" else "Outside part"
            LineKind.Labour, LineKind.Other -> "Charge"
        },
        headerAction = { GmIconButton(GmIcons.Trash, "Remove ${line.description.ifBlank { "line" }}", onClick = onRemove, size = ButtonSize.Small) },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(GmSpacing.md)) {
            if (line.kind == LineKind.Labour || line.kind == LineKind.Other) {
                GmSelectField(
                    options = listOf(GmOption(LineKind.Labour, LineKind.Labour.label), GmOption(LineKind.Other, LineKind.Other.label)),
                    selected = line.kind,
                    onSelect = { onChange(line.copy(kind = it)) },
                    label = "Type",
                )
            }
            if (line.fromCatalogue) {
                Text(line.description, style = GmType.bodyLarge, color = GmTheme.colors.textPrimary)
            } else {
                BoundTextField(
                    line.description, { onChange(line.copy(description = it)) }, label = "Description", id = "${line.key}-d",
                    placeholder = if (line.kind == LineKind.Part) "Part name" else "e.g. Wheel alignment",
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(GmSpacing.control), verticalAlignment = Alignment.Top) {
                if (withQuantity) BoundTextField(
                    line.quantity, { onChange(line.copy(quantity = it)) }, label = "Qty", id = "${line.key}-q",
                    kind = FieldKind.Decimal, inputTransformation = DecimalOnly, modifier = Modifier.weight(0.8f),
                )
                BoundTextField(
                    line.unitPrice, { onChange(line.copy(unitPrice = it)) }, label = "Price", id = "${line.key}-p",
                    kind = FieldKind.Decimal, inputTransformation = DecimalOnly, prefix = "₹", modifier = Modifier.weight(1.2f),
                )
                GmSelectField(GST_OPTIONS, line.taxRate, { onChange(line.copy(taxRate = it)) }, label = "GST", modifier = Modifier.weight(1f))
            }
            if (error != null) Text(error, style = GmType.caption, color = GmTheme.colors.errorText)
        }
    }
}

/**
 * The part search's Show All Parts switch: whether it is [on], and how reading every part is going where that takes a
 * request of its own ([loading], or [error] with [onRetry]).
 */
internal class AllParts(
    val on: Boolean,
    val onChange: (Boolean) -> Unit,
    val loading: Boolean = false,
    val error: String? = null,
    val onRetry: () -> Unit = {},
)

/**
 * Add Part's search, for a job card, an estimate and a counter sale: empty until something is typed, then the matching
 * [parts], each with the cars it fits. With [allParts] the search is for one car: only parts that fit it show until
 * Show All Parts is on. Without it every one of [parts] is searched and there is no switch.
 */
@Composable
internal fun ColumnScope.PartSearch(
    parts: List<CataloguePart>,
    trackQuantity: Boolean,
    allParts: AllParts?,
    brandNotInMaster: Boolean,
    onPick: (CataloguePart) -> Unit,
) {
    val query = rememberTextFieldState()
    GmSearchField(query, placeholder = "Search by name or number")
    val typed = query.text.toString().trim()
    val everyPart = allParts == null || allParts.on
    val shown = remember(parts, typed, everyPart) { searchParts(parts, typed, includeNonFitting = everyPart) }
    // For a car the Vehicle Master doesn't have, only universal parts are known to fit.
    val fitting = if (brandNotInMaster) "fit every car" else "fit this car"
    val note = when {
        typed.isEmpty() -> "Start typing to find a part." + when {
            allParts == null -> ""
            allParts.on -> " Parts for every car show."
            else -> " Only parts that $fitting show."
        }
        shown.isEmpty() -> if (everyPart) "No match for \"$typed\"." else "None of the parts that $fitting match \"$typed\"."
        else -> null
    }
    val reading = allParts?.takeIf { it.on && (it.loading || it.error != null) }
    // Under the search field, and only while no results need the room above the keyboard.
    if (brandNotInMaster && (note != null || reading != null)) GmAlert(
        "This car's brand isn't in the Vehicle Master, so the app can't tell which parts fit. Edit the vehicle and pick its brand and model from the list to fix it.",
        tone = Tone.Warning,
    )
    if (reading?.error != null) {
        GmAlert(reading.error, tone = Tone.Error, action = { GmButton("Try Again", onClick = reading.onRetry, variant = ButtonVariant.Outline, size = ButtonSize.Small) })
    } else if (reading != null) {
        GmSpinner()
    } else if (note != null) {
        Text(note, style = GmType.body, color = GmTheme.colors.textMuted)
    } else {
        // Takes what the sheet has left, so the buttons below stay on screen.
        LazyColumn(Modifier.fillMaxWidth().weight(1f, fill = false)) {
            items(shown, key = { it.id }) { p ->
                GmListRow(
                    title = p.name,
                    description = partDetail(p, trackQuantity),
                    meta = fitText(p),
                    onClick = { onPick(p) },
                )
                GmDivider()
            }
        }
    }
    if (allParts != null) GmButton(
        if (allParts.on) "Show Fitting Parts" else "Show All Parts",
        onClick = { allParts.onChange(!allParts.on) }, variant = ButtonVariant.Outline, fullWidth = true,
    )
}

/** The cars a part fits, after a plain warning when this car isn't known to be one of them. */
private fun fitText(p: CataloguePart): String? = listOfNotNull(
    "Not recorded as fitting this car".takeIf { !p.fitsVehicle },
    p.fits.takeIf { it.isNotEmpty() }?.let { if (it == "Universal") "Fits every car" else "Fits $it" },
).joinToString(" · ").ifEmpty { null }

/** "F-101 · Bosch · ₹450 · In stock" */
internal fun partDetail(p: CataloguePart, trackQuantity: Boolean): String =
    listOfNotNull(p.partNumber, p.brand, formatRupees(p.unitPrice), stockLabel(p.available, p.unit, p.isInStock, trackQuantity)).joinToString(" · ")

private data class CatalogueItem(val id: String, val name: String, val detail: String)

/** Search the catalogue and pick one item, or choose to type the line by hand (onPick(null)). */
@Composable
private fun CataloguePicker(title: String, items: List<CatalogueItem>, typeLabel: String, onPick: (String?) -> Unit, onDismiss: () -> Unit) {
    val query = rememberTextFieldState()
    GmBottomSheet(title, onDismiss = onDismiss) {
        GmSearchField(query, placeholder = "Search by name or number")
        val q = query.text.toString().trim()
        val shown = items.filter { q.isEmpty() || it.name.contains(q, ignoreCase = true) || it.detail.contains(q, ignoreCase = true) }.take(50)
        if (shown.isEmpty()) {
            Text(if (items.isEmpty()) "Nothing in the catalogue yet." else "No match for \"$q\".", style = GmType.body, color = GmTheme.colors.textMuted)
        } else {
            // Takes what the sheet has left, so the Type button below stays on screen.
            LazyColumn(Modifier.fillMaxWidth().weight(1f, fill = false)) {
                items(shown, key = { it.id }) {
                    GmListRow(title = it.name, description = it.detail, onClick = { onPick(it.id) })
                    GmDivider()
                }
            }
        }
        GmButton(typeLabel, onClick = { onPick(null) }, variant = ButtonVariant.Ghost, fullWidth = true)
    }
}

/**
 * A part's stock in a picker: "3 nos in stock" when the garage counts stock, else only "In stock" or "Out of stock",
 * never a number ([available] is "0" then).
 */
internal fun stockLabel(available: String, unit: String, inStock: Boolean, trackQuantity: Boolean): String =
    if (trackQuantity) "${formatQuantity(available)} $unit in stock" else if (inStock) "In stock" else "Out of stock"
