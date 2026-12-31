package com.carvolf.carvolfbms.app.staff

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carvolf.carvolfbms.app.ghostm.GmIcons
import com.carvolf.carvolfbms.app.ghostm.GmTheme
import com.carvolf.carvolfbms.app.ghostm.components.AvatarSize
import com.carvolf.carvolfbms.app.ghostm.components.ButtonSize
import com.carvolf.carvolfbms.app.ghostm.components.ButtonVariant
import com.carvolf.carvolfbms.app.ghostm.components.GmAlert
import com.carvolf.carvolfbms.app.ghostm.components.GmAvatar
import com.carvolf.carvolfbms.app.ghostm.components.GmCard
import com.carvolf.carvolfbms.app.ghostm.components.GmEmptyState
import com.carvolf.carvolfbms.app.ghostm.components.GmErrorState
import com.carvolf.carvolfbms.app.ghostm.components.GmFilterChip
import com.carvolf.carvolfbms.app.ghostm.components.GmIconButton
import com.carvolf.carvolfbms.app.ghostm.components.GmListRow
import com.carvolf.carvolfbms.app.ghostm.components.GmListSkeleton
import com.carvolf.carvolfbms.app.ghostm.components.GmSearchField
import com.carvolf.carvolfbms.app.ghostm.components.GmTopBar
import com.carvolf.carvolfbms.app.ghostm.components.LocalGmBottomBarClearance
import com.carvolf.carvolfbms.app.ghostm.tokens.GmSpacing
import com.carvolf.carvolfbms.app.ghostm.tokens.GmType
import com.carvolf.carvolfbms.app.ghostm.tokens.Tone
import com.carvolf.carvolfbms.app.ui.StatusBadge
import com.carvolf.carvolfbms.app.ui.Statuses
import com.carvolf.carvolfbms.app.ui.formatNumber
import com.carvolf.carvolfbms.shared.api.StaffMember
import com.carvolf.carvolfbms.shared.api.StaffStatusFilter
import org.koin.compose.viewmodel.koinViewModel

/** The Staff tab (Garage Admins), as the web's Staff list: search, the status filter and a call button. Read-only. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StaffScreen(viewModel: StaffViewModel = koinViewModel()) {
    val status by viewModel.status.collectAsStateWithLifecycle()
    val staff by viewModel.staff.collectAsStateWithLifecycle()
    val search = rememberTextFieldState()
    LaunchedEffect(search) { snapshotFlow { search.text.toString() }.collect(viewModel::search) }

    Column(Modifier.fillMaxSize()) {
        GmTopBar("Staff")
        // Search and filters stay put; below them the list, or, full height, the empty or error state.
        Column(Modifier.padding(start = GmSpacing.page, end = GmSpacing.page, top = GmSpacing.page), verticalArrangement = Arrangement.spacedBy(GmSpacing.md)) {
            GmSearchField(search, "Name, employee code or phone")
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                GmFilterChip("All", selected = status == null, onClick = { viewModel.select(null) })
                StaffStatusFilter.entries.forEach { f ->
                    GmFilterChip(Statuses.recordStatus.label(f.key), selected = status == f, onClick = { viewModel.select(f) })
                }
            }
        }
        val data = staff.data
        val filtered = status != null || search.text.isNotBlank()
        PullToRefreshBox(isRefreshing = staff.refreshing, onRefresh = viewModel::refresh, modifier = Modifier.weight(1f)) {
            when {
                data == null && staff.error != null && !staff.loading -> GmErrorState(staff.error!!, onRetry = viewModel::refresh)
                data == null -> GmListSkeleton()
                data.rows.isEmpty() && staff.error == null -> GmEmptyState(
                    if (filtered) "Try another name, code or phone, or clear the filter." else "Staff added on the website show here.",
                    title = if (filtered) "No staff match" else "No staff yet",
                    icon = GmIcons.Users,
                )
                else -> LazyColumn(
                    Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = GmSpacing.page, top = GmSpacing.page, end = GmSpacing.page, bottom = GmSpacing.page + LocalGmBottomBarClearance.current),
                    verticalArrangement = Arrangement.spacedBy(GmSpacing.stack),
                ) {
                    staff.error?.let { item { GmAlert(it, tone = Tone.Error) } }
                    items(data.rows, key = { it.id }) { StaffItem(it) }
                    if (data.total > data.rows.size) item {
                        Text(
                            "Showing ${data.rows.size} of ${formatNumber(data.total)}, by name. Search to find others.",
                            style = GmType.bodySmall, color = GmTheme.colors.textMuted,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StaffItem(s: StaffMember) {
    val phone = LocalUriHandler.current
    GmCard(contentPadding = false) {
        GmListRow(
            s.name,
            description = listOfNotNull(s.roleName, s.designation?.takeIf { it != s.roleName }).joinToString(" · ").ifEmpty { null },
            meta = listOfNotNull(s.employeeCode, s.branches).joinToString(" · "),
            leading = { GmAvatar(s.name, size = AvatarSize.Large) },
            titleTrailing = { StatusBadge(Statuses.recordStatus, s.status) },
            trailing = s.phone?.let { number ->
                { GmIconButton(GmIcons.Phone, "Call ${s.name}", onClick = { phone.openUri("tel:$number") }, variant = ButtonVariant.Outline, size = ButtonSize.Small) }
            },
        )
    }
}
