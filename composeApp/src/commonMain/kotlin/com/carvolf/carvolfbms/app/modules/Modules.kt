package com.carvolf.carvolfbms.app.modules

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.vector.ImageVector

/*
 * The staff modules from the CarVolf BMS design file (page "CRM Reference", sections "NN — … (Mobile)").
 * Each module is one file in modules/<name>/ exporting a [Module]; [ModuleRegistry] lists them in design
 * order. Screens are addressed by their design id ("03.1") and show sample data until their APIs exist.
 */

/** One designed screen, e.g. id "03.1", title "Lead List". [content] draws a whole page (AppScreen). */
class ScreenDef(val id: String, val title: String, val content: @Composable () -> Unit)

/** A module section from the design, e.g. "03", "Leads Management". */
class Module(val number: String, val title: String, val icon: ImageVector, val screens: List<ScreenDef>)

/**
 * How a module screen moves: [open] another screen by design id, or go [back]. [isTab] is true when the screen is
 * a bottom-navigation tab, which has nothing to go back to. [canOpen] is false for a screen this release doesn't
 * ship or the person's role doesn't include: screens hide links to it ([linkTo]). [live] is true when signed in: a screen
 * whose /api/v1 endpoint exists then reads real data; in the demo it shows its sample data.
 */
interface ModuleNav {
    fun open(id: String)
    fun back()
    val isTab: Boolean get() = false
    fun canOpen(id: String): Boolean = true
    val live: Boolean get() = false
}

/** A click action that opens screen [id], or null (no link) when [ModuleNav.canOpen] refuses it. */
fun ModuleNav.linkTo(id: String): (() -> Unit)? = if (canOpen(id)) ({ open(id) }) else null

/** The top bar's back action: none on a tab. */
val ModuleNav.backAction: (() -> Unit)? get() = if (isTab) null else ::back

val LocalModuleNav = staticCompositionLocalOf<ModuleNav> {
    object : ModuleNav {
        override fun open(id: String) = Unit
        override fun back() = Unit
    }
}
