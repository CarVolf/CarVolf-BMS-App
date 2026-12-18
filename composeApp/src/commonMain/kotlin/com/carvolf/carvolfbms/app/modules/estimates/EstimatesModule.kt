package com.carvolf.carvolfbms.app.modules.estimates

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.rememberTextFieldState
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
import com.carvolf.carvolfbms.app.ghostm.components.DigitsOnly
import com.carvolf.carvolfbms.app.ghostm.components.FieldKind
import com.carvolf.carvolfbms.app.ghostm.components.GmActionBar
import com.carvolf.carvolfbms.app.ghostm.components.GmAlert
import com.carvolf.carvolfbms.app.ghostm.components.GmButton
import com.carvolf.carvolfbms.app.ghostm.components.GmCard
import com.carvolf.carvolfbms.app.ghostm.components.GmDivider
import com.carvolf.carvolfbms.app.ghostm.components.GmFab
import com.carvolf.carvolfbms.app.ghostm.components.GmFormSheet
import com.carvolf.carvolfbms.app.ghostm.components.GmFieldGroup
import com.carvolf.carvolfbms.app.ghostm.components.GmIconButton
import com.carvolf.carvolfbms.app.ghostm.components.GmKeyValue
import com.carvolf.carvolfbms.app.ghostm.components.GmListRow
import com.carvolf.carvolfbms.app.ghostm.components.GmOption
import com.carvolf.carvolfbms.app.ghostm.components.GmPage
import com.carvolf.carvolfbms.app.ghostm.components.GmPageColumn
import com.carvolf.carvolfbms.app.ghostm.components.GmSearchField
import com.carvolf.carvolfbms.app.ghostm.components.GmSelectField
import com.carvolf.carvolfbms.app.ghostm.components.GmStatCard
import com.carvolf.carvolfbms.app.ghostm.components.GmStatGrid
import com.carvolf.carvolfbms.app.ghostm.components.GmTextField
import com.carvolf.carvolfbms.app.ghostm.components.GmTopBar
import com.carvolf.carvolfbms.app.ghostm.tokens.GmLayout
import com.carvolf.carvolfbms.app.ghostm.tokens.GmSpacing
import com.carvolf.carvolfbms.app.ghostm.tokens.GmType
import com.carvolf.carvolfbms.app.ghostm.tokens.Tone
import com.carvolf.carvolfbms.app.modules.LocalModuleNav
import com.carvolf.carvolfbms.app.modules.Module
import com.carvolf.carvolfbms.app.modules.ScreenDef
import com.carvolf.carvolfbms.app.ui.StatusBadge
import com.carvolf.carvolfbms.app.ui.Statuses

// Design: CRM Reference / "09 — Estimates (Mobile)". Sample data mirrors the design copy.
val EstimatesModule = Module(
    "09", "Estimates", GmIcons.FileText,
    listOf(
        ScreenDef("09.1", "Estimate Dashboard") { EstimateDashboardScreen() },
        ScreenDef("09.2", "Estimate Details") { EstimateDetailsScreen() },
        ScreenDef("09.3", "Estimate Create Form") { EstimateDashboardScreen(startCreating = true) },
    ),
)

/** A total under a divider: label on the left, the figure larger on the right. */
@Composable
private fun TotalRow(label: String, value: String) {
    val colors = GmTheme.colors
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = GmType.label, color = colors.textPrimary, modifier = Modifier.weight(1f))
        Text(value, style = GmType.h3, color = colors.textPrimary)
    }
}

/* ---------- 09.1 Estimate Dashboard ---------- */

// status: Statuses.estimateStatus keys (the design's "Sent" is the web's "sent" = Awaiting Approval; "Declined" is "rejected").
private data class Estimate(val id: String, val status: String, val customer: String, val vehicle: String, val date: String, val total: String)

private val estimates = listOf(
    Estimate("EST-2024-0189", "sent", "Anjali Gupta", "Hyundai Creta", "15 Oct 2024", "₹13,222"),
    Estimate("EST-2024-0190", "approved", "Vikram Singh", "BMW M5", "10 Oct 2024", "₹24,047"),
    Estimate("EST-2024-0191", "rejected", "Rajesh Singh", "Maruti Swift", "9 Oct 2024", "₹6,500"),
)

@Composable
private fun EstimateDashboardScreen(startCreating: Boolean = false) {
    val nav = LocalModuleNav.current
    val colors = GmTheme.colors
    val search = rememberTextFieldState()
    var creating by rememberSaveable { mutableStateOf(startCreating) }
    if (creating) EstimateFormSheet("New Estimate", "Create a new quote for customer approval", onDismiss = { creating = false })
    GmPage(floatingActionButton = { GmFab("New estimate", onClick = { creating = true }) }, topBar = {
        GmTopBar("Estimates", onBack = nav::back, subtitle = "Manage and track customer quotes")
    }) {
        GmPageColumn(fabClearance = true) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                GmSearchField(search, "Search estimates…", Modifier.weight(1f))
                GmIconButton(GmIcons.SlidersHorizontal, "Filters", onClick = {})
            }
            GmStatGrid(content = listOf(
                { m -> GmStatCard("Pending", "12", m, icon = GmIcons.Clock) },
                { m -> GmStatCard("Approved", "38", m, icon = GmIcons.CircleCheck) },
                { m -> GmStatCard("Total Value", "₹14.2L", m, icon = GmIcons.IndianRupee) },
            ))
            val query = search.text.toString().trim()
            val shown = estimates.filter {
                query.isEmpty() || it.id.contains(query, ignoreCase = true) || it.customer.contains(query, ignoreCase = true)
            }
            GmCard(title = "All Estimates", contentPadding = false) {
                if (shown.isEmpty()) {
                    Text("No estimates match this search.", style = GmType.body, color = colors.textMuted,
                        modifier = Modifier.padding(horizontal = GmSpacing.rowHorizontal, vertical = GmSpacing.rowVertical))
                }
                shown.forEachIndexed { i, e ->
                    if (i > 0) GmDivider()
                    GmListRow(
                        e.id,
                        titleStyle = GmType.code,
                        description = e.customer,
                        meta = "${e.vehicle} · ${e.date}",
                        titleTrailing = { StatusBadge(Statuses.estimateStatus, e.status) },
                        trailing = { Text(e.total, style = GmType.numeric, color = colors.textPrimary) },
                        showChevron = true,
                        onClick = { nav.open("09.2") },
                    )
                }
            }
        }
    }
}

/* ---------- 09.2 Estimate Details ---------- */

private data class LineItem(val name: String, val kind: String, val amount: String)

private val lineItems = listOf(
    LineItem("Periodic Service Labour", "Labour", "₹2,400"),
    LineItem("Front Brake Pads Set (OEM)", "Parts", "₹3,200"),
    LineItem("Engine Oil 5W-30 (Fully Synth)", "Parts", "₹2,800"),
)

@Composable
private fun EstimateDetailsScreen() {
    val nav = LocalModuleNav.current
    val colors = GmTheme.colors
    var editing by rememberSaveable { mutableStateOf(false) }
    if (editing) EstimateFormSheet("Edit Estimate", "EST-2024-0189 · Hyundai Creta", onDismiss = { editing = false })
    GmPage(
        topBar = { GmTopBar("EST-2024-0189", onBack = nav::back, subtitle = "Hyundai Creta · Anjali Gupta", monoTitle = true) },
        bottomBar = {
            GmActionBar {
                GmButton("Edit Estimate", onClick = { editing = true }, variant = ButtonVariant.Outline, size = ButtonSize.Large, modifier = Modifier.weight(1f))
                GmButton("Convert to WO", onClick = { nav.open("10.2") }, size = ButtonSize.Large, modifier = Modifier.weight(1f))
            }
        },
    ) {
        GmPageColumn {
            GmAlert("Sent on 15 Oct 2024 at 11:20 am.", tone = Tone.Warning, title = "Awaiting Customer Approval")
            GmCard(title = "Customer & Vehicle") {
                GmKeyValue("Owner", "Anjali Gupta")
                GmKeyValue("Phone", "+91 98765 43210")
                GmKeyValue("Model", "Hyundai Creta 1.5")
                GmKeyValue("Reg. No.", "MH-12-CD-5678", mono = true)
            }
            GmCard(title = "Estimate Line Items", contentPadding = false) {
                lineItems.forEachIndexed { i, item ->
                    if (i > 0) GmDivider()
                    GmListRow(item.name, description = item.kind, trailing = { Text(item.amount, style = GmType.numeric, color = colors.textPrimary) })
                }
            }
            GmCard(title = "Cost Summary") {
                GmKeyValue("Labour Subtotal", "₹4,200", numeric = true)
                GmKeyValue("Parts Subtotal", "₹8,250", numeric = true)
                GmKeyValue("Discount (10%)", "−₹1,245", numeric = true)
                GmKeyValue("GST (18%)", "₹2,017", numeric = true)
                GmDivider()
                TotalRow("Grand Total", "₹13,222")
            }
        }
    }
}

/* ---------- 09.3 Estimate Create Form ---------- */

private val CUSTOMERS = listOf("Anjali Gupta (+91 98765 43210)", "Vikram Singh (+91 98110 22345)", "Rajesh Singh (+91 99870 33421)").map { GmOption(it, it) }
private val VEHICLES = listOf("Hyundai Creta (MH-12-CD-5678)", "Maruti Swift (MH-02-AB-1234)").map { GmOption(it, it) }

@Composable
private fun EstimateFormSheet(title: String, subtitle: String, onDismiss: () -> Unit) {
    val itemName = rememberTextFieldState("Brake Pad Replacement")
    val rate = rememberTextFieldState("3200")
    val quantity = rememberTextFieldState("1")
    val notes = rememberTextFieldState()
    val discount = rememberTextFieldState("10")
    var customer by rememberSaveable { mutableStateOf<String?>(CUSTOMERS.first().value) }
    var vehicle by rememberSaveable { mutableStateOf<String?>(VEHICLES.first().value) }
    GmFormSheet(
        title,
        onDismiss = onDismiss,
        subtitle = subtitle,
        actions = {
            GmButton("Save Draft", onClick = onDismiss, variant = ButtonVariant.Outline, size = ButtonSize.Large, modifier = Modifier.weight(1f))
            GmButton("Send to Customer", onClick = onDismiss, size = ButtonSize.Large, modifier = Modifier.weight(1f))
        },
    ) {
        GmPageColumn(maxWidth = GmLayout.formMaxWidth) {
            GmFieldGroup {
                GmSelectField(CUSTOMERS, customer, { customer = it }, label = "Customer", required = true)
                GmSelectField(VEHICLES, vehicle, { vehicle = it }, label = "Vehicle", required = true)
            }
            GmCard(title = "Add Service / Part") {
                GmFieldGroup {
                    GmTextField(itemName, "Item Name", placeholder = "Service or part")
                    Row(horizontalArrangement = Arrangement.spacedBy(GmSpacing.md)) {
                        GmTextField(rate, "Rate", kind = FieldKind.Number, prefix = "₹", inputTransformation = DigitsOnly(),
                            modifier = Modifier.weight(1f))
                        GmTextField(quantity, "Qty / Hours", kind = FieldKind.Number, inputTransformation = DigitsOnly(max = 3),
                            modifier = Modifier.weight(1f))
                    }
                }
                GmButton("Add Item to List", onClick = {}, variant = ButtonVariant.Outline, leadingIcon = GmIcons.Plus, fullWidth = true)
            }
            GmTextField(notes, "Customer Notes", placeholder = "Brake pads feel worn down, please check front rotor discs too…", lines = 4)
            GmCard {
                GmTextField(discount, "Apply Discount", kind = FieldKind.Number, suffix = "%", inputTransformation = DigitsOnly(max = 2))
                GmDivider()
                TotalRow("Total Preview", "₹13,222")
            }
        }
    }
}
