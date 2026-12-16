package com.carvolf.carvolfbms.app.design.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.carvolf.carvolfbms.app.design.theme.carVolf

/** One destination in [AppNavigationBar]: [icon] when not selected, [selectedIcon] (the filled version) when selected. */
@Immutable
data class NavBarItem(val label: String, val icon: ImageVector, val selectedIcon: ImageVector)

private val BarHeight = 75.dp
private val BumpHeight = 32.dp
private val RaisedSize = 56.dp
/** The raised button's top, from the top of the bump (the design's 10dp). */
private val RaisedTop = 10.dp
private val NavIconSize = 24.dp

/**
 * The app's bottom navigation, from the CarVolf navigation bar design: a bar with a bump over one raised round
 * button ([raisedIndex], the app's main destination). The selected destination shows its filled icon and its label
 * in primary; the others show an outlined icon only. The raised button is primary in every state and shows its
 * filled icon when selected. The bar draws behind the phone's navigation bar.
 */
@Composable
fun AppNavigationBar(
    destinations: List<NavBarItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    raisedIndex: Int? = null,
) {
    val colors = MaterialTheme.colorScheme
    val edge = colors.outlineVariant
    // The bar and its bump, then the phone's own navigation-bar space below it in the same colour.
    Column(modifier.fillMaxWidth()) {
        BoxWithConstraints(Modifier.fillMaxWidth().height(BarHeight + BumpHeight)) {
            val slot = maxWidth / destinations.size.coerceAtLeast(1)
            val bumpCenter = raisedIndex?.let { slot * it + slot / 2 }
            val density = LocalDensity.current
            Canvas(Modifier.matchParentSize()) {
                val top = barPath(size.width, size.height, bumpCenter?.let { with(density) { it.toPx() } }, this, closed = false)
                val fill = barPath(size.width, size.height, bumpCenter?.let { with(density) { it.toPx() } }, this, closed = true)
                drawPath(fill, colors.surface)
                drawPath(top, edge, style = Stroke(width = 1.dp.toPx()))
            }
            Row(
                Modifier.fillMaxWidth().height(BarHeight).align(Alignment.BottomCenter).selectableGroup(),
                verticalAlignment = Alignment.Top,
            ) {
                destinations.forEachIndexed { index, destination ->
                    if (index == raisedIndex) {
                        Box(Modifier.weight(1f))
                    } else {
                        SideItem(destination, index == selectedIndex, onClick = { onSelect(index) }, modifier = Modifier.weight(1f))
                    }
                }
            }
            if (raisedIndex != null && bumpCenter != null) {
                RaisedItem(
                    destinations[raisedIndex], raisedIndex == selectedIndex, onClick = { onSelect(raisedIndex) },
                    modifier = Modifier.offset(x = bumpCenter - RaisedSize / 2, y = RaisedTop),
                )
            }
        }
        Spacer(Modifier.fillMaxWidth().background(colors.surface).windowInsetsBottomHeight(WindowInsets.navigationBars))
    }
}

@Composable
private fun SideItem(destination: NavBarItem, selected: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.carVolf.textPlaceholder
    Column(
        modifier
            .fillMaxHeight()
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.Tab,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = false, radius = 32.dp),
            )
            .semantics { contentDescription = destination.label }
            .padding(top = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(if (selected) destination.selectedIcon else destination.icon, contentDescription = null, tint = tint, modifier = Modifier.size(NavIconSize))
        if (selected) Text(destination.label, style = MaterialTheme.typography.labelMedium, color = tint, maxLines = 1)
    }
}

@Composable
private fun RaisedItem(destination: NavBarItem, selected: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val primary = MaterialTheme.colorScheme.primary
    Box(
        modifier
            .size(RaisedSize)
            .shadow(12.dp, CircleShape, ambientColor = primary, spotColor = primary)
            .background(primary, CircleShape)
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.Tab,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true),
            )
            .semantics { contentDescription = destination.label },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            if (selected) destination.selectedIcon else destination.icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(NavIconSize),
        )
    }
}

/**
 * The bar's outline, from the design: a flat top [BumpHeight] below the top of the area, rising in a smooth bump
 * (96dp wide, 32dp high) centred on [center] around the raised button. Open: just the top edge, for the hairline.
 * Closed: the whole filled shape. No bump when [center] is null.
 */
private fun barPath(width: Float, height: Float, center: Float?, density: Density, closed: Boolean): Path = with(density) {
    val path = Path()
    val top = BumpHeight.toPx()
    path.moveTo(0f, top)
    if (center != null) {
        fun x(dx: Float) = center + dx.dp.toPx()
        fun y(dy: Float) = dy.dp.toPx()
        path.lineTo(x(-48.316f), top)
        path.cubicTo(x(-41.179f), y(32f), x(-35.44f), y(26.422f), x(-32.27f), y(20.028f))
        path.cubicTo(x(-26.385f), y(8.159f), x(-14.146f), 0f, x(0f), 0f)
        path.cubicTo(x(14.146f), 0f, x(26.385f), y(8.159f), x(32.27f), y(20.028f))
        path.cubicTo(x(35.44f), y(26.422f), x(41.179f), y(32f), x(48.316f), y(32f))
    }
    path.lineTo(width, top)
    if (closed) {
        path.lineTo(width, height)
        path.lineTo(0f, height)
        path.close()
    }
    path
}
