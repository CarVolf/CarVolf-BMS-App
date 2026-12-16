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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.BottomAppBar
import com.carvolf.carvolfbms.app.design.components.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import com.carvolf.carvolfbms.app.design.components.OutlinedButton
import androidx.compose.material3.OutlinedIconButton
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
import androidx.compose.ui.unit.dp
import com.carvolf.carvolfbms.app.design.components.AppScreen
import com.carvolf.carvolfbms.app.design.components.AppTabs
import com.carvolf.carvolfbms.app.design.components.ConfirmDialog
import com.carvolf.carvolfbms.app.design.components.EmptyState
import com.carvolf.carvolfbms.app.design.components.IconText
import com.carvolf.carvolfbms.app.design.components.KeyValueRow
import com.carvolf.carvolfbms.app.design.components.OverflowMenu
import com.carvolf.carvolfbms.app.design.components.ScreenColumn
import com.carvolf.carvolfbms.app.design.components.ScreenTopBar
import com.carvolf.carvolfbms.app.design.components.SectionCard
import com.carvolf.carvolfbms.app.design.components.TabItem
import com.carvolf.carvolfbms.app.design.theme.IconSize
import com.carvolf.carvolfbms.app.design.theme.Spacing
import com.carvolf.carvolfbms.app.design.theme.Tone
import com.carvolf.carvolfbms.app.design.theme.carVolf
import com.carvolf.carvolfbms.app.design.theme.mono
import com.carvolf.carvolfbms.app.modules.LocalModuleNav
import com.carvolf.carvolfbms.app.modules.Module
import com.carvolf.carvolfbms.app.modules.ScreenDef
import com.carvolf.carvolfbms.app.ui.StatusBadge
import com.carvolf.carvolfbms.app.ui.localStatusGroup
import com.carvolf.carvolfbms.app.ui.tone

// Design: CRM Reference / "06 — Appointments (Mobile)". Sample data until the appointments API exists.
val AppointmentsModule = Module(
    "06", "Appointments", Icons.Outlined.CalendarMonth,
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
    AppScreen(topBar = {
        ScreenTopBar("Appointments", onBack = nav::back, actions = {
            IconButton(onClick = { nav.open("06.2") }) { Icon(Icons.Outlined.CalendarToday, contentDescription = "All bookings") }
        })
    }) {
        ScreenColumn {
            MonthCalendar(initialYear = 2026, initialMonth = 7, initialDay = 28)
            SectionCard(title = "Today's Schedule", contentPadding = false) {
                todaySlots.forEachIndexed { i, s ->
                    if (i > 0) HorizontalDivider()
                    ListItem(
                        headlineContent = {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                                Text(s.customer, maxLines = 1, modifier = Modifier.weight(1f))
                                StatusBadge(BookingStatus, s.status)
                            }
                        },
                        supportingContent = {
                            Column {
                                Text(s.service, maxLines = 1)
                                Text("${s.time} · ${s.bay}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                            }
                        },
                        trailingContent = { Icon(Icons.Outlined.ChevronRight, contentDescription = null) },
                        modifier = Modifier.clickable { nav.open("06.3") },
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
 * Material 3 has no inline month grid to match the design (DateField opens a picker); composed here from theme values.
 */
@Composable
private fun MonthCalendar(initialYear: Int, initialMonth: Int, initialDay: Int) {
    var year by rememberSaveable { mutableIntStateOf(initialYear) }
    var month by rememberSaveable { mutableIntStateOf(initialMonth) }
    var selected by rememberSaveable { mutableIntStateOf(dayKey(initialYear, initialMonth, initialDay)) }

    fun shift(delta: Int) {
        val idx = year * 12 + (month - 1) + delta
        year = idx / 12; month = idx % 12 + 1
    }

    SectionCard(compact = true) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            OutlinedIconButton(onClick = { shift(-1) }) { Icon(Icons.Outlined.ChevronLeft, contentDescription = "Previous month") }
            Text(
                "${monthNames[month - 1]} $year", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center, modifier = Modifier.weight(1f),
            )
            OutlinedIconButton(onClick = { shift(1) }) { Icon(Icons.Outlined.ChevronRight, contentDescription = "Next month") }
        }
        Row(Modifier.fillMaxWidth()) {
            listOf("S", "M", "T", "W", "T", "F", "S").forEach {
                Text(it, Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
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
                            Modifier.weight(1f).height(48.dp)
                                .then(if (on) Modifier.background(MaterialTheme.colorScheme.onSurface, MaterialTheme.shapes.small) else Modifier)
                                .then(
                                    if (inMonth) Modifier.semantics { this.selected = on }
                                        .clickable(role = Role.Button) { selected = dayKey(year, month, cell) }
                                    else Modifier,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                "$label", style = MaterialTheme.typography.bodyMedium,
                                color = when { on -> MaterialTheme.colorScheme.surface; inMonth -> MaterialTheme.colorScheme.onSurface; else -> MaterialTheme.colorScheme.onSurfaceVariant },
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
    AppScreen(topBar = {
        ScreenTopBar("Booking Management", onBack = nav::back, actions = {
            IconButton(onClick = { nav.open("06.1") }) { Icon(Icons.Outlined.CalendarMonth, contentDescription = "Calendar") }
            IconButton(onClick = {}) { Icon(Icons.Outlined.Tune, contentDescription = "Filters") }
        })
    }) {
        // Tabs stay put; below them either the scrolling list or, full height, the empty state.
        Column(Modifier.fillMaxSize()) {
            AppTabs(
                listOf(TabItem("Upcoming"), TabItem("Completed"), TabItem("Cancelled")), tab, { tab = it },
                segmented = true,
                modifier = Modifier.padding(start = Spacing.screen, end = Spacing.screen, top = Spacing.screen),
            )
            val shown = when (tab) {
                1 -> bookings.filter { it.status == "completed" }
                2 -> bookings.filter { it.status == "cancelled" }
                // The design lists the cancelled booking under "Upcoming" too; mirrored here.
                else -> bookings.filter { it.status != "completed" }
            }
            if (shown.isEmpty()) {
                EmptyState("No bookings here.", title = "No Bookings")
            } else ScreenColumn {
                SectionCard(contentPadding = false) {
                    shown.forEachIndexed { i, b ->
                        if (i > 0) HorizontalDivider()
                        ListItem(
                            headlineContent = {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                                    Text(b.customer, maxLines = 1, modifier = Modifier.weight(1f))
                                    StatusBadge(BookingStatus, b.status)
                                }
                            },
                            supportingContent = {
                                Column {
                                    Text(b.vehicleService, maxLines = 1)
                                    Text("${b.id} · ${b.slot} · Tech: ${b.tech}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                                }
                            },
                            trailingContent = { Icon(Icons.Outlined.ChevronRight, contentDescription = null) },
                            modifier = Modifier.clickable { nav.open("06.3") },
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
    var confirmCancel by rememberSaveable { mutableStateOf(false) }
    if (confirmCancel) {
        ConfirmDialog(
            title = "Cancel This Booking?",
            description = "The customer's slot is released. This can't be undone.",
            confirmLabel = "Cancel Booking",
            dismissLabel = "Keep Booking",
            destructive = true,
            onConfirm = { confirmCancel = false; nav.back() },
            onDismiss = { confirmCancel = false },
        )
    }
    AppScreen(
        // Destructive actions sit behind a confirmation, off the action bar.
        topBar = {
            ScreenTopBar("Booking Details", onBack = nav::back, actions = {
                OverflowMenu("More actions") { close ->
                    DropdownMenuItem(
                        text = { Text("Cancel Booking") },
                        onClick = { close(); confirmCancel = true },
                        leadingIcon = { Icon(Icons.Outlined.Close, contentDescription = null) },
                        colors = MenuDefaults.itemColors(
                            textColor = MaterialTheme.colorScheme.error,
                            leadingIconColor = MaterialTheme.colorScheme.error,
                        ),
                    )
                }
            })
        },
        bottomBar = {
            BottomAppBar {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(onClick = { nav.open("06.1") }, modifier = Modifier.weight(1f)) { Text("Reschedule") }
                    Button(onClick = { nav.open("07.3") }, modifier = Modifier.weight(1f)) { Text("Check In") }
                }
            }
        },
    ) {
        ScreenColumn {
            SectionCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("BK-2024-0892", style = MaterialTheme.typography.titleMedium.mono(), color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                    StatusBadge(BookingStatus, "confirmed")
                }
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    IconText(Icons.Outlined.CalendarToday, "18 Oct 2024")
                    IconText(Icons.Outlined.Schedule, "10:30 am")
                }
            }
            SectionCard(title = "Customer Info") {
                KeyValueRow("Name", "Anjali Gupta")
                KeyValueRow("Phone", "+91 98765 43210")
                KeyValueRow("Email", "anjali@gmail.com")
            }
            SectionCard(title = "Vehicle Details") {
                KeyValueRow("Model", "Hyundai Creta")
                KeyValueRow("Reg No", "MH-12-CD-5678", mono = true)
                KeyValueRow("Fuel / Colour", "Diesel · Phantom Black")
            }
            SectionCard(title = "Service Checklist") {
                listOf("Engine Oil & Filter Change (1 hr)", "Brake Discs Inspection (1 hr)", "A/C Gas Refill (1 hr)").forEach {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        Icon(Icons.Outlined.Check, contentDescription = null, tint = MaterialTheme.carVolf.success, modifier = Modifier.size(IconSize.sm))
                        Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }
    }
}
