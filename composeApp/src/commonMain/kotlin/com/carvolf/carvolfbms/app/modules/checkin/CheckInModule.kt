package com.carvolf.carvolfbms.app.modules.checkin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.AssignmentTurnedIn
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.BottomAppBar
import com.carvolf.carvolfbms.app.design.components.ButtonWithIconPadding
import com.carvolf.carvolfbms.app.design.components.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import com.carvolf.carvolfbms.app.design.components.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.carvolf.carvolfbms.app.design.components.AppScreen
import com.carvolf.carvolfbms.app.design.components.DigitsOnly
import com.carvolf.carvolfbms.app.design.components.FieldKind
import com.carvolf.carvolfbms.app.design.components.IconText
import com.carvolf.carvolfbms.app.design.components.IconTile
import com.carvolf.carvolfbms.app.design.components.KeyValueRow
import com.carvolf.carvolfbms.app.design.components.NumberPlate
import com.carvolf.carvolfbms.app.design.components.PageSection
import com.carvolf.carvolfbms.app.design.components.ScreenColumn
import com.carvolf.carvolfbms.app.design.components.ScreenTopBar
import com.carvolf.carvolfbms.app.design.components.SectionCard
import com.carvolf.carvolfbms.app.design.components.StatCard
import com.carvolf.carvolfbms.app.design.components.StatGrid
import com.carvolf.carvolfbms.app.design.components.StatusBadge as ToneStatusBadge
import com.carvolf.carvolfbms.app.design.theme.IconSize
import com.carvolf.carvolfbms.app.design.theme.Spacing
import com.carvolf.carvolfbms.app.design.theme.Tone
import com.carvolf.carvolfbms.app.design.theme.mono
import com.carvolf.carvolfbms.app.modules.LocalModuleNav
import com.carvolf.carvolfbms.app.modules.Module
import com.carvolf.carvolfbms.app.modules.ScreenDef
import com.carvolf.carvolfbms.app.ui.StatusBadge
import com.carvolf.carvolfbms.app.ui.Statuses
import com.carvolf.carvolfbms.app.ui.localStatusGroup
import com.carvolf.carvolfbms.app.ui.tone

// Design: CRM Reference / "07 — Check-In & Pickup (Mobile)". Sample data mirrors the design copy.
val CheckInModule = Module(
    "07", "Check-In & Pickup", Icons.Outlined.AssignmentTurnedIn,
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
    AppScreen(topBar = {
        ScreenTopBar("Driver Dashboard", onBack = nav::back, subtitle = "Welcome back, Rajesh (Driver)", actions = {
            IconButton(onClick = {}) { Icon(Icons.Outlined.Notifications, contentDescription = "Notifications") }
        })
    }) {
        ScreenColumn {
            StatGrid(content = listOf(
                { m -> StatCard("Pickups", "02", m, hint = "1 In Transit", hintTone = Tone.Warning) },
                { m -> StatCard("Drop-offs", "01", m, hint = "0 Completed") },
                { m -> StatCard("Total Done", "04", m, hint = "+1 today", hintTone = Tone.Success) },
            ))
            PageSection("Active Assignments") {
                assignments.forEach { a ->
                    // One card per assignment: each carries its own Directions action.
                    SectionCard(
                        title = a.customer,
                        onClick = { nav.open("07.2") },
                        headerAction = { StatusBadge(AssignmentStatus, a.status, Modifier.padding(end = Spacing.sm)) },
                        footer = {
                            Text("Scheduled: ${a.time}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                            OutlinedButton(onClick = {}, contentPadding = ButtonWithIconPadding) {
                                Icon(Icons.Outlined.Place, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
                                Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                                Text("Directions")
                            }
                        },
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                            ToneStatusBadge(a.type, Statuses.markerTone)
                            Text(a.vehicle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                            NumberPlate(a.registration)
                        }
                        IconText(Icons.Outlined.Place, a.route)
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
    val otp = rememberTextFieldState("4209")
    AppScreen(
        topBar = { ScreenTopBar("Pickup Verification", onBack = nav::back, subtitle = "PU-2024-0456") },
        bottomBar = { BottomAppBar { Button(onClick = nav::back, modifier = Modifier.weight(1f)) { Text("Confirm Pickup") } } },
    ) {
        ScreenColumn {
            // Map preview: the design shows a map image with a distance badge.
            Surface(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.surfaceVariant) {
                Column(Modifier.padding(Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    Column(Modifier.fillMaxWidth().padding(vertical = Spacing.sm), horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        Icon(Icons.Outlined.Map, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(IconSize.lg))
                        Text("8.2 km (22 mins)", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
            SectionCard(title = "Client & Vehicle Details") {
                KeyValueRow("Customer", "Anjali Gupta")
                KeyValueRow("Phone", "+91 98765 43210", trailing = {
                    IconButton(onClick = {}) { Icon(Icons.Outlined.Phone, contentDescription = "Call Anjali Gupta") }
                })
                HorizontalDivider()
                KeyValueRow("Vehicle", "Maruti Swift (White)")
                KeyValueRow("Registration", "MH-02-AB-1234", mono = true)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                TaskTile(Icons.Outlined.PhotoCamera, null, "Capture Photos", "4 of 6 taken", Modifier.weight(1f))
                TaskTile(Icons.Outlined.CheckCircle, Tone.Success, "Checklist", "All items green", Modifier.weight(1f))
            }
            SectionCard(title = "Confirm Pickup") {
                OutlinedTextField(
                    state = otp,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Customer OTP *") },
                    supportingText = { Text("Enter the customer's OTP to confirm pickup.") },
                    keyboardOptions = FieldKind.Number.keyboardOptions,
                    inputTransformation = DigitsOnly(max = 4),
                    lineLimits = TextFieldLineLimits.SingleLine,
                )
            }
        }
    }
}

@Composable
private fun TaskTile(icon: ImageVector, tone: Tone?, title: String, note: String, modifier: Modifier = Modifier) {
    SectionCard(modifier, compact = true, onClick = {}) {
        IconTile(icon, tone = tone)
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
            Text(note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
    val search = rememberTextFieldState()
    AppScreen(topBar = {
        ScreenTopBar("Vehicle Check-In", onBack = nav::back, subtitle = "Monitor active bays and check-in queue", actions = {
            IconButton(onClick = {}) { Icon(Icons.Outlined.Tune, contentDescription = "Filters") }
        })
    }) {
        ScreenColumn {
            StatGrid(content = listOf(
                { m -> StatCard("Waiting Queue", "08", m, hint = "Avg wait: 18m", hintTone = Tone.Warning, icon = Icons.Outlined.Schedule) },
                { m -> StatCard("Bays Occupied", "3/6", m, hint = "50% utilization", hintTone = Tone.Success, icon = Icons.Outlined.Build) },
            ))
            val searchHint = "Search registration, customer…"
            OutlinedTextField(
                state = search,
                modifier = Modifier.fillMaxWidth().semantics { contentDescription = searchHint },
                placeholder = { Text(searchHint) },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                trailingIcon = if (search.text.isNotEmpty()) ({
                    IconButton(onClick = { search.clearText() }) { Icon(Icons.Outlined.Close, contentDescription = "Clear search") }
                }) else null,
                keyboardOptions = FieldKind.Search.keyboardOptions,
                lineLimits = TextFieldLineLimits.SingleLine,
            )
            val query = search.text.toString().trim()
            val shown = queue.filter {
                query.isEmpty() || it.reg.contains(query, ignoreCase = true) || it.customer.contains(query, ignoreCase = true) ||
                    it.vehicle.contains(query, ignoreCase = true)
            }
            SectionCard(title = "Pending Check-In Queue", contentPadding = false) {
                if (shown.isEmpty()) {
                    Text("No vehicles match this search.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.sm))
                }
                shown.forEachIndexed { i, q ->
                    if (i > 0) HorizontalDivider()
                    ListItem(
                        headlineContent = {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                                Text(q.vehicle, maxLines = 1, modifier = Modifier.weight(1f))
                                StatusBadge(QueueStatus, q.status)
                            }
                        },
                        supportingContent = {
                            Column {
                                Text("${q.customer} · ${q.reg}", maxLines = 1)
                                Text(q.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                            }
                        },
                        leadingContent = { Text("${q.pos}", style = MaterialTheme.typography.bodyMedium.mono(), color = MaterialTheme.colorScheme.onSurfaceVariant) },
                        trailingContent = { OutlinedButton(onClick = {}) { Text("Assign Bay") } },
                    )
                }
            }
        }
    }
}
