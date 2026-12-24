package com.carvolf.carvolfbms.app.services

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.carvolf.carvolfbms.app.create.BoundTextField
import com.carvolf.carvolfbms.app.create.CreateSheetScope
import com.carvolf.carvolfbms.app.create.DecimalOnly
import com.carvolf.carvolfbms.app.ghostm.GmIcons
import com.carvolf.carvolfbms.app.ghostm.GmTheme
import com.carvolf.carvolfbms.app.ghostm.components.ButtonSize
import com.carvolf.carvolfbms.app.ghostm.components.ButtonVariant
import com.carvolf.carvolfbms.app.ghostm.components.DigitsOnly
import com.carvolf.carvolfbms.app.ghostm.components.FieldKind
import com.carvolf.carvolfbms.app.ghostm.components.GmAlert
import com.carvolf.carvolfbms.app.ghostm.components.GmButton
import com.carvolf.carvolfbms.app.ghostm.components.GmCard
import com.carvolf.carvolfbms.app.ghostm.components.GmErrorState
import com.carvolf.carvolfbms.app.ghostm.components.GmFieldGroup
import com.carvolf.carvolfbms.app.ghostm.components.GmFormSheet
import com.carvolf.carvolfbms.app.ghostm.components.GmIconButton
import com.carvolf.carvolfbms.app.ghostm.components.GmLoadingState
import com.carvolf.carvolfbms.app.ghostm.components.GmOption
import com.carvolf.carvolfbms.app.ghostm.components.GmPageColumn
import com.carvolf.carvolfbms.app.ghostm.components.GmSearchSelectField
import com.carvolf.carvolfbms.app.ghostm.components.GmSection
import com.carvolf.carvolfbms.app.ghostm.components.GmSelectField
import com.carvolf.carvolfbms.app.ghostm.tokens.GmSpacing
import com.carvolf.carvolfbms.app.ghostm.tokens.GmType
import com.carvolf.carvolfbms.app.ghostm.tokens.Tone
import com.carvolf.carvolfbms.app.ui.Loader
import com.carvolf.carvolfbms.app.ui.formatDuration
import com.carvolf.carvolfbms.shared.api.ApiClient
import com.carvolf.carvolfbms.shared.api.ApiException
import com.carvolf.carvolfbms.shared.api.GarageService
import com.carvolf.carvolfbms.shared.api.ServiceFormOptions
import com.carvolf.carvolfbms.shared.create.ServiceForm
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

data class EditServiceState(
    val form: ServiceForm,
    val saving: Boolean = false,
    val error: String? = null,
    /** By the server's field names; a part's by its place in the list ("parts.1.quantity"). */
    val fieldErrors: Map<String, String> = emptyMap(),
    /** The server's message once saved. */
    val saved: String? = null,
)

/** Add Service, or Edit Service when [service] is given. */
class EditServiceViewModel(private val service: GarageService?, private val api: ApiClient) : ViewModel() {
    val before = service?.let(ServiceForm::of) ?: ServiceForm()
    private val _state = MutableStateFlow(EditServiceState(before))
    val state: StateFlow<EditServiceState> = _state
    private val loader = Loader<ServiceFormOptions>(viewModelScope)
    val options = loader.state

    init {
        load()
    }

    fun load() = loader.load { api.serviceFormOptions() }

    /** [clears]: the errors this change answers, by the start of their field name. */
    fun edit(clears: String, change: (ServiceForm) -> ServiceForm) =
        _state.update { s ->
            val left = s.fieldErrors.filterKeys { !it.startsWith(clears) }
            // The banner goes with the last field it points at; a refusal without fields stays until the next save.
            s.copy(form = change(s.form), fieldErrors = left, error = s.error.takeIf { left.isNotEmpty() || s.fieldErrors.isEmpty() })
        }

    /** Safe to press again after a dropped connection: a second copy is refused, because names are unique. */
    fun save() {
        val s = _state.value
        if (s.saving || loader.state.value.data == null) return
        val problems = s.form.errors()
        if (problems.isNotEmpty()) {
            _state.value = s.copy(error = "Check the highlighted fields.", fieldErrors = problems)
            return
        }
        _state.value = s.copy(saving = true, error = null, fieldErrors = emptyMap())
        viewModelScope.launch {
            try {
                val answer = api.saveService(service?.id, s.form.toBody())
                _state.update { it.copy(saving = false, saved = answer.message ?: "${s.form.name.trim()} saved.") }
            } catch (e: ApiException) {
                _state.update { it.copy(saving = false, error = e.message, fieldErrors = e.fieldErrors.mapValues { (_, v) -> v.first() }) }
            }
        }
    }
}

/** Add or Edit Service over the list. [onSaved] gets the server's message. */
@Composable
fun EditServiceSheet(service: GarageService?, categories: List<String>, onDismiss: () -> Unit, onSaved: (String) -> Unit) {
    CreateSheetScope { Sheet(service, categories, onDismiss, onSaved) }
}

@Composable
private fun Sheet(
    service: GarageService?,
    categories: List<String>,
    onDismiss: () -> Unit,
    onSaved: (String) -> Unit,
    viewModel: EditServiceViewModel = koinViewModel { parametersOf(service) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val options by viewModel.options.collectAsStateWithLifecycle()
    LaunchedEffect(state.saved) { state.saved?.let(onSaved) }
    val lists = options.data
    val changed = state.form != viewModel.before
    GmFormSheet(
        if (service == null) "Add Service" else "Edit Service",
        onDismiss = onDismiss,
        subtitle = service?.name,
        unsaved = if (changed) (if (service == null) "service" else "edit") else null,
        actions = if (lists == null) null else ({
            GmButton(
                if (service == null) "Add Service" else "Save Service", onClick = viewModel::save, size = ButtonSize.Large,
                loading = state.saving, enabled = service == null || changed, modifier = Modifier.weight(1f),
            )
        }),
    ) {
        when {
            lists != null -> GmPageColumn {
                state.error?.let { GmAlert(it, tone = Tone.Error) }
                Details(state, categories, lists.gstRates, viewModel::edit)
                Parts(state, lists, viewModel::edit)
                if (service != null) Text("Job cards, estimates and invoices already made keep their price.", style = GmType.caption, color = GmTheme.colors.textMuted)
            }
            options.loading -> GmLoadingState()
            else -> GmErrorState(options.error ?: "The form couldn't be opened.", onRetry = viewModel::load)
        }
    }
}

/** What the Category field picks: Other Services, one in use, or typing a new one. */
private sealed interface CategoryChoice {
    data object New : CategoryChoice
    data class Named(val name: String) : CategoryChoice
}

private val TIME_UNITS = listOf(GmOption(ServiceForm.MINUTES, "Minutes"), GmOption(ServiceForm.HOURS, "Hours"))

@Composable
private fun Details(state: EditServiceState, categories: List<String>, gstRates: List<Int>, edit: (String, (ServiceForm) -> ServiceForm) -> Unit) {
    val f = state.form
    val errors = state.fieldErrors
    GmFieldGroup {
        BoundTextField(f.name, { v -> edit("name") { it.copy(name = v) } }, label = "Service Name", id = "name", required = true, placeholder = "Brake Pad Replacement, Front", error = errors["name"])
        GmSearchSelectField<CategoryChoice>(
            options = buildList {
                add(GmOption(CategoryChoice.New, "New Category…"))
                add(GmOption(CategoryChoice.Named(""), NO_CATEGORY))
                categories.forEach { add(GmOption(CategoryChoice.Named(it), it)) }
            },
            selected = if (f.newCategory) CategoryChoice.New else CategoryChoice.Named(f.category),
            onSelect = { c ->
                edit("category") {
                    when (c) {
                        CategoryChoice.New -> it.copy(newCategory = true, category = "")
                        is CategoryChoice.Named -> it.copy(newCategory = false, category = c.name)
                    }
                }
            },
            label = "Category", searchPlaceholder = "Search categories", error = if (f.newCategory) null else errors["category"],
        )
        if (f.newCategory) BoundTextField(f.category, { v -> edit("category") { it.copy(category = v) } }, label = "New Category", id = "new-category", required = true, placeholder = "Mechanical", error = errors["category"])
        Row(horizontalArrangement = Arrangement.spacedBy(GmSpacing.control), verticalAlignment = Alignment.Top) {
            BoundTextField(
                f.price, { v -> edit("price") { it.copy(price = v) } }, label = "Price", id = "price", kind = FieldKind.Decimal, inputTransformation = DecimalOnly,
                prefix = "₹", required = true, placeholder = "1499", helper = "Before GST", error = errors["price"], modifier = Modifier.weight(1f),
            )
            GmSelectField(gstRates.map { GmOption(it.toString(), "${it / 100}%") }, f.taxRate, { v -> edit("taxRate") { it.copy(taxRate = v) } }, label = "GST Rate", required = true, error = errors["taxRate"], modifier = Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(GmSpacing.control), verticalAlignment = Alignment.Top) {
            // "1.5 hours" and "90 minutes" say how long that is; "2 hours" needs no help.
            val total = f.totalMinutes
            val spelledOut = total != null && total >= 60 && !(f.timeUnit == ServiceForm.HOURS && total % 60 == 0)
            BoundTextField(
                f.minutes, { v -> edit("minutes") { it.copy(minutes = v) } }, label = "Time", id = "minutes", kind = FieldKind.Decimal, inputTransformation = DecimalOnly,
                required = true, placeholder = if (f.timeUnit == ServiceForm.HOURS) "1.5" else "45", helper = if (spelledOut) "= ${formatDuration(total)}" else null,
                error = errors["minutes"], modifier = Modifier.weight(1f),
            )
            GmSelectField(TIME_UNITS, f.timeUnit, { v -> edit("minutes") { it.copy(timeUnit = v) } }, label = "Unit", modifier = Modifier.weight(1f))
        }
        BoundTextField(
            f.sacCode, { v -> edit("sacCode") { it.copy(sacCode = v) } }, label = "SAC", id = "sac", kind = FieldKind.Number, inputTransformation = DigitsOnly(8),
            optional = true, placeholder = "9987", error = errors["sacCode"],
        )
    }
}

@Composable
private fun Parts(state: EditServiceState, lists: ServiceFormOptions, edit: (String, (ServiceForm) -> ServiceForm) -> Unit) {
    val f = state.form
    val units = lists.parts.associate { it.id to it.unit }
    val offered = lists.parts.map { GmOption(it.id, it.name, description = "${it.partNumber} · ${it.unit}") }
    GmSection("Parts for This Service", description = "Added with the service on a job card, at their selling price. Any of them can be left out or removed there.") {
        f.parts.forEachIndexed { i, p ->
            GmCard(compact = true, title = "Part ${i + 1}", headerAction = {
                // Errors are by place in the list, so removing a row clears them all.
                GmIconButton(GmIcons.Trash, "Remove part ${i + 1}", onClick = { edit("parts") { it.withoutPart(p.key) } }, size = ButtonSize.Small)
            }) {
                GmFieldGroup {
                    GmSearchSelectField(
                        offered, p.partId, { id -> edit("parts.$i.partId") { it.editPart(p.key) { d -> d.copy(partId = id) } } }, label = "Part", required = true,
                        searchPlaceholder = "Part no. or name", emptyText = "No part matches. Add it in Inventory first.", error = state.fieldErrors["parts.$i.partId"],
                    )
                    BoundTextField(
                        p.quantity, { v -> edit("parts.$i.quantity") { it.editPart(p.key) { d -> d.copy(quantity = v) } } }, label = "Quantity", id = "q-${p.key}", required = true,
                        kind = FieldKind.Decimal, inputTransformation = DecimalOnly, suffix = p.partId?.let(units::get), error = state.fieldErrors["parts.$i.quantity"],
                    )
                }
            }
        }
        state.fieldErrors["parts"]?.let { Text(it, style = GmType.caption, color = GmTheme.colors.errorText) }
        GmButton("Add Part", onClick = { edit("parts") { it.withPart() } }, variant = ButtonVariant.Outline, leadingIcon = GmIcons.Plus, enabled = lists.parts.isNotEmpty() && f.parts.size < ServiceForm.MAX_PARTS)
        if (lists.parts.isEmpty()) Text("Add parts in Inventory first.", style = GmType.caption, color = GmTheme.colors.textMuted)
    }
}
