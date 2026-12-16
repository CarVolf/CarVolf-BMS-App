package com.carvolf.carvolfbms.app.modules

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.carvolf.carvolfbms.app.design.components.AppScreen
import com.carvolf.carvolfbms.app.design.components.EmptyState
import com.carvolf.carvolfbms.app.design.components.IconTile
import com.carvolf.carvolfbms.app.design.components.InlineAlert
import com.carvolf.carvolfbms.app.design.components.ScreenColumn
import com.carvolf.carvolfbms.app.design.components.ScreenTopBar
import com.carvolf.carvolfbms.app.design.components.SectionCard
import com.carvolf.carvolfbms.app.design.theme.Spacing
import com.carvolf.carvolfbms.app.design.theme.Tone

/**
 * Every module's sample screens, for debug builds' demo mode (no session): the shipped modules first, then the
 * ones this release hides. Reached from Profile in demo mode.
 */
@Composable
fun AllScreensScreen(onOpen: (String) -> Unit, onBack: () -> Unit) {
    AppScreen(topBar = { ScreenTopBar("All Screens", onBack = onBack) }) {
        ScreenColumn {
            InlineAlert(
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
    AppScreen(topBar = { ScreenTopBar(module.title, onBack = onBack) }) {
        ScreenColumn {
            SectionCard(contentPadding = false) {
                module.screens.forEachIndexed { i, screen ->
                    if (i > 0) HorizontalDivider(Modifier.padding(start = Spacing.md))
                    ListItem(
                        headlineContent = { Text(screen.title) },
                        trailingContent = { Icon(Icons.Outlined.ChevronRight, contentDescription = null) },
                        modifier = Modifier.clickable(onClick = { onOpen(screen.id) }),
                    )
                }
            }
        }
    }
}

@Composable
private fun ModuleCard(number: String, title: String, module: Module, screens: List<ScreenDef>, onOpen: (String) -> Unit) {
    SectionCard(title = "$number · $title", contentPadding = false, headerAction = { IconTile(module.icon) }) {
        screens.forEachIndexed { i, screen ->
            if (i > 0) HorizontalDivider(Modifier.padding(start = Spacing.md))
            ListItem(
                headlineContent = { Text(screen.title) },
                supportingContent = { Text(screen.id) },
                trailingContent = { Icon(Icons.Outlined.ChevronRight, contentDescription = null) },
                modifier = Modifier.clickable(onClick = { onOpen(screen.id) }),
            )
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
        AppScreen(topBar = { ScreenTopBar("Not Found", onBack = back) }) {
            EmptyState(icon = Icons.Outlined.Inbox, title = "No screen $id", message = "This screen isn't in the app yet.")
        }
        return
    }
    if (!canOpen(id)) {
        AppScreen(topBar = { ScreenTopBar(screen.title, onBack = back) }) {
            EmptyState(icon = Icons.Outlined.Lock, title = "Not available", message = "This screen isn't in this version of the app, or your role doesn't include it.")
        }
        return
    }
    CompositionLocalProvider(LocalModuleNav provides nav) { screen.content() }
}
