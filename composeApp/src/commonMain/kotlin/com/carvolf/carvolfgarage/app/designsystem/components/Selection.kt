package com.carvolf.carvolfgarage.app.designsystem.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.carvolf.carvolfgarage.app.designsystem.CvIcons
import com.carvolf.carvolfgarage.app.designsystem.CvTheme
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvControlSize
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvMotion
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvRadius
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvSpacing
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvStroke
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvType

/*
 * Checkbox, radio and switch, as Ghost-UI's .cn-checkbox (16dp, 4dp corners), .cn-radio-group-item (16dp,
 * the only circle in the system) and .cn-switch (6dp-cornered track, never a pill). The whole row, label
 * included, is the touch target (at least 48dp tall).
 */

@Composable
fun CvCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    enabled: Boolean = true,
    error: String? = null,
) {
    val colors = CvTheme.colors
    val fill by animateColorAsState(if (checked) (if (enabled) colors.primary else colors.disabledText) else colors.surface, tween(CvMotion.fast))
    val stroke = when {
        error != null -> colors.error
        checked && enabled -> colors.primary
        else -> colors.borderStrong
    }
    ChoiceRow(
        label, description, enabled, error,
        modifier.toggleable(checked, enabled = enabled, role = Role.Checkbox, onValueChange = onCheckedChange),
    ) {
        Box(
            Modifier.size(16.dp).background(fill, CvRadius.xsShape).border(CvStroke.default, stroke, CvRadius.xsShape),
            contentAlignment = Alignment.Center,
        ) {
            if (checked) Icon(CvIcons.Check, contentDescription = null, tint = colors.onPrimary, modifier = Modifier.size(14.dp))
        }
    }
}

data class CvOption<T>(val value: T, val label: String, val description: String? = null, val enabled: Boolean = true)

/** One choice from a short list (up to about five); longer lists use [CvSelectField]. */
@Composable
fun <T> CvRadioGroup(
    options: List<CvOption<T>>,
    selected: T?,
    onSelect: (T) -> Unit,
    label: String?,
    modifier: Modifier = Modifier,
    error: String? = null,
    required: Boolean = false,
    enabled: Boolean = true,
) {
    val colors = CvTheme.colors
    CvFormField(label, modifier, error = error, required = required, enabled = enabled) {
        Column(Modifier.selectableGroup()) {
            options.forEach { option ->
                val on = option.value == selected
                val itemEnabled = enabled && option.enabled
                ChoiceRow(
                    option.label, option.description, itemEnabled, null,
                    Modifier.selectable(on, enabled = itemEnabled, role = Role.RadioButton, onClick = { onSelect(option.value) }),
                ) {
                    Box(
                        Modifier.size(16.dp)
                            .background(if (on) (if (itemEnabled) colors.primary else colors.disabledText) else colors.surface, CircleShape)
                            .border(CvStroke.default, if (on && itemEnabled) colors.primary else if (error != null) colors.error else colors.borderStrong, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (on) Box(Modifier.size(6.dp).background(colors.onPrimary, CircleShape))
                    }
                }
            }
        }
    }
}

/** An on/off setting that takes effect at once. For a choice saved with a form, use [CvCheckbox]. */
@Composable
fun CvSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    enabled: Boolean = true,
) {
    val colors = CvTheme.colors
    val track by animateColorAsState(
        when {
            !enabled -> colors.disabledBackground
            checked -> colors.primary
            else -> colors.borderStrong
        },
        tween(CvMotion.fast),
    )
    val thumb = when {
        !enabled -> colors.disabledText
        colors.isDark && checked -> colors.onPrimary
        colors.isDark -> colors.textPrimary
        else -> colors.background
    }
    val offset by animateDpAsState(if (checked) 14.dp else 0.dp, tween(CvMotion.medium, easing = CvMotion.easeOut))
    // Label first, control at the end, as Android settings rows.
    Row(
        modifier.fillMaxWidth().heightIn(min = CvControlSize.minTouchTarget)
            .toggleable(checked, enabled = enabled, role = Role.Switch, onValueChange = onCheckedChange),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(CvSpacing.md),
    ) {
        ChoiceText(label, description, enabled, Modifier.weight(1f))
        Box(Modifier.size(width = 34.dp, height = 20.dp).background(track, CvRadius.controlShape).padding(2.dp)) {
            Box(Modifier.offset(x = offset).size(16.dp).background(thumb, RoundedCornerShape(CvRadius.xs)))
        }
    }
}

@Composable
private fun ChoiceRow(
    label: String,
    description: String?,
    enabled: Boolean,
    error: String?,
    modifier: Modifier,
    control: @Composable () -> Unit,
) {
    Column(modifier.semantics { if (error != null) error(error) }) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = CvControlSize.minTouchTarget),
            verticalAlignment = if (description == null) Alignment.CenterVertically else Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(CvSpacing.md),
        ) {
            Box(Modifier.padding(top = if (description == null) 0.dp else 14.dp)) { control() }
            ChoiceText(label, description, enabled, Modifier.weight(1f).padding(vertical = if (description == null) 0.dp else CvSpacing.md))
        }
        if (error != null) Text(error, style = CvType.caption, color = CvTheme.colors.errorText, modifier = Modifier.padding(start = 28.dp))
    }
}

@Composable
private fun ChoiceText(label: String, description: String?, enabled: Boolean, modifier: Modifier) {
    val colors = CvTheme.colors
    Column(modifier, verticalArrangement = Arrangement.spacedBy(CvSpacing.xxs)) {
        Text(label, style = CvType.body, color = if (enabled) colors.textPrimary else colors.disabledText)
        if (description != null) Text(description, style = CvType.bodySmall, color = colors.textMuted)
    }
}
