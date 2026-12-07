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
import androidx.compose.ui.Modifier
import com.carvolf.carvolfbms.app.ghostm.GmIcons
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
import com.carvolf.carvolfbms.app.modules.Module
import com.carvolf.carvolfbms.app.modules.ScreenDef
import com.carvolf.carvolfbms.app.ui.StatusBadge
import com.carvolf.carvolfbms.app.ui.Statuses

// Design: CRM Reference / "13 — Inventory Management (Mobile)". Sample data until the inventory API exists.
val InventoryModule = Module(
    "13", "Inventory Management", GmIcons.Package,
    listOf(
        ScreenDef("13.1", "Inventory Dashboard") { InventoryDashboardScreen() },
        ScreenDef("13.2", "Spare Parts Catalog") { SparePartsCatalogScreen() },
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
        GmTopBar("Inventory", onBack = nav::back, actions = {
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

/* ---------- 13.2 Spare Parts Catalog ---------- */

private data class Part(val name: String, val brand: String, val fits: String, val price: String, val status: String, val category: String)

private val parts = listOf(
    Part("Bosch Oil Filter", "Bosch", "Honda, Hyundai", "₹650", "in_stock", "Engine"),
    Part("Brembo Front Brake Discs", "Brembo", "BMW, Audi", "₹4,200", "low_stock", "Brakes"),
    Part("Amaron Pro 12V Battery", "Amaron", "Universal", "₹4,800", "out_of_stock", "Electrical"),
)

private val partCategories = listOf("Brakes", "Engine", "Electrical")

@Composable
private fun SparePartsCatalogScreen() {
    val nav = LocalModuleNav.current
    val search = rememberTextFieldState()
    var category by rememberSaveable { mutableStateOf<String?>(null) }
    GmPage(topBar = {
        GmTopBar("Parts Catalog", onBack = nav::back, actions = {
            GmIconButton(GmIcons.SlidersHorizontal, "Sort and filter", onClick = {})
        })
    }) {
        // Search and filters stay put; below them either the scrolling list or, full height, the empty state.
        Column(Modifier.fillMaxSize()) {
            Column(Modifier.padding(start = GmSpacing.page, end = GmSpacing.page, top = GmSpacing.page), verticalArrangement = Arrangement.spacedBy(GmSpacing.md)) {
                GmSearchField(search, "Search spare parts, compatibility")
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                    GmFilterChip("All", selected = category == null, onClick = { category = null }, count = parts.size)
                    partCategories.forEach { c ->
                        GmFilterChip(c, selected = category == c, onClick = { category = c }, count = parts.count { it.category == c })
                    }
                }
            }
            val query = search.text.toString().trim()
            val shown = parts.filter {
                (category == null || it.category == category) &&
                    (query.isEmpty() || it.name.contains(query, ignoreCase = true) || it.fits.contains(query, ignoreCase = true))
            }
            if (shown.isEmpty()) {
                GmEmptyState("No parts match this search or filter.", title = "No Parts")
            } else GmPageColumn {
                GmCard(contentPadding = false) {
                    shown.forEachIndexed { i, p ->
                        if (i > 0) GmDivider()
                        val available = p.status != "out_of_stock"
                        GmListRow(
                            p.name,
                            description = "Brand: ${p.brand} · ${p.fits}",
                            meta = p.price,
                            leading = { GmIconTile(GmIcons.Wrench) },
                            titleTrailing = { StatusBadge(Statuses.stockStatus, p.status) },
                            trailing = {
                                if (available) GmIconButton(GmIcons.Plus, "Add ${p.name} to job", onClick = {}, variant = ButtonVariant.Outline)
                                else GmIconButton(GmIcons.ArrowRight, "Request ${p.name}", onClick = {})
                            },
                        )
                    }
                }
            }
        }
    }
}
