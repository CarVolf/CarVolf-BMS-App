package com.carvolf.carvolfbms.app.modules

import com.carvolf.carvolfbms.app.modules.dashboard.DashboardModule
import com.carvolf.carvolfbms.app.modules.inventory.InventoryModule
import com.carvolf.carvolfbms.shared.api.Access
import com.carvolf.carvolfbms.shared.api.Right

/**
 * A module this release ships, with the web module key and right that decide who sees it (the web's
 * `can(access, key, right)`). [screenIds] limits it to some of the module's screens; null means all of them.
 */
class ScopedModule(
    val module: Module,
    val key: String,
    val right: Right = Right.View,
    val title: String = module.title,
    val screenIds: Set<String>? = null,
) {
    val screens: List<ScreenDef> = module.screens.filter { screenIds == null || it.id in screenIds }

    /** The screen its bottom-navigation tab opens. */
    val home: ScreenDef get() = screens.first()
}

/**
 * What this release of the app ships: the bottom-navigation modules ([DASHBOARD], [INVENTORY]) plus Vehicles,
 * Job Cards and Profile (Payments left the app on 18 Dec 2026), with Gate Pass reached from Profile. Personal settings use the shared preferences screen.
 * Every other module in
 * [ModuleRegistry] stays in the code but is hidden from signed-in people; debug builds still list them in demo
 * mode. Profile is never gated.
 */
object AppScope {
    /** Web module key for vehicles: the Vehicles tab (vehicles/view, as the web's Vehicles list). */
    const val VEHICLES = "vehicles"
    /** Customers: Register Vehicle adds a new owner with customers/create. */
    const val CUSTOMERS = "customers"

    /** Web module key for job cards: the Job Cards tab. */
    const val JOB_CARDS = "job_sheets"

    /**
     * Web module key for delivery: Gate Pass (view) and its GP Scanner (edit), as the web's Delivery list
     * and `/delivery/gate` (`requireModule("delivery", "edit")`).
     */
    const val DELIVERY = "delivery"

    /** Overview only: 02.2 and 02.3 are sample data with no web page behind them yet. */
    val DASHBOARD = ScopedModule(DashboardModule, key = "dashboard", screenIds = setOf("02.1"))
    /** Opens on the Parts Catalogue, as the web's Inventory; the 13.1 stock dashboard has no web page yet. */
    val INVENTORY = ScopedModule(InventoryModule, key = "inventory", screenIds = setOf("13.2"))
    /** Every shipped module, in design order. */
    val modules: List<ScopedModule> = listOf(DASHBOARD, INVENTORY)

    private val byScreen: Map<String, ScopedModule> by lazy {
        modules.flatMap { m -> m.screens.map { it.id to m } }.toMap()
    }

    /** Whether [access] lets this person open [module]. */
    fun can(module: ScopedModule, access: Access): Boolean = access.can(module.key, module.right)

    /** Shipped modules [access] lets this person open, in order. */
    fun visible(access: Access): List<ScopedModule> = modules.filter { can(it, access) }

    /** Whether [access] lets this person open Gate Pass. */
    fun canGatePass(access: Access): Boolean = access.can(DELIVERY)

    /** Web module keys for Create Estimate and Create Counter Sale, which open from the header's New menu. */
    const val ESTIMATES = "estimates"
    const val INVOICES = "invoices"

    /** Web module key for Settings, and the switch a CarVolf Super Admin turns on per garage for its own services. */
    const val SETTINGS = "settings"
    const val SERVICES_FEATURE = "job_services"

    /** Settings → Services: settings view while Services is on for the garage. The server says who may edit. */
    fun canSeeServices(access: Access): Boolean = access.hasFeature(SERVICES_FEATURE) && access.can(SETTINGS)

    /** Create Job Card (job_sheets, create), as the web's Job Cards page. */
    fun canCreateJobCard(access: Access): Boolean = access.can(JOB_CARDS, Right.Create)

    /** Add Vehicle: vehicles create, plus view for its vehicle master and owner search. */
    fun canCreateVehicle(access: Access): Boolean = access.can(VEHICLES) && access.can(VEHICLES, Right.Create)

    /** Create Estimate: estimates create, plus view for its list of open jobs (the web's /estimates/new). */
    fun canCreateEstimate(access: Access): Boolean = access.can(ESTIMATES) && access.can(ESTIMATES, Right.Create)

    /** Create Counter Sale: invoices create, plus view for its catalogue (the web's /invoices/new). */
    fun canCreatePart(access: Access): Boolean = access.can(INVENTORY.key) && access.can(INVENTORY.key, Right.Create)

    fun canCreateInvoice(access: Access): Boolean = access.can(INVOICES) && access.can(INVOICES, Right.Create)

    /** Whether [access] lets this person use the GP Scanner and release vehicles at the gate. */
    fun canScanGatePass(access: Access): Boolean = access.can(DELIVERY, Right.Edit)

    /** Whether the screen with design id [id] is shipped and [access] lets this person open it. */
    fun canOpen(id: String, access: Access): Boolean = byScreen[id]?.let { can(it, access) } == true

    /** Modules this release doesn't ship, for debug builds' demo mode. */
    val hidden: List<Module> by lazy {
        val shippedModules = modules.map { it.module }.toSet()
        ModuleRegistry.modules.filter { it !in shippedModules }
    }
}
