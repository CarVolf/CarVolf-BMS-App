package com.carvolf.carvolfbms.app.modules

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import com.carvolf.carvolfbms.app.ghostm.GmIcons
import com.carvolf.carvolfbms.app.ghostm.components.ButtonVariant
import com.carvolf.carvolfbms.app.ghostm.components.GmAlert
import com.carvolf.carvolfbms.app.ghostm.components.GmButton
import com.carvolf.carvolfbms.app.ghostm.components.GmCard
import com.carvolf.carvolfbms.app.ghostm.components.GmDivider
import com.carvolf.carvolfbms.app.ghostm.components.GmEmptyState
import com.carvolf.carvolfbms.app.ghostm.components.GmIconTile
import com.carvolf.carvolfbms.app.ghostm.components.GmListRow
import com.carvolf.carvolfbms.app.ghostm.components.GmPage
import com.carvolf.carvolfbms.app.ghostm.components.GmPageColumn
import com.carvolf.carvolfbms.app.ghostm.components.GmTopBar
import com.carvolf.carvolfbms.app.ghostm.tokens.Tone
import com.carvolf.carvolfbms.shared.api.Access

/**
 * The modules this release ships ([AppScope]) that [access] lets the person open. [onExitDemo] is set while
 * browsing the sample screens without a session (debug builds only): then [access] is null, every shipped
 * module shows, and the modules this release hides are listed after them.
 */
@Composable
fun ModulesScreen(onOpen: (String) -> Unit, access: Access?, onExitDemo: (() -> Unit)? = null) {
    val modules = if (access == null) AppScope.modules else AppScope.visible(access)
    if (modules.isEmpty() && onExitDemo == null) {
        GmEmptyState(
            icon = GmIcons.Lock,
            title = "No modules",
            message = "Your role doesn't include any of these modules. Ask your garage admin for access.",
        )
        return
    }
    GmPageColumn {
        if (onExitDemo != null) {
            GmAlert(
                tone = Tone.Info,
                title = "Demo mode",
                message = "You're not signed in. Modules show sample data; Jobs and Account need a session.",
                action = { GmButton("Exit Demo", onClick = onExitDemo, variant = ButtonVariant.Outline) },
            )
        }
        modules.forEach { ModuleCard(it.module.number, it.title, it.module, it.screens, onOpen) }
        if (onExitDemo != null) AppScope.hidden.forEach { ModuleCard(it.number, "${it.title} (not in this release)", it, it.screens, onOpen) }
    }
}

/** The Gate Pass tab: its screens, which open full-screen. Shown only to people [AppScope.canGatePass] allows. */
@Composable
fun GatePassScreen(onOpen: (String) -> Unit) {
    val gate = AppScope.gatePass
    GmPageColumn { ModuleCard(gate.module.number, gate.title, gate.module, gate.screens, onOpen) }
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
 * (not shipped, or not allowed for this role) shows a notice instead, whichever link led there.
 */
@Composable
fun ModuleScreenHost(id: String, onOpen: (String) -> Unit, onBack: () -> Unit, canOpen: (String) -> Boolean = { true }) {
    val screen = ModuleRegistry.byId[id]
    val nav = remember(onOpen, onBack) {
        object : ModuleNav {
            override fun open(id: String) = onOpen(id)
            override fun back() = onBack()
        }
    }
    if (screen == null) {
        GmPage(topBar = { GmTopBar("Not Found", onBack = onBack) }) {
            GmEmptyState(icon = GmIcons.Inbox, title = "No screen $id", message = "This screen isn't in the app yet.")
        }
        return
    }
    if (!canOpen(id)) {
        GmPage(topBar = { GmTopBar(screen.title, onBack = onBack) }) {
            GmEmptyState(icon = GmIcons.Lock, title = "Not available", message = "This screen isn't in this version of the app, or your role doesn't include it.")
        }
        return
    }
    CompositionLocalProvider(LocalModuleNav provides nav) { screen.content() }
}
