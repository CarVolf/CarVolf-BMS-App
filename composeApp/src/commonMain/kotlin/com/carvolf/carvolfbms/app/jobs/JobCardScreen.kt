package com.carvolf.carvolfbms.app.jobs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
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
import com.carvolf.carvolfbms.app.ghostm.GmIcons
import com.carvolf.carvolfbms.app.ghostm.GmTheme
import com.carvolf.carvolfbms.app.ghostm.components.ButtonSize
import com.carvolf.carvolfbms.app.ghostm.components.ButtonVariant
import com.carvolf.carvolfbms.app.ghostm.components.GmActionBar
import com.carvolf.carvolfbms.app.ghostm.components.GmButton
import com.carvolf.carvolfbms.app.ghostm.components.GmCard
import com.carvolf.carvolfbms.app.ghostm.components.GmCheckbox
import com.carvolf.carvolfbms.app.ghostm.components.GmConfirmDialog
import com.carvolf.carvolfbms.app.ghostm.components.GmDivider
import com.carvolf.carvolfbms.app.ghostm.components.GmErrorState
import com.carvolf.carvolfbms.app.ghostm.components.GmIconButton
import com.carvolf.carvolfbms.app.ghostm.components.GmInset
import com.carvolf.carvolfbms.app.ghostm.components.GmKeyValue
import com.carvolf.carvolfbms.app.ghostm.components.GmLoadingState
import com.carvolf.carvolfbms.app.ghostm.components.GmPage
import com.carvolf.carvolfbms.app.ghostm.components.GmPlate
import com.carvolf.carvolfbms.app.ghostm.components.GmTopBar
import com.carvolf.carvolfbms.app.ghostm.tokens.GmSpacing
import com.carvolf.carvolfbms.app.ghostm.tokens.GmType
import com.carvolf.carvolfbms.app.ui.PartBadge
import com.carvolf.carvolfbms.app.ui.StatusBadge
import com.carvolf.carvolfbms.app.ui.Statuses
import com.carvolf.carvolfbms.app.ui.WorkOrderBadge
import com.carvolf.carvolfbms.app.ui.formatDateTime
import com.carvolf.carvolfbms.app.ui.formatNumber
import com.carvolf.carvolfbms.app.ui.formatQuantity
import com.carvolf.carvolfbms.shared.api.JobCardDetail
import com.carvolf.carvolfbms.shared.api.JobCardStep
import com.carvolf.carvolfbms.shared.api.InspectionPoint
import com.carvolf.carvolfbms.shared.api.JobLine
import com.carvolf.carvolfbms.shared.api.JobTask
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun JobCardScreen(id: String, onBack: () -> Unit, created: String? = null, viewModel: JobCardViewModel = koinViewModel(key = id) { parametersOf(id) }) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val toasts = remember { SnackbarHostState() }
    LaunchedEffect(viewModel) { viewModel.messages.collect { toasts.showSnackbar(it) } }
    // Shown once: not again on rotation or on coming back to this card.
    var createdShown by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(created) {
        if (created != null && !createdShown) {
            createdShown = true
            toasts.showSnackbar(created)
        }
    }
    var confirmComplete by rememberSaveable { mutableStateOf(false) }
    // What a Remove asked about: line or point, its id and its name. Removing waits for the confirm dialog.
    var confirmRemove by rememberSaveable { mutableStateOf<List<String>?>(null) }
    val lineOptions by viewModel.lineOptions.collectAsStateWithLifecycle()
    val engineers by viewModel.engineers.collectAsStateWithLifecycle()
    val photos = rememberPhotoPicker(onPhoto = viewModel::setPhoto, onError = viewModel::photoProblem)
    val detail = state.detail

    GmPage(
        topBar = { GmTopBar(detail?.number ?: "Job Card", onBack = onBack, monoTitle = detail != null) },
        bottomBar = { if (detail != null) StepBar(detail, busy = state.busy, onStep = viewModel::step, onComplete = { confirmComplete = true }) },
        toasts = toasts,
    ) {
        when {
            detail == null && state.loading -> GmLoadingState()
            detail == null -> GmErrorState(state.error ?: "This job card couldn't be opened.", onRetry = viewModel::load)
            else -> Details(
                detail,
                busy = state.busy,
                servicesEnabled = lineOptions.data?.servicesEnabled ?: true,
                onTask = viewModel::setTask,
                onAdd = viewModel::open,
                onRemoveLine = { line -> confirmRemove = listOf(LINE, line.id, line.description) },
                onRemovePoint = { point -> confirmRemove = listOf(POINT, point.id, point.title) },
            )
        }
    }

    state.sheet?.let { sheet ->
        when (sheet.sheet) {
            JobCardSheet.Request -> RequestSheet(sheet, viewModel::addRequest, viewModel::clearFieldError, viewModel::close)
            JobCardSheet.Service -> ServiceSheet(sheet, lineOptions, viewModel::loadLineOptions, viewModel::addLine, viewModel::clearFieldError, viewModel::close)
            JobCardSheet.Part -> PartSheet(sheet, lineOptions, viewModel::loadLineOptions, viewModel::addLine, viewModel::clearFieldError, viewModel::close)
            JobCardSheet.Charge -> ChargeSheet(sheet, viewModel::addLine, viewModel::clearFieldError, viewModel::close)
            JobCardSheet.Engineer -> detail?.let { EngineerSheet(sheet, it, engineers, viewModel::loadEngineers, viewModel::assignEngineer, viewModel::clearFieldError, viewModel::close) }
            JobCardSheet.InspectionPoint -> InspectionPointSheet(
                sheet, hasPhoto = state.photo != null, photos = photos, onRemovePhoto = { viewModel.setPhoto(null) },
                onAdd = viewModel::addInspectionPoint, onTyped = viewModel::clearFieldError, onDismiss = viewModel::close,
            )
        }
    }

    confirmRemove?.let { (kind, id, name) ->
        val line = kind == LINE
        GmConfirmDialog(
            title = "Remove $name?",
            description = if (line) "It comes off ${detail?.number ?: "the job card"}. A reserved part goes back to stock." else "The inspection point and its photo are deleted.",
            confirmLabel = "Remove",
            destructive = true,
            onConfirm = {
                confirmRemove = null
                if (line) viewModel.removeLine(id) else viewModel.removeInspectionPoint(id)
            },
            onDismiss = { confirmRemove = null },
        )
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

private const val LINE = "line"
private const val POINT = "point"

@Composable
private fun Details(
    d: JobCardDetail,
    busy: Boolean,
    servicesEnabled: Boolean,
    onTask: (String, String) -> Unit,
    onAdd: (JobCardSheet) -> Unit,
    onRemoveLine: (JobLine) -> Unit,
    onRemovePoint: (InspectionPoint) -> Unit,
) {
    val canEdit = d.actions.editLines && !busy
    val canInspect = d.actions.inspect && !busy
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
        card("Job", action = if (d.actions.assign) ({
            GmButton(
                if (d.engineer == null) "Assign Engineer" else "Change Engineer",
                onClick = { onAdd(JobCardSheet.Engineer) }, variant = ButtonVariant.Ghost, size = ButtonSize.Small,
                leadingIcon = if (d.engineer == null) GmIcons.UserPlus else GmIcons.Pencil, enabled = !busy,
            )
        }) else null) {
            GmKeyValue("Job ID", d.job.jobNumber, mono = true)
            GmKeyValue("Customer", d.customer.name)
            GmKeyValue("Phone", d.customer.phone, mono = true, trailingBeside = true, trailing = {
                // The icon is centred in a 48dp touch target; the offset brings it up to the number.
                GmIconButton(GmIcons.Phone, "Call ${d.customer.name}", onClick = { phone.openUri("tel:${d.customer.phone}") }, variant = ButtonVariant.Link, size = ButtonSize.Small, modifier = Modifier.offset(x = -GmSpacing.sm))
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

        card("Requested Service", action = if (d.actions.editLines) ({ AddButton("Add Request", enabled = canEdit) { onAdd(JobCardSheet.Request) } }) else null) {
            if (d.tasks.isEmpty()) Text("No requested service on this job card.", style = GmType.body, color = colors.textMuted)
            d.tasks.forEach { TaskRow(it, enabled = d.actions.updateTasks && !busy, onTask) }
        }
        if (d.lines.isNotEmpty() || d.actions.editLines) card("Services and Parts") {
            if (d.lines.isEmpty()) Text("No services, parts or charges yet.", style = GmType.body, color = colors.textMuted)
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
                    if (d.actions.editLines) GmIconButton(GmIcons.Trash, "Remove ${line.description}", onClick = { onRemoveLine(line) }, size = ButtonSize.Small, enabled = canEdit)
                }
            }
            if (d.actions.editLines) Row(horizontalArrangement = Arrangement.spacedBy(GmSpacing.control)) {
                val fill = Modifier.weight(1f)
                if (servicesEnabled) GmButton("Service", onClick = { onAdd(JobCardSheet.Service) }, variant = ButtonVariant.Outline, leadingIcon = GmIcons.Plus, enabled = canEdit, modifier = fill)
                GmButton("Part", onClick = { onAdd(JobCardSheet.Part) }, variant = ButtonVariant.Outline, leadingIcon = GmIcons.Plus, enabled = canEdit, modifier = fill)
                GmButton("Charge", onClick = { onAdd(JobCardSheet.Charge) }, variant = ButtonVariant.Outline, leadingIcon = GmIcons.Plus, enabled = canEdit, modifier = fill)
            }
        }
        if (d.inspectionPoints.isNotEmpty() || d.actions.inspect) card(
            "Inspection Points",
            action = if (d.actions.inspect) ({ AddButton("Add Point", enabled = canInspect) { onAdd(JobCardSheet.InspectionPoint) } }) else null,
        ) {
            if (d.inspectionPoints.isEmpty()) Text("No inspection points yet. Add what you checked, with a photo of any defect.", style = GmType.body, color = colors.textMuted)
            d.inspectionPoints.forEachIndexed { index, p ->
                if (index > 0) GmDivider()
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(GmSpacing.xxs)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                            Text(p.title, style = GmType.body, color = colors.textPrimary, modifier = Modifier.weight(1f, fill = false))
                            p.result?.let { StatusBadge(Statuses.inspectionResult, it) }
                        }
                        p.note?.takeIf { it.isNotBlank() }?.let { Text(it, style = GmType.bodySmall, color = colors.textSecondary) }
                        Text(listOfNotNull(p.author, formatDateTime(p.createdAt), p.photoUrl?.let { "Photo" }).joinToString(" · "), style = GmType.bodySmall, color = colors.textMuted)
                    }
                    if (d.actions.inspect) GmIconButton(GmIcons.Trash, "Remove ${p.title}", onClick = { onRemovePoint(p) }, size = ButtonSize.Small, enabled = canInspect)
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

private fun LazyListScope.card(title: String, action: (@Composable () -> Unit)? = null, content: @Composable () -> Unit) {
    item(key = title) {
        GmCard(title = title, headerAction = action?.let { a -> { a() } }) {
            Column(verticalArrangement = Arrangement.spacedBy(GmSpacing.md)) { content() }
        }
    }
}

@Composable
private fun AddButton(label: String, enabled: Boolean, onClick: () -> Unit) {
    GmButton(label, onClick = onClick, variant = ButtonVariant.Ghost, size = ButtonSize.Small, leadingIcon = GmIcons.Plus, enabled = enabled)
}
