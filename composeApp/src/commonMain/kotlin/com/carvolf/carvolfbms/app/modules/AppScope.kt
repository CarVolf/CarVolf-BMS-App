package com.carvolf.carvolfbms.app.modules

import com.carvolf.carvolfbms.app.modules.dashboard.DashboardModule
import com.carvolf.carvolfbms.app.modules.inventory.InventoryModule
import com.carvolf.carvolfbms.app.modules.settings.SettingsModule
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
}

/**
 * What this release of the app ships. Every other module in [ModuleRegistry] stays in the code but is hidden
 * from signed-in people; debug builds still list them in demo mode. Profile (Account) is never gated.
 */
object AppScope {
    /** Web module key for job cards: the Jobs tab. */
    const val JOB_CARDS = "job_sheets"

    /** The Modules tab, in order. */
    val modules: List<ScopedModule> = listOf(
        ScopedModule(DashboardModule, key = "dashboard"),
        ScopedModule(InventoryModule, key = "inventory"),
        ScopedModule(SettingsModule, key = "settings"),
    )

    /**
     * Web module key for delivery: the Gate Pass tab (view) and its GP Scanner (edit), as the web's Delivery list
     * and `/delivery/gate` (`requireModule("delivery", "edit")`).
     */
    const val DELIVERY = "delivery"

    private val shipped: List<ScopedModule> = modules

    private val byScreen: Map<String, ScopedModule> by lazy {
        shipped.flatMap { m -> m.screens.map { it.id to m } }.toMap()
    }

    /** Modules-tab modules [access] lets this person open, in order. */
    fun visible(access: Access): List<ScopedModule> = modules.filter { access.can(it.key, it.right) }

    /** Whether [access] lets this person open the Gate Pass tab. */
    fun canGatePass(access: Access): Boolean = access.can(DELIVERY)

    /** Whether [access] lets this person use the GP Scanner and release vehicles at the gate. */
    fun canScanGatePass(access: Access): Boolean = access.can(DELIVERY, Right.Edit)

    /** Whether the screen with design id [id] is shipped and [access] lets this person open it. */
    fun canOpen(id: String, access: Access): Boolean = byScreen[id]?.let { access.can(it.key, it.right) } == true

    /** Modules this release doesn't ship, for debug builds' demo mode. */
    val hidden: List<Module> by lazy {
        val shippedModules = shipped.map { it.module }.toSet()
        ModuleRegistry.modules.filter { it !in shippedModules }
    }
}
