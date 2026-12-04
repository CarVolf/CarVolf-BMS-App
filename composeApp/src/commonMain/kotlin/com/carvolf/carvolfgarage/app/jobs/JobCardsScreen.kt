package com.carvolf.carvolfgarage.app.jobs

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
import com.carvolf.carvolfgarage.app.designsystem.components.CvAlert
import com.carvolf.carvolfgarage.app.designsystem.components.CvDivider
import com.carvolf.carvolfgarage.app.designsystem.components.CvEmptyState
import com.carvolf.carvolfgarage.app.designsystem.components.CvErrorState
import com.carvolf.carvolfgarage.app.designsystem.components.CvListRow
import com.carvolf.carvolfgarage.app.designsystem.components.CvListSkeleton
import com.carvolf.carvolfgarage.app.designsystem.components.CvTab
import com.carvolf.carvolfgarage.app.designsystem.components.CvTabs
import com.carvolf.carvolfgarage.app.designsystem.components.CvTopBar
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvSpacing
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvType
import com.carvolf.carvolfgarage.app.designsystem.tokens.Tone
import com.carvolf.carvolfgarage.app.ui.WorkOrderBadge
import com.carvolf.carvolfgarage.app.ui.formatDateTime
import com.carvolf.carvolfgarage.shared.api.JobCardRow
import org.koin.compose.viewmodel.koinViewModel

private val SCOPES = listOf(JobScope.Mine to CvTab("My Jobs"), JobScope.All to CvTab("All Open"))

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobCardsScreen(onOpen: (String) -> Unit, viewModel: JobCardsViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LifecycleResumeEffect(viewModel) {
        viewModel.reloadQuietly()
        onPauseOrDispose {}
    }
    Column(Modifier.fillMaxSize()) {
        // Primary tabs join the top bar: the bar drops its own hairline and the tabs draw theirs.
        CvTopBar("Jobs", divider = false)
        CvTabs(
            tabs = SCOPES.map { it.second },
            selectedIndex = SCOPES.indexOfFirst { it.first == state.scope },
            onSelect = { viewModel.select(SCOPES[it].first) },
        )
        PullToRefreshBox(isRefreshing = state.refreshing, onRefresh = viewModel::refresh, modifier = Modifier.fillMaxSize()) {
            val rows = state.page?.rows
            when {
                state.loading && rows == null -> CvListSkeleton()
                state.error != null && rows == null -> CvErrorState(state.error!!, onRetry = viewModel::refresh)
                rows.isNullOrEmpty() -> CvEmptyState(
                    if (state.scope == JobScope.Mine) "No open job cards assigned to you. Pull down to check again." else "No open job cards at this branch.",
                )
                else -> LazyColumn(Modifier.fillMaxSize()) {
                    state.error?.let { item { CvAlert(it, Modifier.padding(CvSpacing.page), tone = Tone.Error) } }
                    items(rows, key = { it.id }) { row ->
                        JobCardItem(row, onClick = { onOpen(row.id) })
                        CvDivider()
                    }
                }
            }
        }
    }
}

@Composable
private fun JobCardItem(row: JobCardRow, onClick: () -> Unit) {
    val due = formatDateTime(row.expectedDeliveryAt)
    CvListRow(
        title = row.registrationNo,
        titleStyle = CvType.code.copy(fontSize = CvType.bodyLarge.fontSize, lineHeight = CvType.bodyLarge.lineHeight),
        titleTrailing = { WorkOrderBadge(row.status) },
        description = "${row.vehicle} · ${row.customerName}",
        meta = listOfNotNull(row.number, row.engineer, row.bay, due?.let { if (row.overdue) "Overdue · due $it" else "Due $it" }).joinToString(" · "),
        metaIsError = row.overdue,
        onClick = onClick,
    )
}
