package com.carvolf.carvolfbms.app.modules.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.carvolf.carvolfbms.app.ghostm.GmIcons
import com.carvolf.carvolfbms.app.ghostm.GmTheme
import com.carvolf.carvolfbms.app.ghostm.components.ButtonSize
import com.carvolf.carvolfbms.app.ghostm.components.ButtonVariant
import com.carvolf.carvolfbms.app.ghostm.components.DigitsOnly
import com.carvolf.carvolfbms.app.ghostm.components.FieldKind
import com.carvolf.carvolfbms.app.ghostm.components.GmActionBar
import com.carvolf.carvolfbms.app.ghostm.components.GmAvatar
import com.carvolf.carvolfbms.app.ghostm.components.GmButton
import com.carvolf.carvolfbms.app.ghostm.components.GmCard
import com.carvolf.carvolfbms.app.ghostm.components.GmCheckbox
import com.carvolf.carvolfbms.app.ghostm.components.GmConfirmDialog
import com.carvolf.carvolfbms.app.ghostm.components.GmDivider
import com.carvolf.carvolfbms.app.ghostm.components.GmEmptyState
import com.carvolf.carvolfbms.app.ghostm.components.GmFieldGroup
import com.carvolf.carvolfbms.app.ghostm.components.GmIconButton
import com.carvolf.carvolfbms.app.ghostm.components.GmIconText
import com.carvolf.carvolfbms.app.ghostm.components.GmIconTile
import com.carvolf.carvolfbms.app.ghostm.components.GmKeyValue
import com.carvolf.carvolfbms.app.ghostm.components.GmOption
import com.carvolf.carvolfbms.app.ghostm.components.GmPage
import com.carvolf.carvolfbms.app.ghostm.components.GmPageColumn
import com.carvolf.carvolfbms.app.ghostm.components.GmSearchField
import com.carvolf.carvolfbms.app.ghostm.components.GmSelectField
import com.carvolf.carvolfbms.app.ghostm.components.GmStatusBadge
import com.carvolf.carvolfbms.app.ghostm.components.GmSwitch
import com.carvolf.carvolfbms.app.ghostm.components.GmTextField
import com.carvolf.carvolfbms.app.ghostm.components.GmTopBar
import com.carvolf.carvolfbms.app.ghostm.components.UpperCase
import com.carvolf.carvolfbms.app.ghostm.tokens.GmControlSize
import com.carvolf.carvolfbms.app.ghostm.tokens.GmLayout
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

// Design: CRM Reference / "24 — Settings (Mobile)". Sample data until the settings APIs exist.
val SettingsModule = Module(
    "24", "Settings", GmIcons.Settings,
    listOf(
        ScreenDef("24.1", "Company Profile") { CompanyProfileScreen() },
        ScreenDef("24.2", "Branch Management") { BranchManagementScreen() },
        ScreenDef("24.3", "User Management") { UserManagementScreen() },
        ScreenDef("24.4", "RBAC Permissions") { RbacPermissionsScreen() },
        ScreenDef("24.5", "Tax Configuration") { TaxConfigurationScreen() },
        ScreenDef("24.6", "Membership Plans Config") { MembershipPlansConfigScreen() },
        ScreenDef("24.7", "Notification Settings") { NotificationSettingsScreen() },
        ScreenDef("24.8", "Integrations") { IntegrationsScreen() },
        ScreenDef("24.9", "System Preferences") { SystemPreferencesScreen() },
    ),
)

// Not in the web's status.ts yet: add it there, then move it to Statuses.
private val IntegrationStatus = localStatusGroup(
    "connected" to ("Connected" tone Tone.Success),
    "not_connected" to ("Not Connected" tone Tone.Neutral),
)

/* ---------- Shared ---------- */

/** A sticky bar with the screen's one primary action. */
@Composable
private fun SaveBar(text: String, onClick: () -> Unit = {}) {
    GmActionBar { GmButton(text, onClick = onClick, size = ButtonSize.Large, modifier = Modifier.weight(1f)) }
}

/** Edit and delete for one record (branch, tax rate, plan). */
@Composable
private fun EditDeleteButtons(name: String) {
    var confirmDelete by rememberSaveable(name) { mutableStateOf(false) }
    Row {
        GmIconButton(GmIcons.Pencil, "Edit $name", onClick = {})
        GmIconButton(GmIcons.Trash, "Delete $name", onClick = { confirmDelete = true })
    }
    if (confirmDelete) {
        GmConfirmDialog(
            title = "Delete $name?",
            description = "$name is removed for everyone. This can't be undone.",
            confirmLabel = "Delete",
            destructive = true,
            onConfirm = { confirmDelete = false },
            onDismiss = { confirmDelete = false },
        )
    }
}

/** Two-column grid of checkboxes (permission scopes, notification channels); saved with the form. */
@Composable
private fun CheckboxGrid(key: String, labels: List<String>, initial: List<Boolean>) {
    Column {
        labels.indices.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(GmSpacing.md)) {
                row.forEach { i ->
                    var checked by rememberSaveable(key, i) { mutableStateOf(initial[i]) }
                    GmCheckbox(checked, { checked = it }, labels[i], Modifier.weight(1f))
                }
            }
        }
    }
}

/* ---------- 24.1 Company Profile ---------- */

@Composable
private fun CompanyProfileScreen() {
    val nav = LocalModuleNav.current
    val colors = GmTheme.colors
    val company = rememberTextFieldState("CarVolf Auto Services Pvt. Ltd.")
    val gstin = rememberTextFieldState("29AAFCC1024M1Z4")
    val email = rememberTextFieldState("corporate@carvolf.com")
    val phone = rememberTextFieldState("9876543210")
    val website = rememberTextFieldState("www.carvolf.com")
    GmPage(topBar = { GmTopBar("Company Profile", onBack = nav::back) }, bottomBar = { SaveBar("Save Changes") }) {
        GmPageColumn(maxWidth = GmLayout.formMaxWidth) {
            GmCard(onClick = {}) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.lg)) {
                    GmIconTile(GmIcons.Upload, size = GmControlSize.lg)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(GmSpacing.xs)) {
                        Text("Company Logo", style = GmType.h4, color = colors.textPrimary)
                        Text("PNG or JPG. Max 2MB", style = GmType.bodySmall, color = colors.textMuted)
                    }
                }
            }
            GmCard(title = "Business Details") {
                GmFieldGroup {
                    GmTextField(company, "Company Name", placeholder = "Enter company name", kind = FieldKind.Name, leadingIcon = GmIcons.Briefcase)
                    GmTextField(gstin, "GST/Tax Registration Number", placeholder = "Enter GSTIN", kind = FieldKind.Code,
                        inputTransformation = UpperCase, leadingIcon = GmIcons.FileText)
                    GmTextField(email, "Email Address", placeholder = "Enter email address", kind = FieldKind.Email, leadingIcon = GmIcons.Mail)
                    GmTextField(phone, "Phone Number", placeholder = "10-digit mobile number", kind = FieldKind.Phone, prefix = "+91",
                        inputTransformation = DigitsOnly(max = 10))
                    GmTextField(website, "Website", placeholder = "Enter website", leadingIcon = GmIcons.Globe)
                }
            }
            GmCard(title = "Operating Hours") {
                GmKeyValue("Monday – Saturday", "9:00 am – 6:00 pm")
                GmKeyValue("Sunday", "Closed (Holiday)")
            }
        }
    }
}

/* ---------- 24.2 Branch Management ---------- */

private data class BranchCfg(val name: String, val address: String, val manager: String, val active: Boolean)

private val branchCfgs = listOf(
    BranchCfg("Jaipur - Main Workshop", "Adarsh Nagar, Jaipur", "Rahul Sharma", true),
    BranchCfg("Mumbai Hub", "Andheri East, Mumbai", "Sufiyan Jin", true),
    BranchCfg("Pune East Center", "Koregaon Park, Pune", "Rohan Patil", true),
    BranchCfg("Delhi NCR Body Shop", "Gurugram, Delhi", "Vikram Singh", false),
)

@Composable
private fun BranchManagementScreen() {
    val nav = LocalModuleNav.current
    GmPage(
        topBar = {
            GmTopBar("Branch Settings", onBack = nav::back, actions = {
                GmIconButton(GmIcons.Plus, "Add branch", onClick = {})
            })
        },
        bottomBar = { SaveBar("Add New Branch") },
    ) {
        GmPageColumn {
            Text("Active Workshops".uppercase(), style = GmType.overline, color = GmTheme.colors.textMuted)
            branchCfgs.forEach { b ->
                var on by rememberSaveable(b.name) { mutableStateOf(b.active) }
                GmCard(compact = true) {
                    GmSwitch(on, { on = it }, label = b.name, description = b.address)
                    GmDivider()
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        GmIconText(GmIcons.User, b.manager, Modifier.weight(1f))
                        EditDeleteButtons(b.name)
                    }
                }
            }
        }
    }
}

/* ---------- 24.3 User Management ---------- */

private data class StaffUser(val name: String, val email: String, val role: String, val active: Boolean)

private val staffUsers = listOf(
    StaffUser("Sufiyan Jin", "sufiyan@carvolf.com", "Super Admin", true),
    StaffUser("Rahul Sharma", "rahul.s@carvolf.com", "Branch Manager", true),
    StaffUser("Amit Patel", "amit.p@carvolf.com", "Service Advisor", true),
    StaffUser("Akram Khan", "akram@carvolf.com", "Technician", false),
)

@Composable
private fun UserManagementScreen() {
    val nav = LocalModuleNav.current
    val colors = GmTheme.colors
    val search = rememberTextFieldState()
    GmPage(
        topBar = {
            GmTopBar("Users & Roles", onBack = nav::back, actions = {
                GmIconButton(GmIcons.UserPlus, "Add user", onClick = {})
            })
        },
        bottomBar = { SaveBar("Invite New Member") },
    ) {
        // Search stays put; below it either the scrolling directory or, full height, the empty state.
        // (GmEmptyState is a full-size LazyColumn: never put it inside GmPageColumn's scroll.)
        Column(Modifier.fillMaxSize()) {
            Column(Modifier.padding(start = GmSpacing.page, end = GmSpacing.page, top = GmSpacing.page)) {
                GmSearchField(search, "Search members")
            }
            val query = search.text.toString().trim()
            val shown = staffUsers.filter { query.isEmpty() || it.name.contains(query, ignoreCase = true) || it.email.contains(query, ignoreCase = true) }
            if (shown.isEmpty()) {
                GmEmptyState("No members match this search.", title = "No Members")
            } else GmPageColumn {
                Text("Staff Directory".uppercase(), style = GmType.overline, color = colors.textMuted)
                shown.forEach { u -> key(u.email) { StaffCard(u) } }
            }
        }
    }
}

@Composable
private fun StaffCard(u: StaffUser) {
    val nav = LocalModuleNav.current
    val colors = GmTheme.colors
    var active by rememberSaveable { mutableStateOf(u.active) }
    var confirmDeactivate by rememberSaveable { mutableStateOf(false) }
    if (confirmDeactivate) {
        GmConfirmDialog(
            title = "Deactivate ${u.name}?",
            description = "They can no longer sign in. You can activate them again later.",
            confirmLabel = "Deactivate",
            destructive = true,
            onConfirm = { active = false; confirmDeactivate = false },
            onDismiss = { confirmDeactivate = false },
        )
    }
    GmCard(
        compact = true,
        footer = {
            GmButton("Edit", onClick = { nav.open("24.4") }, variant = ButtonVariant.Ghost, size = ButtonSize.Small, leadingIcon = GmIcons.Pencil)
            if (active) {
                GmButton("Deactivate", onClick = { confirmDeactivate = true }, variant = ButtonVariant.Destructive, size = ButtonSize.Small)
            } else {
                GmButton("Activate", onClick = { active = true }, variant = ButtonVariant.Outline, size = ButtonSize.Small)
            }
        },
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.md)) {
            GmAvatar(u.name)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(GmSpacing.xs)) {
                Text(u.name, style = GmType.h4, color = colors.textPrimary, maxLines = 1)
                Text(u.email, style = GmType.bodySmall, color = colors.textMuted, maxLines = 1)
            }
            StatusBadge(Statuses.recordStatus, if (active) "active" else "disabled")
        }
        Row { GmStatusBadge(u.role, Statuses.markerTone) }
    }
}

/* ---------- 24.4 RBAC Permissions ---------- */

private val ROLES = listOf("Service Advisor", "Branch Manager", "Technician", "Receptionist", "Accountant").map { GmOption(it, it) }

private val crud = listOf("Read", "Create", "Edit", "Delete")

private val scopes = listOf(
    "Dashboard Metrics" to listOf(true, false, false, false),
    "Customer Directory" to listOf(true, true, true, false),
    "Job Invoicing" to listOf(true, true, true, true),
    "Garage System Settings" to listOf(false, false, false, false),
)

@Composable
private fun RbacPermissionsScreen() {
    val nav = LocalModuleNav.current
    var role by rememberSaveable { mutableStateOf<String?>("Service Advisor") }
    GmPage(topBar = { GmTopBar("Access Permissions", onBack = nav::back) }, bottomBar = { SaveBar("Save Permissions") }) {
        GmPageColumn {
            GmCard {
                GmSelectField(ROLES, role, { role = it }, label = "Role Configuration")
            }
            Text("Permission Scopes".uppercase(), style = GmType.overline, color = GmTheme.colors.textMuted)
            scopes.forEach { (scope, states) ->
                GmCard(title = scope, compact = true) {
                    CheckboxGrid("$role/$scope", crud, states)
                }
            }
        }
    }
}

/* ---------- 24.5 Tax Configuration ---------- */

private data class TaxRate(val name: String, val rate: String, val scope: String, val enabled: Boolean)

private val taxRates = listOf(
    TaxRate("CGST", "9%", "Scope: Services & Parts", true),
    TaxRate("SGST", "9%", "Scope: Services & Parts", true),
    TaxRate("IGST", "18%", "Scope: Interstate Billing", true),
    TaxRate("Green Cess", "1%", "Scope: Special Fuel Exhaust", false),
)

@Composable
private fun TaxConfigurationScreen() {
    val nav = LocalModuleNav.current
    var standardGst by rememberSaveable { mutableStateOf(true) }
    GmPage(
        topBar = {
            GmTopBar("Tax Configuration", onBack = nav::back, actions = {
                GmIconButton(GmIcons.Plus, "Add tax rate", onClick = {})
            })
        },
        bottomBar = { SaveBar("Add Tax Rate") },
    ) {
        GmPageColumn {
            GmCard(title = "Default Tax Group") {
                GmSwitch(
                    standardGst, { standardGst = it }, label = "Standard GST (18%)",
                    description = "Combined CGST (9%) + SGST (9%) automatically applied to invoices.",
                )
            }
            Text("Defined Rates".uppercase(), style = GmType.overline, color = GmTheme.colors.textMuted)
            taxRates.forEach { t ->
                var on by rememberSaveable(t.name) { mutableStateOf(t.enabled) }
                GmCard(compact = true) {
                    GmSwitch(on, { on = it }, label = "${t.name} (${t.rate})", description = t.scope)
                    GmDivider()
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Spacer(Modifier.weight(1f))
                        EditDeleteButtons(t.name)
                    }
                }
            }
        }
    }
}

/* ---------- 24.6 Membership Plans Config ---------- */

private data class PlanCfg(val name: String, val price: String, val services: String, val members: String)

private val planCfgs = listOf(
    PlanCfg("Silver Club", "₹3,999/yr", "4 Services", "126 Members"),
    PlanCfg("Gold Tier", "₹6,999/yr", "8 Services", "84 Members"),
    PlanCfg("Platinum Corporate", "₹19,999/yr", "Unlimited", "22 Members"),
)

@Composable
private fun MembershipPlansConfigScreen() {
    val nav = LocalModuleNav.current
    GmPage(
        topBar = {
            GmTopBar("Loyalty Membership", onBack = nav::back, actions = {
                GmIconButton(GmIcons.Plus, "Add plan", onClick = {})
            })
        },
        bottomBar = { SaveBar("Create New Plan") },
    ) {
        GmPageColumn {
            Text("Pre-Paid Packages".uppercase(), style = GmType.overline, color = GmTheme.colors.textMuted)
            planCfgs.forEach { p ->
                var on by rememberSaveable(p.name) { mutableStateOf(true) }
                GmCard(compact = true) {
                    GmSwitch(on, { on = it }, label = p.name, description = p.price)
                    GmDivider()
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                            GmStatusBadge(p.services, Statuses.markerTone)
                            GmStatusBadge(p.members, Statuses.markerTone)
                        }
                        EditDeleteButtons(p.name)
                    }
                }
            }
        }
    }
}

/* ---------- 24.7 Notification Settings ---------- */

private val channels = listOf("Email", "SMS", "Push Alert", "WhatsApp")

private data class AlertCfg(val title: String, val subtitle: String, val states: List<Boolean>)

private val alertCfgs = listOf(
    AlertCfg("Job Updates", "Vehicle check-in, stage completions", listOf(true, true, true, true)),
    AlertCfg("Payment Alerts", "Estimates sent, receipt transactions", listOf(true, false, true, true)),
    AlertCfg("Appointment Reminders", "Upcoming schedules & drops", listOf(true, true, false, true)),
    AlertCfg("System Warnings", "Staff logins & security reports", listOf(true, false, true, false)),
)

@Composable
private fun NotificationSettingsScreen() {
    val nav = LocalModuleNav.current
    GmPage(topBar = { GmTopBar("Alert Configurations", onBack = nav::back) }, bottomBar = { SaveBar("Save Preferences") }) {
        GmPageColumn {
            Text("Notification Channels".uppercase(), style = GmType.overline, color = GmTheme.colors.textMuted)
            alertCfgs.forEach { a ->
                GmCard(title = a.title, description = a.subtitle, compact = true) {
                    CheckboxGrid(a.title, channels, a.states)
                }
            }
        }
    }
}

/* ---------- 24.8 Integrations ---------- */

private data class Integration(val name: String, val category: String, val description: String, val connected: Boolean)

private val integrations = listOf(
    Integration("Razorpay Gateway", "Payments", "Process digital customer invoices directly.", true),
    Integration("Twilio SMS", "Utility Gateway", "Automatic delivery logs & diagnostics.", true),
    Integration("WhatsApp Business API", "Messaging", "Rich media vehicle estimate updates.", false),
    Integration("Tally Accounting", "Financial ERP", "Synchronize customer ledger entries.", false),
)

@Composable
private fun IntegrationsScreen() {
    val nav = LocalModuleNav.current
    val colors = GmTheme.colors
    GmPage(topBar = { GmTopBar("Integrations", onBack = nav::back) }) {
        GmPageColumn {
            Text("Connected Systems".uppercase(), style = GmType.overline, color = GmTheme.colors.textMuted)
            integrations.forEach { i -> key(i.name) { IntegrationCard(i) } }
        }
    }
}

@Composable
private fun IntegrationCard(i: Integration) {
    val colors = GmTheme.colors
    var confirmDisconnect by rememberSaveable { mutableStateOf(false) }
    if (confirmDisconnect) {
        GmConfirmDialog(
            title = "Disconnect ${i.name}?",
            description = "CarVolf stops sending and receiving through it until you connect it again.",
            confirmLabel = "Disconnect",
            destructive = true,
            onConfirm = { confirmDisconnect = false },
            onDismiss = { confirmDisconnect = false },
        )
    }
    GmCard(
        compact = true,
        footer = {
            if (i.connected) {
                GmButton("Disconnect Service", onClick = { confirmDisconnect = true }, variant = ButtonVariant.Destructive, size = ButtonSize.Small)
            } else {
                GmButton("Connect Platform", onClick = {}, variant = ButtonVariant.Outline, size = ButtonSize.Small)
            }
            GmIconButton(GmIcons.Settings, "Configure ${i.name}", onClick = {}, size = ButtonSize.Small)
        },
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(GmSpacing.xs)) {
                Text(i.name, style = GmType.h4, color = colors.textPrimary, maxLines = 1)
                Text(i.category, style = GmType.bodySmall, color = colors.textMuted)
            }
            StatusBadge(IntegrationStatus, if (i.connected) "connected" else "not_connected")
        }
        Text(i.description, style = GmType.body, color = colors.textSecondary)
    }
}

/* ---------- 24.9 System Preferences ---------- */

@Composable
private fun SystemPreferencesScreen() {
    val nav = LocalModuleNav.current
    var twoFactor by rememberSaveable { mutableStateOf(true) }
    GmPage(topBar = { GmTopBar("System Preferences", onBack = nav::back) }, bottomBar = { SaveBar("Save Preferences") }) {
        GmPageColumn(maxWidth = GmLayout.formMaxWidth) {
            GmCard(title = "Regional & Localizations") {
                GmFieldGroup {
                    PrefField("System Default Language", "English (UK - Professional)", GmIcons.Globe)
                    PrefField("Base Currency Format", "Indian Rupee (INR - ₹)", GmIcons.IndianRupee)
                    PrefField("Default Date/Time Zone", "GMT +5:30 (India Standard Time)", GmIcons.Clock)
                }
            }
            GmCard(title = "Workspace Security") {
                GmFieldGroup {
                    PrefField("Automatic De-authorization Timer", "30 Minutes (Recommended)", GmIcons.Shield)
                    GmSwitch(twoFactor, { twoFactor = it }, label = "Strict Two-Factor Authentication")
                }
            }
            GmCard(title = "Defaults & Scope") {
                GmFieldGroup {
                    PrefField("Default Manager Terminal Branch", "Jaipur Hub (Main Terminal)", GmIcons.MapPin)
                    PrefField("Audit Trails Retention Period", "7 Years (Compliant)", GmIcons.CalendarDays)
                }
            }
        }
    }
}

@Composable
private fun PrefField(label: String, value: String, icon: ImageVector) {
    val state = rememberTextFieldState(value)
    GmTextField(state, label, placeholder = label, leadingIcon = icon)
}
