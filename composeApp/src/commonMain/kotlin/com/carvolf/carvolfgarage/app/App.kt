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
import com.carvolf.carvolfgarage.app.designsystem.CarVolfTheme
import com.carvolf.carvolfgarage.app.designsystem.CvIcons
import com.carvolf.carvolfgarage.app.designsystem.components.CvBottomNav
import com.carvolf.carvolfgarage.app.designsystem.components.CvNavItem
import com.carvolf.carvolfgarage.app.designsystem.components.CvPage
import com.carvolf.carvolfgarage.app.designsystem.components.CvTopBar
import com.carvolf.carvolfgarage.app.designsystem.showcase.DesignSystemScreen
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
private val TABS = listOf(CvNavItem("Jobs", CvIcons.Wrench) to JobsRoute, CvNavItem("Account", CvIcons.User) to AccountRoute)

/** Root: sign-in until a session exists, then the tabs. A 401 anywhere returns to sign-in. */
@Composable
fun App() {
    CarVolfTheme {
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

    CvPage(
        systemBarInsets = false,
        topBar = {
            // Jobs draws its own bar so its tabs can join it; full-screen routes draw theirs.
            if (current >= 0 && TABS[current].second != JobsRoute) CvTopBar(TABS[current].first.label)
        },
        bottomBar = {
            if (current >= 0) CvBottomNav(TABS.map { it.first }, current, onSelect = { index ->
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
                if (environment.developerTools) composable<DesignSystemRoute> { DesignSystemScreen(onBack = { nav.popBackStack() }) }
            }
        }
    }
}
