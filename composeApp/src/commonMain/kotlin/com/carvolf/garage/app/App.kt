package com.carvolf.garage.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.carvolf.garage.app.account.AccountScreen
import com.carvolf.garage.app.jobs.JobCardScreen
import com.carvolf.garage.app.jobs.JobCardsScreen
import com.carvolf.garage.app.signin.SignInScreen
import com.carvolf.garage.app.ui.CarVolfTheme
import com.carvolf.garage.app.ui.User
import com.carvolf.garage.app.ui.Wrench
import com.carvolf.garage.shared.auth.AuthRepository
import kotlinx.serialization.Serializable
import org.koin.compose.koinInject

@Serializable data object JobsRoute
@Serializable data class JobCardRoute(val id: String)
@Serializable data object AccountRoute

private data class TopLevel(val label: String, val icon: ImageVector, val route: Any)

private val TABS = listOf(TopLevel("Jobs", Wrench, JobsRoute), TopLevel("Account", User, AccountRoute))

/** Root: sign-in until a session exists, then the tabs. A 401 anywhere returns to sign-in. */
@Composable
fun App() {
    CarVolfTheme {
        val auth = koinInject<AuthRepository>()
        val signedIn by auth.signedIn.collectAsStateWithLifecycle()
        if (signedIn) Main() else SignInScreen()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Main() {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val destination = entry?.destination
    val current = TABS.firstOrNull { tab -> destination?.hasRoute(tab.route::class) == true }

    Scaffold(
        topBar = { if (current != null) TopAppBar(title = { Text(current.label) }) },
        bottomBar = {
            if (current != null) NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                TABS.forEach { tab ->
                    NavigationBarItem(
                        selected = tab == current,
                        onClick = {
                            nav.navigate(tab.route) {
                                popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(tab.icon, contentDescription = null) },
                        label = { Text(tab.label) },
                    )
                }
            }
        },
    ) { padding ->
        // The job card screen has its own top bar and action bar, so it takes the whole screen.
        Box(Modifier.fillMaxSize().then(if (current != null) Modifier.padding(padding) else Modifier)) {
            NavHost(nav, startDestination = JobsRoute) {
                composable<JobsRoute> { JobCardsScreen(onOpen = { nav.navigate(JobCardRoute(it)) }) }
                composable<JobCardRoute> { JobCardScreen(id = it.toRoute<JobCardRoute>().id, onBack = { nav.popBackStack() }) }
                composable<AccountRoute> { AccountScreen() }
            }
        }
    }
}
