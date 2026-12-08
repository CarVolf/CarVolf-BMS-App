package com.carvolf.carvolfbms.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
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
import com.carvolf.carvolfbms.app.ghostm.GmBrandTheme
import com.carvolf.carvolfbms.app.ghostm.GmIcons
import com.carvolf.carvolfbms.app.ghostm.components.ButtonVariant
import com.carvolf.carvolfbms.app.ghostm.components.GmBottomNav
import com.carvolf.carvolfbms.app.ghostm.components.GmButton
import com.carvolf.carvolfbms.app.ghostm.components.GmEmptyState
import com.carvolf.carvolfbms.app.ghostm.components.GmNavItem
import com.carvolf.carvolfbms.app.ghostm.components.GmPage
import com.carvolf.carvolfbms.app.ghostm.components.GmSpinner
import com.carvolf.carvolfbms.app.ghostm.components.GmTopBar
import com.carvolf.carvolfbms.app.ghostm.showcase.GhostMScreen
import com.carvolf.carvolfbms.app.jobs.JobCardScreen
import com.carvolf.carvolfbms.app.jobs.JobCardsScreen
import com.carvolf.carvolfbms.app.ghostm.tokens.GmSpacing
import com.carvolf.carvolfbms.app.modules.AppScope
import com.carvolf.carvolfbms.app.gatepass.GatePassListScreen
import com.carvolf.carvolfbms.app.gatepass.GateScreen
import com.carvolf.carvolfbms.app.modules.ModuleScreenHost
import com.carvolf.carvolfbms.app.modules.ModulesScreen
import com.carvolf.carvolfbms.app.signin.BiometricLock
import com.carvolf.carvolfbms.app.signin.SignInScreen
import com.carvolf.carvolfbms.app.signin.UnlockScreen
import com.carvolf.carvolfbms.shared.api.Access
import com.carvolf.carvolfbms.shared.api.ApiException
import com.carvolf.carvolfbms.shared.api.rights
import com.carvolf.carvolfbms.shared.auth.AuthRepository
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import org.koin.compose.koinInject

@Serializable data object JobsRoute
@Serializable data class JobCardRoute(val id: String)
@Serializable data object AccountRoute
@Serializable data object DesignSystemRoute
@Serializable data object ModulesRoute
@Serializable data object GatePassRoute
@Serializable data class GateRoute(val number: String = "")
@Serializable data class ModuleScreenRoute(val id: String)

private val JOBS_TAB = GmNavItem("Jobs", GmIcons.Wrench) to JobsRoute
private val MODULES_TAB = GmNavItem("Modules", GmIcons.LayoutGrid) to ModulesRoute
private val GATE_TAB = GmNavItem("Gate Pass", GmIcons.ScanLine) to GatePassRoute
private val ACCOUNT_TAB = GmNavItem("Account", GmIcons.User) to AccountRoute

/**
 * Top-level sections [access] allows, in bottom-navigation order; every section in demo mode (null access).
 * Account is never gated. Modules also shows when nothing else does, so its empty state can say why.
 */
private fun tabsFor(access: Access?): List<Pair<GmNavItem, Any>> {
    if (access == null) return listOf(JOBS_TAB, MODULES_TAB, GATE_TAB, ACCOUNT_TAB)
    val jobs = access.can(AppScope.JOB_CARDS)
    val gate = AppScope.canGatePass(access)
    val modules = AppScope.visible(access).isNotEmpty() || (!jobs && !gate)
    return listOfNotNull(JOBS_TAB.takeIf { jobs }, MODULES_TAB.takeIf { modules }, GATE_TAB.takeIf { gate }, ACCOUNT_TAB)
}

/**
 * Root: sign-in until a session exists, then the tabs the person's role allows (from /me access). A 401 anywhere
 * returns to sign-in. A session locked with "Unlock with fingerprint" (switched on in Account) shows [UnlockScreen] first.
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
            signedIn -> SignedIn(startScreen = startScreen)
            demo -> Main(access = null, startScreen = startScreen, onExitDemo = { demo = false })
            else -> SignInScreen(onExploreDemo = if (environment.developerTools) ({ demo = true }) else null)
        }
    }
}

/** Reads /me before the tabs, since they depend on its access; rebuilds them when a garage or branch switch changes it. */
@Composable
private fun SignedIn(startScreen: String?) {
    val auth = koinInject<AuthRepository>()
    val me by auth.current.collectAsStateWithLifecycle()
    var error by remember { mutableStateOf<String?>(null) }
    var attempt by remember { mutableIntStateOf(0) }
    LaunchedEffect(attempt) {
        if (auth.current.value != null) return@LaunchedEffect
        error = null
        try {
            auth.me()
        } catch (e: ApiException) {
            error = e.message
        }
    }
    val loaded = me
    when {
        loaded != null -> {
            val access = loaded.rights
            // New tabs need a new start destination: rebuild navigation when the set of tabs changes.
            // A paid garage's own colour replaces CarVolf blue once signed in (sign-in and this spinner stay blue).
            GmBrandTheme(loaded.garage?.brandColor) {
                key(tabsFor(access).map { it.first.label }) { Main(access = access, startScreen = startScreen) }
            }
        }
        // Sign Out too: a saved garage or branch the server now refuses would otherwise leave no way out.
        error != null -> GmPage {
            val scope = rememberCoroutineScope()
            GmEmptyState(error ?: "", icon = GmIcons.CircleAlert, action = {
                Row(horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                    GmButton("Try Again", onClick = { attempt++ }, variant = ButtonVariant.Outline)
                    GmButton("Sign Out", onClick = { scope.launch { auth.signOut() } }, variant = ButtonVariant.Ghost)
                }
            })
        }
        else -> GmPage { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { GmSpinner() } }
    }
}

/** The tabs. [access] is null only in demo mode, which shows every shipped module with sample data. */
@Composable
private fun Main(access: Access?, startScreen: String? = null, onExitDemo: (() -> Unit)? = null) {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val destination = entry?.destination
    val tabs = tabsFor(access)
    val current = tabs.indexOfFirst { (_, route) -> destination?.hasRoute(route::class) == true }
    val environment = koinInject<AppEnvironment>()
    val canOpen: (String) -> Boolean = { id -> access == null || AppScope.canOpen(id, access) }

    GmPage(
        systemBarInsets = false,
        topBar = {
            // Jobs draws its own bar so its tabs can join it; full-screen routes draw theirs.
            if (current >= 0 && tabs[current].second != JobsRoute && tabs[current].second != GatePassRoute) GmTopBar(tabs[current].first.label)
        },
        bottomBar = {
            if (current >= 0) GmBottomNav(tabs.map { it.first }, current, onSelect = { index ->
                nav.navigate(tabs[index].second) {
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
            // Like the web's landingPath: the first section this person can open.
            val start: Any = if (onExitDemo != null) ModulesRoute else tabs.first().second
            NavHost(nav, startDestination = start) {
                if (JOBS_TAB in tabs) {
                    composable<JobsRoute> { JobCardsScreen(onOpen = { nav.navigate(JobCardRoute(it)) }) }
                    composable<JobCardRoute> { JobCardScreen(id = it.toRoute<JobCardRoute>().id, onBack = { nav.popBackStack() }) }
                }
                composable<AccountRoute> {
                    AccountScreen(onOpenDesignSystem = if (environment.developerTools) ({ nav.navigate(DesignSystemRoute) }) else null)
                }
                if (environment.developerTools) composable<DesignSystemRoute> { GhostMScreen(onBack = { nav.popBackStack() }) }
                if (GATE_TAB in tabs) composable<GatePassRoute> {
                    // Gate Pass draws its own bar (the Scan button lives there). Demo mode has no session to read passes with.
                    if (access == null) Column(Modifier.fillMaxSize()) {
                        GmTopBar("Gate Pass")
                        GmEmptyState("Sign in to see gate passes and scan them at the gate.", icon = GmIcons.ScanLine)
                    } else GatePassListScreen(
                        canScan = AppScope.canScanGatePass(access),
                        onScan = { nav.navigate(GateRoute()) },
                        onOpenPass = { nav.navigate(GateRoute(it)) },
                    )
                }
                if (access != null && AppScope.canScanGatePass(access)) composable<GateRoute> {
                    GateScreen(onBack = { nav.popBackStack() }, startNumber = it.toRoute<GateRoute>().number)
                }
                composable<ModulesRoute> { ModulesScreen(onOpen = { nav.navigate(ModuleScreenRoute(it)) }, access = access, onExitDemo = onExitDemo) }
                composable<ModuleScreenRoute> {
                    ModuleScreenHost(
                        id = it.toRoute<ModuleScreenRoute>().id,
                        onOpen = { id -> nav.navigate(ModuleScreenRoute(id)) },
                        onBack = { nav.popBackStack() },
                        canOpen = canOpen,
                    )
                }
            }
        }
    }
}
