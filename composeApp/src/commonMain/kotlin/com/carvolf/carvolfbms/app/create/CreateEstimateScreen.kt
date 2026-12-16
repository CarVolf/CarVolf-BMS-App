package com.carvolf.carvolfbms.app.create

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomAppBar
import com.carvolf.carvolfbms.app.design.components.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import com.carvolf.carvolfbms.app.design.components.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carvolf.carvolfbms.app.design.components.AppScreen
import com.carvolf.carvolfbms.app.design.components.CheckboxRow
import com.carvolf.carvolfbms.app.design.components.EmptyState
import com.carvolf.carvolfbms.app.design.components.ErrorState
import com.carvolf.carvolfbms.app.design.components.FieldKind
import com.carvolf.carvolfbms.app.design.components.InlineAlert
import com.carvolf.carvolfbms.app.design.components.KeyValueRow
import com.carvolf.carvolfbms.app.design.components.ListSkeleton
import com.carvolf.carvolfbms.app.design.components.LoadingState
import com.carvolf.carvolfbms.app.design.components.Option
import com.carvolf.carvolfbms.app.design.components.PageSection
import com.carvolf.carvolfbms.app.design.components.ScreenColumn
import com.carvolf.carvolfbms.app.design.components.ScreenTopBar
import com.carvolf.carvolfbms.app.design.components.SelectField
import com.carvolf.carvolfbms.app.design.theme.Spacing
import com.carvolf.carvolfbms.app.design.theme.Tone
import com.carvolf.carvolfbms.app.ui.formatDateTime
import com.carvolf.carvolfbms.shared.api.EstimateFormOptions
import com.carvolf.carvolfbms.shared.api.EstimateJob
import com.carvolf.carvolfbms.shared.create.LineKind
import com.carvolf.carvolfbms.shared.create.subtotalPaise
import com.carvolf.carvolfbms.shared.format.formatRupees
import org.koin.compose.viewmodel.koinViewModel

private val DISCOUNT_MODES = listOf(Option("amount", "₹ Amount"), Option("percent", "% Percent"))

/** Create Estimate, as the web's: choose an open job at the branch, then quote its services, parts and charges. */
@Composable
fun CreateEstimateScreen(onBack: () -> Unit, viewModel: CreateEstimateViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val options by viewModel.options.collectAsStateWithLifecycle()
    val job = state.job
    val loaded = options.data?.takeIf { job != null && it.job.id == job.id }

    AppScreen(
        topBar = {
            ScreenTopBar(
                "New Estimate",
                subtitle = job?.let { "${it.jobNumber} · ${it.registrationNo}" },
                onBack = if (job != null) ({ viewModel.pick(null) }) else onBack,
            )
        },
        bottomBar = {
            if (loaded != null) BottomAppBar {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    val fill = Modifier.weight(1f)
                    if (loaded.canSend) {
                        OutlinedButton(onClick = { viewModel.save(send = false) }, enabled = !state.saving, modifier = fill) { Text("Save Draft") }
                        SaveButton("Save & Send", saving = state.saving, onClick = { viewModel.save(send = true) }, modifier = fill)
                    } else {
                        SaveButton("Save Draft", saving = state.saving, onClick = { viewModel.save(send = false) }, modifier = fill)
                    }
                }
            }
        },
    ) {
        when {
            job == null -> JobPicker(viewModel)
            loaded == null && options.loading -> LoadingState()
            loaded == null -> ErrorState(options.error ?: "This job couldn't be opened.", onRetry = viewModel::loadOptions)
            else -> Form(state, loaded, viewModel)
        }
    }

    state.saved?.let { message ->
        AlertDialog(
            onDismissRequest = onBack,
            title = { Text("Estimate saved") },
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun JobPicker(viewModel: CreateEstimateViewModel) {
    val jobs by viewModel.jobs.collectAsStateWithLifecycle()
    val rows = jobs.data
    PullToRefreshBox(isRefreshing = jobs.refreshing, onRefresh = { viewModel.loadJobs(refreshing = true) }, modifier = Modifier.fillMaxSize()) {
        when {
            rows == null && jobs.loading -> ListSkeleton()
            rows == null -> ErrorState(jobs.error ?: "Open jobs couldn't be loaded.", onRetry = { viewModel.loadJobs() })
            rows.isEmpty() -> EmptyState("No open jobs at this branch. An estimate is raised for a checked-in vehicle.")
            else -> LazyColumn(Modifier.fillMaxSize()) {
                item { Text("Choose the open job to quote for.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(Spacing.screen)) }
                items(rows, key = { it.id }) { job -> JobRow(job, onClick = { viewModel.pick(job) }) }
            }
        }
    }
}

@Composable
private fun JobRow(job: EstimateJob, onClick: () -> Unit) {
    val has = job.estimate
    val meta = listOfNotNull(job.jobNumber, formatDateTime(job.checkedInAt), has?.let { "Has estimate ${it.number ?: ""}".trim() + ". Change it on the web." }).joinToString(" · ")
    ListItem(
        headlineContent = { Text(job.registrationNo) },
        supportingContent = {
            Column {
                Text("${job.vehicle} · ${job.customerName}")
                Text(meta, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
            }
        },
        // A job has one estimate; changes to it are made on the web.
        modifier = if (has == null) Modifier.clickable(onClick = onClick) else Modifier,
    )
    HorizontalDivider()
}

@Composable
private fun Form(state: EstimateCreateState, options: EstimateFormOptions, viewModel: CreateEstimateViewModel) {
    ScreenColumn {
        state.error?.let { InlineAlert(it, tone = Tone.Error) }
        PageSection("Lines") {
            LinesEditor(
                lines = state.lines,
                services = options.services,
                parts = options.parts,
                errors = state.lineErrors,
                withQuantity = { it == LineKind.Part },
                onAddService = viewModel::addService,
                onAddPart = viewModel::addPart,
                onAddCharge = viewModel::addCharge,
                onChange = viewModel::change,
                onRemove = viewModel::remove,
                error = state.fieldErrors["services"],
            )
        }
        PageSection("Discount and GST") {
            FieldGroup {
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalAlignment = Alignment.Top) {
                    SelectField(DISCOUNT_MODES, state.discountMode, { v -> viewModel.edit { it.copy(discountMode = v) } }, label = "Discount", modifier = Modifier.weight(1f))
                    BoundTextField(
                        state.discountValue, { v -> viewModel.edit { it.copy(discountValue = v) } }, label = "Value", optional = true,
                        kind = FieldKind.Decimal, inputTransformation = DecimalOnly, error = state.fieldErrors["discountValue"], modifier = Modifier.weight(1f),
                    )
                }
                CheckboxRow(state.withGst, { v -> viewModel.edit { it.copy(withGst = v) } }, label = "Charge GST", description = "Without GST every line is charged at 0%.")
                BoundTextField(state.notes, { v -> viewModel.edit { it.copy(notes = v) } }, label = "Notes", optional = true, lines = 3, error = state.fieldErrors["notes"])
            }
        }
        subtotalPaise(state.lines)?.takeIf { state.lines.isNotEmpty() }?.let {
            KeyValueRow("Subtotal before discount and GST", formatRupees(it))
        }
        Text("The estimate number, GST and totals are worked out when you save.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Form fields, [Spacing.field] apart. */
@Composable
private fun FieldGroup(content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.field)) { content() }
}
