package com.carvolf.carvolfbms.app.design.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.carvolf.carvolfbms.app.design.theme.Spacing
import com.carvolf.carvolfbms.app.design.theme.Widths
import com.carvolf.carvolfbms.app.design.theme.mono
import com.carvolf.carvolfbms.app.design.theme.tabular

/*
 * Screen layout. Every screen is an AppScreen: top bar, optional bottom bar (navigation or a sticky action bar),
 * snackbars and content on the background colour, capped at 840dp and centred on tablets so lines never run too
 * wide. Sections inside are 16dp apart with a 16dp screen margin.
 */

/**
 * A screen: Material 3 [Scaffold] on the background colour, content capped at [Widths.content] and centred.
 * [systemBarInsets] keeps content clear of the navigation bar; pass false only for a shell whose children handle insets.
 */
@Composable
fun AppScreen(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    snackbarHostState: SnackbarHostState? = null,
    systemBarInsets: Boolean = true,
    drawBehindBottomBar: Boolean = false,
    content: @Composable (PaddingValues) -> Unit,
) {
    // Room a floating bottom bar further out takes over this screen (see drawBehindBottomBar): kept clear for the
    // floating action button, snackbars and the end of the content.
    val clearance = LocalBottomBarClearance.current
    Scaffold(
        modifier = modifier,
        topBar = topBar,
        bottomBar = bottomBar,
        floatingActionButton = { Box(Modifier.padding(bottom = clearance)) { floatingActionButton() } },
        snackbarHost = { snackbarHostState?.let { SnackbarHost(it, Modifier.padding(bottom = clearance)) } },
        containerColor = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
        contentWindowInsets = if (systemBarInsets) WindowInsets.navigationBars.only(WindowInsetsSides.Bottom) else WindowInsets(0),
    ) { padding ->
        val layoutDirection = LocalLayoutDirection.current
        val bottomBarHeight = padding.calculateBottomPadding()
        // Drawing behind the bottom bar: the content runs to the bottom of the screen, under the (floating,
        // transparent-around) bar, and screens inside keep the bar's height clear at their end.
        val contentPadding = if (drawBehindBottomBar) {
            PaddingValues(start = padding.calculateStartPadding(layoutDirection), top = padding.calculateTopPadding(), end = padding.calculateEndPadding(layoutDirection))
        } else padding
        CompositionLocalProvider(LocalBottomBarClearance provides if (drawBehindBottomBar) bottomBarHeight else clearance) {
            Box(Modifier.fillMaxSize().padding(contentPadding), contentAlignment = Alignment.TopCenter) {
                Box(Modifier.widthIn(max = Widths.content).fillMaxSize()) {
                    content(PaddingValues(start = Spacing.screen, top = Spacing.screen, end = Spacing.screen, bottom = Spacing.screen + LocalBottomBarClearance.current))
                }
            }
        }
    }
}

/**
 * The height of a floating bottom bar that the screen draws behind ([AppScreen]'s drawBehindBottomBar): scrolling
 * content adds it at its end so the last item can scroll clear of the bar. Zero elsewhere.
 */
val LocalBottomBarClearance = compositionLocalOf { 0.dp }

/**
 * A scrolling screen body: [Spacing.screen] margins, [Spacing.section] between children. For long lists use a
 * LazyColumn. [fabClearance] adds room at the bottom so the last section scrolls clear of a floating action button.
 */
@Composable
fun ScreenColumn(
    modifier: Modifier = Modifier,
    maxWidth: Dp = Widths.content,
    fabClearance: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier.widthIn(max = maxWidth).fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = Spacing.screen,
                    top = Spacing.screen,
                    end = Spacing.screen,
                    bottom = (if (fabClearance) FabClearance else Spacing.screen) + LocalBottomBarClearance.current,
                ),
            verticalArrangement = Arrangement.spacedBy(Spacing.section),
            content = content,
        )
    }
}

/** Room under the last item of a screen with a floating action button (56dp FAB + 16dp margins on each side). */
val FabClearance = 88.dp

/* Tables: a real table from 600dp wide; on phones the same data stacks into rows, one per item, so nothing
 * scrolls sideways. */

/** Cell alignment: [End] for numbers and money; text stays at the [Start]. */
enum class CellAlign { Start, End }

/**
 * A [DataTable] column. [weight] is its share of the row on tablets; [mono] for codes, [numeric] for figures.
 */
data class TableColumn<T>(
    val header: String,
    val weight: Float = 1f,
    val align: CellAlign = CellAlign.Start,
    val text: (T) -> String,
    val mono: Boolean = false,
    val numeric: Boolean = false,
)

/**
 * A responsive table. From 600dp wide: a real table. Below: each item as a stacked row, the first column as its
 * title and the rest as [KeyValueRow]s, or your own [compactRow].
 */
@Composable
fun <T> DataTable(
    items: List<T>,
    columns: List<TableColumn<T>>,
    key: (T) -> Any,
    modifier: Modifier = Modifier,
    onRowClick: ((T) -> Unit)? = null,
    compactRow: (@Composable (T) -> Unit)? = null,
) {
    val colorScheme = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    BoxWithConstraints(modifier.fillMaxWidth()) {
        if (maxWidth >= Widths.compact) {
            Column {
                Row(Modifier.fillMaxWidth().heightIn(min = TableHeaderHeight), verticalAlignment = Alignment.CenterVertically) {
                    columns.forEach { col ->
                        Text(
                            col.header,
                            style = typography.labelLarge,
                            color = colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            textAlign = if (col.align == CellAlign.End) TextAlign.End else TextAlign.Start,
                            modifier = Modifier.weight(col.weight).padding(horizontal = Spacing.sm),
                        )
                    }
                }
                HorizontalDivider()
                items.forEach { item ->
                    key(key(item)) {
                        Row(
                            Modifier.fillMaxWidth()
                                .then(if (onRowClick != null) Modifier.clickable { onRowClick(item) } else Modifier)
                                .padding(vertical = Spacing.sm),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            columns.forEach { col ->
                                Text(
                                    col.text(item),
                                    style = when {
                                        col.mono -> typography.bodyMedium.mono()
                                        col.numeric -> typography.bodyMedium.tabular()
                                        else -> typography.bodyMedium
                                    },
                                    color = colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = if (col.align == CellAlign.End) TextAlign.End else TextAlign.Start,
                                    modifier = Modifier.weight(col.weight).padding(horizontal = Spacing.sm),
                                )
                            }
                        }
                        HorizontalDivider()
                    }
                }
            }
        } else {
            Column {
                items.forEach { item ->
                    key(key(item)) {
                        if (compactRow != null) {
                            compactRow(item)
                        } else {
                            Column(
                                Modifier.fillMaxWidth()
                                    .then(if (onRowClick != null) Modifier.clickable { onRowClick(item) } else Modifier)
                                    .padding(horizontal = Spacing.sm, vertical = Spacing.sm),
                                verticalArrangement = Arrangement.spacedBy(Spacing.xs),
                            ) {
                                val first = columns.first()
                                Text(
                                    first.text(item),
                                    style = if (first.mono) typography.bodyLarge.mono() else typography.bodyLarge,
                                    color = colorScheme.onSurface,
                                )
                                columns.drop(1).forEach { col ->
                                    KeyValueRow(col.header, col.text(item), mono = col.mono, numeric = col.numeric)
                                }
                            }
                        }
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}

private val TableHeaderHeight = 44.dp
