package com.carvolf.carvolfgarage.app.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carvolf.carvolfgarage.app.designsystem.CvIcons
import com.carvolf.carvolfgarage.app.designsystem.CvTheme
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvControlSize
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvIconSize
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvLayout
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvRadius
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvSpacing
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvStroke
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvType

/*
 * Cards and the things inside them, as Ghost-UI's .cn-card: surface, 16dp corners, a 1px ring, no shadow,
 * 20dp padding (16dp compact). A card is one object (a job, a customer, a payment); don't nest cards, use
 * CvDivider or a muted inner block instead.
 */

@Composable
fun CvCard(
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
    val colors = CvTheme.colors
    val pad = if (compact) CvSpacing.cardCompact else CvSpacing.card
    val body: @Composable () -> Unit = {
        Column {
            if (title != null) {
                Row(
                    Modifier.fillMaxWidth().padding(start = pad, end = if (headerAction != null) CvSpacing.sm else pad, top = pad),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(CvSpacing.xs)) {
                        Text(title, style = if (compact) CvType.label else CvType.h4, color = colors.textPrimary, modifier = Modifier.semantics { heading() })
                        if (description != null) Text(description, style = CvType.body, color = colors.textMuted)
                    }
                    headerAction?.invoke(this)
                }
            }
            Column(
                Modifier.fillMaxWidth().padding(
                    start = if (contentPadding) pad else 0.dp,
                    end = if (contentPadding) pad else 0.dp,
                    top = if (title != null) (if (contentPadding) CvSpacing.md else CvSpacing.sm) else if (contentPadding) pad else 0.dp,
                    bottom = if (contentPadding) pad else 0.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(CvSpacing.md),
                content = content,
            )
            if (footer != null) {
                CvDivider()
                Row(
                    Modifier.fillMaxWidth().background(colors.muted.copy(alpha = 0.5f)).padding(pad),
                    horizontalArrangement = Arrangement.spacedBy(CvSpacing.control, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                    content = footer,
                )
            }
        }
    }
    val border = BorderStroke(CvStroke.hairline, colors.border)
    if (onClick != null) {
        Surface(onClick = onClick, modifier = modifier.fillMaxWidth(), shape = CvRadius.cardShape, color = colors.surface, border = border) { body() }
    } else {
        Surface(modifier = modifier.fillMaxWidth(), shape = CvRadius.cardShape, color = colors.surface, border = border) { body() }
    }
}

/** A hairline between rows and sections. [inset] indents it to line up with row text. */
@Composable
fun CvDivider(modifier: Modifier = Modifier, inset: Boolean = false) {
    Box(
        modifier.fillMaxWidth().padding(start = if (inset) CvSpacing.rowHorizontal else 0.dp)
            .height(CvStroke.hairline).background(CvTheme.colors.border),
    )
}

/**
 * A list row, as Ghost-UI's .cn-item: title, description, optional meta line, something at the start
 * (icon or avatar) and at the end (badge, value, chevron). Rows in a list are separated by CvDivider.
 */
@Composable
fun CvListRow(
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    meta: String? = null,
    metaIsError: Boolean = false,
    titleStyle: TextStyle = CvType.bodyLarge,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    titleTrailing: (@Composable () -> Unit)? = null,
    showChevron: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val colors = CvTheme.colors
    Row(
        modifier.fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .heightIn(min = CvControlSize.minTouchTarget)
            .padding(horizontal = CvSpacing.rowHorizontal, vertical = CvSpacing.rowVertical),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(CvSpacing.md),
    ) {
        leading?.invoke()
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(CvSpacing.xs)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(CvSpacing.sm)) {
                Text(title, style = titleStyle, color = colors.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                if (titleTrailing != null) { Box(Modifier.weight(1f)); titleTrailing() }
            }
            if (description != null) Text(description, style = CvType.body, color = colors.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (meta != null) Text(meta, style = CvType.bodySmall, color = if (metaIsError) colors.errorText else colors.textMuted, maxLines = 2)
        }
        trailing?.invoke()
        if (showChevron) Icon(CvIcons.ChevronRight, contentDescription = null, tint = colors.textMuted, modifier = Modifier.size(CvIconSize.sm))
    }
}

/** A label and its value. Values that are codes (Job ID, phone, part number) pass [mono]. */
@Composable
fun CvKeyValue(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    mono: Boolean = false,
    numeric: Boolean = false,
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = CvTheme.colors
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(CvSpacing.md), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = CvType.body, color = colors.textMuted, modifier = Modifier.weight(0.4f))
        Text(
            value,
            style = when {
                mono -> CvType.code.copy(fontWeight = CvType.body.fontWeight)
                numeric -> CvType.numeric
                else -> CvType.body
            },
            color = colors.textPrimary,
            modifier = Modifier.weight(0.6f),
        )
        trailing?.invoke()
    }
}

/**
 * A figure with its label and one hint line, as the web's StatCard. Figures shrink from 24 to 18sp in a
 * narrow card so they're never clipped. Put several in [CvStatGrid].
 */
@Composable
fun CvStatCard(label: String, value: String, modifier: Modifier = Modifier, hint: String? = null, hintIsError: Boolean = false) {
    val colors = CvTheme.colors
    CvCard(modifier, compact = true) {
        BoxWithConstraints {
            val figure = if (maxWidth < 140.dp) 18.sp else 24.sp
            Column(verticalArrangement = Arrangement.spacedBy(CvSpacing.xs)) {
                Text(label, style = CvType.body, color = colors.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(value, style = CvType.h1.copy(fontSize = figure, fontFeatureSettings = "tnum"), color = colors.textPrimary, maxLines = 1)
                if (hint != null) Text(hint, style = CvType.bodySmall, color = if (hintIsError) colors.errorText else colors.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

/** Stat cards two per row on phones, four per row from the compact breakpoint (600dp). */
@Composable
fun CvStatGrid(modifier: Modifier = Modifier, content: List<@Composable (Modifier) -> Unit>) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val columns = if (maxWidth >= CvLayout.compact) 4 else 2
        Column(verticalArrangement = Arrangement.spacedBy(CvSpacing.sm)) {
            content.chunked(columns).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(CvSpacing.sm)) {
                    row.forEach { it(Modifier.weight(1f)) }
                    repeat(columns - row.size) { Box(Modifier.weight(1f)) }
                }
            }
        }
    }
}

/** A titled group on a page without a card around it (settings lists, form sections). */
@Composable
fun CvSection(title: String, modifier: Modifier = Modifier, description: String? = null, content: @Composable ColumnScope.() -> Unit) {
    val colors = CvTheme.colors
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(CvSpacing.md)) {
        Column(verticalArrangement = Arrangement.spacedBy(CvSpacing.xs)) {
            Text(title, style = CvType.h4, color = colors.textPrimary, modifier = Modifier.semantics { heading() })
            if (description != null) Text(description, style = CvType.body, color = colors.textMuted)
        }
        content()
    }
}

/** A muted block inside a card, for quoted text such as a customer complaint. */
@Composable
fun CvInset(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier.fillMaxWidth().background(CvTheme.colors.muted, CvRadius.controlShape).padding(CvSpacing.md),
        verticalArrangement = Arrangement.spacedBy(CvSpacing.xs),
        content = content,
    )
}

/** Small icon + label line, for meta such as "Due 5 Dec, 5:45 pm". */
@Composable
fun CvIconText(icon: ImageVector, text: String, modifier: Modifier = Modifier) {
    val colors = CvTheme.colors
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(CvSpacing.xs), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = colors.textMuted, modifier = Modifier.size(CvIconSize.xs))
        Text(text, style = CvType.bodySmall, color = colors.textMuted)
    }
}
