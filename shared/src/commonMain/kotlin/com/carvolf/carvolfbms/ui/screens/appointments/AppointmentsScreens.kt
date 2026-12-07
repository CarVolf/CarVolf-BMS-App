package com.carvolf.carvolfbms.ui.screens.appointments

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carvolf.carvolfbms.ui.Cv
import com.carvolf.carvolfbms.ui.design.Body
import com.carvolf.carvolfbms.ui.design.Caption
import com.carvolf.carvolfbms.ui.design.CvCard
import com.carvolf.carvolfbms.ui.design.CvIconButton
import com.carvolf.carvolfbms.ui.design.CvScreen
import com.carvolf.carvolfbms.ui.design.HairLine
import com.carvolf.carvolfbms.ui.design.NanoChip
import com.carvolf.carvolfbms.ui.design.PrimaryButton
import com.carvolf.carvolfbms.ui.design.SecondaryButton
import com.carvolf.carvolfbms.ui.design.Tone
import com.carvolf.carvolfbms.ui.design.rememberFilter
import com.carvolf.carvolfbms.ui.nav.LocalNav
import com.carvolf.carvolfbms.ui.nav.Module
import com.carvolf.carvolfbms.ui.nav.ScreenDef

// Design: CRM Reference / "06 — Appointments (Mobile)". Mock data mirrors the design copy.
val AppointmentsModule = Module(
    "06", "Appointments", Icons.Outlined.CalendarMonth,
    listOf(
        ScreenDef("06.1", "Appointment Calendar") { AppointmentCalendarScreen() },
        ScreenDef("06.2", "Booking List") { BookingListScreen() },
        ScreenDef("06.3", "Booking Details") { BookingDetailsScreen() },
    ),
)

/* ---------- 06.1 Appointment Calendar ---------- */

private data class Slot(val time: String, val bay: String, val customer: String, val service: String, val status: String, val tone: Tone)

private val todaySlots = listOf(
    Slot("9:00 AM", "Bay 2", "Vikram Malhotra", "Brake Service - Honda City", "In Progress", Tone.Yellow),
    Slot("10:30 AM", "Bay 3", "Anjali Gupta", "General Service - Creta", "Confirmed", Tone.Green),
    Slot("2:00 PM", "Bay 3", "Rahul Sharma", "A/C Repair - Maruti Swift", "Scheduled", Tone.Blue),
)

@Composable
fun AppointmentCalendarScreen() {
    val nav = LocalNav.current
    val c = Cv.colors
    CvScreen("Appointments", contentPadding = PaddingValues(16.dp), spacing = 14.dp, trailing = {
        CvIconButton(Icons.Outlined.CalendarToday, "All bookings") { nav.open("06.2") }
    }) {
        MonthCalendar(initialYear = 2026, initialMonth = 7, initialDay = 28)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Today's Schedule", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp), color = c.subText)
            todaySlots.forEach { s ->
                CvCard(padding = 14.dp, onClick = { nav.open("06.3") }) {
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(s.time, style = MaterialTheme.typography.titleSmall, color = c.primary)
                            Text(s.bay, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = c.subText)
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Body(s.customer, Modifier.weight(1f), weight = FontWeight.Bold, maxLines = 1)
                                NanoChip(s.status, s.tone)
                            }
                            Caption(s.service, maxLines = 1)
                        }
                    }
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

/** "Calender-CVG": month header with prev/next buttons and a Sunday-first 7-column day grid. */
@Composable
private fun MonthCalendar(initialYear: Int, initialMonth: Int, initialDay: Int) {
    val c = Cv.colors
    var year by rememberSaveable { mutableStateOf(initialYear) }
    var month by rememberSaveable { mutableStateOf(initialMonth) }
    var selected by rememberSaveable { mutableStateOf(dayKey(initialYear, initialMonth, initialDay)) }

    fun shift(delta: Int) {
        val idx = year * 12 + (month - 1) + delta
        year = idx / 12; month = idx % 12 + 1
    }

    CvCard(padding = 12.dp, spacing = 8.dp) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            MonthNavButton(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Previous month") { shift(-1) }
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Text("${monthNames[month - 1]} ", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium), color = c.text)
                Text("$year", style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp, fontWeight = FontWeight.Medium), color = c.text)
            }
            MonthNavButton(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Next month") { shift(1) }
        }
        Row(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
            listOf("S", "M", "T", "W", "T", "F", "S").forEach {
                Text(it, Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, color = c.subText, textAlign = TextAlign.Center)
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
                Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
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
                            Modifier.weight(1f).height(36.dp).clip(RoundedCornerShape(6.dp))
                                .background(if (on) c.text else Color.Transparent)
                                .alpha(if (inMonth) 1f else 0.6f)
                                .then(if (inMonth) Modifier.clickable(role = Role.Button) { selected = dayKey(year, month, cell) } else Modifier),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                "$label", style = MaterialTheme.typography.bodyMedium,
                                color = when { on -> c.surface; inMonth -> c.text; else -> c.subText },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthNavButton(icon: ImageVector, description: String, onClick: () -> Unit) {
    val c = Cv.colors
    Box(
        Modifier.clip(RoundedCornerShape(8.dp)).background(c.surface).border(1.dp, c.stroke, RoundedCornerShape(8.dp))
            .clickable(role = Role.Button, onClickLabel = description, onClick = onClick).padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, description, tint = c.text, modifier = Modifier.size(18.dp)) }
}

/* ---------- 06.2 Booking List ---------- */

private enum class BookingStatus(val label: String, val tone: Tone) {
    Confirmed("Confirmed", Tone.Green), InProgress("In Progress", Tone.Yellow), Pending("Pending", Tone.Blue),
    Cancelled("Cancelled", Tone.Red), Completed("Completed", Tone.Teal),
}

private data class Booking(val id: String, val status: BookingStatus, val customer: String, val vehicleService: String, val slot: String, val tech: String)

private val bookings = listOf(
    Booking("BK-2024-0892", BookingStatus.Confirmed, "Anjali Gupta", "Hyundai Creta • Periodic Service Major", "18 Oct, 10:30 AM", "Vikram Singh"),
    Booking("BK-2024-0893", BookingStatus.InProgress, "Rahul Sen", "Maruti Swift • Brake Fluid Flush", "18 Oct, 09:00 AM", "Priya Patel"),
    Booking("BK-2024-0894", BookingStatus.Pending, "Sufiyan Jin", "BMW 3 Series • Engine Tuning", "19 Oct, 11:30 AM", "Unassigned"),
    Booking("BK-2024-0895", BookingStatus.Cancelled, "Harshit Singh", "Tata Nexon • Wiper Repair", "20 Oct, 04:00 PM", "Unassigned"),
    Booking("BK-2024-0887", BookingStatus.Completed, "Priya Nair", "Kia Seltos • General Service", "16 Oct, 02:00 PM", "Vikram Singh"),
)

@Composable
fun BookingListScreen() {
    val nav = LocalNav.current
    val c = Cv.colors
    CvScreen("Booking Management", contentPadding = PaddingValues(16.dp), spacing = 12.dp, trailing = {
        CvIconButton(Icons.Outlined.CalendarMonth, "Calendar") { nav.open("06.1") }
        CvIconButton(Icons.Outlined.Tune, "Filters")
    }) {
        val tab = rememberFilter(listOf("Upcoming", "Completed", "Cancelled"), selectedColor = Cv.colors.brand, selectedTextColor = Cv.colors.onBrand)
        val shown = when (tab) {
            1 -> bookings.filter { it.status == BookingStatus.Completed }
            2 -> bookings.filter { it.status == BookingStatus.Cancelled }
            // The design lists the cancelled booking under "Upcoming" too; mirrored here.
            else -> bookings.filter { it.status != BookingStatus.Completed }
        }
        if (shown.isEmpty()) Caption("No bookings here.")
        shown.forEach { b ->
            CvCard(radius = 16.dp, onClick = { nav.open("06.3") }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(b.id, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = c.subText, modifier = Modifier.weight(1f))
                    NanoChip(b.status.label, b.status.tone)
                }
                HairLine()
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(b.customer, style = MaterialTheme.typography.titleSmall, color = c.text)
                    Text(b.vehicleService, style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp), color = c.subText)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Outlined.CalendarToday, null, tint = c.subText, modifier = Modifier.size(14.dp))
                        Caption(b.slot)
                    }
                    Text("Tech: ${b.tech}", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = c.text)
                }
            }
        }
    }
}

/* ---------- 06.3 Booking Details ---------- */

@Composable
fun BookingDetailsScreen() {
    val nav = LocalNav.current
    val c = Cv.colors
    CvScreen("Booking Details", contentPadding = PaddingValues(16.dp), footer = {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SecondaryButton("Cancel", Modifier.weight(1f), textColor = c.red, height = 46.dp) { nav.back() }
            SecondaryButton("Reschedule", Modifier.weight(1f), height = 46.dp) { nav.open("06.1") }
            PrimaryButton("Check In", Modifier.weight(1f).height(46.dp)) { nav.open("07.3") }
        }
    }) {
        CvCard(radius = 16.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("BK-2024-0892", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = c.text, modifier = Modifier.weight(1f))
                NanoChip("CONFIRMED", Tone.Green)
            }
            HairLine()
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                IconText(Icons.Outlined.CalendarToday, "18 Oct 2024")
                IconText(Icons.Outlined.AccessTime, "10:30 AM")
            }
        }
        InfoCard("Customer Info", "Anjali Gupta", listOf("Phone: +91 98765 43210", "Email: anjali@gmail.com"))
        InfoCard("Vehicle Details", "Hyundai Creta", listOf("Reg No: MH-12-CD-5678", "Fuel / Color: Diesel • Phantom Black"))
        CvCard(radius = 16.dp) {
            Text("Service Checklist", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = c.subText)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf("Engine Oil & Filter Change (1 hr)", "Brake Discs Inspection (1 hr)", "A/C Gas Refill (1 hr)").forEach {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.Check, null, tint = c.green, modifier = Modifier.size(16.dp))
                        Text(it, style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp), color = c.text)
                    }
                }
            }
        }
    }
}

@Composable
private fun IconText(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(icon, null, tint = Cv.colors.subText, modifier = Modifier.size(16.dp))
        Text(text, style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold), color = Cv.colors.text)
    }
}

@Composable
private fun InfoCard(heading: String, title: String, lines: List<String>) {
    val c = Cv.colors
    CvCard(radius = 16.dp) {
        Text(heading, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = c.subText)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = c.text)
            lines.forEach { Text(it, style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp), color = c.subText) }
        }
    }
}
