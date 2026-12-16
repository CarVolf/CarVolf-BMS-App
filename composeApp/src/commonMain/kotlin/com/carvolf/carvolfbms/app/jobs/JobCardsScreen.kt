package com.carvolf.carvolfbms.app.jobs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carvolf.carvolfbms.app.design.components.FabClearance
import com.carvolf.carvolfbms.app.design.components.LocalBottomBarClearance
import com.carvolf.carvolfbms.app.design.components.AppTabs
import com.carvolf.carvolfbms.app.design.components.EmptyState
import com.carvolf.carvolfbms.app.design.components.ErrorState
import com.carvolf.carvolfbms.app.design.components.InlineAlert
import com.carvolf.carvolfbms.app.design.components.ListSkeleton
import com.carvolf.carvolfbms.app.design.components.ScreenTopBar
import com.carvolf.carvolfbms.app.design.components.ServiceCard
import com.carvolf.carvolfbms.app.design.components.TabItem
import com.carvolf.carvolfbms.app.design.theme.Spacing
import com.carvolf.carvolfbms.app.design.theme.Tone
import com.carvolf.carvolfbms.app.ui.WorkOrderBadge
import com.carvolf.carvolfbms.app.ui.formatDateTime
import com.carvolf.carvolfbms.shared.api.JobCardRow
import com.carvolf.carvolfbms.shared.format.completion
import com.carvolf.carvolfbms.shared.format.formatDuration
import org.koin.compose.viewmodel.koinViewModel

private val SCOPES = listOf(JobScope.Mine to TabItem("My Jobs"), JobScope.All to TabItem("All Open"))

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobCardsScreen(onOpen: (String) -> Unit, onCreate: (() -> Unit)? = null, viewModel: JobCardsViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LifecycleResumeEffect(viewModel) {
        viewModel.reloadQuietly()
        onPauseOrDispose {}
    }
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            ScreenTopBar("Jobs")
            AppTabs(
                tabs = SCOPES.map { it.second },
                selectedIndex = SCOPES.indexOfFirst { it.first == state.scope },
                onSelect = { viewModel.select(SCOPES[it].first) },
            )
            PullToRefreshBox(isRefreshing = state.refreshing, onRefresh = viewModel::refresh, modifier = Modifier.fillMaxSize()) {
                val rows = state.page?.rows
                when {
                    state.loading && rows == null -> ListSkeleton()
                    state.error != null && rows == null -> ErrorState(state.error!!, onRetry = viewModel::refresh)
                    rows.isNullOrEmpty() -> EmptyState(
                        if (state.scope == JobScope.Mine) "No open job cards assigned to you. Pull down to check again." else "No open job cards at this branch.",
                    )
                    else -> LazyColumn(
                        Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = Spacing.screen, top = Spacing.screen, end = Spacing.screen, bottom = (if (onCreate != null) FabClearance else Spacing.screen) + LocalBottomBarClearance.current),
                        verticalArrangement = Arrangement.spacedBy(Spacing.section),
                    ) {
                        state.error?.let { item { InlineAlert(it, tone = Tone.Error) } }
                        items(rows, key = { it.id }) { row -> JobCardItem(row, onClick = { onOpen(row.id) }) }
                    }
                }
            }
        }
        // Only with job_sheets create, as the web's Create Job Card button.
        if (onCreate != null) {
            FloatingActionButton(onClick = onCreate, modifier = Modifier.align(Alignment.BottomEnd).padding(bottom = LocalBottomBarClearance.current).padding(Spacing.screen)) {
                Icon(Icons.Outlined.Add, contentDescription = "New job card")
            }
        }
    }
}

/**
 * The list's service card. The list API has no service name or advisor yet, so the card is titled with the
 * vehicle and shows the technician and bay; the time to completion runs from the start to the promised delivery.
 */
@Composable
private fun JobCardItem(row: JobCardRow, onClick: () -> Unit) {
    val done = completion(row.startedAt, row.expectedDeliveryAt)
    val overdue = done?.overdue ?: row.overdue
    ServiceCard(
        row.number, row.vehicle,
        registration = row.registrationNo,
        status = { WorkOrderBadge(row.status) },
        facts = listOf(
            "Owner" to row.customerName,
            "Technician" to row.engineer,
            "Bay" to row.bay,
            // Without a start time there is no bar, so the due time goes with the facts.
            "Due" to formatDateTime(row.expectedDeliveryAt).takeIf { done == null },
        ),
        timeValue = done?.let { if (it.overdue) "Overdue by ${formatDuration(it.remaining)}" else formatDuration(it.remaining) },
        progress = done?.progress,
        overdue = overdue,
        onClick = onClick,
    )
}
