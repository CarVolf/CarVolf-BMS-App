package com.carvolf.carvolfgarage.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.carvolf.carvolfgarage.app.account.AccountScreen
import com.carvolf.carvolfgarage.app.ghostm.GhostMTheme
import com.carvolf.carvolfgarage.app.ghostm.GmIcons
import com.carvolf.carvolfgarage.app.ghostm.components.GmBottomNav
import com.carvolf.carvolfgarage.app.ghostm.components.GmNavItem
import com.carvolf.carvolfgarage.app.ghostm.components.GmPage
import com.carvolf.carvolfgarage.app.ghostm.components.GmTopBar
import com.carvolf.carvolfgarage.app.ghostm.showcase.GhostMScreen
import com.carvolf.carvolfgarage.app.jobs.JobCardScreen
import com.carvolf.carvolfgarage.app.jobs.JobCardsScreen
import com.carvolf.carvolfgarage.app.signin.SignInScreen
import com.carvolf.carvolfgarage.shared.auth.AuthRepository
import kotlinx.serialization.Serializable
import org.koin.compose.koinInject

@Serializable data object JobsRoute
@Serializable data class JobCardRoute(val id: String)
@Serializable data object AccountRoute
@Serializable data object DesignSystemRoute

/** Top-level sections, in bottom-navigation order. */
private val TABS = listOf(GmNavItem("Jobs", GmIcons.Wrench) to JobsRoute, GmNavItem("Account", GmIcons.User) to AccountRoute)

/** Root: sign-in until a session exists, then the tabs. A 401 anywhere returns to sign-in. */
@Composable
fun App() {
    GhostMTheme {
        val auth = koinInject<AuthRepository>()
        val signedIn by auth.signedIn.collectAsStateWithLifecycle()
        if (signedIn) Main() else SignInScreen()
    }
}

@Composable
private fun Main() {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val destination = entry?.destination
    val current = TABS.indexOfFirst { (_, route) -> destination?.hasRoute(route::class) == true }
    val environment = koinInject<AppEnvironment>()

    GmPage(
        systemBarInsets = false,
        topBar = {
            // Jobs draws its own bar so its tabs can join it; full-screen routes draw theirs.
            if (current >= 0 && TABS[current].second != JobsRoute) GmTopBar(TABS[current].first.label)
        },
        bottomBar = {
            if (current >= 0) GmBottomNav(TABS.map { it.first }, current, onSelect = { index ->
                nav.navigate(TABS[index].second) {
                    popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            })
        },
    ) {
        Box(Modifier.fillMaxSize()) {
            NavHost(nav, startDestination = JobsRoute) {
                composable<JobsRoute> { JobCardsScreen(onOpen = { nav.navigate(JobCardRoute(it)) }) }
                composable<JobCardRoute> { JobCardScreen(id = it.toRoute<JobCardRoute>().id, onBack = { nav.popBackStack() }) }
                composable<AccountRoute> {
                    AccountScreen(onOpenDesignSystem = if (environment.developerTools) ({ nav.navigate(DesignSystemRoute) }) else null)
                }
                if (environment.developerTools) composable<DesignSystemRoute> { GhostMScreen(onBack = { nav.popBackStack() }) }
            }
        }
    }
}
