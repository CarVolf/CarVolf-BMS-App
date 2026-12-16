package com.carvolf.carvolfbms.app.modules.leads

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.carvolf.carvolfbms.app.ghostm.components.DigitsOnly
import com.carvolf.carvolfbms.app.ghostm.components.FieldKind
import com.carvolf.carvolfbms.app.ghostm.components.GmActionBar
import com.carvolf.carvolfbms.app.ghostm.components.GmAvatar
import com.carvolf.carvolfbms.app.ghostm.components.GmButton
import com.carvolf.carvolfbms.app.ghostm.components.GmCard
import com.carvolf.carvolfbms.app.ghostm.components.GmDivider
import com.carvolf.carvolfbms.app.ghostm.components.GmEmptyState
import com.carvolf.carvolfbms.app.ghostm.components.GmFab
import com.carvolf.carvolfbms.app.ghostm.components.GmFormSheet
import com.carvolf.carvolfbms.app.ghostm.components.GmFieldGroup
import com.carvolf.carvolfbms.app.ghostm.components.GmFilterChip
import com.carvolf.carvolfbms.app.ghostm.components.GmIconButton
import com.carvolf.carvolfbms.app.ghostm.components.GmIconTile
import com.carvolf.carvolfbms.app.ghostm.components.GmListRow
import com.carvolf.carvolfbms.app.ghostm.components.GmOption
import com.carvolf.carvolfbms.app.ghostm.components.GmPage
import com.carvolf.carvolfbms.app.ghostm.components.GmPageColumn
import com.carvolf.carvolfbms.app.ghostm.components.GmProgressRing
import com.carvolf.carvolfbms.app.ghostm.components.GmSearchField
import com.carvolf.carvolfbms.app.ghostm.components.GmSelectField
import com.carvolf.carvolfbms.app.ghostm.components.GmTextField
import com.carvolf.carvolfbms.app.ghostm.components.GmTimeline
import com.carvolf.carvolfbms.app.ghostm.components.GmTimelineEntry
import com.carvolf.carvolfbms.app.ghostm.components.GmTopBar
import com.carvolf.carvolfbms.app.ghostm.tokens.GmLayout
import com.carvolf.carvolfbms.app.ghostm.tokens.GmSpacing
import com.carvolf.carvolfbms.app.ghostm.tokens.GmType
import com.carvolf.carvolfbms.app.ghostm.tokens.Tone
import com.carvolf.carvolfbms.app.modules.LocalModuleNav
import com.carvolf.carvolfbms.app.modules.Module
import com.carvolf.carvolfbms.app.modules.ScreenDef
import com.carvolf.carvolfbms.app.ui.StatusBadge
import com.carvolf.carvolfbms.app.ui.localStatusGroup
import com.carvolf.carvolfbms.app.ui.tone

// Design: CRM Reference / "03 — Leads Management (Mobile)". Sample data until the leads API exists.
val LeadsModule = Module(
    "03", "Leads Management", GmIcons.TrendingUp,
    listOf(
        ScreenDef("03.1", "Lead List") { LeadListScreen() },
        ScreenDef("03.2", "Lead Details") { LeadDetailsScreen() },
        ScreenDef("03.3", "Add New Lead") { LeadListScreen(startAdding = true) },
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
private fun LeadListScreen(startAdding: Boolean = false) {
    val nav = LocalModuleNav.current
    val search = rememberTextFieldState()
    var filter by rememberSaveable { mutableStateOf<String?>(null) }
    var adding by rememberSaveable { mutableStateOf(startAdding) }
    if (adding) AddLeadSheet(onDismiss = { adding = false })
    GmPage(floatingActionButton = { GmFab("Add lead", onClick = { adding = true }) }, topBar = {
        GmTopBar("Leads", onBack = nav::back, actions = {
            GmIconButton(GmIcons.SlidersHorizontal, "Filters", onClick = {})
        })
    }) {
        // Search and filters stay put; below them either the scrolling list or, full height, the empty state.
        // (GmEmptyState is a full-size LazyColumn: never put it inside GmPageColumn's scroll.)
        Column(Modifier.fillMaxSize()) {
            Column(Modifier.padding(start = GmSpacing.page, end = GmSpacing.page, top = GmSpacing.page), verticalArrangement = Arrangement.spacedBy(GmSpacing.md)) {
                GmSearchField(search, "Search leads")
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                    GmFilterChip("All", selected = filter == null, onClick = { filter = null }, count = leads.size)
                    LeadStatus.keys.forEach { key ->
                        GmFilterChip(LeadStatus.label(key), selected = filter == key, onClick = { filter = key }, count = leads.count { it.status == key })
                    }
                }
            }
            val query = search.text.toString().trim()
            val shown = leads.filter { (filter == null || it.status == filter) && (query.isEmpty() || it.name.contains(query, ignoreCase = true)) }
            if (shown.isEmpty()) {
                GmEmptyState("No leads match this search or filter.", title = "No Leads")
            } else GmPageColumn(fabClearance = true) {
                GmCard(contentPadding = false) {
                    shown.forEachIndexed { i, lead ->
                        if (i > 0) GmDivider()
                        GmListRow(
                            lead.name,
                            description = "${lead.source} · ${lead.phone}",
                            meta = lead.time,
                            titleTrailing = { StatusBadge(LeadStatus, lead.status) },
                            showChevron = true,
                            onClick = { nav.open("03.2") },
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
    val colors = GmTheme.colors
    GmPage(
        topBar = { GmTopBar("Lead Details", onBack = nav::back) },
        bottomBar = { GmActionBar { GmButton("Convert to Customer", onClick = {}, size = ButtonSize.Large, modifier = Modifier.weight(1f)) } },
    ) {
        GmPageColumn {
            GmCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.lg)) {
                    GmAvatar("Sushant Jain", size = AvatarSize.Large)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(GmSpacing.xs)) {
                        Text("Sushant Jain", style = GmType.h3, color = colors.textPrimary)
                        Text("via Web Inquiry", style = GmType.bodySmall, color = colors.textMuted)
                    }
                    StatusBadge(LeadStatus, "qualified")
                }
            }
            GmCard(title = "Contact", contentPadding = false) {
                GmListRow("+91 97856 69999", description = "Phone", trailing = { GmIconButton(GmIcons.Phone, "Call Sushant Jain", onClick = {}) })
                GmDivider()
                GmListRow("sushant.jain@gmail.com", description = "Email", trailing = { GmIconButton(GmIcons.Mail, "Email Sushant Jain", onClick = {}) })
            }
            GmCard(title = "Vehicle Interest") {
                GmListRow("Hyundai Creta", description = "Model year 2024", leading = { GmIconTile(GmIcons.Car) })
                GmDivider()
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.lg)) {
                    GmProgressRing(0.669f, contentDescription = "66.9% conversion probability", label = "66.9%")
                    Text(
                        "Conversion probability, based on website engagement and advisor interactions.",
                        style = GmType.body, color = colors.textMuted, modifier = Modifier.weight(1f),
                    )
                }
            }
            GmCard(title = "Activity") {
                GmTimeline(listOf(
                    GmTimelineEntry("First call logged (Qualified)", "Today, 11:15 am · Priya Patel", Tone.Success),
                    GmTimelineEntry("Lead created from website", "10 Jul 2026, 2:30 pm", Tone.Info),
                ))
            }
        }
    }
}

private val SOURCES = listOf("Website Inquiry", "Google Ads", "Referral", "Walk-in", "Social Media").map { GmOption(it, it) }
private val VEHICLES = listOf("Hyundai Creta (2024)", "Maruti Swift (2023)", "Tata Nexon (2024)", "Honda City (2022)").map { GmOption(it, it) }

@Composable
private fun AddLeadSheet(onDismiss: () -> Unit) {
    val name = rememberTextFieldState()
    val phone = rememberTextFieldState()
    val email = rememberTextFieldState()
    val notes = rememberTextFieldState()
    var source by rememberSaveable { mutableStateOf<String?>(null) }
    var vehicle by rememberSaveable { mutableStateOf<String?>(null) }
    val entered = name.text.isNotBlank() || phone.text.isNotBlank() || email.text.isNotBlank() || notes.text.isNotBlank()
    GmFormSheet(
        "Add New Lead",
        onDismiss = onDismiss,
        unsaved = if (entered) "lead" else null,
        actions = { GmButton("Save Lead", onClick = onDismiss, size = ButtonSize.Large, modifier = Modifier.weight(1f)) },
    ) {
        GmPageColumn(maxWidth = GmLayout.formMaxWidth) {
            GmFieldGroup {
                GmTextField(name, "Customer Name", placeholder = "Client's full name", kind = FieldKind.Name, required = true)
                GmTextField(phone, "Phone Number", placeholder = "10-digit mobile number", kind = FieldKind.Phone, prefix = "+91",
                    inputTransformation = DigitsOnly(max = 10), required = true)
                GmTextField(email, "Email Address", placeholder = "name@example.com", kind = FieldKind.Email)
                GmSelectField(SOURCES, source, { source = it }, label = "Lead Source")
                GmSelectField(VEHICLES, vehicle, { vehicle = it }, label = "Vehicle Interest")
                GmTextField(notes, "Notes", placeholder = "Anything the advisor should know", lines = 4)
            }
        }
    }
}
