package com.carvolf.carvolfbms.app.create

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import com.carvolf.carvolfbms.app.design.components.FieldKind
import com.carvolf.carvolfbms.app.design.components.Option
import com.carvolf.carvolfbms.shared.api.GST_RATES
import kotlinx.coroutines.flow.drop

/**
 * An [OutlinedTextField] whose text lives in a view model, so a create form keeps what was typed across rotation.
 * [id] identifies the field (a line key, say): a new id starts from [value] again.
 */
@Composable
internal fun BoundTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String?,
    modifier: Modifier = Modifier,
    id: Any = Unit,
    placeholder: String? = null,
    helper: String? = null,
    error: String? = null,
    required: Boolean = false,
    optional: Boolean = false,
    enabled: Boolean = true,
    kind: FieldKind = FieldKind.Text,
    inputTransformation: InputTransformation? = null,
    lines: Int = 1,
    prefix: String? = null,
    suffix: String? = null,
) {
    val state = remember(id) { TextFieldState(value) }
    val latest by rememberUpdatedState(onValueChange)
    // Typing goes to the view model; the first emission is the starting text, already there.
    LaunchedEffect(state) { snapshotFlow { state.text.toString() }.drop(1).collect { latest(it) } }
    val icon = kind.icon.takeIf { lines == 1 }
    OutlinedTextField(
        state = state,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        label = label?.let { { Text(if (required) "$it *" else if (optional) "$it (optional)" else it) } },
        placeholder = placeholder?.let { { Text(it) } },
        leadingIcon = icon?.let { { Icon(it, contentDescription = null) } },
        prefix = prefix?.let { { Text(it) } },
        suffix = suffix?.let { { Text(it) } },
        supportingText = (error ?: helper)?.let { { Text(it) } },
        isError = error != null,
        inputTransformation = inputTransformation,
        keyboardOptions = kind.keyboardOptions,
        lineLimits = if (lines == 1) TextFieldLineLimits.SingleLine else TextFieldLineLimits.MultiLine(minHeightInLines = lines),
    )
}

/** GST rates as the web's line editors offer them: "18%" for "1800". */
internal val GST_OPTIONS: List<Option<String>> = GST_RATES.map { Option(it.toString(), "${it / 100}%") }

/** Only what a money or quantity field can hold: digits and one decimal point. */
internal val DecimalOnly = InputTransformation {
    val text = toString()
    if (text.count { it == '.' } > 1 || text.any { !it.isDigit() && it != '.' }) revertAllChanges()
}
