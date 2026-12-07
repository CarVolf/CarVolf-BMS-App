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

/**
 * Every module and its screens. [onExitDemo] is set while browsing the sample screens without a session
 * (debug builds only), and shows a notice with a way out.
 */
@Composable
fun ModulesScreen(onOpen: (String) -> Unit, onExitDemo: (() -> Unit)? = null) {
    GmPageColumn {
        if (onExitDemo != null) {
            GmAlert(
                tone = Tone.Info,
                title = "Demo mode",
                message = "You're not signed in. Modules show sample data; Jobs and Account need a session.",
                action = { GmButton("Exit Demo", onClick = onExitDemo, variant = ButtonVariant.Outline) },
            )
        }
        ModuleRegistry.modules.forEach { module ->
            GmCard(title = "${module.number} · ${module.title}", contentPadding = false, headerAction = { GmIconTile(module.icon) }) {
                module.screens.forEachIndexed { i, screen ->
                    if (i > 0) GmDivider(inset = true)
                    GmListRow(title = screen.title, meta = screen.id, showChevron = true, onClick = { onOpen(screen.id) })
                }
            }
        }
    }
}

/** One module screen by design id, with [ModuleNav] wired to the app's navigation. */
@Composable
fun ModuleScreenHost(id: String, onOpen: (String) -> Unit, onBack: () -> Unit) {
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
    CompositionLocalProvider(LocalModuleNav provides nav) { screen.content() }
}
