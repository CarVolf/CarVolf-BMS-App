@file:OptIn(ExperimentalMaterial3Api::class)

package com.carvolf.carvolfbms.app.design.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.TextButton
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

/*
 * Select and date fields: a read-only OutlinedTextField that opens Material 3's exposed dropdown menu (a check on
 * the current value) or the date picker dialog. Never the platform's own spinner pickers. Plus the ⋮ overflow menu;
 * other menus use DropdownMenu and DropdownMenuItem directly.
 */

/** One choice for a [SelectField] or [RadioGroup]: the [value] it stands for, its [label] and optional [description]. */
data class Option<T>(val value: T, val label: String, val description: String? = null, val enabled: Boolean = true)

/** One value from a short fixed list (up to about twelve): an [ExposedDropdownMenuBox] on a read-only field. */
@Composable
fun <T> SelectField(
    options: List<Option<T>>,
    selected: T?,
    onSelect: (T) -> Unit,
    label: String?,
    modifier: Modifier = Modifier,
    placeholder: String = "Select",
    supportingText: String? = null,
    error: String? = null,
    required: Boolean = false,
    enabled: Boolean = true,
) {
    var open by remember { mutableStateOf(false) }
    val current = options.firstOrNull { it.value == selected }
    ExposedDropdownMenuBox(
        expanded = open && enabled,
        onExpandedChange = { if (enabled) open = it },
        modifier = modifier,
    ) {
        OutlinedTextField(
            value = current?.label.orEmpty(),
            onValueChange = {},
            modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled).fillMaxWidth(),
            enabled = enabled,
            readOnly = true,
            label = label?.let { { Text(fieldLabel(it, required)) } },
            placeholder = { Text(placeholder) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = open && enabled) },
            supportingText = (error ?: supportingText)?.let { { Text(it) } },
            isError = error != null,
            singleLine = true,
        )
        ExposedDropdownMenu(expanded = open && enabled, onDismissRequest = { open = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Column {
                            Text(option.label)
                            if (option.description != null) {
                                Text(
                                    option.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    },
                    onClick = {
                        open = false
                        onSelect(option.value)
                    },
                    enabled = option.enabled,
                    trailingIcon = if (option.value == selected) {
                        { Icon(Icons.Outlined.Check, contentDescription = "Selected") }
                    } else {
                        null
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                )
            }
        }
    }
}

/**
 * A calendar date in a read-only field, shown as "12 Jan 2027" as the web formats dates. Tapping the field or the
 * calendar button opens Material 3's [DatePickerDialog].
 */
@Composable
fun DateField(
    value: LocalDate?,
    onValueChange: (LocalDate) -> Unit,
    label: String?,
    modifier: Modifier = Modifier,
    placeholder: String = "Select date",
    supportingText: String? = null,
    error: String? = null,
    required: Boolean = false,
    enabled: Boolean = true,
) {
    var open by rememberSaveable { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    val currentEnabled by rememberUpdatedState(enabled)
    LaunchedEffect(interactionSource) {
        interactionSource.interactions.collect { interaction ->
            if (interaction is PressInteraction.Release && currentEnabled) open = true
        }
    }
    OutlinedTextField(
        value = value?.let(::formatPickerDate).orEmpty(),
        onValueChange = {},
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        readOnly = true,
        label = label?.let { { Text(fieldLabel(it, required)) } },
        placeholder = { Text(placeholder) },
        trailingIcon = {
            IconButton(onClick = { open = true }, enabled = enabled) {
                Icon(Icons.Outlined.CalendarToday, contentDescription = "Choose date")
            }
        },
        supportingText = (error ?: supportingText)?.let { { Text(it) } },
        isError = error != null,
        singleLine = true,
        interactionSource = interactionSource,
    )
    if (open) {
        val state = rememberDatePickerState(initialSelectedDateMillis = value?.atStartOfDayIn(TimeZone.UTC)?.toEpochMilliseconds())
        DatePickerDialog(
            onDismissRequest = { open = false },
            confirmButton = {
                TextButton(
                    enabled = state.selectedDateMillis != null,
                    onClick = {
                        state.selectedDateMillis?.let { onValueChange(Instant.fromEpochMilliseconds(it).toLocalDateTime(TimeZone.UTC).date) }
                        open = false
                    },
                ) { Text("Choose Date") }
            },
            dismissButton = { TextButton(onClick = { open = false }) { Text("Cancel") } },
        ) {
            DatePicker(state, showModeToggle = false)
        }
    }
}

/** A field label, with " *" when the field is required. */
private fun fieldLabel(label: String, required: Boolean) = if (required) "$label *" else label

private val MONTHS = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")

internal fun formatPickerDate(date: LocalDate) = "${date.day} ${MONTHS[date.month.ordinal]} ${date.year}"

/** The ⋮ button that opens a [DropdownMenu]; [content] gets `close` to dismiss it after an item's action. */
@Composable
fun OverflowMenu(contentDescription: String, modifier: Modifier = Modifier, content: @Composable (close: () -> Unit) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box(modifier) {
        IconButton(onClick = { open = true }) {
            Icon(Icons.Outlined.MoreVert, contentDescription = contentDescription)
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) { content { open = false } }
    }
}
