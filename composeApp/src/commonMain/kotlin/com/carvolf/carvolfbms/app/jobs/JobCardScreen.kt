package com.carvolf.carvolfbms.app.jobs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.BottomAppBar
import com.carvolf.carvolfbms.app.design.components.ButtonWithIconPadding
import com.carvolf.carvolfbms.app.design.components.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import com.carvolf.carvolfbms.app.design.components.OutlinedButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import com.carvolf.carvolfbms.app.design.components.TextButton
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carvolf.carvolfbms.app.design.components.AppScreen
import com.carvolf.carvolfbms.app.design.components.CheckboxRow
import com.carvolf.carvolfbms.app.design.components.ConfirmDialog
import com.carvolf.carvolfbms.app.design.components.ErrorState
import com.carvolf.carvolfbms.app.design.components.KeyValueRow
import com.carvolf.carvolfbms.app.design.components.LoadingState
import com.carvolf.carvolfbms.app.design.components.NumberPlate
import com.carvolf.carvolfbms.app.design.components.ScreenTopBar
import com.carvolf.carvolfbms.app.design.components.SectionCard
import com.carvolf.carvolfbms.app.design.theme.Spacing
import com.carvolf.carvolfbms.app.design.theme.mono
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
fun JobCardScreen(id: String, onBack: () -> Unit, viewModel: JobCardViewModel = koinViewModel(key = id) { parametersOf(id) }) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val toasts = remember { SnackbarHostState() }
    LaunchedEffect(viewModel) { viewModel.messages.collect { toasts.showSnackbar(it) } }
    var confirmComplete by rememberSaveable { mutableStateOf(false) }
    // What a Remove asked about: line or point, its id and its name. Removing waits for the confirm dialog.
    var confirmRemove by rememberSaveable { mutableStateOf<List<String>?>(null) }
    val lineOptions by viewModel.lineOptions.collectAsStateWithLifecycle()
    val photos = rememberPhotoPicker(onPhoto = viewModel::setPhoto, onError = viewModel::photoProblem)
    val detail = state.detail

    AppScreen(
        topBar = { ScreenTopBar(detail?.number ?: "Job Card", onBack = onBack, monoTitle = detail != null) },
        bottomBar = { if (detail != null) StepBar(detail, busy = state.busy, onStep = viewModel::step, onComplete = { confirmComplete = true }) },
        snackbarHostState = toasts,
    ) {
        when {
            detail == null && state.loading -> LoadingState()
            detail == null -> ErrorState(state.error ?: "This job card couldn't be opened.", onRetry = viewModel::load)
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
            JobCardSheet.InspectionPoint -> InspectionPointSheet(
                sheet, hasPhoto = state.photo != null, photos = photos, onRemovePhoto = { viewModel.setPhoto(null) },
                onAdd = viewModel::addInspectionPoint, onTyped = viewModel::clearFieldError, onDismiss = viewModel::close,
            )
        }
    }

    confirmRemove?.let { (kind, id, name) ->
        val line = kind == LINE
        ConfirmDialog(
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
        ConfirmDialog(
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
    BottomAppBar {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalAlignment = Alignment.CenterVertically) {
            val fill = Modifier.weight(1f)
            if (a.pause) OutlinedButton(onClick = { onStep(JobCardStep.Pause) }, enabled = !busy, modifier = fill) { Text("Pause") }
            if (a.resume) OutlinedButton(onClick = { onStep(JobCardStep.Resume) }, enabled = !busy, modifier = fill) { Text("Resume") }
            if (a.start) Button(onClick = { onStep(JobCardStep.Start) }, enabled = !busy, modifier = fill) { ButtonLabel("Start Work", loading = busy) }
            if (a.complete) Button(onClick = onComplete, enabled = !busy, modifier = fill) { ButtonLabel("Work Complete", loading = busy) }
        }
    }
}

/** A button's label, or a spinner in its place while the action runs. */
@Composable
private fun ButtonLabel(text: String, loading: Boolean) {
    if (loading) CircularProgressIndicator(Modifier.size(ButtonDefaults.IconSize), strokeWidth = 2.dp, color = LocalContentColor.current) else Text(text)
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
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(Spacing.screen), verticalArrangement = Arrangement.spacedBy(Spacing.section)) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    NumberPlate(d.vehicle.registrationNo, large = true)
                    WorkOrderBadge(d.status)
                }
                Text(
                    listOfNotNull("${d.vehicle.make} ${d.vehicle.model}", d.vehicle.variant, d.vehicle.fuelType?.replaceFirstChar { it.uppercase() }, d.vehicle.colour, d.vehicle.year?.toString()).joinToString(" · "),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        card("Job") {
            KeyValueRow("Job ID", d.job.jobNumber, mono = true)
            KeyValueRow("Customer", d.customer.name)
            KeyValueRow("Phone", d.customer.phone, mono = true, trailing = {
                OutlinedButton(onClick = { phone.openUri("tel:${d.customer.phone}") }, contentPadding = ButtonWithIconPadding) {
                    Icon(Icons.Outlined.Phone, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
                    Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                    Text("Call")
                }
            })
            d.job.odometerIn?.let { KeyValueRow("Odometer In", "${formatNumber(it)} km", numeric = true) }
            formatDateTime(d.job.checkedInAt)?.let { KeyValueRow("Checked In", it) }
            formatDateTime(d.expectedDeliveryAt)?.let { KeyValueRow("Expected Delivery", it) }
            KeyValueRow("Engineer", d.engineer ?: "Not assigned")
            d.bay?.let { KeyValueRow("Bay", it) }
            d.job.advisor?.let { KeyValueRow("Service Advisor", it) }
        }
        d.job.complaint?.takeIf { it.isNotBlank() }?.let { complaint -> card("Customer Complaint") {
            Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = MaterialTheme.shapes.small, modifier = Modifier.fillMaxWidth()) {
                Text(complaint, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(Spacing.md))
            }
        } }
        d.instructions?.takeIf { it.isNotBlank() }?.let { text -> card("Instructions") { Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface) } }

        card("Requested Service", action = if (d.actions.editLines) ({ AddButton("Add Request", enabled = canEdit) { onAdd(JobCardSheet.Request) } }) else null) {
            if (d.tasks.isEmpty()) Text("No requested service on this job card.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            d.tasks.forEach { TaskRow(it, enabled = d.actions.updateTasks && !busy, onTask) }
        }
        if (d.lines.isNotEmpty() || d.actions.editLines) card("Services and Parts") {
            if (d.lines.isEmpty()) Text("No services, parts or charges yet.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            d.lines.forEachIndexed { index, line ->
                if (index > 0) HorizontalDivider()
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
                        Text(line.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text(
                            listOfNotNull(line.partNumber, "${formatQuantity(line.quantity)} ${line.unit}").joinToString(" · "),
                            style = if (line.partNumber != null) MaterialTheme.typography.bodySmall.mono() else MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    line.availability?.let { PartBadge(it) }
                    if (d.actions.editLines) IconButton(onClick = { onRemoveLine(line) }, enabled = canEdit) { Icon(Icons.Outlined.Delete, contentDescription = "Remove ${line.description}") }
                }
            }
            if (d.actions.editLines) Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                val fill = Modifier.weight(1f)
                if (servicesEnabled) AddLineButton("Service", enabled = canEdit, modifier = fill) { onAdd(JobCardSheet.Service) }
                AddLineButton("Part", enabled = canEdit, modifier = fill) { onAdd(JobCardSheet.Part) }
                AddLineButton("Charge", enabled = canEdit, modifier = fill) { onAdd(JobCardSheet.Charge) }
            }
        }
        if (d.inspectionPoints.isNotEmpty() || d.actions.inspect) card(
            "Inspection Points",
            action = if (d.actions.inspect) ({ AddButton("Add Point", enabled = canInspect) { onAdd(JobCardSheet.InspectionPoint) } }) else null,
        ) {
            if (d.inspectionPoints.isEmpty()) Text("No inspection points yet. Add what you checked, with a photo of any defect.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            d.inspectionPoints.forEachIndexed { index, p ->
                if (index > 0) HorizontalDivider()
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                            Text(p.title, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f, fill = false))
                            p.result?.let { StatusBadge(Statuses.inspectionResult, it) }
                        }
                        p.note?.takeIf { it.isNotBlank() }?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface) }
                        Text(listOfNotNull(p.author, formatDateTime(p.createdAt), p.photoUrl?.let { "Photo" }).joinToString(" · "), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (d.actions.inspect) IconButton(onClick = { onRemovePoint(p) }, enabled = canInspect) { Icon(Icons.Outlined.Delete, contentDescription = "Remove ${p.title}") }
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
        CheckboxRow(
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
        if (enabled && !done) TextButton(onClick = { onTask(task.id, if (skipped) "pending" else "skipped") }) { Text(if (skipped) "Undo Skip" else "Skip") }
    }
}

private fun LazyListScope.card(title: String, action: (@Composable () -> Unit)? = null, content: @Composable () -> Unit) {
    item(key = title) {
        SectionCard(title = title, headerAction = action?.let { a -> { a() } }) {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) { content() }
        }
    }
}

@Composable
private fun AddButton(label: String, enabled: Boolean, onClick: () -> Unit) {
    TextButton(onClick = onClick, enabled = enabled, contentPadding = ButtonDefaults.TextButtonWithIconContentPadding) {
        Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
        Spacer(Modifier.size(ButtonDefaults.IconSpacing))
        Text(label)
    }
}

@Composable
private fun AddLineButton(label: String, enabled: Boolean, modifier: Modifier, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, enabled = enabled, modifier = modifier, contentPadding = ButtonWithIconPadding) {
        Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
        Spacer(Modifier.size(ButtonDefaults.IconSpacing))
        Text(label)
    }
}
