package com.carvolf.carvolfbms.app.design.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.carvolf.carvolfbms.app.design.theme.Spacing

/*
 * Checkbox, radio and switch rows. The whole row, label included, is the touch target (at least 48dp tall); the
 * Material control inside has no click handler of its own, so the row is one toggleable or selectable node.
 */

/** A checkbox with its label (and optional description and error); the whole row toggles it. */
@Composable
fun CheckboxRow(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    enabled: Boolean = true,
    error: String? = null,
) {
    Column(
        modifier
            .toggleable(checked, enabled = enabled, role = Role.Checkbox, onValueChange = onCheckedChange)
            .semantics { if (error != null) error(error) },
    ) {
        ChoiceRow(label, description, enabled) {
            Checkbox(checked = checked, onCheckedChange = null, enabled = enabled)
        }
        if (error != null) ChoiceError(error)
    }
}

/** An on/off setting that takes effect at once: label first, switch at the end. For a choice saved with a form, use [CheckboxRow]. */
@Composable
fun SwitchRow(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    enabled: Boolean = true,
) {
    Row(
        modifier.fillMaxWidth().heightIn(min = MinRowHeight)
            .toggleable(checked, enabled = enabled, role = Role.Switch, onValueChange = onCheckedChange),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        ChoiceText(label, description, enabled, Modifier.weight(1f).padding(vertical = Spacing.sm))
        Switch(checked = checked, onCheckedChange = null, enabled = enabled)
    }
}

/** One choice from a short list (up to about five), with a label above; longer lists use [SelectField]. */
@Composable
fun <T> RadioGroup(
    options: List<Option<T>>,
    selected: T?,
    onSelect: (T) -> Unit,
    label: String?,
    modifier: Modifier = Modifier,
    error: String? = null,
    required: Boolean = false,
    enabled: Boolean = true,
) {
    val colorScheme = MaterialTheme.colorScheme
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        if (label != null) {
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                Text(
                    label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (enabled) colorScheme.onSurface else colorScheme.onSurface.copy(alpha = DisabledAlpha),
                )
                if (required) {
                    Text(
                        "*",
                        style = MaterialTheme.typography.labelLarge,
                        color = colorScheme.error,
                        modifier = Modifier.semantics { contentDescription = "required" },
                    )
                }
            }
        }
        Column(Modifier.selectableGroup().semantics { if (error != null) error(error) }) {
            options.forEach { option ->
                val on = option.value == selected
                val itemEnabled = enabled && option.enabled
                Box(Modifier.selectable(on, enabled = itemEnabled, role = Role.RadioButton, onClick = { onSelect(option.value) })) {
                    ChoiceRow(option.label, option.description, itemEnabled) {
                        RadioButton(selected = on, onClick = null, enabled = itemEnabled)
                    }
                }
            }
        }
        if (error != null) {
            Text(error, style = MaterialTheme.typography.bodySmall, color = colorScheme.error)
        }
    }
}

@Composable
private fun ChoiceRow(label: String, description: String?, enabled: Boolean, control: @Composable () -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = MinRowHeight),
        verticalAlignment = if (description == null) Alignment.CenterVertically else Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        Box(Modifier.padding(top = if (description == null) Spacing.none else Spacing.sm)) { control() }
        ChoiceText(label, description, enabled, Modifier.weight(1f).padding(vertical = if (description == null) Spacing.none else Spacing.sm))
    }
}

@Composable
private fun ChoiceText(label: String, description: String?, enabled: Boolean, modifier: Modifier) {
    val colorScheme = MaterialTheme.colorScheme
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
        Text(
            label,
            style = MaterialTheme.typography.bodyLarge,
            color = if (enabled) colorScheme.onSurface else colorScheme.onSurface.copy(alpha = DisabledAlpha),
        )
        if (description != null) {
            Text(description, style = MaterialTheme.typography.bodySmall, color = colorScheme.onSurfaceVariant)
        }
    }
}

/** An error under a checkbox row, lined up with the label (control width + gap). */
@Composable
private fun ChoiceError(error: String) {
    Text(
        error,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.error,
        modifier = Modifier.padding(start = ControlWidth + Spacing.md),
    )
}

/** Material's minimum touch target. */
private val MinRowHeight = 48.dp

/** A Material checkbox without its own touch target (no click handler): 20dp. */
private val ControlWidth = 20.dp

/** Material 3's disabled content opacity. */
private const val DisabledAlpha = 0.38f
