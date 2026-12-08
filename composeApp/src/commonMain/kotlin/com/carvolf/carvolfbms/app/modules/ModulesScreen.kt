package com.carvolf.carvolfbms.app.modules

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import com.carvolf.carvolfbms.app.ghostm.GmIcons
import com.carvolf.carvolfbms.app.ghostm.components.GmAlert
import com.carvolf.carvolfbms.app.ghostm.components.GmCard
import com.carvolf.carvolfbms.app.ghostm.components.GmDivider
import com.carvolf.carvolfbms.app.ghostm.components.GmEmptyState
import com.carvolf.carvolfbms.app.ghostm.components.GmIconTile
import com.carvolf.carvolfbms.app.ghostm.components.GmListRow
import com.carvolf.carvolfbms.app.ghostm.components.GmPage
import com.carvolf.carvolfbms.app.ghostm.components.GmPageColumn
import com.carvolf.carvolfbms.app.ghostm.components.GmTopBar
import com.carvolf.carvolfbms.app.ghostm.tokens.Tone

/**
 * Every module's sample screens, for debug builds' demo mode (no session): the shipped modules first, then the
 * ones this release hides. Reached from Profile in demo mode.
 */
@Composable
fun AllScreensScreen(onOpen: (String) -> Unit, onBack: () -> Unit) {
    GmPage(topBar = { GmTopBar("All Screens", onBack = onBack) }) {
        GmPageColumn {
            GmAlert(
                tone = Tone.Info,
                title = "Demo mode",
                message = "Every screen here shows sample data. Modules marked \"not in this release\" are hidden from staff.",
            )
            AppScope.modules.forEach { ModuleCard(it.module.number, it.title, it.module, it.screens, onOpen) }
            AppScope.hidden.forEach { ModuleCard(it.number, "${it.title} (not in this release)", it, it.screens, onOpen) }
        }
    }
}

/** One module's screens as a list, e.g. the Settings section. [onBack] null when it is a section itself. */
@Composable
fun ModuleScreensScreen(module: ScopedModule, onOpen: (String) -> Unit, onBack: (() -> Unit)? = null) {
    GmPage(topBar = { GmTopBar(module.title, onBack = onBack) }) {
        GmPageColumn {
            GmCard(contentPadding = false) {
                module.screens.forEachIndexed { i, screen ->
                    if (i > 0) GmDivider(inset = true)
                    GmListRow(title = screen.title, showChevron = true, onClick = { onOpen(screen.id) })
                }
            }
        }
    }
}

@Composable
private fun ModuleCard(number: String, title: String, module: Module, screens: List<ScreenDef>, onOpen: (String) -> Unit) {
    GmCard(title = "$number · $title", contentPadding = false, headerAction = { GmIconTile(module.icon) }) {
        screens.forEachIndexed { i, screen ->
            if (i > 0) GmDivider(inset = true)
            GmListRow(title = screen.title, meta = screen.id, showChevron = true, onClick = { onOpen(screen.id) })
        }
    }
}

/**
 * One module screen by design id, with [ModuleNav] wired to the app's navigation. A screen [canOpen] refuses
 * (not shipped, or not allowed for this role) shows a notice instead, whichever link led there. [isTab] is true
 * for a bottom-navigation tab, whose top bar then has no back arrow. [live] (signed in) lets a screen read real data.
 */
@Composable
fun ModuleScreenHost(
    id: String,
    onOpen: (String) -> Unit,
    onBack: () -> Unit,
    canOpen: (String) -> Boolean = { true },
    isTab: Boolean = false,
    live: Boolean = false,
) {
    val screen = ModuleRegistry.byId[id]
    val nav = remember(onOpen, onBack, isTab, canOpen, live) {
        object : ModuleNav {
            override fun open(id: String) = onOpen(id)
            override fun back() = onBack()
            override val isTab = isTab
            override fun canOpen(id: String) = canOpen(id)
            override val live = live
        }
    }
    val back = onBack.takeUnless { isTab }
    if (screen == null) {
        GmPage(topBar = { GmTopBar("Not Found", onBack = back) }) {
            GmEmptyState(icon = GmIcons.Inbox, title = "No screen $id", message = "This screen isn't in the app yet.")
        }
        return
    }
    if (!canOpen(id)) {
        GmPage(topBar = { GmTopBar(screen.title, onBack = back) }) {
            GmEmptyState(icon = GmIcons.Lock, title = "Not available", message = "This screen isn't in this version of the app, or your role doesn't include it.")
        }
        return
    }
    CompositionLocalProvider(LocalModuleNav provides nav) { screen.content() }
}
