package com.carvolf.carvolfbms.app.jobs

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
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
import com.carvolf.carvolfbms.app.ui.WorkOrderBadge
import com.carvolf.carvolfbms.app.ui.formatDateTime
import com.carvolf.carvolfbms.shared.api.JobCardRow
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
    Column(Modifier.fillMaxSize()) {
        // Primary tabs join the top bar: the bar drops its own hairline and the tabs draw theirs.
        GmTopBar("Jobs", divider = false) {
            // Only with job_sheets create, as the web's Create Job Card button.
            if (onCreate != null) GmButton("New", onClick = onCreate, leadingIcon = GmIcons.Plus, size = ButtonSize.Small)
        }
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
                else -> LazyColumn(Modifier.fillMaxSize()) {
                    state.error?.let { item { GmAlert(it, Modifier.padding(GmSpacing.page), tone = Tone.Error) } }
                    items(rows, key = { it.id }) { row ->
                        JobCardItem(row, onClick = { onOpen(row.id) })
                        GmDivider()
                    }
                }
            }
        }
    }
}

@Composable
private fun JobCardItem(row: JobCardRow, onClick: () -> Unit) {
    val due = formatDateTime(row.expectedDeliveryAt)
    GmListRow(
        title = row.registrationNo,
        titleStyle = GmType.code.copy(fontSize = GmType.bodyLarge.fontSize, lineHeight = GmType.bodyLarge.lineHeight),
        titleTrailing = { WorkOrderBadge(row.status) },
        description = "${row.vehicle} · ${row.customerName}",
        meta = listOfNotNull(row.number, row.engineer, row.bay, due?.let { if (row.overdue) "Overdue · due $it" else "Due $it" }).joinToString(" · "),
        metaIsError = row.overdue,
        onClick = onClick,
    )
}
