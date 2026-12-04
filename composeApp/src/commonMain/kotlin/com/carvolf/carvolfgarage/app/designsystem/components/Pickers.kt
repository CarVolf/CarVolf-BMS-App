package com.carvolf.carvolfgarage.app.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.carvolf.carvolfgarage.app.designsystem.CvIcons
import com.carvolf.carvolfgarage.app.designsystem.CvTheme
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvElevation
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvIconSize
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvRadius
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvSpacing
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvStroke
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvType
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

/*
 * Select and date fields: the same box as CvTextField, opening Ghost-UI's popup list (.cn-select-content:
 * surface, 1px ring, 6dp corners, 8dp list padding, a check on the current value) or the date picker.
 * Never the platform's own spinner pickers.
 */

/** One value from a short fixed list (up to about twelve). */
@Composable
fun <T> CvSelectField(
    options: List<CvOption<T>>,
    selected: T?,
    onSelect: (T) -> Unit,
    label: String?,
    modifier: Modifier = Modifier,
    placeholder: String = "Select",
    helper: String? = null,
    error: String? = null,
    required: Boolean = false,
    enabled: Boolean = true,
    size: FieldSize = FieldSize.Large,
) {
    var open by remember { mutableStateOf(false) }
    var width by remember { mutableStateOf(0.dp) }
    val density = LocalDensity.current
    val current = options.firstOrNull { it.value == selected }
    CvFormField(label, modifier, helper = helper, error = error, required = required, enabled = enabled) {
        Box(Modifier.onSizeChanged { width = with(density) { it.width.toDp() } }) {
            PickerTrigger(
                text = current?.label, placeholder = placeholder, icon = CvIcons.ChevronDown, focused = open,
                error = error, enabled = enabled, size = size, label = label, onClick = { open = true },
            )
            CvMenu(expanded = open, onDismiss = { open = false }, modifier = Modifier.width(width)) {
                options.forEach { option ->
                    CvMenuItem(
                        text = option.label,
                        onClick = { open = false; onSelect(option.value) },
                        enabled = option.enabled,
                        trailingIcon = if (option.value == selected) CvIcons.Check else null,
                    )
                }
            }
        }
    }
}

/** A calendar date. Shown as "12 Jan 2027", as the web formats dates. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CvDateField(
    value: LocalDate?,
    onValueChange: (LocalDate) -> Unit,
    label: String?,
    modifier: Modifier = Modifier,
    placeholder: String = "Select date",
    helper: String? = null,
    error: String? = null,
    required: Boolean = false,
    enabled: Boolean = true,
) {
    var open by rememberSaveable { mutableStateOf(false) }
    CvFormField(label, modifier, helper = helper, error = error, required = required, enabled = enabled) {
        PickerTrigger(
            text = value?.let(::formatPickerDate), placeholder = placeholder, icon = CvIcons.Calendar, focused = open,
            error = error, enabled = enabled, size = FieldSize.Large, label = label, onClick = { open = true },
        )
    }
    if (open) {
        val colors = CvTheme.colors
        val state = rememberDatePickerState(initialSelectedDateMillis = value?.atStartOfDayIn(TimeZone.UTC)?.toEpochMilliseconds())
        DatePickerDialog(
            onDismissRequest = { open = false },
            shape = CvRadius.cardShape,
            colors = DatePickerDefaults.colors(containerColor = colors.surfaceElevated),
            confirmButton = {
                CvButtonRow(Modifier.padding(end = CvSpacing.sm, bottom = CvSpacing.sm)) {
                    CvButton("Cancel", onClick = { open = false }, variant = ButtonVariant.Ghost)
                    CvButton("Choose Date", enabled = state.selectedDateMillis != null, onClick = {
                        state.selectedDateMillis?.let { onValueChange(Instant.fromEpochMilliseconds(it).toLocalDateTime(TimeZone.UTC).date) }
                        open = false
                    })
                }
            },
        ) {
            DatePicker(state, showModeToggle = false)
        }
    }
}

@Composable
private fun PickerTrigger(
    text: String?,
    placeholder: String,
    icon: ImageVector,
    focused: Boolean,
    error: String?,
    enabled: Boolean,
    size: FieldSize,
    label: String?,
    onClick: () -> Unit,
) {
    Box(
        Modifier.fillMaxWidth().clickable(enabled = enabled, role = Role.DropdownList, onClick = onClick).semantics(mergeDescendants = true) {
            role = Role.DropdownList
            if (label != null) contentDescription = label
            stateDescription = text ?: "Not set"
            if (error != null) error(error)
        },
    ) {
        FieldBox(
            focused = focused, error = error != null, enabled = enabled, readOnly = false, size = size, multiline = false,
            leadingIcon = null, prefix = null, suffix = null,
            trailing = { Icon(icon, contentDescription = null, tint = CvTheme.colors.textMuted, modifier = Modifier.padding(end = CvSpacing.sm).size(CvIconSize.sm)) },
            placeholder = if (text == null) placeholder else null,
            inner = { if (text != null) Text(text, style = CvType.body, color = if (enabled) CvTheme.colors.textPrimary else CvTheme.colors.disabledText, maxLines = 1) },
        )
    }
}

private val MONTHS = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")

internal fun formatPickerDate(date: LocalDate) = "${date.day} ${MONTHS[date.month.ordinal]} ${date.year}"

/*
 * Menus, as Ghost-UI's .cn-dropdown-menu-content: elevated surface, 1px ring, 6dp corners, a soft shadow,
 * 8dp padding inside the list; items 6dp-cornered with an optional icon; destructive items in red.
 */

@Composable
fun CvMenu(expanded: Boolean, onDismiss: () -> Unit, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val colors = CvTheme.colors
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        modifier = modifier.padding(horizontal = CvSpacing.sm),
        shape = CvRadius.controlShape,
        containerColor = colors.surfaceElevated,
        shadowElevation = CvElevation.overlay,
        tonalElevation = 0.dp,
        border = BorderStroke(CvStroke.hairline, colors.border),
    ) { content() }
}

@Composable
fun CvMenuItem(
    text: String,
    onClick: () -> Unit,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    destructive: Boolean = false,
    enabled: Boolean = true,
) {
    val colors = CvTheme.colors
    val tint = if (destructive) colors.errorText else colors.textPrimary
    DropdownMenuItem(
        text = { Text(text, style = CvType.body) },
        onClick = onClick,
        enabled = enabled,
        leadingIcon = leadingIcon?.let { { Icon(it, contentDescription = null, modifier = Modifier.size(CvIconSize.sm)) } },
        trailingIcon = trailingIcon?.let { { Icon(it, contentDescription = null, modifier = Modifier.size(CvIconSize.sm)) } },
        colors = MenuDefaults.itemColors(
            textColor = tint, leadingIconColor = if (destructive) tint else colors.textMuted, trailingIconColor = colors.primary,
            disabledTextColor = colors.disabledText, disabledLeadingIconColor = colors.disabledText, disabledTrailingIconColor = colors.disabledText,
        ),
        contentPadding = PaddingValues(horizontal = CvSpacing.md),
        modifier = Modifier.clip(CvRadius.controlShape),
    )
}

/** Overflow menu: a ⋮ button that opens [CvMenu]. Use for row and toolbar actions beyond the first one. */
@Composable
fun CvOverflowMenu(contentDescription: String, modifier: Modifier = Modifier, content: @Composable (close: () -> Unit) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box(modifier) {
        CvIconButton(CvIcons.MoreVertical, contentDescription, onClick = { open = true })
        CvMenu(expanded = open, onDismiss = { open = false }) { content { open = false } }
    }
}
