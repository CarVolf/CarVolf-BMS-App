package com.carvolf.carvolfbms.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.BusinessCenter
import androidx.compose.material.icons.outlined.CalendarMonth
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
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Upload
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carvolf.carvolfbms.ui.Cv
import com.carvolf.carvolfbms.ui.design.Avatar
import com.carvolf.carvolfbms.ui.design.Body
import com.carvolf.carvolfbms.ui.design.BottomSpace
import com.carvolf.carvolfbms.ui.design.Caption
import com.carvolf.carvolfbms.ui.design.CvCard
import com.carvolf.carvolfbms.ui.design.CvDropdown
import com.carvolf.carvolfbms.ui.design.CvIconButton
import com.carvolf.carvolfbms.ui.design.CvScreen
import com.carvolf.carvolfbms.ui.design.CvSearchBar
import com.carvolf.carvolfbms.ui.design.CvSwitch
import com.carvolf.carvolfbms.ui.design.CvTextField
import com.carvolf.carvolfbms.ui.design.GroupLabel
import com.carvolf.carvolfbms.ui.design.HairLine
import com.carvolf.carvolfbms.ui.design.NanoChip
import com.carvolf.carvolfbms.ui.design.Tone
import com.carvolf.carvolfbms.ui.design.initialsOf
import com.carvolf.carvolfbms.ui.nav.LocalNav
import com.carvolf.carvolfbms.ui.nav.Module
import com.carvolf.carvolfbms.ui.nav.ScreenDef

// Design: CRM Reference / "24 — Settings (Mobile)". Mock data mirrors the design copy.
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

/* ---------- Private building blocks ---------- */

/** The design's "Button-CVG / App" CTA: CarVolf yellow with dark label. */
@Composable
private fun BrandButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
    val c = Cv.colors
    Box(
        modifier.fillMaxWidth().height(51.dp).clip(RoundedCornerShape(12.dp)).background(c.brand)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = c.onBrand, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold, fontSize = 16.sp))
    }
}

/** Switch holding its own state. */
@Composable
private fun StatefulSwitch(initial: Boolean) {
    var on by rememberSaveable { mutableStateOf(initial) }
    CvSwitch(on) { on = it }
}

/** One cell of a switch grid: grey caption above a yellow switch. */
@Composable
private fun SwitchCell(label: String, initial: Boolean, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Caption(label, maxLines = 1)
        StatefulSwitch(initial)
    }
}

/** A row of labelled switches, equal widths (RBAC scopes, notification channels). */
@Composable
private fun SwitchGrid(labels: List<String>, states: List<Boolean>) {
    Row(Modifier.fillMaxWidth()) {
        labels.forEachIndexed { i, l -> SwitchCell(l, states[i], Modifier.weight(1f)) }
    }
}

/** Pencil + trash pair used on branch, tax and plan cards. */
@Composable
private fun EditDeleteIcons() {
    val c = Cv.colors
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Outlined.Edit, "Edit", tint = c.primary, modifier = Modifier.size(18.dp).clickable(role = Role.Button) {})
        Icon(Icons.Outlined.Delete, "Delete", tint = c.red, modifier = Modifier.size(18.dp).clickable(role = Role.Button) {})
    }
}

@Composable
private fun CardHeading(text: String, modifier: Modifier = Modifier) =
    Text(text, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Cv.colors.text, modifier = modifier)

/* ---------- 24.1 Company Profile ---------- */

@Composable
fun CompanyProfileScreen() {
    val c = Cv.colors
    CvScreen("Company Profile", spacing = 20.dp) {
        CvCard(radius = 16.dp, onClick = {}) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(
                    Modifier.size(64.dp).clip(RoundedCornerShape(12.dp)).background(c.background).border(1.dp, c.stroke, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center,
                ) { Icon(Icons.Outlined.Upload, "Upload logo", tint = c.subText, modifier = Modifier.size(24.dp)) }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Body("Company Logo", weight = FontWeight.Bold)
                    Caption("PNG or JPG. Max 2MB")
                }
            }
        }
        CvCard(radius = 16.dp, spacing = 16.dp) {
            GroupLabel("Business Details")
            CvTextField("Company Name", "Enter company name", initial = "CarVolf Auto Services Pvt. Ltd.", leadingIcon = Icons.Outlined.BusinessCenter)
            CvTextField("GST/Tax Registration Number", "Enter GSTIN", initial = "29AAFCC1024M1Z4", leadingIcon = Icons.Outlined.Description)
            CvTextField("Email Address", "Enter email address", initial = "corporate@carvolf.com", leadingIcon = Icons.Outlined.Email)
            CvTextField("Phone Number", "Enter phone number", initial = "+91 98765 43210", leadingIcon = Icons.Outlined.Phone)
            CvTextField("Website", "Enter website", initial = "www.carvolf.com", leadingIcon = Icons.Outlined.Language)
        }
        CvCard(radius = 16.dp, spacing = 16.dp) {
            GroupLabel("Operating Hours")
            HourRow("Monday - Saturday", "9:00 AM - 6:00 PM", c.subText, bold = false)
            HourRow("Sunday", "Closed (Holiday)", c.red, bold = true)
        }
        BrandButton("Save Changes")
        BottomSpace()
    }
}

@Composable
private fun HourRow(day: String, hours: String, color: androidx.compose.ui.graphics.Color, bold: Boolean) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Body(day, Modifier.weight(1f))
        Body(hours, color = color, weight = if (bold) FontWeight.Bold else null)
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
fun BranchManagementScreen() {
    val c = Cv.colors
    CvScreen("Branch Settings", trailing = { CvIconButton(Icons.Outlined.Add, "Add branch") }) {
        GroupLabel("Active Workshops")
        branchCfgs.forEach { b ->
            CvCard(radius = 16.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CardHeading(b.name, Modifier.weight(1f))
                    StatefulSwitch(b.active)
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Caption("Address")
                    Body(b.address)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.Person, null, tint = c.subText, modifier = Modifier.size(16.dp))
                        Body(b.manager)
                    }
                    EditDeleteIcons()
                }
            }
        }
        BrandButton("Add New Branch")
        BottomSpace()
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
fun UserManagementScreen() {
    val c = Cv.colors
    val nav = LocalNav.current
    CvScreen("Users & Roles", trailing = { CvIconButton(Icons.Outlined.PersonAdd, "Add user") }) {
        CvSearchBar("Search members...")
        GroupLabel("Staff Directory")
        staffUsers.forEach { u ->
            CvCard(radius = 16.dp) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Avatar(initialsOf(u.name).take(1), 40.dp)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Body(u.name, weight = FontWeight.Bold, maxLines = 1)
                        Caption(u.email, maxLines = 1)
                    }
                    StatefulSwitch(u.active)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) { NanoChip(u.role, Tone.Indigo) }
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        TextAction("Edit", c.primary) { nav.open("24.4") }
                        TextAction("Deactivate", c.red)
                    }
                }
            }
        }
        BrandButton("Invite New Member")
        BottomSpace()
    }
}

@Composable
private fun TextAction(text: String, color: androidx.compose.ui.graphics.Color, onClick: () -> Unit = {}) {
    Text(
        text, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = color,
        modifier = Modifier.clickable(role = Role.Button, onClick = onClick).padding(2.dp),
    )
}

/* ---------- 24.4 RBAC Permissions ---------- */

private val crud = listOf("Read", "Create", "Edit", "Delete")

private val scopes = listOf(
    "Dashboard Metrics" to listOf(true, false, false, false),
    "Customer Directory" to listOf(true, true, true, false),
    "Job Invoicing" to listOf(true, true, true, true),
    "Garage System Settings" to listOf(false, false, false, false),
)

@Composable
fun RbacPermissionsScreen() {
    CvScreen("Access Permissions") {
        CvCard(radius = 16.dp, spacing = 8.dp) {
            Text("Role Configuration", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = Cv.colors.subText)
            CvDropdown(null, listOf("Service Advisor", "Branch Manager", "Technician", "Receptionist", "Accountant"))
        }
        GroupLabel("Permission Scopes")
        scopes.forEach { (scope, states) ->
            CvCard(radius = 16.dp) {
                CardHeading(scope)
                HairLine()
                SwitchGrid(crud, states)
            }
        }
        BrandButton("Save Permissions")
        BottomSpace()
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
fun TaxConfigurationScreen() {
    CvScreen("Tax Configuration", trailing = { CvIconButton(Icons.Outlined.Add, "Add tax rate") }) {
        CvCard(radius = 16.dp) {
            GroupLabel("Default Tax Group")
            Row(verticalAlignment = Alignment.CenterVertically) {
                CardHeading("Standard GST (18%)", Modifier.weight(1f))
                StatefulSwitch(true)
            }
            Caption("Combined CGST (9%) + SGST (9%) automatically applied to invoices.")
        }
        GroupLabel("Defined Rates")
        taxRates.forEach { t ->
            CvCard(radius = 16.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CardHeading(t.name)
                        NanoChip(t.rate, Tone.Indigo)
                    }
                    StatefulSwitch(t.enabled)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Caption(t.scope, Modifier.weight(1f))
                    EditDeleteIcons()
                }
            }
        }
        BrandButton("Add Tax Rate")
        BottomSpace()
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
fun MembershipPlansConfigScreen() {
    val c = Cv.colors
    CvScreen("Loyalty Membership", trailing = { CvIconButton(Icons.Outlined.Add, "Add plan") }) {
        GroupLabel("Pre-Paid Packages")
        planCfgs.forEach { p ->
            CvCard(radius = 16.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        CardHeading(p.name)
                        Body(p.price, color = c.primary, weight = FontWeight.Bold)
                    }
                    StatefulSwitch(true)
                }
                HairLine()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NanoChip(p.services, Tone.Green)
                        NanoChip(p.members, Tone.Gray)
                    }
                    EditDeleteIcons()
                }
            }
        }
        BrandButton("Create New Plan")
        BottomSpace()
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
fun NotificationSettingsScreen() {
    CvScreen("Alert Configurations") {
        GroupLabel("Notification Channels")
        alertCfgs.forEach { a ->
            CvCard(radius = 16.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    CardHeading(a.title)
                    Caption(a.subtitle)
                }
                HairLine()
                SwitchGrid(channels, a.states)
            }
        }
        BrandButton("Save Preferences")
        BottomSpace()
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
fun IntegrationsScreen() {
    val c = Cv.colors
    CvScreen("Integrations") {
        GroupLabel("Connected Systems")
        integrations.forEach { i ->
            CvCard(radius = 16.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        CardHeading(i.name)
                        Caption(i.category)
                    }
                    if (i.connected) NanoChip("Connected", Tone.Green) else NanoChip("Not Connected", Tone.Gray)
                }
                Caption(i.description)
                HairLine()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) {
                        if (i.connected) TextAction("Disconnect Service", c.red) else TextAction("Connect Platform", c.primary)
                    }
                    Icon(Icons.Outlined.Settings, "Configure", tint = c.subText, modifier = Modifier.size(18.dp).clickable(role = Role.Button) {})
                }
            }
        }
        BottomSpace()
    }
}

/* ---------- 24.9 System Preferences ---------- */

@Composable
fun SystemPreferencesScreen() {
    CvScreen("System Preferences", spacing = 20.dp) {
        CvCard(radius = 16.dp, spacing = 16.dp) {
            GroupLabel("Regional & Localizations")
            PrefField("System Default Language", "English (UK - Professional)", Icons.Outlined.Language)
            PrefField("Base Currency Format", "Indian Rupee (INR - ₹)", Icons.Outlined.CurrencyRupee)
            PrefField("Default Date/Time Zone", "GMT +5:30 (India Standard Time)", Icons.Outlined.Schedule)
        }
        CvCard(radius = 16.dp, spacing = 16.dp) {
            GroupLabel("Workspace Security")
            PrefField("Automatic De-authorization Timer", "30 Minutes (Recommended)", Icons.Outlined.Shield)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Body("Strict Two-Factor Authentication", Modifier.weight(1f), weight = FontWeight.Bold)
                StatefulSwitch(true)
            }
        }
        CvCard(radius = 16.dp, spacing = 16.dp) {
            GroupLabel("Defaults & Scope")
            PrefField("Default Manager Terminal Branch", "Jaipur Hub (Main Terminal)", Icons.Outlined.Place)
            PrefField("Audit Trails Retention Period", "7 Years (Compliant)", Icons.Outlined.CalendarMonth)
        }
        BrandButton("Save Preferences")
        BottomSpace()
    }
}

@Composable
private fun PrefField(label: String, value: String, icon: ImageVector) =
    CvTextField(label, label, initial = value, leadingIcon = icon)
