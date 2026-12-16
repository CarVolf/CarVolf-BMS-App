package com.carvolf.carvolfbms.app.create

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomAppBar
import com.carvolf.carvolfbms.app.design.components.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import com.carvolf.carvolfbms.app.design.components.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import com.carvolf.carvolfbms.app.design.components.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carvolf.carvolfbms.app.design.components.AppScreen
import com.carvolf.carvolfbms.app.design.components.CheckboxRow
import com.carvolf.carvolfbms.app.design.components.DateField
import com.carvolf.carvolfbms.app.design.components.ErrorState
import com.carvolf.carvolfbms.app.design.components.FieldKind
import com.carvolf.carvolfbms.app.design.components.InlineAlert
import com.carvolf.carvolfbms.app.design.components.KeyValueRow
import com.carvolf.carvolfbms.app.design.components.LoadingState
import com.carvolf.carvolfbms.app.design.components.Option
import com.carvolf.carvolfbms.app.design.components.PageSection
import com.carvolf.carvolfbms.app.design.components.ScreenColumn
import com.carvolf.carvolfbms.app.design.components.ScreenTopBar
import com.carvolf.carvolfbms.app.design.components.SectionCard
import com.carvolf.carvolfbms.app.design.components.SelectField
import com.carvolf.carvolfbms.app.design.theme.Spacing
import com.carvolf.carvolfbms.app.design.theme.Tone
import com.carvolf.carvolfbms.shared.api.CustomerOption
import com.carvolf.carvolfbms.shared.api.InvoiceFormOptions
import com.carvolf.carvolfbms.shared.create.subtotalPaise
import com.carvolf.carvolfbms.shared.format.formatRupees
import org.koin.compose.viewmodel.koinViewModel

/** Create Counter Sale, as the web's: parts or services sold to a customer without a job card. */
@Composable
fun CreateInvoiceScreen(onBack: () -> Unit, viewModel: CreateInvoiceViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val options by viewModel.options.collectAsStateWithLifecycle()
    val loaded = options.data

    AppScreen(
        topBar = { ScreenTopBar("New Counter Sale", onBack = onBack) },
        bottomBar = {
            if (loaded != null) BottomAppBar {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    val fill = Modifier.weight(1f)
                    if (loaded.canIssue) {
                        OutlinedButton(onClick = { viewModel.save(issue = false) }, enabled = !state.saving, modifier = fill) { Text("Save Draft") }
                        SaveButton("Save & Issue", saving = state.saving, onClick = { viewModel.save(issue = true) }, modifier = fill)
                    } else {
                        SaveButton("Save Draft", saving = state.saving, onClick = { viewModel.save(issue = false) }, modifier = fill)
                    }
                }
            }
        },
    ) {
        when {
            loaded == null && options.loading -> LoadingState()
            loaded == null -> ErrorState(options.error ?: "Create Counter Sale couldn't be opened.", onRetry = viewModel::loadOptions)
            else -> Form(state, loaded, viewModel)
        }
    }

    state.saved?.let { message ->
        AlertDialog(
            onDismissRequest = onBack,
            title = { Text("Counter sale saved") },
            text = { Text(message) },
            confirmButton = { Button(onClick = onBack) { Text("Done") } },
        )
    }
}

/** The bar's main action: a spinner in place of [label] while [saving]. */
@Composable
private fun SaveButton(label: String, saving: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(onClick = onClick, enabled = !saving, modifier = modifier) {
        if (saving) CircularProgressIndicator(Modifier.size(ButtonDefaults.IconSize), strokeWidth = 2.dp, color = LocalContentColor.current)
        else Text(label)
    }
}

@Composable
private fun Form(state: InvoiceCreateState, options: InvoiceFormOptions, viewModel: CreateInvoiceViewModel) {
    val errors = state.fieldErrors
    ScreenColumn {
        state.error?.let { InlineAlert(it, tone = Tone.Error) }
        PageSection("Customer") {
            val c = state.customer
            when {
                state.loadingCustomer -> CircularProgressIndicator()
                c != null -> {
                    SectionCard(compact = true) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                                Text(c.name, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                                Text("${c.code} · ${c.phone}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            TextButton(onClick = { viewModel.pick(null) }) { Text("Change") }
                        }
                    }
                    FieldGroup {
                        if (c.vehicles.isNotEmpty()) SelectField(
                            listOf(Option("", "No vehicle")) + c.vehicles.map { Option(it.id, it.label) },
                            state.vehicleId, { v -> viewModel.edit { it.copy(vehicleId = v) } }, label = "Vehicle", error = errors["vehicleId"],
                        )
                        BoundTextField(
                            state.gstin, { v -> viewModel.edit { it.copy(gstin = v) } }, label = "Customer GSTIN", id = c.id, optional = true,
                            kind = FieldKind.Code, error = errors["customerGstin"],
                        )
                    }
                }
                else -> CustomerSearch(state, onQuery = viewModel::search, onPick = viewModel::pick, error = errors["customerId"])
            }
        }
        PageSection("Lines") {
            LinesEditor(
                lines = state.lines,
                services = options.services,
                parts = options.parts,
                errors = state.lineErrors,
                withQuantity = { true },
                onAddService = viewModel::addService,
                onAddPart = viewModel::addPart,
                onAddCharge = viewModel::addCharge,
                onChange = viewModel::change,
                onRemove = viewModel::remove,
                error = errors["lines"],
            )
        }
        PageSection("Billing") {
            FieldGroup {
                SelectField(
                    options.states.map { Option(it.id, it.name) },
                    state.placeOfSupplyId.ifEmpty { null }, { v -> viewModel.edit { it.copy(placeOfSupplyId = v) } },
                    label = "Place of supply", required = true, error = errors["placeOfSupplyStateId"],
                )
                CheckboxRow(state.withGst, { v -> viewModel.edit { it.copy(withGst = v) } }, label = "Charge GST", description = "Without GST every line is charged at 0%.")
                DateField(state.dueDate, { v -> viewModel.edit { it.copy(dueDate = v) } }, label = "Due date", error = errors["dueDate"])
                BoundTextField(state.notes, { v -> viewModel.edit { it.copy(notes = v) } }, label = "Notes", optional = true, lines = 3, error = errors["notes"])
                state.terms?.let { terms ->
                    BoundTextField(terms, { v -> viewModel.edit { it.copy(terms = v) } }, label = "Terms", id = "terms", optional = true, lines = 3, error = errors["terms"])
                }
            }
        }
        subtotalPaise(state.lines)?.takeIf { state.lines.isNotEmpty() }?.let {
            KeyValueRow("Subtotal before GST", formatRupees(it))
        }
        Text("The invoice number is given when it's issued. GST and totals are worked out when you save.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Form fields, [Spacing.field] apart. */
@Composable
private fun FieldGroup(content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.field)) { content() }
}

@Composable
private fun CustomerSearch(state: InvoiceCreateState, onQuery: (String) -> Unit, onPick: (CustomerOption) -> Unit, error: String?) {
    val query = rememberTextFieldState(state.query)
    LaunchedEffect(query) { snapshotFlow { query.text.toString() }.collect(onQuery) }
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        OutlinedTextField(
            state = query,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Name, mobile or customer code") },
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
            trailingIcon = if (query.text.isNotEmpty()) ({
                IconButton(onClick = { query.clearText() }) { Icon(Icons.Outlined.Close, contentDescription = "Clear search") }
            }) else null,
            keyboardOptions = FieldKind.Search.keyboardOptions,
            lineLimits = TextFieldLineLimits.SingleLine,
        )
        if (error != null) Text(error, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        val results = state.results
        when {
            state.searching -> CircularProgressIndicator()
            state.searchError != null -> InlineAlert(state.searchError, tone = Tone.Error)
            results == null -> Text("Type at least two characters.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            results.isEmpty() -> Text("No customer matches. Add the customer on the web, then search again.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            else -> SectionCard(contentPadding = false) {
                results.forEachIndexed { i, c ->
                    if (i > 0) HorizontalDivider()
                    ListItem(
                        headlineContent = { Text(c.name) },
                        supportingContent = { Text("${c.code} · ${c.phone}") },
                        modifier = Modifier.clickable { onPick(c) },
                    )
                }
            }
        }
    }
}
