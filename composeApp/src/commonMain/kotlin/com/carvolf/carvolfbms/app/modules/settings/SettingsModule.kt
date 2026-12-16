package com.carvolf.carvolfbms.app.modules.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CurrencyRupee
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material.icons.outlined.Work
import androidx.compose.material3.BottomAppBar
import com.carvolf.carvolfbms.app.design.components.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import com.carvolf.carvolfbms.app.design.components.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import com.carvolf.carvolfbms.app.design.components.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.carvolf.carvolfbms.app.design.components.AppScreen
import com.carvolf.carvolfbms.app.design.components.Avatar
import com.carvolf.carvolfbms.app.design.components.CheckboxRow
import com.carvolf.carvolfbms.app.design.components.ConfirmDialog
import com.carvolf.carvolfbms.app.design.components.DigitsOnly
import com.carvolf.carvolfbms.app.design.components.EmptyState
import com.carvolf.carvolfbms.app.design.components.FieldKind
import com.carvolf.carvolfbms.app.design.components.IconText
import com.carvolf.carvolfbms.app.design.components.IconTile
import com.carvolf.carvolfbms.app.design.components.KeyValueRow
import com.carvolf.carvolfbms.app.design.components.Option
import com.carvolf.carvolfbms.app.design.components.ScreenColumn
import com.carvolf.carvolfbms.app.design.components.ScreenTopBar
import com.carvolf.carvolfbms.app.design.components.SectionCard
import com.carvolf.carvolfbms.app.design.components.SelectField
import com.carvolf.carvolfbms.app.design.components.StatusBadge
import com.carvolf.carvolfbms.app.design.components.SwitchRow
import com.carvolf.carvolfbms.app.design.components.UpperCase
import com.carvolf.carvolfbms.app.design.theme.Spacing
import com.carvolf.carvolfbms.app.design.theme.Tone
import com.carvolf.carvolfbms.app.design.theme.Widths
import com.carvolf.carvolfbms.app.modules.LocalModuleNav
import com.carvolf.carvolfbms.app.modules.Module
import com.carvolf.carvolfbms.app.modules.ScreenDef
import com.carvolf.carvolfbms.app.ui.StatusBadge
import com.carvolf.carvolfbms.app.ui.Statuses
import com.carvolf.carvolfbms.app.ui.localStatusGroup
import com.carvolf.carvolfbms.app.ui.tone

// Design: CRM Reference / "24 — Settings (Mobile)". Sample data until the settings APIs exist.
val SettingsModule = Module(
    "24", "Settings", Icons.Outlined.Settings,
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
    BottomAppBar { Button(onClick = onClick, modifier = Modifier.weight(1f)) { Text(text) } }
}

/** Edit and delete for one record (branch, tax rate, plan). */
@Composable
private fun EditDeleteButtons(name: String) {
    var confirmDelete by rememberSaveable(name) { mutableStateOf(false) }
    Row {
        IconButton(onClick = {}) { Icon(Icons.Outlined.Edit, contentDescription = "Edit $name") }
        IconButton(onClick = { confirmDelete = true }) { Icon(Icons.Outlined.Delete, contentDescription = "Delete $name") }
    }
    if (confirmDelete) {
        ConfirmDialog(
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
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                row.forEach { i ->
                    var checked by rememberSaveable(key, i) { mutableStateOf(initial[i]) }
                    CheckboxRow(checked, { checked = it }, labels[i], Modifier.weight(1f))
                }
            }
        }
    }
}

/* ---------- 24.1 Company Profile ---------- */

@Composable
private fun CompanyProfileScreen() {
    val nav = LocalModuleNav.current
    val company = rememberTextFieldState("CarVolf Auto Services Pvt. Ltd.")
    val gstin = rememberTextFieldState("29AAFCC1024M1Z4")
    val email = rememberTextFieldState("corporate@carvolf.com")
    val phone = rememberTextFieldState("9876543210")
    val website = rememberTextFieldState("www.carvolf.com")
    AppScreen(topBar = { ScreenTopBar("Company Profile", onBack = nav::back) }, bottomBar = { SaveBar("Save Changes") }) {
        ScreenColumn(maxWidth = Widths.form) {
            SectionCard(onClick = {}) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    IconTile(Icons.Outlined.Upload, size = 48.dp)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                        Text("Company Logo", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text("PNG or JPG. Max 2MB", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            SectionCard(title = "Business Details") {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.field)) {
                    OutlinedTextField(
                        state = company,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Company Name") },
                        placeholder = { Text("Enter company name") },
                        leadingIcon = { Icon(Icons.Outlined.Work, contentDescription = null) },
                        keyboardOptions = FieldKind.Name.keyboardOptions,
                        lineLimits = TextFieldLineLimits.SingleLine,
                    )
                    OutlinedTextField(
                        state = gstin,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("GST/Tax Registration Number") },
                        placeholder = { Text("Enter GSTIN") },
                        leadingIcon = { Icon(Icons.Outlined.Description, contentDescription = null) },
                        keyboardOptions = FieldKind.Code.keyboardOptions,
                        inputTransformation = UpperCase,
                        lineLimits = TextFieldLineLimits.SingleLine,
                    )
                    OutlinedTextField(
                        state = email,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Email Address") },
                        placeholder = { Text("Enter email address") },
                        leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null) },
                        keyboardOptions = FieldKind.Email.keyboardOptions,
                        lineLimits = TextFieldLineLimits.SingleLine,
                    )
                    OutlinedTextField(
                        state = phone,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Phone Number") },
                        placeholder = { Text("10-digit mobile number") },
                        leadingIcon = { Icon(Icons.Outlined.Phone, contentDescription = null) },
                        prefix = { Text("+91") },
                        keyboardOptions = FieldKind.Phone.keyboardOptions,
                        inputTransformation = DigitsOnly(max = 10),
                        lineLimits = TextFieldLineLimits.SingleLine,
                    )
                    OutlinedTextField(
                        state = website,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Website") },
                        placeholder = { Text("Enter website") },
                        leadingIcon = { Icon(Icons.Outlined.Language, contentDescription = null) },
                        keyboardOptions = FieldKind.Text.keyboardOptions,
                        lineLimits = TextFieldLineLimits.SingleLine,
                    )
                }
            }
            SectionCard(title = "Operating Hours") {
                KeyValueRow("Monday – Saturday", "9:00 am – 6:00 pm")
                KeyValueRow("Sunday", "Closed (Holiday)")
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
    AppScreen(
        topBar = {
            ScreenTopBar("Branch Settings", onBack = nav::back, actions = {
                IconButton(onClick = {}) { Icon(Icons.Outlined.Add, contentDescription = "Add branch") }
            })
        },
        bottomBar = { SaveBar("Add New Branch") },
    ) {
        ScreenColumn {
            Text("Active Workshops".uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            branchCfgs.forEach { b ->
                var on by rememberSaveable(b.name) { mutableStateOf(b.active) }
                SectionCard(compact = true) {
                    SwitchRow(on, { on = it }, label = b.name, description = b.address)
                    HorizontalDivider()
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconText(Icons.Outlined.Person, b.manager, Modifier.weight(1f))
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
    val search = rememberTextFieldState()
    AppScreen(
        topBar = {
            ScreenTopBar("Users & Roles", onBack = nav::back, actions = {
                IconButton(onClick = {}) { Icon(Icons.Outlined.PersonAdd, contentDescription = "Add user") }
            })
        },
        bottomBar = { SaveBar("Invite New Member") },
    ) {
        // Search stays put; below it either the scrolling directory or, full height, the empty state.
        // (EmptyState is a full-size LazyColumn: never put it inside ScreenColumn's scroll.)
        Column(Modifier.fillMaxSize()) {
            Column(Modifier.padding(start = Spacing.screen, end = Spacing.screen, top = Spacing.screen)) {
                OutlinedTextField(
                    state = search,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search members") },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    trailingIcon = if (search.text.isNotEmpty()) ({
                        IconButton(onClick = { search.clearText() }) { Icon(Icons.Outlined.Close, contentDescription = "Clear search") }
                    }) else null,
                    keyboardOptions = FieldKind.Search.keyboardOptions,
                    lineLimits = TextFieldLineLimits.SingleLine,
                )
            }
            val query = search.text.toString().trim()
            val shown = staffUsers.filter { query.isEmpty() || it.name.contains(query, ignoreCase = true) || it.email.contains(query, ignoreCase = true) }
            if (shown.isEmpty()) {
                EmptyState("No members match this search.", title = "No Members")
            } else ScreenColumn {
                Text("Staff Directory".uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                shown.forEach { u -> key(u.email) { StaffCard(u) } }
            }
        }
    }
}

@Composable
private fun StaffCard(u: StaffUser) {
    val nav = LocalModuleNav.current
    var active by rememberSaveable { mutableStateOf(u.active) }
    var confirmDeactivate by rememberSaveable { mutableStateOf(false) }
    if (confirmDeactivate) {
        ConfirmDialog(
            title = "Deactivate ${u.name}?",
            description = "They can no longer sign in. You can activate them again later.",
            confirmLabel = "Deactivate",
            destructive = true,
            onConfirm = { active = false; confirmDeactivate = false },
            onDismiss = { confirmDeactivate = false },
        )
    }
    SectionCard(
        compact = true,
        footer = {
            TextButton(onClick = { nav.open("24.4") }, contentPadding = ButtonDefaults.TextButtonWithIconContentPadding) {
                Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
                Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                Text("Edit")
            }
            if (active) {
                Button(
                    onClick = { confirmDeactivate = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                ) { Text("Deactivate") }
            } else {
                OutlinedButton(onClick = { active = true }) { Text("Activate") }
            }
        },
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            Avatar(u.name)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                Text(u.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
                Text(u.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
            StatusBadge(Statuses.recordStatus, if (active) "active" else "disabled")
        }
        Row { StatusBadge(u.role, Statuses.markerTone) }
    }
}

/* ---------- 24.4 RBAC Permissions ---------- */

private val ROLES = listOf("Service Advisor", "Branch Manager", "Technician", "Receptionist", "Accountant").map { Option(it, it) }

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
    AppScreen(topBar = { ScreenTopBar("Access Permissions", onBack = nav::back) }, bottomBar = { SaveBar("Save Permissions") }) {
        ScreenColumn {
            SectionCard {
                SelectField(ROLES, role, { role = it }, label = "Role Configuration")
            }
            Text("Permission Scopes".uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            scopes.forEach { (scope, states) ->
                SectionCard(title = scope, compact = true) {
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
    AppScreen(
        topBar = {
            ScreenTopBar("Tax Configuration", onBack = nav::back, actions = {
                IconButton(onClick = {}) { Icon(Icons.Outlined.Add, contentDescription = "Add tax rate") }
            })
        },
        bottomBar = { SaveBar("Add Tax Rate") },
    ) {
        ScreenColumn {
            SectionCard(title = "Default Tax Group") {
                SwitchRow(
                    standardGst, { standardGst = it }, label = "Standard GST (18%)",
                    description = "Combined CGST (9%) + SGST (9%) automatically applied to invoices.",
                )
            }
            Text("Defined Rates".uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            taxRates.forEach { t ->
                var on by rememberSaveable(t.name) { mutableStateOf(t.enabled) }
                SectionCard(compact = true) {
                    SwitchRow(on, { on = it }, label = "${t.name} (${t.rate})", description = t.scope)
                    HorizontalDivider()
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
    AppScreen(
        topBar = {
            ScreenTopBar("Loyalty Membership", onBack = nav::back, actions = {
                IconButton(onClick = {}) { Icon(Icons.Outlined.Add, contentDescription = "Add plan") }
            })
        },
        bottomBar = { SaveBar("Create New Plan") },
    ) {
        ScreenColumn {
            Text("Pre-Paid Packages".uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            planCfgs.forEach { p ->
                var on by rememberSaveable(p.name) { mutableStateOf(true) }
                SectionCard(compact = true) {
                    SwitchRow(on, { on = it }, label = p.name, description = p.price)
                    HorizontalDivider()
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                            StatusBadge(p.services, Statuses.markerTone)
                            StatusBadge(p.members, Statuses.markerTone)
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
    AppScreen(topBar = { ScreenTopBar("Alert Configurations", onBack = nav::back) }, bottomBar = { SaveBar("Save Preferences") }) {
        ScreenColumn {
            Text("Notification Channels".uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            alertCfgs.forEach { a ->
                SectionCard(title = a.title, description = a.subtitle, compact = true) {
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
    AppScreen(topBar = { ScreenTopBar("Integrations", onBack = nav::back) }) {
        ScreenColumn {
            Text("Connected Systems".uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            integrations.forEach { i -> key(i.name) { IntegrationCard(i) } }
        }
    }
}

@Composable
private fun IntegrationCard(i: Integration) {
    var confirmDisconnect by rememberSaveable { mutableStateOf(false) }
    if (confirmDisconnect) {
        ConfirmDialog(
            title = "Disconnect ${i.name}?",
            description = "CarVolf stops sending and receiving through it until you connect it again.",
            confirmLabel = "Disconnect",
            destructive = true,
            onConfirm = { confirmDisconnect = false },
            onDismiss = { confirmDisconnect = false },
        )
    }
    SectionCard(
        compact = true,
        footer = {
            if (i.connected) {
                Button(
                    onClick = { confirmDisconnect = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                ) { Text("Disconnect Service") }
            } else {
                OutlinedButton(onClick = {}) { Text("Connect Platform") }
            }
            IconButton(onClick = {}) { Icon(Icons.Outlined.Settings, contentDescription = "Configure ${i.name}") }
        },
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                Text(i.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
                Text(i.category, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            StatusBadge(IntegrationStatus, if (i.connected) "connected" else "not_connected")
        }
        Text(i.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
    }
}

/* ---------- 24.9 System Preferences ---------- */

@Composable
private fun SystemPreferencesScreen() {
    val nav = LocalModuleNav.current
    var twoFactor by rememberSaveable { mutableStateOf(true) }
    AppScreen(topBar = { ScreenTopBar("System Preferences", onBack = nav::back) }, bottomBar = { SaveBar("Save Preferences") }) {
        ScreenColumn(maxWidth = Widths.form) {
            SectionCard(title = "Regional & Localizations") {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.field)) {
                    PrefField("System Default Language", "English (UK - Professional)", Icons.Outlined.Language)
                    PrefField("Base Currency Format", "Indian Rupee (INR - ₹)", Icons.Outlined.CurrencyRupee)
                    PrefField("Default Date/Time Zone", "GMT +5:30 (India Standard Time)", Icons.Outlined.Schedule)
                }
            }
            SectionCard(title = "Workspace Security") {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.field)) {
                    PrefField("Automatic De-authorization Timer", "30 Minutes (Recommended)", Icons.Outlined.Shield)
                    SwitchRow(twoFactor, { twoFactor = it }, label = "Strict Two-Factor Authentication")
                }
            }
            SectionCard(title = "Defaults & Scope") {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.field)) {
                    PrefField("Default Manager Terminal Branch", "Jaipur Hub (Main Terminal)", Icons.Outlined.Place)
                    PrefField("Audit Trails Retention Period", "7 Years (Compliant)", Icons.Outlined.CalendarMonth)
                }
            }
        }
    }
}

@Composable
private fun PrefField(label: String, value: String, icon: ImageVector) {
    val state = rememberTextFieldState(value)
    OutlinedTextField(
        state = state,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        placeholder = { Text(label) },
        leadingIcon = { Icon(icon, contentDescription = null) },
        keyboardOptions = FieldKind.Text.keyboardOptions,
        lineLimits = TextFieldLineLimits.SingleLine,
    )
}
