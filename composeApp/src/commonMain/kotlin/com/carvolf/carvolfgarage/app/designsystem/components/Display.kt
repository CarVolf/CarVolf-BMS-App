package com.carvolf.carvolfgarage.app.designsystem.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carvolf.carvolfgarage.app.designsystem.CvTheme
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvControlSize
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvIconSize
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvMotion
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvRadius
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvSpacing
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvStroke
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvType
import com.carvolf.carvolfgarage.app.designsystem.tokens.Tone
import com.carvolf.carvolfgarage.app.designsystem.tokens.tone

/*
 * Small display pieces: status badge, number plate, avatar, filter chip, progress bar, spinner, skeleton.
 */

/**
 * Status badge, as the web's StatusBadge (.cn-badge): 20dp tall, 6dp corners, subtle fill, tone text.
 * Colour is never the only signal: the label always says the status. Take label and tone from one
 * mapping per domain (app/ui/Status.kt), never inline.
 */
@Composable
fun CvStatusBadge(label: String, tone: Tone, modifier: Modifier = Modifier, icon: ImageVector? = null) {
    val c = CvTheme.colors.tone(tone)
    Row(
        modifier.heightIn(min = 20.dp).background(c.subtle, CvRadius.controlShape).padding(horizontal = CvSpacing.sm, vertical = CvSpacing.xxs),
        horizontalArrangement = Arrangement.spacedBy(CvSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) Icon(icon, contentDescription = null, tint = c.text, modifier = Modifier.size(12.dp))
        Text(label, style = CvType.labelSmall, color = c.text, maxLines = 1)
    }
}

/** An Indian registration number as a small white plate with a black edge, in both themes. */
@Composable
fun CvPlate(registration: String, modifier: Modifier = Modifier, large: Boolean = false) {
    val colors = CvTheme.colors
    Box(
        modifier.background(colors.plateBackground, CvRadius.xsShape).border(CvStroke.default, colors.plateBorder, CvRadius.xsShape)
            .padding(horizontal = if (large) CvSpacing.sm else CvSpacing.inline, vertical = CvSpacing.xxs),
    ) {
        Text(
            registration,
            style = if (large) CvType.codeLarge.copy(fontSize = 16.sp, lineHeight = 22.sp) else CvType.code,
            color = colors.plateText,
            maxLines = 1,
            modifier = Modifier.semantics { contentDescription = "Registration $registration" },
        )
    }
}

enum class AvatarSize(internal val size: Dp, internal val text: androidx.compose.ui.unit.TextUnit) {
    Small(24.dp, 10.sp), Medium(32.dp, 12.sp), Large(40.dp, 14.sp)
}

/** Initials on a muted 6dp-cornered square (Ghost-UI .cn-avatar); never a circle. */
@Composable
fun CvAvatar(name: String, modifier: Modifier = Modifier, size: AvatarSize = AvatarSize.Medium) {
    val colors = CvTheme.colors
    val initials = name.split(' ', '.', '-').filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }
    Box(
        modifier.size(size.size).background(colors.muted, CvRadius.controlShape).semantics { contentDescription = name },
        contentAlignment = Alignment.Center,
    ) {
        Text(initials, style = CvType.labelSmall.copy(fontSize = size.text), color = colors.textMuted)
    }
}

/** Overlapping avatars with a "+N" tile when there are more than [max]. */
@Composable
fun CvAvatarGroup(names: List<String>, modifier: Modifier = Modifier, max: Int = 3, size: AvatarSize = AvatarSize.Medium) {
    val colors = CvTheme.colors
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(-(size.size / 4))) {
        names.take(max).forEach { CvAvatar(it, Modifier.border(2.dp, colors.surface, CvRadius.controlShape), size) }
        if (names.size > max) {
            Box(
                Modifier.size(size.size).background(colors.muted, CvRadius.controlShape).border(2.dp, colors.surface, CvRadius.controlShape),
                contentAlignment = Alignment.Center,
            ) { Text("+${names.size - max}", style = CvType.labelSmall.copy(fontSize = size.text), color = colors.textMuted) }
        }
    }
}

/**
 * Filter chip (the web's FilterChips): 32dp, 1px stroke; selected has a blue stroke on the info tint.
 * Chips filter a list; they are not tabs and not badges.
 */
@Composable
fun CvFilterChip(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, count: Int? = null) {
    val colors = CvTheme.colors
    Box(
        modifier
            .heightIn(min = CvControlSize.minTouchTarget)
            .selectable(selected, role = Role.Checkbox, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            Modifier.height(CvControlSize.sm)
                .background(if (selected) colors.infoSubtle else colors.surface, CvRadius.controlShape)
                .border(CvStroke.default, if (selected) colors.primary else colors.borderStrong, CvRadius.controlShape)
                .padding(horizontal = CvSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(CvSpacing.inline),
        ) {
            Text(label, style = CvType.label.copy(fontSize = 13.sp), color = if (selected) colors.infoText else colors.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (count != null) Text(count.toString(), style = CvType.label.copy(fontSize = 13.sp, fontFeatureSettings = "tnum"), color = colors.textMuted)
        }
    }
}

/** Determinate progress (.cn-progress): a 6dp muted track with 2dp corners. [progress] is 0..1. */
@Composable
fun CvProgressBar(progress: Float, contentDescription: String, modifier: Modifier = Modifier, tone: Tone? = null) {
    val colors = CvTheme.colors
    val value by animateFloatAsState(progress.coerceIn(0f, 1f), tween(CvMotion.slow))
    val shape = RoundedCornerShape(2.dp)
    Box(
        modifier.fillMaxWidth().height(6.dp).background(colors.muted, shape).semantics {
            this.contentDescription = contentDescription
            progressBarRangeInfo = ProgressBarRangeInfo(progress.coerceIn(0f, 1f), 0f..1f)
        },
    ) {
        Box(Modifier.fillMaxWidth(value).fillMaxHeight().background(tone?.let { colors.tone(it).color } ?: colors.primary, shape))
    }
}

/** Indeterminate wait. Prefer [CvSkeleton] rows where the shape of the content is known. */
@Composable
fun CvSpinner(modifier: Modifier = Modifier, size: Dp = CvIconSize.lg) {
    CircularProgressIndicator(modifier.size(size).semantics { contentDescription = "Loading" }, color = CvTheme.colors.primary, strokeWidth = 2.dp, trackColor = CvTheme.colors.muted)
}

/** A placeholder block in the muted colour (.cn-skeleton) that gently pulses while content loads. */
@Composable
fun CvSkeleton(modifier: Modifier = Modifier) {
    val pulse by rememberInfiniteTransition(label = "skeleton").animateFloat(
        initialValue = 1f, targetValue = 0.55f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "alpha",
    )
    Box(modifier.alpha(pulse).background(CvTheme.colors.muted, CvRadius.controlShape))
}
