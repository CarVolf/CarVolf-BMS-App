package com.carvolf.garage.app.jobs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carvolf.garage.app.ui.ArrowLeft
import com.carvolf.garage.app.ui.PartTag
import com.carvolf.garage.app.ui.WorkOrderTag
import com.carvolf.garage.app.ui.formatDateTime
import com.carvolf.garage.app.ui.formatNumber
import com.carvolf.garage.app.ui.formatQuantity
import com.carvolf.garage.shared.api.JobCardDetail
import com.carvolf.garage.shared.api.JobCardStep
import com.carvolf.garage.shared.api.JobTask
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobCardScreen(id: String, onBack: () -> Unit, viewModel: JobCardViewModel = koinViewModel(key = id) { parametersOf(id) }) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(viewModel) { viewModel.messages.collect { snackbar.showSnackbar(it) } }
    var confirmComplete by remember { mutableStateOf(false) }
    val detail = state.detail

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(detail?.number ?: "Job Card", fontFamily = FontFamily.Monospace) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(ArrowLeft, contentDescription = "Back") } },
            )
        },
        bottomBar = { if (detail != null) StepBar(detail, busy = state.busy, onStep = viewModel::step, onComplete = { confirmComplete = true }) },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when {
                detail == null && state.loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                detail == null -> Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(state.error ?: "This job card couldn't be opened.", style = MaterialTheme.typography.bodyMedium)
                    TextButton(onClick = viewModel::load) { Text("Try Again") }
                }
                else -> Details(detail, busy = state.busy, onTask = viewModel::setTask)
            }
        }
    }

    if (confirmComplete && detail != null) {
        AlertDialog(
            onDismissRequest = { confirmComplete = false },
            title = { Text(if (detail.qc) "Send ${detail.number} to QC?" else "Complete ${detail.number}?") },
            text = {
                Text(
                    if (detail.qc) "Reserved parts are issued from stock and the Job Card waits for the QC inspector. Services and parts can't be changed after this."
                    else "Reserved parts are issued from stock, the Job Card is completed and locked, and its invoice is drafted. Services and parts can't be changed after this.",
                )
            },
            confirmButton = {
                Button(onClick = { confirmComplete = false; viewModel.step(JobCardStep.Complete) }, shape = MaterialTheme.shapes.small) { Text("Work Complete") }
            },
            dismissButton = { TextButton(onClick = { confirmComplete = false }) { Text("Not Yet") } },
        )
    }
}

@Composable
private fun StepBar(d: JobCardDetail, busy: Boolean, onStep: (JobCardStep) -> Unit, onComplete: () -> Unit) {
    val a = d.actions
    if (!a.start && !a.pause && !a.resume && !a.complete) return
    Surface(color = MaterialTheme.colorScheme.surface) {
        Column {
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            Row(Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                val large = Modifier.weight(1f).height(48.dp)
                if (a.pause) OutlinedButton(onClick = { onStep(JobCardStep.Pause) }, enabled = !busy, modifier = large, shape = MaterialTheme.shapes.small) { Text("Pause") }
                if (a.resume) OutlinedButton(onClick = { onStep(JobCardStep.Resume) }, enabled = !busy, modifier = large, shape = MaterialTheme.shapes.small) { Text("Resume") }
                if (a.start) Button(onClick = { onStep(JobCardStep.Start) }, enabled = !busy, modifier = large, shape = MaterialTheme.shapes.small) { Text("Start Work") }
                if (a.complete) Button(onClick = onComplete, enabled = !busy, modifier = large, shape = MaterialTheme.shapes.small) { Text("Work Complete") }
                if (busy) CircularProgressIndicator(Modifier.size(24.dp).align(Alignment.CenterVertically), strokeWidth = 2.dp)
            }
        }
    }
}

@Composable
private fun Details(d: JobCardDetail, busy: Boolean, onTask: (String, String) -> Unit) {
    val phone = LocalUriHandler.current
    LazyColumn(Modifier.fillMaxSize(), contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(d.vehicle.registrationNo, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Medium, style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.weight(1f))
                    WorkOrderTag(d.status)
                }
                Text(
                    listOfNotNull("${d.vehicle.make} ${d.vehicle.model}", d.vehicle.variant, d.vehicle.fuelType?.replaceFirstChar { it.uppercase() }, d.vehicle.colour, d.vehicle.year?.toString()).joinToString(" · "),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        section("Job") {
            Field("Job ID", d.job.jobNumber, mono = true)
            Field("Customer", d.customer.name)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Field("Phone", d.customer.phone, mono = true, modifier = Modifier.weight(1f))
                TextButton(onClick = { phone.openUri("tel:${d.customer.phone}") }) { Text("Call") }
            }
            d.job.odometerIn?.let { Field("Odometer In", "${formatNumber(it)} km") }
            formatDateTime(d.job.checkedInAt)?.let { Field("Checked In", it) }
            formatDateTime(d.expectedDeliveryAt)?.let { Field("Expected Delivery", it) }
            Field("Engineer", d.engineer ?: "Not assigned")
            d.bay?.let { Field("Bay", it) }
            d.job.advisor?.let { Field("Service Advisor", it) }
        }
        d.job.complaint?.takeIf { it.isNotBlank() }?.let { complaint -> section("Customer Complaint") { Text(complaint, style = MaterialTheme.typography.bodyMedium) } }
        d.instructions?.takeIf { it.isNotBlank() }?.let { text -> section("Instructions") { Text(text, style = MaterialTheme.typography.bodyMedium) } }

        section("Requested Service") {
            if (d.tasks.isEmpty()) Text("No requested service on this job card.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            d.tasks.forEach { TaskRow(it, enabled = d.actions.updateTasks && !busy, onTask) }
        }
        if (d.lines.isNotEmpty()) section("Services and Parts") {
            d.lines.forEach { line ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text(line.description, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            listOfNotNull(line.partNumber, "${formatQuantity(line.quantity)} ${line.unit}").joinToString(" · "),
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = if (line.partNumber != null) FontFamily.Monospace else null,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    line.availability?.let { PartTag(it) }
                }
            }
        }
        if (d.inspectionPoints.isNotEmpty()) section("Inspection Points") {
            d.inspectionPoints.forEach { p ->
                Column {
                    Text(listOfNotNull(p.title, p.result?.replaceFirstChar { it.uppercase() }).joinToString(" · "), style = MaterialTheme.typography.bodyMedium)
                    p.note?.takeIf { it.isNotBlank() }?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    Text(listOfNotNull(p.author, formatDateTime(p.createdAt)).joinToString(" · "), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun TaskRow(task: JobTask, enabled: Boolean, onTask: (String, String) -> Unit) {
    val done = task.status == "done"
    val skipped = task.status == "skipped"
    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = done, enabled = enabled && !skipped, onCheckedChange = { onTask(task.id, if (it) "done" else "pending") })
        Column(Modifier.weight(1f)) {
            Text(task.title, style = MaterialTheme.typography.bodyMedium, textDecoration = if (skipped) TextDecoration.LineThrough else null)
            Text(
                when {
                    skipped -> "Skipped"
                    done -> "Done"
                    task.status == "in_progress" -> "In progress"
                    else -> "To do"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (enabled && !done) TextButton(onClick = { onTask(task.id, if (skipped) "pending" else "skipped") }) { Text(if (skipped) "Undo Skip" else "Skip") }
    }
}

private fun LazyListScope.section(title: String, content: @Composable () -> Unit) {
    item(key = title) {
        OutlinedCard(shape = MaterialTheme.shapes.large, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline), modifier = Modifier.fillMaxWidth()) {
            Text(title, style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 8.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { content() }
        }
    }
}

@Composable
private fun Field(label: String, value: String, mono: Boolean = false, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(0.4f))
        Text(value, style = MaterialTheme.typography.bodyMedium, fontFamily = if (mono) FontFamily.Monospace else null, modifier = Modifier.weight(0.6f))
    }
}
