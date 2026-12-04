package com.carvolf.carvolfgarage.app.designsystem.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carvolf.carvolfgarage.app.designsystem.CvTheme
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvColors
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvControlSize
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvIconSize
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvMotion
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvRadius
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvSpacing
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvStroke
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvType

/*
 * Buttons, as Ghost-UI's .cn-button. Blue (Primary) for one action per screen or section; Outline for every
 * other action; Ghost for Cancel and row or toolbar actions; Destructive (a red tint) for destructive
 * actions, always behind CvConfirmDialog; Link for inline navigation. Secondary is a grey fill, rarely needed.
 */

enum class ButtonVariant { Primary, Outline, Secondary, Ghost, Destructive, Link }

enum class ButtonSize(internal val height: Dp, internal val padding: Dp, internal val icon: Dp) {
    Small(CvControlSize.sm, 12.dp, CvIconSize.xs),
    Medium(CvControlSize.md, CvSpacing.lg, CvIconSize.sm),
    /** Workshop screens (job card steps, QC, gate) and sign-in. */
    Large(CvControlSize.lg, CvSpacing.xl, CvIconSize.sm);

    /** Read from the theme, so it carries the brand font. */
    internal val text: TextStyle
        @Composable @ReadOnlyComposable get() = if (this == Small) CvType.label.copy(fontSize = 13.sp) else CvType.label
}

private data class ButtonColors(val container: Color, val pressed: Color, val content: Color, val border: Color?)

private fun CvColors.button(variant: ButtonVariant) = when (variant) {
    ButtonVariant.Primary -> ButtonColors(primary, primaryHover, onPrimary, null)
    ButtonVariant.Outline -> ButtonColors(surface, muted, textPrimary, borderStrong)
    ButtonVariant.Secondary -> ButtonColors(muted, border, textPrimary, null)
    ButtonVariant.Ghost -> ButtonColors(Color.Transparent, muted, textPrimary, null)
    ButtonVariant.Destructive -> ButtonColors(errorSubtle, error.copy(alpha = 0.2f), errorText, null)
    ButtonVariant.Link -> ButtonColors(Color.Transparent, Color.Transparent, textLink, null)
}

/**
 * @param loading shows a spinner beside the label and blocks clicks; the label stays so the button keeps its size.
 * @param fullWidth fills the row, for the main action of a form or a sticky action bar.
 */
@Composable
fun CvButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: ButtonVariant = ButtonVariant.Primary,
    size: ButtonSize = ButtonSize.Medium,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    enabled: Boolean = true,
    loading: Boolean = false,
    fullWidth: Boolean = false,
) {
    ButtonFrame(
        onClick = onClick,
        modifier = modifier.then(if (fullWidth) Modifier.fillMaxWidth() else Modifier),
        variant = variant,
        enabled = enabled,
        loading = loading,
        height = size.height,
        padding = if (variant == ButtonVariant.Link) PaddingValues(0.dp) else PaddingValues(horizontal = size.padding),
    ) { content ->
        Row(horizontalArrangement = Arrangement.spacedBy(CvSpacing.inline, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically) {
            when {
                loading -> CircularProgressIndicator(Modifier.size(size.icon), color = content, strokeWidth = 1.5.dp)
                leadingIcon != null -> Icon(leadingIcon, contentDescription = null, tint = content, modifier = Modifier.size(size.icon))
            }
            Text(
                text,
                style = size.text,
                color = content,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textDecoration = if (variant == ButtonVariant.Link) TextDecoration.Underline else null,
            )
            if (trailingIcon != null) Icon(trailingIcon, contentDescription = null, tint = content, modifier = Modifier.size(size.icon))
        }
    }
}

/** Icon-only button. [contentDescription] is required: it is the button's only label for screen readers. */
@Composable
fun CvIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: ButtonVariant = ButtonVariant.Ghost,
    size: ButtonSize = ButtonSize.Medium,
    enabled: Boolean = true,
) {
    ButtonFrame(
        onClick = onClick,
        modifier = modifier.semantics { this.contentDescription = contentDescription }.size(size.height),
        variant = variant,
        enabled = enabled,
        loading = false,
        height = size.height,
        padding = PaddingValues(0.dp),
    ) { content ->
        Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(if (size == ButtonSize.Large) CvIconSize.md else size.icon))
    }
}

@Composable
private fun ButtonFrame(
    onClick: () -> Unit,
    modifier: Modifier,
    variant: ButtonVariant,
    enabled: Boolean,
    loading: Boolean,
    height: Dp,
    padding: PaddingValues,
    content: @Composable (Color) -> Unit,
) {
    val colors = CvTheme.colors
    val spec = colors.button(variant)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val focused by interaction.collectIsFocusedAsState()
    val active = enabled && !loading
    val container by animateColorAsState(
        when {
            !enabled && variant != ButtonVariant.Ghost && variant != ButtonVariant.Link -> colors.disabledBackground
            pressed -> spec.pressed
            else -> spec.container
        },
        tween(CvMotion.fast),
    )
    val content = if (enabled) spec.content else colors.disabledText

    Surface(
        onClick = onClick,
        enabled = active,
        shape = CvRadius.controlShape,
        color = container,
        contentColor = content,
        border = spec.border?.let { BorderStroke(CvStroke.hairline, if (enabled) it else colors.border) },
        interactionSource = interaction,
        modifier = modifier
            .semantics(mergeDescendants = true) { if (loading) stateDescription = "Working" }
            .then(if (focused) Modifier.border(CvStroke.focusHalo, colors.focusRing.copy(alpha = 0.5f), CvRadius.controlShape) else Modifier),
    ) {
        Box(Modifier.defaultMinSize(minHeight = height).height(height).padding(padding), contentAlignment = Alignment.Center) {
            content(content)
        }
    }
}

/** Buttons in a row, primary action last (rightmost), as the web's page and dialog footers. */
@Composable
fun CvButtonRow(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(CvSpacing.control, Alignment.End), verticalAlignment = Alignment.CenterVertically) {
        content()
    }
}

