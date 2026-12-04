package com.carvolf.carvolfgarage.app.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.carvolf.carvolfgarage.app.designsystem.CvIcons
import com.carvolf.carvolfgarage.app.designsystem.CvTheme
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvElevation
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvIconSize
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvLayout
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvRadius
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvSpacing
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvStroke
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvType
import com.carvolf.carvolfgarage.app.designsystem.tokens.Tone
import com.carvolf.carvolfgarage.app.designsystem.tokens.tone

/*
 * Feedback: inline alerts, empty/error/loading states, dialogs, sheets and toasts. Form errors are inline
 * (CvFormField); toasts are only for results of something that finished in the background.
 */

/** An inline message on a screen (.cn-alert): 1px stroke, 6dp corners, a tone icon, title and text. */
@Composable
fun CvAlert(
    message: String,
    modifier: Modifier = Modifier,
    tone: Tone = Tone.Info,
    title: String? = null,
    action: (@Composable () -> Unit)? = null,
) {
    val colors = CvTheme.colors
    val c = colors.tone(tone)
    val icon = when (tone) {
        Tone.Success -> CvIcons.CircleCheck
        Tone.Warning, Tone.Pending -> CvIcons.TriangleAlert
        Tone.Error -> CvIcons.CircleAlert
        Tone.Info, Tone.Neutral -> CvIcons.Info
    }
    Row(
        modifier.fillMaxWidth()
            .background(if (tone == Tone.Neutral) colors.surface else c.subtle, CvRadius.controlShape)
            .border(CvStroke.hairline, if (tone == Tone.Neutral) colors.border else c.color.copy(alpha = 0.35f), CvRadius.controlShape)
            .padding(horizontal = CvSpacing.md, vertical = CvSpacing.sm + CvSpacing.xxs)
            .semantics(mergeDescendants = true) { if (tone == Tone.Error || tone == Tone.Warning) liveRegion = LiveRegionMode.Polite },
        horizontalArrangement = Arrangement.spacedBy(CvSpacing.sm),
    ) {
        Icon(icon, contentDescription = null, tint = c.text, modifier = Modifier.padding(top = 2.dp).size(CvIconSize.sm))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(CvSpacing.xxs)) {
            if (title != null) Text(title, style = CvType.label, color = c.text)
            Text(message, style = CvType.body, color = if (title != null) colors.textSecondary else c.text)
            if (action != null) Box(Modifier.padding(top = CvSpacing.xs)) { action() }
        }
    }
}

/**
 * Empty state (.cn-empty): a 40dp icon, one sentence saying why it's empty, and the one next action.
 * Sits inside a scrollable column so pull to refresh still works on an empty list.
 */
@Composable
fun CvEmptyState(
    message: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    icon: ImageVector = CvIcons.Inbox,
    action: (@Composable () -> Unit)? = null,
) {
    val colors = CvTheme.colors
    LazyColumn(modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        item {
            Column(
                Modifier.widthIn(max = CvLayout.dialogMaxWidth).padding(CvSpacing.xxl),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(CvSpacing.sm),
            ) {
                Icon(icon, contentDescription = null, tint = colors.textMuted, modifier = Modifier.size(CvIconSize.xl).padding(bottom = CvSpacing.xs))
                if (title != null) Text(title, style = CvType.label, color = colors.textPrimary, textAlign = TextAlign.Center)
                Text(message, style = CvType.body, color = colors.textMuted, textAlign = TextAlign.Center)
                if (action != null) Box(Modifier.padding(top = CvSpacing.sm)) { action() }
            }
        }
    }
}

/** A failed load: what happened and Try Again. */
@Composable
fun CvErrorState(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    CvEmptyState(message, modifier, icon = CvIcons.CircleAlert, action = { CvButton("Try Again", onClick = onRetry, variant = ButtonVariant.Outline) })
}

/** First load of a screen with nothing to show yet. Lists use skeleton rows ([CvListSkeleton]) instead. */
@Composable
fun CvLoadingState(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CvSpinner() }
}

/** Skeleton rows the shape of CvListRow, for the first load of a list. */
@Composable
fun CvListSkeleton(rows: Int = 6, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth()) {
        repeat(rows) {
            Column(Modifier.fillMaxWidth().padding(horizontal = CvSpacing.rowHorizontal, vertical = CvSpacing.rowVertical), verticalArrangement = Arrangement.spacedBy(CvSpacing.sm)) {
                Row { CvSkeleton(Modifier.height(18.dp).fillMaxWidth(0.4f)); Box(Modifier.weight(1f)); CvSkeleton(Modifier.height(18.dp).fillMaxWidth(0.25f)) }
                CvSkeleton(Modifier.height(14.dp).fillMaxWidth(0.7f))
                CvSkeleton(Modifier.height(12.dp).fillMaxWidth(0.55f))
            }
            CvDivider()
        }
    }
}

/**
 * A dialog (.cn-dialog-content): elevated surface, 16dp corners, 1px ring, title and description, and a
 * muted footer holding the buttons with the main one last. Max 480dp wide; full width less 32dp on phones.
 */
@Composable
fun CvDialog(
    title: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    buttons: @Composable () -> Unit,
    content: (@Composable ColumnScope.() -> Unit)? = null,
) {
    val colors = CvTheme.colors
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier.padding(CvSpacing.page).widthIn(max = CvLayout.dialogMaxWidth).fillMaxWidth().semantics { paneTitle = title },
            shape = CvRadius.cardShape,
            color = colors.surfaceElevated,
            border = BorderStroke(CvStroke.hairline, colors.border),
            shadowElevation = CvElevation.modal,
        ) {
            Column {
                Column(Modifier.padding(CvSpacing.lg), verticalArrangement = Arrangement.spacedBy(CvSpacing.sm)) {
                    Text(title, style = CvType.h4, color = colors.textPrimary, modifier = Modifier.semantics { heading() })
                    if (description != null) Text(description, style = CvType.body, color = colors.textMuted)
                    if (content != null) Column(Modifier.padding(top = CvSpacing.sm), verticalArrangement = Arrangement.spacedBy(CvSpacing.md), content = content)
                }
                CvDivider()
                Box(Modifier.fillMaxWidth().background(colors.muted.copy(alpha = 0.5f)).padding(CvSpacing.lg)) {
                    CvButtonRow(Modifier.fillMaxWidth()) { buttons() }
                }
            }
        }
    }
}

/**
 * Confirm before an action that can't be undone. The title names the object ("Void invoice INV-2027-0142?"),
 * the description says what will happen, and the confirm button repeats the action.
 */
@Composable
fun CvConfirmDialog(
    title: String,
    description: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    dismissLabel: String = "Cancel",
    destructive: Boolean = false,
) {
    CvDialog(title, onDismiss, description = description, buttons = {
        CvButton(dismissLabel, onClick = onDismiss, variant = ButtonVariant.Outline)
        CvButton(confirmLabel, onClick = onConfirm, variant = if (destructive) ButtonVariant.Destructive else ButtonVariant.Primary)
    })
}

/**
 * A bottom sheet, the phone form of the web's Sheet (drawer): elevated surface, 16dp top corners, over the
 * scrim. Use for short forms and pickers that belong to the screen underneath.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CvBottomSheet(title: String, onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    val colors = CvTheme.colors
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = CvRadius.sheetShape,
        containerColor = colors.surfaceElevated,
        scrimColor = colors.scrim,
        tonalElevation = 0.dp,
        dragHandle = { Box(Modifier.padding(top = CvSpacing.sm).size(width = 32.dp, height = 4.dp).background(colors.borderStrong, CvRadius.xsShape)) },
    ) {
        Column(
            Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = CvSpacing.page).padding(bottom = CvSpacing.page).semantics { paneTitle = title },
            verticalArrangement = Arrangement.spacedBy(CvSpacing.lg),
        ) {
            Text(title, style = CvType.h3, color = colors.textPrimary, modifier = Modifier.padding(top = CvSpacing.sm).semantics { heading() })
            content()
        }
    }
}

/** Where toasts appear. Show one with `snackbar.showSnackbar("Work started.")`, in sentence case. */
@Composable
fun CvToastHost(state: SnackbarHostState, modifier: Modifier = Modifier) {
    val colors = CvTheme.colors
    SnackbarHost(state, modifier) { data ->
        Snackbar(
            snackbarData = data,
            shape = CvRadius.cardShape,
            containerColor = if (colors.isDark) colors.surfaceElevated else colors.textPrimary,
            contentColor = if (colors.isDark) colors.textPrimary else colors.surface,
            actionColor = if (colors.isDark) colors.primary else colors.primarySubtle,
        )
    }
}
