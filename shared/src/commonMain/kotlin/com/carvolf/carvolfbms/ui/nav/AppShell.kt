package com.carvolf.carvolfbms.ui.nav

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carvolf.carvolfbms.auth.AuthRepository
import com.carvolf.carvolfbms.ui.Cv
import com.carvolf.carvolfbms.ui.design.CvScreen
import com.carvolf.carvolfbms.ui.design.Body
import com.carvolf.carvolfbms.ui.design.HairLine
import com.carvolf.carvolfbms.ui.screens.ModulesMenuScreen
import com.carvolf.carvolfbms.ui.screens.ProfileScreen

private class Tab(val id: String, val label: String, val icon: ImageVector)

private val Tabs = listOf(
    Tab("02.1", "Home", Icons.Outlined.Home),
    Tab("06.2", "Bookings", Icons.Outlined.CalendarMonth),
    Tab("05.1", "Vehicles", Icons.Outlined.DirectionsCar),
    Tab("menu", "Modules", Icons.Outlined.GridView),
    Tab("profile", "Profile", Icons.Outlined.Person),
)

/**
 * Signed-in (or demo) app: bottom navigation on tab roots, pushed screens above it.
 * [auth] is null in the debug-only demo, where nothing talks to the server.
 */
@Composable
fun AppShell(auth: AuthRepository?, session: SessionInfo, onExitDemo: (() -> Unit)?, startScreen: String? = null) {
    val nav = rememberSaveable(saver = Nav.Saver) { Nav(Tabs.first().id).apply { if (startScreen != null) open(startScreen) } }
    val holder = rememberSaveableStateHolder()
    CompositionLocalProvider(LocalNav provides nav, LocalSession provides session) {
        PlatformBackHandler(nav.canGoBack) { nav.back() }
        Column(Modifier.fillMaxSize().background(Cv.colors.background)) {
            // Pushed screens have no bottom nav, so they keep clear of the system navigation bar themselves.
            Box(Modifier.weight(1f).then(if (nav.canGoBack) Modifier.navigationBarsPadding() else Modifier)) {
                val depth = nav.stack.size
                val id = nav.current
                holder.SaveableStateProvider("$depth/$id") {
                    when (id) {
                        "menu" -> ModulesMenuScreen()
                        "profile" -> ProfileScreen(auth, onExitDemo)
                        else -> ScreenRegistry.byId[id]?.content?.invoke() ?: MissingScreen(id)
                    }
                }
            }
            if (!nav.canGoBack) BottomNav(nav)
        }
    }
}

@Composable
private fun BottomNav(nav: Nav) {
    val c = Cv.colors
    Column(Modifier.fillMaxWidth().background(c.surface).navigationBarsPadding()) {
        HairLine()
        Row(Modifier.fillMaxWidth().height(70.dp).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Tabs.forEach { tab ->
                val on = nav.current == tab.id
                Column(
                    Modifier.weight(1f).clickable(role = Role.Tab, onClickLabel = tab.label) { nav.resetTo(tab.id) }.padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(tab.icon, null, tint = if (on) c.primary else c.subText, modifier = Modifier.size(24.dp))
                    Text(tab.label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = if (on) c.primary else c.subText, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
private fun MissingScreen(id: String) = CvScreen("Not Available") { Body("Screen $id isn't built yet.") }
