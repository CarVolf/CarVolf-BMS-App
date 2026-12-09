package com.carvolf.carvolfbms.app.create

import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import com.carvolf.carvolfbms.app.ghostm.components.FieldKind
import com.carvolf.carvolfbms.app.ghostm.components.GmTextField
import com.carvolf.carvolfbms.shared.api.GST_RATES
import com.carvolf.carvolfbms.app.ghostm.components.GmOption
import kotlinx.coroutines.flow.drop

/**
 * A [GmTextField] whose text lives in a view model, so a create form keeps what was typed across rotation.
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
    GmTextField(
        state = state, label = label, modifier = modifier, placeholder = placeholder, helper = helper, error = error,
        required = required, optional = optional, enabled = enabled, kind = kind, inputTransformation = inputTransformation,
        lines = lines, prefix = prefix, suffix = suffix,
    )
}

/** GST rates as the web's line editors offer them: "18%" for "1800". */
internal val GST_OPTIONS: List<GmOption<String>> = GST_RATES.map { GmOption(it.toString(), "${it / 100}%") }

/** Only what a money or quantity field can hold: digits and one decimal point. */
internal val DecimalOnly = InputTransformation {
    val text = toString()
    if (text.count { it == '.' } > 1 || text.any { !it.isDigit() && it != '.' }) revertAllChanges()
}
