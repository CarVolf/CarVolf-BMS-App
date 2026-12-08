package com.carvolf.carvolfbms.app

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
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
import com.carvolf.carvolfbms.app.ghostm.GmIcons
import com.carvolf.carvolfbms.app.ghostm.components.ButtonVariant
import com.carvolf.carvolfbms.app.ghostm.components.GmButton
import com.carvolf.carvolfbms.app.ghostm.components.GmEmptyState
import com.carvolf.carvolfbms.app.ghostm.components.GmAppBar
import com.carvolf.carvolfbms.app.ghostm.components.GmMenuGroup
import com.carvolf.carvolfbms.app.ghostm.components.GmMenuEntry
import com.carvolf.carvolfbms.app.ghostm.components.GmNavDrawer
import com.carvolf.carvolfbms.app.ghostm.components.GmPage
import com.carvolf.carvolfbms.app.ghostm.components.GmSpinner
import com.carvolf.carvolfbms.app.ghostm.components.GmTopBar
import com.carvolf.carvolfbms.app.jobs.JobCardScreen
import com.carvolf.carvolfbms.app.jobs.JobCardsScreen
import com.carvolf.carvolfbms.app.ghostm.tokens.GmSpacing
import com.carvolf.carvolfbms.app.modules.AppScope
import com.carvolf.carvolfbms.app.gatepass.GatePassListScreen
import com.carvolf.carvolfbms.app.gatepass.GateScreen
import com.carvolf.carvolfbms.app.modules.ModuleScreenHost
import com.carvolf.carvolfbms.app.modules.AllScreensScreen
import com.carvolf.carvolfbms.app.modules.ModuleScreensScreen
import com.carvolf.carvolfbms.app.modules.ScopedModule
import com.carvolf.carvolfbms.app.signin.BiometricLock
import com.carvolf.carvolfbms.app.signin.SignInScreen
import com.carvolf.carvolfbms.app.signin.UnlockScreen
import com.carvolf.carvolfbms.shared.settings.ThemeStore
import com.carvolf.carvolfbms.shared.settings.parseBrandColor
import com.carvolf.carvolfbms.shared.api.Access
import com.carvolf.carvolfbms.shared.api.ApiException
import com.carvolf.carvolfbms.shared.api.rights
import com.carvolf.carvolfbms.shared.auth.AuthRepository
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import org.koin.compose.koinInject

@Serializable data object DashboardRoute
@Serializable data object JobsRoute
@Serializable data class JobCardRoute(val id: String)
@Serializable data object PaymentsRoute
@Serializable data object InventoryRoute
@Serializable data object AccountRoute
@Serializable data object AllScreensRoute
@Serializable data object SettingsRoute
@Serializable data object GatePassRoute
@Serializable data class GateRoute(val number: String = "")
@Serializable data class ModuleScreenRoute(val id: String)

/**
 * A side-menu section: its menu entry and group (as the web's sidebar groups), route, and the module screen it
 * shows (null for the sections with screens of their own).
 */
private class Section(val item: GmMenuEntry, val group: String, val route: Any, val module: ScopedModule? = null)

private const val OPERATIONS = "Operations"
private const val SERVICE = "Service Operations"
private const val FINANCE = "Finance"
private const val INVENTORY = "Inventory & Records"
private const val GARAGE = "Garage"
private val GROUPS = listOf(OPERATIONS, SERVICE, FINANCE, INVENTORY, GARAGE)

private val DASHBOARD = Section(GmMenuEntry("dashboard", "Dashboard", GmIcons.LayoutDashboard), OPERATIONS, DashboardRoute, AppScope.DASHBOARD)
private val JOBS = Section(GmMenuEntry("jobs", "Job Cards", GmIcons.Wrench), SERVICE, JobsRoute)
private val GATE_PASS = Section(GmMenuEntry("gate_pass", "Gate Pass", GmIcons.ScanLine), SERVICE, GatePassRoute)
private val PAYMENTS = Section(GmMenuEntry("payments", "Payments", GmIcons.IndianRupee), FINANCE, PaymentsRoute, AppScope.PAYMENTS)
private val INVENTORY_SECTION = Section(GmMenuEntry("inventory", "Inventory", GmIcons.Package), INVENTORY, InventoryRoute, AppScope.INVENTORY)
private val SETTINGS = Section(GmMenuEntry("settings", "Settings", GmIcons.Settings), GARAGE, SettingsRoute)
private val PROFILE = Section(GmMenuEntry("profile", "Profile", GmIcons.User), GARAGE, AccountRoute)

/**
 * Sections [access] allows, in menu order; every section with sample data in demo mode (null access), which has
 * no session for Job Cards and Gate Pass to read. Profile is never gated.
 */
private fun sectionsFor(access: Access?): List<Section> =
    listOf(DASHBOARD, JOBS, GATE_PASS, PAYMENTS, INVENTORY_SECTION, SETTINGS, PROFILE).filter { section ->
        when {
            section === PROFILE -> true
            access == null -> section !== GATE_PASS
            section === JOBS -> access.can(AppScope.JOB_CARDS)
            section === GATE_PASS -> AppScope.canGatePass(access)
            section === SETTINGS -> AppScope.can(AppScope.SETTINGS, access)
            else -> AppScope.can(section.module!!, access)
        }
    }

/**
 * Root: sign-in until a session exists, then the tabs the person's role allows (from /me access). A 401 anywhere
 * returns to sign-in. A session locked with "Unlock with fingerprint" (switched on in Account) shows [UnlockScreen] first.
 * Debug builds can also browse the sample module screens without a session ("Explore Demo"), and
 * [startScreen] (a design id such as "14.2", from the launch intent) opens one directly in that demo.
 * Light, dark or the phone's setting comes from [ThemeStore] (Profile → Appearance). [onSystemBarsChange] tells the
 * platform what sits behind the status and navigation bars, so it can draw their icons light or dark.
 */
@Composable
fun App(startScreen: String? = null, onSystemBarsChange: (SystemBars) -> Unit = {}) {
    val themeMode by koinInject<ThemeStore>().mode.collectAsStateWithLifecycle()
    val dark = themeMode.isDark(isSystemInDarkTheme())
    // The matte app bar sits behind the status bar on every section screen, in both themes.
    var appBarShown by remember { mutableStateOf(false) }
    val bars = SystemBars(statusBarDark = dark || appBarShown, navigationBarDark = dark)
    LaunchedEffect(bars) { onSystemBarsChange(bars) }
    // A paid garage's own colour (from /me) while signed in to it; the CarVolf blue otherwise, sign-in included.
    val auth = koinInject<AuthRepository>()
    val signedIn by auth.signedIn.collectAsStateWithLifecycle()
    val me by auth.current.collectAsStateWithLifecycle()
    val brand = if (signedIn) parseBrandColor(me?.garage?.brandColor) else null
    CompositionLocalProvider(LocalAppBarShown provides { appBarShown = it }) { GhostMTheme(dark = dark, brandColor = brand) {
        val environment = koinInject<AppEnvironment>()
        val lock = koinInject<BiometricLock>()
        val locked by lock.locked.collectAsStateWithLifecycle()
        var demo by rememberSaveable { mutableStateOf(environment.developerTools && startScreen != null) }
        when {
            signedIn && locked -> UnlockScreen(lock, onUsePassword = auth::forgetOnThisDevice)
            signedIn -> SignedIn(startScreen = startScreen)
            demo -> Main(access = null, startScreen = startScreen, onExitDemo = { demo = false })
            else -> SignInScreen(onExploreDemo = if (environment.developerTools) ({ demo = true }) else null)
        }
    } }
}

/** What is behind the system bars: dark means they need light icons. */
data class SystemBars(val statusBarDark: Boolean, val navigationBarDark: Boolean)

/** Set by [Main] while a section shows the matte app bar, which then sits behind the status bar. */
private val LocalAppBarShown = staticCompositionLocalOf<(Boolean) -> Unit> { {} }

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
            // New sections can need a new start destination: rebuild navigation when the set changes.
            key(sectionsFor(access).map { it.item.key }) { Main(access = access, startScreen = startScreen) }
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

/**
 * The signed-in app, laid out as the web on a phone: a matte app bar with the menu button over each section, and
 * the side menu ([GmNavDrawer]) with the sections [access] allows. Screens opened from a section (a job card, a
 * module's other screens, the GP Scanner) cover it with their own Back bar. [access] is null only in demo mode,
 * which shows the module sections with sample data and lists every other module's screens under Profile.
 */
@Composable
private fun Main(access: Access?, startScreen: String? = null, onExitDemo: (() -> Unit)? = null) {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val destination = entry?.destination
    val sections = sectionsFor(access)
    val current = sections.firstOrNull { destination?.hasRoute(it.route::class) == true }
    val me by koinInject<AuthRepository>().current.collectAsStateWithLifecycle()
    val drawer = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val canOpen: (String) -> Boolean = { id -> access == null || AppScope.canOpen(id, access) }
    val openScreen: (String) -> Unit = { id -> nav.navigate(ModuleScreenRoute(id)) }
    val back: () -> Unit = { nav.popBackStack() }
    val reportAppBar = LocalAppBarShown.current
    val appBarShown = current != null
    DisposableEffect(appBarShown) {
        reportAppBar(appBarShown)
        onDispose { reportAppBar(false) }
    }

    GmNavDrawer(
        state = drawer,
        groups = GROUPS.map { group -> GmMenuGroup(group, sections.filter { it.group == group }.map { it.item }) },
        selectedKey = current?.item?.key,
        context = me?.let { listOfNotNull(it.garage?.name, it.branch?.name).joinToString(" · ") }?.ifBlank { null }
            ?: if (onExitDemo != null) "Demo mode" else null,
        gesturesEnabled = current != null,
        onSelect = { key ->
            scope.launch { drawer.close() }
            val section = sections.first { it.item.key == key }
            if (section !== current) nav.navigate(section.route) {
                popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        },
    ) {
        GmPage(
            systemBarInsets = false,
            topBar = { if (current != null) GmAppBar(onMenu = { scope.launch { drawer.open() } }) },
        ) {
            if (startScreen != null) {
                LaunchedEffect(Unit) { nav.navigate(ModuleScreenRoute(startScreen)) }
            }
            // Under the app bar a section's own title bar mustn't pad for the status bar again. Screens without their
            // own GmPage (Job Cards, Gate Pass) stay above the phone's navigation bar; GmPage screens see it consumed.
            Box(
                Modifier.fillMaxSize()
                    .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom))
                    .then(if (current != null) Modifier.consumeWindowInsets(WindowInsets.statusBars) else Modifier),
            ) {
                // Like the web's landingPath: the first section this person can open.
                NavHost(nav, startDestination = sections.first().route) {
                    val moduleSection: @Composable (Section) -> Unit = { section ->
                        ModuleScreenHost(id = section.module!!.home.id, onOpen = openScreen, onBack = back, canOpen = canOpen, isTab = true)
                    }
                    if (DASHBOARD in sections) composable<DashboardRoute> { moduleSection(DASHBOARD) }
                    if (PAYMENTS in sections) composable<PaymentsRoute> { moduleSection(PAYMENTS) }
                    if (INVENTORY_SECTION in sections) composable<InventoryRoute> { moduleSection(INVENTORY_SECTION) }
                    if (JOBS in sections) {
                        composable<JobsRoute> { JobCardsScreen(onOpen = { nav.navigate(JobCardRoute(it)) }) }
                        composable<JobCardRoute> { JobCardScreen(id = it.toRoute<JobCardRoute>().id, onBack = back) }
                    }
                    if (access != null && GATE_PASS in sections) composable<GatePassRoute> {
                        GatePassListScreen(
                            canScan = AppScope.canScanGatePass(access),
                            onScan = { nav.navigate(GateRoute()) },
                            onOpenPass = { nav.navigate(GateRoute(it)) },
                        )
                    }
                    if (access != null && AppScope.canScanGatePass(access)) composable<GateRoute> {
                        GateScreen(onBack = back, startNumber = it.toRoute<GateRoute>().number)
                    }
                    if (SETTINGS in sections) composable<SettingsRoute> { ModuleScreensScreen(AppScope.SETTINGS, onOpen = openScreen) }
                    composable<AccountRoute> {
                        GmPage(topBar = { GmTopBar(PROFILE.item.label) }) {
                            AccountScreen(
                                noModules = sections.size == 1,
                                onExitDemo = onExitDemo,
                                onOpenAllScreens = if (onExitDemo != null) ({ nav.navigate(AllScreensRoute) }) else null,
                            )
                        }
                    }
                    if (onExitDemo != null) composable<AllScreensRoute> { AllScreensScreen(onOpen = openScreen, onBack = back) }
                    composable<ModuleScreenRoute> {
                        ModuleScreenHost(id = it.toRoute<ModuleScreenRoute>().id, onOpen = openScreen, onBack = back, canOpen = canOpen)
                    }
                }
            }
        }
    }
}
