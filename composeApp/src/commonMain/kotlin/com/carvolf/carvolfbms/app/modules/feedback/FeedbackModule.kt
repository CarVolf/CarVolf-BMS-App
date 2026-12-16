package com.carvolf.carvolfbms.app.modules.feedback

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Dp
import com.carvolf.carvolfbms.app.design.components.AppScreen
import com.carvolf.carvolfbms.app.design.components.Avatar
import com.carvolf.carvolfbms.app.design.components.AvatarSize
import com.carvolf.carvolfbms.app.design.components.BarChart
import com.carvolf.carvolfbms.app.design.components.EmptyState
import com.carvolf.carvolfbms.app.design.components.KeyValueRow
import com.carvolf.carvolfbms.app.design.components.Meter
import com.carvolf.carvolfbms.app.design.components.ScreenColumn
import com.carvolf.carvolfbms.app.design.components.ScreenTopBar
import com.carvolf.carvolfbms.app.design.components.SectionCard
import com.carvolf.carvolfbms.app.design.components.StatCard
import com.carvolf.carvolfbms.app.design.components.StatGrid
import com.carvolf.carvolfbms.app.design.components.StatusBadge as ToneStatusBadge
import com.carvolf.carvolfbms.app.design.theme.IconSize
import com.carvolf.carvolfbms.app.design.theme.Spacing
import com.carvolf.carvolfbms.app.design.theme.Tone
import com.carvolf.carvolfbms.app.design.theme.carVolf
import com.carvolf.carvolfbms.app.design.theme.mono
import com.carvolf.carvolfbms.app.modules.LocalModuleNav
import com.carvolf.carvolfbms.app.modules.Module
import com.carvolf.carvolfbms.app.modules.ScreenDef
import com.carvolf.carvolfbms.app.ui.StatusBadge
import com.carvolf.carvolfbms.app.ui.Statuses
import com.carvolf.carvolfbms.app.ui.localStatusGroup
import com.carvolf.carvolfbms.app.ui.tone

// Design: CRM Reference / "16 — Customer Feedback (Mobile)". Sample data until the feedback API exists.
val FeedbackModule = Module(
    "16", "Customer Feedback", Icons.AutoMirrored.Outlined.Chat,
    listOf(
        ScreenDef("16.1", "Feedback Dashboard") { FeedbackDashboardScreen() },
        ScreenDef("16.2", "Ratings & Reviews") { RatingsReviewsScreen() },
        ScreenDef("16.3", "Complaints Management") { ComplaintsScreen() },
    ),
)

// Not in the web's status.ts yet: add it there, then move it to Statuses.
private val SentimentStatus = localStatusGroup(
    "positive" to ("Positive" tone Tone.Success),
    "neutral" to ("Neutral" tone Tone.Warning),
    "negative" to ("Negative" tone Tone.Error),
)

// Not in the web's status.ts yet: add it there, then move it to Statuses.
private val ReviewResponseStatus = localStatusGroup(
    "responded" to ("Responded" tone Tone.Success),
    "pending" to ("Pending" tone Tone.Warning),
)

// Not in the web's status.ts yet: add it there, then move it to Statuses.
private val ComplaintPriority = localStatusGroup(
    "high" to ("High" tone Tone.Warning),
    "critical" to ("Critical" tone Tone.Error),
)

// Not in the web's status.ts yet: add it there, then move it to Statuses.
private val ComplaintStatus = localStatusGroup(
    "open" to ("Open" tone Tone.Info),
    "in_progress" to ("In Progress" tone Tone.Warning),
    "resolved" to ("Resolved" tone Tone.Success),
)

/* ---------- shared bits ---------- */

/** Five stars, the first [filled] in the warning colour; read aloud as "N out of 5 stars". */
@Composable
private fun Stars(filled: Int, size: Dp = IconSize.sm) {
    val warning = MaterialTheme.carVolf.warning
    val empty = MaterialTheme.colorScheme.outline
    Row(
        Modifier.clearAndSetSemantics { contentDescription = "$filled out of 5 stars" },
        horizontalArrangement = Arrangement.spacedBy(Spacing.xxs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(5) { i ->
            Icon(if (i < filled) Icons.Filled.Star else Icons.Outlined.StarOutline, contentDescription = null, tint = if (i < filled) warning else empty, modifier = Modifier.size(size))
        }
    }
}

/* ---------- 16.1 Feedback Dashboard ---------- */

private data class Voice(val name: String, val time: String, val stars: Int, val sentiment: String, val quote: String)

private val recentVoices = listOf(
    Voice("Rahul Sharma", "10m ago", 5, "positive", "Fast diagnostic and very responsive workshop team."),
    Voice("Anjali Desai", "2h ago", 3, "neutral", "Work was perfect but delivery got delayed by 30 mins."),
    Voice("Anoop Kumar", "1d ago", 2, "negative", "Brake sound persists after general check-up."),
)

@Composable
private fun FeedbackDashboardScreen() {
    val nav = LocalModuleNav.current
    AppScreen(topBar = { ScreenTopBar("Feedback Overview", onBack = nav::back, subtitle = "Monitor customer satisfaction & sentiment") }) {
        ScreenColumn {
            StatGrid(content = listOf(
                { m -> StatCard("CSAT Average", "4.6", m, hint = "Excellent (92%)", hintTone = Tone.Success, icon = Icons.Outlined.StarOutline) },
                { m -> StatCard("NPS Score", "+72", m, hint = "+8% vs last month", hintTone = Tone.Success, icon = Icons.AutoMirrored.Outlined.TrendingUp) },
            ))
            SectionCard(title = "Feedback Volume", description = "Weekly") {
                BarChart(
                    values = listOf(30f, 45f, 60f, 25f, 55f, 75f, 90f),
                    labels = listOf("W1", "W2", "W3", "W4", "W5", "W6", "W7"),
                    contentDescription = "Feedback received per week, W1 to W7: 30, 45, 60, 25, 55, 75 and 90.",
                )
            }
            SectionCard(title = "Recent Customer Voice", contentPadding = false) {
                recentVoices.forEachIndexed { i, v ->
                    if (i > 0) HorizontalDivider()
                    Column(
                        Modifier.fillMaxWidth().clickable { nav.open("16.2") }
                            .padding(horizontal = Spacing.md, vertical = Spacing.sm),
                        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(v.name, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, modifier = Modifier.weight(1f))
                            Text(v.time, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                            Stars(v.stars)
                            StatusBadge(SentimentStatus, v.sentiment)
                        }
                        Text("\"${v.quote}\"", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }
    }
}

/* ---------- 16.2 Ratings & Reviews ---------- */

private data class Review(
    val name: String, val vehicle: String, val stars: Int, val time: String, val text: String,
    val service: String, val status: String,
)

private val reviews = listOf(
    Review(
        "Rohit Verma", "Hyundai Creta · Delhi NCR", 5, "Today",
        "Outstanding support. Vikram inspected brake pads thoroughly and changed them on priority.",
        "Brake Service", "responded",
    ),
    Review(
        "Meena Gupta", "Maruti Swift · Pune East", 4, "Yesterday",
        "AC stopped cooling 2 days after periodic service. They cleaned all vents again on priority. Professional crew.",
        "AC Evaporator", "pending",
    ),
)

private val ratingDistribution = listOf(5 to 75, 4 to 15, 3 to 6, 2 to 3, 1 to 1)

@Composable
private fun RatingsReviewsScreen() {
    val nav = LocalModuleNav.current
    val filters = listOf("All", "5 Stars", "4 Stars", "3 Stars", "2 Stars")
    var sel by rememberSaveable { mutableIntStateOf(0) }
    AppScreen(topBar = { ScreenTopBar("Ratings & Reviews", onBack = nav::back, subtitle = "1,240 verified client testimonials") }) {
        ScreenColumn {
            SectionCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.lg)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        Text("4.6", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
                        Stars(4, IconSize.sm)
                        Text("out of 5 stars", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        ratingDistribution.forEach { (star, pct) ->
                            Meter(if (star == 1) "1 Star" else "$star Stars", "$pct%", pct / 100f)
                        }
                    }
                }
            }
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                filters.forEachIndexed { i, label -> FilterChip(selected = sel == i, onClick = { sel = i }, label = { Text(label) }) }
            }
            val shown = if (sel == 0) reviews else reviews.filter { it.stars == 6 - sel }
            // Inline message, not EmptyState: the summary card above scrolls with the page.
            if (shown.isEmpty()) {
                Text("No reviews with this rating yet.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else SectionCard(contentPadding = false) {
                shown.forEachIndexed { i, r ->
                    if (i > 0) HorizontalDivider()
                    Column(
                        Modifier.fillMaxWidth().padding(horizontal = Spacing.md, vertical = Spacing.sm),
                        verticalArrangement = Arrangement.spacedBy(Spacing.md),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                            Avatar(r.name, size = AvatarSize.Large)
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
                                Text(r.name, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
                                Text(r.vehicle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                            }
                            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                                Stars(r.stars)
                                Text(r.time, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Text("\"${r.text}\"", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                            ToneStatusBadge(r.service, Statuses.markerTone)
                            StatusBadge(ReviewResponseStatus, r.status)
                        }
                    }
                }
            }
        }
    }
}

/* ---------- 16.3 Complaints Management ---------- */

private data class Complaint(
    val id: String, val priority: String, val title: String, val client: String,
    val assignee: String, val sla: String, val overdue: Boolean, val status: String,
)

private val complaints = listOf(
    Complaint("CVG-CET6210", "high", "AC Cooling Failure", "Rahul Sharma", "Vikram S.", "12h left", false, "open"),
    Complaint("CVG-CET6211", "critical", "Billing Dispute", "Priya Nair", "Sufiyan Jin", "Overdue", true, "open"),
)

// Counts from the design; the sample list holds only two of them.
private val complaintCounts = mapOf("open" to 8, "in_progress" to 5, "resolved" to 4)

@Composable
private fun ComplaintsScreen() {
    val nav = LocalModuleNav.current
    // The design opens on the "Open" chip.
    var filter by rememberSaveable { mutableStateOf<String?>("open") }
    AppScreen(topBar = { ScreenTopBar("Complaints", onBack = nav::back, subtitle = "Track SLA violations & customer grievances") }) {
        // Chips stay put; below them the scrolling list or, full height, the empty state.
        Column(Modifier.fillMaxSize()) {
            Row(
                Modifier.horizontalScroll(rememberScrollState()).padding(start = Spacing.screen, end = Spacing.screen, top = Spacing.screen),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                FilterChip(selected = filter == null, onClick = { filter = null }, label = { Text("All (17)") })
                ComplaintStatus.keys.forEach { key ->
                    val count = complaintCounts[key]
                    FilterChip(
                        selected = filter == key, onClick = { filter = key },
                        label = { Text(if (count != null) "${ComplaintStatus.label(key)} ($count)" else ComplaintStatus.label(key)) },
                    )
                }
            }
            val shown = complaints.filter { filter == null || it.status == filter }
            if (shown.isEmpty()) {
                EmptyState("No complaints in this stage.", title = "No Complaints")
            } else ScreenColumn {
                SectionCard(contentPadding = false) {
                    shown.forEachIndexed { i, cp ->
                        if (i > 0) HorizontalDivider()
                        Column(
                            Modifier.fillMaxWidth().padding(horizontal = Spacing.md, vertical = Spacing.sm),
                            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(cp.id, style = MaterialTheme.typography.bodyMedium.mono(), color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                                StatusBadge(ComplaintPriority, cp.priority)
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                                Text(cp.title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                                Text("Client: ${cp.client}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            HorizontalDivider()
                            KeyValueRow("Assigned To", cp.assignee)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                                Text("SLA Timer", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(0.4f))
                                Text(
                                    cp.sla, style = MaterialTheme.typography.labelLarge, color = if (cp.overdue) MaterialTheme.colorScheme.error else MaterialTheme.carVolf.successText,
                                    modifier = Modifier.weight(0.6f),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
