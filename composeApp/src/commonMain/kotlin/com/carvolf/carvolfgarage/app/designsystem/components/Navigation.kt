package com.carvolf.carvolfgarage.app.designsystem.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.carvolf.carvolfgarage.app.designsystem.CvIcons
import com.carvolf.carvolfgarage.app.designsystem.CvTheme
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvControlSize
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvIconSize
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvMotion
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvRadius
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvSpacing
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvStroke
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvType

/*
 * Navigation: the top bar, bottom navigation and the two Ghost-UI tab looks.
 *
 * - Primary tabs ([TabStyle.Underline]) split a screen into its main sections: labels in muted text, the
 *   active one blue with a 2dp bar that slides to it, on a hairline the width of the row.
 * - Secondary tabs ([TabStyle.Segmented], .cn-tabs-list) switch views of one list: a 40dp muted track with
 *   a 3dp inset, the active item on the surface.
 * Filters are chips, not tabs.
 */

data class CvTab(val label: String, val count: Int? = null)

enum class TabStyle { Underline, Segmented }

@Composable
fun CvTabs(
    tabs: List<CvTab>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    style: TabStyle = TabStyle.Underline,
) {
    when (style) {
        TabStyle.Underline -> UnderlineTabs(tabs, selectedIndex, onSelect, modifier)
        TabStyle.Segmented -> SegmentedTabs(tabs, selectedIndex, onSelect, modifier)
    }
}

@Composable
private fun UnderlineTabs(tabs: List<CvTab>, selectedIndex: Int, onSelect: (Int) -> Unit, modifier: Modifier) {
    val colors = CvTheme.colors
    val density = LocalDensity.current
    val bounds = remember { mutableStateMapOf<Int, Pair<Dp, Dp>>() }
    val target = bounds[selectedIndex]
    val x by animateDpAsState(target?.first ?: 0.dp, tween(CvMotion.medium, easing = CvMotion.easeOut))
    val w by animateDpAsState(target?.second ?: 0.dp, tween(CvMotion.medium, easing = CvMotion.easeOut))
    Box(modifier.fillMaxWidth().background(colors.surface)) {
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).selectableGroup()) {
            tabs.forEachIndexed { index, tab ->
                val selected = index == selectedIndex
                Box(
                    Modifier
                        .heightIn(min = CvControlSize.lg)
                        .onGloballyPositioned { with(density) { bounds[index] = it.positionInParent().x.toDp() to it.size.width.toDp() } }
                        .selectable(selected, role = Role.Tab, onClick = { onSelect(index) })
                        .padding(horizontal = CvSpacing.lg),
                    contentAlignment = Alignment.Center,
                ) {
                    TabLabel(tab, if (selected) colors.primary else colors.textMuted)
                }
            }
        }
        Box(Modifier.align(Alignment.BottomStart).fillMaxWidth().height(CvStroke.hairline).background(colors.border))
        if (target != null) Box(Modifier.align(Alignment.BottomStart).offset(x = x).width(w).height(CvStroke.focus).background(colors.primary))
    }
}

@Composable
private fun SegmentedTabs(tabs: List<CvTab>, selectedIndex: Int, onSelect: (Int) -> Unit, modifier: Modifier) {
    val colors = CvTheme.colors
    Row(
        modifier.height(CvControlSize.md).background(colors.muted, CvRadius.controlShape).padding(3.dp).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(CvSpacing.xxs),
    ) {
        tabs.forEachIndexed { index, tab ->
            val selected = index == selectedIndex
            Box(
                Modifier.weight(1f).fillMaxHeight()
                    .then(if (selected) Modifier.background(colors.surface, CvRadius.xsShape).border(CvStroke.hairline, colors.border, CvRadius.xsShape) else Modifier)
                    .selectable(selected, role = Role.Tab, onClick = { onSelect(index) })
                    .padding(horizontal = CvSpacing.md),
                contentAlignment = Alignment.Center,
            ) {
                TabLabel(tab, if (selected) colors.textPrimary else colors.textMuted)
            }
        }
    }
}

@Composable
private fun TabLabel(tab: CvTab, color: androidx.compose.ui.graphics.Color) {
    Row(horizontalArrangement = Arrangement.spacedBy(CvSpacing.inline), verticalAlignment = Alignment.CenterVertically) {
        Text(tab.label, style = CvType.label, color = color, maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (tab.count != null) Text(tab.count.toString(), style = CvType.label.copy(fontFeatureSettings = "tnum"), color = CvTheme.colors.textMuted)
    }
}

/**
 * The screen's top bar: surface fill, a hairline under it (none when [CvTabs] follow and draw their own),
 * an optional Back button, the title, and up to two actions at the end (more go in a CvOverflowMenu).
 */
@Composable
fun CvTopBar(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    subtitle: String? = null,
    monoTitle: Boolean = false,
    divider: Boolean = true,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val colors = CvTheme.colors
    Column(modifier.fillMaxWidth().background(colors.surface).windowInsetsPadding(WindowInsets.statusBars)) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(start = if (onBack != null) CvSpacing.xs else CvSpacing.page, end = CvSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onBack != null) CvIconButton(CvIcons.ArrowLeft, "Back", onClick = onBack)
            Column(Modifier.weight(1f).padding(start = if (onBack != null) CvSpacing.xs else 0.dp)) {
                Text(
                    title,
                    style = if (monoTitle) CvType.codeLarge else CvType.h3,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.semantics { heading() },
                )
                if (subtitle != null) Text(subtitle, style = CvType.bodySmall, color = colors.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Row(verticalAlignment = Alignment.CenterVertically, content = actions)
        }
        if (divider) Box(Modifier.fillMaxWidth().height(CvStroke.hairline).background(colors.border))
    }
}

data class CvNavItem(val label: String, val icon: ImageVector)

/** Bottom navigation for the app's top-level sections (two to five). The current one is blue. */
@Composable
fun CvBottomNav(items: List<CvNavItem>, selectedIndex: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val colors = CvTheme.colors
    Column(modifier.fillMaxWidth().background(colors.surface)) {
        Box(Modifier.fillMaxWidth().height(CvStroke.hairline).background(colors.border))
        Row(Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.navigationBars).height(64.dp).selectableGroup()) {
            items.forEachIndexed { index, item ->
                val selected = index == selectedIndex
                val tint = if (selected) colors.primary else colors.textMuted
                Column(
                    Modifier.weight(1f).fillMaxHeight().selectable(selected, role = Role.Tab, onClick = { onSelect(index) }),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box(
                        Modifier.size(width = 48.dp, height = 28.dp)
                            .then(if (selected) Modifier.background(colors.primarySubtle, CvRadius.controlShape) else Modifier),
                        contentAlignment = Alignment.Center,
                    ) { Icon(item.icon, contentDescription = null, tint = tint, modifier = Modifier.size(CvIconSize.md)) }
                    Spacer(Modifier.height(CvSpacing.xs))
                    Text(item.label, style = CvType.labelSmall, color = tint)
                }
            }
        }
    }
}
