package com.carvolf.carvolfgarage.app.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.carvolf.carvolfgarage.app.designsystem.CvTheme
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvLayout
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvSpacing
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvType

/*
 * Page layout. Every screen is a CvPage: top bar, optional bottom bar (navigation or a sticky action bar),
 * toasts, and content on the page background, capped at 840dp and centred on tablets so lines never run
 * too wide. Sections inside are 16dp apart with a 16dp page margin.
 */

/**
 * @param systemBarInsets keeps content clear of the system navigation bar when there is no bottom bar.
 *   Pass false only for a shell whose child screens handle the insets themselves (the tabbed root).
 */
@Composable
fun CvPage(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    toasts: SnackbarHostState? = null,
    systemBarInsets: Boolean = true,
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        modifier = modifier,
        topBar = topBar,
        bottomBar = bottomBar,
        snackbarHost = { if (toasts != null) CvToastHost(toasts) },
        containerColor = CvTheme.colors.background,
        contentColor = CvTheme.colors.textPrimary,
        contentWindowInsets = if (systemBarInsets) WindowInsets.navigationBars.only(WindowInsetsSides.Bottom) else WindowInsets(0),
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            Box(Modifier.widthIn(max = CvLayout.contentMaxWidth).fillMaxSize()) {
                content(PaddingValues(CvSpacing.page))
            }
        }
    }
}

/** Scrolling page body: sections 16dp apart inside the page margin. For long lists use a LazyColumn. */
@Composable
fun CvPageColumn(modifier: Modifier = Modifier, maxWidth: Dp = CvLayout.contentMaxWidth, content: @Composable ColumnScope.() -> Unit) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier.widthIn(max = maxWidth).fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(CvSpacing.page),
            verticalArrangement = Arrangement.spacedBy(CvSpacing.section),
            content = content,
        )
    }
}

/**
 * The sticky bar at the bottom of a task screen (job card steps, QC, a form's Save). Buttons fill the bar
 * equally on phones; the primary action is last.
 */
@Composable
fun CvActionBar(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    val colors = CvTheme.colors
    Column(modifier.fillMaxWidth().background(colors.surface)) {
        CvDivider()
        Row(
            Modifier.fillMaxWidth().navigationBarsPadding().padding(CvSpacing.page),
            horizontalArrangement = Arrangement.spacedBy(CvSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}

/* Tables. Ghost-UI's .cn-table on tablets (44dp header in muted medium text, 20dp cell padding, hairline
 * rows); on phones the same data stacks into rows, one card-width row per item, so nothing scrolls sideways. */

enum class CellAlign { Start, End }

/**
 * @param weight share of the row on tablets.
 * @param align End for numbers and money; text stays at the start.
 */
data class CvColumn<T>(
    val header: String,
    val weight: Float = 1f,
    val align: CellAlign = CellAlign.Start,
    val text: (T) -> String,
    val mono: Boolean = false,
    val numeric: Boolean = false,
)

/**
 * A responsive table. From 600dp wide: a real table. Below: each item as a stacked row, the first column as
 * its title and the rest as label–value lines, or your own [compactRow].
 */
@Composable
fun <T> CvTable(
    items: List<T>,
    columns: List<CvColumn<T>>,
    key: (T) -> Any,
    modifier: Modifier = Modifier,
    onRowClick: ((T) -> Unit)? = null,
    compactRow: (@Composable (T) -> Unit)? = null,
) {
    val colors = CvTheme.colors
    BoxWithConstraints(modifier.fillMaxWidth()) {
        if (maxWidth >= CvLayout.compact) {
            Column {
                Row(Modifier.fillMaxWidth().heightIn(min = TableHeaderHeight), verticalAlignment = Alignment.CenterVertically) {
                    columns.forEach { col ->
                        Text(
                            col.header, style = CvType.label, color = colors.textMuted, maxLines = 1,
                            textAlign = if (col.align == CellAlign.End) TextAlign.End else TextAlign.Start,
                            modifier = Modifier.weight(col.weight).padding(horizontal = CvSpacing.xl),
                        )
                    }
                }
                CvDivider()
                items.forEach { item ->
                    key(key(item)) {
                        Row(
                            Modifier.fillMaxWidth().then(if (onRowClick != null) Modifier.clickable { onRowClick(item) } else Modifier)
                                .padding(vertical = CvSpacing.md),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            columns.forEach { col ->
                                Text(
                                    col.text(item),
                                    style = when {
                                        col.mono -> CvType.code.copy(fontWeight = CvType.body.fontWeight)
                                        col.numeric -> CvType.numeric
                                        else -> CvType.body
                                    },
                                    color = colors.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis,
                                    textAlign = if (col.align == CellAlign.End) TextAlign.End else TextAlign.Start,
                                    modifier = Modifier.weight(col.weight).padding(horizontal = CvSpacing.xl),
                                )
                            }
                        }
                        CvDivider()
                    }
                }
            }
        } else {
            Column {
                items.forEach { item ->
                    key(key(item)) {
                        if (compactRow != null) compactRow(item) else Column(
                            Modifier.fillMaxWidth().then(if (onRowClick != null) Modifier.clickable { onRowClick(item) } else Modifier)
                                .padding(horizontal = CvSpacing.rowHorizontal, vertical = CvSpacing.rowVertical),
                            verticalArrangement = Arrangement.spacedBy(CvSpacing.xs),
                        ) {
                            val first = columns.first()
                            Text(first.text(item), style = if (first.mono) CvType.code else CvType.label, color = colors.textPrimary)
                            columns.drop(1).forEach { col -> CvKeyValue(col.header, col.text(item), mono = col.mono, numeric = col.numeric) }
                        }
                        CvDivider()
                    }
                }
            }
        }
    }
}

private val TableHeaderHeight = 44.dp
