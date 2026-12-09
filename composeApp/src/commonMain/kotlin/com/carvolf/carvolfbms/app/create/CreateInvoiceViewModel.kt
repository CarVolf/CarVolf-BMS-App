package com.carvolf.carvolfbms.app.create

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carvolf.carvolfbms.app.ui.Loader
import com.carvolf.carvolfbms.shared.api.ApiClient
import com.carvolf.carvolfbms.shared.api.ApiException
import com.carvolf.carvolfbms.shared.api.BillingCustomer
import com.carvolf.carvolfbms.shared.api.CataloguePart
import com.carvolf.carvolfbms.shared.api.CatalogueService
import com.carvolf.carvolfbms.shared.api.CreateInvoiceBody
import com.carvolf.carvolfbms.shared.api.CustomerOption
import com.carvolf.carvolfbms.shared.api.InvoiceFormOptions
import com.carvolf.carvolfbms.shared.create.DraftLine
import com.carvolf.carvolfbms.shared.create.InvoiceLines
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

data class InvoiceCreateState(
    val query: String = "",
    val results: List<CustomerOption>? = null,
    val searching: Boolean = false,
    val searchError: String? = null,
    val customer: BillingCustomer? = null,
    val loadingCustomer: Boolean = false,
    val vehicleId: String = "",
    val gstin: String = "",
    val placeOfSupplyId: String = "",
    val withGst: Boolean = true,
    val lines: List<DraftLine> = emptyList(),
    val dueDate: LocalDate? = null,
    val notes: String = "",
    /** Null until the options arrive, then the garage's default terms. */
    val terms: String? = null,
    val saving: Boolean = false,
    val error: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
    val lineErrors: Map<Long, String> = emptyMap(),
    val saved: String? = null,
)

/** Create Counter Sale: parts or services sold without a job card, to a customer (invoices, create). */
class CreateInvoiceViewModel(private val api: ApiClient) : ViewModel() {
    private val _state = MutableStateFlow(InvoiceCreateState())
    val state: StateFlow<InvoiceCreateState> = _state
    private val optionsLoader = Loader<InvoiceFormOptions>(viewModelScope)
    val options = optionsLoader.state
    private val keys = LineKeys()
    private var search: Job? = null

    init {
        loadOptions()
    }

    fun loadOptions() = optionsLoader.load {
        api.invoiceFormOptions().also { o ->
            _state.update { s ->
                s.copy(
                    terms = s.terms ?: o.terms,
                    placeOfSupplyId = s.placeOfSupplyId.ifEmpty { o.sellerStateId.orEmpty() },
                )
            }
        }
    }

    fun search(query: String) {
        _state.update { it.copy(query = query) }
        search?.cancel()
        if (query.trim().length < 2) {
            _state.update { it.copy(results = null, searching = false, searchError = null) }
            return
        }
        search = viewModelScope.launch {
            delay(300)
            _state.update { it.copy(searching = true, searchError = null) }
            try {
                val found = api.searchBillingCustomers(query.trim())
                _state.update { it.copy(results = found, searching = false) }
            } catch (e: ApiException) {
                _state.update { it.copy(searching = false, searchError = e.message) }
            }
        }
    }

    /** Reads the customer's GSTIN, state and vehicles; their state becomes the place of supply when they have one. */
    fun pick(option: CustomerOption?) {
        if (option == null) {
            _state.update { it.copy(customer = null, vehicleId = "", gstin = "") }
            return
        }
        _state.update { it.copy(loadingCustomer = true, error = null) }
        viewModelScope.launch {
            try {
                val c = api.billingCustomer(option.id)
                _state.update {
                    it.copy(
                        customer = c, loadingCustomer = false, vehicleId = c.vehicles.singleOrNull()?.id.orEmpty(), gstin = c.gstin.orEmpty(),
                        placeOfSupplyId = c.stateId ?: it.placeOfSupplyId, fieldErrors = it.fieldErrors - "customerId",
                    )
                }
            } catch (e: ApiException) {
                _state.update { it.copy(loadingCustomer = false, error = e.message) }
            }
        }
    }

    fun addService(service: CatalogueService?) = _state.update { it.copy(lines = keys.service(it.lines, service), error = null) }
    fun addPart(part: CataloguePart?) = _state.update { it.copy(lines = keys.part(it.lines, part), error = null) }
    fun addCharge() = _state.update { it.copy(lines = keys.charge(it.lines), error = null) }
    fun change(line: DraftLine) = _state.update { it.copy(lines = it.lines.replace(line), lineErrors = it.lineErrors - line.key) }
    fun remove(key: Long) = _state.update { it.copy(lines = it.lines.without(key), lineErrors = it.lineErrors - key) }
    fun edit(change: (InvoiceCreateState) -> InvoiceCreateState) = _state.update(change)

    /** [issue]: Save and Issue, which needs invoices edit; otherwise a draft to issue later. */
    fun save(issue: Boolean) {
        val s = _state.value
        if (s.saving) return
        val customer = s.customer
        if (customer == null) {
            _state.update { it.copy(error = "Choose the customer first.", fieldErrors = mapOf("customerId" to "Find the customer by name, mobile or code.")) }
            return
        }
        val lines = InvoiceLines(s.lines)
        _state.update { it.copy(saving = true, error = null, fieldErrors = emptyMap(), lineErrors = emptyMap()) }
        viewModelScope.launch {
            try {
                val saved = api.createInvoice(
                    CreateInvoiceBody(
                        customerId = customer.id,
                        vehicleId = s.vehicleId,
                        customerGstin = s.gstin.trim(),
                        placeOfSupplyStateId = s.placeOfSupplyId,
                        withGst = s.withGst,
                        lines = lines.lines,
                        dueDate = s.dueDate?.toString().orEmpty(),
                        notes = s.notes,
                        terms = s.terms.orEmpty(),
                        intent = if (issue) "issue" else "draft",
                    ),
                )
                _state.update { it.copy(saving = false, saved = saved.message ?: "Saved.") }
            } catch (e: ApiException) {
                _state.update {
                    it.copy(
                        saving = false,
                        error = e.message,
                        fieldErrors = e.fieldErrors.mapValues { (_, v) -> v.first() },
                        lineErrors = lines.lineErrors(e.fieldErrors),
                    )
                }
            }
        }
    }
}
