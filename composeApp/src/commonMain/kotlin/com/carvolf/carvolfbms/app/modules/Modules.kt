package com.carvolf.carvolfbms.app.modules

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.vector.ImageVector

/*
 * The staff modules from the CarVolf BMS design file (page "CRM Reference", sections "NN — … (Mobile)").
 * Each module is one file in modules/<name>/ exporting a [Module]; [ModuleRegistry] lists them in design
 * order. Screens are addressed by their design id ("03.1") and show sample data until their APIs exist.
 */

/** One designed screen, e.g. id "03.1", title "Lead List". [content] draws a whole page (GmPage). */
class ScreenDef(val id: String, val title: String, val content: @Composable () -> Unit)

/** A module section from the design, e.g. "03", "Leads Management". */
class Module(val number: String, val title: String, val icon: ImageVector, val screens: List<ScreenDef>)

/** How a module screen moves: [open] another screen by design id, or go [back]. */
interface ModuleNav {
    fun open(id: String)
    fun back()
}

val LocalModuleNav = staticCompositionLocalOf<ModuleNav> {
    object : ModuleNav {
        override fun open(id: String) = Unit
        override fun back() = Unit
    }
}
