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
import com.carvolf.carvolfgarage.app.designsystem.CvIcons
import com.carvolf.carvolfgarage.app.designsystem.CvTheme
import com.carvolf.carvolfgarage.app.designsystem.components.ButtonSize
import com.carvolf.carvolfgarage.app.designsystem.components.ButtonVariant
import com.carvolf.carvolfgarage.app.designsystem.components.CvActionBar
import com.carvolf.carvolfgarage.app.designsystem.components.CvButton
import com.carvolf.carvolfgarage.app.designsystem.components.CvCard
import com.carvolf.carvolfgarage.app.designsystem.components.CvCheckbox
import com.carvolf.carvolfgarage.app.designsystem.components.CvConfirmDialog
import com.carvolf.carvolfgarage.app.designsystem.components.CvDivider
import com.carvolf.carvolfgarage.app.designsystem.components.CvErrorState
import com.carvolf.carvolfgarage.app.designsystem.components.CvInset
import com.carvolf.carvolfgarage.app.designsystem.components.CvKeyValue
import com.carvolf.carvolfgarage.app.designsystem.components.CvLoadingState
import com.carvolf.carvolfgarage.app.designsystem.components.CvPage
import com.carvolf.carvolfgarage.app.designsystem.components.CvPlate
import com.carvolf.carvolfgarage.app.designsystem.components.CvTopBar
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvSpacing
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvType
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

    CvPage(
        topBar = { CvTopBar(detail?.number ?: "Job Card", onBack = onBack, monoTitle = detail != null) },
        bottomBar = { if (detail != null) StepBar(detail, busy = state.busy, onStep = viewModel::step, onComplete = { confirmComplete = true }) },
        toasts = toasts,
    ) {
        when {
            detail == null && state.loading -> CvLoadingState()
            detail == null -> CvErrorState(state.error ?: "This job card couldn't be opened.", onRetry = viewModel::load)
            else -> Details(detail, busy = state.busy, onTask = viewModel::setTask)
        }
    }

    if (confirmComplete && detail != null) {
        CvConfirmDialog(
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
    CvActionBar {
        val fill = Modifier.weight(1f)
        if (a.pause) CvButton("Pause", onClick = { onStep(JobCardStep.Pause) }, variant = ButtonVariant.Outline, size = ButtonSize.Large, enabled = !busy, modifier = fill)
        if (a.resume) CvButton("Resume", onClick = { onStep(JobCardStep.Resume) }, variant = ButtonVariant.Outline, size = ButtonSize.Large, enabled = !busy, modifier = fill)
        if (a.start) CvButton("Start Work", onClick = { onStep(JobCardStep.Start) }, size = ButtonSize.Large, loading = busy, modifier = fill)
        if (a.complete) CvButton("Work Complete", onClick = onComplete, size = ButtonSize.Large, loading = busy, modifier = fill)
    }
}

@Composable
private fun Details(d: JobCardDetail, busy: Boolean, onTask: (String, String) -> Unit) {
    val phone = LocalUriHandler.current
    val colors = CvTheme.colors
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(CvSpacing.page), verticalArrangement = Arrangement.spacedBy(CvSpacing.section)) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(CvSpacing.sm)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(CvSpacing.sm)) {
                    CvPlate(d.vehicle.registrationNo, large = true)
                    WorkOrderBadge(d.status)
                }
                Text(
                    listOfNotNull("${d.vehicle.make} ${d.vehicle.model}", d.vehicle.variant, d.vehicle.fuelType?.replaceFirstChar { it.uppercase() }, d.vehicle.colour, d.vehicle.year?.toString()).joinToString(" · "),
                    style = CvType.body,
                    color = colors.textMuted,
                )
            }
        }
        card("Job") {
            CvKeyValue("Job ID", d.job.jobNumber, mono = true)
            CvKeyValue("Customer", d.customer.name)
            CvKeyValue("Phone", d.customer.phone, mono = true, trailing = {
                CvButton("Call", onClick = { phone.openUri("tel:${d.customer.phone}") }, variant = ButtonVariant.Outline, size = ButtonSize.Small, leadingIcon = CvIcons.Phone)
            })
            d.job.odometerIn?.let { CvKeyValue("Odometer In", "${formatNumber(it)} km", numeric = true) }
            formatDateTime(d.job.checkedInAt)?.let { CvKeyValue("Checked In", it) }
            formatDateTime(d.expectedDeliveryAt)?.let { CvKeyValue("Expected Delivery", it) }
            CvKeyValue("Engineer", d.engineer ?: "Not assigned")
            d.bay?.let { CvKeyValue("Bay", it) }
            d.job.advisor?.let { CvKeyValue("Service Advisor", it) }
        }
        d.job.complaint?.takeIf { it.isNotBlank() }?.let { complaint -> card("Customer Complaint") { CvInset { Text(complaint, style = CvType.body, color = colors.textPrimary) } } }
        d.instructions?.takeIf { it.isNotBlank() }?.let { text -> card("Instructions") { Text(text, style = CvType.body, color = colors.textPrimary) } }

        card("Requested Service") {
            if (d.tasks.isEmpty()) Text("No requested service on this job card.", style = CvType.body, color = colors.textMuted)
            d.tasks.forEach { TaskRow(it, enabled = d.actions.updateTasks && !busy, onTask) }
        }
        if (d.lines.isNotEmpty()) card("Services and Parts") {
            d.lines.forEachIndexed { index, line ->
                if (index > 0) CvDivider()
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(CvSpacing.sm)) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(CvSpacing.xxs)) {
                        Text(line.description, style = CvType.body, color = colors.textPrimary)
                        Text(
                            listOfNotNull(line.partNumber, "${formatQuantity(line.quantity)} ${line.unit}").joinToString(" · "),
                            style = if (line.partNumber != null) CvType.code.copy(fontSize = CvType.bodySmall.fontSize, lineHeight = CvType.bodySmall.lineHeight) else CvType.bodySmall,
                            color = colors.textMuted,
                        )
                    }
                    line.availability?.let { PartBadge(it) }
                }
            }
        }
        if (d.inspectionPoints.isNotEmpty()) card("Inspection Points") {
            d.inspectionPoints.forEachIndexed { index, p ->
                if (index > 0) CvDivider()
                Column(verticalArrangement = Arrangement.spacedBy(CvSpacing.xxs)) {
                    Text(listOfNotNull(p.title, p.result?.replaceFirstChar { it.uppercase() }).joinToString(" · "), style = CvType.body, color = colors.textPrimary)
                    p.note?.takeIf { it.isNotBlank() }?.let { Text(it, style = CvType.bodySmall, color = colors.textSecondary) }
                    Text(listOfNotNull(p.author, formatDateTime(p.createdAt)).joinToString(" · "), style = CvType.bodySmall, color = colors.textMuted)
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
        CvCheckbox(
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
        if (enabled && !done) CvButton(if (skipped) "Undo Skip" else "Skip", onClick = { onTask(task.id, if (skipped) "pending" else "skipped") }, variant = ButtonVariant.Ghost, size = ButtonSize.Small)
    }
}

private fun LazyListScope.card(title: String, content: @Composable () -> Unit) {
    item(key = title) { CvCard(title = title) { content() } }
}
