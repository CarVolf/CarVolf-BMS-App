package com.carvolf.carvolfbms.app.gatepass

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carvolf.carvolfbms.app.ghostm.GmIcons
import com.carvolf.carvolfbms.app.ghostm.components.ButtonSize
import com.carvolf.carvolfbms.app.ghostm.components.GmActionBar
import com.carvolf.carvolfbms.app.ghostm.components.GmAlert
import com.carvolf.carvolfbms.app.ghostm.components.GmButton
import com.carvolf.carvolfbms.app.ghostm.components.GmDivider
import com.carvolf.carvolfbms.app.ghostm.components.GmEmptyState
import com.carvolf.carvolfbms.app.ghostm.components.GmErrorState
import com.carvolf.carvolfbms.app.ghostm.components.GmListRow
import com.carvolf.carvolfbms.app.ghostm.components.GmListSkeleton
import com.carvolf.carvolfbms.app.ghostm.components.GmTab
import com.carvolf.carvolfbms.app.ghostm.components.GmTabs
import com.carvolf.carvolfbms.app.ghostm.components.GmTopBar
import com.carvolf.carvolfbms.app.ghostm.tokens.GmSpacing
import com.carvolf.carvolfbms.app.ghostm.tokens.GmType
import com.carvolf.carvolfbms.app.ghostm.tokens.Tone
import com.carvolf.carvolfbms.app.ui.StatusBadge
import com.carvolf.carvolfbms.app.ui.Statuses
import com.carvolf.carvolfbms.app.ui.formatDateTime
import com.carvolf.carvolfbms.shared.api.DeliveryPage
import com.carvolf.carvolfbms.shared.api.DeliveryRow
import com.carvolf.carvolfbms.shared.api.DeliveryTab
import org.koin.compose.viewmodel.koinViewModel

private val TABS = listOf(DeliveryTab.GatePassIssued, DeliveryTab.Ready, DeliveryTab.All)

private fun DeliveryPage?.tab(tab: DeliveryTab): GmTab = when (tab) {
    DeliveryTab.GatePassIssued -> GmTab("Gate Pass Issued", this?.counts?.gate_pass_issued)
    DeliveryTab.Ready -> GmTab("Ready for Delivery", this?.counts?.ready)
    DeliveryTab.All -> GmTab("All", this?.let { it.counts.gate_pass_issued + it.counts.ready })
}

/**
 * Gate Pass (delivery, view), a side-menu section: vehicles at the branch waiting to leave, as on the web's
 * Delivery list. With delivery edit ([canScan]) the action bar at the bottom opens the GP Scanner, and a pass row
 * opens it on that pass for the OTP.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GatePassListScreen(
    canScan: Boolean,
    onScan: () -> Unit,
    onOpenPass: (number: String) -> Unit,
    onBack: (() -> Unit)? = null,
    viewModel: GatePassListViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LifecycleResumeEffect(viewModel) {
        viewModel.reloadQuietly()
        onPauseOrDispose {}
    }
    Column(Modifier.fillMaxSize()) {
        GmTopBar("Gate Pass", onBack = onBack, divider = false)
        GmTabs(
            tabs = TABS.map { state.page.tab(it) },
            selectedIndex = TABS.indexOf(state.tab),
            onSelect = { viewModel.select(TABS[it]) },
        )
        PullToRefreshBox(isRefreshing = state.refreshing, onRefresh = viewModel::refresh, modifier = Modifier.weight(1f).fillMaxWidth()) {
            val rows = state.page?.rows
            when {
                state.loading && rows == null -> GmListSkeleton()
                state.error != null && rows == null -> GmErrorState(state.error!!, onRetry = viewModel::refresh)
                rows.isNullOrEmpty() -> GmEmptyState(
                    when (state.tab) {
                        DeliveryTab.GatePassIssued -> "No gate passes waiting at the gate. The service desk issues them from Delivery."
                        DeliveryTab.Ready -> "No vehicles ready for delivery with the bill cleared."
                        DeliveryTab.All -> "No vehicles waiting for delivery at this branch."
                    },
                    icon = GmIcons.Truck,
                )
                else -> LazyColumn(Modifier.fillMaxSize()) {
                    state.error?.let { item { GmAlert(it, Modifier.padding(GmSpacing.page), tone = Tone.Error) } }
                    items(rows, key = { it.jobId }) { row ->
                        val pass = row.gatePassNumber
                        DeliveryItem(row, onClick = if (canScan && pass != null && row.status == "gate_pass_issued") ({ onOpenPass(pass) }) else null)
                        GmDivider()
                    }
                }
            }
        }
        // At the bottom, in thumb reach, and there whatever the list shows.
        if (canScan) GmActionBar {
            GmButton("Scan Gate Pass", onClick = onScan, leadingIcon = GmIcons.ScanLine, size = ButtonSize.Large, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun DeliveryItem(row: DeliveryRow, onClick: (() -> Unit)?) {
    GmListRow(
        title = row.registrationNo,
        titleStyle = GmType.code.copy(fontSize = GmType.bodyLarge.fontSize, lineHeight = GmType.bodyLarge.lineHeight),
        titleTrailing = { StatusBadge(Statuses.deliveryStatus, row.status) },
        description = "${row.vehicle} · ${row.customerName}",
        meta = listOfNotNull(
            row.gatePassNumber,
            row.jobNumber,
            Statuses.billState.label(row.bill),
            formatDateTime(row.readyAt)?.let { "Ready $it" },
        ).joinToString(" · "),
        showChevron = onClick != null,
        onClick = onClick,
    )
}
