package com.carvolf.carvolfbms.app.jobs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carvolf.carvolfbms.app.ghostm.components.BadgeFill
import com.carvolf.carvolfbms.app.ghostm.components.GmAlert
import com.carvolf.carvolfbms.app.ghostm.components.GmEmptyState
import com.carvolf.carvolfbms.app.ghostm.components.GmErrorState
import com.carvolf.carvolfbms.app.ghostm.components.GmFab
import com.carvolf.carvolfbms.app.ghostm.components.GmFabClearance
import com.carvolf.carvolfbms.app.ghostm.components.LocalGmBottomBarClearance
import com.carvolf.carvolfbms.app.ghostm.components.GmServiceCard
import com.carvolf.carvolfbms.app.ghostm.components.GmListSkeleton
import com.carvolf.carvolfbms.app.ghostm.components.GmTab
import com.carvolf.carvolfbms.app.ghostm.components.GmTabs
import com.carvolf.carvolfbms.app.ghostm.components.GmTopBar
import com.carvolf.carvolfbms.app.ghostm.tokens.GmSpacing
import com.carvolf.carvolfbms.app.ghostm.tokens.Tone
import com.carvolf.carvolfbms.app.ui.JobCardTag
import com.carvolf.carvolfbms.app.ui.WorkOrderBadge
import com.carvolf.carvolfbms.shared.api.JobCardRow
import com.carvolf.carvolfbms.shared.format.completion
import com.carvolf.carvolfbms.shared.format.formatTimeOrDay
import org.koin.compose.viewmodel.koinViewModel

private val SCOPES = listOf(JobScope.Mine to GmTab("My Jobs"), JobScope.All to GmTab("All Open"))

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
            // Primary tabs join the top bar: the bar drops its own hairline and the tabs draw theirs.
            GmTopBar("Jobs", divider = false)
            GmTabs(
                tabs = SCOPES.map { it.second },
                selectedIndex = SCOPES.indexOfFirst { it.first == state.scope },
                onSelect = { viewModel.select(SCOPES[it].first) },
            )
            PullToRefreshBox(isRefreshing = state.refreshing, onRefresh = viewModel::refresh, modifier = Modifier.fillMaxSize()) {
                val rows = state.page?.rows
                when {
                    state.loading && rows == null -> GmListSkeleton()
                    state.error != null && rows == null -> GmErrorState(state.error!!, onRetry = viewModel::refresh)
                    rows.isNullOrEmpty() -> GmEmptyState(
                        if (state.scope == JobScope.Mine) "No open job cards assigned to you. Pull down to check again." else "No open job cards at this branch.",
                    )
                    else -> LazyColumn(
                        Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = GmSpacing.page, top = GmSpacing.page, end = GmSpacing.page, bottom = (if (onCreate != null) GmFabClearance else GmSpacing.page) + LocalGmBottomBarClearance.current),
                        verticalArrangement = Arrangement.spacedBy(GmSpacing.stack),
                    ) {
                        state.error?.let { item { GmAlert(it, tone = Tone.Error) } }
                        items(rows, key = { it.id }) { row -> JobCardItem(row, onClick = { onOpen(row.id) }) }
                    }
                }
            }
        }
        // Only with job_sheets create, as the web's Create Job Card button.
        if (onCreate != null) {
            GmFab("New job card", onClick = onCreate, modifier = Modifier.align(Alignment.BottomEnd).padding(GmSpacing.page).padding(bottom = LocalGmBottomBarClearance.current))
        }
    }
}

/**
 * The list's service card, as design/service-card.svg: number, when work started, registration and status; the first
 * requested service (and how many more), Owner and Vehicle; Advisor and Engineer, and whether the job is overdue.
 */
@Composable
private fun JobCardItem(row: JobCardRow, onClick: () -> Unit) {
    val more = row.requests.size - 1
    GmServiceCard(
        row.number,
        title = row.requests.firstOrNull()?.let { if (more > 0) "$it +$more more" else it },
        time = row.startedAt?.let { formatTimeOrDay(it) },
        registration = row.registrationNo,
        status = { WorkOrderBadge(row.status, fill = BadgeFill.None) },
        facts = listOf("Owner" to row.customerName, "Vehicle" to row.vehicle),
        people = listOf("Advisor" to row.advisor, "Engineer" to row.engineer),
        tag = { JobCardTag(assigned = row.engineer != null, overdue = completion(row.startedAt, row.expectedDeliveryAt)?.overdue ?: row.overdue) },
        onClick = onClick,
    )
}
