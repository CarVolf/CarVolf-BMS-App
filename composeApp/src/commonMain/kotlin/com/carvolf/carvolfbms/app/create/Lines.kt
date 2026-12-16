package com.carvolf.carvolfbms.app.create

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import com.carvolf.carvolfbms.app.design.components.ButtonWithIconPadding
import com.carvolf.carvolfbms.app.design.components.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import com.carvolf.carvolfbms.app.design.components.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.carvolf.carvolfbms.app.design.components.FieldKind
import com.carvolf.carvolfbms.app.design.components.Option
import com.carvolf.carvolfbms.app.design.components.SectionCard
import com.carvolf.carvolfbms.app.design.components.SelectField
import com.carvolf.carvolfbms.app.design.theme.Spacing
import com.carvolf.carvolfbms.app.ui.formatQuantity
import com.carvolf.carvolfbms.shared.api.CataloguePart
import com.carvolf.carvolfbms.shared.api.CatalogueService
import com.carvolf.carvolfbms.shared.create.DraftLine
import com.carvolf.carvolfbms.shared.create.LineKind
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
    /** false: the garage has services switched off for job cards; work goes on as labour. */
    allowServices: Boolean = true,
) {
    var picking by rememberSaveable { mutableStateOf<Picking?>(null) }
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
        if (lines.isEmpty()) Text(
            "Add the services, parts and charges.",
            style = MaterialTheme.typography.bodyMedium,
            color = if (error != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (error != null && lines.isNotEmpty()) Text(error, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        lines.forEach { line ->
            LineCard(line, withQuantity(line.kind), errors[line.key], onChange = onChange, onRemove = { onRemove(line.key) })
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            if (allowServices) AddButton("Service", onClick = { picking = Picking.Service }, modifier = Modifier.weight(1f))
            AddButton("Part", onClick = { picking = Picking.Part }, modifier = Modifier.weight(1f))
            AddButton("Charge", onClick = onAddCharge, modifier = Modifier.weight(1f))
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
        Picking.Part -> CataloguePicker(
            title = "Add Part",
            items = parts.map {
                CatalogueItem(it.id, it.name, listOfNotNull(it.partNumber, it.brand, formatRupees(it.unitPrice), "${formatQuantity(it.available)} ${it.unit} in stock").joinToString(" · "))
            },
            typeLabel = "Type an outside part instead",
            onPick = { id -> picking = null; onAddPart(id?.let { parts.first { p -> p.id == it } }) },
            onDismiss = { picking = null },
        )
        null -> Unit
    }
}

/** An outlined "+ [label]" button for adding a line. */
@Composable
private fun AddButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(onClick = onClick, modifier = modifier, contentPadding = ButtonWithIconPadding) {
        Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
        Spacer(Modifier.size(ButtonDefaults.IconSpacing))
        Text(label)
    }
}

@Composable
private fun LineCard(line: DraftLine, withQuantity: Boolean, error: String?, onChange: (DraftLine) -> Unit, onRemove: () -> Unit) {
    SectionCard(
        compact = true,
        title = when (line.kind) {
            LineKind.Service -> if (line.fromCatalogue) "Service" else "Service (typed)"
            LineKind.Part -> if (line.fromCatalogue) "Part" else "Outside part"
            LineKind.Labour, LineKind.Other -> "Charge"
        },
        headerAction = {
            IconButton(onClick = onRemove) { Icon(Icons.Outlined.Delete, contentDescription = "Remove ${line.description.ifBlank { "line" }}") }
        },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            if (line.kind == LineKind.Labour || line.kind == LineKind.Other) {
                SelectField(
                    options = listOf(Option(LineKind.Labour, LineKind.Labour.label), Option(LineKind.Other, LineKind.Other.label)),
                    selected = line.kind,
                    onSelect = { onChange(line.copy(kind = it)) },
                    label = "Type",
                )
            }
            if (line.fromCatalogue) {
                Text(line.description, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
            } else {
                BoundTextField(
                    line.description, { onChange(line.copy(description = it)) }, label = "Description", id = "${line.key}-d",
                    placeholder = if (line.kind == LineKind.Part) "Part name" else "e.g. Wheel alignment",
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalAlignment = Alignment.Top) {
                if (withQuantity) BoundTextField(
                    line.quantity, { onChange(line.copy(quantity = it)) }, label = "Qty", id = "${line.key}-q",
                    kind = FieldKind.Decimal, inputTransformation = DecimalOnly, modifier = Modifier.weight(0.8f),
                )
                BoundTextField(
                    line.unitPrice, { onChange(line.copy(unitPrice = it)) }, label = "Price", id = "${line.key}-p",
                    kind = FieldKind.Decimal, inputTransformation = DecimalOnly, prefix = "₹", modifier = Modifier.weight(1.2f),
                )
                SelectField(GST_OPTIONS, line.taxRate, { onChange(line.copy(taxRate = it)) }, label = "GST", modifier = Modifier.weight(1f))
            }
            if (error != null) Text(error, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }
    }
}

private data class CatalogueItem(val id: String, val name: String, val detail: String)

/** Search the catalogue and pick one item, or choose to type the line by hand (onPick(null)). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CataloguePicker(title: String, items: List<CatalogueItem>, typeLabel: String, onPick: (String?) -> Unit, onDismiss: () -> Unit) {
    val query = rememberTextFieldState()
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            Modifier.padding(horizontal = Spacing.md).padding(bottom = Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
            OutlinedTextField(
                state = query,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search by name or number") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                trailingIcon = if (query.text.isNotEmpty()) ({
                    IconButton(onClick = { query.clearText() }) { Icon(Icons.Outlined.Close, contentDescription = "Clear search") }
                }) else null,
                keyboardOptions = FieldKind.Search.keyboardOptions,
                lineLimits = TextFieldLineLimits.SingleLine,
            )
            val q = query.text.toString().trim()
            val shown = items.filter { q.isEmpty() || it.name.contains(q, ignoreCase = true) || it.detail.contains(q, ignoreCase = true) }.take(50)
            if (shown.isEmpty()) {
                Text(if (items.isEmpty()) "Nothing in the catalogue yet." else "No match for \"$q\".", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                // Takes what the sheet has left, so the Type button below stays on screen.
                LazyColumn(Modifier.fillMaxWidth().weight(1f, fill = false)) {
                    items(shown, key = { it.id }) {
                        ListItem(
                            headlineContent = { Text(it.name) },
                            supportingContent = { Text(it.detail) },
                            modifier = Modifier.clickable { onPick(it.id) },
                        )
                        HorizontalDivider()
                    }
                }
            }
            TextButton(onClick = { onPick(null) }, modifier = Modifier.fillMaxWidth()) { Text(typeLabel) }
        }
    }
}
