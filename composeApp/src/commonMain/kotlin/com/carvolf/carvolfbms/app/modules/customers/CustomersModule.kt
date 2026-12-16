package com.carvolf.carvolfbms.app.modules.customers

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.BottomAppBar
import com.carvolf.carvolfbms.app.design.components.ButtonWithIconPadding
import com.carvolf.carvolfbms.app.design.components.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import com.carvolf.carvolfbms.app.design.components.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import com.carvolf.carvolfbms.app.design.components.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import com.carvolf.carvolfbms.app.design.components.AppScreen
import com.carvolf.carvolfbms.app.design.components.CustomerCard
import com.carvolf.carvolfbms.app.design.components.EmptyState
import com.carvolf.carvolfbms.app.design.components.FieldKind
import com.carvolf.carvolfbms.app.design.components.KeyValueRow
import com.carvolf.carvolfbms.app.design.components.NumberPlate
import com.carvolf.carvolfbms.app.design.components.Option
import com.carvolf.carvolfbms.app.design.components.ScreenColumn
import com.carvolf.carvolfbms.app.design.components.ScreenTopBar
import com.carvolf.carvolfbms.app.design.components.SectionCard
import com.carvolf.carvolfbms.app.design.components.SelectField
import com.carvolf.carvolfbms.app.design.components.ServiceCard
import com.carvolf.carvolfbms.app.design.components.StatusBadge as ToneStatusBadge
import com.carvolf.carvolfbms.app.design.theme.Spacing
import com.carvolf.carvolfbms.app.modules.LocalModuleNav
import com.carvolf.carvolfbms.app.modules.Module
import com.carvolf.carvolfbms.app.modules.ScreenDef
import com.carvolf.carvolfbms.app.ui.StatusBadge
import com.carvolf.carvolfbms.app.ui.Statuses

// Design: CRM Reference / "04 — Customer Management (Mobile)". Sample data until the customers API exists.
val CustomersModule = Module(
    "04", "Customer Management", Icons.Outlined.Group,
    listOf(
        ScreenDef("04.1", "Customer Directory") { CustomerDirectoryScreen() },
        ScreenDef("04.2", "Customer Profile") { CustomerProfileScreen() },
        ScreenDef("04.3", "Service History") { ServiceHistoryScreen() },
    ),
)

// A tier names a fact about the customer, not a state, so it is a marker badge. (The design's tier chips
// are "Label" placeholders in Red / Yellow / Default variants.)

/* ---------- 04.1 Customer Directory ---------- */

private data class Customer(
    val name: String, val phone: String, val email: String, val address: String,
    val vehicles: Int, val lastVisit: String, val tier: String, val status: String,
)

private val customers = listOf(
    Customer("Anjali Gupta", "+91 98334 11223", "anjali.gupta@outlook.com", "Flat 502, Sky High Towers, Powai, Mumbai 400076", 2, "15 Jul 2026", "VIP", "active"),
    Customer("Amit Sharma", "+91 97110 56789", "amit.sharma@gmail.com", "14 Civil Lines, Jaipur 302006", 1, "10 Jul 2026", "Gold", "active"),
    Customer("Rahul Verma", "+91 98230 12345", "rahul.verma@yahoo.in", "B-22 Malviya Nagar, Jaipur 302017", 1, "8 Jul 2026", "VIP", "active"),
    Customer("Rajesh Patel", "+91 99980 43210", "rajesh.patel@gmail.com", "7 Satellite Road, Ahmedabad 380015", 3, "2 Jul 2026", "Standard", "inactive"),
    Customer("Priya Nair", "+91 95400 98765", "priya.nair@outlook.com", "22 MG Road, Kochi 682016", 2, "28 Jun 2026", "Gold", "inactive"),
)

@Composable
private fun CustomerDirectoryScreen() {
    val nav = LocalModuleNav.current
    val search = rememberTextFieldState()
    var filter by rememberSaveable { mutableStateOf<String?>(null) }
    val activity = Statuses.activeState
    // No "Add Customer" screen exists in the design yet; the button has no destination.
    AppScreen(floatingActionButton = { FloatingActionButton(onClick = {}) { Icon(Icons.Outlined.Add, contentDescription = "Add customer") } }, topBar = {
        ScreenTopBar("Customers", onBack = nav::back, actions = {
            IconButton(onClick = {}) { Icon(Icons.Outlined.Tune, contentDescription = "Filters") }
        })
    }) {
        // Search and filters stay put; below them either the scrolling list or, full height, the empty state.
        Column(Modifier.fillMaxSize()) {
            Column(Modifier.padding(start = Spacing.screen, end = Spacing.screen, top = Spacing.screen), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                OutlinedTextField(
                    state = search,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search customers by name or phone") },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    trailingIcon = if (search.text.isNotEmpty()) ({ IconButton(onClick = { search.clearText() }) { Icon(Icons.Outlined.Close, contentDescription = "Clear search") } }) else null,
                    keyboardOptions = FieldKind.Search.keyboardOptions,
                    lineLimits = TextFieldLineLimits.SingleLine,
                )
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    FilterChip(selected = filter == null, onClick = { filter = null }, label = { Text("All (${customers.size})") })
                    activity.keys.forEach { key ->
                        FilterChip(
                            selected = filter == key,
                            onClick = { filter = key },
                            label = { Text("${activity.label(key)} (${customers.count { it.status == key }})") },
                        )
                    }
                }
            }
            val query = search.text.toString().trim()
            val shown = customers.filter {
                (filter == null || it.status == filter) &&
                    (query.isEmpty() || it.name.contains(query, ignoreCase = true) || it.phone.contains(query))
            }
            if (shown.isEmpty()) {
                EmptyState("No customers match this search or filter.", title = "No Customers")
            } else ScreenColumn(fabClearance = true) {
                shown.forEach { cu -> CustomerItem(cu, onClick = { nav.open("04.2") }) }
            }
        }
    }
}

@Composable
private fun CustomerItem(cu: Customer, onClick: (() -> Unit)? = null) = CustomerCard(
    cu.name,
    tier = { ToneStatusBadge(cu.tier, Statuses.markerTone) },
    vehicles = cu.vehicles,
    lastVisit = cu.lastVisit,
    phone = cu.phone,
    email = cu.email,
    address = cu.address,
    onClick = onClick,
)

/** An outlined bottom-bar button with a leading icon. The designs give these no destination yet. */
@Composable
private fun IconLabelButton(label: String, icon: ImageVector, modifier: Modifier) {
    OutlinedButton(onClick = {}, modifier = modifier, contentPadding = ButtonWithIconPadding) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
        Spacer(Modifier.size(ButtonDefaults.IconSpacing))
        Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** A vehicle the customer owns: model, its number plate, details, and a chevron to the vehicle. */
@Composable
private fun VehicleRow(model: String, details: String, registration: String, onClick: () -> Unit) {
    ListItem(
        headlineContent = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                Text(model, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                NumberPlate(registration)
            }
        },
        supportingContent = { Text(details, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        trailingContent = { Icon(Icons.Outlined.ChevronRight, contentDescription = null) },
        modifier = Modifier.clickable(onClick = onClick),
    )
}

/* ---------- 04.2 Customer Profile ---------- */

@Composable
private fun CustomerProfileScreen() {
    val nav = LocalModuleNav.current
    AppScreen(
        topBar = { ScreenTopBar("Customer Profile", onBack = nav::back) },
        bottomBar = {
            BottomAppBar {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalAlignment = Alignment.CenterVertically) {
                    IconLabelButton("Call", Icons.Outlined.Phone, Modifier.weight(1f))
                    IconLabelButton("Message", Icons.Outlined.ChatBubbleOutline, Modifier.weight(1f))
                    Button(onClick = {}, modifier = Modifier.weight(1f)) { Text("Edit Profile", maxLines = 1, overflow = TextOverflow.Ellipsis) }
                }
            }
        },
    ) {
        ScreenColumn {
            CustomerItem(customers.first())
            SectionCard(title = "Vehicles Owned (2)", contentPadding = false) {
                VehicleRow("Hyundai Creta", "1.5L CRDi Diesel · 2022", "MH-12-CD-5678", onClick = { nav.open("05.2") })
                HorizontalDivider()
                VehicleRow("Maruti Swift", "1.2L DualJet Petrol · 2019", "MH-03-EF-9012", onClick = { nav.open("05.2") })
            }
            SectionCard(
                title = "Engagement Summary",
                headerAction = {
                    TextButton(onClick = { nav.open("04.3") }) {
                        Text("Service History")
                        Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                        Icon(Icons.Outlined.ChevronRight, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
                    }
                },
            ) {
                KeyValueRow("Total Spent", "₹48,900", numeric = true)
                KeyValueRow("Visits Count", "6 Services", numeric = true)
            }
        }
    }
}

/* ---------- 04.3 Service History ---------- */

private data class ServiceRecord(
    val id: String, val date: String, val title: String, val vehicle: String, val advisor: String, val amount: String, val status: String,
)

private val history = listOf(
    ServiceRecord("CVS-8219", "15 Oct 2026", "Periodic Service (Major)", "Hyundai Creta", "Rahul Sharma", "₹8,500", "in_progress"),
    ServiceRecord("CVS-8212", "24 Jun 2026", "Brake Pad Replacement", "Hyundai Creta", "Sarah Khan", "₹4,200", "completed"),
    ServiceRecord("CVS-8004", "12 Jan 2026", "AC Gas Refill & Clean", "Maruti Swift", "Rohan Patil", "₹3,100", "completed"),
    ServiceRecord("CVS-7890", "4 Nov 2025", "Wheel Alignment", "Maruti Swift", "Aditya Ojha", "₹1,850", "completed"),
)

private val PERIODS = listOf("All Time", "Last 3 Months", "Last 6 Months", "Last 12 Months").map { Option(it, it) }

@Composable
private fun ServiceHistoryScreen() {
    val nav = LocalModuleNav.current
    var period by rememberSaveable { mutableStateOf("All Time") }
    AppScreen(topBar = { ScreenTopBar("Service History", onBack = nav::back) }) {
        ScreenColumn {
            SectionCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    Text("Anjali Gupta", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                    Text("Total: ${history.size} Records", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                SelectField(PERIODS, period, { period = it }, label = null)
            }
            history.forEach { r ->
                ServiceCard(
                    r.id, r.title,
                    status = { StatusBadge(Statuses.workOrderStatus, r.status) },
                    facts = listOf("Date" to r.date, "Amount" to r.amount, "Vehicle" to r.vehicle, "Advisor" to r.advisor),
                )
            }
        }
    }
}
