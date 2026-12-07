package com.carvolf.carvolfbms.ui.design

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carvolf.carvolfbms.ui.Cv
import com.carvolf.carvolfbms.ui.nav.LocalNav

/* ---------- Tones (Nano Chip colour variants in the design) ---------- */

enum class Tone { Blue, Green, Yellow, Red, Purple, Orange, Teal, Indigo, Gray }

@Composable
fun Tone.color(): Color {
    val c = Cv.colors
    return when (this) {
        Tone.Blue -> c.primary
        Tone.Green -> c.green
        Tone.Yellow -> c.yellow
        Tone.Red -> c.red
        Tone.Purple -> c.purple
        Tone.Orange -> c.orange
        Tone.Teal -> c.teal
        Tone.Indigo -> c.indigo
        Tone.Gray -> c.subText
    }
}

/* ---------- Screen scaffolding ---------- */

/**
 * The standard mobile frame: white header (optional round back button, title, trailing actions),
 * a scrolling body on the grey background, and an optional pinned footer (e.g. primary button).
 */
@Composable
fun CvScreen(
    title: String,
    subtitle: String? = null,
    back: Boolean = true,
    trailing: (@Composable RowScope.() -> Unit)? = null,
    footer: (@Composable ColumnScope.() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 24.dp, vertical = 16.dp),
    spacing: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val c = Cv.colors
    Column(Modifier.fillMaxSize().background(c.background).imePadding()) {
        CvHeader(title, subtitle, back, trailing)
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(spacing),
            content = content,
        )
        if (footer != null) {
            Column(
                Modifier.fillMaxWidth().background(c.surface).border(BorderStroke(1.dp, c.stroke))
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                content = footer,
            )
        }
    }
}

@Composable
fun CvHeader(title: String, subtitle: String? = null, back: Boolean = true, trailing: (@Composable RowScope.() -> Unit)? = null) {
    val c = Cv.colors
    val nav = LocalNav.current
    Column(Modifier.fillMaxWidth().background(c.surface)) {
        Row(
            Modifier.statusBarsPadding().fillMaxWidth().heightIn(min = 72.dp).padding(horizontal = 24.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (back && nav.canGoBack) CvIconButton(Icons.AutoMirrored.Filled.ArrowBack, "Back") { nav.back() }
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = c.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = c.subText, maxLines = 1)
            }
            if (trailing != null) Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically, content = trailing)
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(c.stroke))
    }
}

/** 40dp round, white, hairline-bordered icon button used in headers. */
@Composable
fun CvIconButton(icon: ImageVector, description: String, tint: Color = Cv.colors.text, onClick: () -> Unit = {}) {
    val c = Cv.colors
    Box(
        Modifier.size(40.dp).clip(CircleShape).background(c.surface).border(1.dp, c.stroke, CircleShape)
            .clickable(role = Role.Button, onClickLabel = description, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, description, Modifier.size(18.dp), tint = tint) }
}

/* ---------- Cards and text ---------- */

@Composable
fun CvCard(
    modifier: Modifier = Modifier,
    radius: Dp = 12.dp,
    padding: Dp = 16.dp,
    spacing: Dp = 12.dp,
    color: Color = Cv.colors.surface,
    border: Color = Cv.colors.stroke,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(radius)
    Column(
        modifier.fillMaxWidth().clip(shape).background(color).border(1.dp, border, shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(padding),
        verticalArrangement = Arrangement.spacedBy(spacing),
        content = content,
    )
}

/** Bold section heading with an optional trailing link ("View all"). */
@Composable
fun SectionTitle(text: String, action: String? = null, onAction: () -> Unit = {}) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(text, style = MaterialTheme.typography.titleMedium, color = Cv.colors.text, modifier = Modifier.weight(1f))
        if (action != null) Text(
            action, style = MaterialTheme.typography.labelLarge, color = Cv.colors.primary,
            modifier = Modifier.clickable(onClick = onAction).padding(4.dp),
        )
    }
}

/** Small blue, letter-spaced group label used on settings screens. */
@Composable
fun GroupLabel(text: String) {
    Text(text, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp), color = Cv.colors.primary)
}

@Composable
fun CardTitle(text: String, modifier: Modifier = Modifier) =
    Text(text, style = MaterialTheme.typography.titleSmall, color = Cv.colors.text, modifier = modifier)

@Composable
fun Body(text: String, modifier: Modifier = Modifier, color: Color = Cv.colors.text, weight: FontWeight? = null, maxLines: Int = Int.MAX_VALUE) =
    Text(text, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = weight), color = color, modifier = modifier, maxLines = maxLines, overflow = TextOverflow.Ellipsis)

@Composable
fun Caption(text: String, modifier: Modifier = Modifier, color: Color = Cv.colors.subText, maxLines: Int = Int.MAX_VALUE) =
    Text(text, style = MaterialTheme.typography.bodySmall, color = color, modifier = modifier, maxLines = maxLines, overflow = TextOverflow.Ellipsis)

@Composable
fun HairLine(modifier: Modifier = Modifier) = Box(modifier.fillMaxWidth().height(1.dp).background(Cv.colors.stroke))

/** "Label: Value" detail line (lead cards, booking cards). */
@Composable
fun LabelValue(label: String, value: String, valueColor: Color = Cv.colors.text) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp), color = Cv.colors.subText)
        Text(value, style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp, fontWeight = FontWeight.Medium), color = valueColor)
    }
}

/** Label on the left, value on the right (summary and invoice rows). */
@Composable
fun KeyValueRow(key: String, value: String, valueColor: Color = Cv.colors.text, bold: Boolean = false) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(key, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal), color = if (bold) Cv.colors.text else Cv.colors.subText, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium), color = valueColor, textAlign = TextAlign.End)
    }
}

/** Row with leading icon, title/subtitle and trailing content or a chevron. */
@Composable
fun ListRow(
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    iconTone: Tone = Tone.Blue,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        Modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier).padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (icon != null) IconBadge(icon, iconTone)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Body(title, weight = FontWeight.SemiBold, maxLines = 1)
            if (subtitle != null) Caption(subtitle, maxLines = 2)
        }
        when {
            trailing != null -> trailing()
            onClick != null -> Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Cv.colors.subText, modifier = Modifier.size(18.dp))
        }
    }
}

/** Tinted rounded square holding an icon. */
@Composable
fun IconBadge(icon: ImageVector, tone: Tone = Tone.Blue, size: Dp = 40.dp) {
    val col = tone.color()
    Box(Modifier.size(size).clip(RoundedCornerShape(10.dp)).background(col.copy(alpha = 0.10f)), contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = col, modifier = Modifier.size(size * 0.5f))
    }
}

/* ---------- Chips, tabs, avatar ---------- */

/** "Nano Chip": 10% tint background, coloured semibold 12sp label, 4dp radius. */
@Composable
fun NanoChip(text: String, tone: Tone) {
    val col = tone.color()
    Box(Modifier.clip(RoundedCornerShape(4.dp)).background(col.copy(alpha = 0.10f)).padding(horizontal = 6.dp, vertical = 4.dp)) {
        Text(text, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = col, maxLines = 1)
    }
}

/** Horizontally scrolling pill filter: selected = blue fill, others white with hairline. */
@Composable
fun FilterChips(
    options: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    selectedColor: Color = Cv.colors.primary,
    selectedTextColor: Color = Cv.colors.onPrimary,
) {
    val c = Cv.colors
    Row(modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEachIndexed { i, label ->
            val on = i == selected
            Box(
                Modifier.clip(CircleShape).background(if (on) selectedColor else c.surface)
                    .then(if (on) Modifier else Modifier.border(1.dp, c.stroke, CircleShape))
                    .clickable(role = Role.Tab) { onSelect(i) }.padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                Text(label, style = MaterialTheme.typography.labelLarge.copy(fontWeight = if (on) FontWeight.SemiBold else FontWeight.Medium), color = if (on) selectedTextColor else c.text)
            }
        }
    }
}

/** Stateful convenience wrapper around [FilterChips]. Returns the selected index. */
@Composable
fun rememberFilter(options: List<String>, modifier: Modifier = Modifier, selectedColor: Color = Cv.colors.primary, selectedTextColor: Color = Cv.colors.onPrimary): Int {
    var sel by rememberSaveable { mutableStateOf(0) }
    FilterChips(options, sel, { sel = it }, modifier, selectedColor, selectedTextColor)
    return sel
}

/** Segmented tabs inside a white rounded container (e.g. Day / Week / Month). */
@Composable
fun SegmentedTabs(options: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    val c = Cv.colors
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(c.surface).border(1.dp, c.stroke, RoundedCornerShape(12.dp)).padding(4.dp)) {
        options.forEachIndexed { i, label ->
            val on = i == selected
            Box(
                Modifier.weight(1f).clip(RoundedCornerShape(8.dp)).background(if (on) c.primary else Color.Transparent)
                    .clickable(role = Role.Tab) { onSelect(i) }.padding(vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) { Text(label, style = MaterialTheme.typography.labelLarge, color = if (on) c.onPrimary else c.subText) }
        }
    }
}

@Composable
fun Avatar(initials: String, size: Dp = 48.dp, tone: Tone = Tone.Blue) {
    val col = tone.color()
    Box(Modifier.size(size).clip(CircleShape).background(col.copy(alpha = 0.12f)), contentAlignment = Alignment.Center) {
        Text(initials, color = col, fontWeight = FontWeight.Bold, fontSize = (size.value * 0.36f).sp)
    }
}

fun initialsOf(name: String) = name.split(' ').filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }

/* ---------- Metrics ---------- */

/** Stat card: label, big value with the CarVolf yellow underline, and a coloured delta line. */
@Composable
fun StatCard(label: String, value: String, delta: String? = null, deltaTone: Tone = Tone.Green, modifier: Modifier = Modifier) {
    val c = Cv.colors
    CvCard(modifier, radius = 16.dp, spacing = 4.dp) {
        Caption(label, color = c.subText, maxLines = 1)
        Text(value, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold), color = c.text, maxLines = 1)
        Box(Modifier.width(60.dp).height(2.dp).background(c.brand))
        if (delta != null) Text(delta, style = MaterialTheme.typography.labelMedium, color = deltaTone.color(), maxLines = 1)
    }
}

/** Two stat cards per row. */
@Composable
fun StatGrid(items: List<Stat>) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        items.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { StatCard(it.label, it.value, it.delta, it.tone, Modifier.weight(1f)) }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

data class Stat(val label: String, val value: String, val delta: String? = null, val tone: Tone = Tone.Green)

/** Compact KPI tile with icon badge (dashboard tiles on module screens). */
@Composable
fun KpiTile(label: String, value: String, icon: ImageVector, tone: Tone, modifier: Modifier = Modifier) {
    CvCard(modifier, spacing = 8.dp, padding = 12.dp) {
        IconBadge(icon, tone, 32.dp)
        Text(value, style = MaterialTheme.typography.titleMedium, color = Cv.colors.text, maxLines = 1)
        Caption(label, maxLines = 1)
    }
}

/** Solid coloured quick-action tile ("KPI Card" in the design). */
@Composable
fun QuickAction(label: String, icon: ImageVector, color: Color, modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
    Column(
        modifier.height(80.dp).clip(RoundedCornerShape(12.dp)).background(color).clickable(onClick = onClick).padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(icon, null, tint = Color.White, modifier = Modifier.size(28.dp))
        Spacer(Modifier.height(6.dp))
        Text(label, color = Color.White, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun ProgressBar(fraction: Float, color: Color = Cv.colors.primary, modifier: Modifier = Modifier, height: Dp = 6.dp) {
    Box(modifier.fillMaxWidth().height(height).clip(CircleShape).background(color.copy(alpha = 0.15f))) {
        Box(Modifier.fillMaxWidth(fraction.coerceIn(0f, 1f)).height(height).clip(CircleShape).background(color))
    }
}

/** Timeline entry with coloured dot and connecting line. */
@Composable
fun TimelineItem(title: String, subtitle: String, tone: Tone = Tone.Blue, last: Boolean = false) {
    val c = Cv.colors
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 3.dp)) {
            Box(Modifier.size(12.dp).clip(CircleShape).background(tone.color()))
            if (!last) Box(Modifier.width(2.dp).height(32.dp).background(c.stroke))
        }
        Column(Modifier.weight(1f).padding(bottom = if (last) 0.dp else 8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Body(title, weight = FontWeight.SemiBold)
            Caption(subtitle)
        }
    }
}

/* ---------- Buttons ---------- */

@Composable
fun PrimaryButton(text: String, modifier: Modifier = Modifier, icon: ImageVector? = null, color: Color = Cv.colors.primary, enabled: Boolean = true, onClick: () -> Unit = {}) {
    Row(
        modifier.fillMaxWidth().height(51.dp).clip(RoundedCornerShape(12.dp)).background(if (enabled) color else color.copy(alpha = 0.4f))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) { Icon(icon, null, tint = Color.White, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)) }
        Text(text, color = Color.White, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold, fontSize = 16.sp))
    }
}

@Composable
fun SecondaryButton(text: String, modifier: Modifier = Modifier, icon: ImageVector? = null, textColor: Color = Cv.colors.text, height: Dp = 51.dp, onClick: () -> Unit = {}) {
    val c = Cv.colors
    Row(
        modifier.fillMaxWidth().height(height).clip(RoundedCornerShape(12.dp)).background(c.surface).border(1.dp, c.stroke, RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClick = onClick).padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) { Icon(icon, null, tint = textColor, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(8.dp)) }
        Text(text, color = textColor, style = MaterialTheme.typography.labelLarge, maxLines = 1)
    }
}

/** Two equal buttons side by side (Cancel / Save). */
@Composable
fun ButtonPair(secondary: String, primary: String, onSecondary: () -> Unit = {}, onPrimary: () -> Unit = {}) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        SecondaryButton(secondary, Modifier.weight(1f), onClick = onSecondary)
        PrimaryButton(primary, Modifier.weight(1f), onClick = onPrimary)
    }
}

/* ---------- Inputs ---------- */

/** Labelled input box (42dp, 12dp radius, hairline). Holds its own text unless [value] is supplied. */
@Composable
fun CvTextField(
    label: String?,
    placeholder: String,
    modifier: Modifier = Modifier,
    initial: String = "",
    prefix: String? = null,
    lines: Int = 1,
    keyboardType: KeyboardType = KeyboardType.Text,
    password: Boolean = false,
    value: String? = null,
    onValueChange: ((String) -> Unit)? = null,
    error: String? = null,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
    fieldModifier: Modifier = Modifier,
    imeAction: ImeAction = ImeAction.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    val c = Cv.colors
    var local by rememberSaveable { mutableStateOf(initial) }
    val text = value ?: local
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (label != null) Text(label, style = MaterialTheme.typography.labelLarge, color = c.text)
        Row(
            Modifier.fillMaxWidth().heightIn(min = if (lines > 1) 100.dp else 46.dp).clip(RoundedCornerShape(12.dp)).background(c.surface)
                .border(1.dp, if (error != null) c.red else c.stroke, RoundedCornerShape(12.dp)).padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = if (lines > 1) Alignment.Top else Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (leadingIcon != null) Icon(leadingIcon, null, tint = c.subText, modifier = Modifier.size(18.dp))
            if (prefix != null) {
                Text(prefix, style = MaterialTheme.typography.bodyLarge, color = c.subText)
                Box(Modifier.width(1.dp).height(16.dp).background(c.stroke))
            }
            Box(Modifier.weight(1f)) {
                if (text.isEmpty()) Text(placeholder, style = MaterialTheme.typography.bodyLarge, color = c.subText)
                BasicTextField(
                    value = text,
                    onValueChange = { if (onValueChange != null) onValueChange(it) else local = it },
                    singleLine = lines == 1,
                    minLines = lines,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = c.text),
                    cursorBrush = SolidColor(c.primary),
                    keyboardOptions = KeyboardOptions(keyboardType = if (password) KeyboardType.Password else keyboardType, imeAction = imeAction, autoCorrectEnabled = !password && keyboardType == KeyboardType.Text),
                    keyboardActions = keyboardActions,
                    enabled = enabled,
                    visualTransformation = if (password) PasswordVisualTransformation() else VisualTransformation.None,
                    modifier = fieldModifier.fillMaxWidth(),
                )
            }
        }
        if (error != null) Text(error, style = MaterialTheme.typography.bodySmall, color = c.red)
    }
}

/** Labelled dropdown box with chevron. */
@Composable
fun CvDropdown(label: String?, options: List<String>, modifier: Modifier = Modifier, initial: Int = 0) {
    val c = Cv.colors
    var index by rememberSaveable { mutableStateOf(initial) }
    var open by remember { mutableStateOf(false) }
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (label != null) Text(label, style = MaterialTheme.typography.labelLarge, color = c.text)
        Box {
            Row(
                Modifier.fillMaxWidth().height(46.dp).clip(RoundedCornerShape(12.dp)).background(c.surface)
                    .border(1.dp, c.stroke, RoundedCornerShape(12.dp)).clickable(role = Role.DropdownList) { open = true }.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(options.getOrElse(index) { "" }, style = MaterialTheme.typography.bodyLarge, color = c.text, modifier = Modifier.weight(1f), maxLines = 1)
                Icon(Icons.Filled.KeyboardArrowDown, null, tint = c.subText, modifier = Modifier.size(18.dp))
            }
            DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                options.forEachIndexed { i, o -> DropdownMenuItem(text = { Text(o) }, onClick = { index = i; open = false }) }
            }
        }
    }
}

@Composable
fun CvSearchBar(placeholder: String, modifier: Modifier = Modifier) {
    val c = Cv.colors
    var q by rememberSaveable { mutableStateOf("") }
    Row(
        modifier.fillMaxWidth().height(46.dp).clip(RoundedCornerShape(12.dp)).background(c.surface)
            .border(1.dp, c.stroke, RoundedCornerShape(12.dp)).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(Icons.Filled.Search, null, tint = c.subText, modifier = Modifier.size(18.dp))
        Box(Modifier.weight(1f)) {
            if (q.isEmpty()) Text(placeholder, style = MaterialTheme.typography.bodyLarge, color = c.subText)
            BasicTextField(q, { q = it }, singleLine = true, textStyle = MaterialTheme.typography.bodyLarge.copy(color = c.text), cursorBrush = SolidColor(c.primary), modifier = Modifier.fillMaxWidth())
        }
    }
}

/** The design's switch: CarVolf yellow track with a dark knob when on, pale track and white knob when off. */
@Composable
fun CvSwitch(checked: Boolean, onColor: Color = Cv.colors.brand, knobOnColor: Color = Cv.colors.onBrand, onChange: (Boolean) -> Unit) {
    val c = Cv.colors
    Box(
        Modifier.width(56.dp).height(28.dp).clip(CircleShape).background(if (checked) onColor else c.switchOff)
            .clickable(role = Role.Switch) { onChange(!checked) }.padding(4.dp),
        contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart,
    ) { Box(Modifier.size(20.dp).clip(CircleShape).background(if (checked) knobOnColor else Color.White)) }
}

/** Title + caption with a switch on the right; holds its own state. */
@Composable
fun SwitchRow(title: String, subtitle: String? = null, initial: Boolean = true) {
    var on by rememberSaveable { mutableStateOf(initial) }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Body(title, weight = FontWeight.SemiBold)
            if (subtitle != null) Caption(subtitle)
        }
        CvSwitch(on) { on = it }
    }
}

/** Checkbox square matching the design (20dp, 4dp radius). */
@Composable
fun CvCheck(label: String, initial: Boolean = false) {
    val c = Cv.colors
    var on by rememberSaveable { mutableStateOf(initial) }
    Row(Modifier.clickable(role = Role.Checkbox) { on = !on }.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            Modifier.size(20.dp).clip(RoundedCornerShape(4.dp)).background(if (on) c.primary else c.stroke),
            contentAlignment = Alignment.Center,
        ) { if (on) Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(14.dp)) }
        Body(label)
    }
}

/** Bottom padding so the last card clears the gesture bar. */
@Composable
fun BottomSpace() = Spacer(Modifier.navigationBarsPadding().height(8.dp))
