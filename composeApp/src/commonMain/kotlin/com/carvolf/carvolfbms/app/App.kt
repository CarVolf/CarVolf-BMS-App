package com.carvolf.carvolfbms.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CurrencyRupee
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.carvolf.carvolfbms.app.account.AccountScreen
import com.carvolf.carvolfbms.app.create.CreateEstimateScreen
import com.carvolf.carvolfbms.app.create.CreateInvoiceScreen
import com.carvolf.carvolfbms.app.create.CreateJobCardScreen
import com.carvolf.carvolfbms.app.design.components.AppScreen
import com.carvolf.carvolfbms.app.design.components.Avatar
import com.carvolf.carvolfbms.app.design.components.AvatarSize
import com.carvolf.carvolfbms.app.design.components.BrandLogo
import com.carvolf.carvolfbms.app.design.components.ConfirmDialog
import com.carvolf.carvolfbms.app.design.components.EmptyState
import com.carvolf.carvolfbms.app.design.components.ScreenTopBar
import com.carvolf.carvolfbms.app.design.theme.CarVolfBrandTheme
import com.carvolf.carvolfbms.app.design.theme.CarVolfTheme
import com.carvolf.carvolfbms.app.design.theme.Spacing
import com.carvolf.carvolfbms.app.jobs.JobCardScreen
import com.carvolf.carvolfbms.app.jobs.JobCardsScreen
import com.carvolf.carvolfbms.app.modules.AppScope
import com.carvolf.carvolfbms.app.gatepass.GatePassListScreen
import com.carvolf.carvolfbms.app.gatepass.GateScreen
import com.carvolf.carvolfbms.app.modules.ModuleScreenHost
import com.carvolf.carvolfbms.app.modules.AllScreensScreen
import com.carvolf.carvolfbms.app.modules.ScopedModule
import com.carvolf.carvolfbms.app.signin.BiometricLock
import com.carvolf.carvolfbms.app.signin.SignInScreen
import com.carvolf.carvolfbms.app.signin.UnlockScreen
import com.carvolf.carvolfbms.shared.settings.ThemeStore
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
@Serializable data object NewJobCardRoute
@Serializable data object NewEstimateRoute
@Serializable data object NewInvoiceRoute

/**
 * A top-level section: its bottom-navigation item, route, and the module screen it shows (null for the sections
 * with screens of their own).
 */
/** A bottom-navigation destination: [icon] when not selected, [selectedIcon] (the filled version) when selected. */
private class NavBarItem(val label: String, val icon: ImageVector, val selectedIcon: ImageVector)

private class Section(val item: NavBarItem, val route: Any, val module: ScopedModule? = null)

private val DASHBOARD = Section(NavBarItem("Dashboard", Icons.Outlined.Dashboard, Icons.Filled.Dashboard), DashboardRoute, AppScope.DASHBOARD)
private val JOBS = Section(NavBarItem("Job Cards", Icons.Outlined.Build, Icons.Filled.Build), JobsRoute)
private val PAYMENTS = Section(NavBarItem("Payments", Icons.Outlined.CurrencyRupee, Icons.Filled.CurrencyRupee), PaymentsRoute, AppScope.PAYMENTS)
private val INVENTORY_SECTION = Section(NavBarItem("Inventory", Icons.Outlined.Inventory2, Icons.Filled.Inventory2), InventoryRoute, AppScope.INVENTORY)
private val PROFILE = Section(NavBarItem("Profile", Icons.Outlined.Person, Icons.Filled.Person), AccountRoute)

/**
 * Bottom-navigation tabs [access] allows, in order; every tab with sample data in demo mode (null access), which
 * has no session for Job Cards to read. Profile is never gated. Gate Pass and Settings open from Profile.
 */
private fun tabsFor(access: Access?): List<Section> =
    // Job Cards sits in the middle: it is the raised button of the navigation bar.
    listOf(DASHBOARD, PAYMENTS, JOBS, INVENTORY_SECTION, PROFILE).filter { tab ->
        when {
            tab === PROFILE -> true
            access == null -> tab !== JOBS
            tab === JOBS -> access.can(AppScope.JOB_CARDS)
            else -> AppScope.can(tab.module!!, access)
        }
    }

/** Gate Pass remains permission-gated. Personal preferences are available to every signed-in user. */
private fun canGatePass(access: Access?) = access != null && AppScope.canGatePass(access)
private fun canSettings() = true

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
    val bars = SystemBars(statusBarDark = dark, navigationBarDark = dark)
    LaunchedEffect(bars) { onSystemBarsChange(bars) }
    val auth = koinInject<AuthRepository>()
    val signedIn by auth.signedIn.collectAsStateWithLifecycle()
    CarVolfTheme(dark = dark) {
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
    }
}

/** What is behind the system bars: dark means they need light icons. */
data class SystemBars(val statusBarDark: Boolean, val navigationBarDark: Boolean)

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
            // New tabs can need a new start destination: rebuild navigation when the set changes.
            // A paid garage's own colour replaces CarVolf blue once signed in (sign-in and this spinner stay blue).
            CarVolfBrandTheme(loaded.garage?.brandColor) {
                key(tabsFor(access).map { it.item.label } + canGatePass(access)) { Main(access = access, startScreen = startScreen) }
            }
        }
        // Sign Out too: a saved garage or branch the server now refuses would otherwise leave no way out.
        error != null -> AppScreen {
            val scope = rememberCoroutineScope()
            EmptyState(error ?: "", icon = Icons.Outlined.ErrorOutline, action = {
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    OutlinedButton(onClick = { attempt++ }) { Text("Try Again") }
                    TextButton(onClick = { scope.launch { auth.signOut() } }) { Text("Sign Out") }
                }
            })
        }
        else -> AppScreen { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() } }
    }
}

/** Shared brand and account menu above every app route. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppHeader(
    userName: String,
    userRole: String,
    expanded: Boolean,
    onAvatarClick: () -> Unit,
    onDismiss: () -> Unit,
    onProfile: () -> Unit,
    onSettings: () -> Unit,
    onLogout: () -> Unit,
    logoutLabel: String,
    creates: List<Pair<String, () -> Unit>> = emptyList(),
) {
    val colorScheme = MaterialTheme.colorScheme
    var createMenu by rememberSaveable { mutableStateOf(false) }
    // The app bar: the wordmark, then what this person may create and the profile menu. Material's TopAppBar adds
    // the status-bar inset itself; Main consumes it for the content below.
    TopAppBar(
        title = { BrandLogo(Modifier.width(116.dp)) },
        actions = {
            // New: what this person may create (job card, estimate, counter sale), each by its module's create right.
            if (creates.isNotEmpty()) Box {
                IconButton(onClick = { createMenu = true }) { Icon(Icons.Outlined.Add, contentDescription = "New") }
                DropdownMenu(expanded = createMenu, onDismissRequest = { createMenu = false }) {
                    creates.forEach { (label, open) -> DropdownMenuItem(text = { Text(label) }, onClick = { createMenu = false; open() }) }
                }
            }
            Box {
                Box(
                    Modifier.size(48.dp)
                        .clickable(role = Role.Button, onClick = onAvatarClick)
                        .semantics { contentDescription = "Open profile menu for $userName" },
                    contentAlignment = Alignment.Center,
                ) { Avatar(userName, size = AvatarSize.Medium) }
                DropdownMenu(expanded = expanded, onDismissRequest = onDismiss) {
                    Text(userName, style = MaterialTheme.typography.labelLarge, color = colorScheme.onSurface, modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.xs))
                    Text(userRole, style = MaterialTheme.typography.bodySmall, color = colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.xs))
                    HorizontalDivider()
                    DropdownMenuItem(text = { Text("View Profile") }, onClick = onProfile, leadingIcon = { Icon(Icons.Outlined.Person, null) })
                    DropdownMenuItem(text = { Text("Settings") }, onClick = onSettings, leadingIcon = { Icon(Icons.Outlined.Settings, null) })
                    HorizontalDivider()
                    DropdownMenuItem(
                        text = { Text(logoutLabel) },
                        onClick = onLogout,
                        leadingIcon = { Icon(Icons.AutoMirrored.Outlined.Logout, null) },
                        colors = MenuDefaults.itemColors(textColor = colorScheme.error, leadingIconColor = colorScheme.error),
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = colorScheme.surface),
    )
}

/**
 * The signed-in app: the tabs [access] allows along the bottom ([NavigationBar]). Each tab draws its own title bar;
 * screens opened from a tab (a job card, a module's other screens, Gate Pass and Settings from Profile, the GP
 * Scanner) cover the bar with their own Back bar. [access] is null only in demo mode, which shows the module tabs
 * with sample data and lists every other module's screens under Profile.
 */
@Composable
private fun Main(access: Access?, startScreen: String? = null, onExitDemo: (() -> Unit)? = null) {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val destination = entry?.destination
    val tabs = tabsFor(access)
    val current = tabs.indexOfFirst { destination?.hasRoute(it.route::class) == true }
    val canOpen: (String) -> Boolean = { id -> access == null || AppScope.canOpen(id, access) }
    val openScreen: (String) -> Unit = { id -> nav.navigate(ModuleScreenRoute(id)) }
    val back: () -> Unit = { nav.popBackStack() }
    val gatePass = canGatePass(access)
    val settings = canSettings()
    // Creating needs a live session: demo mode (null access) has nothing to save to.
    val newJobCard = access != null && AppScope.canCreateJobCard(access)
    val newEstimate = access != null && AppScope.canCreateEstimate(access)
    val newInvoice = access != null && AppScope.canCreateInvoice(access)
    val scope = rememberCoroutineScope()
    val auth = koinInject<AuthRepository>()
    val me by auth.current.collectAsStateWithLifecycle()
    var profileMenu by rememberSaveable { mutableStateOf(false) }
    var confirmLogout by rememberSaveable { mutableStateOf(false) }
    val userName = me?.staff?.name ?: me?.user?.name ?: "Demo"
    val userRole = me?.staff?.roleName ?: me?.staff?.roleKey?.replace('_', ' ')?.replaceFirstChar { it.uppercase() } ?: "Demo mode"

    if (confirmLogout) ConfirmDialog(
        title = if (me != null) "Sign out?" else "Exit demo?",
        description = if (me != null) "You'll need to sign in again to access this garage." else "Return to the sign-in screen.",
        confirmLabel = if (me != null) "Sign Out" else "Exit Demo",
        destructive = true,
        onConfirm = {
            confirmLogout = false
            if (me != null) scope.launch { auth.signOut() } else onExitDemo?.invoke()
        },
        onDismiss = { confirmLogout = false },
    )

    AppScreen(
        systemBarInsets = false,
        topBar = {
            AppHeader(
                userName = userName,
                userRole = userRole,
                expanded = profileMenu,
                onAvatarClick = { profileMenu = true },
                onDismiss = { profileMenu = false },
                onProfile = { profileMenu = false; nav.navigate(AccountRoute) },
                onSettings = { profileMenu = false; nav.navigate(SettingsRoute) },
                onLogout = { profileMenu = false; confirmLogout = true },
                logoutLabel = if (me != null) "Sign Out" else "Exit Demo",
                creates = listOfNotNull(
                    if (newJobCard) "New Job Card" to { nav.navigate(NewJobCardRoute) } else null,
                    if (newEstimate) "New Estimate" to { nav.navigate(NewEstimateRoute) } else null,
                    if (newInvoice) "New Counter Sale" to { nav.navigate(NewInvoiceRoute) } else null,
                ),
            )
        },
        bottomBar = {
            if (current >= 0) NavigationBar {
                tabs.forEachIndexed { index, tab ->
                    val selected = index == current
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            nav.navigate(tab.route) {
                                popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        // Material 3: the filled icon for the current destination, the outlined one for the rest.
                        icon = { Icon(if (selected) tab.item.selectedIcon else tab.item.icon, contentDescription = null) },
                        label = { Text(tab.item.label) },
                    )
                }
            }
        },
    ) {
        if (startScreen != null) {
            LaunchedEffect(Unit) { nav.navigate(ModuleScreenRoute(startScreen)) }
        }
        // The bottom bar keeps tabs above the phone's navigation bar; other screens without their own AppScreen
        // (Gate Pass) need the padding themselves.
        // The app header above already sits below the status bar, so the screens under it must not pad for it
        // again: each ScreenTopBar would otherwise add a blank band the height of the status bar.
        // Likewise at the bottom: the bottom navigation (or this Box, when there is none) already clears the
        // navigation bar, so a screen's own AppScreen must not add that gap again below its scrolling content.
        Box(
            Modifier.fillMaxSize()
                .consumeWindowInsets(WindowInsets.statusBars)
                .then(if (current < 0) Modifier.windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom)) else Modifier.consumeWindowInsets(WindowInsets.navigationBars)),
        ) {
            // Like the web's landingPath: the first section this person can open.
            NavHost(nav, startDestination = tabs.first().route) {
                val moduleTab: @Composable (Section) -> Unit = { tab ->
                    ModuleScreenHost(id = tab.module!!.home.id, onOpen = openScreen, onBack = back, canOpen = canOpen, isTab = true, live = access != null)
                }
                if (DASHBOARD in tabs) composable<DashboardRoute> { moduleTab(DASHBOARD) }
                if (PAYMENTS in tabs) composable<PaymentsRoute> { moduleTab(PAYMENTS) }
                if (INVENTORY_SECTION in tabs) composable<InventoryRoute> { moduleTab(INVENTORY_SECTION) }
                if (JOBS in tabs) {
                    composable<JobsRoute> {
                        JobCardsScreen(onOpen = { nav.navigate(JobCardRoute(it)) }, onCreate = if (newJobCard) ({ nav.navigate(NewJobCardRoute) }) else null)
                    }
                    composable<JobCardRoute> { JobCardScreen(id = it.toRoute<JobCardRoute>().id, onBack = back) }
                }
                if (access != null && gatePass) composable<GatePassRoute> {
                    GatePassListScreen(
                        canScan = AppScope.canScanGatePass(access),
                        onScan = { nav.navigate(GateRoute()) },
                        onOpenPass = { nav.navigate(GateRoute(it)) },
                        onBack = back,
                    )
                }
                if (access != null && AppScope.canScanGatePass(access)) composable<GateRoute> {
                    GateScreen(onBack = back, startNumber = it.toRoute<GateRoute>().number)
                }
                if (settings) composable<SettingsRoute> { AppSettingsScreen(onBack = back) }
                if (newJobCard) composable<NewJobCardRoute> {
                    CreateJobCardScreen(onBack = back, onCreated = { id, _ ->
                        // The new job card replaces the form, so Back returns to where New was pressed.
                        if (JOBS in tabs) nav.navigate(JobCardRoute(id)) { popUpTo<NewJobCardRoute> { inclusive = true } } else back()
                    })
                }
                if (newEstimate) composable<NewEstimateRoute> { CreateEstimateScreen(onBack = back) }
                if (newInvoice) composable<NewInvoiceRoute> { CreateInvoiceScreen(onBack = back) }
                composable<AccountRoute> {
                    AppScreen(topBar = { ScreenTopBar(PROFILE.item.label) }, systemBarInsets = false) {
                        AccountScreen(
                            onOpenGatePass = if (gatePass) ({ nav.navigate(GatePassRoute) }) else null,
                            onOpenSettings = if (settings) ({ nav.navigate(SettingsRoute) }) else null,
                            noModules = tabs.size == 1 && !gatePass,
                            onExitDemo = onExitDemo,
                            onOpenAllScreens = if (onExitDemo != null) ({ nav.navigate(AllScreensRoute) }) else null,
                        )
                    }
                }
                if (onExitDemo != null) composable<AllScreensRoute> { AllScreensScreen(onOpen = openScreen, onBack = back) }
                composable<ModuleScreenRoute> {
                    ModuleScreenHost(id = it.toRoute<ModuleScreenRoute>().id, onOpen = openScreen, onBack = back, canOpen = canOpen, live = access != null)
                }
            }
        }
    }
}
