package com.carvolf.carvolfbms.app.vehicles

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carvolf.carvolfbms.app.ghostm.GmIcons
import com.carvolf.carvolfbms.app.ghostm.GmTheme
import com.carvolf.carvolfbms.app.ghostm.components.GmAlert
import com.carvolf.carvolfbms.app.ghostm.components.GmEmptyState
import com.carvolf.carvolfbms.app.ghostm.components.GmErrorState
import com.carvolf.carvolfbms.app.ghostm.components.GmFab
import com.carvolf.carvolfbms.app.ghostm.components.GmFabClearance
import com.carvolf.carvolfbms.app.ghostm.components.GmFilterChip
import com.carvolf.carvolfbms.app.ghostm.components.GmListSkeleton
import com.carvolf.carvolfbms.app.ghostm.components.GmSearchField
import com.carvolf.carvolfbms.app.ghostm.components.GmTopBar
import com.carvolf.carvolfbms.app.ghostm.components.GmVehicleCard
import com.carvolf.carvolfbms.app.ghostm.components.LocalGmBottomBarClearance
import com.carvolf.carvolfbms.app.ghostm.tokens.GmSpacing
import com.carvolf.carvolfbms.app.ghostm.tokens.GmType
import com.carvolf.carvolfbms.app.ghostm.tokens.Tone
import com.carvolf.carvolfbms.app.ui.Remote
import com.carvolf.carvolfbms.app.ui.StatusBadge
import com.carvolf.carvolfbms.app.ui.Statuses
import com.carvolf.carvolfbms.app.ui.formatDay
import com.carvolf.carvolfbms.app.ui.formatNumber
import com.carvolf.carvolfbms.shared.api.VehiclePage
import com.carvolf.carvolfbms.shared.api.VehicleRow
import com.carvolf.carvolfbms.shared.api.VehicleStatusFilter
import org.koin.compose.viewmodel.koinViewModel

/**
 * The Vehicles tab when signed in, as the web's Vehicles list: search, the status filter and the garage's vehicles.
 * [onAdd] opens Add Vehicle; null without vehicles/create.
 */
@Composable
fun VehiclesScreen(onOpen: (String) -> Unit, onAdd: (() -> Unit)? = null, viewModel: VehiclesViewModel = koinViewModel()) {
    val status by viewModel.status.collectAsStateWithLifecycle()
    val vehicles by viewModel.vehicles.collectAsStateWithLifecycle()
    val search = rememberTextFieldState()
    LaunchedEffect(search) { snapshotFlow { search.text.toString() }.collect(viewModel::search) }
    LifecycleResumeEffect(viewModel) {
        viewModel.reloadQuietly()
        onPauseOrDispose {}
    }

    Box(Modifier.fillMaxSize()) {
        VehicleList(status, vehicles, search, viewModel, onOpen, canAdd = onAdd != null)
        if (onAdd != null) {
            GmFab("Add vehicle", onClick = onAdd, modifier = Modifier.align(Alignment.BottomEnd).padding(GmSpacing.page).padding(bottom = LocalGmBottomBarClearance.current))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VehicleList(
    status: VehicleStatusFilter?,
    vehicles: Remote<VehiclePage>,
    search: TextFieldState,
    viewModel: VehiclesViewModel,
    onOpen: (String) -> Unit,
    canAdd: Boolean,
) {
    val colors = GmTheme.colors
    Column(Modifier.fillMaxSize()) {
        GmTopBar("Vehicles")
        // Search and filters stay put; below them the list, or, full height, the empty or error state.
        Column(Modifier.padding(start = GmSpacing.page, end = GmSpacing.page, top = GmSpacing.page), verticalArrangement = Arrangement.spacedBy(GmSpacing.md)) {
            GmSearchField(search, "Registration, owner name or mobile")
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                GmFilterChip("All", selected = status == null, onClick = { viewModel.select(null) })
                VehicleStatusFilter.entries.forEach { f ->
                    GmFilterChip(Statuses.vehicleStatus.label(f.key), selected = status == f, onClick = { viewModel.select(f) })
                }
            }
        }
        val data = vehicles.data
        val filtered = status != null || search.text.isNotBlank()
        PullToRefreshBox(isRefreshing = vehicles.refreshing, onRefresh = viewModel::refresh, modifier = Modifier.weight(1f)) {
            when {
                data == null && vehicles.error != null && !vehicles.loading -> GmErrorState(vehicles.error, onRetry = viewModel::refresh)
                data == null -> GmListSkeleton()
                data.rows.isEmpty() && vehicles.error == null -> GmEmptyState(
                    if (filtered) "Try another registration, name or mobile, or clear the filter." else if (canAdd) "Add the first one with the + button." else "Vehicles added to the garage show here.",
                    title = if (filtered) "No vehicles match" else "No vehicles yet",
                    icon = GmIcons.Car,
                )
                else -> LazyColumn(
                    Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = GmSpacing.page, top = GmSpacing.page, end = GmSpacing.page, bottom = (if (canAdd) GmFabClearance else GmSpacing.page) + LocalGmBottomBarClearance.current),
                    verticalArrangement = Arrangement.spacedBy(GmSpacing.stack),
                ) {
                    vehicles.error?.let { item { GmAlert(it, tone = Tone.Error) } }
                    items(data.rows, key = { it.id }) { v -> VehicleItem(v, onClick = { onOpen(v.id) }) }
                    if (data.total > data.rows.size) item {
                        Text("Showing ${data.rows.size} of ${formatNumber(data.total)}, newest first. Search to find others.", style = GmType.bodySmall, color = colors.textMuted)
                    }
                }
            }
        }
    }
}

@Composable
private fun VehicleItem(v: VehicleRow, onClick: () -> Unit) {
    GmVehicleCard(
        listOfNotNull(v.make, v.model, v.variant).joinToString(" "),
        v.registrationNo,
        owner = v.owner.name,
        makeYear = v.year?.toString(),
        facts = vehicleFacts(v.lastService, v.fuelName, v.odometerKm),
        status = { StatusBadge(Statuses.vehicleStatus, v.status) },
        onClick = onClick,
    )
}

/** The vehicle card's three facts in the list, and the first ones on the vehicle's page. Always all three, so the columns line up. */
internal fun vehicleFacts(lastService: String?, fuel: String?, odometerKm: Int?) = listOf(
    "Last Service" to (formatDay(lastService) ?: "None yet"),
    "Fuel Type" to (fuel ?: "—"),
    "Mileage" to (odometerKm?.let { "${formatNumber(it)} km" } ?: "—"),
)
