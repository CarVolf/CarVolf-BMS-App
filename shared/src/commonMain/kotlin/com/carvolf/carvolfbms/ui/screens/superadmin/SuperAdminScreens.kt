package com.carvolf.carvolfbms.ui.screens.superadmin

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Business
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carvolf.carvolfbms.ui.Cv
import com.carvolf.carvolfbms.ui.design.Caption
import com.carvolf.carvolfbms.ui.design.CvCard
import com.carvolf.carvolfbms.ui.design.CvIconButton
import com.carvolf.carvolfbms.ui.design.CvScreen
import com.carvolf.carvolfbms.ui.design.CvSwitch
import com.carvolf.carvolfbms.ui.design.HBar
import com.carvolf.carvolfbms.ui.design.HairLine
import com.carvolf.carvolfbms.ui.design.IconBadge
import com.carvolf.carvolfbms.ui.design.LineChart
import com.carvolf.carvolfbms.ui.design.NanoChip
import com.carvolf.carvolfbms.ui.design.ProgressBar
import com.carvolf.carvolfbms.ui.design.Tone
import com.carvolf.carvolfbms.ui.design.color
import com.carvolf.carvolfbms.ui.nav.LocalNav
import com.carvolf.carvolfbms.ui.nav.Module
import com.carvolf.carvolfbms.ui.nav.ScreenDef

// Design: CRM Reference / "26 — Super Admin (Mobile)".
val SuperAdminModule = Module(
    "26", "Super Admin", Icons.Outlined.AdminPanelSettings,
    listOf(
        ScreenDef("26.1", "Tenant Management") { TenantManagementScreen() },
        ScreenDef("26.2", "Workspace Management") { WorkspaceManagementScreen() },
        ScreenDef("26.3", "Subscription & License") { SubscriptionLicenseScreen() },
        ScreenDef("26.4", "Platform Analytics") { PlatformAnalyticsScreen() },
        ScreenDef("26.5", "Feature Flags") { FeatureFlagsScreen() },
        ScreenDef("26.6", "System Health") { SystemHealthScreen() },
    ),
)

/* ---------- 26.1 Tenant Management ---------- */

private data class Tenant(val name: String, val status: String, val tone: Tone, val plan: String, val users: String, val monthly: String)

private val tenants = listOf(
    Tenant("Apex Autocare Ltd.", "Active", Tone.Green, "Enterprise", "42 active", "\$1,850/mo"),
    Tenant("Volf Services Mumbai", "Active", Tone.Green, "Scale Pro", "18 active", "\$890/mo"),
    Tenant("Zenith Motors Tech", "Trial", Tone.Yellow, "Basic Trial", "4 active", "\$0/mo"),
    Tenant("Speedy Repairs Pune", "Suspended", Tone.Red, "Scale Pro", "12 active", "\$890/mo"),
)

@Composable
fun TenantManagementScreen() {
    val nav = LocalNav.current
    CvScreen("Tenant Management", subtitle = "Super Admin", trailing = { CvIconButton(Icons.Outlined.Tune, "Filters") }, contentPadding = BodyPadding) {
        SectionHeading("All Registered Tenants (${tenants.size})")
        tenants.forEach { t ->
            CvCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    IconBadge(Icons.Outlined.Business, Tone.Blue, 32.dp)
                    CardHeadline(t.name, Modifier.weight(1f))
                    NanoChip(t.status, t.tone)
                }
                HairLine()
                Row(Modifier.fillMaxWidth()) {
                    Metric("Plan Level", t.plan, Modifier.weight(1f))
                    Metric("Users", t.users, Modifier.weight(1f))
                    Metric("Monthly Contribution", t.monthly, Modifier.weight(1.2f), valueColor = Cv.colors.primary, bold = true, end = true)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SmallButton("Edit Tenant", Modifier.weight(1f), SmallStyle.Muted)
                    SmallButton("View Workspaces", Modifier.weight(1f), SmallStyle.Filled) { nav.open("26.2") }
                }
            }
        }
    }
}

/* ---------- 26.2 Workspace Management ---------- */

private data class Workspace(
    val name: String, val tenant: String, val status: String, val tone: Tone,
    val endpoint: String, val storage: String, val seats: String,
)

private val workspaces = listOf(
    Workspace("Mumbai Central Hub", "Apex Autocare Ltd.", "Active", Tone.Green, "cl-mum-01.carvolf.net", "4.8 GB of 10GB", "14 / 20 active"),
    Workspace("Bangalore East Bay", "Apex Autocare Ltd.", "Active", Tone.Green, "cl-blr-03.carvolf.net", "2.1 GB of 10GB", "8 / 15 active"),
    Workspace("Pune Highway Outlet", "Speedy Repairs Pune", "Active", Tone.Green, "cl-pne-02.carvolf.net", "1.2 GB of 10GB", "6 / 10 active"),
    Workspace("Test Lab Sandbox", "Zenith Motors Tech", "Archived", Tone.Red, "cl-tst-09.carvolf.net", "0.4 GB of 10GB", "2 / 5 active"),
)

@Composable
fun WorkspaceManagementScreen() {
    CvScreen("Workspace Clusters", subtitle = "Tenant Assets", trailing = { CvIconButton(Icons.Outlined.Tune, "Filters") }, contentPadding = BodyPadding) {
        SectionHeading("Assigned Workspaces (${workspaces.size})")
        workspaces.forEach { w ->
            CvCard {
                TitleChipRow(w.name, w.tenant, w.status, w.tone)
                HairLine()
                Row(Modifier.fillMaxWidth()) {
                    Metric("Database Endpoint", w.endpoint, Modifier.weight(1.4f))
                    Metric("Storage Used", w.storage, Modifier.weight(1f), end = true)
                }
                Caption("Staff Seat Allocation: ${w.seats}", maxLines = 1)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SmallButton("Edit Cluster", Modifier.weight(1f), SmallStyle.Muted)
                    SmallButton("Archive", Modifier.weight(1f), SmallStyle.Outline, textColor = Cv.colors.red)
                }
            }
        }
    }
}

/* ---------- 26.3 Subscription & License ---------- */

private data class Subscription(
    val tenant: String, val plan: String, val status: String, val tone: Tone,
    val validity: String, val amount: String, val autoRenew: Boolean,
)

private val subscriptions = listOf(
    Subscription("Apex Autocare Mumbai", "Enterprise Premium", "Paid", Tone.Green, "Jan 2026 - Dec 2026", "\$1,850/mo", true),
    Subscription("Zenith Motors Delhi", "Scale Pro Plus", "Paid", Tone.Green, "Mar 2026 - Sep 2026", "\$890/mo", true),
    Subscription("Karan Repairs Goa", "Basic Annual", "Grace Period", Tone.Yellow, "Feb 2026 - Aug 2026", "\$240/mo", false),
)

@Composable
fun SubscriptionLicenseScreen() {
    CvScreen("Subscription & Licenses", subtitle = "CRM Revenue", contentPadding = BodyPadding) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MiniTile("Active Licenses", "38", "across 14 tenants", Modifier.weight(1f))
            MiniTile("MRR", "\$14.2K", "+12% this month", Modifier.weight(1f))
            MiniTile("Expiring Soon", "4", "within 30 days", Modifier.weight(1f))
        }
        SectionHeading("Active Tenant Subscriptions")
        subscriptions.forEach { s ->
            CvCard {
                TitleChipRow(s.tenant, s.plan, s.status, s.tone)
                HairLine()
                Row(Modifier.fillMaxWidth()) {
                    Metric("Validity Period", s.validity, Modifier.weight(1.3f))
                    Metric("Recurring Amount", s.amount, Modifier.weight(1f), valueColor = Cv.colors.primary, bold = true, end = true)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Caption("Auto-Renewal: ${if (s.autoRenew) "On" else "Off"}", Modifier.weight(1f))
                    SmallButton("Manage Invoice", style = SmallStyle.Muted, compact = true)
                }
            }
        }
    }
}

/* ---------- 26.4 Platform Analytics ---------- */

@Composable
fun PlatformAnalyticsScreen() {
    val c = Cv.colors
    CvScreen("Platform Analytics", subtitle = "CarVolf Core", contentPadding = BodyPadding) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MiniTile("Tenants", "156", "+8%", Modifier.weight(1f), footColor = c.green)
            MiniTile("Total Users", "2.4K", "+14%", Modifier.weight(1f), footColor = c.green)
            MiniTile("API Calls/d", "1.2M", "99.98% Uptime", Modifier.weight(1f), footColor = c.green)
        }
        CvCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SmallCardTitle("Platform Traffic Trend", Modifier.weight(1f))
                Caption("Last 24 Hours")
            }
            // Sparkline heights read off the design's line segments.
            LineChart(listOf(1f, 5f, 0f, 8f, 15f, 21f, 12f, 24f, 18f, 36f, 33f), emptyList(), c.primary, height = 60.dp)
        }
        CvCard {
            SmallCardTitle("Distribution by Plan Type")
            HBar("Enterprise Premium", "42 (35%)", 0.35f, c.primary)
            HBar("Scale Pro Plus", "78 (50%)", 0.50f, c.primary)
            HBar("Basic Starter", "36 (15%)", 0.15f, c.primary)
        }
        CvCard {
            SmallCardTitle("Feature Adoption Metrics")
            AdoptionRow("Digital Job Cards", "94% Adoption")
            AdoptionRow("WhatsApp Notifications", "82% Adoption")
            AdoptionRow("Automated Estimates", "67% Adoption")
        }
    }
}

@Composable
private fun AdoptionRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp), color = Cv.colors.text, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold), color = Cv.colors.green)
    }
}

/* ---------- 26.5 Feature Flags ---------- */

private data class Flag(
    val key: String, val description: String, val envs: List<Pair<String, Tone>>,
    val rollout: Float, val tenants: Int, val modified: String,
)

private val flags = listOf(
    Flag("ai-diagnostics-ocr", "Automate parts detection via live camera OCR scans", listOf("Prod" to Tone.Green, "Staging" to Tone.Yellow), 0.80f, 24, "Modified 2h ago"),
    Flag("whatsapp-invoice-v2", "Interactive rich link cards for payment messages", listOf("Prod" to Tone.Green), 1.00f, 156, "Modified 2h ago"),
    Flag("sms-gateway-fallback", "Fallback SMS vendor in case of primary gateway timeouts", listOf("Staging" to Tone.Yellow, "Dev" to Tone.Blue), 0.20f, 5, "Modified 2h ago"),
)

@Composable
fun FeatureFlagsScreen() {
    val c = Cv.colors
    CvScreen("Feature Flags", subtitle = "Super Admin", contentPadding = BodyPadding) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SectionHeading("Active Engine Flags", Modifier.weight(1f))
            SmallButton("+ Create Flag", style = SmallStyle.Filled, compact = true)
        }
        flags.forEach { f ->
            var on by rememberSaveable(f.key) { mutableStateOf(true) }
            CvCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        f.key, style = MaterialTheme.typography.titleSmall, color = c.primary,
                        modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis,
                    )
                    CvSwitch(on, onColor = Cv.colors.primary, knobOnColor = Color.White) { on = it }
                }
                Caption(f.description)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) { f.envs.forEach { (label, tone) -> NanoChip(label, tone) } }
                HairLine()
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth()) {
                        SmallLabel("Target Rollout Capacity", Modifier.weight(1f))
                        Text("${(f.rollout * 100).toInt()}%", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = c.text)
                    }
                    ProgressBar(f.rollout, c.primary, height = 6.dp)
                }
                Row(Modifier.fillMaxWidth()) {
                    SmallLabel("Serving to ${f.tenants} tenants", Modifier.weight(1f))
                    SmallLabel(f.modified)
                }
            }
        }
    }
}

/* ---------- 26.6 System Health ---------- */

private data class Service(val name: String, val status: String, val tone: Tone, val delay: String)

private val services = listOf(
    Service("API Engine", "Healthy", Tone.Green, "45ms"),
    Service("Relational DB", "Healthy", Tone.Green, "12ms"),
    Service("Redis Cache Queue", "Overloaded", Tone.Yellow, "280ms"),
    Service("S3 Assets Bucket", "Healthy", Tone.Green, "98ms"),
)

@Composable
fun SystemHealthScreen() {
    val c = Cv.colors
    CvScreen("System Health", subtitle = "Core Monitoring", contentPadding = BodyPadding) {
        StatusBanner("All primary servers operational • 99.98% overall uptime")
        SectionHeading("Service Clusters Load State")
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            services.chunked(2).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { s -> ServiceTile(s, Modifier.weight(1f)) }
                }
            }
        }
        CvCard {
            SmallCardTitle("CPU Load History (24h)")
            LineChart(listOf(0f, 2f, 4f, 12f, 40f, 36f, 6f, 9f, 3f, 5f, 9f), emptyList(), c.red, height = 60.dp)
        }
        CvCard {
            SmallCardTitle("Recent Incidents")
            IncidentRow("Redis payload surge", "10m ago", Tone.Yellow)
            IncidentRow("Auto Backup Successful", "2h ago", Tone.Green)
        }
    }
}

@Composable
private fun StatusBanner(text: String) {
    val c = Cv.colors
    val shape = RoundedCornerShape(8.dp)
    Row(
        Modifier.fillMaxWidth().clip(shape).background(c.green.copy(alpha = 0.10f)).border(1.dp, c.green, shape).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(c.green))
        Text(text, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold), color = c.green, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun ServiceTile(s: Service, modifier: Modifier) {
    CvCard(modifier, padding = 12.dp, spacing = 8.dp) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                s.name, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold), color = Cv.colors.text,
                modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            NanoChip(s.status, s.tone)
        }
        Row(Modifier.fillMaxWidth()) {
            SmallLabel("Response Delay", Modifier.weight(1f))
            Text(s.delay, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = Cv.colors.primary)
        }
    }
}

@Composable
private fun IncidentRow(title: String, time: String, tone: Tone) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.size(6.dp).clip(CircleShape).background(tone.color()))
        Text(title, style = MaterialTheme.typography.bodySmall, color = Cv.colors.text, modifier = Modifier.weight(1f))
        Caption(time)
    }
}

/* ---------- Shared private pieces ---------- */

private val BodyPadding = PaddingValues(20.dp)

/** Bold 14sp list heading ("All Registered Tenants (4)"). */
@Composable
private fun SectionHeading(text: String, modifier: Modifier = Modifier) =
    Text(text, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = Cv.colors.text, modifier = modifier)

/** Bold 13sp title inside chart cards. */
@Composable
private fun SmallCardTitle(text: String, modifier: Modifier = Modifier) =
    Text(text, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold), color = Cv.colors.text, modifier = modifier)

@Composable
private fun CardHeadline(text: String, modifier: Modifier = Modifier) =
    Text(text, style = MaterialTheme.typography.titleSmall, color = Cv.colors.text, modifier = modifier, maxLines = 1, overflow = TextOverflow.Ellipsis)

@Composable
private fun SmallLabel(text: String, modifier: Modifier = Modifier) =
    Text(text, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal), color = Cv.colors.subText, modifier = modifier, maxLines = 1)

/** Card header: bold title, grey subtitle, status chip on the right. */
@Composable
private fun TitleChipRow(title: String, subtitle: String, status: String, tone: Tone) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            CardHeadline(title)
            Caption(subtitle, maxLines = 1)
        }
        NanoChip(status, tone)
    }
}

/** 11sp grey label over a 13sp semibold value. */
@Composable
private fun Metric(label: String, value: String, modifier: Modifier = Modifier, valueColor: Color = Cv.colors.text, bold: Boolean = false, end: Boolean = false) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(2.dp), horizontalAlignment = if (end) Alignment.End else Alignment.Start) {
        SmallLabel(label)
        Text(
            value, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp, fontWeight = if (bold) FontWeight.Bold else FontWeight.SemiBold),
            color = valueColor, maxLines = 1, overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Compact three-across stat tile (label, 20sp value, footnote). */
@Composable
private fun MiniTile(label: String, value: String, foot: String, modifier: Modifier = Modifier, footColor: Color = Cv.colors.subText) {
    CvCard(modifier, radius = 10.dp, padding = 12.dp, spacing = 4.dp) {
        SmallLabel(label)
        Text(value, style = MaterialTheme.typography.titleLarge, color = Cv.colors.text, maxLines = 1)
        Text(foot, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold), color = footColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

private enum class SmallStyle { Filled, Muted, Outline }

/** The design's 31dp in-card action buttons (and 25dp compact pills). */
@Composable
private fun SmallButton(
    text: String,
    modifier: Modifier = Modifier,
    style: SmallStyle,
    textColor: Color? = null,
    compact: Boolean = false,
    onClick: () -> Unit = {},
) {
    val c = Cv.colors
    val shape = RoundedCornerShape(if (compact) 6.dp else 8.dp)
    val bg = when (style) {
        SmallStyle.Filled -> c.primary
        SmallStyle.Muted -> c.background
        SmallStyle.Outline -> c.surface
    }
    val fg = textColor ?: if (style == SmallStyle.Filled) c.onPrimary else c.text
    Box(
        modifier.height(if (compact) 25.dp else 31.dp).clip(shape).background(bg)
            .then(if (style == SmallStyle.Outline) Modifier.border(1.dp, c.stroke, shape) else Modifier)
            .clickable(role = Role.Button, onClick = onClick).padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text, style = MaterialTheme.typography.labelMedium.copy(fontSize = if (compact) 11.sp else 12.sp, fontWeight = FontWeight.SemiBold),
            color = fg, maxLines = 1,
        )
    }
}
