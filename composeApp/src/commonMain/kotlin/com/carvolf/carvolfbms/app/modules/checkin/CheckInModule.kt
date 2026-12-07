package com.carvolf.carvolfbms.app.modules.checkin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.carvolf.carvolfbms.app.ghostm.GmIcons
import com.carvolf.carvolfbms.app.ghostm.GmTheme
import com.carvolf.carvolfbms.app.ghostm.components.ButtonSize
import com.carvolf.carvolfbms.app.ghostm.components.ButtonVariant
import com.carvolf.carvolfbms.app.ghostm.components.DigitsOnly
import com.carvolf.carvolfbms.app.ghostm.components.FieldKind
import com.carvolf.carvolfbms.app.ghostm.components.GmActionBar
import com.carvolf.carvolfbms.app.ghostm.components.GmButton
import com.carvolf.carvolfbms.app.ghostm.components.GmCard
import com.carvolf.carvolfbms.app.ghostm.components.GmDivider
import com.carvolf.carvolfbms.app.ghostm.components.GmIconButton
import com.carvolf.carvolfbms.app.ghostm.components.GmIconText
import com.carvolf.carvolfbms.app.ghostm.components.GmIconTile
import com.carvolf.carvolfbms.app.ghostm.components.GmInset
import com.carvolf.carvolfbms.app.ghostm.components.GmKeyValue
import com.carvolf.carvolfbms.app.ghostm.components.GmListRow
import com.carvolf.carvolfbms.app.ghostm.components.GmPage
import com.carvolf.carvolfbms.app.ghostm.components.GmPageColumn
import com.carvolf.carvolfbms.app.ghostm.components.GmPlate
import com.carvolf.carvolfbms.app.ghostm.components.GmSearchField
import com.carvolf.carvolfbms.app.ghostm.components.GmSection
import com.carvolf.carvolfbms.app.ghostm.components.GmStatCard
import com.carvolf.carvolfbms.app.ghostm.components.GmStatGrid
import com.carvolf.carvolfbms.app.ghostm.components.GmStatusBadge
import com.carvolf.carvolfbms.app.ghostm.components.GmTextField
import com.carvolf.carvolfbms.app.ghostm.components.GmTopBar
import com.carvolf.carvolfbms.app.ghostm.tokens.GmIconSize
import com.carvolf.carvolfbms.app.ghostm.tokens.GmSpacing
import com.carvolf.carvolfbms.app.ghostm.tokens.GmType
import com.carvolf.carvolfbms.app.ghostm.tokens.Tone
import com.carvolf.carvolfbms.app.modules.LocalModuleNav
import com.carvolf.carvolfbms.app.modules.Module
import com.carvolf.carvolfbms.app.modules.ScreenDef
import com.carvolf.carvolfbms.app.ui.StatusBadge
import com.carvolf.carvolfbms.app.ui.Statuses
import com.carvolf.carvolfbms.app.ui.localStatusGroup
import com.carvolf.carvolfbms.app.ui.tone

// Design: CRM Reference / "07 — Check-In & Pickup (Mobile)". Sample data mirrors the design copy.
val CheckInModule = Module(
    "07", "Check-In & Pickup", GmIcons.ClipboardCheck,
    listOf(
        ScreenDef("07.1", "Driver Dashboard") { DriverDashboardScreen() },
        ScreenDef("07.2", "Pickup Details & OTP") { PickupDetailsScreen() },
        ScreenDef("07.3", "Check-In Dashboard") { CheckInDashboardScreen() },
    ),
)

// Not in the web's status.ts yet: add it there, then move it to Statuses.
private val AssignmentStatus = localStatusGroup(
    "scheduled" to ("Scheduled" tone Tone.Neutral),
    "in_transit" to ("In Transit" tone Tone.Warning),
    "completed" to ("Completed" tone Tone.Success),
)

// Not in the web's status.ts yet: add it there, then move it to Statuses.
private val QueueStatus = localStatusGroup(
    "waiting" to ("Waiting" tone Tone.Neutral),
    "urgent" to ("Urgent" tone Tone.Error),
)

/* ---------- 07.1 Driver Dashboard ---------- */

private data class Assignment(
    val type: String, val customer: String, val status: String,
    val vehicle: String, val registration: String, val route: String, val time: String,
)

private val assignments = listOf(
    Assignment("Pickup", "Amit Sharma", "in_transit", "Hyundai Creta", "MH-12-CD-5678", "Andheri West to Worli workshop", "10:30 am"),
    Assignment("Drop-off", "Priya Nair", "scheduled", "Kia Seltos", "MH-02-AB-1234", "Worli workshop to Bandra", "2:00 pm"),
)

@Composable
private fun DriverDashboardScreen() {
    val nav = LocalModuleNav.current
    val colors = GmTheme.colors
    GmPage(topBar = {
        GmTopBar("Driver Dashboard", onBack = nav::back, subtitle = "Welcome back, Rajesh (Driver)", actions = {
            GmIconButton(GmIcons.Bell, "Notifications", onClick = {})
        })
    }) {
        GmPageColumn {
            GmStatGrid(content = listOf(
                { m -> GmStatCard("Pickups", "02", m, hint = "1 In Transit", hintTone = Tone.Warning) },
                { m -> GmStatCard("Drop-offs", "01", m, hint = "0 Completed") },
                { m -> GmStatCard("Total Done", "04", m, hint = "+1 today", hintTone = Tone.Success) },
            ))
            GmSection("Active Assignments") {
                assignments.forEach { a ->
                    // One card per assignment: each carries its own Directions action.
                    GmCard(
                        title = a.customer,
                        onClick = { nav.open("07.2") },
                        headerAction = { StatusBadge(AssignmentStatus, a.status, Modifier.padding(end = GmSpacing.md)) },
                        footer = {
                            Text("Scheduled: ${a.time}", style = GmType.label, color = colors.textPrimary, modifier = Modifier.weight(1f))
                            GmButton("Directions", onClick = {}, variant = ButtonVariant.Outline, size = ButtonSize.Small, leadingIcon = GmIcons.MapPin)
                        },
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                            GmStatusBadge(a.type, Statuses.markerTone)
                            Text(a.vehicle, style = GmType.body, color = colors.textPrimary, modifier = Modifier.weight(1f))
                            GmPlate(a.registration)
                        }
                        GmIconText(GmIcons.MapPin, a.route)
                    }
                }
            }
        }
    }
}

/* ---------- 07.2 Pickup Details & OTP ---------- */

@Composable
private fun PickupDetailsScreen() {
    val nav = LocalModuleNav.current
    val colors = GmTheme.colors
    val otp = rememberTextFieldState("4209")
    GmPage(
        topBar = { GmTopBar("Pickup Verification", onBack = nav::back, subtitle = "PU-2024-0456") },
        bottomBar = { GmActionBar { GmButton("Confirm Pickup", onClick = nav::back, size = ButtonSize.Large, modifier = Modifier.weight(1f)) } },
    ) {
        GmPageColumn {
            // Map preview: the design shows a map image with a distance badge.
            GmInset {
                Column(Modifier.fillMaxWidth().padding(vertical = GmSpacing.xxl), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                    Icon(GmIcons.Map, contentDescription = null, tint = colors.textMuted, modifier = Modifier.size(GmIconSize.xl))
                    Text("8.2 km (22 mins)", style = GmType.label, color = colors.textPrimary)
                }
            }
            GmCard(title = "Client & Vehicle Details") {
                GmKeyValue("Customer", "Anjali Gupta")
                GmKeyValue("Phone", "+91 98765 43210", trailing = { GmIconButton(GmIcons.Phone, "Call Anjali Gupta", onClick = {}) })
                GmDivider()
                GmKeyValue("Vehicle", "Maruti Swift (White)")
                GmKeyValue("Registration", "MH-02-AB-1234", mono = true)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(GmSpacing.md)) {
                TaskTile(GmIcons.Camera, null, "Capture Photos", "4 of 6 taken", Modifier.weight(1f))
                TaskTile(GmIcons.CircleCheck, Tone.Success, "Checklist", "All items green", Modifier.weight(1f))
            }
            GmCard(title = "Confirm Pickup") {
                GmTextField(otp, "Customer OTP", description = "Enter the customer's OTP to confirm pickup.", kind = FieldKind.Number,
                    inputTransformation = DigitsOnly(max = 4), required = true)
            }
        }
    }
}

@Composable
private fun TaskTile(icon: ImageVector, tone: Tone?, title: String, note: String, modifier: Modifier = Modifier) {
    val colors = GmTheme.colors
    GmCard(modifier, compact = true, onClick = {}) {
        GmIconTile(icon, tone = tone)
        Column(verticalArrangement = Arrangement.spacedBy(GmSpacing.xs)) {
            Text(title, style = GmType.label, color = colors.textPrimary)
            Text(note, style = GmType.bodySmall, color = colors.textMuted)
        }
    }
}

/* ---------- 07.3 Check-In Dashboard ---------- */

private data class QueueItem(val pos: Int, val vehicle: String, val status: String, val customer: String, val reg: String, val note: String)

private val queue = listOf(
    QueueItem(1, "Hyundai Creta", "urgent", "Amit Kumar", "MH-12-CD-5678", "Arrived at 9:30 am · First Free Service"),
    QueueItem(2, "Maruti Swift", "waiting", "Rajesh Singh", "MH-02-AB-1234", "Arrived at 10:05 am · General Maintenance"),
    QueueItem(3, "Kia Seltos", "waiting", "Priya Nair", "MH-03-EF-9012", "Arrived at 10:45 am · Engine Tuning"),
)

@Composable
private fun CheckInDashboardScreen() {
    val nav = LocalModuleNav.current
    val colors = GmTheme.colors
    val search = rememberTextFieldState()
    GmPage(topBar = {
        GmTopBar("Vehicle Check-In", onBack = nav::back, subtitle = "Monitor active bays and check-in queue", actions = {
            GmIconButton(GmIcons.SlidersHorizontal, "Filters", onClick = {})
        })
    }) {
        GmPageColumn {
            GmStatGrid(content = listOf(
                { m -> GmStatCard("Waiting Queue", "08", m, hint = "Avg wait: 18m", hintTone = Tone.Warning, icon = GmIcons.Clock) },
                { m -> GmStatCard("Bays Occupied", "3/6", m, hint = "50% utilization", hintTone = Tone.Success, icon = GmIcons.Wrench) },
            ))
            GmSearchField(search, "Search registration, customer…")
            val query = search.text.toString().trim()
            val shown = queue.filter {
                query.isEmpty() || it.reg.contains(query, ignoreCase = true) || it.customer.contains(query, ignoreCase = true) ||
                    it.vehicle.contains(query, ignoreCase = true)
            }
            GmCard(title = "Pending Check-In Queue", contentPadding = false) {
                if (shown.isEmpty()) {
                    Text("No vehicles match this search.", style = GmType.body, color = colors.textMuted,
                        modifier = Modifier.padding(horizontal = GmSpacing.rowHorizontal, vertical = GmSpacing.rowVertical))
                }
                shown.forEachIndexed { i, q ->
                    if (i > 0) GmDivider()
                    GmListRow(
                        q.vehicle,
                        description = "${q.customer} · ${q.reg}",
                        meta = q.note,
                        leading = { Text("${q.pos}", style = GmType.code, color = colors.textMuted) },
                        titleTrailing = { StatusBadge(QueueStatus, q.status) },
                        trailing = { GmButton("Assign Bay", onClick = {}, variant = ButtonVariant.Outline, size = ButtonSize.Small) },
                    )
                }
            }
        }
    }
}
