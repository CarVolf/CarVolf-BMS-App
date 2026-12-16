package com.carvolf.carvolfbms.app.modules.estimates

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CurrencyRupee
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.BottomAppBar
import com.carvolf.carvolfbms.app.design.components.ButtonWithIconPadding
import com.carvolf.carvolfbms.app.design.components.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import com.carvolf.carvolfbms.app.design.components.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.carvolf.carvolfbms.app.design.components.AppScreen
import com.carvolf.carvolfbms.app.design.components.DigitsOnly
import com.carvolf.carvolfbms.app.design.components.FieldKind
import com.carvolf.carvolfbms.app.design.components.InlineAlert
import com.carvolf.carvolfbms.app.design.components.KeyValueRow
import com.carvolf.carvolfbms.app.design.components.Option
import com.carvolf.carvolfbms.app.design.components.ScreenColumn
import com.carvolf.carvolfbms.app.design.components.ScreenTopBar
import com.carvolf.carvolfbms.app.design.components.SectionCard
import com.carvolf.carvolfbms.app.design.components.SelectField
import com.carvolf.carvolfbms.app.design.components.StatCard
import com.carvolf.carvolfbms.app.design.components.StatGrid
import com.carvolf.carvolfbms.app.design.theme.Spacing
import com.carvolf.carvolfbms.app.design.theme.Tone
import com.carvolf.carvolfbms.app.design.theme.Widths
import com.carvolf.carvolfbms.app.design.theme.mono
import com.carvolf.carvolfbms.app.design.theme.tabular
import com.carvolf.carvolfbms.app.modules.LocalModuleNav
import com.carvolf.carvolfbms.app.modules.Module
import com.carvolf.carvolfbms.app.modules.ScreenDef
import com.carvolf.carvolfbms.app.ui.StatusBadge
import com.carvolf.carvolfbms.app.ui.Statuses

// Design: CRM Reference / "09 — Estimates (Mobile)". Sample data mirrors the design copy.
val EstimatesModule = Module(
    "09", "Estimates", Icons.Outlined.Description,
    listOf(
        ScreenDef("09.1", "Estimate Dashboard") { EstimateDashboardScreen() },
        ScreenDef("09.2", "Estimate Details") { EstimateDetailsScreen() },
        ScreenDef("09.3", "Estimate Create Form") { EstimateCreateScreen() },
    ),
)

/** A total under a divider: label on the left, the figure larger on the right. */
@Composable
private fun TotalRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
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
private fun EstimateDashboardScreen() {
    val nav = LocalModuleNav.current
    val search = rememberTextFieldState()
    AppScreen(floatingActionButton = {
        FloatingActionButton(onClick = { nav.open("09.3") }) { Icon(Icons.Outlined.Add, contentDescription = "New estimate") }
    }, topBar = {
        ScreenTopBar("Estimates", onBack = nav::back, subtitle = "Manage and track customer quotes")
    }) {
        ScreenColumn(fabClearance = true) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                val searchHint = "Search estimates…"
                OutlinedTextField(
                    state = search,
                    modifier = Modifier.weight(1f).semantics { contentDescription = searchHint },
                    placeholder = { Text(searchHint) },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    trailingIcon = if (search.text.isNotEmpty()) ({
                        IconButton(onClick = { search.clearText() }) { Icon(Icons.Outlined.Close, contentDescription = "Clear search") }
                    }) else null,
                    keyboardOptions = FieldKind.Search.keyboardOptions,
                    lineLimits = TextFieldLineLimits.SingleLine,
                )
                IconButton(onClick = {}) { Icon(Icons.Outlined.Tune, contentDescription = "Filters") }
            }
            StatGrid(content = listOf(
                { m -> StatCard("Pending", "12", m, icon = Icons.Outlined.Schedule) },
                { m -> StatCard("Approved", "38", m, icon = Icons.Outlined.CheckCircle) },
                { m -> StatCard("Total Value", "₹14.2L", m, icon = Icons.Outlined.CurrencyRupee) },
            ))
            val query = search.text.toString().trim()
            val shown = estimates.filter {
                query.isEmpty() || it.id.contains(query, ignoreCase = true) || it.customer.contains(query, ignoreCase = true)
            }
            SectionCard(title = "All Estimates", contentPadding = false) {
                if (shown.isEmpty()) {
                    Text("No estimates match this search.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.sm))
                }
                shown.forEachIndexed { i, e ->
                    if (i > 0) HorizontalDivider()
                    ListItem(
                        headlineContent = {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                                Text(e.id, style = MaterialTheme.typography.bodyLarge.mono(), maxLines = 1, modifier = Modifier.weight(1f))
                                StatusBadge(Statuses.estimateStatus, e.status)
                            }
                        },
                        supportingContent = {
                            Column {
                                Text(e.customer, maxLines = 1)
                                Text("${e.vehicle} · ${e.date}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                            }
                        },
                        trailingContent = {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                                Text(e.total, style = MaterialTheme.typography.bodyMedium.tabular(), color = MaterialTheme.colorScheme.onSurface)
                                Icon(Icons.Outlined.ChevronRight, contentDescription = null)
                            }
                        },
                        modifier = Modifier.clickable { nav.open("09.2") },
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
    AppScreen(
        topBar = { ScreenTopBar("EST-2024-0189", onBack = nav::back, subtitle = "Hyundai Creta · Anjali Gupta", monoTitle = true) },
        bottomBar = {
            BottomAppBar {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(onClick = { nav.open("09.3") }, modifier = Modifier.weight(1f)) { Text("Edit Estimate") }
                    Button(onClick = { nav.open("10.2") }, modifier = Modifier.weight(1f)) { Text("Convert to WO") }
                }
            }
        },
    ) {
        ScreenColumn {
            InlineAlert("Sent on 15 Oct 2024 at 11:20 am.", tone = Tone.Warning, title = "Awaiting Customer Approval")
            SectionCard(title = "Customer & Vehicle") {
                KeyValueRow("Owner", "Anjali Gupta")
                KeyValueRow("Phone", "+91 98765 43210")
                KeyValueRow("Model", "Hyundai Creta 1.5")
                KeyValueRow("Reg. No.", "MH-12-CD-5678", mono = true)
            }
            SectionCard(title = "Estimate Line Items", contentPadding = false) {
                lineItems.forEachIndexed { i, item ->
                    if (i > 0) HorizontalDivider()
                    ListItem(
                        headlineContent = { Text(item.name, maxLines = 1) },
                        supportingContent = { Text(item.kind, maxLines = 1) },
                        trailingContent = { Text(item.amount, style = MaterialTheme.typography.bodyMedium.tabular(), color = MaterialTheme.colorScheme.onSurface) },
                    )
                }
            }
            SectionCard(title = "Cost Summary") {
                KeyValueRow("Labour Subtotal", "₹4,200", numeric = true)
                KeyValueRow("Parts Subtotal", "₹8,250", numeric = true)
                KeyValueRow("Discount (10%)", "−₹1,245", numeric = true)
                KeyValueRow("GST (18%)", "₹2,017", numeric = true)
                HorizontalDivider()
                TotalRow("Grand Total", "₹13,222")
            }
        }
    }
}

/* ---------- 09.3 Estimate Create Form ---------- */

private val CUSTOMERS = listOf("Anjali Gupta (+91 98765 43210)", "Vikram Singh (+91 98110 22345)", "Rajesh Singh (+91 99870 33421)").map { Option(it, it) }
private val VEHICLES = listOf("Hyundai Creta (MH-12-CD-5678)", "Maruti Swift (MH-02-AB-1234)").map { Option(it, it) }

@Composable
private fun EstimateCreateScreen() {
    val nav = LocalModuleNav.current
    val itemName = rememberTextFieldState("Brake Pad Replacement")
    val rate = rememberTextFieldState("3200")
    val quantity = rememberTextFieldState("1")
    val notes = rememberTextFieldState()
    val discount = rememberTextFieldState("10")
    var customer by rememberSaveable { mutableStateOf<String?>(CUSTOMERS.first().value) }
    var vehicle by rememberSaveable { mutableStateOf<String?>(VEHICLES.first().value) }
    AppScreen(
        topBar = { ScreenTopBar("New Estimate", onBack = nav::back, subtitle = "Create a new quote for customer approval") },
        bottomBar = {
            BottomAppBar {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(onClick = nav::back, modifier = Modifier.weight(1f)) { Text("Save Draft") }
                    Button(onClick = nav::back, modifier = Modifier.weight(1f)) { Text("Send to Customer") }
                }
            }
        },
    ) {
        ScreenColumn(maxWidth = Widths.form) {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.field)) {
                SelectField(CUSTOMERS, customer, { customer = it }, label = "Customer", required = true)
                SelectField(VEHICLES, vehicle, { vehicle = it }, label = "Vehicle", required = true)
            }
            SectionCard(title = "Add Service / Part") {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.field)) {
                    OutlinedTextField(
                        state = itemName,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Item Name") },
                        placeholder = { Text("Service or part") },
                        keyboardOptions = FieldKind.Text.keyboardOptions,
                        lineLimits = TextFieldLineLimits.SingleLine,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                        OutlinedTextField(
                            state = rate,
                            modifier = Modifier.weight(1f),
                            label = { Text("Rate") },
                            prefix = { Text("₹") },
                            keyboardOptions = FieldKind.Number.keyboardOptions,
                            inputTransformation = DigitsOnly(),
                            lineLimits = TextFieldLineLimits.SingleLine,
                        )
                        OutlinedTextField(
                            state = quantity,
                            modifier = Modifier.weight(1f),
                            label = { Text("Qty / Hours") },
                            keyboardOptions = FieldKind.Number.keyboardOptions,
                            inputTransformation = DigitsOnly(max = 3),
                            lineLimits = TextFieldLineLimits.SingleLine,
                        )
                    }
                }
                OutlinedButton(onClick = {}, modifier = Modifier.fillMaxWidth(), contentPadding = ButtonWithIconPadding) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
                    Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                    Text("Add Item to List")
                }
            }
            OutlinedTextField(
                state = notes,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Customer Notes") },
                placeholder = { Text("Brake pads feel worn down, please check front rotor discs too…") },
                keyboardOptions = FieldKind.Text.keyboardOptions,
                lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 4),
            )
            SectionCard {
                OutlinedTextField(
                    state = discount,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Apply Discount") },
                    suffix = { Text("%") },
                    keyboardOptions = FieldKind.Number.keyboardOptions,
                    inputTransformation = DigitsOnly(max = 2),
                    lineLimits = TextFieldLineLimits.SingleLine,
                )
                HorizontalDivider()
                TotalRow("Total Preview", "₹13,222")
            }
        }
    }
}
