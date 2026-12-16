package com.carvolf.carvolfbms.app.design.components

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Search
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType

/*
 * Text fields are Material 3's OutlinedTextField(state = …) used directly. FieldKind sets the keyboard and the
 * leading icon for a kind of value; DigitsOnly and UpperCase restrict what can be typed.
 *
 *   OutlinedTextField(
 *       state = email,
 *       label = { Text("Email") },
 *       keyboardOptions = FieldKind.Email.keyboardOptions,
 *       leadingIcon = FieldKind.Email.icon?.let { { Icon(it, null) } },
 *   )
 */

/**
 * What the keyboard offers: keyboard type, capitalisation and autocorrect for each kind of value, and the leading
 * [icon] a single-line field shows (none where no icon fits every use, such as plain text).
 */
enum class FieldKind(val keyboardOptions: KeyboardOptions, val icon: ImageVector? = null) {
    Text(KeyboardOptions(capitalization = KeyboardCapitalization.Words)),
    Name(KeyboardOptions(capitalization = KeyboardCapitalization.Words, autoCorrectEnabled = false), Icons.Outlined.Person),
    Email(KeyboardOptions(keyboardType = KeyboardType.Email, autoCorrectEnabled = false), Icons.Outlined.Email),

    /** Indian mobile numbers: pair with `prefix = { Text("+91") }`. */
    Phone(KeyboardOptions(keyboardType = KeyboardType.Phone), Icons.Outlined.Phone),
    Number(KeyboardOptions(keyboardType = KeyboardType.Number)),
    Decimal(KeyboardOptions(keyboardType = KeyboardType.Decimal)),

    /** Registration, part and Job ID codes: capitals, no autocorrect. */
    Code(KeyboardOptions(capitalization = KeyboardCapitalization.Characters, autoCorrectEnabled = false)),
    Search(
        KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Search, autoCorrectEnabled = false),
        Icons.Outlined.Search,
    ),
}

/** Only digits can be typed; with [max], at most that many (10 for an Indian mobile number). */
@Suppress("FunctionName")
fun DigitsOnly(max: Int = Int.MAX_VALUE) = InputTransformation {
    if (!asCharSequence().all(Char::isDigit) || length > max) revertAllChanges()
}

/** Letters are typed in capitals: registration numbers, part numbers, GSTIN. */
val UpperCase = InputTransformation {
    val upper = asCharSequence().toString().uppercase()
    if (upper != asCharSequence().toString()) replace(0, length, upper)
}
