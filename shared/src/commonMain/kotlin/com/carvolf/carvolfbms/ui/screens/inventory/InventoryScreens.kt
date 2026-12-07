package com.carvolf.carvolfbms.ui.screens.inventory

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Tune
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carvolf.carvolfbms.ui.Cv
import com.carvolf.carvolfbms.ui.design.Body
import com.carvolf.carvolfbms.ui.design.Caption
import com.carvolf.carvolfbms.ui.design.CvCard
import com.carvolf.carvolfbms.ui.design.CvIconButton
import com.carvolf.carvolfbms.ui.design.CvScreen
import com.carvolf.carvolfbms.ui.design.CvSearchBar
import com.carvolf.carvolfbms.ui.design.NanoChip
import com.carvolf.carvolfbms.ui.design.SectionTitle
import com.carvolf.carvolfbms.ui.design.Tone
import com.carvolf.carvolfbms.ui.design.color
import com.carvolf.carvolfbms.ui.design.rememberFilter
import com.carvolf.carvolfbms.ui.nav.LocalNav
import com.carvolf.carvolfbms.ui.nav.Module
import com.carvolf.carvolfbms.ui.nav.ScreenDef

// Design: CRM Reference / "13 — Inventory Management (Mobile)". Mock data mirrors the design copy.
val InventoryModule = Module(
    "13", "Inventory Management", Icons.Outlined.Inventory2,
    listOf(
        ScreenDef("13.1", "Inventory Dashboard") { InventoryDashboardScreen() },
        ScreenDef("13.2", "Spare Parts Catalog") { SparePartsCatalogScreen() },
    ),
)

private enum class StockStatus(val label: String, val tone: Tone) {
    InStock("In Stock", Tone.Green), Low("Low Stock", Tone.Red), Out("Out of Stock", Tone.Red)
}

/* ---------- 13.1 Inventory Dashboard ---------- */

private data class StockItem(val name: String, val sku: String, val fits: String, val qty: String, val price: String, val status: StockStatus, val category: Int)

// category: 1 = Engine, 2 = Brakes, 3 = Oils (matches the filter chip order after "All Parts").
private val stock = listOf(
    StockItem("Brake Pads Set (Front)", "CVG-BP-HND012", "Honda City", "Qty: 45 units (Min: 10)", "₹2,450", StockStatus.InStock, 2),
    StockItem("Shell Helix Ultra Engine Oil 4L", "CVG-EO-SHL004", "Universal", "Qty: 3 units (Min: 8)", "₹3,850", StockStatus.Low, 3),
    StockItem("Spark Plug NGK", "CVG-SP-NGK098", "Swift/Dzire", "Qty: 112 units (Min: 50)", "₹450", StockStatus.InStock, 1),
)

@Composable
fun InventoryDashboardScreen() {
    val nav = LocalNav.current
    Box(Modifier.fillMaxSize()) {
        CvScreen("Inventory", trailing = { CvIconButton(Icons.Outlined.Notifications, "Notifications") }, spacing = 20.dp) {
            CvSearchBar("Search stock, parts, SKUs...")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SummaryTile("Total SKUs", "1,240", "+4% this mo", null, Tone.Green, Modifier.weight(1f))
                SummaryTile("Low Stock", "14 Items", "Action required", Tone.Red, Tone.Red, Modifier.weight(1f))
                SummaryTile("Pending POs", "3 Orders", "Awaiting sign", Tone.Orange, Tone.Orange, Modifier.weight(1f))
            }
            val tab = rememberFilter(listOf("All Parts", "Engine", "Brakes", "Oils"))
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionTitle("Current Stock Alert levels", "Catalog") { nav.open("13.2") }
                val shown = if (tab == 0) stock else stock.filter { it.category == tab }
                if (shown.isEmpty()) Caption("No stock alerts in this category.")
                shown.forEach { item -> StockCard(item) { nav.open("13.2") } }
            }
            // Clear the floating add button.
            Box(Modifier.size(64.dp))
        }
        Box(
            Modifier.align(Alignment.BottomEnd).navigationBarsPadding().padding(24.dp).size(52.dp)
                .shadow(8.dp, CircleShape).clip(CircleShape).background(Cv.colors.primary)
                .clickable(role = Role.Button, onClickLabel = "Add part") { nav.open("13.2") },
            contentAlignment = Alignment.Center,
        ) { Icon(Icons.Outlined.Add, "Add part", tint = Cv.colors.onPrimary, modifier = Modifier.size(24.dp)) }
    }
}

/** Summary card: grey label, large value (coloured when [valueTone] is set), coloured note. */
@Composable
private fun SummaryTile(label: String, value: String, note: String, valueTone: Tone?, noteTone: Tone, modifier: Modifier = Modifier) {
    val c = Cv.colors
    CvCard(modifier, spacing = 4.dp, padding = 12.dp) {
        Caption(label, maxLines = 1)
        Text(
            value, style = MaterialTheme.typography.titleMedium.copy(fontSize = 19.sp),
            color = valueTone?.color() ?: c.text, maxLines = 1,
        )
        Text(note, style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp), color = noteTone.color(), maxLines = 1)
    }
}

@Composable
private fun StockCard(item: StockItem, onClick: () -> Unit) {
    val c = Cv.colors
    CvCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Body(item.name, weight = FontWeight.SemiBold, maxLines = 1)
                Caption("SKU: ${item.sku} • ${item.fits}", maxLines = 1)
            }
            NanoChip(item.status.label, item.status.tone)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Caption(item.qty, Modifier.weight(1f))
            Text(item.price, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = c.primary)
        }
    }
}

/* ---------- 13.2 Spare Parts Catalog ---------- */

private data class Part(val name: String, val brand: String, val fits: String, val price: String, val status: StockStatus, val category: Int)

// category: 1 = Brakes, 2 = Engine, 3 = Electrical (filter pill order after "Filters").
private val parts = listOf(
    Part("Bosch Oil Filter", "Bosch", "Honda, Hyundai", "₹650", StockStatus.InStock, 2),
    Part("Brembo Front Brake Discs", "Brembo", "BMW, Audi", "₹4,200", StockStatus.Low, 1),
    Part("Amaron Pro 12V Battery", "Amaron", "Universal", "₹4,800", StockStatus.Out, 3),
)

@Composable
fun SparePartsCatalogScreen() {
    CvScreen("Parts Catalog", trailing = { CvIconButton(Icons.Outlined.Tune, "Sort and filter") }, spacing = 20.dp) {
        CvSearchBar("Search spare parts, compatibility...")
        var category by rememberSaveable { mutableStateOf(0) }
        CatalogFilters(listOf("Brakes", "Engine", "Electrical"), category) { category = it }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            val shown = if (category == 0) parts else parts.filter { it.category == category }
            shown.forEach { PartCard(it) }
        }
    }
}

/**
 * Design's catalog filter row: a dark "Filters" pill (clears the selection) followed by category pills.
 * [selected] is 0 for none, otherwise the 1-based index into [options].
 */
@Composable
private fun CatalogFilters(options: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    val c = Cv.colors
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            Modifier.clip(CircleShape).background(c.text).clickable(role = Role.Button) { onSelect(0) }
                .padding(horizontal = 14.dp, vertical = 8.dp),
        ) { Text("Filters", style = MaterialTheme.typography.labelLarge, color = c.surface) }
        options.forEachIndexed { i, label ->
            val on = selected == i + 1
            Box(
                Modifier.clip(CircleShape).background(if (on) c.primary else c.surface)
                    .then(if (on) Modifier else Modifier.border(1.dp, c.stroke, CircleShape))
                    .clickable(role = Role.Tab) { onSelect(if (on) 0 else i + 1) }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            ) { Text(label, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium), color = if (on) c.onPrimary else c.text) }
        }
    }
}

@Composable
private fun PartCard(p: Part) {
    val c = Cv.colors
    val available = p.status != StockStatus.Out
    CvCard(padding = 12.dp) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                Modifier.size(72.dp).clip(RoundedCornerShape(8.dp)).background(c.background),
                contentAlignment = Alignment.Center,
            ) { Icon(Icons.Outlined.Build, null, tint = c.subText, modifier = Modifier.size(28.dp)) }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Body(p.name, weight = FontWeight.SemiBold, maxLines = 1)
                Caption("Brand: ${p.brand} • ${p.fits}", maxLines = 1)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(p.price, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = c.primary)
                    NanoChip(p.status.label, if (p.status == StockStatus.Low) Tone.Orange else p.status.tone)
                }
            }
            Box(
                Modifier.size(32.dp).clip(RoundedCornerShape(8.dp)).background(if (available) c.primary else c.stroke)
                    .clickable(role = Role.Button, onClickLabel = if (available) "Add to job" else "Request part") { },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    if (available) Icons.Outlined.Add else Icons.AutoMirrored.Outlined.ArrowForward, null,
                    tint = if (available) c.onPrimary else c.text, modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}
