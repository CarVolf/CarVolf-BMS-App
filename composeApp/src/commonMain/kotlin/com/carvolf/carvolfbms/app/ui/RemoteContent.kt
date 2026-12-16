package com.carvolf.carvolfbms.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.carvolf.carvolfbms.app.design.components.ErrorState
import com.carvolf.carvolfbms.app.design.components.InlineAlert
import com.carvolf.carvolfbms.app.design.components.ListSkeleton
import com.carvolf.carvolfbms.app.design.components.ScreenColumn
import com.carvolf.carvolfbms.app.design.theme.Spacing
import com.carvolf.carvolfbms.app.design.theme.Tone

/**
 * A scrolling page of [remote] data under [header] (a period or filter select, which stays usable while loading).
 * First load: a skeleton. Failure with nothing to show: the full-height error with Try Again. Otherwise the page,
 * with pull to refresh when [onRefresh] is set and a banner if the last refresh failed.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> RemotePage(
    remote: Remote<T>,
    onRetry: () -> Unit,
    onRefresh: (() -> Unit)? = null,
    header: @Composable ColumnScope.() -> Unit = {},
    content: @Composable ColumnScope.(T) -> Unit,
) {
    val data = remote.data
    if (data == null) {
        Column(Modifier.fillMaxSize()) {
            Column(Modifier.padding(start = Spacing.screen, end = Spacing.screen, top = Spacing.screen), verticalArrangement = Arrangement.spacedBy(Spacing.md), content = header)
            if (remote.error != null && !remote.loading) ErrorState(remote.error, onRetry = onRetry, modifier = Modifier.weight(1f))
            else ListSkeleton()
        }
        return
    }
    val page: @Composable () -> Unit = {
        ScreenColumn {
            header()
            remote.error?.let { InlineAlert(it, tone = Tone.Error) }
            content(data)
        }
    }
    if (onRefresh != null) PullToRefreshBox(isRefreshing = remote.refreshing, onRefresh = onRefresh, modifier = Modifier.fillMaxSize()) { page() }
    else page()
}
