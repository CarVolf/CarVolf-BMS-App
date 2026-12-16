package com.carvolf.carvolfbms.app.gatepass

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.QrCodeScanner
import com.carvolf.carvolfbms.app.design.components.ButtonWithIconPadding
import com.carvolf.carvolfbms.app.design.components.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carvolf.carvolfbms.app.design.components.AppTabs
import com.carvolf.carvolfbms.app.design.components.EmptyState
import com.carvolf.carvolfbms.app.design.components.ErrorState
import com.carvolf.carvolfbms.app.design.components.InlineAlert
import com.carvolf.carvolfbms.app.design.components.ListSkeleton
import com.carvolf.carvolfbms.app.design.components.ScreenTopBar
import com.carvolf.carvolfbms.app.design.components.TabItem
import com.carvolf.carvolfbms.app.design.theme.Spacing
import com.carvolf.carvolfbms.app.design.theme.Tone
import com.carvolf.carvolfbms.app.design.theme.mono
import com.carvolf.carvolfbms.app.ui.StatusBadge
import com.carvolf.carvolfbms.app.ui.Statuses
import com.carvolf.carvolfbms.app.ui.formatDateTime
import com.carvolf.carvolfbms.shared.api.DeliveryPage
import com.carvolf.carvolfbms.shared.api.DeliveryRow
import com.carvolf.carvolfbms.shared.api.DeliveryTab
import org.koin.compose.viewmodel.koinViewModel

private val TABS = listOf(DeliveryTab.GatePassIssued, DeliveryTab.Ready, DeliveryTab.All)

private fun DeliveryPage?.tab(tab: DeliveryTab): TabItem = when (tab) {
    DeliveryTab.GatePassIssued -> TabItem("Gate Pass Issued", this?.counts?.gate_pass_issued)
    DeliveryTab.Ready -> TabItem("Ready for Delivery", this?.counts?.ready)
    DeliveryTab.All -> TabItem("All", this?.let { it.counts.gate_pass_issued + it.counts.ready })
}

/**
 * Gate Pass (delivery, view), a side-menu section: vehicles at the branch waiting to leave, as on the web's
 * Delivery list. With delivery edit ([canScan]) the bar offers the GP Scanner, and a pass row opens it on that pass
 * for the OTP.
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
        ScreenTopBar("Gate Pass", onBack = onBack, actions = {
            if (canScan) {
                Button(onClick = onScan, modifier = Modifier.padding(end = Spacing.sm), contentPadding = ButtonWithIconPadding) {
                    Icon(Icons.Outlined.QrCodeScanner, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
                    Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                    Text("Scan")
                }
            }
        })
        AppTabs(
            tabs = TABS.map { state.page.tab(it) },
            selectedIndex = TABS.indexOf(state.tab),
            onSelect = { viewModel.select(TABS[it]) },
        )
        PullToRefreshBox(isRefreshing = state.refreshing, onRefresh = viewModel::refresh, modifier = Modifier.fillMaxSize()) {
            val rows = state.page?.rows
            when {
                state.loading && rows == null -> ListSkeleton()
                state.error != null && rows == null -> ErrorState(state.error!!, onRetry = viewModel::refresh)
                rows.isNullOrEmpty() -> EmptyState(
                    when (state.tab) {
                        DeliveryTab.GatePassIssued -> "No gate passes waiting at the gate. The service desk issues them from Delivery."
                        DeliveryTab.Ready -> "No vehicles ready for delivery with the bill cleared."
                        DeliveryTab.All -> "No vehicles waiting for delivery at this branch."
                    },
                    icon = Icons.Outlined.LocalShipping,
                )
                else -> LazyColumn(Modifier.fillMaxSize()) {
                    state.error?.let { item { InlineAlert(it, Modifier.padding(Spacing.screen), tone = Tone.Error) } }
                    items(rows, key = { it.jobId }) { row ->
                        val pass = row.gatePassNumber
                        DeliveryItem(row, onClick = if (canScan && pass != null && row.status == "gate_pass_issued") ({ onOpenPass(pass) }) else null)
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}

@Composable
private fun DeliveryItem(row: DeliveryRow, onClick: (() -> Unit)?) {
    val meta = listOfNotNull(
        row.gatePassNumber,
        row.jobNumber,
        Statuses.billState.label(row.bill),
        formatDateTime(row.readyAt)?.let { "Ready $it" },
    ).joinToString(" · ")
    ListItem(
        headlineContent = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                Text(
                    row.registrationNo,
                    style = MaterialTheme.typography.bodyLarge.mono(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                StatusBadge(Statuses.deliveryStatus, row.status)
            }
        },
        supportingContent = {
            Column {
                Text("${row.vehicle} · ${row.customerName}", maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(meta, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
            }
        },
        trailingContent = if (onClick != null) ({ Icon(Icons.Outlined.ChevronRight, contentDescription = null) }) else null,
        modifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier,
    )
}
