package com.carvolf.carvolfbms.app.vehicles

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalUriHandler
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carvolf.carvolfbms.app.ghostm.GmIcons
import com.carvolf.carvolfbms.app.ghostm.components.AvatarSize
import com.carvolf.carvolfbms.app.ghostm.components.ButtonSize
import com.carvolf.carvolfbms.app.ghostm.components.ButtonVariant
import com.carvolf.carvolfbms.app.ghostm.components.GmAvatar
import com.carvolf.carvolfbms.app.ghostm.components.GmButton
import com.carvolf.carvolfbms.app.ghostm.components.GmCard
import com.carvolf.carvolfbms.app.ghostm.components.GmDivider
import com.carvolf.carvolfbms.app.ghostm.components.GmIconButton
import com.carvolf.carvolfbms.app.ghostm.components.GmKeyValue
import com.carvolf.carvolfbms.app.ghostm.components.GmListRow
import com.carvolf.carvolfbms.app.ghostm.components.GmPage
import com.carvolf.carvolfbms.app.ghostm.components.GmTopBar
import com.carvolf.carvolfbms.app.ghostm.components.GmVehicleCard
import com.carvolf.carvolfbms.app.ui.RemotePage
import com.carvolf.carvolfbms.app.ui.StatusBadge
import com.carvolf.carvolfbms.app.ui.Statuses
import com.carvolf.carvolfbms.app.ui.formatDay
import com.carvolf.carvolfbms.app.ui.formatNumber
import com.carvolf.carvolfbms.shared.api.VehicleDetail
import com.carvolf.carvolfbms.shared.format.formatDate
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/**
 * The vehicle page when signed in, as the web's: the car, its owner, document dates and its visits. [canEdit]
 * (vehicles/edit) offers Edit Vehicle. [added]: the message to show once, when the vehicle was just added.
 */
@Composable
fun VehicleScreen(id: String, onBack: () -> Unit, canEdit: Boolean = false, added: String? = null, viewModel: VehicleViewModel = koinViewModel(key = id) { parametersOf(id) }) {
    val vehicle by viewModel.vehicle.collectAsStateWithLifecycle()
    val toasts = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var editing by rememberSaveable { mutableStateOf(false) }
    var shownAdded by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(added) {
        if (added != null && !shownAdded) {
            shownAdded = true
            toasts.showSnackbar(added)
        }
    }
    GmPage(
        topBar = {
            GmTopBar(vehicle.data?.registrationNo ?: "Vehicle", onBack = onBack, monoTitle = vehicle.data != null, actions = {
                if (canEdit && vehicle.data != null) GmButton("Edit", onClick = { editing = true }, variant = ButtonVariant.Ghost, leadingIcon = GmIcons.Pencil)
            })
        },
        toasts = toasts,
    ) {
        RemotePage(vehicle, onRetry = viewModel::load, onRefresh = viewModel::refresh) { v -> Details(v) }
    }
    val data = vehicle.data
    if (editing && data != null) EditVehicleSheet(
        data,
        onDismiss = { editing = false },
        onSaved = { message ->
            editing = false
            viewModel.refresh()
            scope.launch { toasts.showSnackbar(message) }
        },
    )
}

@Composable
private fun Details(v: VehicleDetail) {
    val phone = LocalUriHandler.current
    GmVehicleCard(
        listOfNotNull(v.make, v.model, v.variant).joinToString(" "),
        v.registrationNo,
        owner = v.owner.name,
        makeYear = v.year?.toString(),
        facts = vehicleFacts(v.lastService, v.fuelName, v.odometerKm) + listOf(
            "Transmission" to v.transmissionName,
            "Colour" to v.colour,
            "VIN" to v.vin,
            "Engine Number" to v.engineNo,
        ).mapNotNull { (label, value) -> value?.takeIf { it.isNotBlank() }?.let { label to it } },
        factColumns = 2,
        status = { StatusBadge(Statuses.vehicleStatus, v.status) },
    )
    GmCard(title = "Owner", contentPadding = false) {
        GmListRow(
            v.owner.name,
            description = v.owner.phone,
            meta = v.owner.code,
            leading = { GmAvatar(v.owner.name, size = AvatarSize.Medium) },
            trailing = {
                GmIconButton(GmIcons.Phone, "Call ${v.owner.name}", onClick = { phone.openUri("tel:${v.owner.phone}") }, variant = ButtonVariant.Outline, size = ButtonSize.Small)
            },
        )
    }
    KeyValues(
        "Documents and Service",
        "Insurance" to listOfNotNull(v.insurance.provider, v.insurance.expiry?.let { "expires ${formatDate(it)}" }).joinToString(", ").ifEmpty { null },
        "Policy Number" to v.insurance.policyNo,
        "PUC Expiry" to v.pucExpiry?.let(::formatDate),
        "RC Expiry" to v.rcExpiry?.let(::formatDate),
        "Warranty Expiry" to v.warrantyExpiry?.let(::formatDate),
        "Next Service" to listOfNotNull(v.nextService.due?.let(::formatDate), v.nextService.km?.let { "${formatNumber(it)} km" }).joinToString(" or ").ifEmpty { null },
    )
    v.notes?.takeIf { it.isNotBlank() }?.let { GmCard(title = "Notes") { GmKeyValue("Notes", it) } }
    GmCard(title = "Visits", description = if (v.jobs.isEmpty()) "No visits yet." else null, contentPadding = false) {
        v.jobs.forEachIndexed { i, j ->
            if (i > 0) GmDivider()
            GmListRow(
                j.jobNumber,
                description = listOfNotNull(formatDay(j.checkedInAt), j.odometerIn?.let { "${formatNumber(it)} km" }, j.complaint).joinToString(" · "),
                titleTrailing = { StatusBadge(Statuses.jobStage, j.stage) },
            )
        }
    }
}

/** A card of label–value rows; rows without a value are left out, and so is the card when none has one. */
@Composable
private fun KeyValues(title: String, vararg rows: Pair<String, String?>) {
    val shown = rows.mapNotNull { (label, value) -> value?.takeIf { it.isNotBlank() }?.let { label to it } }
    if (shown.isEmpty()) return
    GmCard(title = title) {
        shown.forEachIndexed { i, (label, value) ->
            if (i > 0) GmDivider()
            GmKeyValue(label, value)
        }
    }
}
