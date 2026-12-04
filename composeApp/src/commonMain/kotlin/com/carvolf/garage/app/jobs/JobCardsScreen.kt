package com.carvolf.garage.app.jobs

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carvolf.garage.app.ui.WorkOrderTag
import com.carvolf.garage.app.ui.formatDateTime
import com.carvolf.garage.shared.api.JobCardRow
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobCardsScreen(onOpen: (String) -> Unit, viewModel: JobCardsViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LifecycleResumeEffect(viewModel) {
        viewModel.reloadQuietly()
        onPauseOrDispose {}
    }
    Column(Modifier.fillMaxSize()) {
        PrimaryTabRow(selectedTabIndex = state.scope.ordinal) {
            Tab(state.scope == JobScope.Mine, onClick = { viewModel.select(JobScope.Mine) }, text = { Text("My Jobs") })
            Tab(state.scope == JobScope.All, onClick = { viewModel.select(JobScope.All) }, text = { Text("All Open") })
        }
        PullToRefreshBox(isRefreshing = state.refreshing, onRefresh = viewModel::refresh, modifier = Modifier.fillMaxSize()) {
            val rows = state.page?.rows
            when {
                state.loading && rows == null -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                state.error != null && rows == null -> Message(state.error!!, action = "Try Again", onAction = viewModel::refresh)
                rows.isNullOrEmpty() -> Message(
                    if (state.scope == JobScope.Mine) "No open job cards assigned to you. Pull down to check again." else "No open job cards at this branch.",
                )
                else -> LazyColumn(Modifier.fillMaxSize()) {
                    state.error?.let { item { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(16.dp)) } }
                    items(rows, key = { it.id }) { row ->
                        JobCardItem(row, onClick = { onOpen(row.id) })
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    }
                }
            }
        }
    }
}

@Composable
private fun JobCardItem(row: JobCardRow, onClick: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(row.registrationNo, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Medium, style = MaterialTheme.typography.bodyLarge)
            Box(Modifier.weight(1f))
            WorkOrderTag(row.status)
        }
        Text("${row.vehicle} · ${row.customerName}", style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
        val due = formatDateTime(row.expectedDeliveryAt)
        Text(
            listOfNotNull(row.number, row.engineer, row.bay, due?.let { if (row.overdue) "Overdue · due $it" else "Due $it" }).joinToString(" · "),
            style = MaterialTheme.typography.bodySmall,
            color = if (row.overdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
        )
    }
}

@Composable
internal fun Message(text: String, action: String? = null, onAction: () -> Unit = {}) {
    // Inside a scrollable so pull-to-refresh still works on an empty list.
    LazyColumn(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        item {
            Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(24.dp))
            if (action != null) TextButton(onClick = onAction) { Text(action) }
        }
    }
}
