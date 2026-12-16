package com.carvolf.carvolfbms.app.modules.superadmin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Business
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material.icons.outlined.Tune
import com.carvolf.carvolfbms.app.design.components.ButtonWithIconPadding
import com.carvolf.carvolfbms.app.design.components.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import com.carvolf.carvolfbms.app.design.components.OutlinedButton
import androidx.compose.material3.Text
import com.carvolf.carvolfbms.app.design.components.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.carvolf.carvolfbms.app.design.components.AppScreen
import com.carvolf.carvolfbms.app.design.components.ConfirmDialog
import com.carvolf.carvolfbms.app.design.components.IconTile
import com.carvolf.carvolfbms.app.design.components.InlineAlert
import com.carvolf.carvolfbms.app.design.components.KeyValueRow
import com.carvolf.carvolfbms.app.design.components.LineChart
import com.carvolf.carvolfbms.app.design.components.Meter
import com.carvolf.carvolfbms.app.design.components.PageSection
import com.carvolf.carvolfbms.app.design.components.ScreenColumn
import com.carvolf.carvolfbms.app.design.components.ScreenTopBar
import com.carvolf.carvolfbms.app.design.components.SectionCard
import com.carvolf.carvolfbms.app.design.components.StatCard
import com.carvolf.carvolfbms.app.design.components.StatGrid
import com.carvolf.carvolfbms.app.design.components.StatusBadge
import com.carvolf.carvolfbms.app.design.components.SwitchRow
import com.carvolf.carvolfbms.app.design.components.Timeline
import com.carvolf.carvolfbms.app.design.components.TimelineEntry
import com.carvolf.carvolfbms.app.design.theme.Spacing
import com.carvolf.carvolfbms.app.design.theme.Tone
import com.carvolf.carvolfbms.app.design.theme.tabular
import com.carvolf.carvolfbms.app.modules.LocalModuleNav
import com.carvolf.carvolfbms.app.modules.Module
import com.carvolf.carvolfbms.app.modules.ScreenDef
import com.carvolf.carvolfbms.app.ui.StatusBadge
import com.carvolf.carvolfbms.app.ui.Statuses
import com.carvolf.carvolfbms.app.ui.localStatusGroup
import com.carvolf.carvolfbms.app.ui.tone

// Design: CRM Reference / "26 — Super Admin (Mobile)". Sample data until the console API exists.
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
    AppScreen(topBar = {
        ScreenTopBar("Tenant Management", onBack = nav::back, subtitle = "Super Admin", actions = {
            IconButton(onClick = {}) { Icon(Icons.Outlined.Tune, contentDescription = "Filters") }
        })
    }) {
        ScreenColumn {
            PageSection("All Registered Tenants (${tenants.size})") {
                tenants.forEach { t ->
                    // A card per tenant (not a list row): each has its own figures and actions.
                    SectionCard(
                        compact = true,
                        footer = {
                            TextButton(onClick = {}) { Text("Edit Tenant") }
                            OutlinedButton(onClick = { nav.open("26.2") }) { Text("View Workspaces") }
                        },
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                            IconTile(Icons.Outlined.Business)
                            Text(t.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, modifier = Modifier.weight(1f))
                            StatusBadge(Statuses.garageStatus, t.status)
                        }
                        HorizontalDivider()
                        KeyValueRow("Plan Level", t.plan)
                        KeyValueRow("Users", t.users)
                        KeyValueRow("Monthly Contribution", t.monthly, numeric = true)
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
    AppScreen(topBar = {
        ScreenTopBar("Workspace Clusters", onBack = nav::back, subtitle = "Tenant Assets", actions = {
            IconButton(onClick = {}) { Icon(Icons.Outlined.Tune, contentDescription = "Filters") }
        })
    }) {
        ScreenColumn {
            PageSection("Assigned Workspaces (${workspaces.size})") {
                workspaces.forEach { w ->
                    var confirmArchive by rememberSaveable(w.name) { mutableStateOf(false) }
                    if (confirmArchive) {
                        ConfirmDialog(
                            title = "Archive ${w.name}?",
                            description = "The workspace is hidden and read-only. It can be restored later.",
                            confirmLabel = "Archive",
                            destructive = true,
                            onConfirm = { confirmArchive = false },
                            onDismiss = { confirmArchive = false },
                        )
                    }
                    SectionCard(
                        compact = true,
                        footer = {
                            OutlinedButton(onClick = {}) { Text("Edit Cluster") }
                            Button(
                                onClick = { confirmArchive = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error,
                                    contentColor = MaterialTheme.colorScheme.onError,
                                ),
                            ) { Text("Archive") }
                        },
                    ) {
                        TitleBadgeRow(w.name, w.tenant) { StatusBadge(WorkspaceStatus, w.status) }
                        HorizontalDivider()
                        KeyValueRow("Database Endpoint", w.endpoint, mono = true)
                        KeyValueRow("Storage Used", w.storage, numeric = true)
                        KeyValueRow("Staff Seat Allocation", w.seats, numeric = true)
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
    AppScreen(topBar = { ScreenTopBar("Subscription & Licenses", onBack = nav::back, subtitle = "CRM Revenue") }) {
        ScreenColumn {
            StatGrid(content = listOf(
                { m -> StatCard("Active Licenses", "38", m, hint = "across 14 tenants") },
                { m -> StatCard("MRR", "\$14.2K", m, hint = "+12% this month", hintTone = Tone.Success) },
                { m -> StatCard("Expiring Soon", "4", m, hint = "within 30 days") },
            ))
            PageSection("Active Tenant Subscriptions") {
                subscriptions.forEach { s ->
                    SectionCard(compact = true) {
                        TitleBadgeRow(s.tenant, s.plan) { StatusBadge(Statuses.subscriptionStatus, s.status) }
                        HorizontalDivider()
                        KeyValueRow("Validity Period", s.validity)
                        KeyValueRow("Recurring Amount", s.amount, numeric = true)
                        KeyValueRow("Auto-Renewal", if (s.autoRenew) "On" else "Off")
                        OutlinedButton(onClick = {}, contentPadding = ButtonWithIconPadding) {
                            Icon(Icons.Outlined.Receipt, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
                            Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                            Text("Manage Invoice")
                        }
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
    AppScreen(topBar = { ScreenTopBar("Platform Analytics", onBack = nav::back, subtitle = "CarVolf Core") }) {
        ScreenColumn {
            StatGrid(content = listOf(
                { m -> StatCard("Tenants", "156", m, hint = "+8%", hintTone = Tone.Success) },
                { m -> StatCard("Total Users", "2.4K", m, hint = "+14%", hintTone = Tone.Success) },
                { m -> StatCard("API Calls/d", "1.2M", m, hint = "99.98% Uptime", hintTone = Tone.Success) },
            ))
            SectionCard(title = "Platform Traffic Trend", headerAction = { Text("Last 24 Hours", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }) {
                // Heights read off the design's sparkline.
                LineChart(
                    listOf(1f, 5f, 0f, 8f, 15f, 21f, 12f, 24f, 18f, 36f, 33f), emptyList(),
                    contentDescription = "Platform traffic over the last 24 hours, rising from near zero to its peak in the last hours",
                )
            }
            SectionCard(title = "Distribution by Plan Type") {
                Meter("Enterprise Premium", "42 (35%)", 0.35f)
                Meter("Scale Pro Plus", "78 (50%)", 0.50f)
                Meter("Basic Starter", "36 (15%)", 0.15f)
            }
            SectionCard(title = "Feature Adoption Metrics", contentPadding = false) {
                listOf(
                    "Digital Job Cards" to "94% Adoption",
                    "WhatsApp Notifications" to "82% Adoption",
                    "Automated Estimates" to "67% Adoption",
                ).forEachIndexed { i, (feature, adoption) ->
                    if (i > 0) HorizontalDivider()
                    ListItem(
                        headlineContent = { Text(feature, maxLines = 1) },
                        trailingContent = { Text(adoption, style = MaterialTheme.typography.bodyMedium.tabular(), color = MaterialTheme.colorScheme.onSurface) },
                    )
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
    AppScreen(topBar = { ScreenTopBar("Feature Flags", onBack = nav::back, subtitle = "Super Admin") }) {
        ScreenColumn {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Active Engine Flags", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                Button(onClick = {}, contentPadding = ButtonWithIconPadding) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
                    Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                    Text("Create Flag")
                }
            }
            flags.forEach { f ->
                var on by rememberSaveable(f.key) { mutableStateOf(true) }
                SectionCard(compact = true) {
                    SwitchRow(on, { on = it }, label = f.key, description = f.description)
                    // Environments name where the flag is deployed (a fact, not a state).
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                        f.envs.forEach { StatusBadge(it, Statuses.markerTone) }
                    }
                    HorizontalDivider()
                    Meter("Target Rollout Capacity", "${(f.rollout * 100).toInt()}%", f.rollout)
                    Row {
                        Text("Serving to ${f.tenants} tenants", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                        Text(f.modified, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
    AppScreen(topBar = { ScreenTopBar("System Health", onBack = nav::back, subtitle = "Core Monitoring") }) {
        ScreenColumn {
            InlineAlert("All primary servers operational · 99.98% overall uptime", tone = Tone.Success)
            PageSection("Service Clusters Load State") {
                StatGrid(content = services.map { s ->
                    { m: Modifier ->
                        SectionCard(m, compact = true) {
                            Text(s.name, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
                            StatusBadge(ServiceHealth, s.status)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Response Delay", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, modifier = Modifier.weight(1f))
                                Text(s.delay, style = MaterialTheme.typography.bodyMedium.tabular(), color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                })
            }
            SectionCard(title = "CPU Load History (24h)") {
                LineChart(
                    listOf(0f, 2f, 4f, 12f, 40f, 36f, 6f, 9f, 3f, 5f, 9f), emptyList(),
                    contentDescription = "CPU load over the last 24 hours: low, a spike around the middle of the period, then low again",
                )
            }
            SectionCard(title = "Recent Incidents") {
                Timeline(listOf(
                    TimelineEntry("Redis payload surge", "10m ago", Tone.Warning),
                    TimelineEntry("Auto Backup Successful", "2h ago", Tone.Success),
                ))
            }
        }
    }
}

/* ---------- Shared ---------- */

/** Card header: title, muted subtitle, a status badge at the end. */
@Composable
private fun TitleBadgeRow(title: String, subtitle: String, badge: @Composable () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
        badge()
    }
}
