package com.carvolf.carvolfbms.app.design.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.carvolf.carvolfbms.app.design.theme.IconSize
import com.carvolf.carvolfbms.app.design.theme.Spacing
import com.carvolf.carvolfbms.app.design.theme.Tone
import com.carvolf.carvolfbms.app.design.theme.Widths
import com.carvolf.carvolfbms.app.design.theme.colors
import com.carvolf.carvolfbms.app.design.theme.mono
import com.carvolf.carvolfbms.app.design.theme.tabular

/*
 * Cards and the things inside them, on Material 3's OutlinedCard with its default shape and colours. A card is one
 * object (a job, a customer, a payment); don't nest cards, use HorizontalDivider instead.
 */

/** Below this card width a [StatCard] figure steps down from titleLarge to titleMedium so it isn't clipped. */
private val NarrowStatCard = 140.dp

/** Smallest height of a [StatCard], so a row of them lines up whether or not each has a hint. */
private val StatCardMinHeight = 96.dp

/** Size of the icon tile at the top of a [StatCard]. */
private val StatCardIconTile = 32.dp

/**
 * A card with an optional heading ([title], [description], [headerAction]) and [footer] row, on [OutlinedCard];
 * clickable as a whole when [onClick] is set. [contentPadding] = false lays rows edge to edge with no gaps.
 */
@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    title: String? = null,
    description: String? = null,
    compact: Boolean = false,
    onClick: (() -> Unit)? = null,
    headerAction: (@Composable RowScope.() -> Unit)? = null,
    footer: (@Composable RowScope.() -> Unit)? = null,
    contentPadding: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val pad = Spacing.md
    val body: @Composable ColumnScope.() -> Unit = {
        if (title != null) {
            Row(
                Modifier.fillMaxWidth().padding(start = pad, end = if (headerAction != null) Spacing.sm else pad, top = pad),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    Text(
                        title,
                        style = if (compact) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.semantics { heading() },
                    )
                    if (description != null) {
                        Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                headerAction?.invoke(this)
            }
        }
        Column(
            Modifier.fillMaxWidth().padding(
                start = if (contentPadding) pad else Spacing.none,
                end = if (contentPadding) pad else Spacing.none,
                top = when {
                    title != null -> if (contentPadding) Spacing.md else Spacing.sm
                    contentPadding -> pad
                    else -> Spacing.none
                },
                bottom = if (contentPadding) pad else Spacing.none,
            ),
            // Without content padding the card holds edge-to-edge rows separated by HorizontalDivider: no gap
            // between them, or every row grows by the gap above and below its divider.
            verticalArrangement = if (contentPadding) Arrangement.spacedBy(Spacing.md) else Arrangement.Top,
            content = content,
        )
        if (footer != null) {
            HorizontalDivider()
            Row(
                Modifier.fillMaxWidth().padding(horizontal = pad, vertical = Spacing.sm),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm, Alignment.End),
                verticalAlignment = Alignment.CenterVertically,
                content = footer,
            )
        }
    }
    if (onClick != null) {
        OutlinedCard(onClick = onClick, modifier = modifier.fillMaxWidth(), content = body)
    } else {
        OutlinedCard(modifier = modifier.fillMaxWidth(), content = body)
    }
}

/** A label (left, muted) and its value (right). Codes (Job ID, phone, part number) pass [mono]; amounts [numeric]. */
@Composable
fun KeyValueRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    mono: Boolean = false,
    numeric: Boolean = false,
    trailing: (@Composable () -> Unit)? = null,
) {
    val body = MaterialTheme.typography.bodyMedium
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.md), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = body, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(0.4f))
        Text(
            value,
            style = when {
                mono -> body.mono()
                numeric -> body.tabular()
                else -> body
            },
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(0.6f),
        )
        trailing?.invoke()
    }
}

/**
 * A KPI tile: [label], figure ([value]) and one [hint] line, at least 96dp tall. [hintTone] colours a trend
 * ("+12%"), [hintIsError] an error; [icon] adds a tile above the label; [onClick] opens the detail.
 */
@Composable
fun StatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    hint: String? = null,
    hintIsError: Boolean = false,
    hintTone: Tone? = null,
    icon: ImageVector? = null,
    onClick: (() -> Unit)? = null,
) {
    SectionCard(modifier.heightIn(min = StatCardMinHeight), compact = true, onClick = onClick) {
        BoxWithConstraints {
            val figure = if (maxWidth < NarrowStatCard) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                if (icon != null) IconTile(icon, size = StatCardIconTile, modifier = Modifier.padding(bottom = Spacing.xs))
                Text(
                    label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(value, style = figure.tabular(), color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
                if (hint != null) {
                    val hintColor = when {
                        hintIsError -> MaterialTheme.colorScheme.onErrorContainer
                        hintTone != null -> hintTone.colors.text
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    Text(hint, style = MaterialTheme.typography.bodySmall, color = hintColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

/**
 * [StatCard]s two per row below 600dp ([Widths.compact]), four per row from it. [columns] fixes the count instead,
 * for a short set that reads as one row. Each item receives the modifier that sizes it.
 */
@Composable
fun StatGrid(modifier: Modifier = Modifier, columns: Int? = null, content: List<@Composable (Modifier) -> Unit>) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val perRow = (columns ?: if (maxWidth >= Widths.compact) 4 else 2).coerceAtLeast(1)
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            content.chunked(perRow).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    row.forEach { it(Modifier.weight(1f)) }
                    repeat(perRow - row.size) { Box(Modifier.weight(1f)) }
                }
            }
        }
    }
}

/** A titled group on a page without a card around it (settings lists, form sections). */
@Composable
fun PageSection(title: String, modifier: Modifier = Modifier, description: String? = null, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.semantics { heading() },
            )
            if (description != null) {
                Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        content()
    }
}

/** A small icon beside meta text, such as "Due 5 Dec, 5:45 pm". The icon is decorative. */
@Composable
fun IconText(icon: ImageVector, text: String, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(Spacing.xs), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(IconSize.sm))
        Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
