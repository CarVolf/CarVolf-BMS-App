package com.carvolf.carvolfbms.app.modules.appointments

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.carvolf.carvolfbms.app.ghostm.GmIcons
import com.carvolf.carvolfbms.app.ghostm.GmTheme
import com.carvolf.carvolfbms.app.ghostm.components.ButtonSize
import com.carvolf.carvolfbms.app.ghostm.components.ButtonVariant
import com.carvolf.carvolfbms.app.ghostm.components.GmActionBar
import com.carvolf.carvolfbms.app.ghostm.components.GmButton
import com.carvolf.carvolfbms.app.ghostm.components.GmCard
import com.carvolf.carvolfbms.app.ghostm.components.GmConfirmDialog
import com.carvolf.carvolfbms.app.ghostm.components.GmDivider
import com.carvolf.carvolfbms.app.ghostm.components.GmEmptyState
import com.carvolf.carvolfbms.app.ghostm.components.GmIconButton
import com.carvolf.carvolfbms.app.ghostm.components.GmIconText
import com.carvolf.carvolfbms.app.ghostm.components.GmKeyValue
import com.carvolf.carvolfbms.app.ghostm.components.GmListRow
import com.carvolf.carvolfbms.app.ghostm.components.GmMenuItem
import com.carvolf.carvolfbms.app.ghostm.components.GmOverflowMenu
import com.carvolf.carvolfbms.app.ghostm.components.GmPage
import com.carvolf.carvolfbms.app.ghostm.components.GmPageColumn
import com.carvolf.carvolfbms.app.ghostm.components.GmTab
import com.carvolf.carvolfbms.app.ghostm.components.GmTabs
import com.carvolf.carvolfbms.app.ghostm.components.GmTopBar
import com.carvolf.carvolfbms.app.ghostm.components.TabStyle
import com.carvolf.carvolfbms.app.ghostm.tokens.GmControlSize
import com.carvolf.carvolfbms.app.ghostm.tokens.GmIconSize
import com.carvolf.carvolfbms.app.ghostm.tokens.GmRadius
import com.carvolf.carvolfbms.app.ghostm.tokens.GmSpacing
import com.carvolf.carvolfbms.app.ghostm.tokens.GmType
import com.carvolf.carvolfbms.app.ghostm.tokens.Tone
import com.carvolf.carvolfbms.app.modules.LocalModuleNav
import com.carvolf.carvolfbms.app.modules.Module
import com.carvolf.carvolfbms.app.modules.ScreenDef
import com.carvolf.carvolfbms.app.ui.StatusBadge
import com.carvolf.carvolfbms.app.ui.localStatusGroup
import com.carvolf.carvolfbms.app.ui.tone

// Design: CRM Reference / "06 — Appointments (Mobile)". Sample data until the appointments API exists.
val AppointmentsModule = Module(
    "06", "Appointments", GmIcons.CalendarDays,
    listOf(
        ScreenDef("06.1", "Appointment Calendar") { AppointmentCalendarScreen() },
        ScreenDef("06.2", "Booking List") { BookingListScreen() },
        ScreenDef("06.3", "Booking Details") { BookingDetailsScreen() },
    ),
)

// Not in the web's status.ts yet: add it there, then move it to Statuses.
private val BookingStatus = localStatusGroup(
    "scheduled" to ("Scheduled" tone Tone.Info),
    "pending" to ("Pending" tone Tone.Info),
    "confirmed" to ("Confirmed" tone Tone.Success),
    "in_progress" to ("In Progress" tone Tone.Warning),
    "completed" to ("Completed" tone Tone.Neutral),
    "cancelled" to ("Cancelled" tone Tone.Error),
)

/* ---------- 06.1 Appointment Calendar ---------- */

private data class Slot(val time: String, val bay: String, val customer: String, val service: String, val status: String)

private val todaySlots = listOf(
    Slot("9:00 am", "Bay 2", "Vikram Malhotra", "Brake Service - Honda City", "in_progress"),
    Slot("10:30 am", "Bay 3", "Anjali Gupta", "General Service - Creta", "confirmed"),
    Slot("2:00 pm", "Bay 3", "Rahul Sharma", "A/C Repair - Maruti Swift", "scheduled"),
)

@Composable
private fun AppointmentCalendarScreen() {
    val nav = LocalModuleNav.current
    GmPage(topBar = {
        GmTopBar("Appointments", onBack = nav::back, actions = {
            GmIconButton(GmIcons.Calendar, "All bookings", onClick = { nav.open("06.2") })
        })
    }) {
        GmPageColumn {
            MonthCalendar(initialYear = 2026, initialMonth = 7, initialDay = 28)
            GmCard(title = "Today's Schedule", contentPadding = false) {
                todaySlots.forEachIndexed { i, s ->
                    if (i > 0) GmDivider()
                    GmListRow(
                        s.customer,
                        description = s.service,
                        meta = "${s.time} · ${s.bay}",
                        titleTrailing = { StatusBadge(BookingStatus, s.status) },
                        showChevron = true,
                        onClick = { nav.open("06.3") },
                    )
                }
            }
        }
    }
}

private val monthNames = listOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December")

private fun dayKey(y: Int, m: Int, d: Int) = y * 10000 + m * 100 + d
private fun isLeap(y: Int) = (y % 4 == 0 && y % 100 != 0) || y % 400 == 0
private fun daysIn(y: Int, m: Int) = when (m) { 2 -> if (isLeap(y)) 29 else 28; 4, 6, 9, 11 -> 30; else -> 31 }

/** Day of week, 0 = Sunday (Sakamoto). */
private fun weekday(y: Int, m: Int, d: Int): Int {
    val t = intArrayOf(0, 3, 2, 5, 0, 3, 5, 1, 4, 6, 2, 4)
    val yy = if (m < 3) y - 1 else y
    return (yy + yy / 4 - yy / 100 + yy / 400 + t[m - 1] + d) % 7
}

/**
 * Inline month grid: header with previous/next, a Sunday-first 7-column day grid, the chosen day filled.
 * GhostM has no inline calendar yet (GmDateField opens a picker); composed here from tokens.
 */
@Composable
private fun MonthCalendar(initialYear: Int, initialMonth: Int, initialDay: Int) {
    val colors = GmTheme.colors
    var year by rememberSaveable { mutableIntStateOf(initialYear) }
    var month by rememberSaveable { mutableIntStateOf(initialMonth) }
    var selected by rememberSaveable { mutableIntStateOf(dayKey(initialYear, initialMonth, initialDay)) }

    fun shift(delta: Int) {
        val idx = year * 12 + (month - 1) + delta
        year = idx / 12; month = idx % 12 + 1
    }

    GmCard(compact = true) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            GmIconButton(GmIcons.ChevronLeft, "Previous month", onClick = { shift(-1) }, variant = ButtonVariant.Outline)
            Text(
                "${monthNames[month - 1]} $year", style = GmType.h4, color = colors.textPrimary,
                textAlign = TextAlign.Center, modifier = Modifier.weight(1f),
            )
            GmIconButton(GmIcons.ChevronRight, "Next month", onClick = { shift(1) }, variant = ButtonVariant.Outline)
        }
        Row(Modifier.fillMaxWidth()) {
            listOf("S", "M", "T", "W", "T", "F", "S").forEach {
                Text(it, Modifier.weight(1f), style = GmType.bodySmall, color = colors.textMuted, textAlign = TextAlign.Center)
            }
        }
        val lead = weekday(year, month, 1)
        val count = daysIn(year, month)
        val prevYear = if (month == 1) year - 1 else year
        val prevMonth = if (month == 1) 12 else month - 1
        val prevCount = daysIn(prevYear, prevMonth)
        val rows = (lead + count + 6) / 7
        Column {
            for (r in 0 until rows) {
                Row(Modifier.fillMaxWidth()) {
                    for (col in 0 until 7) {
                        val cell = r * 7 + col - lead + 1
                        val inMonth = cell in 1..count
                        val label = when {
                            cell < 1 -> prevCount + cell
                            cell > count -> cell - count
                            else -> cell
                        }
                        val on = inMonth && selected == dayKey(year, month, cell)
                        Box(
                            Modifier.weight(1f).height(GmControlSize.lg)
                                .then(if (on) Modifier.background(colors.textPrimary, GmRadius.controlShape) else Modifier)
                                .then(
                                    if (inMonth) Modifier.semantics { this.selected = on }
                                        .clickable(role = Role.Button) { selected = dayKey(year, month, cell) }
                                    else Modifier,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                "$label", style = GmType.body,
                                color = when { on -> colors.surface; inMonth -> colors.textPrimary; else -> colors.textPlaceholder },
                            )
                        }
                    }
                }
            }
        }
    }
}

/* ---------- 06.2 Booking List ---------- */

private data class Booking(val id: String, val status: String, val customer: String, val vehicleService: String, val slot: String, val tech: String)

private val bookings = listOf(
    Booking("BK-2024-0892", "confirmed", "Anjali Gupta", "Hyundai Creta · Periodic Service Major", "18 Oct, 10:30 am", "Vikram Singh"),
    Booking("BK-2024-0893", "in_progress", "Rahul Sen", "Maruti Swift · Brake Fluid Flush", "18 Oct, 9:00 am", "Priya Patel"),
    Booking("BK-2024-0894", "pending", "Sufiyan Jin", "BMW 3 Series · Engine Tuning", "19 Oct, 11:30 am", "Unassigned"),
    Booking("BK-2024-0895", "cancelled", "Harshit Singh", "Tata Nexon · Wiper Repair", "20 Oct, 4:00 pm", "Unassigned"),
    Booking("BK-2024-0887", "completed", "Priya Nair", "Kia Seltos · General Service", "16 Oct, 2:00 pm", "Vikram Singh"),
)

@Composable
private fun BookingListScreen() {
    val nav = LocalModuleNav.current
    var tab by rememberSaveable { mutableIntStateOf(0) }
    GmPage(topBar = {
        GmTopBar("Booking Management", onBack = nav::back, actions = {
            GmIconButton(GmIcons.CalendarDays, "Calendar", onClick = { nav.open("06.1") })
            GmIconButton(GmIcons.SlidersHorizontal, "Filters", onClick = {})
        })
    }) {
        // Tabs stay put; below them either the scrolling list or, full height, the empty state.
        Column(Modifier.fillMaxSize()) {
            GmTabs(
                listOf(GmTab("Upcoming"), GmTab("Completed"), GmTab("Cancelled")), tab, { tab = it },
                style = TabStyle.Segmented,
                modifier = Modifier.padding(start = GmSpacing.page, end = GmSpacing.page, top = GmSpacing.page),
            )
            val shown = when (tab) {
                1 -> bookings.filter { it.status == "completed" }
                2 -> bookings.filter { it.status == "cancelled" }
                // The design lists the cancelled booking under "Upcoming" too; mirrored here.
                else -> bookings.filter { it.status != "completed" }
            }
            if (shown.isEmpty()) {
                GmEmptyState("No bookings here.", title = "No Bookings")
            } else GmPageColumn {
                GmCard(contentPadding = false) {
                    shown.forEachIndexed { i, b ->
                        if (i > 0) GmDivider()
                        GmListRow(
                            b.customer,
                            description = b.vehicleService,
                            meta = "${b.id} · ${b.slot} · Tech: ${b.tech}",
                            titleTrailing = { StatusBadge(BookingStatus, b.status) },
                            showChevron = true,
                            onClick = { nav.open("06.3") },
                        )
                    }
                }
            }
        }
    }
}

/* ---------- 06.3 Booking Details ---------- */

@Composable
private fun BookingDetailsScreen() {
    val nav = LocalModuleNav.current
    val colors = GmTheme.colors
    var confirmCancel by rememberSaveable { mutableStateOf(false) }
    if (confirmCancel) {
        GmConfirmDialog(
            title = "Cancel This Booking?",
            description = "The customer's slot is released. This can't be undone.",
            confirmLabel = "Cancel Booking",
            dismissLabel = "Keep Booking",
            destructive = true,
            onConfirm = { confirmCancel = false; nav.back() },
            onDismiss = { confirmCancel = false },
        )
    }
    GmPage(
        // Destructive actions sit behind a confirmation, off the action bar (GhostM).
        topBar = {
            GmTopBar("Booking Details", onBack = nav::back, actions = {
                GmOverflowMenu("More actions") { close ->
                    GmMenuItem("Cancel Booking", onClick = { close(); confirmCancel = true }, leadingIcon = GmIcons.X, destructive = true)
                }
            })
        },
        bottomBar = {
            GmActionBar {
                GmButton("Reschedule", onClick = { nav.open("06.1") }, variant = ButtonVariant.Outline, size = ButtonSize.Large, modifier = Modifier.weight(1f))
                GmButton("Check In", onClick = { nav.open("07.3") }, size = ButtonSize.Large, modifier = Modifier.weight(1f))
            }
        },
    ) {
        GmPageColumn {
            GmCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("BK-2024-0892", style = GmType.codeLarge, color = colors.textPrimary, modifier = Modifier.weight(1f))
                    StatusBadge(BookingStatus, "confirmed")
                }
                Row(horizontalArrangement = Arrangement.spacedBy(GmSpacing.lg)) {
                    GmIconText(GmIcons.Calendar, "18 Oct 2024")
                    GmIconText(GmIcons.Clock, "10:30 am")
                }
            }
            GmCard(title = "Customer Info") {
                GmKeyValue("Name", "Anjali Gupta")
                GmKeyValue("Phone", "+91 98765 43210")
                GmKeyValue("Email", "anjali@gmail.com")
            }
            GmCard(title = "Vehicle Details") {
                GmKeyValue("Model", "Hyundai Creta")
                GmKeyValue("Reg No", "MH-12-CD-5678", mono = true)
                GmKeyValue("Fuel / Colour", "Diesel · Phantom Black")
            }
            GmCard(title = "Service Checklist") {
                listOf("Engine Oil & Filter Change (1 hr)", "Brake Discs Inspection (1 hr)", "A/C Gas Refill (1 hr)").forEach {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                        Icon(GmIcons.Check, contentDescription = null, tint = colors.success, modifier = Modifier.size(GmIconSize.sm))
                        Text(it, style = GmType.body, color = colors.textPrimary)
                    }
                }
            }
        }
    }
}
