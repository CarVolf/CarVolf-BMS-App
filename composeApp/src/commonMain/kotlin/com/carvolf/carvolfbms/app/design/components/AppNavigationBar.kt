package com.carvolf.carvolfbms.app.design.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp

/** One destination in [AppNavigationBar]: [icon] (line) when not selected, [selectedIcon] (filled) when selected. */
@Immutable
data class NavBarItem(val label: String, val icon: ImageVector, val selectedIcon: ImageVector)

/*
 * Measurements from the CarVolf navigation bar design (Desktop/Navigation Bar.svg), in dp: the bar is a 75dp pill;
 * the selected tab's notch dips 34dp into it; the bubble is 54dp, its top 24.5dp above the bar; line icons are 24dp
 * with their centre 31dp below the bar's top; labels sit under them.
 */
private val BarHeight = 75.dp
/** The bar's corners: 12dp, a rounded rectangle rather than a pill. */
private val BarCorner = 12.dp
private val BubbleRise = 24.5.dp
private val BubbleSize = 54.dp
private val IconTop = 19.dp
private val SidePadding = 8.dp

/**
 * The app's bottom navigation, from the CarVolf navigation bar design: a bar with 12dp corners in the surface colour,
 * full width and sitting flush on the phone's navigation area (filled in the same colour), with a soft shadow. The selected
 * destination rises into a round primary bubble with a soft glow that floats in a notch in the bar, its filled icon
 * in onPrimary; the notch and bubble slide to the tab you choose. Only the selected destination shows its label, in
 * primary, under its place in the bar; the others show their line icon alone. The bar draws above the phone's navigation bar, with that space below it.
 */
@Composable
fun AppNavigationBar(
    destinations: List<NavBarItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val muted = colors.onSurfaceVariant.copy(alpha = 0.72f)
    Column(modifier.fillMaxWidth()) {
        BoxWithConstraints(Modifier.fillMaxWidth().height(BubbleRise + BarHeight)) {
            val count = destinations.size.coerceAtLeast(1)
            val slot = (maxWidth - SidePadding * 2) / count
            val target = SidePadding + slot * selectedIndex.coerceIn(0, count - 1) + slot / 2
            val center by animateDpAsState(target, tween(durationMillis = 260), label = "navNotch")
            val density = LocalDensity.current
            Canvas(Modifier.matchParentSize()) {
                val bar = barShape(size.width, size.height, with(density) { center.toPx() }, density)
                // A soft shadow under the bar, 6% black at its darkest: Android 11 can't cast one from a notched shape, so it's drawn as
                // widening, fading strokes a little below the bar, then the bar on top.
                translate(top = 2.dp.toPx()) {
                    for (step in 1..6) drawPath(bar, Color.Black.copy(alpha = 0.01f), style = Stroke(width = (step * 3).dp.toPx()))
                }
                drawPath(bar, colors.surface)
            }
            // The bubble: the bar's colour, floating in the notch, with the selected tab's filled icon.
            if (selectedIndex in destinations.indices) {
                Box(
                    Modifier
                        .offset(x = center - BubbleSize / 2)
                        .size(BubbleSize)
                        .shadow(12.dp, CircleShape, ambientColor = colors.primary, spotColor = colors.primary)
                        .background(colors.primary, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(destinations[selectedIndex].selectedIcon, contentDescription = null, tint = colors.onPrimary, modifier = Modifier.size(24.dp))
                }
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(BarHeight)
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = SidePadding)
                    .selectableGroup(),
                verticalAlignment = Alignment.Top,
            ) {
                destinations.forEachIndexed { index, destination ->
                    val selected = index == selectedIndex
                    Column(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .selectable(
                                selected = selected,
                                onClick = { onSelect(index) },
                                role = Role.Tab,
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            )
                            .semantics { contentDescription = destination.label }
                            .padding(top = IconTop),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        if (selected) {
                            // The selected icon lives in the bubble; only the selected tab shows its label, here.
                            Spacer(Modifier.size(24.dp))
                            Text(
                                destination.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.primary,
                                maxLines = 1,
                                modifier = Modifier.padding(top = 4.dp),
                            )
                        } else {
                            // Icon only, centred in the bar.
                            Icon(destination.icon, contentDescription = null, tint = muted, modifier = Modifier.padding(top = 6.5.dp).size(24.dp))
                        }
                    }
                }
            }
        }
        // The phone's navigation area below, in the bar's colour, so the bar sits flush on it.
        Spacer(Modifier.fillMaxWidth().background(colors.surface).windowInsetsBottomHeight(WindowInsets.navigationBars))
    }
}

/**
 * The bar: a rounded rectangle ([BarCorner]) [BarHeight] tall along the bottom of the area, minus the notch around [center]. The notch is the
 * design's curve: 34dp deep and about 103dp wide, its shoulders easing into the bar's top. Cutting it out of the
 * rectangle keeps both right when the selected tab sits near a corner.
 */
private fun barShape(width: Float, height: Float, center: Float, density: Density): Path = with(density) {
    val top = height - BarHeight.toPx()
    val radius = BarCorner.toPx()
    // Rounded at the top only: the bottom edge meets the phone's navigation area.
    val corner = CornerRadius(radius, radius)
    val pill = Path().apply { addRoundRect(RoundRect(0f, top, width, height, topLeftCornerRadius = corner, topRightCornerRadius = corner, bottomRightCornerRadius = CornerRadius.Zero, bottomLeftCornerRadius = CornerRadius.Zero)) }
    fun x(dx: Float) = center + dx.dp.toPx()
    fun y(dy: Float) = top + dy.dp.toPx()
    val notch = Path().apply {
        moveTo(x(-51.5f), top - 1f)
        lineTo(x(-51.5f), y(0f))
        cubicTo(x(-42.3f), y(0f), x(-35.13f), y(7.73f), x(-30.71f), y(15.8f))
        cubicTo(x(-24.77f), y(26.64f), x(-13.24f), y(34f), x(0f), y(34f))
        cubicTo(x(13.24f), y(34f), x(24.77f), y(26.64f), x(30.71f), y(15.8f))
        cubicTo(x(35.13f), y(7.73f), x(42.3f), y(0f), x(51.5f), y(0f))
        lineTo(x(51.5f), top - 1f)
        close()
    }
    Path().apply { op(pill, notch, PathOperation.Difference) }
}
