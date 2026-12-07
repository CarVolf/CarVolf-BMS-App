package com.carvolf.carvolfbms.app.modules.superadmin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import com.carvolf.carvolfbms.app.ghostm.components.ButtonSize
import com.carvolf.carvolfbms.app.ghostm.components.ButtonVariant
import com.carvolf.carvolfbms.app.ghostm.components.GmAlert
import com.carvolf.carvolfbms.app.ghostm.components.GmButton
import com.carvolf.carvolfbms.app.ghostm.components.GmCard
import com.carvolf.carvolfbms.app.ghostm.components.GmConfirmDialog
import com.carvolf.carvolfbms.app.ghostm.components.GmDivider
import com.carvolf.carvolfbms.app.ghostm.components.GmIconButton
import com.carvolf.carvolfbms.app.ghostm.components.GmIconTile
import com.carvolf.carvolfbms.app.ghostm.components.GmKeyValue
import com.carvolf.carvolfbms.app.ghostm.components.GmLineChart
import com.carvolf.carvolfbms.app.ghostm.components.GmListRow
import com.carvolf.carvolfbms.app.ghostm.components.GmMeter
import com.carvolf.carvolfbms.app.ghostm.components.GmPage
import com.carvolf.carvolfbms.app.ghostm.components.GmPageColumn
import com.carvolf.carvolfbms.app.ghostm.components.GmSection
import com.carvolf.carvolfbms.app.ghostm.components.GmStatCard
import com.carvolf.carvolfbms.app.ghostm.components.GmStatGrid
import com.carvolf.carvolfbms.app.ghostm.components.GmStatusBadge
import com.carvolf.carvolfbms.app.ghostm.components.GmSwitch
import com.carvolf.carvolfbms.app.ghostm.components.GmTimeline
import com.carvolf.carvolfbms.app.ghostm.components.GmTimelineEntry
import com.carvolf.carvolfbms.app.ghostm.components.GmTopBar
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

// Design: CRM Reference / "26 — Super Admin (Mobile)". Sample data until the console API exists.
val SuperAdminModule = Module(
    "26", "Super Admin", GmIcons.ShieldUser,
    listOf(
        ScreenDef("26.1", "Tenant Management") { TenantManagementScreen() },
        ScreenDef("26.2", "Workspace Management") { WorkspaceManagementScreen() },
        ScreenDef("26.3", "Subscription & License") { SubscriptionLicenseScreen() },
        ScreenDef("26.4", "Platform Analytics") { PlatformAnalyticsScreen() },
        ScreenDef("26.5", "Feature Flags") { FeatureFlagsScreen() },
        ScreenDef("26.6", "System Health") { SystemHealthScreen() },
    ),
)

// Not in the web's status.ts yet: add it there, then move it to Statuses.
private val WorkspaceStatus = localStatusGroup(
    "active" to ("Active" tone Tone.Success),
    "archived" to ("Archived" tone Tone.Neutral),
)

// Not in the web's status.ts yet: add it there, then move it to Statuses.
private val ServiceHealth = localStatusGroup(
    "healthy" to ("Healthy" tone Tone.Success),
    "overloaded" to ("Overloaded" tone Tone.Warning),
)

/* ---------- 26.1 Tenant Management ---------- */

private data class Tenant(val name: String, val status: String, val plan: String, val users: String, val monthly: String)

private val tenants = listOf(
    Tenant("Apex Autocare Ltd.", "active", "Enterprise", "42 active", "\$1,850/mo"),
    Tenant("Volf Services Mumbai", "active", "Scale Pro", "18 active", "\$890/mo"),
    Tenant("Zenith Motors Tech", "trial", "Basic Trial", "4 active", "\$0/mo"),
    Tenant("Speedy Repairs Pune", "suspended", "Scale Pro", "12 active", "\$890/mo"),
)

@Composable
private fun TenantManagementScreen() {
    val nav = LocalModuleNav.current
    val colors = GmTheme.colors
    GmPage(topBar = {
        GmTopBar("Tenant Management", onBack = nav::back, subtitle = "Super Admin", actions = {
            GmIconButton(GmIcons.SlidersHorizontal, "Filters", onClick = {})
        })
    }) {
        GmPageColumn {
            GmSection("All Registered Tenants (${tenants.size})") {
                tenants.forEach { t ->
                    // A card per tenant (not a list row): each has its own figures and actions.
                    GmCard(
                        compact = true,
                        footer = {
                            GmButton("Edit Tenant", onClick = {}, variant = ButtonVariant.Ghost, size = ButtonSize.Small)
                            GmButton("View Workspaces", onClick = { nav.open("26.2") }, variant = ButtonVariant.Outline, size = ButtonSize.Small)
                        },
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.md)) {
                            GmIconTile(GmIcons.Building)
                            Text(t.name, style = GmType.h4, color = colors.textPrimary, maxLines = 1, modifier = Modifier.weight(1f))
                            StatusBadge(Statuses.garageStatus, t.status)
                        }
                        GmDivider()
                        GmKeyValue("Plan Level", t.plan)
                        GmKeyValue("Users", t.users)
                        GmKeyValue("Monthly Contribution", t.monthly, numeric = true)
                    }
                }
            }
        }
    }
}

/* ---------- 26.2 Workspace Management ---------- */

private data class Workspace(val name: String, val tenant: String, val status: String, val endpoint: String, val storage: String, val seats: String)

private val workspaces = listOf(
    Workspace("Mumbai Central Hub", "Apex Autocare Ltd.", "active", "cl-mum-01.carvolf.net", "4.8 GB of 10GB", "14 / 20 active"),
    Workspace("Bangalore East Bay", "Apex Autocare Ltd.", "active", "cl-blr-03.carvolf.net", "2.1 GB of 10GB", "8 / 15 active"),
    Workspace("Pune Highway Outlet", "Speedy Repairs Pune", "active", "cl-pne-02.carvolf.net", "1.2 GB of 10GB", "6 / 10 active"),
    Workspace("Test Lab Sandbox", "Zenith Motors Tech", "archived", "cl-tst-09.carvolf.net", "0.4 GB of 10GB", "2 / 5 active"),
)

@Composable
private fun WorkspaceManagementScreen() {
    val nav = LocalModuleNav.current
    GmPage(topBar = {
        GmTopBar("Workspace Clusters", onBack = nav::back, subtitle = "Tenant Assets", actions = {
            GmIconButton(GmIcons.SlidersHorizontal, "Filters", onClick = {})
        })
    }) {
        GmPageColumn {
            GmSection("Assigned Workspaces (${workspaces.size})") {
                workspaces.forEach { w ->
                    var confirmArchive by rememberSaveable(w.name) { mutableStateOf(false) }
                    if (confirmArchive) {
                        GmConfirmDialog(
                            title = "Archive ${w.name}?",
                            description = "The workspace is hidden and read-only. It can be restored later.",
                            confirmLabel = "Archive",
                            destructive = true,
                            onConfirm = { confirmArchive = false },
                            onDismiss = { confirmArchive = false },
                        )
                    }
                    GmCard(
                        compact = true,
                        footer = {
                            GmButton("Edit Cluster", onClick = {}, variant = ButtonVariant.Outline, size = ButtonSize.Small)
                            GmButton("Archive", onClick = { confirmArchive = true }, variant = ButtonVariant.Destructive, size = ButtonSize.Small)
                        },
                    ) {
                        TitleBadgeRow(w.name, w.tenant) { StatusBadge(WorkspaceStatus, w.status) }
                        GmDivider()
                        GmKeyValue("Database Endpoint", w.endpoint, mono = true)
                        GmKeyValue("Storage Used", w.storage, numeric = true)
                        GmKeyValue("Staff Seat Allocation", w.seats, numeric = true)
                    }
                }
            }
        }
    }
}

/* ---------- 26.3 Subscription & License ---------- */

private data class Subscription(val tenant: String, val plan: String, val status: String, val validity: String, val amount: String, val autoRenew: Boolean)

// The design's "Paid" and "Grace Period" are the web's subscription statuses Active and Past Due.
private val subscriptions = listOf(
    Subscription("Apex Autocare Mumbai", "Enterprise Premium", "active", "Jan 2026 – Dec 2026", "\$1,850/mo", true),
    Subscription("Zenith Motors Delhi", "Scale Pro Plus", "active", "Mar 2026 – Sep 2026", "\$890/mo", true),
    Subscription("Karan Repairs Goa", "Basic Annual", "past_due", "Feb 2026 – Aug 2026", "\$240/mo", false),
)

@Composable
private fun SubscriptionLicenseScreen() {
    val nav = LocalModuleNav.current
    GmPage(topBar = { GmTopBar("Subscription & Licenses", onBack = nav::back, subtitle = "CRM Revenue") }) {
        GmPageColumn {
            GmStatGrid(content = listOf(
                { m -> GmStatCard("Active Licenses", "38", m, hint = "across 14 tenants") },
                { m -> GmStatCard("MRR", "\$14.2K", m, hint = "+12% this month", hintTone = Tone.Success) },
                { m -> GmStatCard("Expiring Soon", "4", m, hint = "within 30 days") },
            ))
            GmSection("Active Tenant Subscriptions") {
                subscriptions.forEach { s ->
                    GmCard(compact = true) {
                        TitleBadgeRow(s.tenant, s.plan) { StatusBadge(Statuses.subscriptionStatus, s.status) }
                        GmDivider()
                        GmKeyValue("Validity Period", s.validity)
                        GmKeyValue("Recurring Amount", s.amount, numeric = true)
                        GmKeyValue("Auto-Renewal", if (s.autoRenew) "On" else "Off")
                        GmButton("Manage Invoice", onClick = {}, variant = ButtonVariant.Outline, size = ButtonSize.Small, leadingIcon = GmIcons.Receipt)
                    }
                }
            }
        }
    }
}

/* ---------- 26.4 Platform Analytics ---------- */

@Composable
private fun PlatformAnalyticsScreen() {
    val nav = LocalModuleNav.current
    val colors = GmTheme.colors
    GmPage(topBar = { GmTopBar("Platform Analytics", onBack = nav::back, subtitle = "CarVolf Core") }) {
        GmPageColumn {
            GmStatGrid(content = listOf(
                { m -> GmStatCard("Tenants", "156", m, hint = "+8%", hintTone = Tone.Success) },
                { m -> GmStatCard("Total Users", "2.4K", m, hint = "+14%", hintTone = Tone.Success) },
                { m -> GmStatCard("API Calls/d", "1.2M", m, hint = "99.98% Uptime", hintTone = Tone.Success) },
            ))
            GmCard(title = "Platform Traffic Trend", headerAction = { Text("Last 24 Hours", style = GmType.bodySmall, color = colors.textMuted) }) {
                // Heights read off the design's sparkline.
                GmLineChart(
                    listOf(1f, 5f, 0f, 8f, 15f, 21f, 12f, 24f, 18f, 36f, 33f), emptyList(),
                    contentDescription = "Platform traffic over the last 24 hours, rising from near zero to its peak in the last hours",
                )
            }
            GmCard(title = "Distribution by Plan Type") {
                GmMeter("Enterprise Premium", "42 (35%)", 0.35f)
                GmMeter("Scale Pro Plus", "78 (50%)", 0.50f)
                GmMeter("Basic Starter", "36 (15%)", 0.15f)
            }
            GmCard(title = "Feature Adoption Metrics", contentPadding = false) {
                listOf(
                    "Digital Job Cards" to "94% Adoption",
                    "WhatsApp Notifications" to "82% Adoption",
                    "Automated Estimates" to "67% Adoption",
                ).forEachIndexed { i, (feature, adoption) ->
                    if (i > 0) GmDivider()
                    GmListRow(feature, titleStyle = GmType.body, trailing = { Text(adoption, style = GmType.numeric, color = colors.textPrimary) })
                }
            }
        }
    }
}

/* ---------- 26.5 Feature Flags ---------- */

private data class Flag(val key: String, val description: String, val envs: List<String>, val rollout: Float, val tenants: Int, val modified: String)

private val flags = listOf(
    Flag("ai-diagnostics-ocr", "Automate parts detection via live camera OCR scans", listOf("Prod", "Staging"), 0.80f, 24, "Modified 2h ago"),
    Flag("whatsapp-invoice-v2", "Interactive rich link cards for payment messages", listOf("Prod"), 1.00f, 156, "Modified 2h ago"),
    Flag("sms-gateway-fallback", "Fallback SMS vendor in case of primary gateway timeouts", listOf("Staging", "Dev"), 0.20f, 5, "Modified 2h ago"),
)

@Composable
private fun FeatureFlagsScreen() {
    val nav = LocalModuleNav.current
    val colors = GmTheme.colors
    GmPage(topBar = { GmTopBar("Feature Flags", onBack = nav::back, subtitle = "Super Admin") }) {
        GmPageColumn {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Active Engine Flags", style = GmType.h4, color = colors.textPrimary, modifier = Modifier.weight(1f))
                GmButton("Create Flag", onClick = {}, size = ButtonSize.Small, leadingIcon = GmIcons.Plus)
            }
            flags.forEach { f ->
                var on by rememberSaveable(f.key) { mutableStateOf(true) }
                GmCard(compact = true) {
                    GmSwitch(on, { on = it }, label = f.key, description = f.description)
                    // Environments name where the flag is deployed (a fact, not a state).
                    Row(horizontalArrangement = Arrangement.spacedBy(GmSpacing.xs)) {
                        f.envs.forEach { GmStatusBadge(it, Statuses.markerTone) }
                    }
                    GmDivider()
                    GmMeter("Target Rollout Capacity", "${(f.rollout * 100).toInt()}%", f.rollout)
                    Row {
                        Text("Serving to ${f.tenants} tenants", style = GmType.bodySmall, color = colors.textMuted, modifier = Modifier.weight(1f))
                        Text(f.modified, style = GmType.bodySmall, color = colors.textMuted)
                    }
                }
            }
        }
    }
}

/* ---------- 26.6 System Health ---------- */

private data class Service(val name: String, val status: String, val delay: String)

private val services = listOf(
    Service("API Engine", "healthy", "45ms"),
    Service("Relational DB", "healthy", "12ms"),
    Service("Redis Cache Queue", "overloaded", "280ms"),
    Service("S3 Assets Bucket", "healthy", "98ms"),
)

@Composable
private fun SystemHealthScreen() {
    val nav = LocalModuleNav.current
    val colors = GmTheme.colors
    GmPage(topBar = { GmTopBar("System Health", onBack = nav::back, subtitle = "Core Monitoring") }) {
        GmPageColumn {
            GmAlert("All primary servers operational · 99.98% overall uptime", tone = Tone.Success)
            GmSection("Service Clusters Load State") {
                GmStatGrid(content = services.map { s ->
                    { m: Modifier ->
                        GmCard(m, compact = true) {
                            Text(s.name, style = GmType.label, color = colors.textPrimary, maxLines = 1)
                            StatusBadge(ServiceHealth, s.status)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Response Delay", style = GmType.bodySmall, color = colors.textMuted, maxLines = 1, modifier = Modifier.weight(1f))
                                Text(s.delay, style = GmType.numeric, color = colors.textPrimary)
                            }
                        }
                    }
                })
            }
            GmCard(title = "CPU Load History (24h)") {
                GmLineChart(
                    listOf(0f, 2f, 4f, 12f, 40f, 36f, 6f, 9f, 3f, 5f, 9f), emptyList(),
                    contentDescription = "CPU load over the last 24 hours: low, a spike around the middle of the period, then low again",
                )
            }
            GmCard(title = "Recent Incidents") {
                GmTimeline(listOf(
                    GmTimelineEntry("Redis payload surge", "10m ago", Tone.Warning),
                    GmTimelineEntry("Auto Backup Successful", "2h ago", Tone.Success),
                ))
            }
        }
    }
}

/* ---------- Shared ---------- */

/** Card header: title, muted subtitle, a status badge at the end. */
@Composable
private fun TitleBadgeRow(title: String, subtitle: String, badge: @Composable () -> Unit) {
    val colors = GmTheme.colors
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(GmSpacing.xs)) {
            Text(title, style = GmType.h4, color = colors.textPrimary, maxLines = 1)
            Text(subtitle, style = GmType.bodySmall, color = colors.textMuted, maxLines = 1)
        }
        badge()
    }
}
