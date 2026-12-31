package com.carvolf.carvolfbms.app.create

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.carvolf.carvolfbms.app.ghostm.components.GmCheckbox
import com.carvolf.carvolfbms.app.ghostm.components.GmDialog
import com.carvolf.carvolfbms.app.ghostm.components.GmDivider
import com.carvolf.carvolfbms.app.ghostm.components.GmEmptyState
import com.carvolf.carvolfbms.app.ghostm.components.GmErrorState
import com.carvolf.carvolfbms.app.ghostm.components.GmFieldGroup
import com.carvolf.carvolfbms.app.ghostm.components.GmKeyValue
import com.carvolf.carvolfbms.app.ghostm.components.GmListRow
import com.carvolf.carvolfbms.app.ghostm.components.GmListSkeleton
import com.carvolf.carvolfbms.app.ghostm.components.GmLoadingState
import com.carvolf.carvolfbms.app.ghostm.components.GmOption
import com.carvolf.carvolfbms.app.ghostm.components.GmPageColumn
import com.carvolf.carvolfbms.app.ghostm.components.GmSection
import com.carvolf.carvolfbms.app.ghostm.components.GmSelectField
import com.carvolf.carvolfbms.app.ghostm.tokens.GmSpacing
import com.carvolf.carvolfbms.app.ghostm.tokens.GmType
import com.carvolf.carvolfbms.app.ghostm.tokens.Tone
import com.carvolf.carvolfbms.app.ui.formatDateTime
import com.carvolf.carvolfbms.shared.api.EstimateFormOptions
import com.carvolf.carvolfbms.shared.api.EstimateJob
import com.carvolf.carvolfbms.shared.create.LineKind
import com.carvolf.carvolfbms.shared.create.subtotalPaise
import com.carvolf.carvolfbms.shared.format.formatRupees
import org.koin.compose.viewmodel.koinViewModel

private val DISCOUNT_MODES = listOf(GmOption("amount", "₹ Amount"), GmOption("percent", "% Percent"))

/**
 * Create Estimate, as the web's, in a [GmFormSheet]: choose an open job at the branch, then quote its services,
 * parts and charges. Back in the sheet's header returns to the job list.
 */
@Composable
fun CreateEstimateSheet(onDismiss: () -> Unit) {
    CreateSheetScope { EstimateSheet(onDismiss) }
}

@Composable
private fun EstimateSheet(onDismiss: () -> Unit, viewModel: CreateEstimateViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val options by viewModel.options.collectAsStateWithLifecycle()
    val job = state.job
    val loaded = options.data?.takeIf { job != null && it.job.id == job.id }

    GmFormSheet(
        "New Estimate",
        onDismiss = onDismiss,
        unsaved = if (job != null && state.saved == null) "estimate" else null,
        subtitle = job?.let { "${it.jobNumber} · ${it.registrationNo}" },
        onBack = if (job != null) ({ viewModel.pick(null) }) else null,
        actions = if (loaded != null) ({
            val fill = Modifier.weight(1f)
            if (loaded.canSend) {
                GmButton("Save Draft", onClick = { viewModel.save(send = false) }, variant = ButtonVariant.Outline, size = ButtonSize.Large, enabled = !state.saving, modifier = fill)
                GmButton("Save & Send", onClick = { viewModel.save(send = true) }, size = ButtonSize.Large, loading = state.saving, modifier = fill)
            } else {
                GmButton("Save Draft", onClick = { viewModel.save(send = false) }, size = ButtonSize.Large, loading = state.saving, modifier = fill)
            }
        }) else null,
    ) {
        when {
            job == null -> JobPicker(viewModel)
            loaded == null && options.loading -> GmLoadingState()
            loaded == null -> GmErrorState(options.error ?: "This job couldn't be opened.", onRetry = viewModel::loadOptions)
            else -> Form(state, loaded, viewModel)
        }
    }

    state.saved?.let { message ->
        GmDialog("Estimate saved", onDismiss = onDismiss, description = message, buttons = { GmButton("Done", onClick = onDismiss) })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun JobPicker(viewModel: CreateEstimateViewModel) {
    val jobs by viewModel.jobs.collectAsStateWithLifecycle()
    val rows = jobs.data
    PullToRefreshBox(isRefreshing = jobs.refreshing, onRefresh = { viewModel.loadJobs(refreshing = true) }, modifier = Modifier.fillMaxSize()) {
        when {
            rows == null && jobs.loading -> GmListSkeleton()
            rows == null -> GmErrorState(jobs.error ?: "Open jobs couldn't be loaded.", onRetry = { viewModel.loadJobs() })
            rows.isEmpty() -> GmEmptyState("No open jobs at this branch. An estimate is raised for a checked-in vehicle.")
            else -> LazyColumn(Modifier.fillMaxSize()) {
                item { Text("Choose the open job to quote for.", style = GmType.body, color = GmTheme.colors.textMuted, modifier = Modifier.padding(GmSpacing.page)) }
                items(rows, key = { it.id }) { job -> JobRow(job, onClick = { viewModel.pick(job) }) }
            }
        }
    }
}

@Composable
private fun JobRow(job: EstimateJob, onClick: () -> Unit) {
    val has = job.estimate
    GmListRow(
        title = job.registrationNo,
        description = "${job.vehicle} · ${job.customerName}",
        meta = listOfNotNull(job.jobNumber, formatDateTime(job.checkedInAt), has?.let { "Has estimate ${it.number ?: ""}".trim() + ". Change it on the web." }).joinToString(" · "),
        // A job has one estimate; changes to it are made on the web.
        onClick = if (has == null) onClick else null,
    )
    GmDivider()
}

@Composable
private fun Form(state: EstimateCreateState, options: EstimateFormOptions, viewModel: CreateEstimateViewModel) {
    GmPageColumn {
        state.error?.let { GmAlert(it, tone = Tone.Error) }
        GmSection("Lines") {
            LinesEditor(
                lines = state.lines,
                services = options.services,
                parts = options.parts,
                errors = state.lineErrors,
                withQuantity = { it == LineKind.Part },
                trackQuantity = options.trackQuantity,
                brandNotInMaster = options.brandNotInMaster,
                onAddService = viewModel::addService,
                onAddPart = viewModel::addPart,
                onAddCharge = viewModel::addCharge,
                onChange = viewModel::change,
                onRemove = viewModel::remove,
                error = state.fieldErrors["services"],
            )
        }
        GmSection("Discount and GST") {
            GmFieldGroup {
                Row(horizontalArrangement = Arrangement.spacedBy(GmSpacing.control), verticalAlignment = Alignment.Top) {
                    GmSelectField(DISCOUNT_MODES, state.discountMode, { v -> viewModel.edit { it.copy(discountMode = v) } }, label = "Discount", modifier = Modifier.weight(1f))
                    BoundTextField(
                        state.discountValue, { v -> viewModel.edit { it.copy(discountValue = v) } }, label = "Value", optional = true,
                        kind = FieldKind.Decimal, inputTransformation = DecimalOnly, error = state.fieldErrors["discountValue"], modifier = Modifier.weight(1f),
                    )
                }
                GmCheckbox(state.withGst, { v -> viewModel.edit { it.copy(withGst = v) } }, label = "Charge GST", description = "Without GST every line is charged at 0%.")
                BoundTextField(state.notes, { v -> viewModel.edit { it.copy(notes = v) } }, label = "Notes", optional = true, lines = 3, error = state.fieldErrors["notes"])
            }
        }
        subtotalPaise(state.lines)?.takeIf { state.lines.isNotEmpty() }?.let {
            GmKeyValue("Subtotal before discount and GST", formatRupees(it))
        }
        Text("The estimate number, GST and totals are worked out when you save.", style = GmType.caption, color = GmTheme.colors.textMuted)
    }
}
