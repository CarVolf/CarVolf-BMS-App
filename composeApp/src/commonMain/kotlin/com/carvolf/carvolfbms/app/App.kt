package com.carvolf.carvolfbms.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.carvolf.carvolfbms.app.account.AccountScreen
import com.carvolf.carvolfbms.app.ghostm.GhostMTheme
import com.carvolf.carvolfbms.app.ghostm.GmIcons
import com.carvolf.carvolfbms.app.ghostm.components.GmBottomNav
import com.carvolf.carvolfbms.app.ghostm.components.GmNavItem
import com.carvolf.carvolfbms.app.ghostm.components.GmPage
import com.carvolf.carvolfbms.app.ghostm.components.GmTopBar
import com.carvolf.carvolfbms.app.ghostm.showcase.GhostMScreen
import com.carvolf.carvolfbms.app.jobs.JobCardScreen
import com.carvolf.carvolfbms.app.jobs.JobCardsScreen
import com.carvolf.carvolfbms.app.modules.ModuleScreenHost
import com.carvolf.carvolfbms.app.modules.ModulesScreen
import com.carvolf.carvolfbms.app.signin.BiometricLock
import com.carvolf.carvolfbms.app.signin.SignInScreen
import com.carvolf.carvolfbms.app.signin.UnlockScreen
import com.carvolf.carvolfbms.shared.auth.AuthRepository
import kotlinx.serialization.Serializable
import org.koin.compose.koinInject

@Serializable data object JobsRoute
@Serializable data class JobCardRoute(val id: String)
@Serializable data object AccountRoute
@Serializable data object DesignSystemRoute
@Serializable data object ModulesRoute
@Serializable data class ModuleScreenRoute(val id: String)

/** Top-level sections, in bottom-navigation order. */
private val TABS = listOf(
    GmNavItem("Jobs", GmIcons.Wrench) to JobsRoute,
    GmNavItem("Modules", GmIcons.LayoutGrid) to ModulesRoute,
    GmNavItem("Account", GmIcons.User) to AccountRoute,
)

/**
 * Root: sign-in until a session exists, then the tabs. A 401 anywhere returns to sign-in. A session locked with
 * "Unlock with fingerprint" (switched on in Account) shows [UnlockScreen] first.
 * Debug builds can also browse the sample module screens without a session ("Explore Demo"), and
 * [startScreen] (a design id such as "14.2", from the launch intent) opens one directly in that demo.
 */
@Composable
fun App(startScreen: String? = null) {
    GhostMTheme {
        val auth = koinInject<AuthRepository>()
        val environment = koinInject<AppEnvironment>()
        val lock = koinInject<BiometricLock>()
        val signedIn by auth.signedIn.collectAsStateWithLifecycle()
        val locked by lock.locked.collectAsStateWithLifecycle()
        var demo by rememberSaveable { mutableStateOf(environment.developerTools && startScreen != null) }
        when {
            signedIn && locked -> UnlockScreen(lock, onUsePassword = auth::forgetOnThisDevice)
            signedIn -> Main(startScreen = startScreen)
            demo -> Main(startScreen = startScreen, onExitDemo = { demo = false })
            else -> SignInScreen(onExploreDemo = if (environment.developerTools) ({ demo = true }) else null)
        }
    }
}

@Composable
private fun Main(startScreen: String? = null, onExitDemo: (() -> Unit)? = null) {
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
        if (startScreen != null) {
            LaunchedEffect(Unit) { nav.navigate(ModuleScreenRoute(startScreen)) }
        }
        Box(Modifier.fillMaxSize()) {
            val start: Any = if (onExitDemo != null) ModulesRoute else JobsRoute
            NavHost(nav, startDestination = start) {
                composable<JobsRoute> { JobCardsScreen(onOpen = { nav.navigate(JobCardRoute(it)) }) }
                composable<JobCardRoute> { JobCardScreen(id = it.toRoute<JobCardRoute>().id, onBack = { nav.popBackStack() }) }
                composable<AccountRoute> {
                    AccountScreen(onOpenDesignSystem = if (environment.developerTools) ({ nav.navigate(DesignSystemRoute) }) else null)
                }
                if (environment.developerTools) composable<DesignSystemRoute> { GhostMScreen(onBack = { nav.popBackStack() }) }
                composable<ModulesRoute> { ModulesScreen(onOpen = { nav.navigate(ModuleScreenRoute(it)) }, onExitDemo = onExitDemo) }
                composable<ModuleScreenRoute> {
                    ModuleScreenHost(
                        id = it.toRoute<ModuleScreenRoute>().id,
                        onOpen = { id -> nav.navigate(ModuleScreenRoute(id)) },
                        onBack = { nav.popBackStack() },
                    )
                }
            }
        }
    }
}
