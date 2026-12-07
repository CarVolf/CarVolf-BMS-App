package com.carvolf.carvolfbms.app.modules.customers

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.carvolf.carvolfbms.app.ghostm.GmIcons
import com.carvolf.carvolfbms.app.ghostm.GmTheme
import com.carvolf.carvolfbms.app.ghostm.components.AvatarSize
import com.carvolf.carvolfbms.app.ghostm.components.ButtonSize
import com.carvolf.carvolfbms.app.ghostm.components.ButtonVariant
import com.carvolf.carvolfbms.app.ghostm.components.GmActionBar
import com.carvolf.carvolfbms.app.ghostm.components.GmAvatar
import com.carvolf.carvolfbms.app.ghostm.components.GmButton
import com.carvolf.carvolfbms.app.ghostm.components.GmCard
import com.carvolf.carvolfbms.app.ghostm.components.GmDivider
import com.carvolf.carvolfbms.app.ghostm.components.GmEmptyState
import com.carvolf.carvolfbms.app.ghostm.components.GmFilterChip
import com.carvolf.carvolfbms.app.ghostm.components.GmIconButton
import com.carvolf.carvolfbms.app.ghostm.components.GmKeyValue
import com.carvolf.carvolfbms.app.ghostm.components.GmListRow
import com.carvolf.carvolfbms.app.ghostm.components.GmOption
import com.carvolf.carvolfbms.app.ghostm.components.GmPage
import com.carvolf.carvolfbms.app.ghostm.components.GmPageColumn
import com.carvolf.carvolfbms.app.ghostm.components.GmPlate
import com.carvolf.carvolfbms.app.ghostm.components.GmSearchField
import com.carvolf.carvolfbms.app.ghostm.components.GmSelectField
import com.carvolf.carvolfbms.app.ghostm.components.GmStatusBadge
import com.carvolf.carvolfbms.app.ghostm.components.GmTopBar
import com.carvolf.carvolfbms.app.ghostm.tokens.GmSpacing
import com.carvolf.carvolfbms.app.ghostm.tokens.GmType
import com.carvolf.carvolfbms.app.modules.LocalModuleNav
import com.carvolf.carvolfbms.app.modules.Module
import com.carvolf.carvolfbms.app.modules.ScreenDef
import com.carvolf.carvolfbms.app.ui.StatusBadge
import com.carvolf.carvolfbms.app.ui.Statuses

// Design: CRM Reference / "04 — Customer Management (Mobile)". Sample data until the customers API exists.
val CustomersModule = Module(
    "04", "Customer Management", GmIcons.Users,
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
    val name: String, val phone: String, val vehicles: Int, val lastVisit: String, val tier: String, val status: String,
)

private val customers = listOf(
    Customer("Anjali Gupta", "+91 98334 11223", 2, "15 Jul 2026", "VIP", "active"),
    Customer("Amit Sharma", "+91 97110 56789", 1, "10 Jul 2026", "Gold", "active"),
    Customer("Rahul Verma", "+91 98230 12345", 1, "8 Jul 2026", "VIP", "active"),
    Customer("Rajesh Patel", "+91 99980 43210", 3, "2 Jul 2026", "Standard", "inactive"),
    Customer("Priya Nair", "+91 95400 98765", 2, "28 Jun 2026", "Gold", "inactive"),
)

@Composable
private fun CustomerDirectoryScreen() {
    val nav = LocalModuleNav.current
    val search = rememberTextFieldState()
    var filter by rememberSaveable { mutableStateOf<String?>(null) }
    val activity = Statuses.activeState
    GmPage(topBar = {
        GmTopBar("Customers", onBack = nav::back, actions = {
            GmIconButton(GmIcons.SlidersHorizontal, "Filters", onClick = {})
            // No "Add Customer" screen exists in the design yet; the action has no destination.
            GmIconButton(GmIcons.Plus, "Add customer", onClick = {})
        })
    }) {
        // Search and filters stay put; below them either the scrolling list or, full height, the empty state.
        Column(Modifier.fillMaxSize()) {
            Column(Modifier.padding(start = GmSpacing.page, end = GmSpacing.page, top = GmSpacing.page), verticalArrangement = Arrangement.spacedBy(GmSpacing.md)) {
                GmSearchField(search, "Search customers by name or phone")
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                    GmFilterChip("All", selected = filter == null, onClick = { filter = null }, count = customers.size)
                    activity.keys.forEach { key ->
                        GmFilterChip(activity.label(key), selected = filter == key, onClick = { filter = key }, count = customers.count { it.status == key })
                    }
                }
            }
            val query = search.text.toString().trim()
            val shown = customers.filter {
                (filter == null || it.status == filter) &&
                    (query.isEmpty() || it.name.contains(query, ignoreCase = true) || it.phone.contains(query))
            }
            if (shown.isEmpty()) {
                GmEmptyState("No customers match this search or filter.", title = "No Customers")
            } else GmPageColumn {
                GmCard(contentPadding = false) {
                    shown.forEachIndexed { i, cu ->
                        if (i > 0) GmDivider()
                        GmListRow(
                            cu.name,
                            description = "${cu.phone} · ${if (cu.vehicles == 1) "1 Vehicle" else "${cu.vehicles} Vehicles"}",
                            meta = "Last visit: ${cu.lastVisit}",
                            leading = { GmAvatar(cu.name, size = AvatarSize.Large) },
                            titleTrailing = { GmStatusBadge(cu.tier, Statuses.markerTone) },
                            showChevron = true,
                            onClick = { nav.open("04.2") },
                        )
                    }
                }
            }
        }
    }
}

/* ---------- 04.2 Customer Profile ---------- */

@Composable
private fun CustomerProfileScreen() {
    val nav = LocalModuleNav.current
    val colors = GmTheme.colors
    GmPage(
        topBar = { GmTopBar("Customer Profile", onBack = nav::back) },
        bottomBar = {
            GmActionBar {
                GmButton("Call", onClick = {}, variant = ButtonVariant.Outline, size = ButtonSize.Large, leadingIcon = GmIcons.Phone, modifier = Modifier.weight(1f))
                GmButton("Message", onClick = {}, variant = ButtonVariant.Outline, size = ButtonSize.Large, leadingIcon = GmIcons.MessageCircle, modifier = Modifier.weight(1f))
                GmButton("Edit Profile", onClick = {}, size = ButtonSize.Large, modifier = Modifier.weight(1f))
            }
        },
    ) {
        GmPageColumn {
            GmCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.lg)) {
                    GmAvatar("Anjali Gupta", size = AvatarSize.Large)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(GmSpacing.xs)) {
                        Text("Anjali Gupta", style = GmType.h3, color = colors.textPrimary)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                            GmStatusBadge("VIP", Statuses.markerTone)
                            Text("Client since 2021", style = GmType.bodySmall, color = colors.textMuted)
                        }
                    }
                }
                GmDivider()
                GmKeyValue("Phone", "+91 98334 11223", mono = true)
                GmKeyValue("Email", "anjali.gupta@outlook.com")
                GmKeyValue("Address", "Flat 502, Sky High Towers, Powai, Mumbai - 400076")
            }
            GmCard(title = "Vehicles Owned (2)", contentPadding = false) {
                GmListRow(
                    "Hyundai Creta", description = "1.5L CRDi Diesel · 2022",
                    titleTrailing = { GmPlate("MH-12-CD-5678") },
                    showChevron = true, onClick = { nav.open("05.2") },
                )
                GmDivider()
                GmListRow(
                    "Maruti Swift", description = "1.2L DualJet Petrol · 2019",
                    titleTrailing = { GmPlate("MH-03-EF-9012") },
                    showChevron = true, onClick = { nav.open("05.2") },
                )
            }
            GmCard(
                title = "Engagement Summary",
                headerAction = {
                    GmButton("Service History", onClick = { nav.open("04.3") }, variant = ButtonVariant.Ghost, size = ButtonSize.Small, trailingIcon = GmIcons.ChevronRight)
                },
            ) {
                GmKeyValue("Total Spent", "₹48,900", numeric = true)
                GmKeyValue("Visits Count", "6 Services", numeric = true)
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

private val PERIODS = listOf("All Time", "Last 3 Months", "Last 6 Months", "Last 12 Months").map { GmOption(it, it) }

@Composable
private fun ServiceHistoryScreen() {
    val nav = LocalModuleNav.current
    val colors = GmTheme.colors
    var period by rememberSaveable { mutableStateOf("All Time") }
    GmPage(topBar = { GmTopBar("Service History", onBack = nav::back) }) {
        GmPageColumn {
            GmCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.md)) {
                    Text("Anjali Gupta", style = GmType.h4, color = colors.textPrimary, modifier = Modifier.weight(1f))
                    Text("Total: ${history.size} Records", style = GmType.body, color = colors.textMuted)
                }
                GmSelectField(PERIODS, period, { period = it }, label = null)
            }
            GmCard(contentPadding = false) {
                history.forEachIndexed { i, r ->
                    if (i > 0) GmDivider()
                    Column(
                        Modifier.fillMaxWidth().padding(horizontal = GmSpacing.rowHorizontal, vertical = GmSpacing.rowVertical),
                        verticalArrangement = Arrangement.spacedBy(GmSpacing.sm),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(r.id, style = GmType.code, color = colors.textMuted, modifier = Modifier.weight(1f))
                            Text(r.date, style = GmType.bodySmall, color = colors.textMuted)
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(GmSpacing.xs)) {
                            Text(r.title, style = GmType.h4, color = colors.textPrimary)
                            Text("${r.vehicle} · Advisor: ${r.advisor}", style = GmType.bodySmall, color = colors.textMuted)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(r.amount, style = GmType.numeric, color = colors.textPrimary, modifier = Modifier.weight(1f))
                            StatusBadge(Statuses.workOrderStatus, r.status)
                        }
                    }
                }
            }
        }
    }
}
