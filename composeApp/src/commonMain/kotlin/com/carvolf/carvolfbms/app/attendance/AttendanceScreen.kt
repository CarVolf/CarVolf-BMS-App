package com.carvolf.carvolfbms.app.attendance

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carvolf.carvolfbms.app.gatepass.QrScanner
import com.carvolf.carvolfbms.app.ghostm.GmIcons
import com.carvolf.carvolfbms.app.ghostm.GmTheme
import com.carvolf.carvolfbms.app.ghostm.components.ButtonSize
import com.carvolf.carvolfbms.app.ghostm.components.FieldKind
import com.carvolf.carvolfbms.app.ghostm.components.GmAlert
import com.carvolf.carvolfbms.app.ghostm.components.GmButton
import com.carvolf.carvolfbms.app.ghostm.components.GmCard
import com.carvolf.carvolfbms.app.ghostm.components.GmConfirmDialog
import com.carvolf.carvolfbms.app.ghostm.components.GmDivider
import com.carvolf.carvolfbms.app.ghostm.components.GmErrorState
import com.carvolf.carvolfbms.app.ghostm.components.GmFormSheet
import com.carvolf.carvolfbms.app.ghostm.components.GmIconButton
import com.carvolf.carvolfbms.app.ghostm.components.GmKeyValue
import com.carvolf.carvolfbms.app.ghostm.components.GmListRow
import com.carvolf.carvolfbms.app.ghostm.components.GmListSkeleton
import com.carvolf.carvolfbms.app.ghostm.components.GmPageColumn
import com.carvolf.carvolfbms.app.ghostm.components.GmSpinner
import com.carvolf.carvolfbms.app.ghostm.components.GmStatCard
import com.carvolf.carvolfbms.app.ghostm.components.GmStatGrid
import com.carvolf.carvolfbms.app.ghostm.components.GmTextField
import com.carvolf.carvolfbms.app.ghostm.components.GmTopBar
import com.carvolf.carvolfbms.app.ghostm.components.UpperCase
import com.carvolf.carvolfbms.app.ghostm.tokens.GmLayout
import com.carvolf.carvolfbms.app.ghostm.tokens.GmRadius
import com.carvolf.carvolfbms.app.ghostm.tokens.GmSpacing
import com.carvolf.carvolfbms.app.ghostm.tokens.GmStroke
import com.carvolf.carvolfbms.app.ghostm.tokens.GmType
import com.carvolf.carvolfbms.app.ghostm.tokens.Tone
import com.carvolf.carvolfbms.app.ui.StatusBadge
import com.carvolf.carvolfbms.app.ui.Statuses
import com.carvolf.carvolfbms.app.ui.formatDuration
import com.carvolf.carvolfbms.app.ui.formatTime
import com.carvolf.carvolfbms.shared.api.AttendanceDay
import com.carvolf.carvolfbms.shared.api.AttendanceToday
import com.carvolf.carvolfbms.shared.api.MyAttendance
import com.carvolf.carvolfbms.shared.format.formatDate
import com.carvolf.carvolfbms.shared.format.monthLabel
import com.carvolf.carvolfbms.shared.format.weekdayLabel
import org.koin.compose.viewmodel.koinViewModel

/**
 * The Attendance tab, as the web's My Attendance: today's check-in, then the month. Always the signed-in person's own
 * record. Checking in needs the code on the garage's QR poster and the phone's location when the garage asks for them.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceScreen(viewModel: AttendanceViewModel = koinViewModel()) {
    val remote by viewModel.attendance.collectAsStateWithLifecycle()
    val check by viewModel.check.collectAsStateWithLifecycle()
    var confirming by rememberSaveable { mutableStateOf(false) }
    LifecycleResumeEffect(viewModel) {
        viewModel.reloadQuietly()
        onPauseOrDispose {}
    }
    val today = remote.data?.today
    val locate = rememberPlaceRequest { result ->
        when (result) {
            is PlaceResult.Found -> viewModel.submit(result.place)
            is PlaceResult.Failed -> viewModel.failed(result.message)
        }
    }
    DisposableEffect(viewModel) { onDispose { viewModel.stopLocating() } }
    val send: () -> Unit = {
        if (today?.requireLocation == true) {
            viewModel.locating()
            locate()
        } else viewModel.submit()
    }

    Column(Modifier.fillMaxSize()) {
        GmTopBar("Attendance")
        PullToRefreshBox(isRefreshing = remote.refreshing, onRefresh = viewModel::refresh, modifier = Modifier.weight(1f)) {
            val data = remote.data
            when {
                data == null && remote.error != null && !remote.loading -> GmErrorState(remote.error!!, onRetry = viewModel::refresh)
                data == null -> GmListSkeleton()
                else -> GmPageColumn {
                    remote.error?.let { GmAlert(it, tone = Tone.Error) }
                    check.done?.let { GmAlert(it, tone = Tone.Success) }
                    if (!check.scanning) check.error?.let { GmAlert(it, tone = Tone.Error) }
                    TodayCard(data.today, busy = check.busy && !check.scanning, onCheck = {
                        viewModel.start(scan = data.today.requireQr)
                        when {
                            data.today.requireQr -> Unit
                            // One tap would end the day, and it can't be undone here.
                            data.today.next == "out" -> confirming = true
                            else -> send()
                        }
                    })
                    Month(data, loading = remote.loading, onMove = viewModel::showMonth)
                }
            }
        }
    }

    if (confirming) GmConfirmDialog(
        title = "Check out for today?",
        description = "You can't check in again today. Your manager can correct it on the website.",
        confirmLabel = "Check Out",
        onConfirm = { confirming = false; send() },
        onDismiss = { confirming = false },
    )
    if (check.scanning && today != null) CodeSheet(today, check, viewModel, onSend = send)
}

@Composable
private fun TodayCard(today: AttendanceToday, busy: Boolean, onCheck: () -> Unit) {
    val colors = GmTheme.colors
    GmCard(title = "Today", description = "${formatDate(today.day)} · Shift ${today.shift}") {
        Column(verticalArrangement = Arrangement.spacedBy(GmSpacing.md)) {
            Row {
                if (today.kind == "open" || today.kind == "not_employed") Text("Not checked in", style = GmType.body, color = colors.textMuted)
                else StatusBadge(Statuses.attendanceDay, today.kind)
            }
            Column(verticalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                GmKeyValue("Checked In", formatTime(today.checkIn) ?: "—", numeric = true)
                GmKeyValue("Checked Out", formatTime(today.checkOut) ?: "—", numeric = true)
                GmKeyValue("Worked", today.workedMinutes?.let(::formatDuration) ?: "—", numeric = true)
            }
            when {
                today.next == "done" -> Text("You have checked out for today.", style = GmType.body, color = colors.textMuted)
                today.next == "on_leave" -> Text("You are on leave today. Ask your manager to change it if you came in.", style = GmType.body, color = colors.textMuted)
                !today.canCheck -> GmAlert("The garage's attendance QR isn't set up yet. Ask your manager to create it in Attendance → Settings on the website.", tone = Tone.Warning)
                else -> {
                    GmButton(
                        if (today.next == "out") "Check Out" else "Check In",
                        onClick = onCheck,
                        leadingIcon = if (today.requireQr) GmIcons.ScanLine else null,
                        size = ButtonSize.Large,
                        loading = busy,
                        fullWidth = true,
                    )
                    val needs = listOfNotNull("the QR on the garage's poster".takeIf { today.requireQr }, "your location".takeIf { today.requireLocation })
                    if (needs.isNotEmpty()) Text("Needs ${needs.joinToString(" and ")}.", style = GmType.bodySmall, color = colors.textMuted)
                }
            }
        }
    }
}

/** Wider than tall, so the code field shows below the camera without scrolling. */
private const val CAMERA_RATIO = 4f / 3f

/** The camera for the garage's poster, or its code typed in. */
@Composable
private fun CodeSheet(today: AttendanceToday, check: CheckState, viewModel: AttendanceViewModel, onSend: () -> Unit) {
    val colors = GmTheme.colors
    val code = rememberTextFieldState()
    val action = if (check.out) "Check Out" else "Check In"
    val sendTyped = { if (!check.busy && viewModel.useCode(code.text.toString())) onSend() }
    // Typing: the camera makes room, so the field and what's wrong with it stay above the keyboard.
    val typing = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    GmFormSheet(
        action,
        onDismiss = viewModel::closeScanner,
        subtitle = "Scan the attendance QR at the entrance",
        actions = { GmButton(action, onClick = { sendTyped() }, size = ButtonSize.Large, loading = check.busy, modifier = Modifier.weight(1f)) },
    ) {
        GmPageColumn(maxWidth = GmLayout.formMaxWidth) {
            check.error?.let { GmAlert(it, tone = Tone.Error) }
            if (!typing) Box(
                Modifier.fillMaxWidth().aspectRatio(CAMERA_RATIO).clip(GmRadius.cardShape).border(GmStroke.hairline, colors.border, GmRadius.cardShape),
                contentAlignment = Alignment.Center,
            ) {
                QrScanner(
                    onScanned = { text ->
                        viewModel.onScanned(text)?.let {
                            code.setTextAndPlaceCursorAtEnd(it)
                            onSend()
                        }
                    },
                    modifier = Modifier.fillMaxSize(),
                    instead = "Type the code printed under the QR.",
                ) { reason -> GmAlert(reason, tone = Tone.Info) }
                if (check.busy) GmSpinner()
            }
            if (today.requireLocation) Text(
                "Your phone's location is checked against the garage. Only the distance is saved.",
                style = GmType.bodySmall, color = colors.textMuted,
            )
            GmTextField(
                code,
                label = "Garage Code",
                kind = FieldKind.Code,
                inputTransformation = UpperCase,
                placeholder = "ABCD2345",
                helper = "Printed under the QR, if it won't scan.",
                error = check.codeError,
                imeAction = ImeAction.Done,
                onImeAction = { sendTyped() },
            )
        }
    }
}

@Composable
private fun Month(data: MyAttendance, loading: Boolean, onMove: (Int) -> Unit) {
    val colors = GmTheme.colors
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        GmIconButton(GmIcons.ChevronLeft, "Previous month", onClick = { onMove(-1) }, enabled = !loading)
        Text(monthLabel(data.month), style = GmType.h4, color = colors.textPrimary, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
        GmIconButton(GmIcons.ChevronRight, "Next month", onClick = { onMove(1) }, enabled = !loading && data.month < data.today.day.take(7))
    }
    val s = data.summary
    GmStatGrid(
        content = listOf(
            { m -> GmStatCard("Present", "${s.present}", m, hint = if (s.halfDay > 0) "+ ${s.halfDay} half day${if (s.halfDay == 1) "" else "s"}" else "${s.percent}% of working days") },
            { m -> GmStatCard("Absent", "${s.absent}", m, hint = "days") },
            { m -> GmStatCard("Late", "${s.late}", m, hint = "days") },
            { m -> GmStatCard("On Leave", if (s.leave % 1.0 == 0.0) "${s.leave.toInt()}" else "${s.leave}", m, hint = "days") },
        ),
    )
    val days = data.shownDays
    if (days.isEmpty()) Text("Nothing recorded this month yet.", style = GmType.body, color = colors.textMuted)
    else GmCard(contentPadding = false) {
        days.forEachIndexed { i, day ->
            if (i > 0) GmDivider()
            GmListRow(weekdayLabel(day.day), description = dayText(day), titleTrailing = { StatusBadge(Statuses.attendanceDay, day.kind) })
        }
    }
}

/** What a day's row says under its date: the times, or the holiday's name or leave type. */
private fun dayText(day: AttendanceDay): String? {
    val times = formatTime(day.checkIn)?.let { from -> formatTime(day.checkOut)?.let { "$from – $it" } ?: "$from – not checked out" }
    return listOfNotNull(
        times,
        day.workedMinutes?.takeIf { it > 0 }?.let(::formatDuration),
        day.holiday.takeIf { day.kind == "holiday" },
        day.leaveType?.let { "${it.replaceFirstChar { c -> c.uppercase() }} Leave" },
    ).joinToString(" · ").ifEmpty { null }
}
