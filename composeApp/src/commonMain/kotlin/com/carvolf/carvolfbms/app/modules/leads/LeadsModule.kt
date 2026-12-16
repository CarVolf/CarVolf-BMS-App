package com.carvolf.carvolfbms.app.modules.leads

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.BottomAppBar
import com.carvolf.carvolfbms.app.design.components.Button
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.carvolf.carvolfbms.app.design.components.AppScreen
import com.carvolf.carvolfbms.app.design.components.Avatar
import com.carvolf.carvolfbms.app.design.components.AvatarSize
import com.carvolf.carvolfbms.app.design.components.DigitsOnly
import com.carvolf.carvolfbms.app.design.components.EmptyState
import com.carvolf.carvolfbms.app.design.components.FieldKind
import com.carvolf.carvolfbms.app.design.components.IconTile
import com.carvolf.carvolfbms.app.design.components.Option
import com.carvolf.carvolfbms.app.design.components.ProgressRing
import com.carvolf.carvolfbms.app.design.components.ScreenColumn
import com.carvolf.carvolfbms.app.design.components.ScreenTopBar
import com.carvolf.carvolfbms.app.design.components.SectionCard
import com.carvolf.carvolfbms.app.design.components.SelectField
import com.carvolf.carvolfbms.app.design.components.Timeline
import com.carvolf.carvolfbms.app.design.components.TimelineEntry
import com.carvolf.carvolfbms.app.design.theme.Spacing
import com.carvolf.carvolfbms.app.design.theme.Tone
import com.carvolf.carvolfbms.app.design.theme.Widths
import com.carvolf.carvolfbms.app.modules.LocalModuleNav
import com.carvolf.carvolfbms.app.modules.Module
import com.carvolf.carvolfbms.app.modules.ScreenDef
import com.carvolf.carvolfbms.app.ui.StatusBadge
import com.carvolf.carvolfbms.app.ui.localStatusGroup
import com.carvolf.carvolfbms.app.ui.tone

// Design: CRM Reference / "03 — Leads Management (Mobile)". Sample data until the leads API exists.
val LeadsModule = Module(
    "03", "Leads Management", Icons.AutoMirrored.Outlined.TrendingUp,
    listOf(
        ScreenDef("03.1", "Lead List") { LeadListScreen() },
        ScreenDef("03.2", "Lead Details") { LeadDetailsScreen() },
        ScreenDef("03.3", "Add New Lead") { AddLeadScreen() },
    ),
)

// Not in the web's status.ts yet: add it there, then move it to Statuses.
private val LeadStatus = localStatusGroup(
    "new" to ("New" tone Tone.Info),
    "contacted" to ("Contacted" tone Tone.Warning),
    "qualified" to ("Qualified" tone Tone.Pending),
    "converted" to ("Converted" tone Tone.Success),
)

private data class Lead(val name: String, val source: String, val phone: String, val time: String, val status: String)

private val leads = listOf(
    Lead("Rahul Deshmukh", "Website", "+91 98230 14452", "Today, 10:15 am", "new"),
    Lead("Siddharth Roy", "Google Ads", "+91 97110 56214", "Yesterday", "contacted"),
    Lead("Priya Sharma", "Referral", "+91 95400 98110", "12 Jul 2026", "qualified"),
    Lead("Vikram Malhotra", "Walk-in", "+91 99870 33421", "10 Jul 2026", "converted"),
)

@Composable
private fun LeadListScreen() {
    val nav = LocalModuleNav.current
    val search = rememberTextFieldState()
    var filter by rememberSaveable { mutableStateOf<String?>(null) }
    AppScreen(floatingActionButton = {
        FloatingActionButton(onClick = { nav.open("03.3") }) { Icon(Icons.Outlined.Add, contentDescription = "Add lead") }
    }, topBar = {
        ScreenTopBar("Leads", onBack = nav::back, actions = {
            IconButton(onClick = {}) { Icon(Icons.Outlined.Tune, contentDescription = "Filters") }
        })
    }) {
        // Search and filters stay put; below them either the scrolling list or, full height, the empty state.
        // (EmptyState is a full-size LazyColumn: never put it inside ScreenColumn's scroll.)
        Column(Modifier.fillMaxSize()) {
            Column(Modifier.padding(start = Spacing.screen, end = Spacing.screen, top = Spacing.screen), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                val searchHint = "Search leads"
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
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    FilterChip(selected = filter == null, onClick = { filter = null }, label = { Text("All (${leads.size})") })
                    LeadStatus.keys.forEach { key ->
                        FilterChip(
                            selected = filter == key, onClick = { filter = key },
                            label = { Text("${LeadStatus.label(key)} (${leads.count { it.status == key }})") },
                        )
                    }
                }
            }
            val query = search.text.toString().trim()
            val shown = leads.filter { (filter == null || it.status == filter) && (query.isEmpty() || it.name.contains(query, ignoreCase = true)) }
            if (shown.isEmpty()) {
                EmptyState("No leads match this search or filter.", title = "No Leads")
            } else ScreenColumn(fabClearance = true) {
                SectionCard(contentPadding = false) {
                    shown.forEachIndexed { i, lead ->
                        if (i > 0) HorizontalDivider()
                        ListItem(
                            headlineContent = {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                                    Text(lead.name, maxLines = 1, modifier = Modifier.weight(1f))
                                    StatusBadge(LeadStatus, lead.status)
                                }
                            },
                            supportingContent = {
                                Column {
                                    Text("${lead.source} · ${lead.phone}", maxLines = 1)
                                    Text(lead.time, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                                }
                            },
                            trailingContent = { Icon(Icons.Outlined.ChevronRight, contentDescription = null) },
                            modifier = Modifier.clickable { nav.open("03.2") },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LeadDetailsScreen() {
    val nav = LocalModuleNav.current
    AppScreen(
        topBar = { ScreenTopBar("Lead Details", onBack = nav::back) },
        bottomBar = { BottomAppBar { Button(onClick = {}, modifier = Modifier.weight(1f)) { Text("Convert to Customer") } } },
    ) {
        ScreenColumn {
            SectionCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    Avatar("Sushant Jain", size = AvatarSize.Large)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                        Text("Sushant Jain", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text("via Web Inquiry", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    StatusBadge(LeadStatus, "qualified")
                }
            }
            SectionCard(title = "Contact", contentPadding = false) {
                ListItem(
                    headlineContent = { Text("+91 97856 69999", maxLines = 1) },
                    supportingContent = { Text("Phone", maxLines = 1) },
                    trailingContent = { IconButton(onClick = {}) { Icon(Icons.Outlined.Phone, contentDescription = "Call Sushant Jain") } },
                )
                HorizontalDivider()
                ListItem(
                    headlineContent = { Text("sushant.jain@gmail.com", maxLines = 1) },
                    supportingContent = { Text("Email", maxLines = 1) },
                    trailingContent = { IconButton(onClick = {}) { Icon(Icons.Outlined.Email, contentDescription = "Email Sushant Jain") } },
                )
            }
            SectionCard(title = "Vehicle Interest") {
                ListItem(
                    headlineContent = { Text("Hyundai Creta", maxLines = 1) },
                    supportingContent = { Text("Model year 2024", maxLines = 1) },
                    leadingContent = { IconTile(Icons.Outlined.DirectionsCar) },
                )
                HorizontalDivider()
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    ProgressRing(0.669f, contentDescription = "66.9% conversion probability", label = "66.9%")
                    Text(
                        "Conversion probability, based on website engagement and advisor interactions.",
                        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f),
                    )
                }
            }
            SectionCard(title = "Activity") {
                Timeline(listOf(
                    TimelineEntry("First call logged (Qualified)", "Today, 11:15 am · Priya Patel", Tone.Success),
                    TimelineEntry("Lead created from website", "10 Jul 2026, 2:30 pm", Tone.Info),
                ))
            }
        }
    }
}

private val SOURCES = listOf("Website Inquiry", "Google Ads", "Referral", "Walk-in", "Social Media").map { Option(it, it) }
private val VEHICLES = listOf("Hyundai Creta (2024)", "Maruti Swift (2023)", "Tata Nexon (2024)", "Honda City (2022)").map { Option(it, it) }

@Composable
private fun AddLeadScreen() {
    val nav = LocalModuleNav.current
    val name = rememberTextFieldState()
    val phone = rememberTextFieldState()
    val email = rememberTextFieldState()
    val notes = rememberTextFieldState()
    var source by rememberSaveable { mutableStateOf<String?>(null) }
    var vehicle by rememberSaveable { mutableStateOf<String?>(null) }
    AppScreen(
        topBar = { ScreenTopBar("Add New Lead", onBack = nav::back) },
        bottomBar = {
            BottomAppBar {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(onClick = nav::back, modifier = Modifier.weight(1f)) { Text("Cancel") }
                    Button(onClick = nav::back, modifier = Modifier.weight(1f)) { Text("Save Lead") }
                }
            }
        },
    ) {
        ScreenColumn(maxWidth = Widths.form) {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.field)) {
                OutlinedTextField(
                    state = name,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Customer Name *") },
                    placeholder = { Text("Client's full name") },
                    leadingIcon = FieldKind.Name.icon?.let { { Icon(it, contentDescription = null) } },
                    keyboardOptions = FieldKind.Name.keyboardOptions,
                    lineLimits = TextFieldLineLimits.SingleLine,
                )
                OutlinedTextField(
                    state = phone,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Phone Number *") },
                    placeholder = { Text("10-digit mobile number") },
                    leadingIcon = FieldKind.Phone.icon?.let { { Icon(it, contentDescription = null) } },
                    prefix = { Text("+91") },
                    keyboardOptions = FieldKind.Phone.keyboardOptions,
                    inputTransformation = DigitsOnly(max = 10),
                    lineLimits = TextFieldLineLimits.SingleLine,
                )
                OutlinedTextField(
                    state = email,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Email Address") },
                    placeholder = { Text("name@example.com") },
                    leadingIcon = FieldKind.Email.icon?.let { { Icon(it, contentDescription = null) } },
                    keyboardOptions = FieldKind.Email.keyboardOptions,
                    lineLimits = TextFieldLineLimits.SingleLine,
                )
                SelectField(SOURCES, source, { source = it }, label = "Lead Source")
                SelectField(VEHICLES, vehicle, { vehicle = it }, label = "Vehicle Interest")
                OutlinedTextField(
                    state = notes,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Notes") },
                    placeholder = { Text("Anything the advisor should know") },
                    keyboardOptions = FieldKind.Text.keyboardOptions,
                    lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 4),
                )
            }
        }
    }
}
