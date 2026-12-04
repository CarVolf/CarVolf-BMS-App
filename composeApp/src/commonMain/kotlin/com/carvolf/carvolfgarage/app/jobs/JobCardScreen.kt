package com.carvolf.carvolfgarage.app.jobs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carvolf.carvolfgarage.app.ghostm.GmIcons
import com.carvolf.carvolfgarage.app.ghostm.GmTheme
import com.carvolf.carvolfgarage.app.ghostm.components.ButtonSize
import com.carvolf.carvolfgarage.app.ghostm.components.ButtonVariant
import com.carvolf.carvolfgarage.app.ghostm.components.GmActionBar
import com.carvolf.carvolfgarage.app.ghostm.components.GmButton
import com.carvolf.carvolfgarage.app.ghostm.components.GmCard
import com.carvolf.carvolfgarage.app.ghostm.components.GmCheckbox
import com.carvolf.carvolfgarage.app.ghostm.components.GmConfirmDialog
import com.carvolf.carvolfgarage.app.ghostm.components.GmDivider
import com.carvolf.carvolfgarage.app.ghostm.components.GmErrorState
import com.carvolf.carvolfgarage.app.ghostm.components.GmInset
import com.carvolf.carvolfgarage.app.ghostm.components.GmKeyValue
import com.carvolf.carvolfgarage.app.ghostm.components.GmLoadingState
import com.carvolf.carvolfgarage.app.ghostm.components.GmPage
import com.carvolf.carvolfgarage.app.ghostm.components.GmPlate
import com.carvolf.carvolfgarage.app.ghostm.components.GmTopBar
import com.carvolf.carvolfgarage.app.ghostm.tokens.GmSpacing
import com.carvolf.carvolfgarage.app.ghostm.tokens.GmType
import com.carvolf.carvolfgarage.app.ui.PartBadge
import com.carvolf.carvolfgarage.app.ui.WorkOrderBadge
import com.carvolf.carvolfgarage.app.ui.formatDateTime
import com.carvolf.carvolfgarage.app.ui.formatNumber
import com.carvolf.carvolfgarage.app.ui.formatQuantity
import com.carvolf.carvolfgarage.shared.api.JobCardDetail
import com.carvolf.carvolfgarage.shared.api.JobCardStep
import com.carvolf.carvolfgarage.shared.api.JobTask
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun JobCardScreen(id: String, onBack: () -> Unit, viewModel: JobCardViewModel = koinViewModel(key = id) { parametersOf(id) }) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val toasts = remember { SnackbarHostState() }
    LaunchedEffect(viewModel) { viewModel.messages.collect { toasts.showSnackbar(it) } }
    var confirmComplete by rememberSaveable { mutableStateOf(false) }
    val detail = state.detail

    GmPage(
        topBar = { GmTopBar(detail?.number ?: "Job Card", onBack = onBack, monoTitle = detail != null) },
        bottomBar = { if (detail != null) StepBar(detail, busy = state.busy, onStep = viewModel::step, onComplete = { confirmComplete = true }) },
        toasts = toasts,
    ) {
        when {
            detail == null && state.loading -> GmLoadingState()
            detail == null -> GmErrorState(state.error ?: "This job card couldn't be opened.", onRetry = viewModel::load)
            else -> Details(detail, busy = state.busy, onTask = viewModel::setTask)
        }
    }

    if (confirmComplete && detail != null) {
        GmConfirmDialog(
            title = if (detail.qc) "Send ${detail.number} to QC?" else "Complete ${detail.number}?",
            description = if (detail.qc) "Reserved parts are issued from stock and the job card waits for the QC inspector. Services and parts can't be changed after this."
            else "Reserved parts are issued from stock, the job card is completed and locked, and its invoice is drafted. Services and parts can't be changed after this.",
            confirmLabel = "Work Complete",
            dismissLabel = "Not Yet",
            onConfirm = { confirmComplete = false; viewModel.step(JobCardStep.Complete) },
            onDismiss = { confirmComplete = false },
        )
    }
}

/** Workshop actions: large buttons in a sticky bar, the forward action last. */
@Composable
private fun StepBar(d: JobCardDetail, busy: Boolean, onStep: (JobCardStep) -> Unit, onComplete: () -> Unit) {
    val a = d.actions
    if (!a.start && !a.pause && !a.resume && !a.complete) return
    GmActionBar {
        val fill = Modifier.weight(1f)
        if (a.pause) GmButton("Pause", onClick = { onStep(JobCardStep.Pause) }, variant = ButtonVariant.Outline, size = ButtonSize.Large, enabled = !busy, modifier = fill)
        if (a.resume) GmButton("Resume", onClick = { onStep(JobCardStep.Resume) }, variant = ButtonVariant.Outline, size = ButtonSize.Large, enabled = !busy, modifier = fill)
        if (a.start) GmButton("Start Work", onClick = { onStep(JobCardStep.Start) }, size = ButtonSize.Large, loading = busy, modifier = fill)
        if (a.complete) GmButton("Work Complete", onClick = onComplete, size = ButtonSize.Large, loading = busy, modifier = fill)
    }
}

@Composable
private fun Details(d: JobCardDetail, busy: Boolean, onTask: (String, String) -> Unit) {
    val phone = LocalUriHandler.current
    val colors = GmTheme.colors
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(GmSpacing.page), verticalArrangement = Arrangement.spacedBy(GmSpacing.section)) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                    GmPlate(d.vehicle.registrationNo, large = true)
                    WorkOrderBadge(d.status)
                }
                Text(
                    listOfNotNull("${d.vehicle.make} ${d.vehicle.model}", d.vehicle.variant, d.vehicle.fuelType?.replaceFirstChar { it.uppercase() }, d.vehicle.colour, d.vehicle.year?.toString()).joinToString(" · "),
                    style = GmType.body,
                    color = colors.textMuted,
                )
            }
        }
        card("Job") {
            GmKeyValue("Job ID", d.job.jobNumber, mono = true)
            GmKeyValue("Customer", d.customer.name)
            GmKeyValue("Phone", d.customer.phone, mono = true, trailing = {
                GmButton("Call", onClick = { phone.openUri("tel:${d.customer.phone}") }, variant = ButtonVariant.Outline, size = ButtonSize.Small, leadingIcon = GmIcons.Phone)
            })
            d.job.odometerIn?.let { GmKeyValue("Odometer In", "${formatNumber(it)} km", numeric = true) }
            formatDateTime(d.job.checkedInAt)?.let { GmKeyValue("Checked In", it) }
            formatDateTime(d.expectedDeliveryAt)?.let { GmKeyValue("Expected Delivery", it) }
            GmKeyValue("Engineer", d.engineer ?: "Not assigned")
            d.bay?.let { GmKeyValue("Bay", it) }
            d.job.advisor?.let { GmKeyValue("Service Advisor", it) }
        }
        d.job.complaint?.takeIf { it.isNotBlank() }?.let { complaint -> card("Customer Complaint") { GmInset { Text(complaint, style = GmType.body, color = colors.textPrimary) } } }
        d.instructions?.takeIf { it.isNotBlank() }?.let { text -> card("Instructions") { Text(text, style = GmType.body, color = colors.textPrimary) } }

        card("Requested Service") {
            if (d.tasks.isEmpty()) Text("No requested service on this job card.", style = GmType.body, color = colors.textMuted)
            d.tasks.forEach { TaskRow(it, enabled = d.actions.updateTasks && !busy, onTask) }
        }
        if (d.lines.isNotEmpty()) card("Services and Parts") {
            d.lines.forEachIndexed { index, line ->
                if (index > 0) GmDivider()
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(GmSpacing.xxs)) {
                        Text(line.description, style = GmType.body, color = colors.textPrimary)
                        Text(
                            listOfNotNull(line.partNumber, "${formatQuantity(line.quantity)} ${line.unit}").joinToString(" · "),
                            style = if (line.partNumber != null) GmType.code.copy(fontSize = GmType.bodySmall.fontSize, lineHeight = GmType.bodySmall.lineHeight) else GmType.bodySmall,
                            color = colors.textMuted,
                        )
                    }
                    line.availability?.let { PartBadge(it) }
                }
            }
        }
        if (d.inspectionPoints.isNotEmpty()) card("Inspection Points") {
            d.inspectionPoints.forEachIndexed { index, p ->
                if (index > 0) GmDivider()
                Column(verticalArrangement = Arrangement.spacedBy(GmSpacing.xxs)) {
                    Text(listOfNotNull(p.title, p.result?.replaceFirstChar { it.uppercase() }).joinToString(" · "), style = GmType.body, color = colors.textPrimary)
                    p.note?.takeIf { it.isNotBlank() }?.let { Text(it, style = GmType.bodySmall, color = colors.textSecondary) }
                    Text(listOfNotNull(p.author, formatDateTime(p.createdAt)).joinToString(" · "), style = GmType.bodySmall, color = colors.textMuted)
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
        GmCheckbox(
            checked = done,
            onCheckedChange = { onTask(task.id, if (it) "done" else "pending") },
            label = task.title,
            description = when {
                skipped -> "Skipped"
                done -> "Done"
                task.status == "in_progress" -> "In progress"
                else -> "To do"
            },
            enabled = enabled && !skipped,
            modifier = Modifier.weight(1f),
        )
        if (enabled && !done) GmButton(if (skipped) "Undo Skip" else "Skip", onClick = { onTask(task.id, if (skipped) "pending" else "skipped") }, variant = ButtonVariant.Ghost, size = ButtonSize.Small)
    }
}

private fun LazyListScope.card(title: String, content: @Composable () -> Unit) {
    item(key = title) { GmCard(title = title) { content() } }
}
