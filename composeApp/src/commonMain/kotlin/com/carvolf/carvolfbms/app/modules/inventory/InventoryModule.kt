package com.carvolf.carvolfbms.app.modules.inventory

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carvolf.carvolfbms.app.ghostm.components.GmAlert
import com.carvolf.carvolfbms.app.ghostm.components.GmFormSheet
import com.carvolf.carvolfbms.app.ghostm.components.FieldKind
import com.carvolf.carvolfbms.app.create.BoundTextField
import com.carvolf.carvolfbms.app.create.DecimalOnly
import com.carvolf.carvolfbms.app.create.GST_OPTIONS
import com.carvolf.carvolfbms.app.modules.AppScope
import com.carvolf.carvolfbms.shared.api.CreatePartBody
import com.carvolf.carvolfbms.shared.api.PART_TYPES
import com.carvolf.carvolfbms.shared.api.PART_UNITS
import com.carvolf.carvolfbms.shared.api.rights
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.remember
import com.carvolf.carvolfbms.app.ghostm.components.GmErrorState
import com.carvolf.carvolfbms.app.ghostm.components.GmFab
import com.carvolf.carvolfbms.app.ghostm.components.GmListSkeleton
import com.carvolf.carvolfbms.app.modules.ModuleNav
import com.carvolf.carvolfbms.app.ui.Remote
import com.carvolf.carvolfbms.app.ui.formatNumber
import com.carvolf.carvolfbms.app.ui.formatQuantity
import com.carvolf.carvolfbms.shared.api.PartRow
import com.carvolf.carvolfbms.shared.api.PartsPage
import com.carvolf.carvolfbms.shared.api.StockFilter
import com.carvolf.carvolfbms.shared.auth.AuthRepository
import com.carvolf.carvolfbms.shared.format.formatRupees
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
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
// (/inventory/parts) on a phone, its table as rows: GET /api/v1/parts when signed in, sample data in the demo. 13.1 is
// still sample data.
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
    GmPage(floatingActionButton = { GmFab("Add part", onClick = { nav.open("13.2") }) }, topBar = {
        GmTopBar("Inventory", onBack = nav.backAction, actions = {
            GmIconButton(GmIcons.Bell, "Notifications", onClick = {})
        })
    }) {
        GmPageColumn(fabClearance = true) {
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

/** Signed in: the garage's parts with stock at the chosen branch. In the demo: [sampleParts], filtered here. */
@Composable
private fun SparePartsCatalogScreen() {
    val nav = LocalModuleNav.current
    val search = rememberTextFieldState()
    if (nav.live) {
        val viewModel: PartsViewModel = koinViewModel()
        val stock by viewModel.stock.collectAsStateWithLifecycle()
        val category by viewModel.category.collectAsStateWithLifecycle()
        val parts by viewModel.parts.collectAsStateWithLifecycle()
        val me by koinInject<AuthRepository>().current.collectAsStateWithLifecycle()
        val addPart by viewModel.addPart.collectAsStateWithLifecycle()
        val toasts = remember { SnackbarHostState() }
        LaunchedEffect(viewModel) { viewModel.messages.collect { toasts.showSnackbar(it) } }
        LaunchedEffect(search) { snapshotFlow { search.text.toString() }.collect(viewModel::search) }
        val canAdd = me?.rights?.let(AppScope::canCreatePart) == true
        PartsCatalogue(
            nav, me?.branch?.name, search, stock, viewModel::selectStock, category, viewModel::selectCategory, parts,
            onRetry = viewModel::refresh, onRefresh = viewModel::refresh, demoActions = false,
            onAdd = if (canAdd) viewModel::openAddPart else null, toasts = toasts,
        )
        addPart?.let { form ->
            AddPartSheet(form, me?.branch?.name, onSave = viewModel::createPart, onTyped = viewModel::clearFieldError, onDismiss = viewModel::closeAddPart)
        }
    } else {
        var stock by rememberSaveable { mutableStateOf<StockFilter?>(null) }
        var category by rememberSaveable { mutableStateOf<String?>(null) }
        val query = search.text.toString().trim()
        val rows = sampleParts.filter {
            (stock == null || it.stockStatus == stock!!.key) && (category == null || it.category == category) &&
                (query.isEmpty() || listOfNotNull(it.name, it.partNumber, it.brand).any { f -> f.contains(query, ignoreCase = true) })
        }
        val page = PartsPage(rows, rows.size, sampleParts.mapNotNull { it.category }.distinct().sorted())
        PartsCatalogue(nav, "Mumbai Workshop", search, stock, { stock = it }, category, { category = it }, Remote.of(page), onRetry = {}, demoActions = true)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PartsCatalogue(
    nav: ModuleNav,
    branch: String?,
    search: TextFieldState,
    stock: StockFilter?,
    onStock: (StockFilter?) -> Unit,
    category: String?,
    onCategory: (String?) -> Unit,
    parts: Remote<PartsPage>,
    onRetry: () -> Unit,
    onRefresh: (() -> Unit)? = null,
    demoActions: Boolean,
    onAdd: (() -> Unit)? = null,
    toasts: SnackbarHostState? = null,
) {
    val colors = GmTheme.colors
    // false: the garage doesn't count stock. Only In Stock / Out of Stock, never a number, and no Low Stock filter.
    val trackQuantity = parts.data?.trackQuantity ?: true
    LaunchedEffect(trackQuantity, stock) { if (!trackQuantity && stock == StockFilter.LowStock) onStock(null) }
    val stockFilters = if (trackQuantity) StockFilter.entries else StockFilter.entries - StockFilter.LowStock
    GmPage(toasts = toasts, floatingActionButton = { if (onAdd != null) GmFab("Add part", onClick = onAdd) }, topBar = {
        GmTopBar("Parts Catalogue", subtitle = branch?.let { "Stock shown for $it." }, onBack = nav.backAction, actions = {
            // Adding and adjusting parts needs the inventory write API; until then only the demo shows them.
            if (demoActions) {
                GmButton("Add Part", onClick = {}, size = ButtonSize.Small, leadingIcon = GmIcons.Plus)
                GmOverflowMenu("More inventory actions") { close ->
                    GmMenuItem("Adjust Stock", onClick = close, leadingIcon = GmIcons.SlidersHorizontal)
                    GmMenuItem("Import from CarVolf", onClick = close, leadingIcon = GmIcons.Download)
                    GmMenuItem("Export CSV", onClick = close, leadingIcon = GmIcons.Download)
                }
            }
        })
    }) {
        // Search and filters stay put; below them either the scrolling list or, full height, the empty state.
        Column(Modifier.fillMaxSize()) {
            Column(Modifier.padding(start = GmSpacing.page, end = GmSpacing.page, top = GmSpacing.page), verticalArrangement = Arrangement.spacedBy(GmSpacing.md)) {
                GmSearchField(search, "Name, part number or brand")
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                    GmFilterChip("Stock: All", selected = stock == null, onClick = { onStock(null) })
                    stockFilters.forEach { f -> GmFilterChip(f.label, selected = stock == f, onClick = { onStock(f) }) }
                }
                val categories = parts.data?.categories.orEmpty()
                GmSelectField(
                    listOf(GmOption<String?>(null, "Category: All")) + categories.map { GmOption<String?>(it, it) },
                    category,
                    onCategory,
                    label = null,
                )
            }
            val data = parts.data
            when {
                data == null && parts.error != null && !parts.loading -> GmErrorState(parts.error, onRetry = onRetry, modifier = Modifier.weight(1f))
                data == null -> GmListSkeleton()
                data.rows.isEmpty() && parts.error == null -> GmEmptyState(
                    if (stock == null && category == null && search.text.isBlank()) (if (onAdd != null) "Add a part with the + button. Parts added on the web show here too, with stock at this branch." else "Parts added on the web show here, with stock at this branch.")
                    else "Try another name, part number or brand, or clear a filter.",
                    title = if (stock == null && category == null && search.text.isBlank()) "No parts yet" else "No parts match these filters",
                    icon = GmIcons.Package,
                )
                else -> {
                    val list: @Composable () -> Unit = {
                        GmPageColumn(fabClearance = onAdd != null) {
                            parts.error?.let { GmAlert(it, tone = Tone.Error) }
                            GmCard(contentPadding = false) {
                                data.rows.forEachIndexed { i, p ->
                                    if (i > 0) GmDivider()
                                    val fits = when {
                                        p.isUniversal -> "Universal"
                                        p.models.isEmpty() -> "No models linked"
                                        p.models.size <= 2 -> "Fits ${p.models.joinToString(", ")}"
                                        else -> "Fits ${p.models.take(2).joinToString(", ")} +${p.models.size - 2}"
                                    }
                                    GmListRow(
                                        p.name,
                                        description = listOfNotNull(fits, p.category, p.brand).joinToString(" · "),
                                        meta = p.partNumber,
                                        titleTrailing = {
                                            if (trackQuantity) StatusBadge(Statuses.stockStatus, p.stockStatus)
                                            else StatusBadge(Statuses.stockStatus, if (p.isInStock) "in_stock" else "out_of_stock")
                                        },
                                        trailing = {
                                            Column(horizontalAlignment = Alignment.End) {
                                                Text(formatRupees(p.sellingPrice), style = GmType.numeric, color = colors.textPrimary)
                                                if (trackQuantity) Text("${formatQuantity(p.available)} ${p.unit}", style = GmType.bodySmall, color = colors.textMuted)
                                            }
                                        },
                                    )
                                }
                            }
                            if (data.total > data.rows.size) {
                                Text("Showing ${data.rows.size} of ${formatNumber(data.total)} by name. Search to find others.", style = GmType.bodySmall, color = colors.textMuted)
                            }
                        }
                    }
                    if (onRefresh != null) PullToRefreshBox(isRefreshing = parts.refreshing, onRefresh = onRefresh, modifier = Modifier.weight(1f)) { list() }
                    else list()
                }
            }
        }
    }
}

/**
 * Add Part, as the web's form cut to what a phone needs: name, number, type, unit, prices, GST and opening stock.
 * The part is added as universal; linking the models it fits stays on the web.
 */
@Composable
private fun AddPartSheet(form: AddPartState, branch: String?, onSave: (CreatePartBody) -> Unit, onTyped: (String) -> Unit, onDismiss: () -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    var number by rememberSaveable { mutableStateOf("") }
    var type by rememberSaveable { mutableStateOf("part") }
    var unit by rememberSaveable { mutableStateOf("nos") }
    var selling by rememberSaveable { mutableStateOf("") }
    var purchase by rememberSaveable { mutableStateOf("") }
    var taxRate by rememberSaveable { mutableStateOf("1800") }
    var opening by rememberSaveable { mutableStateOf("") }
    val errors = form.fieldErrors
    val dirty = listOf(name, number, selling, purchase, opening).any { it.isNotBlank() }
    GmFormSheet(
        "Add Part",
        onDismiss = onDismiss,
        unsaved = if (dirty) "part" else null,
        actions = {
            GmButton(
                "Add Part",
                onClick = { onSave(CreatePartBody.universal(name, number, type, unit, taxRate, selling, purchase, opening)) },
                size = ButtonSize.Large, loading = form.saving, modifier = Modifier.weight(1f),
            )
        },
    ) {
        GmPageColumn {
            form.error?.let { GmAlert(it, tone = Tone.Error) }
            BoundTextField(name, { name = it; onTyped("name") }, label = "Part name", required = true, placeholder = "e.g. Cabin air filter", error = errors["name"])
            BoundTextField(
                number, { number = it; onTyped("partNumber") }, label = "Part number", optional = true,
                helper = "Leave blank to number it automatically.", error = errors["partNumber"],
            )
            Row(horizontalArrangement = Arrangement.spacedBy(GmSpacing.control), verticalAlignment = Alignment.Top) {
                GmSelectField(PART_TYPES.map { (k, label) -> GmOption(k, label) }, type, { type = it }, label = "Type", error = errors["type"], modifier = Modifier.weight(1f))
                GmSelectField(PART_UNITS.map { GmOption(it, it) }, unit, { unit = it }, label = "Unit", error = errors["unit"], modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(GmSpacing.control), verticalAlignment = Alignment.Top) {
                BoundTextField(
                    selling, { selling = it; onTyped("sellingPrice") }, label = "Selling price", kind = FieldKind.Decimal, inputTransformation = DecimalOnly,
                    prefix = "₹", required = true, error = errors["sellingPrice"], modifier = Modifier.weight(1f),
                )
                BoundTextField(
                    purchase, { purchase = it; onTyped("purchasePrice") }, label = "Purchase price", kind = FieldKind.Decimal, inputTransformation = DecimalOnly,
                    prefix = "₹", optional = true, error = errors["purchasePrice"], modifier = Modifier.weight(1f),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(GmSpacing.control), verticalAlignment = Alignment.Top) {
                GmSelectField(GST_OPTIONS, taxRate, { taxRate = it }, label = "GST", error = errors["taxRate"], modifier = Modifier.weight(1f))
                BoundTextField(
                    opening, { opening = it; onTyped("openingStock") }, label = "Opening stock", kind = FieldKind.Decimal, inputTransformation = DecimalOnly,
                    suffix = unit, optional = true, error = errors["openingStock"], modifier = Modifier.weight(1f),
                )
            }
            Text(
                listOfNotNull("Added as universal: link the models it fits on the web.", branch?.let { "Opening stock goes to $it." }).joinToString(" "),
                style = GmType.caption, color = GmTheme.colors.textMuted,
            )
        }
    }
}

/** The demo's parts, shaped as GET /api/v1/parts answers (paise). */
private val sampleParts = listOf(
    PartRow("p1", "Bosch Oil Filter", "0 986 AF0 051", "Filters", "Bosch", "pcs", 65_000, "24", "24", "5", models = listOf("Honda City", "Hyundai Creta", "Kia Seltos", "Maruti Ciaz", "Skoda Rapid")),
    PartRow("p2", "Brembo Front Brake Discs", "09.C394.13", "Brakes", "Brembo", "pcs", 420_000, "2", "2", "4", models = listOf("BMW 3 Series", "Audi A4")),
    PartRow("p3", "Shell Helix Ultra 5W-40 4L", "550040755", "Oils", "Shell", "cans", 385_000, "3", "3", "8", isUniversal = true),
    PartRow("p4", "Amaron Pro 12V Battery", "AAM-PR-00042", "Electrical", "Amaron", "pcs", 480_000, "0", "0", "2"),
    PartRow("p5", "NGK Spark Plug", "BKR6E-11", "Engine", null, "pcs", 45_000, "112", "112", "50", models = listOf("Maruti Swift", "Maruti Dzire")),
)
