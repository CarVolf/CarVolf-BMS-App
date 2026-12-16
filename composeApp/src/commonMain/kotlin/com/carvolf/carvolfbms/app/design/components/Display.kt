package com.carvolf.carvolfbms.app.design.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.carvolf.carvolfbms.app.design.theme.IconSize
import com.carvolf.carvolfbms.app.design.theme.Spacing
import com.carvolf.carvolfbms.app.design.theme.Tone
import com.carvolf.carvolfbms.app.design.theme.carVolf
import com.carvolf.carvolfbms.app.design.theme.colors
import com.carvolf.carvolfbms.app.design.theme.mono

/*
 * Small display pieces Material 3 has no component for: status badge, number plate, avatar, icon tile, timeline,
 * skeleton. (Filter chips, progress bars and spinners are Material's FilterChip, LinearProgressIndicator and
 * CircularProgressIndicator.)
 */

/** Size of the dot or icon at the start of a [StatusBadge]. */
private val BadgeMarker = 6.dp
private val BadgeIcon = 14.dp

/** One pulse of a [Skeleton], each way. */
private const val SKELETON_PULSE_MS = 900

/**
 * A status label on its tone's subtle fill, with a dot (or [icon]) in the tone colour. Colour is never the only
 * signal: [label] always says the status. Take label and tone from `Statuses.<group>` in Status.kt.
 */
@Composable
fun StatusBadge(label: String, tone: Tone, modifier: Modifier = Modifier, icon: ImageVector? = null) {
    val c = tone.colors
    Surface(modifier, shape = MaterialTheme.shapes.small, color = c.subtle, contentColor = c.text) {
        Row(
            Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xxs),
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = c.color, modifier = Modifier.size(BadgeIcon))
            } else {
                Box(Modifier.size(BadgeMarker).background(c.color, CircleShape))
            }
            Text(label, style = MaterialTheme.typography.labelMedium, color = c.text, maxLines = 1)
        }
    }
}

/** An Indian registration number as a white plate with a black edge and black mono text, in both themes. */
@Composable
fun NumberPlate(registration: String, modifier: Modifier = Modifier, large: Boolean = false) {
    val cv = MaterialTheme.carVolf
    Surface(
        modifier,
        shape = MaterialTheme.shapes.extraSmall,
        color = cv.plateBackground,
        contentColor = cv.plateText,
        border = BorderStroke(1.dp, cv.plateBorder),
    ) {
        val base = if (large) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium
        Text(
            registration,
            style = base.mono().copy(fontWeight = FontWeight.Bold),
            color = cv.plateText,
            maxLines = 1,
            modifier = Modifier
                .padding(horizontal = Spacing.sm, vertical = Spacing.sm)
                .semantics { contentDescription = "Registration $registration" },
        )
    }
}

/** Avatar diameters: 24, 32 and 40dp. */
enum class AvatarSize(internal val size: Dp) {
    Small(24.dp), Medium(32.dp), Large(40.dp)
}

/** A person's initials (two at most) on a primaryContainer circle; read out as [name]. */
@Composable
fun Avatar(name: String, modifier: Modifier = Modifier, size: AvatarSize = AvatarSize.Medium) {
    val initials = name.split(' ', '.', '-').filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }
    val style: TextStyle = when (size) {
        AvatarSize.Small -> MaterialTheme.typography.labelSmall
        AvatarSize.Medium -> MaterialTheme.typography.labelMedium
        AvatarSize.Large -> MaterialTheme.typography.labelLarge
    }
    Surface(
        modifier.size(size.size).clearAndSetSemantics { contentDescription = name },
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(initials, style = style, color = MaterialTheme.colorScheme.onPrimaryContainer, maxLines = 1)
        }
    }
}

/**
 * A decorative icon on a tinted square, for list leads and tiles. [tone] picks the tint; without one it is
 * primaryContainer.
 */
@Composable
fun IconTile(icon: ImageVector, modifier: Modifier = Modifier, tone: Tone? = null, size: Dp = 40.dp) {
    val toneColors = tone?.colors
    val fill = toneColors?.subtle ?: MaterialTheme.colorScheme.primaryContainer
    val ink = toneColors?.text ?: MaterialTheme.colorScheme.onPrimaryContainer
    Surface(modifier.size(size), shape = MaterialTheme.shapes.medium, color = fill, contentColor = ink) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = ink, modifier = Modifier.size(if (size >= 40.dp) IconSize.md else IconSize.sm))
        }
    }
}

/** One event in a [Timeline]. [tone] colours its marker; the title carries the meaning. */
data class TimelineEntry(val title: String, val description: String? = null, val tone: Tone = Tone.Neutral)

/** Events in order (job history, status changes): a tone-coloured dot per entry, joined by a hairline. */
@Composable
fun Timeline(entries: List<TimelineEntry>, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth()) {
        entries.forEachIndexed { i, entry ->
            val last = i == entries.lastIndex
            Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                Column(Modifier.fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.padding(top = 6.dp).size(8.dp).background(entry.tone.colors.color, CircleShape))
                    if (!last) {
                        Box(
                            Modifier.padding(top = Spacing.sm).width(1.dp).weight(1f)
                                .background(MaterialTheme.colorScheme.outlineVariant),
                        )
                    }
                }
                Column(
                    Modifier.weight(1f).padding(bottom = if (last) Spacing.none else Spacing.sm),
                    verticalArrangement = Arrangement.spacedBy(Spacing.xxs),
                ) {
                    Text(entry.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                    if (entry.description != null) {
                        Text(entry.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

/** A placeholder block in surfaceVariant that gently pulses while content loads. Size it with [modifier]. */
@Composable
fun Skeleton(modifier: Modifier = Modifier) {
    val pulse by rememberInfiniteTransition(label = "skeleton").animateFloat(
        initialValue = 1f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(tween(SKELETON_PULSE_MS), RepeatMode.Reverse),
        label = "alpha",
    )
    Box(modifier.alpha(pulse).background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.small))
}
