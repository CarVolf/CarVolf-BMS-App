package com.carvolf.carvolfbms.ui.nav

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Minimal in-memory back stack of screen ids ("03.1", "menu", ...). No navigation library: the app
 * has one level of tabs plus pushes, and screens take no arguments yet (they show mock data).
 */
class Nav(start: String) {
    val stack = mutableStateListOf(start)
    val current: String get() = stack.last()
    val canGoBack: Boolean get() = stack.size > 1

    fun open(id: String) { if (stack.last() != id) stack.add(id) }
    fun back() { if (stack.size > 1) stack.removeAt(stack.lastIndex) }
    fun resetTo(id: String) { stack.clear(); stack.add(id) }

    companion object {
        /** Keeps the back stack across rotation and process death. */
        val Saver = listSaver<Nav, String>(save = { it.stack.toList() }, restore = { ids -> Nav(ids.first()).apply { ids.drop(1).forEach { stack.add(it) } } })
    }
}

val LocalNav = staticCompositionLocalOf { Nav("") }

/** Who is signed in, for greetings and the profile tab. Demo values when browsing without a session. */
@Immutable
data class SessionInfo(val name: String, val garage: String, val branch: String, val role: String)

val LocalSession = staticCompositionLocalOf { SessionInfo("Sufiyan", "CarVolf Garage", "Mumbai Workshop", "Admin") }

/** One designed mobile screen, e.g. id "03.1", title "Lead List". */
class ScreenDef(val id: String, val title: String, val content: @Composable () -> Unit)

/** A module section from the design ("03 — Leads Management"). */
class Module(val number: String, val title: String, val icon: ImageVector, val screens: List<ScreenDef>)

/** Android system back. */
@Composable
expect fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit)
