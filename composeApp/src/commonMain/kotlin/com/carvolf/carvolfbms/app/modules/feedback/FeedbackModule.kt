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
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Dp
import com.carvolf.carvolfbms.app.ghostm.GmIcons
import com.carvolf.carvolfbms.app.ghostm.GmTheme
import com.carvolf.carvolfbms.app.ghostm.components.AvatarSize
import com.carvolf.carvolfbms.app.ghostm.components.GmAvatar
import com.carvolf.carvolfbms.app.ghostm.components.GmBarChart
import com.carvolf.carvolfbms.app.ghostm.components.GmCard
import com.carvolf.carvolfbms.app.ghostm.components.GmDivider
import com.carvolf.carvolfbms.app.ghostm.components.GmEmptyState
import com.carvolf.carvolfbms.app.ghostm.components.GmFilterChip
import com.carvolf.carvolfbms.app.ghostm.components.GmKeyValue
import com.carvolf.carvolfbms.app.ghostm.components.GmMeter
import com.carvolf.carvolfbms.app.ghostm.components.GmPage
import com.carvolf.carvolfbms.app.ghostm.components.GmPageColumn
import com.carvolf.carvolfbms.app.ghostm.components.GmStatCard
import com.carvolf.carvolfbms.app.ghostm.components.GmStatGrid
import com.carvolf.carvolfbms.app.ghostm.components.GmStatusBadge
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

// Design: CRM Reference / "16 — Customer Feedback (Mobile)". Sample data until the feedback API exists.
val FeedbackModule = Module(
    "16", "Customer Feedback", GmIcons.MessageSquareText,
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
private fun Stars(filled: Int, size: Dp = GmIconSize.xs) {
    val colors = GmTheme.colors
    Row(
        Modifier.clearAndSetSemantics { contentDescription = "$filled out of 5 stars" },
        horizontalArrangement = Arrangement.spacedBy(GmSpacing.xxs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(5) { i ->
            Icon(GmIcons.Star, contentDescription = null, tint = if (i < filled) colors.warning else colors.borderStrong, modifier = Modifier.size(size))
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
    val colors = GmTheme.colors
    GmPage(topBar = { GmTopBar("Feedback Overview", onBack = nav::back, subtitle = "Monitor customer satisfaction & sentiment") }) {
        GmPageColumn {
            GmStatGrid(content = listOf(
                { m -> GmStatCard("CSAT Average", "4.6", m, hint = "Excellent (92%)", hintTone = Tone.Success, icon = GmIcons.Star) },
                { m -> GmStatCard("NPS Score", "+72", m, hint = "+8% vs last month", hintTone = Tone.Success, icon = GmIcons.TrendingUp) },
            ))
            GmCard(title = "Feedback Volume", description = "Weekly") {
                GmBarChart(
                    values = listOf(30f, 45f, 60f, 25f, 55f, 75f, 90f),
                    labels = listOf("W1", "W2", "W3", "W4", "W5", "W6", "W7"),
                    contentDescription = "Feedback received per week, W1 to W7: 30, 45, 60, 25, 55, 75 and 90.",
                )
            }
            GmCard(title = "Recent Customer Voice", contentPadding = false) {
                recentVoices.forEachIndexed { i, v ->
                    if (i > 0) GmDivider()
                    Column(
                        Modifier.fillMaxWidth().clickable { nav.open("16.2") }
                            .padding(horizontal = GmSpacing.rowHorizontal, vertical = GmSpacing.rowVertical),
                        verticalArrangement = Arrangement.spacedBy(GmSpacing.sm),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(v.name, style = GmType.label, color = colors.textPrimary, maxLines = 1, modifier = Modifier.weight(1f))
                            Text(v.time, style = GmType.bodySmall, color = colors.textMuted)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                            Stars(v.stars)
                            StatusBadge(SentimentStatus, v.sentiment)
                        }
                        Text("\"${v.quote}\"", style = GmType.body, color = colors.textSecondary)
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
    val colors = GmTheme.colors
    val filters = listOf("All", "5 Stars", "4 Stars", "3 Stars", "2 Stars")
    var sel by rememberSaveable { mutableIntStateOf(0) }
    GmPage(topBar = { GmTopBar("Ratings & Reviews", onBack = nav::back, subtitle = "1,240 verified client testimonials") }) {
        GmPageColumn {
            GmCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.xl)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(GmSpacing.inline)) {
                        Text("4.6", style = GmType.display, color = colors.textPrimary)
                        Stars(4, GmIconSize.sm)
                        Text("out of 5 stars", style = GmType.bodySmall, color = colors.textMuted)
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(GmSpacing.inline)) {
                        ratingDistribution.forEach { (star, pct) ->
                            GmMeter(if (star == 1) "1 Star" else "$star Stars", "$pct%", pct / 100f)
                        }
                    }
                }
            }
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                filters.forEachIndexed { i, label -> GmFilterChip(label, selected = sel == i, onClick = { sel = i }) }
            }
            val shown = if (sel == 0) reviews else reviews.filter { it.stars == 6 - sel }
            // Inline message, not GmEmptyState: the summary card above scrolls with the page.
            if (shown.isEmpty()) {
                Text("No reviews with this rating yet.", style = GmType.body, color = colors.textMuted)
            } else GmCard(contentPadding = false) {
                shown.forEachIndexed { i, r ->
                    if (i > 0) GmDivider()
                    Column(
                        Modifier.fillMaxWidth().padding(horizontal = GmSpacing.rowHorizontal, vertical = GmSpacing.rowVertical),
                        verticalArrangement = Arrangement.spacedBy(GmSpacing.md),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.md)) {
                            GmAvatar(r.name, size = AvatarSize.Large)
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(GmSpacing.xxs)) {
                                Text(r.name, style = GmType.label, color = colors.textPrimary, maxLines = 1)
                                Text(r.vehicle, style = GmType.bodySmall, color = colors.textMuted, maxLines = 1)
                            }
                            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(GmSpacing.xs)) {
                                Stars(r.stars)
                                Text(r.time, style = GmType.bodySmall, color = colors.textMuted)
                            }
                        }
                        Text("\"${r.text}\"", style = GmType.body, color = colors.textSecondary)
                        Row(horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                            GmStatusBadge(r.service, Statuses.markerTone)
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
    val colors = GmTheme.colors
    // The design opens on the "Open" chip.
    var filter by rememberSaveable { mutableStateOf<String?>("open") }
    GmPage(topBar = { GmTopBar("Complaints", onBack = nav::back, subtitle = "Track SLA violations & customer grievances") }) {
        // Chips stay put; below them the scrolling list or, full height, the empty state.
        Column(Modifier.fillMaxSize()) {
            Row(
                Modifier.horizontalScroll(rememberScrollState()).padding(start = GmSpacing.page, end = GmSpacing.page, top = GmSpacing.page),
                horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm),
            ) {
                GmFilterChip("All", selected = filter == null, onClick = { filter = null }, count = 17)
                ComplaintStatus.keys.forEach { key ->
                    GmFilterChip(ComplaintStatus.label(key), selected = filter == key, onClick = { filter = key }, count = complaintCounts[key])
                }
            }
            val shown = complaints.filter { filter == null || it.status == filter }
            if (shown.isEmpty()) {
                GmEmptyState("No complaints in this stage.", title = "No Complaints")
            } else GmPageColumn {
                GmCard(contentPadding = false) {
                    shown.forEachIndexed { i, cp ->
                        if (i > 0) GmDivider()
                        Column(
                            Modifier.fillMaxWidth().padding(horizontal = GmSpacing.rowHorizontal, vertical = GmSpacing.rowVertical),
                            verticalArrangement = Arrangement.spacedBy(GmSpacing.sm),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(cp.id, style = GmType.code, color = colors.textMuted, modifier = Modifier.weight(1f))
                                StatusBadge(ComplaintPriority, cp.priority)
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(GmSpacing.xs)) {
                                Text(cp.title, style = GmType.label, color = colors.textPrimary)
                                Text("Client: ${cp.client}", style = GmType.bodySmall, color = colors.textMuted)
                            }
                            GmDivider()
                            GmKeyValue("Assigned To", cp.assignee)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.md)) {
                                Text("SLA Timer", style = GmType.body, color = colors.textMuted, modifier = Modifier.weight(0.4f))
                                Text(
                                    cp.sla, style = GmType.label, color = if (cp.overdue) colors.errorText else colors.successText,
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
