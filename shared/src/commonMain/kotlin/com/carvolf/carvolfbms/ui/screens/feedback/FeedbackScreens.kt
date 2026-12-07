package com.carvolf.carvolfbms.ui.screens.feedback

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.RateReview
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carvolf.carvolfbms.ui.Cv
import com.carvolf.carvolfbms.ui.design.Avatar
import com.carvolf.carvolfbms.ui.design.BarChart
import com.carvolf.carvolfbms.ui.design.Body
import com.carvolf.carvolfbms.ui.design.Caption
import com.carvolf.carvolfbms.ui.design.color
import com.carvolf.carvolfbms.ui.design.CardTitle
import com.carvolf.carvolfbms.ui.design.CvCard
import com.carvolf.carvolfbms.ui.design.CvScreen
import com.carvolf.carvolfbms.ui.design.FilterChips
import com.carvolf.carvolfbms.ui.design.HairLine
import com.carvolf.carvolfbms.ui.design.NanoChip
import com.carvolf.carvolfbms.ui.design.ProgressBar
import com.carvolf.carvolfbms.ui.design.SectionTitle
import com.carvolf.carvolfbms.ui.design.Tone
import com.carvolf.carvolfbms.ui.design.rememberFilter
import com.carvolf.carvolfbms.ui.nav.LocalNav
import com.carvolf.carvolfbms.ui.nav.Module
import com.carvolf.carvolfbms.ui.nav.ScreenDef

// Design: CRM Reference / "16 — Customer Feedback (Mobile)". Mock data mirrors the design copy.
val FeedbackModule = Module(
    "16", "Customer Feedback", Icons.Outlined.RateReview,
    listOf(
        ScreenDef("16.1", "Feedback Dashboard") { FeedbackDashboardScreen() },
        ScreenDef("16.2", "Ratings & Reviews") { RatingsReviewsScreen() },
        ScreenDef("16.3", "Complaints Management") { ComplaintsScreen() },
    ),
)

/* ---------- shared bits ---------- */

/** Five stars, the first [filled] in rating yellow, the rest pale. */
@Composable
private fun Stars(filled: Int, size: Dp = 12.dp) {
    val c = Cv.colors
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
        repeat(5) { i ->
            Icon(Icons.Filled.Star, null, tint = if (i < filled) c.yellow else c.subText.copy(alpha = 0.3f), modifier = Modifier.size(size))
        }
    }
}

/** Small grey label (KPI captions, "Assigned To", "SLA Timer"). */
@Composable
private fun SmallLabel(text: String, modifier: Modifier = Modifier) =
    Text(text, style = MaterialTheme.typography.labelSmall, color = Cv.colors.subText, modifier = modifier, maxLines = 1)

@Composable
private fun BigNumber(text: String, color: Color = Cv.colors.text, size: Int = 28) =
    Text(text, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold, fontSize = size.sp), color = color, maxLines = 1)

/** Small label above a semibold value. */
@Composable
private fun LabelStack(label: String, value: String, valueColor: Color = Cv.colors.text, alignEnd: Boolean = false) {
    Column(horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        SmallLabel(label)
        Text(value, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = valueColor, maxLines = 1)
    }
}

/* ---------- 16.1 Feedback Dashboard ---------- */

private enum class Sentiment(val label: String, val tone: Tone) { Positive("Positive", Tone.Green), Neutral("Neutral", Tone.Yellow), Negative("Negative", Tone.Red) }

private data class Voice(val name: String, val time: String, val stars: Int, val sentiment: Sentiment, val quote: String)

private val recentVoices = listOf(
    Voice("Rahul Sharma", "10m ago", 5, Sentiment.Positive, "Fast diagnostic and very responsive workshop team."),
    Voice("Anjali Desai", "2h ago", 3, Sentiment.Neutral, "Work was perfect but delivery got delayed by 30 mins."),
    Voice("Anoop Kumar", "1d ago", 2, Sentiment.Negative, "Brake sound persists after general check-up."),
)

@Composable
fun FeedbackDashboardScreen() {
    val c = Cv.colors
    val nav = LocalNav.current
    CvScreen("Feedback Overview", subtitle = "Monitor customer satisfaction & sentiment", spacing = 20.dp) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CvCard(Modifier.weight(1f), spacing = 8.dp) {
                SmallLabel("CSAT Average")
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BigNumber("4.6")
                    Stars(4)
                }
                Caption("Excellent (92%)", color = c.green, maxLines = 1)
            }
            CvCard(Modifier.weight(1f), spacing = 8.dp) {
                SmallLabel("NPS Score")
                BigNumber("+72")
                Caption("+8% vs last month", color = c.green, maxLines = 1)
            }
        }
        CvCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CardTitle("Feedback Volume", Modifier.weight(1f))
                Caption("Weekly")
            }
            BarChart(
                values = listOf(30f, 45f, 60f, 25f, 55f, 75f, 90f),
                labels = listOf("W1", "W2", "W3", "W4", "W5", "W6", "W7"),
                height = 90.dp,
            )
        }
        CvCard {
            CardTitle("Recent Customer Voice")
            recentVoices.forEachIndexed { i, v ->
                Column(
                    Modifier.fillMaxWidth().clickable { nav.open("16.2") },
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Body(v.name, Modifier.weight(1f), weight = FontWeight.SemiBold, maxLines = 1)
                        Caption(v.time)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Stars(v.stars)
                        NanoChip(v.sentiment.label, v.sentiment.tone)
                    }
                    Body("\"${v.quote}\"", color = c.subText)
                }
                if (i != recentVoices.lastIndex) HairLine()
            }
        }
    }
}

/* ---------- 16.2 Ratings & Reviews ---------- */

private data class Review(
    val name: String, val vehicle: String, val stars: Int, val time: String, val text: String,
    val service: String, val status: String, val statusTone: Tone,
)

private val reviews = listOf(
    Review(
        "Rohit Verma", "Hyundai Creta • Delhi NCR", 5, "Today",
        "Outstanding support. Vikram inspected brake pads thoroughly and changed them on priority.",
        "Brake Service", "Responded", Tone.Green,
    ),
    Review(
        "Meena Gupta", "Maruti Swift • Pune East", 4, "Yesterday",
        "AC stopped cooling 2 days after periodic service. They cleaned all vents again on priority. Professional crew.",
        "AC Evaporator", "Pending", Tone.Red,
    ),
)

@Composable
fun RatingsReviewsScreen() {
    val c = Cv.colors
    CvScreen("Ratings & Reviews", subtitle = "1,240 verified client testimonials", spacing = 20.dp) {
        CvCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    BigNumber("4.6", size = 36)
                    Stars(4, 14.dp)
                    SmallLabel("out of 5 stars")
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(5 to 75, 4 to 15, 3 to 6, 2 to 3, 1 to 1).forEach { (star, pct) ->
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("$star", style = MaterialTheme.typography.labelSmall, color = c.text)
                            ProgressBar(fraction = pct / 100f, color = c.yellow, modifier = Modifier.weight(1f), height = 6.dp)
                            Text("$pct%", style = MaterialTheme.typography.labelSmall, color = c.subText, textAlign = TextAlign.End, modifier = Modifier.width(30.dp))
                        }
                    }
                }
            }
        }
        val filters = listOf("All", "5 ★", "4 ★", "3 ★", "2 ★")
        val sel = rememberFilter(filters)
        val shown = if (sel == 0) reviews else reviews.filter { it.stars == 6 - sel }
        if (shown.isEmpty()) Caption("No reviews with this rating yet.")
        shown.forEach { r ->
            CvCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Avatar(r.name.take(1), 36.dp)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Body(r.name, weight = FontWeight.SemiBold, maxLines = 1)
                        SmallLabel(r.vehicle)
                    }
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Stars(r.stars)
                        SmallLabel(r.time)
                    }
                }
                Body("\"${r.text}\"", color = c.subText)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NanoChip(r.service, Tone.Blue)
                    NanoChip(r.status, r.statusTone)
                }
            }
        }
    }
}

/* ---------- 16.3 Complaints Management ---------- */

private enum class ComplaintStatus { Open, InProgress, Resolved }

private data class Complaint(
    val id: String, val priority: String, val priorityTone: Tone, val title: String, val client: String,
    val assignee: String, val sla: String, val slaTone: Tone, val status: ComplaintStatus,
)

private val complaints = listOf(
    Complaint("CVG-CET6210", "High", Tone.Orange, "AC Cooling Failure", "Rahul Sharma", "Vikram S.", "12h left", Tone.Green, ComplaintStatus.Open),
    Complaint("CVG-CET6211", "Critical", Tone.Red, "Billing Dispute", "Priya Nair", "Sufiyan Jin", "Overdue", Tone.Red, ComplaintStatus.Open),
)

@Composable
fun ComplaintsScreen() {
    // The design opens on the "Open" tab.
    var tab by rememberSaveable { mutableStateOf(1) }
    CvScreen("Complaints", subtitle = "Track SLA violations & customer grievances") {
        FilterChips(listOf("All (17)", "Open (8)", "In Progress (5)", "Resolved (4)"), tab, { tab = it })
        val shown = if (tab == 0) complaints else complaints.filter { it.status.ordinal == tab - 1 }
        if (shown.isEmpty()) Caption("No complaints in this stage.")
        shown.forEach { cp ->
            CvCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        cp.id, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold, fontSize = 13.sp),
                        color = Cv.colors.primary, modifier = Modifier.weight(1f),
                    )
                    NanoChip(cp.priority, cp.priorityTone)
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(cp.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = Cv.colors.text)
                    Caption("Client: ${cp.client}")
                }
                HairLine()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) { LabelStack("Assigned To", cp.assignee) }
                    LabelStack("SLA Timer", cp.sla, cp.slaTone.color(), alignEnd = true)
                }
            }
        }
    }
}
