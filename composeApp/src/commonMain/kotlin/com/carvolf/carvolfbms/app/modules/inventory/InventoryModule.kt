package com.carvolf.carvolfbms.app.modules.inventory

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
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
import com.carvolf.carvolfbms.app.ghostm.components.GmOption
import com.carvolf.carvolfbms.app.ghostm.components.GmSelectField
import com.carvolf.carvolfbms.app.ghostm.components.GmMenuItem
import com.carvolf.carvolfbms.app.ghostm.components.GmOverflowMenu
import com.carvolf.carvolfbms.app.ghostm.GmTheme
import com.carvolf.carvolfbms.app.ghostm.components.ButtonSize
import com.carvolf.carvolfbms.app.ghostm.components.ButtonVariant
import com.carvolf.carvolfbms.app.ghostm.components.GmButton
import com.carvolf.carvolfbms.app.ghostm.components.GmCard
import com.carvolf.carvolfbms.app.ghostm.components.GmDivider
import com.carvolf.carvolfbms.app.ghostm.components.GmEmptyState
import com.carvolf.carvolfbms.app.ghostm.components.GmFilterChip
import com.carvolf.carvolfbms.app.ghostm.components.GmIconButton
import com.carvolf.carvolfbms.app.ghostm.components.GmIconTile
import com.carvolf.carvolfbms.app.ghostm.components.GmListRow
import com.carvolf.carvolfbms.app.ghostm.components.GmPage
import com.carvolf.carvolfbms.app.ghostm.components.GmPageColumn
import com.carvolf.carvolfbms.app.ghostm.components.GmSearchField
import com.carvolf.carvolfbms.app.ghostm.components.GmStatCard
import com.carvolf.carvolfbms.app.ghostm.components.GmStatGrid
import com.carvolf.carvolfbms.app.ghostm.components.GmTopBar
import com.carvolf.carvolfbms.app.ghostm.tokens.GmSpacing
import com.carvolf.carvolfbms.app.ghostm.tokens.GmType
import com.carvolf.carvolfbms.app.ghostm.tokens.Tone
import com.carvolf.carvolfbms.app.modules.LocalModuleNav
import com.carvolf.carvolfbms.app.modules.backAction
import com.carvolf.carvolfbms.app.modules.Module
import com.carvolf.carvolfbms.app.modules.ScreenDef
import com.carvolf.carvolfbms.app.ui.StatusBadge
import com.carvolf.carvolfbms.app.ui.Statuses

// Design: 13.1 from CRM Reference / "13 — Inventory Management (Mobile)"; 13.2 is the web's Parts Catalogue
// (/inventory/parts) on a phone, its table as rows. Sample data until the inventory API exists.
val InventoryModule = Module(
    "13", "Inventory Management", GmIcons.Package,
    listOf(
        ScreenDef("13.1", "Inventory Dashboard") { InventoryDashboardScreen() },
        ScreenDef("13.2", "Parts Catalogue") { SparePartsCatalogScreen() },
    ),
)

/* ---------- 13.1 Inventory Dashboard ---------- */

private data class StockItem(val name: String, val sku: String, val fits: String, val qty: String, val price: String, val status: String, val category: String)

private val stock = listOf(
    StockItem("Brake Pads Set (Front)", "CVG-BP-HND012", "Honda City", "Qty: 45 units (Min: 10)", "₹2,450", "in_stock", "Brakes"),
    StockItem("Shell Helix Ultra Engine Oil 4L", "CVG-EO-SHL004", "Universal", "Qty: 3 units (Min: 8)", "₹3,850", "low_stock", "Oils"),
    StockItem("Spark Plug NGK", "CVG-SP-NGK098", "Swift/Dzire", "Qty: 112 units (Min: 50)", "₹450", "in_stock", "Engine"),
)

private val stockCategories = listOf("Engine", "Brakes", "Oils")

@Composable
private fun InventoryDashboardScreen() {
    val nav = LocalModuleNav.current
    val colors = GmTheme.colors
    val search = rememberTextFieldState()
    var category by rememberSaveable { mutableStateOf<String?>(null) }
    GmPage(topBar = {
        GmTopBar("Inventory", onBack = nav.backAction, actions = {
            GmIconButton(GmIcons.Bell, "Notifications", onClick = {})
            GmIconButton(GmIcons.Plus, "Add part", onClick = { nav.open("13.2") })
        })
    }) {
        GmPageColumn {
            GmSearchField(search, "Search stock, parts, SKUs")
            GmStatGrid(content = listOf(
                { m -> GmStatCard("Total SKUs", "1,240", m, hint = "+4% this mo", hintTone = Tone.Success) },
                { m -> GmStatCard("Low Stock", "14 Items", m, hint = "Action required", hintIsError = true) },
                { m -> GmStatCard("Pending POs", "3 Orders", m, hint = "Awaiting sign", hintTone = Tone.Warning) },
            ))
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                GmFilterChip("All Parts", selected = category == null, onClick = { category = null }, count = stock.size)
                stockCategories.forEach { c ->
                    GmFilterChip(c, selected = category == c, onClick = { category = c }, count = stock.count { it.category == c })
                }
            }
            val query = search.text.toString().trim()
            val shown = stock.filter {
                (category == null || it.category == category) &&
                    (query.isEmpty() || it.name.contains(query, ignoreCase = true) || it.sku.contains(query, ignoreCase = true))
            }
            GmCard(
                title = "Current Stock Alert Levels",
                contentPadding = false,
                headerAction = { GmButton("Catalog", onClick = { nav.open("13.2") }, variant = ButtonVariant.Ghost, size = ButtonSize.Small) },
            ) {
                // Inline message, not GmEmptyState: the summary above scrolls with the page.
                if (shown.isEmpty()) {
                    Text(
                        "No stock alerts in this category.", style = GmType.body, color = colors.textMuted,
                        modifier = Modifier.padding(horizontal = GmSpacing.rowHorizontal, vertical = GmSpacing.rowVertical),
                    )
                }
                shown.forEachIndexed { i, item ->
                    if (i > 0) GmDivider()
                    GmListRow(
                        item.name,
                        description = "SKU: ${item.sku} · ${item.fits}",
                        meta = item.qty,
                        titleTrailing = { StatusBadge(Statuses.stockStatus, item.status) },
                        trailing = { Text(item.price, style = GmType.numeric, color = colors.textPrimary) },
                        onClick = { nav.open("13.2") },
                    )
                }
            }
        }
    }
}

/* ---------- 13.2 Parts Catalogue, as the web's /inventory/parts ---------- */

private data class Part(
    val name: String,
    val fits: String,
    val category: String?,
    val brand: String?,
    val number: String,
    val price: String,
    val available: String,
    val status: String,
)

private val parts = listOf(
    Part("Bosch Oil Filter", "Fits Honda City, Hyundai Creta +3", "Filters", "Bosch", "0 986 AF0 051", "₹650", "24 pcs", "in_stock"),
    Part("Brembo Front Brake Discs", "Fits BMW 3 Series, Audi A4", "Brakes", "Brembo", "09.C394.13", "₹4,200", "2 pcs", "low_stock"),
    Part("Shell Helix Ultra 5W-40 4L", "Universal", "Oils", "Shell", "550040755", "₹3,850", "3 cans", "low_stock"),
    Part("Amaron Pro 12V Battery", "No models linked", "Electrical", "Amaron", "AAM-PR-00042", "₹4,800", "0 pcs", "out_of_stock"),
    Part("NGK Spark Plug", "Fits Maruti Swift, Dzire", "Engine", null, "BKR6E-11", "₹450", "112 pcs", "in_stock"),
)

private val STOCK = listOf(null to "Stock: All", "in_stock" to "In Stock", "low_stock" to "Low Stock", "out_of_stock" to "Out of Stock")

@Composable
private fun SparePartsCatalogScreen() {
    val nav = LocalModuleNav.current
    val colors = GmTheme.colors
    val search = rememberTextFieldState()
    var stock by rememberSaveable { mutableStateOf<String?>(null) }
    var category by rememberSaveable { mutableStateOf<String?>(null) }
    val categories = parts.mapNotNull { it.category }.distinct().sorted()
    GmPage(topBar = {
        GmTopBar("Parts Catalogue", subtitle = "Stock shown for Mumbai Workshop.", onBack = nav.backAction, actions = {
            // The web's one primary action; its outline ones go in the overflow on a phone.
            GmButton("Add Part", onClick = {}, size = ButtonSize.Small, leadingIcon = GmIcons.Plus)
            GmOverflowMenu("More inventory actions") { close ->
                GmMenuItem("Adjust Stock", onClick = close, leadingIcon = GmIcons.SlidersHorizontal)
                GmMenuItem("Import from CarVolf", onClick = close, leadingIcon = GmIcons.Download)
                GmMenuItem("Export CSV", onClick = close, leadingIcon = GmIcons.Download)
            }
        })
    }) {
        // Search and filters stay put; below them either the scrolling list or, full height, the empty state.
        Column(Modifier.fillMaxSize()) {
            Column(Modifier.padding(start = GmSpacing.page, end = GmSpacing.page, top = GmSpacing.page), verticalArrangement = Arrangement.spacedBy(GmSpacing.md)) {
                GmSearchField(search, "Name, part number or brand")
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                    STOCK.forEach { (key, label) ->
                        GmFilterChip(label, selected = stock == key, onClick = { stock = key }, count = key?.let { k -> parts.count { it.status == k } })
                    }
                }
                GmSelectField(
                    listOf(GmOption<String?>(null, "Category: All")) + categories.map { GmOption<String?>(it, it) },
                    category,
                    { category = it },
                    label = null,
                )
            }
            val query = search.text.toString().trim()
            val shown = parts.filter {
                (stock == null || it.status == stock) && (category == null || it.category == category) &&
                    (query.isEmpty() || listOfNotNull(it.name, it.number, it.brand).any { f -> f.contains(query, ignoreCase = true) })
            }
            if (shown.isEmpty()) {
                GmEmptyState("Try another name, part number or brand, or clear a filter.", title = "No parts match these filters", icon = GmIcons.Package)
            } else GmPageColumn {
                GmCard(contentPadding = false) {
                    shown.forEachIndexed { i, p ->
                        if (i > 0) GmDivider()
                        GmListRow(
                            p.name,
                            description = "${p.fits} · ${p.category ?: "—"} · ${p.brand ?: "—"}",
                            meta = p.number,
                            titleTrailing = { StatusBadge(Statuses.stockStatus, p.status) },
                            trailing = {
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(p.price, style = GmType.numeric, color = colors.textPrimary)
                                    Text(p.available, style = GmType.bodySmall, color = colors.textMuted)
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}
