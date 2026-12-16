@file:OptIn(ExperimentalMaterial3Api::class)

package com.carvolf.carvolfbms.app.design.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.carvolf.carvolfbms.app.design.theme.IconSize
import com.carvolf.carvolfbms.app.design.theme.Spacing
import com.carvolf.carvolfbms.app.design.theme.Tone
import com.carvolf.carvolfbms.app.design.theme.Widths
import com.carvolf.carvolfbms.app.design.theme.colors

/*
 * Feedback: inline alerts, empty/error/loading states and the confirm dialog. Form errors are inline in the field's
 * supportingText; snackbars are only for results of something that finished in the background.
 */

/**
 * An inline message on a screen: the tone's subtle fill, an icon per tone, optional title and action.
 * Errors and warnings are announced as polite live regions.
 */
@Composable
fun InlineAlert(
    message: String,
    modifier: Modifier = Modifier,
    tone: Tone = Tone.Info,
    title: String? = null,
    action: (@Composable () -> Unit)? = null,
) {
    val c = tone.colors
    val icon = when (tone) {
        Tone.Success -> Icons.Outlined.CheckCircle
        Tone.Warning, Tone.Pending -> Icons.Outlined.WarningAmber
        Tone.Error -> Icons.Outlined.ErrorOutline
        Tone.Info, Tone.Neutral -> Icons.Outlined.Info
    }
    Surface(
        modifier.fillMaxWidth()
            .semantics(mergeDescendants = true) { if (tone == Tone.Error || tone == Tone.Warning) liveRegion = LiveRegionMode.Polite },
        shape = MaterialTheme.shapes.medium,
        color = c.subtle,
        contentColor = c.text,
    ) {
        Row(Modifier.padding(Spacing.md), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Icon(icon, contentDescription = null, tint = c.text, modifier = Modifier.size(IconSize.md))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
                if (title != null) Text(title, style = MaterialTheme.typography.titleSmall, color = c.text)
                Text(message, style = MaterialTheme.typography.bodyMedium, color = c.text)
                if (action != null) Box(Modifier.padding(top = Spacing.sm)) { action() }
            }
        }
    }
}

/**
 * Empty state: an icon, one sentence saying why it's empty, and the one next action. A full-height lazy list, so
 * pull to refresh still works on an empty list; never put it inside a scrolling column.
 */
@Composable
fun EmptyState(
    message: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    icon: ImageVector = Icons.Outlined.Inbox,
    action: (@Composable () -> Unit)? = null,
) {
    val colorScheme = MaterialTheme.colorScheme
    LazyColumn(modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        item {
            Column(
                Modifier.widthIn(max = Widths.dialog).padding(Spacing.sm),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = Spacing.xs).size(IconSize.lg),
                )
                if (title != null) {
                    Text(title, style = MaterialTheme.typography.titleMedium, color = colorScheme.onSurface, textAlign = TextAlign.Center)
                }
                Text(message, style = MaterialTheme.typography.bodyMedium, color = colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                if (action != null) Box(Modifier.padding(top = Spacing.sm)) { action() }
            }
        }
    }
}

/** A failed load: what happened and Try Again. Full height, like [EmptyState]. */
@Composable
fun ErrorState(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    EmptyState(message, modifier, icon = Icons.Outlined.ErrorOutline, action = {
        OutlinedButton(onClick = onRetry) { Text("Try Again") }
    })
}

/** First load of a screen with nothing to show yet: a centred spinner. Lists use [ListSkeleton] instead. */
@Composable
fun LoadingState(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(Modifier.semantics { contentDescription = "Loading" })
    }
}

/** Pulsing skeleton rows the shape of a list row, for the first load of a list. */
@Composable
fun ListSkeleton(rows: Int = 6, modifier: Modifier = Modifier) {
    val pulse by rememberInfiniteTransition(label = "skeleton").animateFloat(
        initialValue = 1f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "alpha",
    )
    Column(modifier.fillMaxWidth()) {
        repeat(rows) {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = Spacing.sm, vertical = Spacing.sm),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                Row {
                    SkeletonBlock(pulse, Modifier.height(18.dp).fillMaxWidth(0.4f))
                    Box(Modifier.weight(1f))
                    SkeletonBlock(pulse, Modifier.height(18.dp).fillMaxWidth(0.25f))
                }
                SkeletonBlock(pulse, Modifier.height(14.dp).fillMaxWidth(0.7f))
                SkeletonBlock(pulse, Modifier.height(12.dp).fillMaxWidth(0.55f))
            }
            HorizontalDivider()
        }
    }
}

@Composable
private fun SkeletonBlock(pulse: Float, modifier: Modifier) {
    Box(modifier.alpha(pulse).background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.extraSmall))
}

/**
 * Confirm before an action that can't be undone. The title names the object ("Void invoice INV-2027-0142?"), the
 * description says what will happen, and the confirm button repeats the action; [destructive] makes it red.
 */
@Composable
fun ConfirmDialog(
    title: String,
    description: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    dismissLabel: String = "Cancel",
    destructive: Boolean = false,
) {
    val colorScheme = MaterialTheme.colorScheme
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, modifier = Modifier.semantics { heading() }) },
        text = { Text(description) },
        confirmButton = {
            if (destructive) {
                Button(
                    onClick = onConfirm,
                    colors = ButtonDefaults.buttonColors(containerColor = colorScheme.error, contentColor = colorScheme.onError),
                ) { Text(confirmLabel) }
            } else {
                TextButton(onClick = onConfirm) { Text(confirmLabel) }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(dismissLabel) } },
    )
}
