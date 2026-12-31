package com.carvolf.carvolfbms.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.carvolf.carvolfbms.app.ghostm.components.LocalGmBottomBarClearance
import com.carvolf.carvolfbms.app.ghostm.components.GmMenuDivider
import com.carvolf.carvolfbms.app.ghostm.components.GmMenuHeader
import com.carvolf.carvolfbms.app.ghostm.components.GmFab
import com.carvolf.carvolfbms.app.ghostm.components.GmIconTile
import com.carvolf.carvolfbms.app.ghostm.components.GmListRow
import com.carvolf.carvolfbms.app.ghostm.components.GmCard
import com.carvolf.carvolfbms.app.ghostm.components.GmBottomSheet
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.vector.ImageVector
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
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.carvolf.carvolfbms.app.account.AccountScreen
import com.carvolf.carvolfbms.app.create.CreateEstimateSheet
import com.carvolf.carvolfbms.app.create.CreateInvoiceSheet
import com.carvolf.carvolfbms.app.create.CreateJobCardSheet
import com.carvolf.carvolfbms.app.ghostm.GhostMTheme
import com.carvolf.carvolfbms.app.ghostm.GmBrandTheme
import com.carvolf.carvolfbms.app.ghostm.GmIcons
import com.carvolf.carvolfbms.app.ghostm.components.AvatarSize
import com.carvolf.carvolfbms.app.ghostm.components.BrandLogo
import com.carvolf.carvolfbms.app.ghostm.components.ButtonVariant
import com.carvolf.carvolfbms.app.ghostm.components.GmAvatar
import com.carvolf.carvolfbms.app.ghostm.components.GmBottomNav
import com.carvolf.carvolfbms.app.ghostm.components.GmButton
import com.carvolf.carvolfbms.app.ghostm.components.GmIconButton
import com.carvolf.carvolfbms.app.ghostm.components.GmNavItem
import com.carvolf.carvolfbms.app.ghostm.components.GmConfirmDialog
import com.carvolf.carvolfbms.app.ghostm.components.GmDivider
import com.carvolf.carvolfbms.app.ghostm.components.GmEmptyState
import com.carvolf.carvolfbms.app.ghostm.components.GmMenu
import com.carvolf.carvolfbms.app.ghostm.components.GmMenuItem
import com.carvolf.carvolfbms.app.ghostm.components.GmPage
import com.carvolf.carvolfbms.app.ghostm.components.GmLoadingState
import com.carvolf.carvolfbms.app.ghostm.components.GmTopBar
import com.carvolf.carvolfbms.app.jobs.JobCardScreen
import com.carvolf.carvolfbms.app.jobs.JobCardsScreen
import com.carvolf.carvolfbms.app.vehicles.AddVehicleSheet
import com.carvolf.carvolfbms.app.vehicles.VehicleScreen
import com.carvolf.carvolfbms.app.vehicles.VehiclesScreen
import com.carvolf.carvolfbms.app.ghostm.tokens.GmControlSize
import com.carvolf.carvolfbms.app.ghostm.tokens.GmSpacing
import com.carvolf.carvolfbms.app.ghostm.tokens.GmType
import com.carvolf.carvolfbms.app.modules.AppScope
import com.carvolf.carvolfbms.shared.api.Right
import com.carvolf.carvolfbms.app.gatepass.GatePassListScreen
import com.carvolf.carvolfbms.app.gatepass.GateScreen
import com.carvolf.carvolfbms.app.modules.ModuleScreenHost
import com.carvolf.carvolfbms.app.modules.AllScreensScreen
import com.carvolf.carvolfbms.app.modules.ScopedModule
import com.carvolf.carvolfbms.app.services.ServicesScreen
import com.carvolf.carvolfbms.app.signin.BiometricLock
import com.carvolf.carvolfbms.app.signin.SignInScreen
import com.carvolf.carvolfbms.app.signin.UnlockScreen
import com.carvolf.carvolfbms.app.splash.SplashIntro
import com.carvolf.carvolfbms.app.staff.StaffScreen
import com.carvolf.carvolfbms.app.attendance.AttendanceScreen
import com.carvolf.carvolfbms.shared.settings.ThemeStore
import com.carvolf.carvolfbms.shared.api.Access
import com.carvolf.carvolfbms.shared.api.ApiException
import com.carvolf.carvolfbms.shared.api.LastTab
import com.carvolf.carvolfbms.shared.api.Me
import com.carvolf.carvolfbms.shared.api.lastTab
import com.carvolf.carvolfbms.shared.api.rights
import com.carvolf.carvolfbms.shared.auth.AuthRepository
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import org.koin.compose.koinInject

@Serializable data object DashboardRoute
@Serializable data object JobsRoute
/** [created]: the "Job Card … created." message to show once, when the card was just created. */
@Serializable data class JobCardRoute(val id: String, val created: String? = null)
@Serializable data object VehiclesRoute
/** [added]: the "… added." message to show once, when the vehicle was just added. */
@Serializable data class VehicleRoute(val id: String, val added: String? = null)
@Serializable data object InventoryRoute
@Serializable data object AccountRoute
@Serializable data object StaffRoute
@Serializable data object AttendanceRoute
@Serializable data object AllScreensRoute
@Serializable data object SettingsRoute
@Serializable data object ServicesRoute
@Serializable data object GatePassRoute
@Serializable data class GateRoute(val number: String = "")
@Serializable data class ModuleScreenRoute(val id: String)

/** What a create sheet is making; it opens over the current screen ([Main]), not as a screen of its own. */
private enum class Creating { JobCard, Vehicle, Estimate, Invoice }

/** One entry in the Dashboard's Create sheet. */
private class CreateChoice(val label: String, val description: String, val icon: ImageVector, val kind: Creating)

/**
 * A top-level section: its bottom-navigation item, route, and the module screen it shows (null for the sections
 * with screens of their own).
 */
private class Section(val item: GmNavItem, val route: Any, val module: ScopedModule? = null)

private val DASHBOARD = Section(GmNavItem("Dashboard", GmIcons.LayoutDashboard), DashboardRoute, AppScope.DASHBOARD)
private val JOBS = Section(GmNavItem("Job Cards", GmIcons.Wrench), JobsRoute)
private val VEHICLES = Section(GmNavItem("Vehicles", GmIcons.Car), VehiclesRoute)
private val INVENTORY_SECTION = Section(GmNavItem("Inventory", GmIcons.Package), InventoryRoute, AppScope.INVENTORY)
private val PROFILE = Section(GmNavItem("Profile", GmIcons.User), AccountRoute)
private val STAFF = Section(GmNavItem("Staff", GmIcons.Users), StaffRoute)
private val ATTENDANCE = Section(GmNavItem("Attendance", GmIcons.CalendarDays), AttendanceRoute)

/**
 * Bottom-navigation tabs [access] allows, in order, with Dashboard (the home screen) in the middle: Vehicles,
 * Job Cards, Dashboard, Inventory, then [last]: Staff for Garage Admins, Attendance for everyone else, or Profile when
 * the garage has neither. With fewer tabs Dashboard stays as near the middle as it can. Every tab
 * but Job Cards in demo mode (null access), with sample data: the demo has no session for Job Cards to read.
 * The last tab is never gated here. Payments isn't in the app (since 18 Dec 2026).
 * Profile always opens from the avatar's menu too, and Gate Pass and Settings from Profile.
 */
private fun tabsFor(access: Access?, last: LastTab): List<Section> {
    val lastTab = when (last) {
        LastTab.Staff -> STAFF
        LastTab.Attendance -> ATTENDANCE
        LastTab.Profile -> PROFILE
    }
    val allowed = listOf(VEHICLES, JOBS, DASHBOARD, INVENTORY_SECTION, lastTab).filter { tab ->
        when {
            tab === lastTab -> true
            access == null -> tab !== JOBS
            tab === JOBS -> access.can(AppScope.JOB_CARDS)
            tab === VEHICLES -> access.can(AppScope.VEHICLES)
            else -> AppScope.can(tab.module!!, access)
        }
    }
    if (DASHBOARD !in allowed) return allowed
    val others = allowed - DASHBOARD
    return others.take(others.size / 2) + DASHBOARD + others.drop(others.size / 2)
}

/** Where the app opens: the Dashboard when the person may see it, else the first tab (as the web's landingPath). */
private fun homeTab(tabs: List<Section>): Section = if (DASHBOARD in tabs) DASHBOARD else tabs.first()

/** Gate Pass remains permission-gated. Personal preferences are available to every signed-in user. */
private fun canGatePass(access: Access?) = access != null && AppScope.canGatePass(access)
private fun canSettings() = true

/**
 * Root: sign-in until a session exists, then the tabs the person's role allows (from /me access). A 401 anywhere
 * returns to sign-in. A session locked with "Unlock with fingerprint" (switched on in Account) shows [UnlockScreen] first.
 * Debug builds can also browse the sample module screens without a session ("Explore Demo"), and
 * [startScreen] (a design id such as "14.2", from the launch intent) opens one directly in that demo.
 * Light or Dark comes from [ThemeStore] (Settings → Appearance). [onSystemBarsChange] tells the
 * platform what sits behind the status and navigation bars, so it can draw their icons light or dark.
 * [playIntro] plays the CarVolf intro over the app first: a fresh launch only, never a recreated activity.
 */
@Composable
fun App(startScreen: String? = null, playIntro: Boolean = false, onSystemBarsChange: (SystemBars) -> Unit = {}) {
    val themeMode by koinInject<ThemeStore>().mode.collectAsStateWithLifecycle()
    val dark = themeMode.isDark()
    var introShowing by remember { mutableStateOf(playIntro) }
    // The app is built once the intro's picture has settled, so its first composition can't stutter the motion.
    var appVisible by remember { mutableStateOf(!playIntro) }
    // The intro is white in both themes, so the bars need dark icons while it shows.
    val barsDark = dark && !introShowing
    val bars = SystemBars(statusBarDark = barsDark, navigationBarDark = barsDark)
    LaunchedEffect(bars) { onSystemBarsChange(bars) }
    val auth = koinInject<AuthRepository>()
    val signedIn by auth.signedIn.collectAsStateWithLifecycle()
    GhostMTheme(dark = dark) {
        val environment = koinInject<AppEnvironment>()
        val lock = koinInject<BiometricLock>()
        val locked by lock.locked.collectAsStateWithLifecycle()
        // Signed in, every screen needs /me. It is read here, not in SignedIn, so it starts with the intro rather than
        // after it. The intro stays up until it answers. A locked session reads nothing until it is unlocked.
        val me by auth.current.collectAsStateWithLifecycle()
        val needsMe = signedIn && !locked
        var meError by remember { mutableStateOf<String?>(null) }
        var attempt by remember { mutableIntStateOf(0) }
        LaunchedEffect(needsMe, attempt) {
            meError = null
            if (!needsMe || auth.current.value != null) return@LaunchedEffect
            try {
                auth.me()
            } catch (e: ApiException) {
                meError = e.message
            }
        }
        var demo by rememberSaveable { mutableStateOf(environment.developerTools && startScreen != null) }
        // Behind the intro the app loads, but TalkBack doesn't read it.
        Box(if (introShowing) Modifier.clearAndSetSemantics {} else Modifier) {
            when {
                !appVisible -> Unit
                signedIn && locked -> UnlockScreen(lock, onUsePassword = auth::forgetOnThisDevice, ready = !introShowing)
                signedIn -> SignedIn(me, error = meError, onRetry = { attempt++ }, startScreen = startScreen)
                demo -> Main(access = null, last = LastTab.Profile, startScreen = startScreen, onExitDemo = { demo = false })
                else -> SignInScreen(onExploreDemo = if (environment.developerTools) ({ demo = true }) else null)
            }
        }
        if (introShowing) {
            SplashIntro(
                ready = !needsMe || me != null || meError != null,
                onSettled = { appVisible = true },
                onFinished = { introShowing = false },
            )
        }
    }
}

/** What is behind the system bars: dark means they need light icons. */
data class SystemBars(val statusBarDark: Boolean, val navigationBarDark: Boolean)

/**
 * The tabs, once /me has answered ([loaded]), since they depend on its access; rebuilds them when a garage or branch
 * switch changes it. The loading logo here is for after sign-in or unlocking: on a launch the intro covers it.
 */
@Composable
private fun SignedIn(loaded: Me?, error: String?, onRetry: () -> Unit, startScreen: String?) {
    val auth = koinInject<AuthRepository>()
    when {
        loaded != null -> {
            val access = loaded.rights
            // New tabs can need a new start destination: rebuild navigation when the set changes.
            // A paid garage's own colour replaces CarVolf blue once signed in (sign-in and the loading logo keep CarVolf's colours).
            GmBrandTheme(loaded.garage?.brandColor) {
                key(tabsFor(access, loaded.lastTab).map { it.item.label } + canGatePass(access)) { Main(access = access, last = loaded.lastTab, startScreen = startScreen) }
            }
        }
        // Sign Out too: a saved garage or branch the server now refuses would otherwise leave no way out.
        error != null -> GmPage {
            val scope = rememberCoroutineScope()
            GmEmptyState(error, icon = GmIcons.CircleAlert, action = {
                Row(horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                    GmButton("Try Again", onClick = onRetry, variant = ButtonVariant.Outline)
                    GmButton("Sign Out", onClick = { scope.launch { auth.signOut() } }, variant = ButtonVariant.Ghost)
                }
            })
        }
        else -> GmPage { GmLoadingState() }
    }
}

/** Shared brand and account menu above every app route. */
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
) {
    val colors = com.carvolf.carvolfbms.app.ghostm.GmTheme.colors
    Row(
        Modifier.fillMaxWidth().background(colors.surface)
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = GmSpacing.page, vertical = GmSpacing.xs)
            .height(GmControlSize.lg),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BrandLogo(Modifier.width(GmControlSize.lg + GmSpacing.huge + GmSpacing.xl))
        Spacer(Modifier.weight(1f))
        Box {
            Box(
                Modifier.height(GmControlSize.lg).width(GmControlSize.lg)
                    .clickable(role = Role.Button, onClick = onAvatarClick)
                    .semantics { contentDescription = "Open profile menu for $userName" },
                contentAlignment = Alignment.Center,
            ) { GmAvatar(userName, size = AvatarSize.Medium) }
            GmMenu(expanded = expanded, onDismiss = onDismiss) {
                GmMenuHeader(userName, userRole)
                GmMenuDivider()
                GmMenuItem("View Profile", onClick = onProfile, leadingIcon = GmIcons.User)
                GmMenuItem("Settings", onClick = onSettings, leadingIcon = GmIcons.Settings)
                GmMenuDivider()
                GmMenuItem(logoutLabel, onClick = onLogout, leadingIcon = GmIcons.LogOut, destructive = true)
            }
        }
    }
    GmDivider()
}

/**
 * The signed-in app: the tabs [access] allows along the bottom ([GmBottomNav]). Each tab draws its own title bar;
 * screens opened from a tab (a job card, a module's other screens, Gate Pass and Settings from Profile, the GP
 * Scanner) cover the bar with their own Back bar. [access] is null only in demo mode, which shows the module tabs
 * with sample data and lists every other module's screens under Profile.
 */
@Composable
private fun Main(access: Access?, last: LastTab, startScreen: String? = null, onExitDemo: (() -> Unit)? = null) {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val destination = entry?.destination
    val tabs = tabsFor(access, last)
    val current = tabs.indexOfFirst { destination?.hasRoute(it.route::class) == true }
    val canOpen: (String) -> Boolean = { id -> access == null || AppScope.canOpen(id, access) }
    val openScreen: (String) -> Unit = { id -> nav.navigate(ModuleScreenRoute(id)) }
    val back: () -> Unit = { nav.popBackStack() }
    val gatePass = canGatePass(access)
    val settings = canSettings()
    // Creating needs a live session: demo mode (null access) has nothing to save to.
    val newJobCard = access != null && AppScope.canCreateJobCard(access)
    val newVehicle = access != null && AppScope.canCreateVehicle(access)
    val newEstimate = access != null && AppScope.canCreateEstimate(access)
    val newInvoice = access != null && AppScope.canCreateInvoice(access)
    var creating by rememberSaveable { mutableStateOf<Creating?>(null) }
    var choosing by rememberSaveable { mutableStateOf(false) }
    // What this person may create (job card, vehicle, estimate, counter sale), each by its module's create right. Started
    // from the Dashboard's + button (and New job card from the Job Cards list, Add vehicle from the Vehicles list).
    val creates = listOfNotNull(
        if (newJobCard) CreateChoice("New Job Card", "Check in a vehicle and open a job", GmIcons.Wrench, Creating.JobCard) else null,
        if (newVehicle) CreateChoice("New Vehicle", "Add a vehicle and its owner", GmIcons.Car, Creating.Vehicle) else null,
        if (newEstimate) CreateChoice("New Estimate", "Quote an open job for the customer", GmIcons.FileText, Creating.Estimate) else null,
        if (newInvoice) CreateChoice("New Counter Sale", "Sell parts or services without a job card", GmIcons.Receipt, Creating.Invoice) else null,
    )
    val scope = rememberCoroutineScope()
    val auth = koinInject<AuthRepository>()
    val me by auth.current.collectAsStateWithLifecycle()
    var profileMenu by rememberSaveable { mutableStateOf(false) }
    var confirmLogout by rememberSaveable { mutableStateOf(false) }
    val userName = me?.staff?.name ?: me?.user?.name ?: "Demo"
    val userRole = me?.staff?.roleName ?: me?.staff?.roleKey?.replace('_', ' ')?.replaceFirstChar { it.uppercase() } ?: "Demo mode"

    if (confirmLogout) GmConfirmDialog(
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

    val onDashboard = current >= 0 && tabs[current] === DASHBOARD && creates.isNotEmpty()
    if (choosing) GmBottomSheet("Create", onDismiss = { choosing = false }) {
        GmCard(contentPadding = false) {
            creates.forEachIndexed { i, c ->
                if (i > 0) GmDivider()
                GmListRow(
                    c.label, description = c.description, leading = { GmIconTile(c.icon) }, showChevron = true,
                    onClick = { choosing = false; creating = c.kind },
                )
            }
        }
    }
    GmPage(
        systemBarInsets = false,
        // The navigation bar is see-through around its corners and notch: tab pages run on behind it.
        drawBehindBottomBar = true,
        floatingActionButton = { if (onDashboard) GmFab("Create", onClick = { if (creates.size == 1) creating = creates.single().kind else choosing = true }) },
        topBar = {
            AppHeader(
                userName = userName,
                userRole = userRole,
                expanded = profileMenu,
                onAvatarClick = { profileMenu = true },
                onDismiss = { profileMenu = false },
                onProfile = { profileMenu = false; nav.navigate(AccountRoute) { launchSingleTop = true } },
                onSettings = { profileMenu = false; nav.navigate(SettingsRoute) },
                onLogout = { profileMenu = false; confirmLogout = true },
                logoutLabel = if (me != null) "Sign Out" else "Exit Demo",
            )
        },
        bottomBar = {
            if (current >= 0) GmBottomNav(tabs.map { it.item }, current, onSelect = { index ->
                nav.navigate(tabs[index].route) {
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
        // The bottom bar keeps tabs above the phone's navigation bar; other screens without their own GmPage
        // (Gate Pass) need the padding themselves.
        // The app header above already sits below the status bar, so the screens under it must not pad for it
        // again: each GmTopBar would otherwise add a blank band the height of the status bar.
        // Likewise at the bottom: the bottom navigation (or this Box, when there is none) already clears the
        // navigation bar, so a screen's own GmPage must not add that gap again below its scrolling content.
        // The Dashboard's + button floats over its end: keep that clear too.
        val barClearance = LocalGmBottomBarClearance.current
        CompositionLocalProvider(LocalGmBottomBarClearance provides if (onDashboard) barClearance + GmControlSize.fab + GmSpacing.page else barClearance) {
        Box(
            Modifier.fillMaxSize()
                .consumeWindowInsets(WindowInsets.statusBars)
                .then(if (current < 0) Modifier.windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom)) else Modifier.consumeWindowInsets(WindowInsets.navigationBars)),
        ) {
            // Home is the Dashboard (the middle tab) when this person may see it.
            NavHost(nav, startDestination = homeTab(tabs).route) {
                val moduleTab: @Composable (Section) -> Unit = { tab ->
                    ModuleScreenHost(id = tab.module!!.home.id, onOpen = openScreen, onBack = back, canOpen = canOpen, isTab = true, live = access != null)
                }
                if (DASHBOARD in tabs) composable<DashboardRoute> { moduleTab(DASHBOARD) }
                if (VEHICLES in tabs) {
                    // Signed in: the garage's vehicles from the API. The demo shows the sample Vehicle List (05.1).
                    composable<VehiclesRoute> {
                        if (access != null) VehiclesScreen(onOpen = { nav.navigate(VehicleRoute(it)) }, onAdd = if (newVehicle) ({ creating = Creating.Vehicle }) else null)
                        else ModuleScreenHost(id = "05.1", onOpen = openScreen, onBack = back, canOpen = canOpen, isTab = true, live = false)
                    }
                    composable<VehicleRoute> {
                        val route = it.toRoute<VehicleRoute>()
                        VehicleScreen(id = route.id, onBack = back, canEdit = access?.can(AppScope.VEHICLES, Right.Edit) == true, added = route.added)
                    }
                }
                if (INVENTORY_SECTION in tabs) composable<InventoryRoute> { moduleTab(INVENTORY_SECTION) }
                if (JOBS in tabs) {
                    composable<JobsRoute> {
                        JobCardsScreen(onOpen = { nav.navigate(JobCardRoute(it)) }, onCreate = if (newJobCard) ({ creating = Creating.JobCard }) else null)
                    }
                    composable<JobCardRoute> { val route = it.toRoute<JobCardRoute>(); JobCardScreen(id = route.id, onBack = back, created = route.created) }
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
                if (settings) composable<SettingsRoute> {
                    AppSettingsScreen(onBack = back, onOpenServices = if (access != null && AppScope.canSeeServices(access)) ({ nav.navigate(ServicesRoute) }) else null)
                }
                // Reached only from the row above; it says so itself if Services is switched off while it is open.
                if (access != null) composable<ServicesRoute> { ServicesScreen(onBack = back) }
                if (STAFF in tabs) composable<StaffRoute> { StaffScreen() }
                if (ATTENDANCE in tabs) composable<AttendanceRoute> { AttendanceScreen() }
                composable<AccountRoute> {
                    GmPage(topBar = { GmTopBar(PROFILE.item.label) }, systemBarInsets = false) {
                        AccountScreen(
                            onOpenGatePass = if (gatePass) ({ nav.navigate(GatePassRoute) }) else null,
                            onOpenSettings = if (settings) ({ nav.navigate(SettingsRoute) }) else null,
                            noModules = tabs.size == 1 && PROFILE in tabs && !gatePass,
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
        // Create flows open as sheets over the screen they were started from.
        val closeSheet = { creating = null }
        when (creating) {
            Creating.JobCard -> if (newJobCard) CreateJobCardSheet(
                onDismiss = closeSheet,
                onCreated = { id, message ->
                    closeSheet()
                    // As on the web: open the new job card and say it was created.
                    if (JOBS in tabs) nav.navigate(JobCardRoute(id, created = message))
                },
                canFindCustomer = access.can(AppScope.VEHICLES),
                canChangeOwner = access.can(AppScope.VEHICLES, Right.Edit),
                canRegisterVehicle = access.can(AppScope.VEHICLES, Right.Create),
                canCreateCustomer = access.can(AppScope.CUSTOMERS, Right.Create),
            )
            Creating.Vehicle -> if (newVehicle) AddVehicleSheet(
                onDismiss = closeSheet,
                onOpen = { id, message ->
                    closeSheet()
                    nav.navigate(VehicleRoute(id, added = message))
                },
                canCreateCustomer = access.can(AppScope.CUSTOMERS, Right.Create),
            )
            Creating.Estimate -> if (newEstimate) CreateEstimateSheet(onDismiss = closeSheet)
            Creating.Invoice -> if (newInvoice) CreateInvoiceSheet(onDismiss = closeSheet)
            null -> Unit
        }
    }
}
