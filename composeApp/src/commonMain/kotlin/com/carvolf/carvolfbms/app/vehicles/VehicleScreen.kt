package com.carvolf.carvolfbms.app.vehicles

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carvolf.carvolfbms.app.ghostm.components.AvatarSize
import com.carvolf.carvolfbms.app.ghostm.components.GmAvatar
import com.carvolf.carvolfbms.app.ghostm.components.GmCard
import com.carvolf.carvolfbms.app.ghostm.components.GmDivider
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
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** The vehicle page when signed in, as the web's: the car, its owner, document dates and its visits. Read only. */
@Composable
fun VehicleScreen(id: String, onBack: () -> Unit, viewModel: VehicleViewModel = koinViewModel(key = id) { parametersOf(id) }) {
    val vehicle by viewModel.vehicle.collectAsStateWithLifecycle()
    GmPage(topBar = { GmTopBar(vehicle.data?.registrationNo ?: "Vehicle", onBack = onBack, monoTitle = vehicle.data != null) }) {
        RemotePage(vehicle, onRetry = viewModel::load, onRefresh = viewModel::refresh) { v -> Details(v) }
    }
}

@Composable
private fun Details(v: VehicleDetail) {
    GmVehicleCard(
        listOfNotNull(v.make, v.model, v.variant).joinToString(" "),
        v.registrationNo,
        makeYear = v.year?.toString(),
        facts = listOfNotNull(
            v.fuelName?.let { "Fuel Type" to it },
            v.odometerKm?.let { "Odometer" to "${formatNumber(it)} km" },
            "Last Service" to (formatDay(v.lastService) ?: "None yet"),
        ),
        status = { StatusBadge(Statuses.vehicleStatus, v.status) },
        showImage = false,
    )
    GmCard(title = "Owner", contentPadding = false) {
        GmListRow(v.owner.name, description = v.owner.phone, meta = v.owner.code, leading = { GmAvatar(v.owner.name, size = AvatarSize.Medium) })
    }
    KeyValues(
        "Vehicle",
        "Transmission" to v.transmissionName,
        "Colour" to v.colour,
        "VIN" to v.vin,
        "Engine Number" to v.engineNo,
    )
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
