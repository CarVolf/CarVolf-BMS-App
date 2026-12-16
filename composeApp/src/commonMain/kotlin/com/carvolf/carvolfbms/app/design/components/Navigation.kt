@file:OptIn(ExperimentalMaterial3Api::class)

package com.carvolf.carvolfbms.app.design.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Badge
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.carvolf.carvolfbms.app.design.theme.Spacing
import com.carvolf.carvolfbms.app.design.theme.mono
import com.carvolf.carvolfbms.app.design.theme.tabular

/*
 * Navigation: the screen's top bar and tabs. Primary tabs split a screen into its main sections; segmented tabs
 * switch views of one list. Filters are chips, not tabs.
 */

/**
 * Screens show no heading: the bottom navigation and the screen's own content say where you are. Set to true to
 * bring back the title and subtitle text in every [ScreenTopBar].
 */
private const val SHOW_SCREEN_TITLES = false

/**
 * The screen's top bar: Back and up to two actions (more go in an [OverflowMenu]). [title] names the screen for
 * screen readers only (not drawn); with no Back button and no actions the bar has no height. No status-bar inset.
 */
@Composable
fun ScreenTopBar(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    subtitle: String? = null,
    monoTitle: Boolean = false,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val colorScheme = MaterialTheme.colorScheme
    if (onBack != null || SHOW_SCREEN_TITLES) {
        TopAppBar(
            title = {
                if (SHOW_SCREEN_TITLES) TopBarTitle(title, subtitle, monoTitle)
            },
            modifier = modifier.semantics { paneTitle = title },
            navigationIcon = {
                if (onBack != null) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
                    }
                }
            },
            actions = actions,
            windowInsets = WindowInsets(0),
            colors = TopAppBarDefaults.topAppBarColors(containerColor = colorScheme.surface),
        )
    } else {
        // No Back button: a compact row that holds only the actions, and has no height without them.
        Surface(modifier.fillMaxWidth().semantics { paneTitle = title }, color = colorScheme.surface) {
            Row(
                Modifier.fillMaxWidth().padding(start = Spacing.screen, end = Spacing.xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Spacer(Modifier.weight(1f))
                Row(verticalAlignment = Alignment.CenterVertically, content = actions)
            }
        }
    }
}

@Composable
private fun TopBarTitle(title: String, subtitle: String?, monoTitle: Boolean) {
    val typography = MaterialTheme.typography
    Column {
        Text(
            title,
            style = if (monoTitle) typography.titleLarge.mono() else typography.titleLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.semantics { heading() },
        )
        if (subtitle != null) {
            Text(
                subtitle,
                style = typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** One tab of [AppTabs]; [count] shows as a badge beside the label. */
data class TabItem(val label: String, val count: Int? = null)

/**
 * Tabs with optional counts: a [PrimaryScrollableTabRow] for a screen's main sections, or, with [segmented], a
 * [SingleChoiceSegmentedButtonRow] sharing the width to switch views of one list.
 */
@Composable
fun AppTabs(
    tabs: List<TabItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    segmented: Boolean = false,
) {
    if (tabs.isEmpty()) return
    val selected = selectedIndex.coerceIn(0, tabs.lastIndex)
    if (segmented) {
        SingleChoiceSegmentedButtonRow(modifier.fillMaxWidth()) {
            tabs.forEachIndexed { index, tab ->
                SegmentedButton(
                    selected = index == selected,
                    onClick = { onSelect(index) },
                    shape = SegmentedButtonDefaults.itemShape(index, tabs.size),
                    label = { TabLabel(tab) },
                )
            }
        }
    } else {
        PrimaryScrollableTabRow(
            selectedTabIndex = selected,
            modifier = modifier.fillMaxWidth(),
            containerColor = MaterialTheme.colorScheme.surface,
            edgePadding = 0.dp,
        ) {
            tabs.forEachIndexed { index, tab ->
                Tab(
                    selected = index == selected,
                    onClick = { onSelect(index) },
                    text = { TabLabel(tab) },
                    // Material 3 tabs: the current one in primary, the others in onSurfaceVariant.
                    selectedContentColor = MaterialTheme.colorScheme.primary,
                    unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun TabLabel(tab: TabItem) {
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs), verticalAlignment = Alignment.CenterVertically) {
        Text(tab.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (tab.count != null) {
            Badge(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ) {
                Text(tab.count.toString(), style = MaterialTheme.typography.labelSmall.tabular())
            }
        }
    }
}
