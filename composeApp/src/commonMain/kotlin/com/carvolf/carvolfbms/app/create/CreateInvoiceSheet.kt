package com.carvolf.carvolfbms.app.create

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carvolf.carvolfbms.app.ghostm.GmTheme
import com.carvolf.carvolfbms.app.ghostm.components.ButtonSize
import com.carvolf.carvolfbms.app.ghostm.components.ButtonVariant
import com.carvolf.carvolfbms.app.ghostm.components.FieldKind
import com.carvolf.carvolfbms.app.ghostm.components.GmAlert
import com.carvolf.carvolfbms.app.ghostm.components.GmButton
import com.carvolf.carvolfbms.app.ghostm.components.GmFormSheet
import com.carvolf.carvolfbms.app.ghostm.components.GmCard
import com.carvolf.carvolfbms.app.ghostm.components.GmCheckbox
import com.carvolf.carvolfbms.app.ghostm.components.GmDateField
import com.carvolf.carvolfbms.app.ghostm.components.GmDialog
import com.carvolf.carvolfbms.app.ghostm.components.GmDivider
import com.carvolf.carvolfbms.app.ghostm.components.GmErrorState
import com.carvolf.carvolfbms.app.ghostm.components.GmFieldGroup
import com.carvolf.carvolfbms.app.ghostm.components.GmKeyValue
import com.carvolf.carvolfbms.app.ghostm.components.GmListRow
import com.carvolf.carvolfbms.app.ghostm.components.GmLoadingState
import com.carvolf.carvolfbms.app.ghostm.components.GmOption
import com.carvolf.carvolfbms.app.ghostm.components.GmPageColumn
import com.carvolf.carvolfbms.app.ghostm.components.GmSearchField
import com.carvolf.carvolfbms.app.ghostm.components.GmSection
import com.carvolf.carvolfbms.app.ghostm.components.GmSelectField
import com.carvolf.carvolfbms.app.ghostm.components.GmSpinner
import com.carvolf.carvolfbms.app.ghostm.tokens.GmSpacing
import com.carvolf.carvolfbms.app.ghostm.tokens.GmType
import com.carvolf.carvolfbms.app.ghostm.tokens.Tone
import com.carvolf.carvolfbms.shared.api.CustomerOption
import com.carvolf.carvolfbms.shared.api.InvoiceFormOptions
import com.carvolf.carvolfbms.shared.create.subtotalPaise
import com.carvolf.carvolfbms.shared.format.formatRupees
import org.koin.compose.viewmodel.koinViewModel

/** Create Counter Sale, as the web's, in a [GmFormSheet]: parts or services sold to a customer without a job card. */
@Composable
fun CreateInvoiceSheet(onDismiss: () -> Unit) {
    CreateSheetScope { InvoiceSheet(onDismiss) }
}

@Composable
private fun InvoiceSheet(onDismiss: () -> Unit, viewModel: CreateInvoiceViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val options by viewModel.options.collectAsStateWithLifecycle()
    val loaded = options.data

    GmFormSheet(
        "New Counter Sale",
        onDismiss = onDismiss,
        unsaved = if ((state.customer != null || state.lines.isNotEmpty()) && state.saved == null) "counter sale" else null,
        actions = if (loaded != null) ({
            val fill = Modifier.weight(1f)
            if (loaded.canIssue) {
                GmButton("Save Draft", onClick = { viewModel.save(issue = false) }, variant = ButtonVariant.Outline, size = ButtonSize.Large, enabled = !state.saving, modifier = fill)
                GmButton("Save & Issue", onClick = { viewModel.save(issue = true) }, size = ButtonSize.Large, loading = state.saving, modifier = fill)
            } else {
                GmButton("Save Draft", onClick = { viewModel.save(issue = false) }, size = ButtonSize.Large, loading = state.saving, modifier = fill)
            }
        }) else null,
    ) {
        when {
            loaded == null && options.loading -> GmLoadingState()
            loaded == null -> GmErrorState(options.error ?: "Create Counter Sale couldn't be opened.", onRetry = viewModel::loadOptions)
            else -> Form(state, loaded, viewModel)
        }
    }

    state.saved?.let { message ->
        GmDialog("Counter sale saved", onDismiss = onDismiss, description = message, buttons = { GmButton("Done", onClick = onDismiss) })
    }
}

@Composable
private fun Form(state: InvoiceCreateState, options: InvoiceFormOptions, viewModel: CreateInvoiceViewModel) {
    val errors = state.fieldErrors
    GmPageColumn {
        state.error?.let { GmAlert(it, tone = Tone.Error) }
        GmSection("Customer") {
            val c = state.customer
            when {
                state.loadingCustomer -> GmSpinner()
                c != null -> {
                    GmCard(compact = true) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.md)) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(GmSpacing.xs)) {
                                Text(c.name, style = GmType.bodyLarge, color = GmTheme.colors.textPrimary)
                                Text("${c.code} · ${c.phone}", style = GmType.body, color = GmTheme.colors.textMuted)
                            }
                            GmButton("Change", onClick = { viewModel.pick(null) }, variant = ButtonVariant.Ghost)
                        }
                    }
                    GmFieldGroup {
                        if (c.vehicles.isNotEmpty()) GmSelectField(
                            listOf(GmOption("", "No vehicle")) + c.vehicles.map { GmOption(it.id, it.label) },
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
        GmSection("Lines") {
            LinesEditor(
                lines = state.lines,
                services = options.services,
                parts = options.parts,
                forVehicle = false,
                errors = state.lineErrors,
                withQuantity = { true },
                trackQuantity = options.trackQuantity,
                onAddService = viewModel::addService,
                onAddPart = viewModel::addPart,
                onAddCharge = viewModel::addCharge,
                onChange = viewModel::change,
                onRemove = viewModel::remove,
                error = errors["lines"],
            )
        }
        GmSection("Billing") {
            GmFieldGroup {
                GmSelectField(
                    options.states.map { GmOption(it.id, it.name) },
                    state.placeOfSupplyId.ifEmpty { null }, { v -> viewModel.edit { it.copy(placeOfSupplyId = v) } },
                    label = "Place of supply", required = true, error = errors["placeOfSupplyStateId"],
                )
                GmCheckbox(state.withGst, { v -> viewModel.edit { it.copy(withGst = v) } }, label = "Charge GST", description = "Without GST every line is charged at 0%.")
                GmDateField(state.dueDate, { v -> viewModel.edit { it.copy(dueDate = v) } }, label = "Due date", error = errors["dueDate"])
                BoundTextField(state.notes, { v -> viewModel.edit { it.copy(notes = v) } }, label = "Notes", optional = true, lines = 3, error = errors["notes"])
                state.terms?.let { terms ->
                    BoundTextField(terms, { v -> viewModel.edit { it.copy(terms = v) } }, label = "Terms", id = "terms", optional = true, lines = 3, error = errors["terms"])
                }
            }
        }
        subtotalPaise(state.lines)?.takeIf { state.lines.isNotEmpty() }?.let {
            GmKeyValue("Subtotal before GST", formatRupees(it))
        }
        Text("The invoice number is given when it's issued. GST and totals are worked out when you save.", style = GmType.caption, color = GmTheme.colors.textMuted)
    }
}

@Composable
private fun CustomerSearch(state: InvoiceCreateState, onQuery: (String) -> Unit, onPick: (CustomerOption) -> Unit, error: String?) {
    val query = rememberTextFieldState(state.query)
    LaunchedEffect(query) { snapshotFlow { query.text.toString() }.collect(onQuery) }
    Column(verticalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
        GmSearchField(query, placeholder = "Name, mobile or customer code")
        if (error != null) Text(error, style = GmType.caption, color = GmTheme.colors.errorText)
        val results = state.results
        when {
            state.searching -> GmSpinner()
            state.searchError != null -> GmAlert(state.searchError, tone = Tone.Error)
            results == null -> Text("Type at least two characters.", style = GmType.caption, color = GmTheme.colors.textMuted)
            results.isEmpty() -> Text("No customer matches. Add the customer on the web, then search again.", style = GmType.body, color = GmTheme.colors.textMuted)
            else -> GmCard(contentPadding = false) {
                results.forEachIndexed { i, c ->
                    if (i > 0) GmDivider()
                    GmListRow(title = c.name, description = "${c.code} · ${c.phone}", onClick = { onPick(c) })
                }
            }
        }
    }
}
